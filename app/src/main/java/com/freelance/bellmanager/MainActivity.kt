
package com.freelance.bellmanager

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private var activeAppKey = "fiverr"
    private lateinit var selectedSummary: TextView

    private val prefs by lazy {
        getSharedPreferences("BellRules", Context.MODE_PRIVATE)
    }

    private val pickAudioLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            try {
                contentResolver.takePersistableUriPermission(
                    it,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )

                prefs.edit()
                    .putString("${activeAppKey}_default_sound_uri", it.toString())
                    .apply()

                Toast.makeText(
                    this,
                    "$activeAppKey bell updated successfully!",
                    Toast.LENGTH_LONG
                ).show()

            } catch (e: Exception) {
                Toast.makeText(this, "Unable to save audio file", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        createDashboard()
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun cardBackground(): GradientDrawable {
        return GradientDrawable().apply {
            setColor(Color.WHITE)
            cornerRadius = dp(18).toFloat()
            setStroke(dp(1), Color.rgb(226, 232, 240))
        }
    }

    private fun createText(
        value: String,
        size: Float,
        color: Int,
        bold: Boolean = false
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(null, Typeface.BOLD)
        }
    }

    private fun createButton(
        label: String,
        backgroundColor: Int,
        textColor: Int = Color.WHITE,
        action: () -> Unit
    ): Button {
        return Button(this).apply {
            text = label
            setTextColor(textColor)
            textSize = 14f
            isAllCaps = false
            background = GradientDrawable().apply {
                setColor(backgroundColor)
                cornerRadius = dp(12).toFloat()
            }
            setOnClickListener { action() }
        }
    }

    private fun addCard(
        parent: LinearLayout,
        heading: String,
        description: String? = null
    ): LinearLayout {

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(18))
            background = cardBackground()
        }

        card.addView(
            createText(heading, 18f, Color.rgb(15, 23, 42), true)
        )

        if (description != null) {
            val desc = createText(
                description,
                13f,
                Color.rgb(100, 116, 139)
            )
            desc.setPadding(0, dp(6), 0, dp(12))
            card.addView(desc)
        }

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        params.bottomMargin = dp(16)

        parent.addView(card, params)
        return card
    }

    private fun addButton(
        parent: LinearLayout,
        label: String,
        action: () -> Unit
    ) {
        val button = createButton(
            label,
            Color.rgb(15, 118, 110),
            action = action
        )

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            dp(52)
        )
        params.bottomMargin = dp(10)
        parent.addView(button, params)
    }

    private fun createDashboard() {

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(248, 250, 252))
        }

        val scroll = ScrollView(this)

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(24), dp(18), dp(30))
        }

        // HEADER
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(24))
            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(
                    Color.rgb(15, 118, 110),
                    Color.rgb(13, 90, 100)
                )
            ).apply {
                cornerRadius = dp(20).toFloat()
            }
        }

        header.addView(
            createText("FREELANCE BELL", 12f, Color.WHITE, true)
        )

        val title = createText(
            "Control Your Notifications",
            23f,
            Color.WHITE,
            true
        )
        title.setPadding(0, dp(10), 0, dp(6))
        header.addView(title)

        header.addView(
            createText(
                "Your freelance alerts, your custom sounds.",
                13f,
                Color.WHITE
            )
        )

        content.addView(header)

        // APP SELECTION
        val appCard = addCard(
            content,
            "App Monitoring",
            "Choose which installed applications you want to monitor."
        )

        selectedSummary = createText(
            "Selected apps: 0",
            14f,
            Color.rgb(15, 118, 110),
            true
        )
        selectedSummary.setPadding(0, 0, 0, dp(12))
        appCard.addView(selectedSummary)

        addButton(appCard, "Select Installed Apps") {
            openAppSelectionDialog()
        }

        // PERMISSIONS
        val permissionCard = addCard(
            content,
            "Notification Setup",
            "Configure the permissions required for notification monitoring."
        )

        addButton(permissionCard, "Grant Notification Access") {
            startActivity(
                Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
            )
        }

        addButton(permissionCard, "Battery Optimization Settings") {
            try {
                startActivity(
                    Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                        data = Uri.parse("package:$packageName")
                    }
                )
            } catch (e: Exception) {
                startActivity(
                    Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                )
            }
        }

        // CUSTOM SOUNDS
        val soundCard = addCard(
            content,
            "Custom Notification Sounds",
            "Import a separate audio file for each supported freelance platform."
        )

        addButton(soundCard, "Import Fiverr Bell (MP3/WAV)") {
            selectSound("fiverr")
        }

        addButton(soundCard, "Import Upwork Bell (MP3/WAV)") {
            selectSound("upwork")
        }

        addButton(soundCard, "Import Freelancer Bell (MP3/WAV)") {
            selectSound("freelancer")
        }

        // PROFILE
        val profileCard = addCard(
            content,
            "Developer Profile",
            "Designed and developed by Shozab Raza."
        )

        addButton(profileCard, "About Shozab Designs") {
            openAboutDialog()
        }

        addButton(profileCard, "Visit Website") {
            openLink("https://shozabdesigns.online/")
        }

        addButton(profileCard, "View Portfolio") {
            openLink("https://shozabdesigns.online/")
        }

        addButton(profileCard, "Fiverr Profile") {
            openLink("https://www.fiverr.com/shozabraza2/")
        }

        addButton(profileCard, "Instagram") {
            openLink("https://www.instagram.com/shozab.design/")
        }

        addButton(profileCard, "LinkedIn") {
            openLink("https://www.linkedin.com/in/shozabrazadesigner/")
        }

        val footer = createText(
            "FREELANCE BELL CONTROL • VERSION 2",
            11f,
            Color.GRAY,
            true
        )
        footer.gravity = Gravity.CENTER
        footer.setPadding(0, dp(12), 0, dp(10))
        content.addView(footer)

        scroll.addView(content)
        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        setContentView(root)
        updateSelectedSummary()
    }

    private fun selectSound(key: String) {
        activeAppKey = key
        pickAudioLauncher.launch(arrayOf("audio/*"))
    }

    private fun updateSelectedSummary() {
        val selected = prefs.getStringSet(
            "monitored_packages",
            emptySet()
        ) ?: emptySet()

        selectedSummary.text = "Selected apps: ${selected.size}"
    }

    private fun openAppSelectionDialog() {

        val pm = packageManager

        // Include all visible installed applications,
        // not only applications with launcher icons.
        val packages = try {
            pm.getInstalledApplications(PackageManager.GET_META_DATA)
        } catch (e: Exception) {
            Toast.makeText(this, "Unable to load applications", Toast.LENGTH_LONG).show()
            return
        }

        val appItems = packages.map { app ->
            val label = try {
                pm.getApplicationLabel(app).toString()
            } catch (e: Exception) {
                app.packageName
            }

            Pair(label, app.packageName)
        }.distinctBy { it.second }
            .sortedBy { it.first.lowercase() }

        val labels = appItems.map {
            "${it.first} (${it.second})"
        }.toTypedArray()

        val packageNames = appItems.map { it.second }

        val saved = prefs.getStringSet(
            "monitored_packages",
            emptySet()
        )?.toMutableSet() ?: mutableSetOf()

        val checked = BooleanArray(packageNames.size) { index ->
            saved.contains(packageNames[index])
        }

        AlertDialog.Builder(this)
            .setTitle("Select Installed Applications (${appItems.size})")
            .setMultiChoiceItems(labels, checked) { _, which, isChecked ->
                checked[which] = isChecked
            }
            .setPositiveButton("Save Selection") { _, _ ->

                val updated = mutableSetOf<String>()

                for (i in packageNames.indices) {
                    if (checked[i]) {
                        updated.add(packageNames[i])
                    }
                }

                prefs.edit()
                    .putStringSet("monitored_packages", updated)
                    .apply()

                updateSelectedSummary()

                Toast.makeText(
                    this,
                    "${updated.size} applications selected",
                    Toast.LENGTH_LONG
                ).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun openLink(url: String) {
        try {
            startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(url))
            )
        } catch (e: Exception) {
            Toast.makeText(this, "Unable to open link", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openAboutDialog() {

        val aboutText = """
            Developer: Shozab Raza
            Brand: Shozab Designs

            YouTube Thumbnail Designer
            Video Editor
            Graphic Designer
            AI Content Creator
            SEO Specialist

            Email:
            contact@shozabdesigns.online

            Website:
            https://shozabdesigns.online/

            Portfolio:
            https://shozabdesigns.online/
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("About Shozab Designs")
            .setMessage(aboutText)
            .setPositiveButton("Close", null)
            .show()
    }
}
