package com.hinge.standby;

/** No persisted data, no timers, and at most six short attempts in any rolling hour. */
final class SystemWakePolicy {
    static final long WINDOW_MS = 20_000L;
    static final String SERVICE = HostIdentity.PACKAGE + ".HingeCompanionDeviceService";
    static final String RECEIVER = HostIdentity.PACKAGE + ".HingeSystemWakeReceiver";
    static final String ACTION = "com.hinge.office.SYSTEM_COMPANION_WAKE_V1";
    private final long[] attempts = new long[6];
    private long last = -1;
    private int next;
    private int count;

    static boolean matches(int user, String pkg, String component) {
        return user == 0 && HostIdentity.PACKAGE.equals(pkg) && SERVICE.equals(component);
    }

    static boolean permitted(long version, int uid, String[] packages, boolean trusted,
                             boolean optedIn, boolean available) {
        return StandbyPolicy.supportsSystemWake(version) && trusted && optedIn && available
                && uid >= 10_000 && uid <= 19_999
                && packages != null && packages.length == 1 && HostIdentity.PACKAGE.equals(packages[0]);
    }

    synchronized boolean reserve(int associationId, long now) {
        if (associationId <= 0 || now < 0 || (last >= 0 && now - last < 60_000L)) return false;
        if (count == attempts.length && now - attempts[next] < 3_600_000L) return false;
        if (count < attempts.length) count++;
        attempts[next] = now;
        next = (next + 1) % attempts.length;
        last = now;
        return true;
    }
}
