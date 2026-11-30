package com.avolu.aeropill.miniapps.diagnostics

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.view.View
import android.widget.LinearLayout
import android.widget.Toast
import com.avolu.aeropill.core.AeroWindLogger
import com.avolu.aeropill.core.TimeFormat
import com.avolu.aeropill.ui.UiKit
import com.avolu.aeropill.workspace.MiniAppScreen

class DiagnosticsScreen(private val context: Context) : MiniAppScreen {
    override val view: View = buildView()

    private fun buildView(): View {
        val root = UiKit.column(context, 2)
        root.addView(UiKit.title(context, "Status sistem"))
        root.addView(UiKit.text(context, "Informasi perangkat dan catatan kejadian AeroWind.", 12f, UiKit.MUTED))
        val overlay = Settings.canDrawOverlays(context)
        addStatus(root, "Izin tampil di atas aplikasi", overlay)
        val notification = Build.VERSION.SDK_INT < 33 || context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        addStatus(root, "Izin notifikasi", notification)
        addInfo(root, "Android", "${Build.VERSION.RELEASE} · API ${Build.VERSION.SDK_INT}")
        addInfo(root, "Perangkat", "${Build.MANUFACTURER} ${Build.MODEL}")
        addInfo(root, "Memori proses", "${Runtime.getRuntime().totalMemory() / 1_048_576} MB terpakai dari ${Runtime.getRuntime().maxMemory() / 1_048_576} MB batas heap")
        val events = AeroWindLogger.read(context)
        root.addView(UiKit.text(context, "LOG TERBARU (${events.size})", 10f, UiKit.MUTED, true).apply {
            setPadding(0, UiKit.dp(context, 18), 0, UiKit.dp(context, 7))
        })
        events.take(20).forEach { (time, message) ->
            root.addView(UiKit.text(context, "${TimeFormat.shortDate(time)}  ·  $message", 11f, UiKit.MUTED).apply {
                setPadding(0, UiKit.dp(context, 5), 0, UiKit.dp(context, 5))
            })
        }
        root.addView(UiKit.button(context, "Salin laporan diagnostik", true) { copyReport() },
            LinearLayout.LayoutParams(-1, UiKit.dp(context, 44)).apply { topMargin = UiKit.dp(context, 14) })
        return UiKit.scroll(context, root)
    }

    private fun addStatus(root: LinearLayout, label: String, ready: Boolean) {
        root.addView(UiKit.text(context, "${if (ready) "●" else "○"}  $label: ${if (ready) "Aktif" else "Belum aktif"}", 13f,
            if (ready) UiKit.GOOD else UiKit.WARNING).apply {
            setPadding(0, UiKit.dp(context, 12), 0, 0)
        })
    }

    private fun addInfo(root: LinearLayout, label: String, value: String) {
        root.addView(UiKit.text(context, label, 10f, UiKit.MUTED, true).apply {
            setPadding(0, UiKit.dp(context, 15), 0, UiKit.dp(context, 4))
        })
        root.addView(UiKit.text(context, value, 12f, UiKit.WHITE))
    }

    private fun copyReport() {
        val events = AeroWindLogger.read(context).take(20).joinToString("\n") { "${TimeFormat.shortDate(it.first)} ${it.second}" }
        val report = "AeroWind diagnostics\nAndroid ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})\n" +
            "Device: ${Build.MANUFACTURER} ${Build.MODEL}\n" +
            "Overlay: ${Settings.canDrawOverlays(context)}\n" +
            "Recent events:\n$events"
        val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        manager.setPrimaryClip(ClipData.newPlainText("AeroWind diagnostics", report))
        Toast.makeText(context, "Laporan disalin", Toast.LENGTH_SHORT).show()
    }
}
