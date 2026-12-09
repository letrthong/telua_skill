package com.example.service.platform.bmw;

import com.example.service.hal.VehicleHalClient;

/**
 * Product-specific {@link VehicleHalClient} for the "bmw" platform.
 *
 * Deliberately different from the toyota implementation to show why the
 * platform split exists: each OEM may encode zones and quantize values
 * differently, while the core manager only ever sees the same interface.
 */
public class BmwVehicleHalClient implements VehicleHalClient {

    public static final int ZONE_LEFT = 1;
    public static final int ZONE_RIGHT = 2;
    public static final int ZONE_ALL = ZONE_LEFT | ZONE_RIGHT;

    /** This platform only accepts temperatures on 0.5 °C steps. */
    private static final float TEMP_STEP_CELSIUS = 0.5f;

    @Override
    public boolean writeZoneTemperature(int zoneId, float tempCelsius) {
        if (zoneId <= 0 || zoneId > ZONE_ALL || !isOnTempStep(tempCelsius)) {
            return false;
        }
        // Real implementation: vendor HAL channel write with bit-encoded zone
        return true;
    }

    private static boolean isOnTempStep(float tempCelsius) {
        float steps = tempCelsius / TEMP_STEP_CELSIUS;
        return Math.abs(steps - Math.round(steps)) < 1e-6f;
    }
}
