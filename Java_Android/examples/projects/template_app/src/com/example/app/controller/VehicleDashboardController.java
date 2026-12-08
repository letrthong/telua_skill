package com.example.app.controller;

import com.example.app.data.VehicleRepository;
import com.example.app.model.VehicleStatusDto;

import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Testable HMI controller demonstrating:
 * 1. Constructor Dependency Injection (no public getters/setters for test mocking).
 * 2. Offloading IPC/IO onto an injectable background Executor (ANR prevention).
 * 3. Dispatching UI callbacks onto an injectable MainThreadDispatcher.
 * 4. Idempotent release() guarding against late callbacks after teardown.
 */
public class VehicleDashboardController {

    /**
     * Abstraction over Android Handler(Looper.getMainLooper()) for deterministic JVM unit testing.
     */
    public interface MainThreadDispatcher {
        void post(Runnable task);
    }

    public interface ViewCallback {
        void onStatusLoaded(VehicleStatusDto status);
        void onLoadFailed(Throwable error);
    }

    private final VehicleRepository mRepository;
    private final Executor mBackgroundExecutor;
    private final MainThreadDispatcher mMainDispatcher;
    private final AtomicBoolean mIsReleased = new AtomicBoolean(false);

    public VehicleDashboardController(
            VehicleRepository repository,
            Executor backgroundExecutor,
            MainThreadDispatcher mainDispatcher) {
        this.mRepository = Objects.requireNonNull(repository, "repository cannot be null");
        this.mBackgroundExecutor = Objects.requireNonNull(backgroundExecutor, "backgroundExecutor cannot be null");
        this.mMainDispatcher = Objects.requireNonNull(mainDispatcher, "mainDispatcher cannot be null");
    }

    public void loadVehicleStatus(ViewCallback callback) {
        Objects.requireNonNull(callback, "callback cannot be null");
        if (mIsReleased.get()) {
            return;
        }
        mBackgroundExecutor.execute(() -> executeLoad(callback));
    }

    public void release() {
        mIsReleased.set(true);
    }

    private void executeLoad(ViewCallback callback) {
        try {
            VehicleStatusDto status = mRepository.fetchLatestStatus();
            dispatchIfActive(() -> callback.onStatusLoaded(status));
        } catch (RuntimeException e) {
            dispatchIfActive(() -> callback.onLoadFailed(e));
        }
    }

    private void dispatchIfActive(Runnable uiTask) {
        if (!mIsReleased.get()) {
            mMainDispatcher.post(() -> {
                if (!mIsReleased.get()) {
                    uiTask.run();
                }
            });
        }
    }
}
