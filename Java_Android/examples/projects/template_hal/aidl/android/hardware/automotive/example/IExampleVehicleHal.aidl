package android.hardware.automotive.example;

/**
 * Stable AIDL HAL interface for vehicle cabin climate control.
 */
@VintfStability
interface IExampleVehicleHal {
    /**
     * Writes target temperature in Celsius for the given HVAC zone.
     * Throws EX_ILLEGAL_ARGUMENT if tempCelsius is out of valid bounds.
     * Throws EX_SERVICE_SPECIFIC if the underlying CAN/hardware bus fails.
     */
    void setZoneTemperature(int zoneId, float tempCelsius);

    /**
     * Reads the last applied temperature for the given HVAC zone.
     */
    float getZoneTemperature(int zoneId);
}
