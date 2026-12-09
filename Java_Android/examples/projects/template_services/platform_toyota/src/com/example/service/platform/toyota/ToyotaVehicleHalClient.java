package com.example.service.platform.toyota;

import com.example.service.hal.VehicleHalClient;

/**
 * Product-specific {@link VehicleHalClient} for the "toyota" platform.
 *
 * A real product would forward calls to the OEM VHAL (e.g. via
 * CarPropertyManager with vendor-specific property IDs). Kept minimal to
 * demonstrate the platform plug-in point: every platform ships its own
 * implementation of the same interface and exactly ONE platform library is
 * linked into a product build (see Android.bp).
 */
public class ToyotaVehicleHalClient implements VehicleHalClient {

    /** Demo platform exposes two climate zones (driver / passenger). */
    private static final int SUPPORTED_ZONE_COUNT = 2;

    @Override
    public boolean writeZoneTemperature(int zoneId, float tempCelsius) {
        if (zoneId < 0 || zoneId >= SUPPORTED_ZONE_COUNT) {
            return false;
        }
        // Real implementation: vhal.setProperty(ZONE_TEMP_PROP, areaId, tempCelsius)
        return true;
    }
}
