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

plugins {
    alias(libs.plugins.android.application)
}

val aospRoot = file("../../../../../..")
val sampleServiceAidlJar = file(
    "$aospRoot/out/soong/.intermediates/hardware/sample_apex_service/" +
        "com.example.hardware.sampleservice-V1-java/android_common/javac/" +
        "com.example.hardware.sampleservice-V1-java.jar"
)
val frameworkJar = file(
    "$aospRoot/out/soong/.intermediates/frameworks/base/framework/" +
        "android_common/combined/framework.jar"
)

android {
    namespace = "com.example.hardware.sampleservice.client"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.hardware.sampleservice.client"
        minSdk = 30
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    sourceSets {
        named("main") {
            kotlin.directories.add("src/main")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(files(sampleServiceAidlJar))
    compileOnly(files(frameworkJar))
}
