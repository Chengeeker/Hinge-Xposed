package com.hinge.standby;

import android.content.pm.PackageInfo;

/** API 1 includes activate(Application), status V2, user consent and system wake V1. */
public enum StandbyPolicy {
    UNSUPPORTED, LEGACY, BRIDGE, SWITCH, SYSTEM_WAKE;

    private static final String API_KEY = "com.hinge.office.STANDBY_API";
    private static final int LAST_UNDECLARED_BUILD = 246;

    // Only a missing key is eligible for the historical build table. Malformed values fail closed.
    static StandbyPolicy from(PackageInfo info) {
        if (info.applicationInfo == null) return UNSUPPORTED;
        var data = info.applicationInfo.metaData;
        Integer api = data != null && data.containsKey(API_KEY) ? data.getInt(API_KEY, -1) : null;
        return resolve(info.getLongVersionCode(), api);
    }

    static StandbyPolicy forVersion(PackageInfo info, long expectedVersion) {
        return info.getLongVersionCode() == expectedVersion ? from(info) : UNSUPPORTED;
    }

    static StandbyPolicy resolve(long version, Integer api) {
        if (version < 225 || version > Integer.MAX_VALUE) return UNSUPPORTED;
        if (api != null) {
            return version > LAST_UNDECLARED_BUILD && api == 1 ? SYSTEM_WAKE : UNSUPPORTED;
        }
        // Frozen compatibility for releases predating the declaration. Do not extend this table.
        if (version > LAST_UNDECLARED_BUILD) return UNSUPPORTED;
        if (version >= 243) return SYSTEM_WAKE;
        if (version >= 236) return SWITCH;
        if (version == 235) return BRIDGE;
        return LEGACY;
    }

    boolean usesHostBridge() {
        return this == BRIDGE || hasModuleSwitch();
    }

    boolean hasModuleSwitch() {
        return this == SWITCH || supportsSystemWake();
    }

    boolean supportsSystemWake() {
        return this == SYSTEM_WAKE;
    }

    static boolean inScope(boolean system, String process, String pkg, boolean first) {
        return !system && first && HostIdentity.PACKAGE.equals(process)
                && HostIdentity.PACKAGE.equals(pkg);
    }
}
