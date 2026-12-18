package com.example.hardware.sampleservice.client

import android.app.Activity
import android.os.Bundle
import android.os.RemoteException
import android.os.ServiceManager
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import com.example.hardware.sampleservice.ISampleService
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private val executor: ExecutorService = Executors.newSingleThreadExecutor()
    private lateinit var status: TextView
    private lateinit var value: TextView
    private lateinit var input: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        status = TextView(this).apply {
            text = "Connect to the sample service to begin."
        }
        value = TextView(this).apply {
            textSize = 24f
            gravity = Gravity.CENTER
        }
        input = EditText(this).apply {
            hint = "Integer value"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or
                android.text.InputType.TYPE_NUMBER_FLAG_SIGNED
        }

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
            addView(status, matchWidth())
            addView(value, matchWidth())
            addView(input, matchWidth())
            addView(Button(this@MainActivity).apply {
                text = "Read value"
                setOnClickListener { readValue() }
            }, matchWidth())
            addView(Button(this@MainActivity).apply {
                text = "Write value"
                setOnClickListener { writeValue() }
            }, matchWidth())
        }
        setContentView(content)
    }

    private fun readValue() {
        executor.execute {
            try {
                val current = getService().getSampleValue()
                runOnUiThread {
                    value.text = "Current value: $current"
                    status.text = "Connected"
                }
            } catch (e: ServiceUnavailableException) {
                showError(e.message ?: "Sample service is unavailable.")
            } catch (e: RemoteException) {
                showError("Could not read the sample value: ${e.message}")
            } catch (e: SecurityException) {
                showError("Access to the sample service was denied: ${e.message}")
            }
        }
    }

    private fun writeValue() {
        val newValue = input.text.toString().toIntOrNull()
        if (newValue == null) {
            status.text = "Enter a valid integer."
            return
        }

        executor.execute {
            try {
                getService().setSampleValue(newValue)
                runOnUiThread {
                    status.text = "Value updated."
                    value.text = "Current value: $newValue"
                }
            } catch (e: ServiceUnavailableException) {
                showError(e.message ?: "Sample service is unavailable.")
            } catch (e: RemoteException) {
                showError("Could not write the sample value: ${e.message}")
            } catch (e: SecurityException) {
                showError("Access to the sample service was denied: ${e.message}")
            }
        }
    }

    private fun getService(): ISampleService {
        val binder = ServiceManager.checkService(SERVICE_NAME)
            ?: throw ServiceUnavailableException("Sample service is not registered.")
        return ISampleService.Stub.asInterface(binder)
            ?: throw ServiceUnavailableException("Could not connect to the sample service.")
    }

    private fun showError(message: String) {
        runOnUiThread {
            status.text = message
        }
    }

    private fun matchWidth() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT,
    )

    override fun onDestroy() {
        executor.shutdownNow()
        super.onDestroy()
    }

    private class ServiceUnavailableException(message: String) : Exception(message)

    private companion object {
        val SERVICE_NAME = "${ISampleService.DESCRIPTOR}/default"
    }
}
