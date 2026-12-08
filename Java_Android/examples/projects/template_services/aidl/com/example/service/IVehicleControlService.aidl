package com.example.service;

import com.example.service.IVehicleStateCallback;

/**
 * Binder IPC contract for vehicle control operations.
 */
interface IVehicleControlService {
    /**
     * Sets target cabin temperature in Celsius.
     * Returns true if accepted by the HAL layer.
     */
    boolean setTargetTemperature(int zoneId, float tempCelsius);

    /**
     * Registers an asynchronous oneway callback for state updates.
     */
    void registerCallback(in IVehicleStateCallback callback);

    /**
     * Unregisters a previously registered callback.
     */
    void unregisterCallback(in IVehicleStateCallback callback);
}
