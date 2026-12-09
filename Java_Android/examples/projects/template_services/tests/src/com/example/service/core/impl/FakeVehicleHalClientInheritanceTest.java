package com.example.service.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.example.service.platform.mocks.FakeVehicleHalClient;

import org.junit.Before;
import org.junit.Test;

/**
 * Demonstrates INHERITANCE-BASED test doubles as an alternative to Mockito:
 * a hand-written fake is extended per test case to override only the behavior
 * under test, reusing the parent fake for everything else via {@code super}.
 * Verification is state-based (inspect what the fake recorded), which keeps
 * tests readable and free of mocking-framework coupling.
 */
public class FakeVehicleHalClientInheritanceTest {

    private static final int DRIVER_ZONE_ID = 1;
    private static final float VALID_TEMP_CELSIUS = 22.5f;

    /** Test double #1: reject every write (full override, no parent reuse). */
    private static class RejectingFakeHalClient extends FakeVehicleHalClient {
        @Override
        public boolean writeZoneTemperature(int zoneId, float tempCelsius) {
            return false; // simulate HAL rejecting the write
        }
    }

    /** Test double #2: reject one configured zone only, delegate the rest. */
    private static class FlakyZoneFakeHalClient extends FakeVehicleHalClient {
        private final int mRejectedZoneId;

        FlakyZoneFakeHalClient(int rejectedZoneId) {
            mRejectedZoneId = rejectedZoneId;
        }

        @Override
        public boolean writeZoneTemperature(int zoneId, float tempCelsius) {
            if (zoneId == mRejectedZoneId) {
                return false;
            }
            return super.writeZoneTemperature(zoneId, tempCelsius);
        }
    }

    private VehicleControlManager mManager;

    @Before
    public void setUp() {
        mManager = new VehicleControlManager(new FakeVehicleHalClient());
    }

    @Test
    public void fakeHalClient_recordsWrittenState_forStateBasedVerification() {
        FakeVehicleHalClient hal = new FakeVehicleHalClient();
        VehicleControlManager manager = new VehicleControlManager(hal);

        boolean result = manager.setTargetTemperature(DRIVER_ZONE_ID, VALID_TEMP_CELSIUS);

        assertTrue(result);
        // State-based assertions: inspect what the fake recorded, no Mockito needed
        assertEquals(VALID_TEMP_CELSIUS, hal.getWrittenTemperature(DRIVER_ZONE_ID), 0.001f);
        assertEquals(1, hal.getWriteCallCount());
    }

    @Test
    public void inheritedRejectingHal_shouldMakeManagerReturnFalse() {
        VehicleControlManager manager = new VehicleControlManager(new RejectingFakeHalClient());

        boolean result = manager.setTargetTemperature(DRIVER_ZONE_ID, VALID_TEMP_CELSIUS);

        assertFalse(result);
    }

    @Test
    public void inheritedFlakyZoneHal_shouldRejectOnlyConfiguredZone() {
        FlakyZoneFakeHalClient hal = new FlakyZoneFakeHalClient(DRIVER_ZONE_ID);
        VehicleControlManager manager = new VehicleControlManager(hal);

        boolean rejected = manager.setTargetTemperature(DRIVER_ZONE_ID, VALID_TEMP_CELSIUS);
        boolean accepted = manager.setTargetTemperature(0, VALID_TEMP_CELSIUS);

        assertFalse(rejected);
        assertTrue(accepted);
        // super.writeZoneTemperature() still recorded the accepted zone only
        assertEquals(VALID_TEMP_CELSIUS, hal.getWrittenTemperature(0), 0.001f);
        assertNull(hal.getWrittenTemperature(DRIVER_ZONE_ID));
    }
}
