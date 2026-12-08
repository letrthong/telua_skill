#pragma once

#include <aidl/android/hardware/automotive/example/BnExampleVehicleHal.h>

#include <memory>
#include <mutex>
#include <unordered_map>

namespace aidl::android::hardware::automotive::example {

/**
 * Pure virtual hardware bus boundary (CAN / SPI / VHAL socket) for unit test mocking.
 */
class IHardwareBus {
public:
    virtual ~IHardwareBus() = default;
    virtual bool sendZoneTemperature(int32_t zoneId, float tempCelsius) = 0;
};

/**
 * Testable AIDL HAL implementation with constructor-injected IHardwareBus.
 */
class ExampleVehicleHal : public BnExampleVehicleHal {
public:
    static constexpr float kMinTempCelsius = 16.0f;
    static constexpr float kMaxTempCelsius = 32.0f;
    static constexpr int32_t kErrBusWriteFailed = -1;

    explicit ExampleVehicleHal(std::shared_ptr<IHardwareBus> hardwareBus);

    ndk::ScopedAStatus setZoneTemperature(int32_t zoneId, float tempCelsius) override;
    ndk::ScopedAStatus getZoneTemperature(int32_t zoneId, float* _aidl_return) override;

private:
    std::shared_ptr<IHardwareBus> mHardwareBus;
    std::mutex mMutex;
    std::unordered_map<int32_t, float> mZoneTemps;
};

}  // namespace aidl::android::hardware::automotive::example
