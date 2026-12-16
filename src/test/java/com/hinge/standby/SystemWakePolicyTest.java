package com.hinge.standby;

import static org.junit.Assert.*;
import org.junit.Test;

public class SystemWakePolicyTest {
    private static final String HOST = "com.hinge.office";
    private static final String[] SINGLE = {HOST};

    @Test public void rejectsAllButPrimaryUserHingeCompanionService() {
        String service = HOST + ".HingeCompanionDeviceService";
        assertTrue(SystemWakePolicy.matches(0, HOST, service));
        assertFalse(SystemWakePolicy.matches(10, HOST, service));
        assertFalse(SystemWakePolicy.matches(0, "android", service));
        assertFalse(SystemWakePolicy.matches(0, HOST, HOST + ".Other"));
        assertFalse(SystemWakePolicy.matches(0, null, null));
    }

    @Test public void requiresExactBuildSignerConsentAvailabilityAndExclusiveUid() {
        for (long v : new long[]{242, 247, (1L << 32) + 243, (1L << 32) + 244, (1L << 32) + 245, (1L << 32) + 246, Long.MAX_VALUE})
            assertFalse(SystemWakePolicy.permitted(v, 10234, SINGLE, true, true, true));
        for (long v : new long[]{243, 244, 245, 246}) {
            assertTrue(SystemWakePolicy.permitted(v, 10234, SINGLE, true, true, true));
            for (int uid : new int[]{1000, 110234, 99999})
                assertFalse(SystemWakePolicy.permitted(v, uid, SINGLE, true, true, true));
            assertFalse(SystemWakePolicy.permitted(v, 10234, SINGLE, false, true, true));
            assertFalse(SystemWakePolicy.permitted(v, 10234, SINGLE, true, false, true));
            assertFalse(SystemWakePolicy.permitted(v, 10234, SINGLE, true, true, false));
            assertFalse(SystemWakePolicy.permitted(v, 10234, new String[]{HOST, "shared"}, true, true, true));
            assertFalse(SystemWakePolicy.permitted(v, 10234, null, true, true, true));
        }
    }

    @Test public void coalescesBothCallbacksAndBoundsTheRollingHour() {
        SystemWakePolicy policy = new SystemWakePolicy();
        assertFalse(policy.reserve(0, 0));
        assertTrue(policy.reserve(1, 0));
        assertFalse(policy.reserve(1, 0));
        assertFalse(policy.reserve(2, 59_999));
        for (int i = 1; i < 6; i++) assertTrue(policy.reserve(1, i * 60_000L));
        assertFalse(policy.reserve(1, 3_599_999));
        assertTrue(policy.reserve(2, 3_600_000));
        assertFalse(policy.reserve(2, 3_600_001));
        assertTrue(policy.reserve(2, 3_660_000));
        assertEquals(20_000L, SystemWakePolicy.WINDOW_MS);
    }
}
