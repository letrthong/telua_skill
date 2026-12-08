package com.example.service.core;

import androidx.annotation.VisibleForTesting;

import com.example.service.hal.VehicleHalClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Thread-safe core business manager separated from Android Binder plumbing.
 * Demonstrates:
 * 1. Constructor Injection for HAL dependency.
 * 2. Strict boundary validation with named constants (zero magic numbers).
 * 3. Snapshot-under-lock / notify-outside-lock (prevents deadlocks & alien calls under lock).
 */
public class VehicleControlManager {
    public static final float MIN_TEMP_CELSIUS = 16.0f;
    public static final float MAX_TEMP_CELSIUS = 32.0f;

    public interface StateListener {
        void onTemperatureChanged(int zoneId, float tempCelsius);
    }

    private final Object mLock = new Object();
    private final VehicleHalClient mHalClient;
    private final List<StateListener> mListeners = new ArrayList<>();

    public VehicleControlManager(VehicleHalClient halClient) {
        this.mHalClient = Objects.requireNonNull(halClient, "halClient cannot be null");
    }

    public boolean setTargetTemperature(int zoneId, float tempCelsius) {
        if (tempCelsius < MIN_TEMP_CELSIUS || tempCelsius > MAX_TEMP_CELSIUS) {
            throw new IllegalArgumentException(
                    "Temperature out of range [" + MIN_TEMP_CELSIUS + ", " + MAX_TEMP_CELSIUS + "]: " + tempCelsius);
        }

        // Perform HAL I/O outside synchronized lock
        boolean accepted = mHalClient.writeZoneTemperature(zoneId, tempCelsius);
        if (accepted) {
            notifyTemperatureChanged(zoneId, tempCelsius);
        }
        return accepted;
    }

    public void registerListener(StateListener listener) {
        Objects.requireNonNull(listener, "listener cannot be null");
        synchronized (mLock) {
            if (!mListeners.contains(listener)) {
                mListeners.add(listener);
            }
        }
    }

    public void unregisterListener(StateListener listener) {
        Objects.requireNonNull(listener, "listener cannot be null");
        synchronized (mLock) {
            mListeners.remove(listener);
        }
    }

    @VisibleForTesting
    int getListenerCountForTesting() {
        synchronized (mLock) {
            return mListeners.size();
        }
    }

    private void notifyTemperatureChanged(int zoneId, float tempCelsius) {
        final List<StateListener> snapshot;
        synchronized (mLock) {
            snapshot = new ArrayList<>(mListeners);
        }
        // Safe: alien callback invocation strictly outside mLock
        for (StateListener listener : snapshot) {
            listener.onTemperatureChanged(zoneId, tempCelsius);
        }
    }
}
