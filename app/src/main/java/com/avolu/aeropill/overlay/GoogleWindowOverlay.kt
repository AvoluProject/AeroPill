package com.avolu.aeropill.overlay

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.text.InputType
import android.text.TextUtils
import android.view.Gravity
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import com.avolu.aeropill.data.AeroPreferences
import java.net.URLEncoder

/**
 * A compact, independently resizable Google/browser window layered above AeroWind.
 * WindowManager owns geometry and gestures; WebView only renders web pages.
 */
class GoogleWindowOverlay(
    private val context: Context,
    private val preferences: AeroPreferences
) {
    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var root: FrameLayout? = null
    private var webView: WebView? = null
    private var params: WindowManager.LayoutParams? = null
    private var addressField: EditText? = null
    private var titleLabel: TextView? = null
    private var addressRow: LinearLayout? = null
    private var contentFrame: FrameLayout? = null
    private var resizeHandle: TextView? = null
    private var minimized = false
    private var maximized = false
    private var savedMaxGeometry: IntArray? = null
    private var restoreWidth = 0
    private var restoreHeight = 0
    private var dragRawX = 0f
    private var dragRawY = 0f
    private var dragStartX = 0
    private var dragStartY = 0
    private var resizeRawX = 0f
    private var resizeRawY = 0f
    private var resizeStartWidth = 0
    private var resizeStartHeight = 0

    fun isShowing(): Boolean = root != null

    @SuppressLint("SetJavaScriptEnabled")
    fun show(query: String = "") {
        val current = root
        if (current != null) {
            if (minimized) restoreFromMinimized()
            current.bringToFront()
            if (query.isNotBlank()) loadAddress(query)
            return
        }

        val browser = WebView(context).apply {
            setBackgroundColor(Color.WHITE)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.databaseEnabled = true
            settings.loadsImagesAutomatically = true
            settings.javaScriptCanOpenWindowsAutomatically = false
            settings.setSupportMultipleWindows(false)
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            settings.cacheMode = WebSettings.LOAD_DEFAULT
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            settings.setSupportZoom(true)
            settings.builtInZoomControls = false
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) settings.safeBrowsingEnabled = true
            webChromeClient = object : WebChromeClient() {
                override fun onReceivedTitle(view: WebView, title: String?) {
                    titleLabel?.text = title?.takeIf { it.isNotBlank() }?.take(48) ?: "Google"
                }
            }
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                    val scheme = request.url.scheme?.lowercase()
                    return scheme != "http" && scheme != "https"
                }

                override fun onPageFinished(view: WebView, url: String?) {
                    if (addressField?.hasFocus() != true && !url.isNullOrBlank()) {
                        addressField?.setText(url)
                    }
                }
            }
        }

        val shell = FrameLayout(context).apply {
            background = rounded(Color.rgb(250, 251, 255), dp(20), Color.rgb(218, 224, 236))
            clipToOutline = true
            elevation = dp(24).toFloat()
            isFocusableInTouchMode = true
        }
        val column = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.TRANSPARENT)
        }
        val toolbar = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(8), 0, dp(5), 0)
            setBackgroundColor(Color.rgb(24, 31, 48))
        }

        val title = TextView(context).apply {
            text = "Google"
            setTextColor(Color.WHITE)
            textSize = 13f
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            gravity = Gravity.CENTER_VERTICAL
        }
        titleLabel = title
        toolbar.addView(title, LinearLayout.LayoutParams(0, dp(46), 1f))
        title.setOnTouchListener { _, event -> handleDrag(event) }

        fun addAction(label: String, description: String, onClick: () -> Unit) {
            val button = TextView(context).apply {
                text = label
                contentDescription = description
                setTextColor(Color.WHITE)
                textSize = 19f
                gravity = Gravity.CENTER
                background = rounded(Color.TRANSPARENT, dp(9), Color.TRANSPARENT)
                setOnClickListener { onClick() }
            }
            toolbar.addView(button, LinearLayout.LayoutParams(dp(34), dp(38)))
        }
        addAction("‹", "Kembali") { webView?.let { if (it.canGoBack()) it.goBack() } }
        addAction("›", "Maju") { webView?.let { if (it.canGoForward()) it.goForward() } }
        addAction("↻", "Muat ulang") { webView?.reload() }
        addAction("□", "Maksimalkan atau pulihkan") { toggleMaximize() }
        addAction("−", "Minimalkan") { toggleMinimize() }
        addAction("×", "Tutup") { close() }

        val addressBar = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(9), dp(5), dp(8), dp(5))
            setBackgroundColor(Color.rgb(239, 242, 249))
        }
        addressRow = addressBar
        val address = EditText(context).apply {
            setSingleLine(true)
            textSize = 12f
            setTextColor(Color.rgb(34, 42, 59))
            hint = "Cari di Google atau masukkan alamat"
            setHintTextColor(Color.rgb(126, 135, 153))
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI
            imeOptions = EditorInfo.IME_ACTION_GO
            setPadding(dp(10), 0, dp(8), 0)
            background = rounded(Color.WHITE, dp(10), Color.rgb(220, 225, 236))
            setOnEditorActionListener { _, actionId, event ->
                val enter = actionId == EditorInfo.IME_ACTION_GO ||
                    (event?.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN)
                if (enter) {
                    loadAddress(text?.toString().orEmpty())
                    (context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager)
                        ?.hideSoftInputFromWindow(windowToken, 0)
                    true
                } else false
            }
        }
        addressField = address
        addressBar.addView(address, LinearLayout.LayoutParams(0, dp(38), 1f))
        val go = TextView(context).apply {
            text = "Go"
            setTextColor(Color.WHITE)
            textSize = 12f
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            background = rounded(Color.rgb(75, 99, 190), dp(10), Color.TRANSPARENT)
            setOnClickListener { loadAddress(address.text?.toString().orEmpty()) }
        }
        addressBar.addView(go, LinearLayout.LayoutParams(dp(48), dp(36)).apply {
            leftMargin = dp(7)
        })

        val content = FrameLayout(context).apply { setBackgroundColor(Color.WHITE) }
        contentFrame = content
        content.addView(browser, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT
        ))
        val grip = TextView(context).apply {
            text = "◢"
            textSize = 18f
            setTextColor(Color.rgb(77, 91, 128))
            gravity = Gravity.CENTER
            background = rounded(Color.rgb(239, 242, 249), dp(10), Color.rgb(218, 224, 236))
            contentDescription = "Ubah ukuran jendela"
            setOnTouchListener { _, event -> handleResize(event) }
        }
        resizeHandle = grip
        content.addView(grip, FrameLayout.LayoutParams(dp(30), dp(30), Gravity.END or Gravity.BOTTOM))

        column.addView(toolbar, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(46)))
        column.addView(addressBar, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(48)))
        column.addView(content, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
        shell.addView(column, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT
        ))

        val metrics = context.resources.displayMetrics
        val maxWidth = (metrics.widthPixels - dp(12)).coerceAtLeast(dp(280))
        val maxHeight = (metrics.heightPixels - dp(54)).coerceAtLeast(dp(260))
        val width = (metrics.widthPixels * preferences.googleWindowWidthPercent / 100)
            .coerceIn(dp(280).coerceAtMost(maxWidth), maxWidth)
        val height = (metrics.heightPixels * preferences.googleWindowHeightPercent / 100)
            .coerceIn(dp(260).coerceAtMost(maxHeight), maxHeight)
        val maxX = (metrics.widthPixels - width).coerceAtLeast(0)
        val maxY = (metrics.heightPixels - height).coerceAtLeast(0)
        val startX = if (preferences.googleWindowX >= 0) preferences.googleWindowX.coerceIn(0, maxX)
            else (metrics.widthPixels - width) / 2
        val startY = if (preferences.googleWindowY >= 0) preferences.googleWindowY.coerceIn(0, maxY)
            else (metrics.heightPixels - height) / 2
        val windowParams = WindowManager.LayoutParams(
            width, height, OverlayWindowType.resolve(),
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = startX
            y = startY
            softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE or
                WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN
        }

        try {
            windowManager.addView(shell, windowParams)
            root = shell
            webView = browser
            params = windowParams
            minimized = false
            maximized = false
            loadAddress(query.ifBlank { "https://www.google.com/" })
        } catch (_: Exception) {
            runCatching { windowManager.removeView(shell) }
            browser.stopLoading()
            browser.destroy()
            root = null
            webView = null
            params = null
        }
    }

    private fun dp(value: Int): Int =
        (value * context.resources.displayMetrics.density).toInt().coerceAtLeast(1)

    private fun rounded(color: Int, radius: Int, strokeColor: Int): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius.toFloat()
            if (strokeColor != Color.TRANSPARENT) setStroke(dp(1), strokeColor)
        }

    private fun buildUrl(raw: String): String {
        val value = raw.trim()
        if (value.isEmpty()) return "https://www.google.com/"
        if (value.startsWith("https://", true) || value.startsWith("http://", true)) {
            val uri = runCatching { Uri.parse(value) }.getOrNull()
            return if (uri?.scheme == "https" || uri?.scheme == "http") value else googleSearch(value)
        }
        if (Regex("""^[A-Za-z0-9.-]+\.[A-Za-z]{2,}([/:?#].*)?$""").matches(value)) {
            return "https://" + value
        }
        return googleSearch(value)
    }

    private fun googleSearch(query: String): String =
        "https://www.google.com/search?q=" + URLEncoder.encode(query, "UTF-8")

    private fun loadAddress(raw: String) {
        val url = buildUrl(raw)
        addressField?.setText(url)
        addressField?.setSelection(addressField?.text?.length ?: 0)
        webView?.loadUrl(url)
    }

    private fun handleDrag(event: MotionEvent): Boolean {
        val view = root ?: return false
        val windowParams = params ?: return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                dragRawX = event.rawX
                dragRawY = event.rawY
                dragStartX = windowParams.x
                dragStartY = windowParams.y
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                val metrics = context.resources.displayMetrics
                windowParams.x = (dragStartX + (event.rawX - dragRawX).toInt())
                    .coerceIn(0, (metrics.widthPixels - windowParams.width).coerceAtLeast(0))
                windowParams.y = (dragStartY + (event.rawY - dragRawY).toInt())
                    .coerceIn(0, (metrics.heightPixels - windowParams.height).coerceAtLeast(0))
                runCatching { windowManager.updateViewLayout(view, windowParams) }
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                saveGeometry()
                return true
            }
        }
        return true
    }

    private fun handleResize(event: MotionEvent): Boolean {
        val view = root ?: return false
        val windowParams = params ?: return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                resizeRawX = event.rawX
                resizeRawY = event.rawY
                resizeStartWidth = windowParams.width
                resizeStartHeight = windowParams.height
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                val metrics = context.resources.displayMetrics
                val minWidth = dp(280).coerceAtMost(metrics.widthPixels)
                val minHeight = dp(260).coerceAtMost(metrics.heightPixels)
                val maxWidth = (metrics.widthPixels - windowParams.x).coerceAtLeast(minWidth)
                val maxHeight = (metrics.heightPixels - windowParams.y).coerceAtLeast(minHeight)
                windowParams.width = (resizeStartWidth + (event.rawX - resizeRawX).toInt())
                    .coerceIn(minWidth, maxWidth)
                windowParams.height = (resizeStartHeight + (event.rawY - resizeRawY).toInt())
                    .coerceIn(minHeight, maxHeight)
                runCatching { windowManager.updateViewLayout(view, windowParams) }
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                saveGeometry()
                return true
            }
        }
        return true
    }

    private fun saveGeometry() {
        val windowParams = params ?: return
        val metrics = context.resources.displayMetrics
        preferences.googleWindowX = windowParams.x
        preferences.googleWindowY = windowParams.y
        preferences.googleWindowWidthPercent =
            (windowParams.width * 100 / metrics.widthPixels.coerceAtLeast(1)).coerceIn(55, 100)
        preferences.googleWindowHeightPercent =
            (windowParams.height * 100 / metrics.heightPixels.coerceAtLeast(1)).coerceIn(40, 94)
    }

    private fun toggleMinimize() {
        if (minimized) {
            restoreFromMinimized()
            return
        }
        if (maximized) toggleMaximize()
        val windowParams = params ?: return
        restoreWidth = windowParams.width
        restoreHeight = windowParams.height
        minimized = true
        addressRow?.visibility = View.GONE
        contentFrame?.visibility = View.GONE
        resizeHandle?.visibility = View.GONE
        windowParams.width = dp(238).coerceAtMost(context.resources.displayMetrics.widthPixels - dp(8))
        windowParams.height = dp(48)
        root?.let { runCatching { windowManager.updateViewLayout(it, windowParams) } }
    }

    private fun restoreFromMinimized() {
        val windowParams = params ?: return
        minimized = false
        addressRow?.visibility = View.VISIBLE
        contentFrame?.visibility = View.VISIBLE
        resizeHandle?.visibility = View.VISIBLE
        val metrics = context.resources.displayMetrics
        windowParams.width = restoreWidth.takeIf { it > 0 }?.coerceAtMost(metrics.widthPixels - dp(8))
            ?: dp(340).coerceAtMost(metrics.widthPixels - dp(8))
        windowParams.height = restoreHeight.takeIf { it > 0 }?.coerceAtMost(metrics.heightPixels - dp(40))
            ?: dp(500).coerceAtMost(metrics.heightPixels - dp(40))
        windowParams.x = windowParams.x.coerceIn(0, (metrics.widthPixels - windowParams.width).coerceAtLeast(0))
        windowParams.y = windowParams.y.coerceIn(0, (metrics.heightPixels - windowParams.height).coerceAtLeast(0))
        root?.let { runCatching { windowManager.updateViewLayout(it, windowParams) } }
    }

    private fun toggleMaximize() {
        if (minimized) restoreFromMinimized()
        val windowParams = params ?: return
        val view = root ?: return
        val metrics = context.resources.displayMetrics
        if (!maximized) {
            savedMaxGeometry = intArrayOf(windowParams.x, windowParams.y, windowParams.width, windowParams.height)
            maximized = true
            windowParams.x = dp(6)
            windowParams.y = dp(26)
            windowParams.width = (metrics.widthPixels - dp(12)).coerceAtLeast(dp(280))
            windowParams.height = (metrics.heightPixels - dp(42)).coerceAtLeast(dp(260))
            resizeHandle?.visibility = View.GONE
        } else {
            val old = savedMaxGeometry
            if (old != null && old.size == 4) {
                windowParams.x = old[0]
                windowParams.y = old[1]
                windowParams.width = old[2]
                windowParams.height = old[3]
            }
            maximized = false
            savedMaxGeometry = null
            resizeHandle?.visibility = View.VISIBLE
        }
        runCatching { windowManager.updateViewLayout(view, windowParams) }
    }

    fun close() {
        val view = root ?: return
        webView?.apply {
            stopLoading()
            loadUrl("about:blank")
            (parent as? android.view.ViewGroup)?.removeView(this)
            destroy()
        }
        webView = null
        runCatching { windowManager.removeView(view) }
        root = null
        params = null
        addressField = null
        titleLabel = null
        addressRow = null
        contentFrame = null
        resizeHandle = null
        minimized = false
        maximized = false
    }

    fun destroy() {
        val view = root
        webView?.apply {
            stopLoading()
            (parent as? android.view.ViewGroup)?.removeView(this)
            destroy()
        }
        webView = null
        view?.let { runCatching { windowManager.removeView(it) } }
        root = null
        params = null
        addressField = null
        titleLabel = null
        addressRow = null
        contentFrame = null
        resizeHandle = null
        minimized = false
        maximized = false
    }
}
