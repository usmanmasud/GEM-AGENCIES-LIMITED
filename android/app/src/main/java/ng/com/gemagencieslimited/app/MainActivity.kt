package ng.com.gemagencieslimited.app

import android.annotation.SuppressLint
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.net.Uri
import android.net.http.SslError
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowInsets
import android.webkit.SslErrorHandler
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.TextView
import android.widget.Toast
import android.window.OnBackInvokedCallback
import android.window.OnBackInvokedDispatcher

/** Shows the GEM Agencies website, with native email, share and offline screens. */
class MainActivity : Activity() {

    private lateinit var web: WebView
    private lateinit var progress: View
    private lateinit var offline: View
    private var loadFailed = false
    private var backCallback: OnBackInvokedCallback? = null

    private val siteUrl by lazy { getString(R.string.site_url) }

    @SuppressLint("SetJavaScriptEnabled") // The website is a React app and only our own site loads here.
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        web = findViewById(R.id.web)
        progress = findViewById(R.id.progress)
        offline = findViewById(R.id.offline)

        keepClearOfSystemBars()

        val address = getString(R.string.email)
        findViewById<TextView>(R.id.offline_text).text = getString(R.string.offline_text, address)
        findViewById<View>(R.id.retry).setOnClickListener { load() }
        findViewById<View>(R.id.share).setOnClickListener { share() }
        findViewById<View>(R.id.email).setOnClickListener {
            val subject = Uri.encode(getString(R.string.email_subject))
            sendEmail(Uri.parse("mailto:$address?subject=$subject"))
        }

        web.settings.javaScriptEnabled = true
        web.settings.allowFileAccess = false
        web.settings.allowContentAccess = false
        web.webViewClient = SiteClient()
        load()
    }

    private fun load() {
        loadFailed = false
        offline.visibility = View.GONE
        web.visibility = View.INVISIBLE
        progress.visibility = View.VISIBLE
        web.loadUrl(siteUrl)
    }

    private fun showLoadError() {
        loadFailed = true
        progress.visibility = View.GONE
        web.visibility = View.INVISIBLE
        offline.visibility = View.VISIBLE
    }

    private fun sendEmail(uri: Uri) {
        try {
            startActivity(Intent(Intent.ACTION_SENDTO, uri))
        } catch (_: ActivityNotFoundException) {
            val address = getString(R.string.email)
            getSystemService(ClipboardManager::class.java)
                .setPrimaryClip(ClipData.newPlainText(address, address))
            toast(getString(R.string.no_email_app, address))
        }
    }

    private fun share() {
        val send = Intent(Intent.ACTION_SEND)
            .setType("text/plain")
            .putExtra(Intent.EXTRA_TEXT, getString(R.string.share_text, siteUrl))
        startActivity(Intent.createChooser(send, null))
    }

    private fun openOutside(uri: Uri) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, uri).addCategory(Intent.CATEGORY_BROWSABLE))
        } catch (_: ActivityNotFoundException) {
            toast(getString(R.string.cannot_open))
        }
    }

    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_LONG).show()

    /** Recent Android versions draw apps behind the system bars and keyboard, so add padding. */
    private fun keepClearOfSystemBars() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return
        window.setDecorFitsSystemWindows(false)
        findViewById<View>(R.id.root).setOnApplyWindowInsetsListener { view, insets ->
            val bars = insets.getInsets(
                WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout() or WindowInsets.Type.ime(),
            )
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            WindowInsets.CONSUMED
        }
    }

    /** From Android 13, the app must say in advance whether it wants to handle Back. */
    private fun updateBackHandling() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val current = backCallback
        if (web.canGoBack() && current == null) {
            val callback = OnBackInvokedCallback { web.goBack() }
            onBackInvokedDispatcher.registerOnBackInvokedCallback(
                OnBackInvokedDispatcher.PRIORITY_DEFAULT, callback,
            )
            backCallback = callback
        } else if (!web.canGoBack() && current != null) {
            onBackInvokedDispatcher.unregisterOnBackInvokedCallback(current)
            backCallback = null
        }
    }

    @Deprecated("Used on Android 12 and older")
    @SuppressLint("GestureBackNavigation") // Newer versions use updateBackHandling().
    override fun onBackPressed() {
        @Suppress("DEPRECATION")
        if (web.canGoBack()) web.goBack() else super.onBackPressed()
    }

    override fun onDestroy() {
        web.destroy()
        super.onDestroy()
    }

    private inner class SiteClient : WebViewClient() {

        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
            val uri = request.url
            when (uri.scheme) {
                "mailto" -> sendEmail(uri)
                "https" -> if (uri.host == Uri.parse(siteUrl).host) return false else openOutside(uri)
                "http", "tel" -> openOutside(uri)
            }
            return true
        }

        override fun onPageFinished(view: WebView, url: String) {
            if (loadFailed) return
            progress.visibility = View.GONE
            web.visibility = View.VISIBLE
        }

        override fun doUpdateVisitedHistory(view: WebView, url: String, isReload: Boolean) {
            updateBackHandling()
        }

        override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
            if (request.isForMainFrame) showLoadError()
        }

        override fun onReceivedHttpError(view: WebView, request: WebResourceRequest, response: WebResourceResponse) {
            if (request.isForMainFrame) showLoadError()
        }

        // Public Wi-Fi login pages often cause this. Never continue past a bad certificate.
        override fun onReceivedSslError(view: WebView, handler: SslErrorHandler, error: SslError) {
            handler.cancel()
            showLoadError()
        }
    }
}
