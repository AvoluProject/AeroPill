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
        val view = FrameLayout(context).apply {
            background = UiKit.rounded(0xF20D111B.toInt(), 30, 0x665F6B85, 1, context)
            elevation = UiKit.dp(context, 12).toFloat()
            contentDescription = "AeroWind floating pill"
        }
        val text = UiKit.text(context, "●  AeroWind", 13f, Color.WHITE, true).apply {
            gravity = Gravity.CENTER
        }
        view.addView(text, FrameLayout.LayoutParams(-1, -1))
        label = text
        val width = expandedWidth()
        val metrics = context.resources.displayMetrics
        val savedX = preferences.pillX
        val savedY = preferences.pillY
        val maxSavedY = (metrics.heightPixels - UiKit.dp(context, 46)).coerceAtLeast(UiKit.dp(context, 8))
        val windowParams = WindowManager.LayoutParams(
            width,
            UiKit.dp(context, 46),
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = if (savedX >= 0) savedX.coerceAtMost((metrics.widthPixels - width).coerceAtLeast(0)) else (metrics.widthPixels - width) / 2
            y = if (savedY >= 0) savedY.coerceIn(UiKit.dp(context, 8), maxSavedY) else UiKit.dp(context, 22).coerceAtMost(maxSavedY)
        }
        view.setOnTouchListener { _, event -> handleTouch(view, windowParams, event) }
        try {
            windowManager.addView(view, windowParams)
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
                    val maxY = (metrics.heightPixels - UiKit.dp(context, 46)).coerceAtLeast(UiKit.dp(context, 8))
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
        label?.setTextColor(Color.WHITE)
        root?.background = UiKit.rounded(0xF20D111B.toInt(), 30, 0x665F6B85, 1, context)
        scheduleCollapse()
    }

    private fun expandedWidth(): Int = UiKit.dp(context, 154)
    private fun collapsedWidth(): Int = UiKit.dp(context, 52)

    private fun setCollapsed(value: Boolean) {
        val view = root ?: return
        val windowParams = params ?: return
        collapsed = value
        windowParams.width = if (value) collapsedWidth() else expandedWidth()
        label?.text = if (value) "●" else "●  AeroWind"
        label?.textSize = if (value) 17f else 13f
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
        if (!workspaceVisible && root != null) {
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
