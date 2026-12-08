package com.example.app.data;

import com.example.app.model.VehicleStatusDto;

/**
 * Data boundary abstracting CarService / Binder IPC from UI controllers.
 */
public interface VehicleRepository {
    /**
     * Fetches the latest vehicle status snapshot. Must be called off the UI thread.
     */
    VehicleStatusDto fetchLatestStatus();
}
