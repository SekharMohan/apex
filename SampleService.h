/*
 * Copyright (C) 2026 The Android Open Source Project
 */

#pragma once

#include <aidl/com/example/hardware/sampleservice/BnSampleService.h>

namespace aidl::com::example::hardware::sampleservice {

class SampleService : public BnSampleService {
public:
    SampleService() = default;
    ~SampleService() override = default;

    ::ndk::ScopedAStatus getSampleValue(int32_t* _aidl_return) override;
    ::ndk::ScopedAStatus setSampleValue(int32_t in_value) override;

private:
    int32_t mValue{100};
};

}  // namespace aidl::com::example::hardware::sampleservice
