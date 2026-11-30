package com.avolu.aeropill.ui

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.avolu.aeropill.data.AeroPreferences

object UiKit {
    const val BG = 0xFF090A0D.toInt()
    const val PANEL = 0xFF151821.toInt()
    const val CARD = 0xFF1C202B.toInt()
    const val CHIP = 0xFF303544.toInt()
    const val INPUT = 0xFF242936.toInt()
    const val WHITE = Color.WHITE
    const val MUTED = 0xFF9AA3B5.toInt()
    const val GOOD = 0xFF8DDEB1.toInt()
    const val WARNING = 0xFFFFC477.toInt()
    const val DANGER = 0xFFFF9999.toInt()

    fun dp(context: Context, value: Int): Int =
        (value * context.resources.displayMetrics.density + 0.5f).toInt()

    fun accent(context: Context): Int = AeroPreferences(context).accentColor

    fun rounded(color: Int, radiusDp: Int, stroke: Int = Color.TRANSPARENT, strokeWidthDp: Int = 0, context: Context? = null): GradientDrawable {
        val density = context?.resources?.displayMetrics?.density ?: 1f
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = radiusDp * density
            if (strokeWidthDp > 0) setStroke((strokeWidthDp * density).toInt().coerceAtLeast(1), stroke)
        }
    }

    fun column(context: Context, padding: Int = 0): LinearLayout = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        if (padding > 0) setPadding(dp(context, padding), dp(context, padding), dp(context, padding), dp(context, padding))
    }

    fun row(context: Context): LinearLayout = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }

    fun scroll(context: Context, child: View): ScrollView = ScrollView(context).apply {
        isFillViewport = true
        isVerticalScrollBarEnabled = false
        addView(child, FrameLayout.LayoutParams(-1, -2))
    }

    fun text(context: Context, value: String, size: Float = 14f, color: Int = WHITE, bold: Boolean = false): TextView =
        TextView(context).apply {
            text = value
            textSize = size
            setTextColor(color)
            includeFontPadding = false
            if (bold) typeface = Typeface.create("sans-serif", Typeface.BOLD)
        }

    fun title(context: Context, value: String): TextView = text(context, value, 20f, WHITE, true).apply {
        setPadding(0, 0, 0, dp(context, 5))
    }

    fun button(context: Context, value: String, primary: Boolean = false, onClick: () -> Unit): TextView =
        TextView(context).apply {
            text = value
            textSize = 13f
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
            includeFontPadding = false
            setPadding(dp(context, 12), dp(context, 11), dp(context, 12), dp(context, 11))
            setTextColor(if (primary) BG else WHITE)
            background = rounded(if (primary) accent(context) else CHIP, 13, context = context)
            isClickable = true
            isFocusable = true
            setOnClickListener { onClick() }
        }

    fun input(context: Context, hintText: String, multiline: Boolean = false): EditText = EditText(context).apply {
        hint = hintText
        textSize = 14f
        setTextColor(WHITE)
        setHintTextColor(MUTED)
        background = rounded(INPUT, 13, context = context)
        setPadding(dp(context, 13), dp(context, 10), dp(context, 13), dp(context, 10))
        if (multiline) {
            gravity = Gravity.TOP or Gravity.START
            minLines = 4
            maxLines = 12
            setSingleLine(false)
        } else {
            setSingleLine(true)
        }
    }

    fun card(context: Context): LinearLayout = column(context, 15).apply {
        background = rounded(CARD, 19, context = context)
    }

    fun gap(context: Context, heightDp: Int): View = View(context).apply {
        layoutParams = LinearLayout.LayoutParams(1, dp(context, heightDp))
    }

    fun weight(width: Int = 0, height: Int = -2, weight: Float = 1f): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(width, height, weight)
}
