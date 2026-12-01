package com.avolu.aeropill.overlay

import android.content.Context
import android.graphics.PixelFormat
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView
import com.avolu.aeropill.core.AeroWindLogger
import com.avolu.aeropill.data.AeroPreferences
import com.avolu.aeropill.ui.UiKit
import com.avolu.aeropill.workspace.MiniAppFactory
import com.avolu.aeropill.workspace.MiniAppScreen
import com.avolu.aeropill.workspace.WorkspaceTab

class WorkspaceOverlay(
    private val context: Context,
    private val preferences: AeroPreferences,
    private val factory: MiniAppFactory,
    private val onClosed: () -> Unit
) {
    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val screens = mutableMapOf<WorkspaceTab, MiniAppScreen>()
    private var root: LinearLayout? = null
    private var content: FrameLayout? = null
    private var activeScreen: MiniAppScreen? = null
    private var windowParams: WindowManager.LayoutParams? = null
    private var currentTab = WorkspaceTab.fromName(preferences.lastTab)

    fun isShowing(): Boolean = root != null

    fun show(): Boolean {
        if (root != null) {
            showTab(currentTab)
            return true
        }
        val container = UiKit.column(context, 15).apply {
            background = UiKit.rounded(UiKit.PANEL, 26, 0x554B5366, 1, context)
            elevation = UiKit.dp(context, 20).toFloat()
        }
        val header = UiKit.row(context)
        val brand = UiKit.column(context)
        brand.addView(UiKit.text(context, "AEROWIND", 10f, UiKit.accent(context), true))
        brand.addView(UiKit.text(context, "Ruang kerja mini", 17f, UiKit.WHITE, true).apply {
            setPadding(0, UiKit.dp(context, 4), 0, 0)
        })
        header.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(UiKit.button(context, "×", false) { close() },
            LinearLayout.LayoutParams(UiKit.dp(context, 42), UiKit.dp(context, 40)))
        container.addView(header)

        val tabScroll = HorizontalScrollView(context).apply {
            isHorizontalScrollBarEnabled = false
            isFillViewport = false
        }
        val tabRow = UiKit.row(context)
        WorkspaceTab.entries.forEach { tab ->
            val button = UiKit.button(context, "${tab.glyph}  ${tab.label}", tab == currentTab) { showTab(tab) }
            tabRow.addView(button, LinearLayout.LayoutParams(-2, UiKit.dp(context, 38)).apply {
                rightMargin = UiKit.dp(context, 6)
            })
        }
        tabScroll.addView(tabRow)
        container.addView(tabScroll, LinearLayout.LayoutParams(-1, -2))

        val divider = View(context).apply { setBackgroundColor(0xFF3A4050.toInt()) }
        container.addView(divider, LinearLayout.LayoutParams(-1, UiKit.dp(context, 1)))
        val frame = FrameLayout(context)
        container.addView(frame, LinearLayout.LayoutParams(-1, 0, 1f))

        val metrics = context.resources.displayMetrics
        val width = (metrics.widthPixels - UiKit.dp(context, 24)).coerceAtLeast(UiKit.dp(context, 260))
        val maxHeight = (metrics.heightPixels - UiKit.dp(context, 36)).coerceAtLeast(UiKit.dp(context, 280))
        val height = (metrics.heightPixels * preferences.panelHeightPercent / 100)
            .coerceIn(UiKit.dp(context, 280).coerceAtMost(maxHeight), maxHeight)
        val params = WindowManager.LayoutParams(
            width,
            height,
            OverlayWindowType.resolve(),
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.CENTER
            softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
        }

        return try {
            container.alpha = 0f
            container.translationY = UiKit.dp(context, 18).toFloat()
            windowManager.addView(container, params)
            container.animate().alpha(1f).translationY(0f).setDuration(240).start()
            root = container
            content = frame
            windowParams = params
            AeroWindLogger.record(context, "Workspace opened")
            showTab(currentTab)
            true
        } catch (error: Exception) {
            // Remove a partially attached window and reset references before allowing retry.
            runCatching { windowManager.removeView(container) }
            root = null
            content = null
            windowParams = null
            activeScreen = null
            AeroWindLogger.record(context, "Workspace attach failed: ${error.javaClass.simpleName}")
            false
        }
    }

    private fun showTab(tab: WorkspaceTab) {
        val frame = content ?: return
        activeScreen?.onHidden()
        currentTab = tab
        preferences.lastTab = tab.name
        val screen = screens.getOrPut(tab) { factory.create(tab) }
        (screen.view.parent as? android.view.ViewGroup)?.removeView(screen.view)
        frame.removeAllViews()
        screen.view.alpha = 0f
        screen.view.translationY = UiKit.dp(context, 8).toFloat()
        frame.addView(screen.view, FrameLayout.LayoutParams(-1, -1))
        screen.view.animate().alpha(1f).translationY(0f).setDuration(180).start()
        activeScreen = screen
        screen.onShown()
        updateTabSelection()
    }

    private fun updateTabSelection() {
        val container = root ?: return
        val scroll = container.getChildAt(1) as? HorizontalScrollView ?: return
        val row = scroll.getChildAt(0) as? LinearLayout ?: return
        WorkspaceTab.entries.forEachIndexed { index, tab ->
            val button = row.getChildAt(index) as? TextView ?: return@forEachIndexed
            val active = tab == currentTab
            button.background = UiKit.rounded(if (active) UiKit.accent(context) else UiKit.CHIP, 13, context = context)
            button.setTextColor(if (active) UiKit.BG else UiKit.WHITE)
        }
    }

    fun applyPreferences() {
        val view = root ?: return
        val params = windowParams ?: return
        val metrics = context.resources.displayMetrics
        params.width = (metrics.widthPixels - UiKit.dp(context, 24)).coerceAtLeast(UiKit.dp(context, 260)).coerceAtMost(metrics.widthPixels)
        val maxHeight = (metrics.heightPixels - UiKit.dp(context, 36)).coerceAtLeast(UiKit.dp(context, 280))
        params.height = (metrics.heightPixels * preferences.panelHeightPercent / 100)
            .coerceIn(UiKit.dp(context, 280).coerceAtMost(maxHeight), maxHeight)
        runCatching { windowManager.updateViewLayout(view, params) }
    }

    fun close() {
        val view = root ?: return
        activeScreen?.onHidden()
        activeScreen = null
        content?.removeAllViews()
        runCatching { windowManager.removeView(view) }
        root = null
        content = null
        windowParams = null
        AeroWindLogger.record(context, "Workspace closed")
        onClosed()
    }

    fun destroy() {
        activeScreen?.onHidden()
        activeScreen = null
        screens.values.forEach { runCatching { it.onDestroy() } }
        screens.clear()
        root?.let { runCatching { windowManager.removeView(it) } }
        root = null
        content = null
        windowParams = null
    }
}
