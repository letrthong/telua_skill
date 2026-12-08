#include "ExampleVehicleHal.h"

#include <utility>

namespace aidl::android::hardware::automotive::example {

ExampleVehicleHal::ExampleVehicleHal(std::shared_ptr<IHardwareBus> hardwareBus)
    : mHardwareBus(std::move(hardwareBus)) {}

ndk::ScopedAStatus ExampleVehicleHal::setZoneTemperature(int32_t zoneId, float tempCelsius) {
    if (tempCelsius < kMinTempCelsius || tempCelsius > kMaxTempCelsius) {
        return ndk::ScopedAStatus::fromExceptionCodeWithMessage(
                EX_ILLEGAL_ARGUMENT, "Temperature out of valid range [16.0, 32.0]");
    }
    if (mHardwareBus == nullptr) {
        return ndk::ScopedAStatus::fromExceptionCodeWithMessage(
                EX_ILLEGAL_STATE, "Hardware bus not initialized");
    }

    // Perform hardware bus I/O outside mMutex to avoid blocking concurrent readers
    if (!mHardwareBus->sendZoneTemperature(zoneId, tempCelsius)) {
        return ndk::ScopedAStatus::fromServiceSpecificError(kErrBusWriteFailed);
    }

    {
        std::lock_guard<std::mutex> lock(mMutex);
        mZoneTemps[zoneId] = tempCelsius;
    }
    return ndk::ScopedAStatus::ok();
}

ndk::ScopedAStatus ExampleVehicleHal::getZoneTemperature(int32_t zoneId, float* _aidl_return) {
    if (_aidl_return == nullptr) {
        return ndk::ScopedAStatus::fromExceptionCode(EX_NULL_POINTER);
    }

    std::lock_guard<std::mutex> lock(mMutex);
    auto it = mZoneTemps.find(zoneId);
    if (it == mZoneTemps.end()) {
        return ndk::ScopedAStatus::fromExceptionCodeWithMessage(
                EX_ILLEGAL_ARGUMENT, "Unknown HVAC zoneId");
    }
    *_aidl_return = it->second;
    return ndk::ScopedAStatus::ok();
}

}  // namespace aidl::android::hardware::automotive::example
