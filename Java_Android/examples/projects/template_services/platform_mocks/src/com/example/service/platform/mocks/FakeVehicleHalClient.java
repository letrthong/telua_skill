package com.example.service.platform.mocks;

import com.example.service.hal.VehicleHalClient;

import java.util.HashMap;
import java.util.Map;

/**
 * Hand-written FAKE (state-based test double) for {@link VehicleHalClient}.
 *
 * Unlike Mockito mocks (interaction verification), this fake records state so
 * tests can assert on what was written. It is also designed to be EXTENDED in
 * tests: a test subclass overrides only the behavior under test and delegates
 * the rest via {@code super} (inheritance-based test double).
 *
 * Never linked into product builds — test-only library.
 */
public class FakeVehicleHalClient implements VehicleHalClient {

    private final Map<Integer, Float> mWrittenTemps = new HashMap<>();
    private int mWriteCallCount = 0;

    @Override
    public boolean writeZoneTemperature(int zoneId, float tempCelsius) {
        mWriteCallCount++;
        mWrittenTemps.put(zoneId, tempCelsius);
        return true;
    }

    /** Last temperature written for the zone, or {@code null} if never written. */
    public Float getWrittenTemperature(int zoneId) {
        return mWrittenTemps.get(zoneId);
    }

    /** Total number of write attempts (accepted or not by subclasses). */
    public int getWriteCallCount() {
        return mWriteCallCount;
    }
}
