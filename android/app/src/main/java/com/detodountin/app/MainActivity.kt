package com.detodountin.app

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var webView: WebView
    private lateinit var progress: ProgressBar
    private lateinit var errorPanel: LinearLayout
    private lateinit var splashPanel: LinearLayout
    private lateinit var navigationBar: LinearLayout
    private lateinit var navigationTitle: TextView
    private var fileCallback: ValueCallback<Array<Uri>>? = null

    private enum class Screen { HOME, CATALOG, TAXI }
    private var currentScreen = Screen.HOME

    companion object {
        private const val HOME_URL = "https://de-todo-un-tin.vercel.app/"
        private const val CATALOG_URL = "https://de-todo-un-tin.vercel.app/catalogo"
        private const val TAXI_URL = "https://de-todo-un-tin.vercel.app/taxi"
        private const val STORE_HOST = "de-todo-un-tin.vercel.app"
        private const val FILE_CHOOSER_REQUEST = 4102
        private val BRAND_BLUE = Color.rgb(20, 91, 180)
        private val BRAND_DARK = Color.rgb(11, 61, 120)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = BRAND_DARK
        window.navigationBarColor = BRAND_DARK

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.WHITE)
        }

        navigationBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(8), 0, dp(16), 0)
            setBackgroundColor(BRAND_BLUE)
            visibility = View.GONE
        }

        val backButton = TextView(this).apply {
            text = "‹"
            textSize = 36f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setPadding(dp(8), 0, dp(18), dp(5))
            contentDescription = "Volver al inicio"
            setOnClickListener { navigateHome() }
        }
        navigationTitle = TextView(this).apply {
            text = ""
            textSize = 18f
            setTextColor(Color.WHITE)
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        navigationBar.addView(backButton, LinearLayout.LayoutParams(dp(48), dp(56)))
        navigationBar.addView(navigationTitle, LinearLayout.LayoutParams(0, -2, 1f))
        root.addView(navigationBar, LinearLayout.LayoutParams(-1, dp(56)))

        progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            isIndeterminate = false
            max = 100
            progressTintList = android.content.res.ColorStateList.valueOf(BRAND_BLUE)
            progressBackgroundTintList = android.content.res.ColorStateList.valueOf(Color.LTGRAY)
            visibility = View.GONE
        }
        root.addView(progress, LinearLayout.LayoutParams(-1, dp(3)))

        val content = FrameLayout(this).apply { setBackgroundColor(Color.WHITE) }
        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.databaseEnabled = true
            settings.loadsImagesAutomatically = true
            settings.javaScriptCanOpenWindowsAutomatically = true
            settings.allowFileAccess = true
            settings.allowContentAccess = true
            settings.setSupportMultipleWindows(false)
            CookieManager.getInstance().setAcceptCookie(true)
            CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
            addJavascriptInterface(AndroidNavigationBridge(), "AndroidNavigation")
            webViewClient = StoreWebViewClient()
            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    this@MainActivity.progress.progress = newProgress
                    this@MainActivity.progress.visibility =
                        if (newProgress in 1..99) View.VISIBLE else View.GONE
                }

                override fun onShowFileChooser(
                    webView: WebView?,
                    callback: ValueCallback<Array<Uri>>?,
                    params: FileChooserParams?
                ): Boolean {
                    fileCallback?.onReceiveValue(null)
                    fileCallback = callback
                    return try {
                        val intent = params?.createIntent() ?: Intent(Intent.ACTION_GET_CONTENT).apply {
                            type = "*/*"
                            addCategory(Intent.CATEGORY_OPENABLE)
                        }
                        startActivityForResult(intent, FILE_CHOOSER_REQUEST)
                        true
                    } catch (_: ActivityNotFoundException) {
                        fileCallback = null
                        Toast.makeText(
                            this@MainActivity,
                            "No se encontró un selector de archivos",
                            Toast.LENGTH_SHORT
                        ).show()
                        false
                    }
                }
            }
        }

        splashPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(36), dp(48), dp(36), dp(48))
            setBackgroundColor(Color.WHITE)

            addView(ImageView(this@MainActivity).apply {
                setImageResource(com.detodountin.app.R.drawable.ic_store_logo)
                scaleType = ImageView.ScaleType.FIT_CENTER
            }, LinearLayout.LayoutParams(dp(132), dp(132)))

            addView(TextView(this@MainActivity).apply {
                text = "De todo un Tin"
                textSize = 29f
                setTextColor(BRAND_DARK)
                gravity = Gravity.CENTER
                setTypeface(null, android.graphics.Typeface.BOLD)
                setPadding(0, dp(20), 0, dp(6))
            })

            addView(TextView(this@MainActivity).apply {
                text = "Todo lo que buscas, más cerca"
                textSize = 15f
                setTextColor(Color.rgb(92, 105, 122))
                gravity = Gravity.CENTER
            })

            addView(ProgressBar(this@MainActivity).apply {
                isIndeterminate = true
                indeterminateTintList =
                    android.content.res.ColorStateList.valueOf(BRAND_BLUE)
            }, LinearLayout.LayoutParams(dp(42), dp(42)).apply {
                gravity = Gravity.CENTER
                topMargin = dp(34)
            })
        }

        errorPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(40), dp(40), dp(40), dp(40))
            setBackgroundColor(Color.WHITE)
            visibility = View.GONE
            addView(TextView(this@MainActivity).apply {
                text = "No se pudo conectar con la tienda. Comprueba tu conexión e inténtalo de nuevo."
                textSize = 17f
                gravity = Gravity.CENTER
                setTextColor(Color.DKGRAY)
            })
            addView(Button(this@MainActivity).apply {
                text = "Reintentar"
                setOnClickListener {
                    errorPanel.visibility = View.GONE
                    splashPanel.visibility = View.VISIBLE
                    webView.visibility = View.VISIBLE
                    currentScreen = Screen.HOME
                    showNavigation(false, "")
                    webView.loadUrl(HOME_URL)
                }
            })
        }

        content.addView(webView, FrameLayout.LayoutParams(-1, -1))
        content.addView(splashPanel, FrameLayout.LayoutParams(-1, -1))
        content.addView(errorPanel, FrameLayout.LayoutParams(-1, -1))
        root.addView(content, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)

        if (savedInstanceState == null) {
            webView.loadUrl(HOME_URL)
        } else {
            val restored = webView.restoreState(savedInstanceState)
            if (restored == null) webView.loadUrl(HOME_URL)
            else {
                splashPanel.visibility = View.GONE
                applyMobileScreen()
            }
        }
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun showNavigation(show: Boolean, title: String) {
        navigationTitle.text = title
        navigationBar.visibility = if (show) View.VISIBLE else View.GONE
    }

    private fun navigateHome() {
        currentScreen = Screen.HOME
        showNavigation(false, "")
        errorPanel.visibility = View.GONE
        webView.visibility = View.VISIBLE
        val current = Uri.parse(webView.url.orEmpty())
        if (current.host != STORE_HOST || current.path.orEmpty() != "/" ) {
            webView.loadUrl(HOME_URL)
        } else {
            applyMobileScreen()
        }
    }

    private fun navigateCatalog() {
        currentScreen = Screen.CATALOG
        showNavigation(true, "Catálogo")
        errorPanel.visibility = View.GONE
        webView.visibility = View.VISIBLE
        val current = Uri.parse(webView.url.orEmpty())
        if (current.host != STORE_HOST || current.path.orEmpty().trimEnd('/') != "/catalogo") {
            webView.loadUrl(CATALOG_URL)
        } else {
            applyMobileScreen()
        }
    }

    private fun navigateTaxi() {
        currentScreen = Screen.TAXI
        showNavigation(true, "Solicitar taxi")
        errorPanel.visibility = View.GONE
        webView.visibility = View.VISIBLE
        if (!webView.url.orEmpty().startsWith(TAXI_URL)) {
            webView.loadUrl(TAXI_URL)
        } else {
            applyMobileScreen()
        }
    }

    private fun applyMobileScreen() {
        val script = when (currentScreen) {
            Screen.HOME -> """
                (function() {
                  var s=document.getElementById('dtt-android-screen-style');
                  if(!s){s=document.createElement('style');s.id='dtt-android-screen-style';document.head.appendChild(s);}
                  s.textContent='@media(max-width:767px){#catalogo{display:none!important;}}';
                  window.scrollTo(0,0);
                })();
            """.trimIndent()
            Screen.CATALOG -> """
                (function() {
                  window.scrollTo(0,0);
                })();
            """.trimIndent()
            Screen.TAXI -> ""
        }
        if (script.isNotBlank()) webView.evaluateJavascript(script, null)
        installNavigationHooks()
    }

    private fun installNavigationHooks() {
        val script = """
            (function() {
              if (window.__dttAndroidNavigationInstalled) return;
              window.__dttAndroidNavigationInstalled = true;
              document.addEventListener('click', function(event) {
                var link = event.target && event.target.closest ? event.target.closest('a') : null;
                if (!link) return;
                var href = link.getAttribute('href') || '';
                if (href === '#catalogo' || href.endsWith('/#catalogo')) {
                  event.preventDefault();
                  if (window.AndroidNavigation) window.AndroidNavigation.openCatalog();
                  return;
                }
                try {
                  var target = new URL(href, window.location.href);
                  if (target.origin === window.location.origin &&
                      target.pathname.replace(/\/$/, '') === '/catalogo' &&
                      window.location.pathname.replace(/\/$/, '') !== '/catalogo') {
                    event.preventDefault();
                    if (window.AndroidNavigation) window.AndroidNavigation.openCatalog();
                    return;
                  }
                  if (target.origin === window.location.origin && target.pathname.replace(/\/$/, '') === '/taxi') {
                    event.preventDefault();
                    if (window.AndroidNavigation) window.AndroidNavigation.openTaxi();
                    return;
                  }
                  if (target.origin === window.location.origin && target.pathname === '/' &&
                      window.location.pathname.replace(/\/$/, '') === '/taxi') {
                    event.preventDefault();
                    if (window.AndroidNavigation) window.AndroidNavigation.openHome();
                  }
                } catch (ignore) {}
              }, true);
            })();
        """.trimIndent()
        webView.evaluateJavascript(script, null)
    }

    private inner class AndroidNavigationBridge {
        @JavascriptInterface
        fun openCatalog() {
            runOnUiThread { navigateCatalog() }
        }

        @JavascriptInterface
        fun openTaxi() {
            runOnUiThread { navigateTaxi() }
        }

        @JavascriptInterface
        fun openHome() {
            runOnUiThread { navigateHome() }
        }
    }

    private inner class StoreWebViewClient : WebViewClient() {
        override fun onPageFinished(view: WebView, url: String?) {
            super.onPageFinished(view, url)
            splashPanel.visibility = View.GONE
            val path = Uri.parse(url.orEmpty()).path.orEmpty()
            if (path.trimEnd('/') == "/catalogo") {
                currentScreen = Screen.CATALOG
                showNavigation(true, "Catálogo")
            } else if (path.trimEnd('/') == "/taxi") {
                currentScreen = Screen.TAXI
                showNavigation(true, "Solicitar taxi")
            } else if (path == "/") {
                if (currentScreen != Screen.CATALOG && currentScreen != Screen.TAXI) {
                    currentScreen = Screen.HOME
                    showNavigation(false, "")
                }
            }
            applyMobileScreen()
        }

        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
            val uri = request.url
            val scheme = uri.scheme ?: return true
            val host = uri.host.orEmpty()

            if (scheme == "http" || scheme == "https") {
                if (host == STORE_HOST || host.endsWith(".vercel.app")) {
                    val path = uri.path.orEmpty()
                    if (path.trimEnd('/') == "/catalogo") {
                        navigateCatalog()
                        return true
                    }
                    if (path == "/taxi") {
                        navigateTaxi()
                        return true
                    }
                    if (path == "/" && currentScreen == Screen.TAXI) {
                        navigateHome()
                        return true
                    }
                    if (uri.fragment == "catalogo") {
                        navigateCatalog()
                        return true
                    }
                    return false
                }
                openExternal(uri)
                return true
            }

            openExternal(uri)
            return true
        }

        override fun onReceivedError(
            view: WebView,
            request: WebResourceRequest,
            error: android.webkit.WebResourceError
        ) {
            super.onReceivedError(view, request, error)
            if (request.isForMainFrame) {
                splashPanel.visibility = View.GONE
                webView.visibility = View.GONE
                errorPanel.visibility = View.VISIBLE
            }
        }
    }

    private fun openExternal(uri: Uri) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, uri))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(
                this,
                "No hay una aplicación disponible para abrir este enlace",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    @Deprecated("Deprecated in Android, retained for file chooser compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == FILE_CHOOSER_REQUEST) {
            val result = if (resultCode == Activity.RESULT_OK && data != null) {
                WebChromeClient.FileChooserParams.parseResult(resultCode, data)
            } else null
            fileCallback?.onReceiveValue(result)
            fileCallback = null
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        if (::webView.isInitialized) webView.saveState(outState)
        super.onSaveInstanceState(outState)
    }

    @Deprecated("Deprecated in Android, retained for compatibility")
    override fun onBackPressed() {
        when (currentScreen) {
            Screen.TAXI -> navigateHome()
            Screen.CATALOG -> {
                val current = webView.url.orEmpty()
                if (current.contains("/producto/") || current.contains("/carrito")) {
                    if (webView.canGoBack()) webView.goBack() else navigateCatalog()
                } else navigateHome()
            }
            Screen.HOME -> {
                if (::webView.isInitialized && webView.canGoBack()) webView.goBack()
                else super.onBackPressed()
            }
        }
    }

    override fun onDestroy() {
        fileCallback?.onReceiveValue(null)
        if (::webView.isInitialized) {
            webView.stopLoading()
            webView.removeJavascriptInterface("AndroidNavigation")
            webView.destroy()
        }
        super.onDestroy()
    }
}
