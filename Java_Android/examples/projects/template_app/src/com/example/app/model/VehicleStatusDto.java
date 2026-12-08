package com.example.app.model;

import java.util.Objects;

/**
 * Immutable DTO representing vehicle telemetry shown on the HMI dashboard.
 */
public final class VehicleStatusDto {
    private final String mVin;
    private final int mSpeedKmh;
    private final boolean mIsCharging;

    public VehicleStatusDto(String vin, int speedKmh, boolean isCharging) {
        this.mVin = Objects.requireNonNull(vin, "VIN cannot be null");
        if (speedKmh < 0) {
            throw new IllegalArgumentException("Speed cannot be negative: " + speedKmh);
        }
        this.mSpeedKmh = speedKmh;
        this.mIsCharging = isCharging;
    }

    public String getVin() {
        return mVin;
    }

    public int getSpeedKmh() {
        return mSpeedKmh;
    }

    public boolean isCharging() {
        return mIsCharging;
    }
}
