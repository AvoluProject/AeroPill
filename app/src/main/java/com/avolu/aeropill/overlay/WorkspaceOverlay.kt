package com.avolu.aeropill.overlay

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import com.avolu.aeropill.BuildConfig
import com.avolu.aeropill.data.AeroPreferences
import org.json.JSONObject

/**
 * AeroWind 2.0 workspace shell. The floating handle remains native while the
 * complete workspace is rendered from local HTML/CSS/JS assets.
 */
class WorkspaceOverlay(
    private val context: Context,
    private val preferences: AeroPreferences,
    private val onSettingsChanged: () -> Unit,
    private val onOpenGoogleWindow: (String) -> Unit,
    private val onClosed: () -> Unit
) {
    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val mainHandler = Handler(Looper.getMainLooper())
    private var root: FrameLayout? = null
    private var browser: WebView? = null
    private var windowParams: WindowManager.LayoutParams? = null
    private var gestureMode = 0 // 1 = pindah, 2 = ubah ukuran
    private var gestureRawX = 0f
    private var gestureRawY = 0f
    private var gestureX = 0
    private var gestureY = 0
    private var gestureWidth = 0
    private var gestureHeight = 0

    fun isShowing(): Boolean = root != null

    fun show(): Boolean {
        if (root != null) return true

        val webView = WebView(context).apply {
            setBackgroundColor(android.graphics.Color.TRANSPARENT)
            setLayerType(WebView.LAYER_TYPE_HARDWARE, null)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.databaseEnabled = true
            settings.loadsImagesAutomatically = true
            settings.javaScriptCanOpenWindowsAutomatically = false
            settings.setSupportMultipleWindows(false)
            settings.allowFileAccess = true
            settings.allowContentAccess = false
            settings.cacheMode = WebSettings.LOAD_DEFAULT
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) settings.safeBrowsingEnabled = true
            addJavascriptInterface(NativeBridge(), "AeroNative")
            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView, url: String): Boolean {
                    if (url.startsWith("file:///android_asset/aerowind/")) return false
                    openExternal(url)
                    return true
                }
            }
        }

        webView.setOnTouchListener { _, event -> handleWindowTouch(event) }

        val container = FrameLayout(context).apply {
            background = GradientDrawable().apply {
                setColor(android.graphics.Color.rgb(244, 246, 251))
                cornerRadius = dp(22).toFloat()
                setStroke(dp(1), android.graphics.Color.rgb(222, 226, 237))
            }
            clipToOutline = true
            elevation = dp(22).toFloat()
            addView(webView, FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            ))
        }

        val metrics = context.resources.displayMetrics
        val maxWidth = (metrics.widthPixels - dp(16)).coerceAtLeast(dp(280))
        val maxHeight = (metrics.heightPixels - dp(42)).coerceAtLeast(dp(360))
        val width = (metrics.widthPixels * preferences.panelWidthPercent / 100)
            .coerceIn(dp(280).coerceAtMost(maxWidth), maxWidth)
        val height = (metrics.heightPixels * preferences.panelHeightPercent / 100)
            .coerceIn(dp(360).coerceAtMost(maxHeight), maxHeight)
        val maxX = (metrics.widthPixels - width).coerceAtLeast(0)
        val maxY = (metrics.heightPixels - height).coerceAtLeast(0)
        val initialX = if (preferences.panelX >= 0) {
            preferences.panelX.coerceIn(0, maxX)
        } else {
            ((metrics.widthPixels - width) / 2).coerceIn(0, maxX)
        }
        val initialY = if (preferences.panelY >= 0) {
            preferences.panelY.coerceIn(0, maxY)
        } else {
            ((metrics.heightPixels - height) / 2).coerceIn(dp(12).coerceAtMost(maxY), maxY)
        }
        val params = WindowManager.LayoutParams(
            width,
            height,
            OverlayWindowType.resolve(),
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = initialX
            y = initialY
            softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
        }

        return try {
            container.alpha = 0f
            container.scaleX = .985f
            container.scaleY = .985f
            windowManager.addView(container, params)
            container.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(220).start()
            root = container
            browser = webView
            windowParams = params
            webView.loadUrl("file:///android_asset/aerowind/index.html")
            true
        } catch (_: Exception) {
            runCatching { windowManager.removeView(container) }
            runCatching { webView.destroy() }
            root = null
            browser = null
            windowParams = null
            false
        }
    }

    private fun dp(value: Int): Int = (value * context.resources.displayMetrics.density).toInt()

    private fun openExternal(raw: String) {
        val uri = runCatching { Uri.parse(raw) }.getOrNull() ?: return
        if (uri.scheme != "https" && uri.scheme != "http") return
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }

    fun applyPreferences() {
        val view = root ?: return
        val params = windowParams ?: return
        val metrics = context.resources.displayMetrics
        val maxWidth = (metrics.widthPixels - dp(16)).coerceAtLeast(dp(280))
        val maxHeight = (metrics.heightPixels - dp(42)).coerceAtLeast(dp(360))
        params.width = (metrics.widthPixels * preferences.panelWidthPercent / 100)
            .coerceIn(dp(280).coerceAtMost(maxWidth), maxWidth)
        params.height = (metrics.heightPixels * preferences.panelHeightPercent / 100)
            .coerceIn(dp(360).coerceAtMost(maxHeight), maxHeight)
        params.x = params.x.coerceIn(0, (metrics.widthPixels - params.width).coerceAtLeast(0))
        params.y = params.y.coerceIn(0, (metrics.heightPixels - params.height).coerceAtLeast(0))
        runCatching { windowManager.updateViewLayout(view, params) }
    }

    /** Drag dari bilah atas dan ubah ukuran dari sudut kanan bawah. */
    private fun handleWindowTouch(event: MotionEvent): Boolean {
        val params = windowParams ?: return false
        val view = root ?: return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                val edge = dp(34)
                val topBar = dp(62)
                gestureMode = when {
                    event.x >= view.width - edge && event.y >= view.height - edge -> 2
                    event.y <= topBar && event.x >= dp(104) && event.x <= view.width - dp(104) -> 1
                    else -> 0
                }
                if (gestureMode == 0) return false
                gestureRawX = event.rawX
                gestureRawY = event.rawY
                gestureX = params.x
                gestureY = params.y
                gestureWidth = params.width
                gestureHeight = params.height
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                if (gestureMode == 0) return false
                val dx = (event.rawX - gestureRawX).toInt()
                val dy = (event.rawY - gestureRawY).toInt()
                val metrics = context.resources.displayMetrics
                if (gestureMode == 1) {
                    params.x = (gestureX + dx).coerceIn(0, (metrics.widthPixels - params.width).coerceAtLeast(0))
                    params.y = (gestureY + dy).coerceIn(0, (metrics.heightPixels - params.height).coerceAtLeast(0))
                } else {
                    val minWidth = dp(280).coerceAtMost(metrics.widthPixels)
                    val minHeight = dp(360).coerceAtMost(metrics.heightPixels)
                    params.width = (gestureWidth + dx).coerceIn(minWidth, (metrics.widthPixels - params.x).coerceAtLeast(minWidth))
                    params.height = (gestureHeight + dy).coerceIn(minHeight, (metrics.heightPixels - params.y).coerceAtLeast(minHeight))
                }
                runCatching { windowManager.updateViewLayout(view, params) }
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                if (gestureMode == 0) return false
                preferences.panelX = params.x
                preferences.panelY = params.y
                preferences.panelWidthPercent = (params.width * 100 / context.resources.displayMetrics.widthPixels).coerceIn(55, 100)
                preferences.panelHeightPercent = (params.height * 100 / context.resources.displayMetrics.heightPixels).coerceIn(45, 96)
                gestureMode = 0
                return true
            }
        }
        return gestureMode != 0
    }

    fun close() {
        val view = root ?: return
        browser?.apply {
            stopLoading()
            loadUrl("about:blank")
            removeJavascriptInterface("AeroNative")
            (parent as? ViewGroup)?.removeView(this)
            destroy()
        }
        browser = null
        runCatching { windowManager.removeView(view) }
        root = null
        windowParams = null
        onClosed()
    }

    fun destroy() {
        browser?.apply {
            stopLoading()
            removeJavascriptInterface("AeroNative")
            (parent as? ViewGroup)?.removeView(this)
            destroy()
        }
        browser = null
        root?.let { runCatching { windowManager.removeView(it) } }
        root = null
        windowParams = null
    }

    inner class NativeBridge {
        @JavascriptInterface
        fun closeWorkspace() = mainHandler.post { close() }

        @JavascriptInterface
        fun openExternal(url: String) = mainHandler.post { this@WorkspaceOverlay.openExternal(url) }

        @JavascriptInterface
        fun openGoogleWindow(query: String) = mainHandler.post { onOpenGoogleWindow(query.take(2000)) }

        @JavascriptInterface
        fun copyText(value: String) = mainHandler.post {
            runCatching {
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("AeroWind", value))
            }
        }

        @JavascriptInterface
        fun shareText(title: String, value: String) = mainHandler.post {
            runCatching {
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, title.take(120))
                    putExtra(Intent.EXTRA_TEXT, value.take(500_000))
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(Intent.createChooser(intent, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        }

        @JavascriptInterface
        fun getDeviceInfo(): String = JSONObject().apply {
            put("device", Build.DEVICE ?: "Android")
            put("model", Build.MODEL ?: "Unknown")
            put("android", Build.VERSION.RELEASE ?: "Unknown")
            put("sdk", Build.VERSION.SDK_INT)
            put("abi", Build.SUPPORTED_ABIS.firstOrNull() ?: "Unknown")
            put("version", BuildConfig.VERSION_NAME)
        }.toString()

        @JavascriptInterface
        fun getPermissionState(): String = JSONObject().apply {
            put("overlay", Settings.canDrawOverlays(context))
            put("notifications", Build.VERSION.SDK_INT < 33 ||
                context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED)
        }.toString()

        @JavascriptInterface
        fun getFloatingMode(): String = preferences.floatingMode

        @JavascriptInterface
        fun getFloatingOpacity(): Int = preferences.floatingOpacity

        @JavascriptInterface
        fun getFloatingScale(): Int = preferences.floatingScale

        @JavascriptInterface
        fun getFloatingAutoHide(): Boolean = preferences.floatingAutoHide

        @JavascriptInterface
        fun getEdgeSnapEnabled(): Boolean = preferences.edgeSnapEnabled

        @JavascriptInterface
        fun saveFloatingSettings(json: String) = mainHandler.post {
            runCatching {
                val value = JSONObject(json)
                val mode = value.optString("mode", "PILL")
                preferences.floatingMode = mode
                preferences.floatingOpacity = value.optInt("opacity", preferences.floatingOpacity)
                preferences.floatingScale = value.optInt("scale", preferences.floatingScale)
                preferences.floatingAutoHide = value.optBoolean("auto", preferences.floatingAutoHide)
                preferences.edgeSnapEnabled = value.optBoolean("snap", preferences.edgeSnapEnabled)
                onSettingsChanged()
            }
        }
    }
}
