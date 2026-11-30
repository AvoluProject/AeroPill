package com.avolu.aeropill.miniapps.clipboard

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.view.View
import android.widget.LinearLayout
import android.widget.Toast
import com.avolu.aeropill.ui.UiKit
import com.avolu.aeropill.workspace.MiniAppScreen

class ClipboardScreen(private val context: Context) : MiniAppScreen {
    private val editor = UiKit.input(context, "Teks clipboard...", true)
    override val view: View = buildView()

    private fun buildView(): View {
        val root = UiKit.column(context, 2)
        root.addView(UiKit.title(context, "Papan klip"))
        root.addView(UiKit.text(context, "Baca atau salin teks secara manual. AeroWind tidak memantau clipboard diam-diam.", 12f, UiKit.MUTED))
        root.addView(editor, LinearLayout.LayoutParams(-1, 0, 1f).apply { topMargin = UiKit.dp(context, 13) })
        val row = UiKit.row(context)
        row.addView(UiKit.button(context, "Tempel", true) { paste() }, LinearLayout.LayoutParams(0, UiKit.dp(context, 44), 1f))
        row.addView(UiKit.button(context, "Salin", false) { copy() }, LinearLayout.LayoutParams(0, UiKit.dp(context, 44), 1f).apply { leftMargin = UiKit.dp(context, 8) })
        row.addView(UiKit.button(context, "Bersihkan", false) { editor.setText("") }, LinearLayout.LayoutParams(0, UiKit.dp(context, 44), 1f).apply { leftMargin = UiKit.dp(context, 8) })
        root.addView(row, LinearLayout.LayoutParams(-1, -2).apply { topMargin = UiKit.dp(context, 10) })
        return root
    }

    private fun paste() {
        val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val value = manager.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(context)?.toString()
        if (value.isNullOrEmpty()) Toast.makeText(context, "Clipboard kosong", Toast.LENGTH_SHORT).show()
        else editor.setText(value)
    }

    private fun copy() {
        val value = editor.text.toString()
        if (value.isBlank()) return
        val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        manager.setPrimaryClip(ClipData.newPlainText("AeroWind", value))
        Toast.makeText(context, "Teks disalin", Toast.LENGTH_SHORT).show()
    }
}
