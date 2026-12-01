package com.avolu.aeropill

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import com.avolu.aeropill.core.AeroConstants
import com.avolu.aeropill.core.AeroWindLogger
import com.avolu.aeropill.overlay.AeroPillService
import com.avolu.aeropill.overlay.OverlayPermissionGate
import com.avolu.aeropill.ui.UiKit

class MainActivity : Activity() {
    private lateinit var permissionStatus: TextView
    private var waitingForNotificationResult = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = UiKit.BG
        window.navigationBarColor = UiKit.BG
        window.decorView.systemUiVisibility = 0
        render()
    }

    override fun onResume() {
        super.onResume()
        if (::permissionStatus.isInitialized) updatePermissionStatus()
    }

    private fun render() {
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(UiKit.BG)
        }
        val root = UiKit.column(this, 22)
        root.setPadding(UiKit.dp(this, 22), UiKit.dp(this, 28), UiKit.dp(this, 22), UiKit.dp(this, 28))
        root.addView(UiKit.text(this, "AEROWIND  /  AEROPILL", 11f, UiKit.accent(this), true))
        root.addView(UiKit.text(this, "Satu workspace.\nBanyak kemungkinan.", 31f, Color.WHITE, true).apply {
            setPadding(0, UiKit.dp(this@MainActivity, 12), 0, UiKit.dp(this@MainActivity, 8))
        })
        root.addView(UiKit.text(this,
            "Workspace mengambang dengan dashboard CSS, task board, planner, notes, focus room, web space, kalkulator, converter, dan text studio.",
            14f, UiKit.MUTED))

        val preview = UiKit.card(this).apply {
            gravity = Gravity.CENTER
            setPadding(UiKit.dp(this@MainActivity, 18), UiKit.dp(this@MainActivity, 25), UiKit.dp(this@MainActivity, 18), UiKit.dp(this@MainActivity, 25))
        }
        preview.addView(UiKit.text(this, "●  AeroWind                                  ⋯", 14f, Color.WHITE, true).apply {
            gravity = Gravity.CENTER
            background = UiKit.rounded(0xFF07090E.toInt(), 30, 0x665F6B85, 1, this@MainActivity)
            setPadding(UiKit.dp(this@MainActivity, 18), UiKit.dp(this@MainActivity, 15), UiKit.dp(this@MainActivity, 18), UiKit.dp(this@MainActivity, 15))
        }, LinearLayout.LayoutParams(-1, -2))
        preview.addView(UiKit.text(this, "RESPONSIVE UI  ·  LOCAL WORKSPACE  ·  QUICK TOOLS", 9f, UiKit.MUTED, true).apply {
            gravity = Gravity.CENTER
            setPadding(0, UiKit.dp(this@MainActivity, 15), 0, 0)
        })
        root.addView(preview)

        val permissionCard = UiKit.card(this)
        permissionCard.addView(UiKit.text(this, "Akses yang dibutuhkan", 17f, Color.WHITE, true))
        permissionStatus = UiKit.text(this, "Memeriksa izin...", 13f, UiKit.MUTED)
        permissionStatus.setPadding(0, UiKit.dp(this, 9), 0, UiKit.dp(this, 13))
        permissionCard.addView(permissionStatus)
        permissionCard.addView(UiKit.button(this, "Aktifkan izin overlay", false) { openOverlaySettings() })
        root.addView(permissionCard)

        val workspace = UiKit.card(this)
        workspace.addView(UiKit.text(this, "Mulai workspace", 17f, Color.WHITE, true))
        workspace.addView(UiKit.text(this,
            "Floating handle akan muncul di atas aplikasi lain. Seret untuk memindahkan, ketuk handle untuk membuka workspace, lalu jelajahi modul lewat sidebar.",
            13f, UiKit.MUTED).apply { setPadding(0, UiKit.dp(this@MainActivity, 8), 0, UiKit.dp(this@MainActivity, 14)) })
        workspace.addView(UiKit.button(this, "Jalankan AeroWind", true) { startAeroWind() })
        workspace.addView(UiKit.button(this, "Hentikan AeroWind", false) { stopAeroWind() },
            LinearLayout.LayoutParams(-1, UiKit.dp(this, 46)).apply { topMargin = UiKit.dp(this@MainActivity, 8) })
        root.addView(workspace)

        val featureCard = UiKit.card(this)
        featureCard.addView(UiKit.text(this, "AeroWind 2.0.0 workspace", 17f, Color.WHITE, true))
        listOf(
            "Web space dengan pencarian dan daftar tautan tersimpan",
            "Kalkulator ekspresi dengan parser aman",
            "Notes multi-dokumen dengan autosave lokal",
            "Focus room, Pomodoro timer, dan stopwatch",
            "Converter panjang, massa, suhu, dan penyimpanan digital",
            "Clipboard shelf dan Text Studio",
            "Task board, planner, pengaturan pill, dan diagnostics"
        ).forEach { item ->
            featureCard.addView(UiKit.text(this, "•  $item", 12f, UiKit.MUTED).apply {
                setPadding(0, UiKit.dp(this@MainActivity, 7), 0, 0)
            })
        }
        root.addView(featureCard)
        root.addView(UiKit.text(this, "AEROWIND 2.0.0  ·  ANDROID 7.0+", 10f, 0xFF646D7D.toInt(), true).apply {
            gravity = Gravity.CENTER
            setPadding(0, UiKit.dp(this@MainActivity, 12), 0, 0)
        })
        scroll.addView(root)
        setContentView(scroll)
        updatePermissionStatus()
    }

    private fun updatePermissionStatus() {
        val overlay = OverlayPermissionGate.canDraw(this)
        val notification = Build.VERSION.SDK_INT < 33 || checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        permissionStatus.text = "${if (overlay) "●" else "○"} Overlay: ${if (overlay) "aktif" else "perlu diaktifkan"}\n" +
            "${if (notification) "●" else "○"} Notifikasi: ${if (notification) "aktif" else "belum diizinkan"}"
        permissionStatus.setTextColor(if (overlay && notification) UiKit.GOOD else UiKit.WARNING)
    }

    private fun openOverlaySettings() {
        val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
        runCatching { startActivity(intent) }.onFailure {
            Toast.makeText(this, "Buka izin Tampil di atas aplikasi dari Setelan Android", Toast.LENGTH_LONG).show()
        }
    }

    private fun startAeroWind() {
        if (!OverlayPermissionGate.canDraw(this)) {
            openOverlaySettings()
            Toast.makeText(this, "Aktifkan izin overlay, lalu tekan Jalankan lagi", Toast.LENGTH_LONG).show()
            return
        }
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            waitingForNotificationResult = true
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), REQUEST_NOTIFICATIONS)
            return
        }
        launchService()
    }

    private fun launchService() {
        val intent = Intent(this, AeroPillService::class.java).setAction(AeroConstants.ACTION_START)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(intent) else startService(intent)
            AeroWindLogger.record(this, "User started AeroWind")
            Toast.makeText(this, "AeroWind siap digunakan", Toast.LENGTH_SHORT).show()
        } catch (error: Exception) {
            AeroWindLogger.record(this, "Start failed: ${error.javaClass.simpleName}")
            Toast.makeText(this, "AeroWind gagal dimulai: ${error.message ?: "periksa izin"}", Toast.LENGTH_LONG).show()
        }
    }

    private fun stopAeroWind() {
        stopService(Intent(this, AeroPillService::class.java))
        Toast.makeText(this, "AeroWind dihentikan", Toast.LENGTH_SHORT).show()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_NOTIFICATIONS && waitingForNotificationResult) {
            waitingForNotificationResult = false
            // Android can run a foreground service even when drawer notifications are denied.
            // Start continues; the persistent service entry remains visible in system task controls.
            if (grantResults.firstOrNull() != PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Notifikasi ditolak. AeroWind tetap mencoba berjalan.", Toast.LENGTH_LONG).show()
            }
            launchService()
        }
    }

    companion object {
        private const val REQUEST_NOTIFICATIONS = 7202
    }
}
