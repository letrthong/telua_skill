package com.example.app.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.app.data.VehicleRepository;
import com.example.app.model.VehicleStatusDto;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.concurrent.Executor;

/**
 * Fast, deterministic JVM unit test for {@link VehicleDashboardController}.
 * Uses synchronous direct Executor (Runnable::run) -> zero sleeps, zero flakiness.
 */
@RunWith(MockitoJUnitRunner.class)
public class VehicleDashboardControllerTest {

    @Mock private VehicleRepository mMockRepository;
    @Mock private VehicleDashboardController.ViewCallback mMockCallback;

    private VehicleDashboardController mController;

    @Before
    public void setUp() {
        Executor directExecutor = Runnable::run;
        VehicleDashboardController.MainThreadDispatcher directMain = Runnable::run;
        mController = new VehicleDashboardController(mMockRepository, directExecutor, directMain);
    }

    @Test
    public void loadVehicleStatus_givenValidData_shouldNotifyOnStatusLoaded() {
        // 1. ARRANGE
        VehicleStatusDto expected = new VehicleStatusDto("VIN-AAOS-001", 65, false);
        when(mMockRepository.fetchLatestStatus()).thenReturn(expected);

        // 2. ACT
        mController.loadVehicleStatus(mMockCallback);

        // 3. ASSERT
        verify(mMockCallback).onStatusLoaded(expected);
        verify(mMockCallback, never()).onLoadFailed(any());
    }

    @Test
    public void loadVehicleStatus_givenRepositoryError_shouldNotifyOnLoadFailed() {
        // 1. ARRANGE
        RuntimeException expectedError = new IllegalStateException("CarService disconnected");
        when(mMockRepository.fetchLatestStatus()).thenThrow(expectedError);

        // 2. ACT
        mController.loadVehicleStatus(mMockCallback);

        // 3. ASSERT
        verify(mMockCallback).onLoadFailed(expectedError);
        verify(mMockCallback, never()).onStatusLoaded(any());
    }

    @Test
    public void loadVehicleStatus_givenControllerReleased_shouldSkipRepositoryAndCallbacks() {
        // 1. ARRANGE
        mController.release();

        // 2. ACT
        mController.loadVehicleStatus(mMockCallback);

        // 3. ASSERT
        verify(mMockRepository, never()).fetchLatestStatus();
        verify(mMockCallback, never()).onStatusLoaded(any());
    }
}
