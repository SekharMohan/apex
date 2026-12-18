# Sample Android Updatable Vendor APEX Service

A complete, production-ready reference implementation of an **Updatable Vendor APEX HAL** for Android 15 (Android Automotive / Platform).

This repository demonstrates how to build, package, deploy, and upgrade an AIDL-based C++ Hardware Abstraction Layer (HAL) daemon inside a standalone, updatable APEX package (`.apex`). The sample client keeps its Android UI in a thin Java activity and performs Binder IPC through a C++ JNI library.

---

## 🏗️ Architecture & Features

* **Updatable Vendor APEX:** Packaged using `updatable: true` and `min_sdk_version: "30"`, enabling standalone updates without rebuilding full system images.
* **AIDL Interface:** VINTF-stable AIDL (`com.example.hardware.sampleservice`) with frozen API hash checking.
* **Native C++ Daemon:** High-performance native service using `libbinder_ndk` (`vendor.example.hardware.sampleservice-service`).
* **Bundled SELinux Policy:** Self-contained SELinux policies (`sepolicy/`) and file contexts packaged directly inside the APEX.
* **VINTF Compatibility:** Complete VINTF manifest (`sample_service.xml`) and Framework Compatibility Matrix (`sample_service_fcm.xml`).
* **C++ Client Library:** JNI-backed native client (`sampleservice_client_jni`) performs AIDL Binder IPC with the APEX daemon.
* **Android Client App:** A thin Java activity (`sampleservice_client`) provides the read/write demo UI while native C++ handles service calls.

---

## 📁 Repository Structure

```text
.
├── Android.bp                  # Soong build definitions for AIDL, C++ daemon/client, APEX, & App
├── apex_file_contexts          # SELinux file contexts inside the APEX
├── apex_manifest.json          # APEX package manifest (name & version)
├── sample_service.rc           # Init script for starting the daemon on boot
├── sample_service.xml          # VINTF device manifest entry
├── sample_service_fcm.xml      # Framework Compatibility Matrix (FCM) entry
├── SampleService.h             # C++ Service implementation header
├── SampleService.cpp           # C++ Service implementation
├── main.cpp                    # Native daemon entry point & ServiceManager registration
├── com/example/hardware/sampleservice/
│   └── ISampleService.aidl     # AIDL interface definition
├── aidl_api/                   # Frozen AIDL API signature dumps & hashes
├── sepolicy/                   # Embedded SELinux policy rules (*.te & service_contexts)
├── client/src/main/cpp/        # C++ JNI client for AIDL Binder calls
└── client/src/main/            # Java Android client UI
```

---

## 🛠️ Building

Build the APEX target using **Soong** inside an AOSP environment:

```bash
# 1. Initialize environment
source build/envsetup.sh
lunch <your_device_target>-userdebug

# 2. Build the APEX package
m apex_sampleservice

# 3. (Optional) Build the client app
m sampleservice_client
```

---

## 🚀 Deployment & Updates

### Option A: Installing via ADB (Updatable APEX)

```bash
# Push and install the built APEX artifact
adb install out/target/product/<device>/vendor/apex/apex_sampleservice.apex

# Reboot to activate the updated APEX
adb reboot
```

### Option B: Pushing directly to `/vendor/apex/` (Rooted Device)

```bash
adb root
adb remount
adb push out/target/product/<device>/vendor/apex/apex_sampleservice.apex /vendor/apex/
adb reboot
```

---

## 🔍 Verification

After the device reboots, verify that the APEX service is active and running:

1. **Check Active APEX Packages:**
   ```bash
   adb shell cmd apexservice getActivePackages | grep sampleservice
   ```

2. **Verify Daemon Process:**
   ```bash
   adb shell ps -A | grep sampleservice
   ```

3. **Check ServiceManager Registration:**
   ```bash
   adb shell service check com.example.hardware.sampleservice.ISampleService/default
   ```

---

## 🧪 Testing with the Client App

Launch the client application to test AIDL communication:

```bash
adb shell am start -n com.example.hardware.sampleservice.client/.MainActivity
```

---

## 📄 License

```text
Copyright (C) 2026 The Android Open Source Project

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

     http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
```
