package com.hinge.standby;

import static org.junit.Assert.*;

import java.util.HexFormat;
import org.junit.Test;

public class StandbyPolicyTest {
    @Test public void restrictToFirstHingePackageAndMainProcess() {
        String host = "com.hinge.office";
        assertTrue(StandbyPolicy.inScope(false, host, host, true));
        assertFalse(StandbyPolicy.inScope(true, host, host, true));
        assertFalse(StandbyPolicy.inScope(false, host, host, false));
        assertFalse(StandbyPolicy.inScope(false, host + ":aux", host, true));
        assertFalse(StandbyPolicy.inScope(false, host, "android", true));
        assertFalse(StandbyPolicy.inScope(false, "system_server", "android", true));
        assertFalse(StandbyPolicy.inScope(false, null, host, true));
    }

    @Test public void onlyHistoricalBuildsHaveAnUndeclaredFallback() {
        for (int version = 225; version <= 246; version++) {
            StandbyPolicy policy = StandbyPolicy.resolve(version, null);
            assertNotEquals(StandbyPolicy.UNSUPPORTED, policy);
            assertEquals(version <= 234, policy == StandbyPolicy.LEGACY);
            assertEquals(version >= 235, policy.usesHostBridge());
            assertEquals(version >= 236, policy.hasModuleSwitch());
            assertEquals(version >= 243, policy.supportsSystemWake());
            for (int api : new int[]{0, 1, 2})
                assertEquals(StandbyPolicy.UNSUPPORTED, StandbyPolicy.resolve(version, api));
        }
        for (long version : new long[]{-1, 0, 224, 247, 500, Integer.MAX_VALUE,
                (1L << 32) + 236, (1L << 32) + 245, (1L << 32) + 246, Long.MAX_VALUE}) {
            assertEquals(StandbyPolicy.UNSUPPORTED, StandbyPolicy.resolve(version, null));
        }
        assertFalse(StandbyPolicy.UNSUPPORTED.usesHostBridge());
        assertFalse(StandbyPolicy.UNSUPPORTED.hasModuleSwitch());
        assertFalse(StandbyPolicy.UNSUPPORTED.supportsSystemWake());
    }

    @Test public void declaredApiSurvivesOrdinaryHostUpdatesButRejectsUnknownContracts() {
        for (int version : new int[]{247, 248, 500, Integer.MAX_VALUE}) {
            assertEquals(StandbyPolicy.SYSTEM_WAKE, StandbyPolicy.resolve(version, 1));
            for (int api : new int[]{-1, 0, 2, Integer.MAX_VALUE})
                assertEquals(StandbyPolicy.UNSUPPORTED, StandbyPolicy.resolve(version, api));
        }
        for (long version : new long[]{-1, 0, 224, 1L + Integer.MAX_VALUE, (1L << 32) + 247, Long.MAX_VALUE})
            assertEquals(StandbyPolicy.UNSUPPORTED, StandbyPolicy.resolve(version, 1));
    }

    @Test public void rejectDifferentSigningCertificate() {
        byte[] digest = HexFormat.of().parseHex("3eb0f6708904f8ef916c6a2572e394ba981ee25d64861344cf1921ca7ea17975");
        assertTrue(HostIdentity.matches(digest));
        digest[digest.length - 1] ^= 1;
        assertFalse(HostIdentity.matches(digest));
        assertFalse(HostIdentity.matches(new byte[0]));
    }
}
