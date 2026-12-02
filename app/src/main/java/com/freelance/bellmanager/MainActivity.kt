package com.freelance.bellmanager

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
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

        val scrollView = ScrollView(this)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 64, 48, 64)
        }

        val title = TextView(this).apply {
            text = "Freelance Bell — 24/7 Controller"
            textSize = 22f
            setPadding(0, 0, 0, 24)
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

        val btnSelectApps = Button(this).apply {
            text = "3. Select Apps to Monitor / Alert"
            setOnClickListener {
                openAppSelectionDialog()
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

        val btnAbout = Button(this).apply {
            text = "About Builder — Shozab Raza"
            setOnClickListener {
                openAboutDialog()
            }
        }

        layout.addView(title)
        layout.addView(btnPerm)
        layout.addView(btnBattery)
        layout.addView(btnSelectApps)
        layout.addView(btnFiverrBell)
        layout.addView(btnUpworkBell)
        layout.addView(btnFreelancerBell)
        layout.addView(btnAbout)

        scrollView.addView(layout)
        setContentView(scrollView)
    }

    private fun openAppSelectionDialog() {
        val pm = packageManager
        val packages = pm.getInstalledApplications(PackageManager.GET_META_DATA)
            .filter { pm.getLaunchIntentForPackage(it.packageName) != null }
            .sortedBy { pm.getApplicationLabel(it).toString().lowercase() }

        val labels = packages.map { pm.getApplicationLabel(it).toString() }.toTypedArray()
        val pkgNames = packages.map { it.packageName }

        val prefs = getSharedPreferences("BellRules", Context.MODE_PRIVATE)
        val savedSelected = prefs.getStringSet("monitored_packages", setOf()) ?: setOf()
        val checkedItems = BooleanArray(pkgNames.size) { index ->
            savedSelected.contains(pkgNames[index])
        }

        AlertDialog.Builder(this)
            .setTitle("Select Monitored Apps")
            .setMultiChoiceItems(labels, checkedItems) { _, which, isChecked ->
                checkedItems[which] = isChecked
            }
            .setPositiveButton("Save Selection") { _, _ ->
                val updated = mutableSetOf<String>()
                for (i in pkgNames.indices) {
                    if (checkedItems[i]) {
                        updated.add(pkgNames[i])
                    }
                }
                prefs.edit().putStringSet("monitored_packages", updated).apply()
                Toast.makeText(
                    this,
                    "Saved ${updated.size} selected apps",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun openAboutDialog() {
        val aboutText = """
            Builder: Shozab Raza
            Brand: Shozab Designs

            Role:
            YouTube Thumbnail Designer | Video Editor | Graphic Designer | AI Content Creator | SEO Specialist

            About Me:
            I'm Shozab Raza, helping YouTubers, content creators, businesses, and personal brands create engaging digital content with high-CTR thumbnails, video editing, social media graphics, AI content, and YouTube SEO.

            Email:
            contact@shozabdesigns.online

            Links:
            • Website: https://shozabdesigns.online/
            • Portfolio: https://brand-arc-studio.lovable.app/portfolio
            • Instagram: https://www.instagram.com/shozab.design/
            • LinkedIn: https://www.linkedin.com/in/shozabrazadesigner/
            • Fiverr: https://www.fiverr.com/shozabraza2/
            • Facebook: https://www.facebook.com/profile.php?id=61564359150661
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("About — Shozab Raza")
            .setMessage(aboutText)
            .setPositiveButton("Close", null)
            .show()
    }
}
