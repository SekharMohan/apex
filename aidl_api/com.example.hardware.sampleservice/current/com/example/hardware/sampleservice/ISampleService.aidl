/*
 * Copyright (C) 2026 The Android Open Source Project
 */

package com.example.hardware.sampleservice;

@VintfStability
interface ISampleService {
  int getSampleValue();
  void setSampleValue(in int value);
}
