package com.phantomguard

import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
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

        column.addView(label("RECENT INCIDENTS", 18f, 0xFFFF4357.toInt(), true))
        history = label("No incidents recorded yet.", 14f, 0xFFE6E6EA.toInt())
        column.addView(history)

        column.addView(label(
            "LIMITATIONS\n• Android does not expose individual lock-screen taps to ordinary apps.\n• Movement alerts cannot identify the person holding the phone.\n• Unlock events may be your own unlocks.\n• This starter does not secretly take photos; Android restricts background camera use.\n• Keep the persistent notification visible while protection is running.",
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

    private fun refresh() {
        val running = getSharedPreferences("pg_state", Context.MODE_PRIVATE)
            .getBoolean("running", false)
        val dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        val admin = dpm.isAdminActive(adminComponent)
        status.text = if (running) "PROTECTION STATUS: ACTIVE" else "PROTECTION STATUS: OFF"
        status.setTextColor(if (running) 0xFF39E58C.toInt() else 0xFFFF6575.toInt())
        toggle.text = if (running) "Disable protection" else "Enable protection"
        summary.text = "Incidents recorded: ${IncidentStore.count(this)}\nFailed-unlock monitoring: ${if (admin) "Enabled" else "Not enabled"}"
        val items = IncidentStore.read(this)
        history.text = if (items.isEmpty()) "No incidents recorded yet." else items.take(15).joinToString("\n\n")
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 100)
        }
    }
}
