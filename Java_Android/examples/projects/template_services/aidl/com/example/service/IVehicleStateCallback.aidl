package com.example.service;

/**
 * Oneway async callback preventing slow clients from blocking service Binder threads.
 */
oneway interface IVehicleStateCallback {
    void onTemperatureChanged(int zoneId, float tempCelsius);
}
