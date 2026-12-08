#include "ExampleVehicleHal.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include <memory>

namespace aidl::android::hardware::automotive::example {
namespace {

using ::testing::Return;

class MockHardwareBus : public IHardwareBus {
public:
    MOCK_METHOD(bool, sendZoneTemperature, (int32_t zoneId, float tempCelsius), (override));
};

class ExampleVehicleHalTest : public ::testing::Test {
protected:
    void SetUp() override {
        mMockBus = std::make_shared<MockHardwareBus>();
        mHal = ndk::SharedRefBase::make<ExampleVehicleHal>(mMockBus);
    }

    std::shared_ptr<MockHardwareBus> mMockBus;
    std::shared_ptr<ExampleVehicleHal> mHal;
};

TEST_F(ExampleVehicleHalTest, SetZoneTemperature_GivenValidTemp_UpdatesCachedState) {
    // 1. ARRANGE
    constexpr int32_t kDriverZone = 1;
    constexpr float kTargetTemp = 21.5f;
    EXPECT_CALL(*mMockBus, sendZoneTemperature(kDriverZone, kTargetTemp)).WillOnce(Return(true));

    // 2. ACT
    auto setStatus = mHal->setZoneTemperature(kDriverZone, kTargetTemp);
    float actualTemp = 0.0f;
    auto getStatus = mHal->getZoneTemperature(kDriverZone, &actualTemp);

    // 3. ASSERT
    EXPECT_TRUE(setStatus.isOk());
    EXPECT_TRUE(getStatus.isOk());
    EXPECT_FLOAT_EQ(actualTemp, kTargetTemp);
}

TEST_F(ExampleVehicleHalTest, SetZoneTemperature_GivenOutOfRangeTemp_ReturnsIllegalArgument) {
    // 1. ARRANGE
    EXPECT_CALL(*mMockBus, sendZoneTemperature(::testing::_, ::testing::_)).Times(0);

    // 2. ACT
    auto status = mHal->setZoneTemperature(/*zoneId=*/1, /*tempCelsius=*/45.0f);

    // 3. ASSERT
    EXPECT_EQ(status.getExceptionCode(), EX_ILLEGAL_ARGUMENT);
}

TEST_F(ExampleVehicleHalTest, SetZoneTemperature_GivenBusFailure_ReturnsServiceSpecificError) {
    // 1. ARRANGE
    EXPECT_CALL(*mMockBus, sendZoneTemperature(1, 22.0f)).WillOnce(Return(false));

    // 2. ACT
    auto status = mHal->setZoneTemperature(/*zoneId=*/1, /*tempCelsius=*/22.0f);

    // 3. ASSERT
    EXPECT_EQ(status.getExceptionCode(), EX_SERVICE_SPECIFIC);
    EXPECT_EQ(status.getServiceSpecificError(), ExampleVehicleHal::kErrBusWriteFailed);
}

}  // namespace
}  // namespace aidl::android::hardware::automotive::example
