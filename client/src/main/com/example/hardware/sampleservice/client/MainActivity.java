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

package com.example.hardware.sampleservice.client;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    static {
        System.loadLibrary("sampleservice_client_jni");
    }

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private TextView status;
    private TextView value;
    private EditText input;

    private native int nativeReadValue();
    private native void nativeWriteValue(int newValue);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        status = new TextView(this);
        status.setText("Connect to the sample service to begin.");

        value = new TextView(this);
        value.setTextSize(24f);
        value.setGravity(Gravity.CENTER);

        input = new EditText(this);
        input.setHint("Integer value");
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER
                | android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(32, 32, 32, 32);
        content.addView(status, matchWidth());
        content.addView(value, matchWidth());
        content.addView(input, matchWidth());

        Button readButton = new Button(this);
        readButton.setText("Read value");
        readButton.setOnClickListener(view -> readValue());
        content.addView(readButton, matchWidth());

        Button writeButton = new Button(this);
        writeButton.setText("Write value");
        writeButton.setOnClickListener(view -> writeValue());
        content.addView(writeButton, matchWidth());

        setContentView(content);
    }

    private void readValue() {
        executor.execute(() -> {
            try {
                int current = nativeReadValue();
                runOnUiThread(() -> {
                    value.setText("Current value: " + current);
                    status.setText("Connected");
                });
            } catch (SecurityException e) {
                showError("Access to the sample service was denied: " + e.getMessage());
            } catch (IllegalStateException e) {
                showError(e.getMessage() != null
                        ? e.getMessage()
                        : "Could not read the sample value.");
            }
        });
    }

    private void writeValue() {
        final int newValue;
        try {
            newValue = Integer.parseInt(input.getText().toString());
        } catch (NumberFormatException e) {
            status.setText("Enter a valid integer.");
            return;
        }

        executor.execute(() -> {
            try {
                nativeWriteValue(newValue);
                runOnUiThread(() -> {
                    status.setText("Value updated.");
                    value.setText("Current value: " + newValue);
                });
            } catch (SecurityException e) {
                showError("Access to the sample service was denied: " + e.getMessage());
            } catch (IllegalStateException e) {
                showError(e.getMessage() != null
                        ? e.getMessage()
                        : "Could not write the sample value.");
            }
        });
    }

    private void showError(String message) {
        runOnUiThread(() -> status.setText(message));
    }

    private LinearLayout.LayoutParams matchWidth() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    @Override
    protected void onDestroy() {
        executor.shutdownNow();
        super.onDestroy();
    }
}
