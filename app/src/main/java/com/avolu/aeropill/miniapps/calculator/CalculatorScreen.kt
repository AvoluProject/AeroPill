package com.avolu.aeropill.miniapps.calculator

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.avolu.aeropill.ui.UiKit
import com.avolu.aeropill.workspace.MiniAppScreen
import java.util.Locale

class CalculatorScreen(private val context: Context) : MiniAppScreen {
    private val expression = UiKit.input(context, "Contoh: (12 + 8) / 2")
    private val result = UiKit.text(context, "Hasil akan muncul di sini", 16f, UiKit.MUTED)
    private val history = UiKit.column(context)
    private var lastResult: String = ""
    override val view: LinearLayout = buildView()

    private fun buildView(): LinearLayout {
        val root = UiKit.column(context, 2)
        root.addView(UiKit.title(context, "Kalkulator pintar"))
        root.addView(UiKit.text(context, "Mendukung +  −  ×  ÷  %, pangkat, desimal, dan tanda kurung.", 12f, UiKit.MUTED))
        root.addView(expression, LinearLayout.LayoutParams(-1, UiKit.dp(context, 54)).apply { topMargin = UiKit.dp(context, 16) })
        result.setPadding(UiKit.dp(context, 4), UiKit.dp(context, 18), UiKit.dp(context, 4), UiKit.dp(context, 12))
        root.addView(result)
        val actions = UiKit.row(context)
        actions.addView(UiKit.button(context, "Hitung", true) { calculate() }, LinearLayout.LayoutParams(0, UiKit.dp(context, 46), 1f))
        actions.addView(UiKit.button(context, "Salin", false) { copyResult() }, LinearLayout.LayoutParams(0, UiKit.dp(context, 46), 1f).apply { leftMargin = UiKit.dp(context, 8) })
        actions.addView(UiKit.button(context, "Hapus", false) {
            expression.setText("")
            lastResult = ""
            result.text = "Hasil akan muncul di sini"
            result.setTextColor(UiKit.MUTED)
        }, LinearLayout.LayoutParams(0, UiKit.dp(context, 46), 1f).apply { leftMargin = UiKit.dp(context, 8) })
        root.addView(actions, LinearLayout.LayoutParams(-1, -2).apply { topMargin = UiKit.dp(context, 8) })
        root.addView(UiKit.text(context, "KEYPAD", 10f, UiKit.MUTED, true).apply {
            setPadding(UiKit.dp(context, 2), UiKit.dp(context, 18), 0, UiKit.dp(context, 7))
        })
        val keypad = UiKit.column(context, 6)
        val keys = listOf(
            listOf("C", "⌫", "(", ")"),
            listOf("7", "8", "9", "÷"),
            listOf("4", "5", "6", "×"),
            listOf("1", "2", "3", "−"),
            listOf("0", ".", "%", "+"),
            listOf("x²", "√", "π", "="),
            listOf("sin", "cos", "tan", "log"),
            listOf("ln", "abs", "^", "")
        )
        keys.forEach { line ->
            val row = UiKit.row(context)
            line.forEach { key ->
                row.addView(UiKit.button(context, key, key == "=") {
                    when (key) {
                        "C" -> { expression.setText(""); lastResult = ""; result.text = "Hasil akan muncul di sini" }
                        "⌫" -> { val e = expression.text; if (e.isNotEmpty()) e.delete(e.length - 1, e.length) }
                        "=" -> calculate()
                        "x²" -> append("^2")
                        "^" -> append("^")
                        "√" -> append("sqrt(")
                        "π" -> append("pi")
                        "sin", "cos", "tan", "log", "ln", "abs" -> append("$key(")
                        "÷" -> append("/")
                        "×" -> append("*")
                        "−" -> append("-")
                        else -> if (key.isNotEmpty()) append(key)
                    }
                }, LinearLayout.LayoutParams(0, UiKit.dp(context, 46), 1f).apply { rightMargin = UiKit.dp(context, 5) })
            }
            keypad.addView(row)
        }
        root.addView(keypad)
        root.addView(UiKit.text(context, "RIWAYAT PERHITUNGAN", 10f, UiKit.MUTED, true).apply {
            setPadding(UiKit.dp(context, 2), UiKit.dp(context, 22), 0, UiKit.dp(context, 8))
        })
        root.addView(history)
        root.addView(UiKit.gap(context, 12))
        return UiKit.scroll(context, root).let { wrapper ->
            val outer = UiKit.column(context)
            outer.addView(wrapper, LinearLayout.LayoutParams(-1, -1))
            outer
        }
    }

    private fun append(value: String) {
        val start = expression.selectionStart.coerceAtLeast(0)
        val end = expression.selectionEnd.coerceAtLeast(start)
        expression.text.replace(start, end, value)
        expression.setSelection((start + value.length).coerceAtMost(expression.text.length))
    }

    private fun calculate() {
        try {
            val value = ExpressionEvaluator.evaluate(expression.text.toString())
            lastResult = String.format(Locale.US, "%.8f", value).trimEnd('0').trimEnd('.')
            result.text = "= $lastResult"
            result.setTextColor(UiKit.accent(context))
            val item = UiKit.text(context, "${expression.text}   =   $lastResult", 12f, UiKit.WHITE)
            item.setPadding(0, UiKit.dp(context, 7), 0, UiKit.dp(context, 7))
            history.addView(item, 0)
            while (history.childCount > 8) history.removeViewAt(history.childCount - 1)
        } catch (error: Exception) {
            lastResult = ""
            result.text = error.message ?: "Periksa ekspresi yang dimasukkan"
            result.setTextColor(UiKit.DANGER)
        }
    }

    private fun copyResult() {
        if (lastResult.isBlank()) return
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("AeroWind result", lastResult))
        Toast.makeText(context, "Hasil disalin", Toast.LENGTH_SHORT).show()
    }
}
