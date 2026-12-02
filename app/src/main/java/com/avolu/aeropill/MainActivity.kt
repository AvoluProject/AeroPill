package com.avolu.aeropill

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.avolu.aeropill.core.AeroConstants
import com.avolu.aeropill.overlay.AeroPillService
import com.avolu.aeropill.overlay.OverlayPermissionGate
import com.avolu.aeropill.ui.UiKit

/** Layar ini hanya gerbang izin. Setelah izin tersedia, aplikasi langsung masuk ke mode mengambang. */
class MainActivity : Activity() {
    private var launched = false
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (OverlayPermissionGate.canDraw(this)) {
            launchFloating()
        } else {
            renderPermissionGate()
        }
    }

    override fun onResume() {
        super.onResume()
        if (!launched && OverlayPermissionGate.canDraw(this)) launchFloating()
        if (::status.isInitialized && !launched) {
            status.text = "Izin tampil di atas aplikasi: belum aktif"
        }
    }

    private fun renderPermissionGate() {
        window.statusBarColor = UiKit.BG
        window.navigationBarColor = UiKit.BG
        val root = UiKit.column(this, 16).apply {
            setPadding(UiKit.dp(this@MainActivity, 24), UiKit.dp(this@MainActivity, 38), UiKit.dp(this@MainActivity, 24), UiKit.dp(this@MainActivity, 24))
        }
        root.addView(UiKit.text(this, "AEROWIND 2.0.2", 12f, UiKit.accent(this), true))
        root.addView(UiKit.text(this, "Ruang kerja yang\nselalu siap di layar.", 29f, android.graphics.Color.WHITE, true))
        root.addView(UiKit.text(this, "AeroWind berjalan sebagai jendela mengambang. Setelah izin diberikan, layar ini akan tertutup dan AeroWind langsung muncul di atas aplikasi lain.", 14f, UiKit.MUTED))
        val card = UiKit.card(this)
        card.addView(UiKit.text(this, "Satu izin diperlukan", 17f, android.graphics.Color.WHITE, true))
        status = UiKit.text(this, "Izin tampil di atas aplikasi: belum aktif", 13f, UiKit.MUTED).apply {
            setPadding(0, UiKit.dp(this@MainActivity, 10), 0, UiKit.dp(this@MainActivity, 12))
        }
        card.addView(status)
        card.addView(UiKit.button(this, "Aktifkan izin dan mulai", true) { openOverlaySettings() })
        root.addView(card)
        root.addView(UiKit.text(this, "Kamu bisa memindahkan dan mengubah ukuran jendela langsung dari layar. Tidak perlu membuka dashboard aplikasi penuh.", 12f, UiKit.MUTED))
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(UiKit.BG)
            addView(root, LinearLayout.LayoutParams(-1, -2))
        })
    }

    private fun openOverlaySettings() {
        val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
        runCatching { startActivity(intent) }.onFailure {
            Toast.makeText(this, "Aktifkan izin tampil di atas aplikasi melalui Setelan Android", Toast.LENGTH_LONG).show()
        }
    }

    private fun launchFloating() {
        if (launched) return
        launched = true
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), REQUEST_NOTIFICATIONS)
            return
        }
        startServiceAndExit()
    }

    private fun startServiceAndExit() {
        val intent = Intent(this, AeroPillService::class.java).setAction(AeroConstants.ACTION_START)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(intent) else startService(intent)
            finish()
        } catch (error: Exception) {
            launched = false
            Toast.makeText(this, "AeroWind gagal dimulai: ${error.message ?: "periksa izin"}", Toast.LENGTH_LONG).show()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_NOTIFICATIONS) startServiceAndExit()
    }

    companion object { private const val REQUEST_NOTIFICATIONS = 7202 }
}
