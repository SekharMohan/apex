package com.example.hardware.sampleservice;

@VintfStability
interface ISampleService {
    int getSampleValue();
    void setSampleValue(in int value);
}
