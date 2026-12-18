/*
 * Copyright (C) 2026 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

#include <jni.h>

#include <android/binder_manager.h>
#include <android/binder_status.h>
#include <aidl/com/example/hardware/sampleservice/ISampleService.h>

#include <memory>
#include <string>

namespace {

using aidl::com::example::hardware::sampleservice::ISampleService;

constexpr char kDefaultInstance[] = "/default";

std::shared_ptr<ISampleService> getService() {
    const std::string serviceName = std::string(ISampleService::descriptor) + kDefaultInstance;
    ndk::SpAIBinder binder(AServiceManager_checkService(serviceName.c_str()));
    return binder.get() != nullptr ? ISampleService::fromBinder(binder) : nullptr;
}

void throwJavaException(JNIEnv* env, const char* className, const std::string& message) {
    jclass exceptionClass = env->FindClass(className);
    if (exceptionClass != nullptr) {
        env->ThrowNew(exceptionClass, message.c_str());
        env->DeleteLocalRef(exceptionClass);
    }
}

bool throwStatus(JNIEnv* env, const ndk::ScopedAStatus& status, const char* operation) {
    if (status.isOk()) {
        return false;
    }

    const std::string message = std::string(operation) + ": " + status.getDescription();
    const char* exceptionClass = status.getExceptionCode() == EX_SECURITY
            ? "java/lang/SecurityException"
            : "java/lang/IllegalStateException";
    throwJavaException(env, exceptionClass, message);
    return true;
}

}  // namespace

extern "C" JNIEXPORT jint JNICALL
Java_com_example_hardware_sampleservice_client_MainActivity_nativeReadValue(
        JNIEnv* env, jobject) {
    const std::shared_ptr<ISampleService> service = getService();
    if (service == nullptr) {
        throwJavaException(env, "java/lang/IllegalStateException",
                "Sample service is not registered.");
        return 0;
    }

    int32_t value = 0;
    const ndk::ScopedAStatus status = service->getSampleValue(&value);
    if (throwStatus(env, status, "Could not read the sample value")) {
        return 0;
    }
    return value;
}

extern "C" JNIEXPORT void JNICALL
Java_com_example_hardware_sampleservice_client_MainActivity_nativeWriteValue(
        JNIEnv* env, jobject, jint newValue) {
    const std::shared_ptr<ISampleService> service = getService();
    if (service == nullptr) {
        throwJavaException(env, "java/lang/IllegalStateException",
                "Sample service is not registered.");
        return;
    }

    const ndk::ScopedAStatus status = service->setSampleValue(newValue);
    throwStatus(env, status, "Could not write the sample value");
}
