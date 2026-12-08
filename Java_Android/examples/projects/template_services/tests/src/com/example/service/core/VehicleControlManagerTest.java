package com.example.service.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.service.hal.VehicleHalClient;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class VehicleControlManagerTest {

    private static final int DRIVER_ZONE_ID = 1;
    private static final float VALID_TEMP_CELSIUS = 22.5f;

    @Mock private VehicleHalClient mMockHalClient;
    @Mock private VehicleControlManager.StateListener mMockListener;

    private VehicleControlManager mManager;

    @Before
    public void setUp() {
        mManager = new VehicleControlManager(mMockHalClient);
    }

    @Test
    public void setTargetTemperature_givenValidTempAndHalSuccess_shouldNotifyListeners() {
        // 1. ARRANGE
        mManager.registerListener(mMockListener);
        when(mMockHalClient.writeZoneTemperature(DRIVER_ZONE_ID, VALID_TEMP_CELSIUS)).thenReturn(true);

        // 2. ACT
        boolean result = mManager.setTargetTemperature(DRIVER_ZONE_ID, VALID_TEMP_CELSIUS);

        // 3. ASSERT
        assertTrue(result);
        verify(mMockHalClient).writeZoneTemperature(DRIVER_ZONE_ID, VALID_TEMP_CELSIUS);
        verify(mMockListener).onTemperatureChanged(DRIVER_ZONE_ID, VALID_TEMP_CELSIUS);
    }

    @Test
    public void setTargetTemperature_givenHalRejected_shouldReturnFalseAndNotNotifyListeners() {
        // 1. ARRANGE
        mManager.registerListener(mMockListener);
        when(mMockHalClient.writeZoneTemperature(DRIVER_ZONE_ID, VALID_TEMP_CELSIUS)).thenReturn(false);

        // 2. ACT
        boolean result = mManager.setTargetTemperature(DRIVER_ZONE_ID, VALID_TEMP_CELSIUS);

        // 3. ASSERT
        assertFalse(result);
        verify(mMockListener, never()).onTemperatureChanged(anyInt(), anyFloat());
    }

    @Test(expected = IllegalArgumentException.class)
    public void setTargetTemperature_givenOutOfRangeTemp_shouldThrowIllegalArgumentException() {
        // 1. ARRANGE / 2. ACT / 3. ASSERT
        mManager.setTargetTemperature(DRIVER_ZONE_ID, 50.0f);
    }

    @Test
    public void unregisterListener_givenRegisteredListener_shouldRemoveAndStopNotifications() {
        // 1. ARRANGE
        mManager.registerListener(mMockListener);
        assertEquals(1, mManager.getListenerCountForTesting());

        // 2. ACT
        mManager.unregisterListener(mMockListener);

        // 3. ASSERT
        assertEquals(0, mManager.getListenerCountForTesting());
    }
}
