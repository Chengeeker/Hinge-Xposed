package com.hinge.standby;

import android.app.BroadcastOptions;
import android.companion.AssociationInfo;
import android.companion.DevicePresenceEvent;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.AsyncTask;
import android.os.Process;
import android.os.SystemClock;
import android.os.UserManager;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/** Only observes completed AOSP companion notifications. No receivers, services or polling in system_server. */
@android.annotation.TargetApi(36)
final class SystemCompanionWake {
    private static final String ASSISTANT = "com.hinge.standby";
    private static final String CONNECTOR =
            "com.android.server.companion.devicepresence.CompanionServiceConnector";
    private final Field user;
    private final Field target;
    private final SystemWakePolicy policy = new SystemWakePolicy();
    final Method[] callbacks;
    volatile boolean enabled;

    SystemCompanionWake(ClassLoader loader) throws ReflectiveOperationException {
        Class<?> type = Class.forName(CONNECTOR, false, loader);
        user = type.getDeclaredField("mUserId");
        target = type.getDeclaredField("mComponentName");
        if (user.getType() != int.class || target.getType() != ComponentName.class ||
                Modifier.isStatic(user.getModifiers()) || Modifier.isStatic(target.getModifiers())) {
            throw new NoSuchFieldException();
        }
        user.setAccessible(true);
        target.setAccessible(true);
        callbacks = new Method[]{
                type.getDeclaredMethod("postOnDeviceAppeared", AssociationInfo.class),
                type.getDeclaredMethod("postOnDevicePresenceEvent", DevicePresenceEvent.class)
        };
        for (Method callback : callbacks) {
            if (callback.getReturnType() != void.class || Modifier.isStatic(callback.getModifiers())) {
                throw new NoSuchMethodException();
            }
        }
    }

    @SuppressWarnings("deprecation")
    void after(Object connector, Object event) throws IllegalAccessException {
        if (!enabled) return;
        ComponentName component = (ComponentName) target.get(connector);
        if (component == null || !SystemWakePolicy.matches(user.getInt(connector),
                component.getPackageName(), component.getClassName())) return;
        // Never inspect unrelated apps' device events. Do not retain framework objects.
        int id;
        if (event instanceof DevicePresenceEvent presence) {
            if (presence.getEvent() != DevicePresenceEvent.EVENT_BLE_APPEARED &&
                    presence.getEvent() != DevicePresenceEvent.EVENT_BT_CONNECTED) return;
            id = presence.getAssociationId();
        } else if (event instanceof AssociationInfo association) {
            id = association.getId();
        } else return;
        long received = SystemClock.elapsedRealtime();
        if (!policy.reserve(id, received)) return;
        // Do not block the companion callback or the system main thread with package lookups.
        AsyncTask.THREAD_POOL_EXECUTOR.execute(() -> {
            try {
                if (enabled) dispatch(id, received);
            } catch (Throwable ignored) {
                enabled = false;
            }
        });
    }

    private void dispatch(int id, long received) throws ReflectiveOperationException {
        Context context = (Context) Class.forName("android.app.ActivityThread")
                .getMethod("currentApplication").invoke(null);
        if (context == null || !"android".equals(context.getPackageName()) ||
                Process.myUid() != Process.SYSTEM_UID) return;
        UserManager users = context.getSystemService(UserManager.class);
        if (users == null || !users.isUserUnlocked() || !users.isUserForeground()) return;
        PackageManager pm = context.getPackageManager();
        ComponentName receiver = new ComponentName(HostIdentity.PACKAGE, SystemWakePolicy.RECEIVER);
        try {
            boolean consent = pm.getComponentEnabledSetting(receiver) ==
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED;
            if (!consent) return;
            var host = pm.getPackageInfo(HostIdentity.PACKAGE, PackageManager.PackageInfoFlags.of(0));
            var app = host.applicationInfo;
            if (app == null) return;
            var endpoint = pm.getReceiverInfo(receiver, PackageManager.ComponentInfoFlags.of(0));
            boolean available = app.enabled && !endpoint.exported && endpoint.applicationInfo.uid == app.uid
                    && (app.flags & (ApplicationInfo.FLAG_STOPPED | ApplicationInfo.FLAG_SUSPENDED)) == 0;
            boolean trusted = HostIdentity.isTrusted(context) &&
                    pm.checkSignatures(HostIdentity.PACKAGE, ASSISTANT) == PackageManager.SIGNATURE_MATCH;
            if (!SystemWakePolicy.permitted(host.getLongVersionCode(), app.uid,
                    pm.getPackagesForUid(app.uid), trusted, consent, available)) return;
        } catch (PackageManager.NameNotFoundException | IllegalArgumentException unavailable) {
            return;
        }
        // This framework-only option applies just to delivery of this explicit broadcast.
        BroadcastOptions options = BroadcastOptions.makeBasic().setShareIdentityEnabled(true);
        BroadcastOptions.class.getMethod("setTemporaryAppWhitelistDuration", long.class)
                .invoke(options, SystemWakePolicy.WINDOW_MS);
        if (!enabled || SystemClock.elapsedRealtime() - received >= 5_000L) return;
        Intent signal = new Intent(SystemWakePolicy.ACTION).setComponent(receiver)
                .addFlags(Intent.FLAG_EXCLUDE_STOPPED_PACKAGES)
                .putExtra("associationId", id).putExtra("elapsed", received);
        context.sendBroadcast(signal, null, options.toBundle());
    }
}
