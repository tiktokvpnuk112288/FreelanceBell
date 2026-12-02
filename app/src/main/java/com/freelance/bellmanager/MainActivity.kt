package com.freelance.bellmanager

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private var activeAppKey = "fiverr"

    private val pickAudioLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            contentResolver.takePersistableUriPermission(it, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            getSharedPreferences("BellRules", Context.MODE_PRIVATE)
                .edit()
                .putString("${activeAppKey}_default_sound_uri", it.toString())
                .apply()
            Toast.makeText(this, "Updated bell for $activeAppKey!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 64, 48, 48)
        }

        val title = TextView(this).apply {
            text = "Freelance 24/7 Bell Controller"
            textSize = 22f
        }

        val btnPerm = Button(this).apply {
            text = "1. Grant Notification Access"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
            }
        }

        val btnBattery = Button(this).apply {
            text = "2. Disable Battery Optimization (24/7 Mode)"
            setOnClickListener {
                val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                    data = Uri.parse("package:$packageName")
                }
                startActivity(intent)
            }
        }

        val btnFiverrBell = Button(this).apply {
            text = "Import Fiverr Bell (MP3/WAV)"
            setOnClickListener {
                activeAppKey = "fiverr"
                pickAudioLauncher.launch(arrayOf("audio/*"))
            }
        }

        val btnUpworkBell = Button(this).apply {
            text = "Import Upwork Bell (MP3/WAV)"
            setOnClickListener {
                activeAppKey = "upwork"
                pickAudioLauncher.launch(arrayOf("audio/*"))
            }
        }

        val btnFreelancerBell = Button(this).apply {
            text = "Import Freelancer.com Bell (MP3/WAV)"
            setOnClickListener {
                activeAppKey = "freelancer"
                pickAudioLauncher.launch(arrayOf("audio/*"))
            }
        }

        layout.addView(title)
        layout.addView(btnPerm)
        layout.addView(btnBattery)
        layout.addView(btnFiverrBell)
        layout.addView(btnUpworkBell)
        layout.addView(btnFreelancerBell)
        setContentView(layout)
    }
}
