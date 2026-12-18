/*
 * Copyright (C) 2026 The Android Open Source Project
 */

#include "SampleService.h"
#include <android-base/logging.h>

namespace aidl::com::example::hardware::sampleservice {

::ndk::ScopedAStatus SampleService::getSampleValue(int32_t* _aidl_return) {
    *_aidl_return = mValue;
    LOG(INFO) << "SampleService::getSampleValue called, value: " << mValue;
    return ::ndk::ScopedAStatus::ok();
}

::ndk::ScopedAStatus SampleService::setSampleValue(int32_t in_value) {
    mValue = in_value;
    LOG(INFO) << "SampleService::setSampleValue called, set to: " << in_value;
    return ::ndk::ScopedAStatus::ok();
}

}  // namespace aidl::com::example::hardware::sampleservice
