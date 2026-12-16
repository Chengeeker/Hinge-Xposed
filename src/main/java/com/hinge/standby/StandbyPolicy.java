package com.hinge.standby;

final class StandbyPolicy {
    static final int MAX_HOST_VERSION = 246;

    // The system callback contract is verified separately from the app-only bridge.
    static boolean supportsSystemWake(long version) {
        return version == 243L || version == 244L || version == 245L || version == 246L;
    }

    static boolean supports(int version) {
        return (version >= 225 && version <= 234) || usesHostBridge(version);
    }

    static boolean usesHostBridge(long version) {
        return version == 235 || hasModuleSwitch(version);
    }

    static boolean hasModuleSwitch(long version) {
        return version >= 236 && version <= MAX_HOST_VERSION;
    }

    static boolean inScope(boolean system, String process, String pkg, boolean first) {
        return !system && first && HostIdentity.PACKAGE.equals(process)
                && HostIdentity.PACKAGE.equals(pkg);
    }

    private StandbyPolicy() {}
}
