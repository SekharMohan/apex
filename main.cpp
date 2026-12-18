/*
 * Copyright (C) 2026 The Android Open Source Project
 */

#include <android-base/logging.h>
#include <android/binder_manager.h>
#include <android/binder_process.h>
#include "SampleService.h"

using aidl::com::example::hardware::sampleservice::SampleService;

int main() {
    android::base::InitLogging(nullptr, android::base::StderrLogger);
    LOG(INFO) << "Starting Sample Service APEX daemon...";

    ABinderProcess_setThreadPoolMaxThreadCount(4);

    std::shared_ptr<SampleService> service = ndk::SharedRefBase::make<SampleService>();

    const std::string instanceName = std::string(SampleService::descriptor) + "/default";
    binder_exception_t status = AServiceManager_addService(
        service->asBinder().get(), instanceName.c_str());

    if (status != EX_NONE) {
        LOG(ERROR) << "Failed to register SampleService! status: " << status;
        return 1;
    }

    LOG(INFO) << "SampleService registered successfully as: " << instanceName;

    ABinderProcess_startThreadPool();
    ABinderProcess_joinThreadPool();

    return 0;
}
