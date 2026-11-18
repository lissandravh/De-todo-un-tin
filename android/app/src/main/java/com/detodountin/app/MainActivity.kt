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
    private lateinit var topBar: LinearLayout
    private lateinit var topTitle: TextView
    private lateinit var topSubtitle: TextView
    private lateinit var bottomNavigation: LinearLayout
    private var fileCallback: ValueCallback<Array<Uri>>? = null

    private enum class Screen { HOME, CATALOG, TAXI, CART }
    private var currentScreen = Screen.HOME

    companion object {
        private const val HOME_URL = "https://de-todo-un-tin.vercel.app/"
        private const val TAXI_URL = "https://de-todo-un-tin.vercel.app/taxi"
        private const val CART_URL = "https://de-todo-un-tin.vercel.app/carrito"
        private const val STORE_HOST = "de-todo-un-tin.vercel.app"
        private const val FILE_CHOOSER_REQUEST = 4102
        private val BRAND_BLUE = Color.rgb(35, 119, 105)
        private val BRAND_DARK = Color.rgb(24, 62, 61)
        private val BRAND_TEAL = Color.rgb(48, 133, 116)
        private val BRAND_CORAL = Color.rgb(242, 119, 94)
        private val BRAND_CREAM = Color.rgb(250, 247, 240)
        private val TEXT_MUTED = Color.rgb(105, 119, 112)
        private val SELECTED_BG = Color.rgb(222, 239, 231)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = BRAND_DARK
        window.navigationBarColor = BRAND_CREAM
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.WHITE)
        }

        topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(18), dp(8), dp(18), dp(8))
            background = android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(BRAND_DARK, BRAND_TEAL)
            ).apply {
                cornerRadii = floatArrayOf(0f, 0f, 0f, 0f, dp(24).toFloat(), dp(24).toFloat(), dp(24).toFloat(), dp(24).toFloat())
            }
            elevation = dp(5).toFloat()
        }
        val logoBubble = FrameLayout(this).apply {
            background = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.OVAL
                setColor(Color.WHITE)
            }
            addView(ImageView(this@MainActivity).apply {
                setImageResource(com.detodountin.app.R.drawable.ic_store_logo)
                scaleType = ImageView.ScaleType.FIT_CENTER
                setPadding(dp(5), dp(5), dp(5), dp(5))
            }, FrameLayout.LayoutParams(-1, -1))
        }
        topBar.addView(logoBubble, LinearLayout.LayoutParams(dp(44), dp(44)))
        val heading = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(11), 0, 0, 0)
        }
        topTitle = TextView(this).apply {
            text = "De todo un Tin"
            textSize = 17f
            setTextColor(Color.WHITE)
            setTypeface(null, android.graphics.Typeface.BOLD)
            letterSpacing = .01f
        }
        topSubtitle = TextView(this).apply {
            text = "TODO LO QUE BUSCAS, MÁS CERCA"
            textSize = 9f
            setTextColor(Color.rgb(218, 239, 229))
            letterSpacing = .08f
        }
        heading.addView(topTitle)
        heading.addView(topSubtitle, LinearLayout.LayoutParams(-2, -2).apply { topMargin = dp(2) })
        topBar.addView(heading, LinearLayout.LayoutParams(0, -2, 1f))
        val headerMark = TextView(this).apply {
            text = "✦"
            textSize = 21f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(255, 220, 167))
            background = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.OVAL
                setColor(Color.argb(38, 255, 255, 255))
            }
        }
        topBar.addView(headerMark, LinearLayout.LayoutParams(dp(38), dp(38)))
        root.addView(topBar, LinearLayout.LayoutParams(-1, dp(72)))

        progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            isIndeterminate = false
            max = 100
            progressTintList = android.content.res.ColorStateList.valueOf(BRAND_BLUE)
            progressBackgroundTintList = android.content.res.ColorStateList.valueOf(Color.rgb(241, 245, 249))
            visibility = View.GONE
        }
        root.addView(progress, LinearLayout.LayoutParams(-1, dp(3)))

        val content = FrameLayout(this).apply { setBackgroundColor(Color.rgb(247, 249, 252)) }
        webView = WebView(this).apply {
            setBackgroundColor(Color.rgb(247, 249, 252))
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
                        Toast.makeText(this@MainActivity, "No se encontró un selector de archivos", Toast.LENGTH_SHORT).show()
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
                setTextColor(TEXT_MUTED)
                gravity = Gravity.CENTER
            })
            addView(ProgressBar(this@MainActivity).apply {
                isIndeterminate = true
                indeterminateTintList = android.content.res.ColorStateList.valueOf(BRAND_BLUE)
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
                    updateNativeChrome()
                    webView.loadUrl(HOME_URL)
                }
            })
        }

        content.addView(webView, FrameLayout.LayoutParams(-1, -1))
        content.addView(splashPanel, FrameLayout.LayoutParams(-1, -1))
        content.addView(errorPanel, FrameLayout.LayoutParams(-1, -1))
        root.addView(content, LinearLayout.LayoutParams(-1, 0, 1f))

        bottomNavigation = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setBackgroundColor(BRAND_CREAM)
            setPadding(dp(8), dp(7), dp(8), dp(7))
            elevation = dp(10).toFloat()
        }
        root.addView(bottomNavigation, LinearLayout.LayoutParams(-1, dp(72)))
        setContentView(root)
        buildBottomNavigation()
        updateNativeChrome()

        if (savedInstanceState == null) {
            webView.loadUrl(HOME_URL)
        } else {
            val restored = webView.restoreState(savedInstanceState)
            if (restored == null) webView.loadUrl(HOME_URL) else {
                splashPanel.visibility = View.GONE
                applyAndroidPresentation()
            }
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun buildBottomNavigation() {
        bottomNavigation.removeAllViews()
        addNavigationItem("⌂", "Inicio", Screen.HOME) { navigateHome() }
        addNavigationItem("▤", "Catálogo", Screen.CATALOG) { navigateCatalog() }
        addNavigationItem("↗", "Taxi", Screen.TAXI) { navigateTaxi() }
        addNavigationItem("▣", "Carrito", Screen.CART) { navigateCart() }
    }

    private fun addNavigationItem(symbol: String, label: String, screen: Screen, action: () -> Unit) {
        val selected = currentScreen == screen
        val item = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(3), dp(4), dp(3), dp(3))
            background = android.graphics.drawable.GradientDrawable().apply {
                cornerRadius = dp(16).toFloat()
                setColor(if (selected) SELECTED_BG else Color.TRANSPARENT)
            }
            isClickable = true
            isFocusable = true
            contentDescription = label
            setOnClickListener { action() }
        }
        item.addView(TextView(this).apply {
            text = symbol
            textSize = 23f
            gravity = Gravity.CENTER
            setTypeface(null, android.graphics.Typeface.BOLD)
            setTextColor(if (selected) BRAND_BLUE else TEXT_MUTED)
        })
        item.addView(TextView(this).apply {
            text = label
            textSize = 10.5f
            gravity = Gravity.CENTER
            setTextColor(if (selected) BRAND_DARK else TEXT_MUTED)
            if (selected) setTypeface(null, android.graphics.Typeface.BOLD)
        })
        bottomNavigation.addView(item, LinearLayout.LayoutParams(0, -1, 1f).apply {
            leftMargin = dp(3)
            rightMargin = dp(3)
        })
    }

    private fun updateNativeChrome() {
        topTitle.text = when (currentScreen) {
            Screen.HOME -> "De todo un Tin"
            Screen.CATALOG -> "Catálogo"
            Screen.TAXI -> "Solicitar taxi"
            Screen.CART -> "Mi carrito"
        }
        topSubtitle.text = when (currentScreen) {
            Screen.HOME -> "TODO LO QUE BUSCAS, MÁS CERCA"
            Screen.CATALOG -> "DESCUBRE Y ELIGE TUS PRODUCTOS"
            Screen.TAXI -> "TU VIAJE, MÁS FÁCIL"
            Screen.CART -> "REVISA TU SELECCIÓN"
        }
        buildBottomNavigation()
    }

    private fun navigateHome() {
        currentScreen = Screen.HOME
        errorPanel.visibility = View.GONE
        webView.visibility = View.VISIBLE
        updateNativeChrome()
        if (webView.url.orEmpty().substringBefore("#").trimEnd('/') != HOME_URL.trimEnd('/')) webView.loadUrl(HOME_URL)
        else applyAndroidPresentation()
    }

    private fun navigateCatalog() {
        currentScreen = Screen.CATALOG
        errorPanel.visibility = View.GONE
        webView.visibility = View.VISIBLE
        updateNativeChrome()
        if (webView.url.orEmpty().substringBefore("#").trimEnd('/') != HOME_URL.trimEnd('/')) webView.loadUrl(HOME_URL)
        else applyAndroidPresentation()
    }

    private fun navigateTaxi() {
        currentScreen = Screen.TAXI
        errorPanel.visibility = View.GONE
        webView.visibility = View.VISIBLE
        updateNativeChrome()
        if (!webView.url.orEmpty().startsWith(TAXI_URL)) webView.loadUrl(TAXI_URL) else applyAndroidPresentation()
    }

    private fun navigateCart() {
        currentScreen = Screen.CART
        errorPanel.visibility = View.GONE
        webView.visibility = View.VISIBLE
        updateNativeChrome()
        if (!webView.url.orEmpty().startsWith(CART_URL)) webView.loadUrl(CART_URL) else applyAndroidPresentation()
    }

    private fun applyAndroidPresentation() {
        val screenCss = when (currentScreen) {
            Screen.HOME -> """
                #catalogo{display:none!important;}
                .hero{position:relative!important;overflow:hidden!important;display:flex!important;flex-direction:column!important;justify-content:center!important;align-items:stretch!important;box-sizing:border-box!important;min-height:calc(100vh - 12px)!important;padding:36px 22px 34px!important;border-radius:0 0 34px 34px!important;background:linear-gradient(145deg,#183e3d 0%,#286f62 58%,#4c9b7e 100%)!important;color:#fff!important;}
                .hero:before{content:''!important;position:absolute!important;width:250px!important;height:250px!important;border-radius:50%!important;background:rgba(255,255,255,.07)!important;right:-95px!important;top:-90px!important;pointer-events:none!important;}
                .hero:after{content:''!important;position:absolute!important;width:170px!important;height:170px!important;border-radius:50%!important;border:1px solid rgba(255,255,255,.16)!important;right:-45px!important;bottom:-80px!important;pointer-events:none!important;}
                .hero-copy{position:relative!important;z-index:2!important;width:100%!important;max-width:720px!important;margin:0 auto!important;}
                .hero .eyebrow{display:inline-flex!important;align-items:center!important;padding:8px 12px!important;border-radius:30px!important;background:rgba(255,255,255,.13)!important;color:#f9d8a6!important;font-size:10px!important;letter-spacing:1.2px!important;font-weight:800!important;}
                .hero h1{font-size:clamp(34px,9vw,44px)!important;line-height:1.08!important;margin:19px 0 14px!important;color:#fff!important;letter-spacing:-1px!important;}
                .hero h1 em{color:#ffd29a!important;font-style:normal!important;}
                .hero p{font-size:15px!important;line-height:1.7!important;max-width:620px!important;color:#e5f1eb!important;}
                .hero-art{position:relative!important;z-index:1!important;display:flex!important;align-self:center!important;margin:24px auto 0!important;max-width:260px!important;transform:scale(.96)!important;transform-origin:center!important;}
                .hero-art .art-card{background:#fff9ef!important;color:#204744!important;border:1px solid rgba(255,255,255,.55)!important;border-radius:26px!important;box-shadow:0 18px 42px rgba(9,35,32,.22)!important;}
                .hero-art .art-card strong{color:#d96e55!important;}
                .hero-art .art-goods span{background:#f6eadb!important;border-radius:16px!important;}
                .hero-actions{position:relative!important;z-index:3!important;display:flex!important;flex-direction:column!important;gap:12px!important;margin-top:25px!important;}
                .hero-actions .button{width:100%!important;min-height:56px!important;justify-content:center!important;border-radius:17px!important;font-size:15px!important;font-weight:800!important;box-shadow:0 8px 18px rgba(8,34,31,.12)!important;}
                .hero-actions .button-light{background:#ffd19a!important;color:#294c43!important;border:0!important;}
                .hero-actions .button-outline{background:rgba(255,255,255,.08)!important;border:1px solid rgba(255,255,255,.5)!important;color:#fff!important;}
            """.trimIndent()
            Screen.CATALOG -> """
                .hero{display:none!important;}
                #catalogo{display:block!important;margin:0!important;padding:22px 14px 34px!important;background:#faf7f0!important;}
                .section-heading{align-items:flex-start!important;margin-bottom:18px!important;}
                .section-heading .eyebrow{color:#b76a50!important;letter-spacing:1.2px!important;}
                .section-heading h2{font-size:25px!important;color:#1b4943!important;letter-spacing:-.5px!important;}
                .section-heading p{color:#74827a!important;font-size:13px!important;}
                .result-count{background:#e2efe8!important;color:#286f62!important;border-radius:30px!important;padding:7px 10px!important;font-size:11px!important;font-weight:800!important;}
                .filters{display:flex!important;flex-direction:column!important;gap:11px!important;margin-bottom:18px!important;}
                .search-box,.select-box,.price-filter{width:100%!important;box-sizing:border-box!important;border:1px solid #e6e2d8!important;border-radius:15px!important;background:#fff!important;padding:12px 14px!important;box-shadow:0 3px 12px rgba(34,64,52,.04)!important;}
                .search-box input,.select-box select,.price-filter input{font-size:14px!important;color:#25443d!important;}
                .product-grid{grid-template-columns:repeat(2,minmax(0,1fr))!important;gap:13px!important;}
                .product-card{border:1px solid #eee9df!important;border-radius:19px!important;overflow:hidden!important;background:#fff!important;box-shadow:0 5px 18px rgba(38,67,56,.07)!important;}
                .product-image{height:142px!important;background:#f3eee4!important;}
                .product-image img{object-fit:cover!important;}
                .available-tag{background:#e1f1e8!important;color:#28705e!important;border-radius:30px!important;font-size:9px!important;font-weight:800!important;}
                .product-info{padding:12px!important;}
                .product-category{color:#c07459!important;font-size:10px!important;font-weight:800!important;text-transform:uppercase!important;letter-spacing:.6px!important;}
                .product-info h3{font-size:14px!important;line-height:1.25!important;color:#24453e!important;margin:5px 0!important;}
                .product-info p{font-size:11px!important;line-height:1.4!important;color:#7b8780!important;}
                .product-bottom{align-items:center!important;gap:7px!important;flex-wrap:wrap!important;}
                .product-bottom strong{font-size:15px!important;color:#1e6657!important;}
                .add-button{font-size:11px!important;padding:9px 10px!important;border:0!important;border-radius:11px!important;background:#286f62!important;color:#fff!important;}
            """.trimIndent()
            Screen.TAXI -> """
                .taxi-page{max-width:720px!important;margin:0 auto!important;padding:22px 14px 32px!important;background:#faf7f0!important;}
                .taxi-page .page-title{padding:20px!important;margin:0 0 17px!important;border-radius:22px!important;background:linear-gradient(135deg,#e2efe8,#f9eadb)!important;}
                .taxi-page .page-title .eyebrow{color:#b86c52!important;letter-spacing:1.1px!important;font-weight:800!important;}
                .taxi-page .page-title h1{font-size:29px!important;margin:8px 0!important;color:#204b43!important;}
                .taxi-page .page-title p{font-size:13px!important;line-height:1.55!important;color:#65776e!important;}
                .taxi-page .checkout-layout{display:flex!important;flex-direction:column!important;gap:16px!important;}
                .taxi-page .checkout-form{display:flex!important;flex-direction:column!important;gap:14px!important;width:100%!important;}
                .taxi-page .form-card{display:flex!important;flex-direction:column!important;gap:15px!important;padding:18px!important;margin:0!important;border:1px solid #e9e4d9!important;border-radius:20px!important;background:#fff!important;box-shadow:0 5px 18px rgba(35,70,57,.06)!important;}
                .taxi-page .form-card h2{font-size:18px!important;margin:0 0 2px!important;color:#24594d!important;}
                .taxi-page .form-card label:not(.checkbox-label){display:flex!important;flex-direction:column!important;align-items:stretch!important;gap:8px!important;font-size:13px!important;line-height:1.4!important;font-weight:700!important;color:#3c554b!important;}
                .taxi-page .form-card input:not([type=checkbox]),.taxi-page .form-card select,.taxi-page .form-card textarea{display:block!important;width:100%!important;min-height:53px!important;box-sizing:border-box!important;padding:12px 14px!important;border:1px solid #e3e5dc!important;border-radius:13px!important;background:#fcfcf9!important;font-size:16px!important;color:#29483f!important;}
                .taxi-page .form-card textarea{min-height:104px!important;resize:vertical!important;}
                .taxi-page .form-grid{display:grid!important;grid-template-columns:1fr!important;gap:14px!important;}
                .taxi-page .checkbox-group{display:flex!important;flex-direction:column!important;gap:12px!important;padding:4px 0!important;}
                .taxi-page .checkbox-label{display:flex!important;flex-direction:row!important;align-items:center!important;gap:11px!important;min-height:38px!important;font-size:13px!important;color:#3c554b!important;}
                .taxi-page input[type=checkbox]{width:21px!important;height:21px!important;min-height:21px!important;flex:0 0 21px!important;accent-color:#287665!important;}
                .taxi-page .full-button{display:flex!important;width:100%!important;min-height:57px!important;justify-content:center!important;border-radius:15px!important;background:#e9785d!important;color:#fff!important;font-size:15px!important;font-weight:800!important;box-shadow:0 8px 18px rgba(213,107,81,.2)!important;}
                .taxi-page .privacy-note{font-size:12px!important;line-height:1.55!important;color:#718078!important;margin:2px 0!important;}
                .taxi-page .taxi-summary{padding:18px!important;border:1px solid #dcebe2!important;border-radius:20px!important;background:#edf5ef!important;}
                .taxi-page .taxi-summary h2{font-size:18px!important;color:#24594d!important;}
                .taxi-page .taxi-summary strong{overflow-wrap:anywhere!important;color:#2c5046!important;}
                .taxi-page .back-link{align-self:flex-start!important;padding:8px 0!important;color:#287665!important;}
            """.trimIndent()
            Screen.CART -> ""
        }
        val catalogFlag = currentScreen == Screen.CATALOG
        val homeFlag = currentScreen == Screen.HOME
        val script = """
            (function() {
              var id='dtt-android-native-theme';
              var style=document.getElementById(id);
              if(!style){style=document.createElement('style');style.id=id;document.head.appendChild(style);}
              style.textContent = `
                :root{color-scheme:light}
                html,body{background:#faf7f0!important}
                body{padding-bottom:8px!important;color:#29483f!important}
                .site-header,body>footer,.footer{display:none!important}
                main{padding-top:0!important}
                .inner-page{max-width:900px!important;margin:0 auto!important;padding:20px 14px 30px!important}
                .page-title{margin-bottom:18px!important}
                .page-title h1{font-size:27px!important;line-height:1.18!important;color:#0b3d78!important}
                .page-title p{font-size:14px!important;color:#64748b!important}
                .hero{border-radius:0 0 24px 24px!important;padding:28px 20px!important;min-height:unset!important}
                .hero h1{font-size:31px!important;line-height:1.15!important}
                .hero-art{display:flex!important}
                .hero-actions{display:flex!important;flex-direction:column!important;gap:10px!important}
                .hero-actions .button{width:100%!important;justify-content:center!important}
                .dtt-home-featured,.dtt-home-featured-heading,.dtt-home-featured-list,.dtt-home-featured-all{display:none!important}
                .dtt-floating-cart{position:fixed!important;right:17px!important;bottom:16px!important;z-index:2147483000!important;width:62px!important;height:62px!important;border:0!important;border-radius:22px!important;background:#286f62!important;color:#fff!important;box-shadow:0 8px 23px rgba(32,91,76,.3)!important;display:flex!important;align-items:center!important;justify-content:center!important;font-size:27px!important;cursor:pointer!important;transition:transform .18s ease,box-shadow .18s ease!important}
                .dtt-floating-cart:active{transform:scale(.92)!important}
                .dtt-floating-cart-badge{position:absolute!important;top:-5px!important;right:-5px!important;min-width:23px!important;height:23px!important;padding:0 5px!important;border:2px solid #faf7f0!important;border-radius:20px!important;background:#e9785d!important;color:#fff!important;font-size:11px!important;font-weight:800!important;display:flex!important;align-items:center!important;justify-content:center!important}
                @keyframes dttCartPulse{0%{transform:scale(1)}45%{transform:scale(1.13)}100%{transform:scale(1)}}
                .dtt-cart-pulse{animation:dttCartPulse .32s ease!important}
                .dtt-native-press{transition:transform .16s ease,opacity .16s ease!important}
                .dtt-native-press:active,.hero-actions .button:active,.add-button:active,.full-button:active{transform:scale(.97)!important;opacity:.9!important}
                .hero-actions .button,.add-button,.full-button{transition:transform .16s ease,opacity .16s ease,box-shadow .16s ease!important}
                .filters{display:flex!important;flex-direction:column!important;gap:10px!important}
                .search-box,.select-box,.price-filter{width:100%!important;box-sizing:border-box!important}
                .product-grid{grid-template-columns:repeat(2,minmax(0,1fr))!important;gap:11px!important}
                .product-card{border-radius:16px!important;overflow:hidden!important;box-shadow:0 3px 14px rgba(15,35,70,.07)!important}
                .product-info{padding:11px!important}
                .product-info h3{font-size:14px!important;line-height:1.25!important}
                .product-info p{font-size:12px!important}
                .product-bottom{align-items:center!important;gap:5px!important;flex-wrap:wrap!important}
                .add-button{font-size:12px!important;padding:8px 10px!important}
                .checkout-layout,.cart-layout{display:flex!important;flex-direction:column!important;gap:14px!important}
                .form-card,.summary-card,.cart-item{border-radius:16px!important;box-shadow:0 3px 14px rgba(15,35,70,.06)!important}
                .form-card{padding:16px!important;margin-bottom:12px!important}
                .form-card h2,.summary-card h2{font-size:18px!important;color:#0b3d78!important}
                .form-grid{display:grid!important;grid-template-columns:1fr!important;gap:12px!important}
                .form-card input,.form-card select,.form-card textarea{width:100%!important;min-height:46px!important;box-sizing:border-box!important;border-radius:10px!important;font-size:16px!important}
                .form-card textarea{min-height:92px!important}
                .delivery-options{display:flex!important;flex-direction:column!important;gap:9px!important}
                .delivery-option{border-radius:12px!important;padding:13px!important}
                .full-button{width:100%!important;min-height:50px!important;border-radius:13px!important;justify-content:center!important}
                .cart-item{display:flex!important;gap:10px!important;padding:12px!important;flex-wrap:wrap!important}
                .cart-thumb{width:68px!important;height:68px!important;flex-shrink:0!important}
                .summary-card{padding:16px!important}
                .summary-total{font-size:17px!important}
                .privacy-note{font-size:12px!important;line-height:1.5!important}
                .back-link{padding:10px 0!important}
                ${screenCss}
              `;
              function dttRemoveFloatingCart(){
                var old=document.getElementById('dtt-floating-cart');
                if(old)old.remove();
              }
              function dttCartCount(){
                try{
                  var rows=JSON.parse(localStorage.getItem('detodountin-cart')||'[]');
                  return rows.reduce(function(total,row){return total+Math.max(0,Number(row.quantity)||0);},0);
                }catch(ignore){return 0;}
              }
              function dttUpdateFloatingCart(){
                var button=document.getElementById('dtt-floating-cart');
                if(!button)return;
                var badge=button.querySelector('.dtt-floating-cart-badge');
                var count=dttCartCount();
                var previous=Number(button.dataset.count||'-1');
                if(previous>=0&&previous!==count){
                  button.classList.remove('dtt-cart-pulse');
                  void button.offsetWidth;
                  button.classList.add('dtt-cart-pulse');
                }
                button.dataset.count=String(count);
                if(badge){badge.textContent=count>99?'99+':String(count);badge.style.display=count>0?'flex':'none';}
                button.setAttribute('aria-label',count>0?'Abrir carrito, '+count+' artículos':'Abrir carrito');
              }
              function dttInstallFloatingCart(){
                var button=document.getElementById('dtt-floating-cart');
                if(!button){
                  button=document.createElement('button');
                  button.id='dtt-floating-cart';
                  button.className='dtt-floating-cart dtt-native-press';
                  button.type='button';
                  button.innerHTML='<span aria-hidden="true">🛒</span><span class="dtt-floating-cart-badge"></span>';
                  button.addEventListener('click',function(){
                    if(window.AndroidNavigation){window.AndroidNavigation.openCart();}
                    else{window.location.href='/carrito';}
                  });
                  document.body.appendChild(button);
                }
                dttUpdateFloatingCart();
                if(!window.__dttStorageHook){
                  window.__dttStorageHook=true;
                  var originalSetItem=Storage.prototype.setItem;
                  Storage.prototype.setItem=function(key,value){
                    originalSetItem.apply(this,arguments);
                    if(key==='detodountin-cart')window.dispatchEvent(new Event('dtt-cart-changed'));
                  };
                  window.addEventListener('dtt-cart-changed',dttUpdateFloatingCart);
                }
              }
              if(${catalogFlag}){dttInstallFloatingCart();}else{dttRemoveFloatingCart();}
              if(window.AndroidNavigation && !window.__dttAndroidHooks){
                window.__dttAndroidHooks=true;
                document.addEventListener('click',function(event){
                  var link=event.target&&event.target.closest?event.target.closest('a'):null;
                  if(!link)return;
                  var href=link.getAttribute('href')||'';
                  if(href==='#catalogo'||href.endsWith('/#catalogo')){
                    event.preventDefault();window.AndroidNavigation.openCatalog();return;
                  }
                  try{
                    var target=new URL(href,window.location.href);
                    if(target.origin===window.location.origin){
                      if(target.pathname.replace(/\/$/,'')==='/taxi'){event.preventDefault();window.AndroidNavigation.openTaxi();return;}
                      if(target.pathname.replace(/\/$/,'')==='/carrito'){event.preventDefault();window.AndroidNavigation.openCart();return;}
                      if(target.pathname==='/'){event.preventDefault();window.AndroidNavigation.openHome();return;}
                    }
                  }catch(ignore){}
                },true);
              }
              if(${catalogFlag}) {
                setTimeout(function(){var el=document.getElementById('catalogo');if(el)el.scrollIntoView({block:'start'});},120);
              } else { window.scrollTo(0,0); }
            })();
        """.trimIndent()
        webView.evaluateJavascript(script, null)
        updateNativeChrome()
    }

    private inner class AndroidNavigationBridge {
        @JavascriptInterface fun openCatalog() { runOnUiThread { navigateCatalog() } }
        @JavascriptInterface fun openTaxi() { runOnUiThread { navigateTaxi() } }
        @JavascriptInterface fun openCart() { runOnUiThread { navigateCart() } }
        @JavascriptInterface fun openHome() { runOnUiThread { navigateHome() } }
    }

    private inner class StoreWebViewClient : WebViewClient() {
        override fun onPageFinished(view: WebView, url: String?) {
            super.onPageFinished(view, url)
            splashPanel.visibility = View.GONE
            val path = Uri.parse(url ?: HOME_URL).path.orEmpty()
            when {
                path == "/taxi" -> currentScreen = Screen.TAXI
                path == "/carrito" || path == "/pedido" -> currentScreen = Screen.CART
                path.startsWith("/producto/") -> currentScreen = Screen.CATALOG
                path == "/" && currentScreen != Screen.CATALOG -> currentScreen = Screen.HOME
            }
            applyAndroidPresentation()
        }

        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
            val uri = request.url
            val scheme = uri.scheme ?: return true
            if (scheme == "http" || scheme == "https") {
                if (uri.host == STORE_HOST) {
                    when {
                        uri.path == "/taxi" -> { navigateTaxi(); return true }
                        uri.path == "/carrito" -> { navigateCart(); return true }
                        uri.fragment == "catalogo" -> { navigateCatalog(); return true }
                    }
                    return false
                }
                openExternal(uri)
                return true
            }
            openExternal(uri)
            return true
        }

        override fun onReceivedError(view: WebView, request: WebResourceRequest, error: android.webkit.WebResourceError) {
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
            Toast.makeText(this, "No hay una aplicación disponible para abrir este enlace", Toast.LENGTH_SHORT).show()
        }
    }

    @Deprecated("Deprecated in Android, retained for file chooser compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == FILE_CHOOSER_REQUEST) {
            val result = if (resultCode == Activity.RESULT_OK && data != null) WebChromeClient.FileChooserParams.parseResult(resultCode, data) else null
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
        val path = Uri.parse(webView.url ?: HOME_URL).path.orEmpty()
        when {
            path == "/pedido" || path.startsWith("/producto/") -> if (webView.canGoBack()) webView.goBack() else navigateHome()
            currentScreen == Screen.TAXI || currentScreen == Screen.CART || currentScreen == Screen.CATALOG -> navigateHome()
            ::webView.isInitialized && webView.canGoBack() -> webView.goBack()
            else -> super.onBackPressed()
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
