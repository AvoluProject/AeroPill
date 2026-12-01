package com.avolu.aeropill.overlay

import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.TextView
import com.avolu.aeropill.core.AeroConstants
import com.avolu.aeropill.core.AeroWindLogger
import com.avolu.aeropill.data.AeroPreferences
import com.avolu.aeropill.ui.UiKit
import kotlin.math.abs
import kotlin.math.roundToInt

class PillOverlay(
    private val context: Context,
    private val preferences: AeroPreferences,
    private val onExpandedTap: () -> Unit
) {
    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val handler = Handler(Looper.getMainLooper())
    private var root: FrameLayout? = null
    private var label: TextView? = null
    private var params: WindowManager.LayoutParams? = null
    private var collapsed = false
    private var workspaceVisible = false
    private var downX = 0f
    private var downY = 0f
    private var originX = 0
    private var originY = 0
    private var dragging = false
    private val collapseTask = Runnable { collapse() }

    fun show() {
        if (root != null) {
            expand()
            scheduleCollapse()
            return
        }
        val mode = preferences.floatingMode
        val view = FrameLayout(context).apply {
            background = when (mode) {
                "BUBBLE" -> UiKit.rounded(0xF20D111B.toInt(), 50, 0x665F6B85, 1, context)
                "SIDE" -> UiKit.rounded(0xF20D111B.toInt(), 18, 0x665F6B85, 1, context)
                "ISLAND" -> UiKit.rounded(0xF20D111B.toInt(), 40, 0x665F6B85, 1, context)
                "COMPACT" -> UiKit.rounded(0xF20D111B.toInt(), 22, 0x665F6B85, 1, context)
                else -> UiKit.rounded(0xF20D111B.toInt(), 30, 0x665F6B85, 1, context)
            }
            elevation = UiKit.dp(context, 12).toFloat()
            alpha = preferences.floatingOpacity / 100f
            contentDescription = "AeroWind floating ${mode.lowercase()}"
        }
        val text = UiKit.text(context, when (mode) { "BUBBLE" -> "✦"; "SIDE" -> "Aero"; "COMPACT" -> "● Aero"; else -> "●  AeroWind" }, 13f, Color.WHITE, true).apply {
            gravity = Gravity.CENTER
            if (mode == "SIDE") rotation = -90f
        }
        view.addView(text, FrameLayout.LayoutParams(-1, -1))
        label = text
        val width = expandedWidth()
        val height = floatingHeight()
        val metrics = context.resources.displayMetrics
        val savedX = preferences.pillX
        val savedY = preferences.pillY
        val maxSavedY = (metrics.heightPixels - height).coerceAtLeast(UiKit.dp(context, 8))
        val windowParams = WindowManager.LayoutParams(
            width,
            height,
            OverlayWindowType.resolve(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = if (savedX >= 0) savedX.coerceAtMost((metrics.widthPixels - width).coerceAtLeast(0)) else (metrics.widthPixels - width) / 2
            y = if (savedY >= 0) savedY.coerceIn(UiKit.dp(context, 8), maxSavedY) else UiKit.dp(context, 22).coerceAtMost(maxSavedY)
        }
        view.setOnTouchListener { _, event -> handleTouch(view, windowParams, event) }
        try {
            view.alpha = 0f
            view.scaleX = 0.86f
            view.scaleY = 0.86f
            windowManager.addView(view, windowParams)
            view.animate().alpha(preferences.floatingOpacity / 100f).scaleX(1f).scaleY(1f).setDuration(260).start()
            root = view
            params = windowParams
            collapsed = false
            AeroWindLogger.record(context, "Floating pill attached")
            scheduleCollapse()
        } catch (error: Exception) {
            AeroWindLogger.record(context, "Could not attach pill: ${error.javaClass.simpleName}")
        }
    }

    private fun handleTouch(view: View, windowParams: WindowManager.LayoutParams, event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                handler.removeCallbacks(collapseTask)
                downX = event.rawX
                downY = event.rawY
                originX = windowParams.x
                originY = windowParams.y
                dragging = false
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                val dx = (event.rawX - downX).toInt()
                val dy = (event.rawY - downY).toInt()
                if (abs(dx) > UiKit.dp(context, 5) || abs(dy) > UiKit.dp(context, 5)) dragging = true
                if (dragging) {
                    val metrics = context.resources.displayMetrics
                    windowParams.x = (originX + dx).coerceIn(0, (metrics.widthPixels - windowParams.width).coerceAtLeast(0))
                    val maxY = (metrics.heightPixels - windowParams.height).coerceAtLeast(UiKit.dp(context, 8))
                    windowParams.y = (originY + dy).coerceIn(UiKit.dp(context, 8), maxY)
                    runCatching { windowManager.updateViewLayout(view, windowParams) }
                }
                return true
            }
            MotionEvent.ACTION_UP -> {
                if (dragging) {
                    snapAndSave()
                    scheduleCollapse()
                } else if (collapsed) {
                    expand()
                    scheduleCollapse()
                } else {
                    if (preferences.hapticsEnabled) view.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY)
                    onExpandedTap()
                }
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                if (dragging) snapAndSave()
                scheduleCollapse()
                return true
            }
        }
        return true
    }

    fun setWorkspaceVisible(visible: Boolean) {
        workspaceVisible = visible
        if (visible) handler.removeCallbacks(collapseTask) else scheduleCollapse()
    }

    fun applyPreferences() {
        val view = root ?: return
        val p = params ?: return
        val mode = preferences.floatingMode
        p.width = if (collapsed) collapsedWidth() else expandedWidth()
        p.height = floatingHeight()
        view.alpha = preferences.floatingOpacity / 100f
        view.background = when (mode) {
            "BUBBLE" -> UiKit.rounded(0xF20D111B.toInt(), 50, 0x665F6B85, 1, context)
            "SIDE" -> UiKit.rounded(0xF20D111B.toInt(), 18, 0x665F6B85, 1, context)
            "ISLAND" -> UiKit.rounded(0xF20D111B.toInt(), 40, 0x665F6B85, 1, context)
            "COMPACT" -> UiKit.rounded(0xF20D111B.toInt(), 22, 0x665F6B85, 1, context)
            else -> UiKit.rounded(0xF20D111B.toInt(), 30, 0x665F6B85, 1, context)
        }
        label?.apply {
            text = if (collapsed || mode == "BUBBLE") "✦" else when (mode) { "SIDE" -> "Aero"; "COMPACT" -> "● Aero"; else -> "●  AeroWind" }
            rotation = if (mode == "SIDE") -90f else 0f
        }
        runCatching { windowManager.updateViewLayout(view, p) }
        scheduleCollapse()
    }

    private fun expandedWidth(): Int {
        val scale = preferences.floatingScale / 100f
        val base = when (preferences.floatingMode) { "BUBBLE" -> 54; "SIDE" -> 48; "ISLAND" -> 188; "COMPACT" -> 104; else -> 154 }
        return UiKit.dp(context, (base * scale).roundToInt())
    }
    private fun collapsedWidth(): Int {
        val scale = preferences.floatingScale / 100f
        return UiKit.dp(context, ((if (preferences.floatingMode == "SIDE") 42 else 52) * scale).roundToInt())
    }
    private fun floatingHeight(): Int {
        val scale = preferences.floatingScale / 100f
        val base = when (preferences.floatingMode) { "SIDE" -> 112; "BUBBLE" -> 54; else -> 46 }
        return UiKit.dp(context, (base * scale).roundToInt())
    }

    private fun setCollapsed(value: Boolean) {
        val view = root ?: return
        val windowParams = params ?: return
        collapsed = value
        windowParams.width = if (value) collapsedWidth() else expandedWidth()
        val mode = preferences.floatingMode
        label?.text = if (value) { if (mode == "BUBBLE") "✦" else "●" } else when (mode) {
            "BUBBLE" -> "✦"
            "SIDE" -> "Aero"
            "COMPACT" -> "● Aero"
            else -> "●  AeroWind"
        }
        label?.rotation = if (mode == "SIDE") -90f else 0f
        label?.textSize = if (value) 17f else 13f
        view.animate().scaleX(if (value) 0.94f else 1f).scaleY(if (value) 0.94f else 1f).setDuration(180).start()
        val maxX = (context.resources.displayMetrics.widthPixels - windowParams.width).coerceAtLeast(0)
        windowParams.x = windowParams.x.coerceIn(0, maxX)
        runCatching { windowManager.updateViewLayout(view, windowParams) }
        snapAndSave()
    }

    private fun collapse() {
        if (!workspaceVisible && root != null && !collapsed) setCollapsed(true)
    }

    private fun expand() {
        if (root != null && collapsed) setCollapsed(false)
    }

    private fun scheduleCollapse() {
        handler.removeCallbacks(collapseTask)
        if (!workspaceVisible && root != null && preferences.floatingAutoHide) {
            val delay = preferences.autoHideSeconds.coerceIn(AeroConstants.AUTO_HIDE_MIN_SECONDS, AeroConstants.AUTO_HIDE_MAX_SECONDS) * 1000L
            handler.postDelayed(collapseTask, delay)
        }
    }

    private fun snapAndSave() {
        val windowParams = params ?: return
        val view = root ?: return
        val metrics = context.resources.displayMetrics
        val maxX = (metrics.widthPixels - windowParams.width).coerceAtLeast(0)
        if (preferences.edgeSnapEnabled) {
            windowParams.x = if (windowParams.x + windowParams.width / 2 < metrics.widthPixels / 2) 0 else maxX
            runCatching { windowManager.updateViewLayout(view, windowParams) }
        }
        preferences.pillX = windowParams.x
        preferences.pillY = windowParams.y
    }

    fun destroy() {
        handler.removeCallbacksAndMessages(null)
        root?.let { runCatching { windowManager.removeView(it) } }
        root = null
        label = null
        params = null
        workspaceVisible = false
    }
}
