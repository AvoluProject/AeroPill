package com.avolu.aeropill.miniapps.browser

import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.view.Gravity
import android.view.inputmethod.EditorInfo
import android.webkit.SslErrorHandler
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.net.http.SslError
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import com.avolu.aeropill.data.AeroPreferences
import com.avolu.aeropill.data.BrowserRepository
import com.avolu.aeropill.ui.UiKit
import com.avolu.aeropill.workspace.MiniAppScreen

class BrowserScreen(
    private val context: Context,
    private val repository: BrowserRepository,
    private val preferences: AeroPreferences
) : MiniAppScreen {
    private val address = UiKit.input(context, "Cari atau masukkan alamat")
    private val progress = ProgressBar(context, null, android.R.attr.progressBarStyleHorizontal)
    private val browser = WebView(context)
    override val view: LinearLayout = buildView()

    init {
        configureBrowser()
        browser.loadUrl(preferences.browserHome)
    }

    private fun buildView(): LinearLayout {
        val root = UiKit.column(context)
        val addressRow = UiKit.row(context)
        addressRow.addView(address, LinearLayout.LayoutParams(0, UiKit.dp(context, 44), 1f))
        addressRow.addView(UiKit.button(context, "Buka", true) { navigate(address.text.toString()) },
            LinearLayout.LayoutParams(UiKit.dp(context, 58), UiKit.dp(context, 44)).apply { leftMargin = UiKit.dp(context, 7) })
        root.addView(addressRow)

        val actions = UiKit.row(context).apply { gravity = Gravity.CENTER_VERTICAL }
        addAction(actions, "‹") { if (browser.canGoBack()) browser.goBack() }
        addAction(actions, "›") { if (browser.canGoForward()) browser.goForward() }
        addAction(actions, "↻") { browser.reload() }
        addAction(actions, "★") { bookmarkCurrent() }
        addAction(actions, "▤") { showSavedPages() }
        addAction(actions, "↗") { shareCurrent() }
        root.addView(actions, LinearLayout.LayoutParams(-1, UiKit.dp(context, 42)).apply { topMargin = UiKit.dp(context, 5) })

        progress.max = 100
        progress.progress = 0
        progress.visibility = ProgressBar.GONE
        root.addView(progress, LinearLayout.LayoutParams(-1, UiKit.dp(context, 2)))
        root.addView(browser, LinearLayout.LayoutParams(-1, 0, 1f).apply { topMargin = UiKit.dp(context, 5) })
        return root
    }

    private fun addAction(row: LinearLayout, label: String, action: () -> Unit) {
        row.addView(UiKit.button(context, label, false, action),
            LinearLayout.LayoutParams(0, UiKit.dp(context, 36), 1f).apply {
                rightMargin = UiKit.dp(context, 4)
            })
    }

    private fun configureBrowser() {
        browser.setBackgroundColor(Color.WHITE)
        browser.isFocusable = true
        browser.isFocusableInTouchMode = true
        browser.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            allowFileAccess = false
            allowContentAccess = false
            javaScriptCanOpenWindowsAutomatically = false
            setSupportMultipleWindows(false)
            builtInZoomControls = true
            displayZoomControls = false
            cacheMode = WebSettings.LOAD_DEFAULT
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) safeBrowsingEnabled = true
        }
        browser.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest): Boolean {
                val uri = request.url
                return when (uri.scheme?.lowercase()) {
                    "http", "https" -> false
                    else -> {
                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
                        true
                    }
                }
            }

            override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                super.onPageStarted(view, url, favicon)
                progress.visibility = ProgressBar.VISIBLE
                if (!url.isNullOrBlank()) address.setText(url)
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                progress.visibility = ProgressBar.GONE
                if (!url.isNullOrBlank()) {
                    address.setText(url)
                    repository.addHistory(url, view?.title)
                }
            }

            override fun onReceivedSslError(view: WebView?, handler: SslErrorHandler?, error: SslError?) {
                handler?.cancel()
                Toast.makeText(context, "Koneksi aman tidak dapat diverifikasi", Toast.LENGTH_SHORT).show()
            }
        }
        browser.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                progress.progress = newProgress
                progress.visibility = if (newProgress >= 100) ProgressBar.GONE else ProgressBar.VISIBLE
            }
        }
        address.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_GO || actionId == EditorInfo.IME_ACTION_DONE) {
                navigate(address.text.toString())
                true
            } else false
        }
    }

    private fun navigate(raw: String) {
        val value = raw.trim()
        if (value.isEmpty()) return
        val destination = when {
            value.startsWith("https://", true) || value.startsWith("http://", true) -> value
            value.contains(' ') || !value.contains('.') -> "https://www.google.com/search?q=${Uri.encode(value)}"
            else -> "https://$value"
        }
        val uri = runCatching { Uri.parse(destination) }.getOrNull()
        if (uri?.scheme !in setOf("http", "https")) {
            Toast.makeText(context, "Alamat tidak valid", Toast.LENGTH_SHORT).show()
            return
        }
        browser.loadUrl(destination)
    }

    private fun bookmarkCurrent() {
        val url = browser.url ?: return
        repository.addBookmark(url, browser.title)
        Toast.makeText(context, "Halaman disimpan", Toast.LENGTH_SHORT).show()
    }

    private fun showSavedPages() {
        val bookmarks = repository.bookmarks()
        val history = repository.history()
        val entries = bookmarks.map { "★  ${it.second.ifBlank { it.first }}" to it.first } +
            history.take(20).map { "◷  ${it.second.ifBlank { it.first }}" to it.first }
        if (entries.isEmpty()) {
            Toast.makeText(context, "Belum ada halaman tersimpan", Toast.LENGTH_SHORT).show()
            return
        }
        AlertDialog.Builder(context)
            .setTitle("Halaman tersimpan & riwayat")
            .setItems(entries.map { it.first }.toTypedArray()) { _, which -> navigate(entries[which].second) }
            .setNegativeButton("Tutup", null)
            .show()
    }

    private fun shareCurrent() {
        val url = browser.url ?: return
        val intent = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, url)
        runCatching { context.startActivity(Intent.createChooser(intent, "Bagikan halaman")) }
    }

    override fun onHidden() {
        browser.onPause()
    }

    override fun onShown() {
        browser.onResume()
    }

    override fun onDestroy() {
        browser.stopLoading()
        (browser.parent as? android.view.ViewGroup)?.removeView(browser)
        browser.destroy()
    }
}
