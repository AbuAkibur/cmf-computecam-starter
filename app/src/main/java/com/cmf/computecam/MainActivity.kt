package com.cmf.computecam

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.cmf.computecam.camera.LensInventory

class MainActivity : AppCompatActivity() {

    private lateinit var outputView: TextView

    private val requestPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            renderInventory(granted)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        outputView = TextView(this).apply {
            setPadding(36, 64, 36, 64)
            textSize = 14f
        }
        setContentView(ScrollView(this).apply { addView(outputView) })

        val granted = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        if (granted) {
            renderInventory(true)
        } else {
            requestPermission.launch(Manifest.permission.CAMERA)
        }
    }

    private fun renderInventory(granted: Boolean) {
        if (!granted) {
            outputView.text = "Camera permission is required to probe available lenses."
            return
        }
        val lenses = LensInventory.discover(this)
        outputView.text = buildString {
            appendLine("Detected Camera2 / Physical Lenses (${lenses.size}):")
            appendLine()
            lenses.forEach { lens ->
                appendLine("- ${lens.label} | RAW=${lens.supportsRaw} | hw=${lens.hardwareLevel}")
            }
        }
    }
}
