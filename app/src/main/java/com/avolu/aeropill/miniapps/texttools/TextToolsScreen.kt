package com.avolu.aeropill.miniapps.texttools

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.avolu.aeropill.ui.UiKit
import com.avolu.aeropill.workspace.MiniAppScreen
import java.util.Locale

class TextToolsScreen(private val context: Context) : MiniAppScreen {
    private val input = UiKit.input(context, "Masukkan teks di sini...", true)
    private val output = UiKit.text(context, "Hasil akan muncul di sini", 13f, UiKit.MUTED)
    private val stats = UiKit.text(context, "0 karakter · 0 kata", 11f, UiKit.MUTED)
    override val view: View = buildView()

    private fun buildView(): View {
        val root = UiKit.column(context, 2)
        root.addView(UiKit.title(context, "Peralatan teks"))
        root.addView(UiKit.text(context, "Ubah huruf, rapikan spasi, balik teks, dan hitung kata.", 12f, UiKit.MUTED))
        root.addView(input, LinearLayout.LayoutParams(-1, 0, 1f).apply { topMargin = UiKit.dp(context, 12) })
        stats.setPadding(0, UiKit.dp(context, 7), 0, UiKit.dp(context, 7))
        root.addView(stats)
        input.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = updateStats()
            override fun afterTextChanged(s: android.text.Editable?) = Unit
        })
        val actions = listOf(
            "HURUF BESAR" to { transform { it.uppercase(Locale.getDefault()) } },
            "huruf kecil" to { transform { it.lowercase(Locale.getDefault()) } },
            "Judul" to { transform { it.split(Regex("\\s+")).joinToString(" ") { word -> word.replaceFirstChar { c -> c.titlecase(Locale.getDefault()) } } } },
            "Rapikan" to { transform { it.trim().replace(Regex("\\s+"), " ") } },
            "Balik" to { transform { it.reversed() } }
        )
        actions.chunked(2).forEach { group ->
            val row = UiKit.row(context)
            group.forEach { (label, action) ->
                row.addView(UiKit.button(context, label, false, action), LinearLayout.LayoutParams(0, UiKit.dp(context, 40), 1f).apply { rightMargin = UiKit.dp(context, 6) })
            }
            if (group.size == 1) row.addView(TextView(context), LinearLayout.LayoutParams(0, UiKit.dp(context, 40), 1f))
            root.addView(row, LinearLayout.LayoutParams(-1, -2).apply { topMargin = UiKit.dp(context, 5) })
        }
        val copy = UiKit.button(context, "Salin hasil", true) {
            val text = output.text.toString()
            if (text.isNotBlank() && text != "Hasil akan muncul di sini") {
                val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                manager.setPrimaryClip(ClipData.newPlainText("AeroWind", text))
                Toast.makeText(context, "Hasil disalin", Toast.LENGTH_SHORT).show()
            }
        }
        root.addView(copy, LinearLayout.LayoutParams(-1, UiKit.dp(context, 42)).apply { topMargin = UiKit.dp(context, 8) })
        output.setPadding(UiKit.dp(context, 10), UiKit.dp(context, 14), UiKit.dp(context, 10), UiKit.dp(context, 14))
        output.background = UiKit.rounded(UiKit.CARD, 13, context = context)
        root.addView(output, LinearLayout.LayoutParams(-1, -2).apply { topMargin = UiKit.dp(context, 9) })
        return root
    }

    private fun transform(block: (String) -> String) {
        output.text = block(input.text.toString())
        output.setTextColor(UiKit.WHITE)
    }

    private fun updateStats() {
        val value = input.text.toString()
        val words = value.trim().takeIf { it.isNotEmpty() }?.split(Regex("\\s+"))?.size ?: 0
        stats.text = "${value.length} karakter · $words kata"
    }
}
