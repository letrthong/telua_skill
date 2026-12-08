package com.example.service.hal;

/**
 * Abstraction over AIDL HAL / VHAL calls so service logic can be unit tested without hardware.
 */
public interface VehicleHalClient {
    boolean writeZoneTemperature(int zoneId, float tempCelsius);
}
