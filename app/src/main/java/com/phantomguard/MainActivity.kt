package com.phantomguard

import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var summary: TextView
    private lateinit var history: TextView
    private lateinit var toggle: Button
    private val adminComponent by lazy { ComponentName(this, UnlockAdminReceiver::class.java) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NotificationHelper.createChannel(this)
        requestNotificationPermissionIfNeeded()
        buildUi()
        refresh()
    }

    override fun onResume() {
        super.onResume()
        if (::history.isInitialized) refresh()
    }

    private fun buildUi() {
        val scroll = ScrollView(this)
        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 36, 28, 36)
            setBackgroundColor(0xFF101116.toInt())
        }

        fun label(text: String, size: Float, color: Int, bold: Boolean = false): TextView =
            TextView(this).apply {
                this.text = text
                textSize = size
                setTextColor(color)
                if (bold) setTypeface(null, android.graphics.Typeface.BOLD)
                setPadding(0, 10, 0, 10)
            }

        column.addView(label("◉  PHANTOMGUARD", 25f, 0xFFFF4357.toInt(), true))
        column.addView(label("YOUR PHONE. YOUR PRIVACY. YOUR CONTROL.", 11f, 0xFFB9BBC5.toInt()))
        status = label("PROTECTION STATUS: OFF", 19f, 0xFFFF6575.toInt(), true)
        column.addView(status)

        summary = label("", 14f, 0xFFE6E6EA.toInt())
        column.addView(summary)

        toggle = Button(this).apply {
            text = "Enable protection"
            setOnClickListener { toggleProtection() }
        }
        column.addView(toggle, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

        val adminButton = Button(this).apply {
            text = "Enable failed-unlock monitoring"
            setOnClickListener { requestDeviceAdmin() }
        }
        column.addView(adminButton, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

        column.addView(label("INTRUDER EVIDENCE", 18f, 0xFFFF4357.toInt(), true))
        column.addView(label(
            "Use the front camera while PhantomGuard is open. Photos are saved privately on this phone and are not uploaded.",
            13f, 0xFFB9BBC5.toInt()
        ))

        val cameraButton = Button(this).apply {
            text = "Open front camera"
            setOnClickListener { openEvidenceCamera() }
        }
        column.addView(cameraButton, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

        val galleryButton = Button(this).apply {
            text = "View saved evidence"
            setOnClickListener { startActivity(Intent(this@MainActivity, EvidenceGalleryActivity::class.java)) }
        }
        column.addView(galleryButton, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

        column.addView(label("RECENT INCIDENTS", 18f, 0xFFFF4357.toInt(), true))
        history = label("No incidents recorded yet.", 14f, 0xFFE6E6EA.toInt())
        column.addView(history)

        column.addView(label(
            "IMPORTANT CAMERA LIMITATION\nA failed-PIN callback happens while the app is in the background. Android does not allow an ordinary app to start camera capture from that callback. Incident notifications include an Open evidence camera action, but someone must tap it and the camera preview will be visible. This app does not secretly photograph anyone.\n\nOTHER LIMITATIONS\n• Android does not expose individual lock-screen taps to ordinary apps.\n• Failed credential callbacks may not include biometric failures and vary by device.\n• Movement alerts cannot identify who moved the phone.\n• Unlock events may be your own unlocks.\n• Protection uses a persistent notification while active.",
            12f, 0xFFB9BBC5.toInt()
        ))

        scroll.addView(column)
        setContentView(scroll)
    }

    private fun toggleProtection() {
        val running = getSharedPreferences("pg_state", Context.MODE_PRIVATE)
            .getBoolean("running", false)
        if (running) {
            stopService(Intent(this, ProtectionService::class.java))
            getSharedPreferences("pg_state", Context.MODE_PRIVATE).edit().putBoolean("running", false).apply()
        } else {
            val intent = Intent(this, ProtectionService::class.java)
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(intent) else startService(intent)
            getSharedPreferences("pg_state", Context.MODE_PRIVATE).edit().putBoolean("running", true).apply()
        }
        refresh()
    }

    private fun requestDeviceAdmin() {
        val dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        if (!dpm.isAdminActive(adminComponent)) {
            val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
                putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent)
                putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                    "Allows PhantomGuard to receive Android's failed device-unlock callbacks. It does not let the app read your PIN.")
            }
            startActivity(intent)
        }
    }

    private fun openEvidenceCamera() {
        if (checkSelfPermission(android.Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            startActivity(Intent(this, EvidenceCameraActivity::class.java))
        } else if (Build.VERSION.SDK_INT >= 23) {
            requestPermissions(arrayOf(android.Manifest.permission.CAMERA), REQUEST_CAMERA)
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_CAMERA && grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) {
            startActivity(Intent(this, EvidenceCameraActivity::class.java))
        }
    }

    private fun refresh() {
        val running = getSharedPreferences("pg_state", Context.MODE_PRIVATE)
            .getBoolean("running", false)
        val dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        val admin = dpm.isAdminActive(adminComponent)
        status.text = if (running) "PROTECTION STATUS: ACTIVE" else "PROTECTION STATUS: OFF"
        status.setTextColor(if (running) 0xFF39E58C.toInt() else 0xFFFF6575.toInt())
        toggle.text = if (running) "Disable protection" else "Enable protection"
        summary.text = "Incidents recorded: ${IncidentStore.count(this)}\nFailed-unlock monitoring: ${if (admin) "Enabled" else "Not enabled"}\nEvidence photos saved: ${IncidentStore.readPhotos(this).size}"
        val items = IncidentStore.read(this)
        history.text = if (items.isEmpty()) "No incidents recorded yet." else items.take(15).joinToString("\n\n")
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 100)
        }
    }

    companion object {
        private const val REQUEST_CAMERA = 101
    }
}
