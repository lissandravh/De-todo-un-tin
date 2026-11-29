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
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.SslErrorHandler
import android.webkit.WebResourceError
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import org.json.JSONObject
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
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
    private lateinit var headerMenu: TextView
    private lateinit var headerLogo: FrameLayout
    private lateinit var headerCart: TextView
    private lateinit var headerCartBadge: TextView
    private lateinit var bottomNavigation: LinearLayout
    private lateinit var homePanel: android.widget.ScrollView
    private lateinit var taxiPanel: android.widget.ScrollView
    private lateinit var infoPanel: LinearLayout
    private lateinit var taxiOrigin: android.widget.EditText
    private lateinit var taxiDestination: android.widget.EditText
    private lateinit var taxiPeople: android.widget.EditText
    private lateinit var taxiName: android.widget.EditText
    private lateinit var taxiPhone: android.widget.EditText
    private lateinit var taxiNotes: android.widget.EditText
    private lateinit var taxiTransport: android.widget.Spinner
    private lateinit var taxiPayment: android.widget.Spinner
    private lateinit var taxiLuggage: android.widget.CheckBox
    private lateinit var taxiPet: android.widget.CheckBox
    private var fileCallback: ValueCallback<Array<Uri>>? = null

    private enum class Screen { HOME, CATALOG, TAXI, CART, PRODUCT, INFO, TRANSPORTS, PAYMENTS }
    private var currentScreen = Screen.HOME

    companion object {
        private const val HOME_URL = "https://de-todo-un-tin.vercel.app/"
        private const val TAXI_URL = "https://de-todo-un-tin.vercel.app/taxi"
        private const val CART_URL = "https://de-todo-un-tin.vercel.app/carrito"
        private const val TRANSPORTS_URL = "https://de-todo-un-tin.vercel.app/transportes"
        private const val PAYMENTS_URL = "https://de-todo-un-tin.vercel.app/informacion"
        private const val STORE_HOST = "de-todo-un-tin.vercel.app"
        private const val FILE_CHOOSER_REQUEST = 4102
        private val BRAND_BLUE = Color.rgb(21, 94, 239)
        private val BRAND_DARK = Color.rgb(11, 45, 104)
        private val BRAND_TEAL = Color.rgb(28, 99, 220)
        private val BRAND_CORAL = Color.rgb(21, 94, 239)
        private val BRAND_CREAM = Color.rgb(247, 249, 252)
        private val TEXT_MUTED = Color.rgb(107, 120, 144)
        private val SELECTED_BG = Color.rgb(234, 242, 255)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = BRAND_DARK
        window.navigationBarColor = Color.WHITE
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
                intArrayOf(BRAND_DARK, BRAND_BLUE)
            ).apply {
                cornerRadii = floatArrayOf(0f, 0f, 0f, 0f, dp(24).toFloat(), dp(24).toFloat(), dp(24).toFloat(), dp(24).toFloat())
            }
            elevation = dp(5).toFloat()
        }
        headerMenu = TextView(this).apply {
            text = "☰"
            textSize = 25f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            visibility = View.GONE
            isClickable = true
            isFocusable = true
            contentDescription = "Abrir menú"
            setOnClickListener { showNavigationMenu(this) }
        }
        topBar.addView(headerMenu, LinearLayout.LayoutParams(dp(42), dp(44)))
        headerLogo = FrameLayout(this).apply {
            background = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.OVAL
                setColor(Color.WHITE)
            }
            addView(ImageView(this@MainActivity).apply {
                setImageResource(com.detodountin.app.R.drawable.ic_store_logo)
                scaleType = ImageView.ScaleType.FIT_CENTER
                setPadding(dp(4), dp(4), dp(4), dp(4))
            }, FrameLayout.LayoutParams(-1, -1))
        }
        topBar.addView(headerLogo, LinearLayout.LayoutParams(dp(54), dp(54)))
        headerLogo.setOnClickListener { navigateHome() }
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
            setTextColor(Color.rgb(220, 232, 255))
            letterSpacing = .08f
        }
        heading.addView(topTitle)
        heading.addView(topSubtitle, LinearLayout.LayoutParams(-2, -2).apply { topMargin = dp(2) })
        topBar.addView(heading, LinearLayout.LayoutParams(0, -2, 1f))
        headerCart = TextView(this).apply {
            text = "🛒"
            textSize = 21f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            contentDescription = "Abrir carrito"
            isClickable = true
            isFocusable = true
            background = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.OVAL
                setColor(Color.argb(42, 255, 255, 255))
                setStroke(dp(1), Color.argb(90, 255, 255, 255))
            }
            setOnClickListener { navigateCart() }
        }
        val cartHolder = FrameLayout(this)
        cartHolder.addView(headerCart, FrameLayout.LayoutParams(dp(50), dp(50), Gravity.CENTER))
        headerCartBadge = TextView(this).apply {
            textSize = 11f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setTypeface(null, android.graphics.Typeface.BOLD)
            visibility = View.GONE
            background = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.OVAL
                setColor(Color.rgb(245, 55, 55))
                setStroke(dp(1), Color.WHITE)
            }
        }
        cartHolder.addView(headerCartBadge, FrameLayout.LayoutParams(dp(22), dp(22), Gravity.TOP or Gravity.END))
        topBar.addView(cartHolder, LinearLayout.LayoutParams(dp(54), dp(54)))
        root.addView(topBar, LinearLayout.LayoutParams(-1, dp(74)))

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
            settings.databaseEnabled = false
            settings.loadsImagesAutomatically = true
            settings.javaScriptCanOpenWindowsAutomatically = false
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            settings.setSupportMultipleWindows(false)
            settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
            settings.safeBrowsingEnabled = true
            CookieManager.getInstance().setAcceptCookie(true)
            CookieManager.getInstance().setAcceptThirdPartyCookies(this, false)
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

        if (WebViewFeature.isFeatureSupported(WebViewFeature.WEB_MESSAGE_LISTENER)) {
            WebViewCompat.addWebMessageListener(
                webView,
                "AndroidNavigationNative",
                setOf("https://$STORE_HOST")
            ) { _, message, sourceOrigin, isMainFrame, _ ->
                if (!isMainFrame || sourceOrigin.scheme != "https" || sourceOrigin.host != STORE_HOST) {
                    return@addWebMessageListener
                }
                val data = message.data ?: return@addWebMessageListener
                val payload = runCatching { JSONObject(data) }.getOrNull()
                    ?: return@addWebMessageListener
                runOnUiThread {
                    when (payload.optString("action")) {
                        "updateCartCount" -> renderCartBadge(payload.optInt("count", 0))
                        "openCatalog" -> navigateCatalog()
                        "openTaxi" -> navigateTaxi()
                        "openCart" -> navigateCart()
                        "openHome" -> navigateHome()
                        "openInfo" -> navigateInfo()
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
        homePanel = createHomePanel()
        content.addView(homePanel, FrameLayout.LayoutParams(-1, -1))
        content.addView(splashPanel, FrameLayout.LayoutParams(-1, -1))
        content.addView(errorPanel, FrameLayout.LayoutParams(-1, -1))
        taxiPanel = createTaxiPanel()
        content.addView(taxiPanel, FrameLayout.LayoutParams(-1, -1))
        infoPanel = createInfoPanel()
        content.addView(infoPanel, FrameLayout.LayoutParams(-1, -1))
        root.addView(content, LinearLayout.LayoutParams(-1, 0, 1f))

        bottomNavigation = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.WHITE)
            setPadding(dp(8), dp(7), dp(8), dp(7))
            elevation = dp(12).toFloat()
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
        addNavigationItem("🏠", "Inicio", Screen.HOME) { navigateHome() }
        addNavigationItem("🛍️", "Catálogo", Screen.CATALOG) { navigateCatalog() }
        addNavigationItem("🚕", "Taxi", Screen.TAXI) { navigateTaxi() }
        addNavigationItem("ℹ️", "Información", Screen.INFO) { navigateInfo() }
    }

    private fun createNavigationGlyph(kind: String, selected: Boolean): View = object : View(this) {
        private val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
        override fun onDraw(canvas: android.graphics.Canvas) {
            super.onDraw(canvas)
            val scale = minOf(width, height) / 32f
            canvas.save()
            canvas.translate((width - 32f * scale) / 2f, (height - 32f * scale) / 2f)
            canvas.scale(scale, scale)
            p.color = if (selected) BRAND_BLUE else Color.rgb(78, 91, 112)
            p.style = android.graphics.Paint.Style.FILL
            when (kind) {
                "home" -> {
                    val roof = android.graphics.Path().apply { moveTo(2f,15f); lineTo(16f,3f); lineTo(30f,15f); lineTo(27f,18f); lineTo(16f,8f); lineTo(5f,18f); close() }
                    canvas.drawPath(roof,p); canvas.drawRoundRect(6f,15f,26f,30f,3f,3f,p)
                    p.color = Color.WHITE; canvas.drawRect(13f,21f,19f,30f,p)
                }
                "bag" -> {
                    canvas.drawRoundRect(4f,11f,28f,30f,4f,4f,p)
                    p.style = android.graphics.Paint.Style.STROKE; p.strokeWidth=3f
                    canvas.drawArc(10f,2f,22f,19f,180f,180f,false,p); p.style=android.graphics.Paint.Style.FILL
                }
                "taxi" -> {
                    canvas.drawRoundRect(2f,12f,30f,26f,5f,5f,p)
                    val roof=android.graphics.Path().apply{moveTo(7f,12f);lineTo(11f,5f);lineTo(22f,5f);lineTo(26f,12f);close()}
                    canvas.drawPath(roof,p); canvas.drawRect(13f,1f,20f,5f,p)
                    p.color=Color.WHITE; canvas.drawCircle(8f,27f,4f,p); canvas.drawCircle(24f,27f,4f,p)
                }
                else -> {
                    canvas.drawCircle(16f,16f,14f,p); p.color=Color.WHITE
                    p.textSize=23f; p.typeface=android.graphics.Typeface.DEFAULT_BOLD
                    canvas.drawText("i",12.5f,24f,p)
                }
            }
            canvas.restore()
        }
    }

    private fun addNavigationItem(symbol: String, label: String, screen: Screen, action: () -> Unit) {
        val selected = currentScreen == screen
        val kind = when (screen) { Screen.HOME -> "home"; Screen.CATALOG -> "bag"; Screen.TAXI -> "taxi"; else -> "info" }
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
        item.addView(createNavigationGlyph(kind, selected), LinearLayout.LayoutParams(dp(27), dp(27)))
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

    private fun renderCartBadge(count: Int) {
        val safeCount = count.coerceAtLeast(0)
        headerCartBadge.text = if (safeCount > 99) "99+" else safeCount.toString()
        headerCartBadge.visibility = if (safeCount > 0) View.VISIBLE else View.GONE
        headerCartBadge.contentDescription = "$safeCount productos en el carrito"
    }

    private fun updateNativeChrome() {
        topTitle.text = when (currentScreen) {
            Screen.HOME -> "De todo un Tin"
            Screen.CATALOG -> "Catálogo"
            Screen.TAXI -> "Solicitar taxi"
            Screen.CART -> "Mi carrito"
            Screen.PRODUCT -> "Producto"
            Screen.INFO -> "Información"
            Screen.TRANSPORTS -> "Transportes"
            Screen.PAYMENTS -> "Pagos y entregas"
        }
        topSubtitle.text = when (currentScreen) {
            Screen.HOME -> "TODO LO QUE BUSCAS, MÁS CERCA"
            Screen.CATALOG -> "DESCUBRE Y ELIGE TUS PRODUCTOS"
            Screen.TAXI -> "TU VIAJE, MÁS FÁCIL"
            Screen.CART -> "REVISA TU SELECCIÓN"
            Screen.PRODUCT -> "DETALLES DEL PRODUCTO"
            Screen.INFO -> "SERVICIOS Y DATOS DE LA TIENDA"
            Screen.TRANSPORTS -> "CONOCE NUESTROS SERVICIOS"
            Screen.PAYMENTS -> "OPCIONES PARA TU PEDIDO"
        }
        val isHome = currentScreen == Screen.HOME
        headerMenu.visibility = if (isHome) View.GONE else View.VISIBLE
        headerLogo.visibility = if (isHome) View.VISIBLE else View.GONE
        val heading = topBar.getChildAt(2) as LinearLayout
        heading.gravity = if (isHome) Gravity.CENTER_VERTICAL else Gravity.CENTER
        topTitle.gravity = if (isHome) Gravity.START else Gravity.CENTER
        topSubtitle.gravity = if (isHome) Gravity.START else Gravity.CENTER
        topBar.setPadding(if (isHome) dp(18) else dp(10), dp(8), dp(18), dp(8))
        headerMenu.setTextColor(Color.WHITE)
        headerCart.text = "🛒"
        topBar.background = if (isHome) android.graphics.drawable.GradientDrawable().apply {
            setColor(Color.WHITE)
        } else android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(BRAND_DARK, BRAND_BLUE)
        )
        topTitle.setTextColor(if (isHome) BRAND_DARK else Color.WHITE)
        topSubtitle.setTextColor(if (isHome) BRAND_BLUE else Color.rgb(220, 232, 255))
        headerLogo.background = android.graphics.drawable.GradientDrawable().apply {
            cornerRadius = dp(11).toFloat()
            setColor(Color.rgb(234, 242, 255))
        }
        headerCart.background = android.graphics.drawable.GradientDrawable().apply {
            shape = android.graphics.drawable.GradientDrawable.OVAL
            setColor(if (isHome) BRAND_BLUE else Color.argb(42, 255, 255, 255))
            setStroke(dp(1), if (isHome) Color.rgb(215, 230, 255) else Color.argb(90, 255, 255, 255))
        }
        headerCart.setTextColor(Color.WHITE)
        headerCart.textSize = 21f
        headerCart.gravity = Gravity.CENTER
        (heading.layoutParams as LinearLayout.LayoutParams).apply {
            width = 0
            weight = 1f
            leftMargin = if (isHome) dp(11) else dp(4)
        }
        heading.requestLayout()
        window.statusBarColor = if (isHome) Color.WHITE else BRAND_DARK
        window.decorView.systemUiVisibility =
            (if (isHome) View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR else 0) or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        buildBottomNavigation()
    }

    private fun hideNativePanels() {
        homePanel.visibility = View.GONE
        taxiPanel.visibility = View.GONE
        infoPanel.visibility = View.GONE
    }

    private fun navigateHome() {
        currentScreen = Screen.HOME
        errorPanel.visibility = View.GONE
        splashPanel.visibility = View.GONE
        hideNativePanels()
        webView.visibility = View.GONE
        homePanel.visibility = View.VISIBLE
        progress.visibility = View.GONE
        updateNativeChrome()
    }

    private fun navigateCatalog() {
        currentScreen = Screen.CATALOG
        errorPanel.visibility = View.GONE
        splashPanel.visibility = View.GONE
        hideNativePanels()
        webView.visibility = View.VISIBLE
        updateNativeChrome()
        if (webView.url.orEmpty().substringBefore("#").trimEnd('/') != HOME_URL.trimEnd('/')) webView.loadUrl(HOME_URL)
        else applyAndroidPresentation()
    }

    private fun navigateTaxi() {
        currentScreen = Screen.TAXI
        errorPanel.visibility = View.GONE
        splashPanel.visibility = View.GONE
        hideNativePanels()
        webView.visibility = View.GONE
        taxiPanel.visibility = View.VISIBLE
        progress.visibility = View.GONE
        updateNativeChrome()
    }

    private fun navigateCart() {
        currentScreen = Screen.CART
        errorPanel.visibility = View.GONE
        splashPanel.visibility = View.GONE
        hideNativePanels()
        webView.visibility = View.VISIBLE
        updateNativeChrome()
        if (!webView.url.orEmpty().startsWith(CART_URL)) webView.loadUrl(CART_URL) else applyAndroidPresentation()
    }

    private fun navigateInfo() {
        currentScreen = Screen.INFO
        errorPanel.visibility = View.GONE
        splashPanel.visibility = View.GONE
        hideNativePanels()
        webView.visibility = View.GONE
        infoPanel.visibility = View.VISIBLE
        progress.visibility = View.GONE
        updateNativeChrome()
    }

    private fun openInfoRoute(screen: Screen, url: String) {
        currentScreen = screen
        hideNativePanels()
        errorPanel.visibility = View.GONE
        webView.visibility = View.VISIBLE
        updateNativeChrome()
        if (webView.url.orEmpty().substringBefore("?").trimEnd('/') != url.trimEnd('/')) webView.loadUrl(url)
        else applyAndroidPresentation()
    }

    private fun rounded(color: Int, radius: Int, stroke: Int = Color.TRANSPARENT): android.graphics.drawable.GradientDrawable =
        android.graphics.drawable.GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
            if (stroke != Color.TRANSPARENT) setStroke(dp(1), stroke)
        }

    private fun showNavigationMenu(anchor: View) {
        val popup = android.widget.PopupMenu(this, anchor)
        popup.menu.add("Inicio").setOnMenuItemClickListener { navigateHome(); true }
        popup.menu.add("Catálogo").setOnMenuItemClickListener { navigateCatalog(); true }
        popup.menu.add("Taxi").setOnMenuItemClickListener { navigateTaxi(); true }
        popup.menu.add("Información").setOnMenuItemClickListener { navigateInfo(); true }
        popup.show()
    }

    private fun createHomeIcon(kind: String): View {
        return object : View(this) {
            private val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
            override fun onDraw(canvas: android.graphics.Canvas) {
                super.onDraw(canvas)
                val sx = width / 100f
                val sy = height / 100f
                canvas.save()
                canvas.scale(sx, sy)
                paint.color = Color.WHITE
                paint.style = android.graphics.Paint.Style.FILL
                if (kind == "bag") {
                    val body = android.graphics.Path().apply {
                        moveTo(19f, 35f); quadTo(19f, 29f, 26f, 29f)
                        lineTo(74f, 29f); quadTo(81f, 29f, 81f, 36f)
                        lineTo(87f, 82f); quadTo(88f, 90f, 79f, 90f)
                        lineTo(21f, 90f); quadTo(12f, 90f, 13f, 82f); close()
                    }
                    canvas.drawPath(body, paint)
                    paint.style = android.graphics.Paint.Style.STROKE
                    paint.strokeWidth = 7f
                    paint.strokeCap = android.graphics.Paint.Cap.ROUND
                    canvas.drawArc(34f, 9f, 66f, 53f, 180f, 180f, false, paint)
                } else {
                    val body = android.graphics.RectF(10f, 42f, 90f, 77f)
                    canvas.drawRoundRect(body, 13f, 13f, paint)
                    val roof = android.graphics.Path().apply {
                        moveTo(25f, 43f); lineTo(35f, 22f); quadTo(38f, 17f, 45f, 17f)
                        lineTo(66f, 17f); quadTo(71f, 17f, 75f, 24f); lineTo(84f, 43f); close()
                    }
                    canvas.drawPath(roof, paint)
                    paint.color = if (kind == "taxi") Color.rgb(11, 45, 104) else Color.WHITE
                    canvas.drawRoundRect(40f, 24f, 62f, 39f, 4f, 4f, paint)
                    paint.color = Color.WHITE
                    canvas.drawCircle(28f, 77f, 11f, paint)
                    canvas.drawCircle(72f, 77f, 11f, paint)
                    paint.color = Color.rgb(11, 45, 104)
                    canvas.drawCircle(28f, 77f, 5f, paint)
                    canvas.drawCircle(72f, 77f, 5f, paint)
                }
                canvas.restore()
            }
        }
    }

    private fun createHomeWaveBackground(): android.graphics.drawable.Drawable =
        object : android.graphics.drawable.Drawable() {
            private val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
            override fun draw(canvas: android.graphics.Canvas) {
                val rect = android.graphics.RectF(bounds)
                val w = rect.width()
                val h = rect.height()
                val radius = 0f

                // Base azul hielo: evita el aspecto blanco y plano de la versión anterior.
                paint.shader = android.graphics.LinearGradient(
                    0f, 0f, w, h,
                    intArrayOf(
                        Color.rgb(226, 239, 255),
                        Color.rgb(242, 247, 255),
                        Color.rgb(211, 230, 255),
                        Color.rgb(190, 216, 255)
                    ),
                    floatArrayOf(0f, .38f, .72f, 1f),
                    android.graphics.Shader.TileMode.CLAMP
                )
                canvas.drawRoundRect(rect, radius, radius, paint)
                paint.shader = null

                // Onda blanca superior, como en la propuesta visual.
                val upperWave = android.graphics.Path().apply {
                    moveTo(0f, h * .17f)
                    cubicTo(w * .20f, h * .29f, w * .34f, h * .34f, w * .53f, h * .27f)
                    cubicTo(w * .72f, h * .19f, w * .83f, h * .13f, w, h * .22f)
                    lineTo(w, 0f)
                    lineTo(0f, 0f)
                    close()
                }
                paint.color = Color.argb(238, 255, 255, 255)
                canvas.drawPath(upperWave, paint)

                // Reflejo azul lateral derecho para dar profundidad.
                val sideWave = android.graphics.Path().apply {
                    moveTo(w, h * .55f)
                    cubicTo(w * .87f, h * .59f, w * .91f, h * .72f, w, h * .78f)
                    lineTo(w, h * .55f)
                    close()
                }
                paint.color = Color.argb(150, 72, 151, 255)
                canvas.drawPath(sideWave, paint)

                // Franja azul inferior y onda blanca superpuesta.
                val lowerBlue = android.graphics.Path().apply {
                    moveTo(0f, h * .83f)
                    cubicTo(w * .20f, h * .73f, w * .36f, h * .91f, w * .56f, h * .84f)
                    cubicTo(w * .76f, h * .76f, w * .88f, h * .79f, w, h * .72f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                paint.shader = android.graphics.LinearGradient(
                    0f, h * .75f, w, h,
                    Color.rgb(55, 143, 255),
                    Color.rgb(5, 76, 190),
                    android.graphics.Shader.TileMode.CLAMP
                )
                canvas.drawPath(lowerBlue, paint)
                paint.shader = null

                val lowerWhite = android.graphics.Path().apply {
                    moveTo(0f, h * .86f)
                    cubicTo(w * .22f, h * .78f, w * .39f, h * .91f, w * .58f, h * .85f)
                    cubicTo(w * .77f, h * .79f, w * .89f, h * .82f, w, h * .76f)
                    lineTo(w, h * .83f)
                    cubicTo(w * .85f, h * .89f, w * .75f, h * .87f, w * .57f, h * .92f)
                    cubicTo(w * .35f, h * .98f, w * .18f, h * .88f, 0f, h * .95f)
                    close()
                }
                paint.color = Color.argb(242, 255, 255, 255)
                canvas.drawPath(lowerWhite, paint)

                // Pequeño acento dorado que acompaña la identidad de marca.
                paint.style = android.graphics.Paint.Style.STROKE
                paint.strokeWidth = dp(3).toFloat()
                paint.strokeCap = android.graphics.Paint.Cap.ROUND
                paint.color = Color.rgb(255, 184, 20)
                val accent = android.graphics.Path().apply {
                    moveTo(w * .70f, h * .91f)
                    cubicTo(w * .78f, h * .88f, w * .85f, h * .88f, w * .93f, h * .84f)
                }
                canvas.drawPath(accent, paint)
                paint.style = android.graphics.Paint.Style.FILL
            }
            override fun setAlpha(alpha: Int) { paint.alpha = alpha; invalidateSelf() }
            override fun setColorFilter(filter: android.graphics.ColorFilter?) { paint.colorFilter = filter; invalidateSelf() }
            override fun getOpacity(): Int = android.graphics.PixelFormat.TRANSLUCENT
            override fun getOutline(outline: android.graphics.Outline) {
                outline.setRoundRect(bounds, dp(30).toFloat())
            }
        }

    private fun createHomePanel(): android.widget.ScrollView {
        val scroll = android.widget.ScrollView(this).apply {
            isFillViewport = true
            isVerticalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER
            setBackgroundColor(Color.rgb(244, 248, 255))
        }
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(8), dp(18), dp(8))
            background = createHomeWaveBackground()
        }
        scroll.addView(page, android.view.ViewGroup.LayoutParams(-1, -2))

        val heroTop = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(2), dp(8), 0, dp(5))
        }
        val copy = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
        }
        copy.addView(TextView(this).apply {
            text = "¡BIENVENIDO!"
            textSize = 11f
            letterSpacing = .12f
            setTextColor(BRAND_BLUE)
            setTypeface(null, android.graphics.Typeface.BOLD)
        })
        copy.addView(TextView(this).apply {
            text = "¡Bienvenido!"
            textSize = 30f
            setTextColor(BRAND_DARK)
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, dp(7), 0, dp(5))
        })
        copy.addView(TextView(this).apply {
            text = "Todo lo que buscas, más cerca de ti"
            textSize = 16f
            setTextColor(Color.rgb(18, 49, 101))
            setLineSpacing(dp(2).toFloat(), 1f)
        })
        heroTop.addView(copy, LinearLayout.LayoutParams(0, dp(190), 1f))
        heroTop.addView(createHomeShoppingCartArt(), LinearLayout.LayoutParams(dp(174), dp(190)))
        page.addView(heroTop, LinearLayout.LayoutParams(-1, dp(194)))

        val actions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, dp(5), 0, dp(15))
        }
        fun actionCard(title: String, kind: String, dark: Boolean, action: () -> Unit) {
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(7), dp(15), dp(7), dp(13))
                background = android.graphics.drawable.GradientDrawable(
                    android.graphics.drawable.GradientDrawable.Orientation.TL_BR,
                    if (dark) intArrayOf(Color.rgb(11, 53, 125), Color.rgb(2, 29, 75))
                    else intArrayOf(Color.rgb(19, 132, 255), Color.rgb(0, 82, 218))
                ).apply { cornerRadius = dp(30).toFloat() }
                elevation = dp(7).toFloat()
                isClickable = true
                isFocusable = true
                setOnClickListener { action() }
            }
            card.addView(createHomeIcon(kind), LinearLayout.LayoutParams(dp(78), dp(78)))
            card.addView(TextView(this).apply {
                text = title
                textSize = 20f
                gravity = Gravity.CENTER
                setTextColor(Color.WHITE)
                setTypeface(null, android.graphics.Typeface.BOLD)
                setPadding(0, dp(4), 0, dp(10))
                setLineSpacing(dp(1).toFloat(), 1f)
            })
            card.addView(TextView(this).apply {
                text = "›"
                textSize = 29f
                gravity = Gravity.CENTER
                setTextColor(BRAND_DARK)
                background = android.graphics.drawable.GradientDrawable().apply {
                    shape = android.graphics.drawable.GradientDrawable.OVAL
                    setColor(Color.WHITE)
                }
            }, LinearLayout.LayoutParams(dp(40), dp(40)))
            actions.addView(card, LinearLayout.LayoutParams(0, dp(210), 1f).apply {
                if (dark) leftMargin = dp(7) else rightMargin = dp(7)
            })
        }
        actionCard("Explorar\nCatálogo", "bag", false) { navigateCatalog() }
        actionCard("Solicitar\nTaxi", "taxi", true) { navigateTaxi() }
        page.addView(actions, LinearLayout.LayoutParams(-1, dp(225)))

        val benefits = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(12), dp(12), dp(13))
            background = rounded(Color.rgb(235, 242, 255), 27)
        }
        benefits.addView(TextView(this).apply {
            text = "⭐  ¿Por qué elegirnos?"
            textSize = 19f
            gravity = Gravity.CENTER
            setTextColor(BRAND_DARK)
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, 0, 0, dp(10))
        })
        val benefitRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        val benefitsData = listOf("🛡️" to "Compra\nsegura", "⚡" to "Entrega\nconfiable", "🎧" to "Atención\npersonalizada")
        benefitsData.forEachIndexed { index, item ->
            val col = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(3), 0, dp(3), 0)
            }
            col.addView(TextView(this).apply {
                text = item.first
                textSize = 26f
                gravity = Gravity.CENTER
            })
            col.addView(TextView(this).apply {
                text = item.second
                textSize = 12.5f
                gravity = Gravity.CENTER
                setTextColor(BRAND_DARK)
                setPadding(0, dp(3), 0, 0)
                setLineSpacing(dp(1).toFloat(), 1f)
            })
            benefitRow.addView(col, LinearLayout.LayoutParams(0, -2, 1f))
            if (index < 2) benefitRow.addView(View(this).apply {
                setBackgroundColor(Color.rgb(145, 179, 238))
            }, LinearLayout.LayoutParams(dp(1), dp(54)))
        }
        benefits.addView(benefitRow)
        page.addView(benefits, LinearLayout.LayoutParams(-1, dp(137)).apply { topMargin = dp(1) })

        page.addView(TextView(this).apply {
            text = "Todo lo que buscas, más cerca"
            textSize = 11.5f
            gravity = Gravity.CENTER
            setTextColor(BRAND_BLUE)
            setPadding(0, dp(9), 0, dp(1))
        }, LinearLayout.LayoutParams(-1, dp(28)))

        val spacer = View(this)
        page.addView(spacer, LinearLayout.LayoutParams(-1, 0, 1f))
        val dots = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, dp(3), 0, dp(7))
        }
        repeat(3) { index ->
            dots.addView(View(this).apply {
                background = android.graphics.drawable.GradientDrawable().apply {
                    shape = android.graphics.drawable.GradientDrawable.OVAL
                    setColor(if (index == 0) Color.rgb(0, 91, 205) else Color.rgb(166, 194, 235))
                }
            }, LinearLayout.LayoutParams(dp(if (index == 0) 10 else 9), dp(if (index == 0) 10 else 9)).apply {
                leftMargin = dp(5); rightMargin = dp(5)
            })
        }
        page.addView(dots, LinearLayout.LayoutParams(-1, dp(20)))
        return scroll
    }

    private fun createHomeShoppingCartArt(): View = object : View(this) {
        private val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
        override fun onDraw(canvas: android.graphics.Canvas) {
            super.onDraw(canvas)
            val sx = width / 190f
            val sy = height / 190f
            canvas.save()
            canvas.scale(sx, sy)
            p.style = android.graphics.Paint.Style.FILL
            p.color = Color.argb(35, 11, 45, 104)
            canvas.drawOval(20f, 157f, 178f, 181f, p)
            p.shader = android.graphics.LinearGradient(40f, 35f, 85f, 125f,
                Color.rgb(255, 190, 20), Color.rgb(242, 139, 0), android.graphics.Shader.TileMode.CLAMP)
            val yellowBag = android.graphics.Path().apply {
                moveTo(67f, 52f); lineTo(119f, 52f); lineTo(126f, 127f); lineTo(61f, 127f); close()
            }
            canvas.drawPath(yellowBag, p)
            p.shader = null
            p.color = Color.rgb(0, 111, 225)
            val blueBag = android.graphics.Path().apply {
                moveTo(30f, 65f); lineTo(80f, 65f); lineTo(85f, 132f); lineTo(24f, 132f); close()
            }
            canvas.drawPath(blueBag, p)
            p.style = android.graphics.Paint.Style.STROKE
            p.strokeWidth = 5f
            p.strokeCap = android.graphics.Paint.Cap.ROUND
            p.color = Color.rgb(0, 91, 190)
            canvas.drawArc(42f, 34f, 68f, 82f, 180f, 180f, false, p)
            p.color = Color.rgb(196, 121, 0)
            canvas.drawArc(82f, 24f, 109f, 77f, 180f, 180f, false, p)
            p.color = Color.rgb(76, 112, 145)
            p.strokeWidth = 5f
            val basket = android.graphics.Path().apply {
                moveTo(20f, 50f); lineTo(155f, 50f); lineTo(133f, 128f); lineTo(44f, 128f); close()
            }
            canvas.drawPath(basket, p)
            p.color = Color.rgb(115, 157, 190)
            p.strokeWidth = 3f
            for (x in 43..139 step 19) canvas.drawLine(x.toFloat(), 54f, x - 12f, 124f, p)
            for (y in listOf(75f, 99f, 123f)) canvas.drawLine(27f, y, 145f - (y - 50f) * .25f, y, p)
            p.color = Color.rgb(0, 112, 216)
            p.strokeWidth = 8f
            p.strokeCap = android.graphics.Paint.Cap.ROUND
            canvas.drawLine(155f, 51f, 170f, 28f, p)
            canvas.drawLine(170f, 28f, 184f, 35f, p)
            p.color = Color.rgb(91, 122, 148)
            p.strokeWidth = 6f
            canvas.drawLine(132f, 130f, 119f, 151f, p)
            canvas.drawLine(119f, 151f, 153f, 151f, p)
            p.style = android.graphics.Paint.Style.FILL
            p.color = Color.rgb(55, 73, 90)
            canvas.drawCircle(67f, 157f, 10f, p)
            canvas.drawCircle(145f, 157f, 10f, p)
            p.color = Color.rgb(205, 220, 232)
            canvas.drawCircle(67f, 157f, 4f, p)
            canvas.drawCircle(145f, 157f, 4f, p)
            canvas.restore()
        }
    }

        private fun createInfoGlyph(kind: String): View = object : View(this) {
        private val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
        override fun onDraw(canvas: android.graphics.Canvas) {
            super.onDraw(canvas)
            val s = minOf(width, height) / 100f
            canvas.save()
            canvas.translate((width - 100f*s)/2f, (height - 100f*s)/2f)
            canvas.scale(s,s)
            p.style = android.graphics.Paint.Style.FILL
            p.color = Color.rgb(226,239,255)
            canvas.drawCircle(50f,50f,49f,p)
            if(kind=="taxi"){
                p.color=Color.rgb(255,184,0)
                canvas.drawRoundRect(12f,47f,88f,76f,12f,12f,p)
                val roof=android.graphics.Path().apply{moveTo(27f,48f);lineTo(39f,27f);quadTo(43f,22f,50f,22f);lineTo(67f,22f);quadTo(73f,22f,77f,31f);lineTo(84f,48f);close()}
                canvas.drawPath(roof,p)
                p.color=Color.rgb(18,69,139); canvas.drawRoundRect(43f,29f,64f,44f,4f,4f,p)
                p.color=Color.WHITE;canvas.drawCircle(30f,76f,10f,p);canvas.drawCircle(72f,76f,10f,p)
                p.color=Color.rgb(28,45,67);canvas.drawCircle(30f,76f,5f,p);canvas.drawCircle(72f,76f,5f,p)
                p.color=Color.rgb(18,69,139);canvas.drawRoundRect(43f,12f,58f,22f,3f,3f,p)
            }else{
                p.color=Color.rgb(17,92,205)
                val card=android.graphics.Path().apply{moveTo(16f,30f);quadTo(16f,22f,24f,22f);lineTo(78f,22f);quadTo(86f,22f,86f,30f);lineTo(86f,72f);quadTo(86f,80f,78f,80f);lineTo(24f,80f);quadTo(16f,80f,16f,72f);close()}
                canvas.drawPath(card,p)
                p.color=Color.rgb(255,190,38);canvas.drawRect(16f,36f,86f,49f,p)
                p.color=Color.WHITE;canvas.drawRoundRect(26f,60f,48f,66f,2f,2f,p);canvas.drawCircle(72f,65f,5f,p)
            }
            canvas.restore()
        }
    }

    private fun createInfoPanel(): LinearLayout {
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(20), dp(28), dp(20), dp(24))
            setBackgroundColor(Color.rgb(247, 249, 252))
            visibility = View.GONE
        }
        panel.addView(TextView(this).apply {
            text = "Conoce nuestros servicios y opciones para tus compras"
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(TEXT_MUTED)
            setPadding(dp(8), dp(6), dp(8), dp(20))
        })
        fun infoButton(icon: String, title: String, description: String, action: () -> Unit) {
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(16), dp(16), dp(14), dp(16))
                background = android.graphics.drawable.GradientDrawable().apply {
                    setColor(Color.rgb(232, 241, 255))
                    cornerRadius = dp(22).toFloat()
                    setStroke(dp(1), Color.rgb(215, 229, 250))
                }
                isClickable = true
                isFocusable = true
                elevation = dp(2).toFloat()
                setOnClickListener { action() }
            }
            val glyph = if (title == "Transportes") "taxi" else "payment"
            card.addView(createInfoGlyph(glyph), LinearLayout.LayoutParams(dp(82), dp(82)))
            val copy = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(13), 0, dp(5), 0)
            }
            copy.addView(TextView(this).apply {
                text = title
                textSize = 16f
                setTextColor(BRAND_DARK)
                setTypeface(null, android.graphics.Typeface.BOLD)
            })
            copy.addView(TextView(this).apply {
                text = description
                textSize = 12f
                setTextColor(TEXT_MUTED)
                setPadding(0, dp(4), 0, 0)
            })
            card.addView(copy, LinearLayout.LayoutParams(0, -2, 1f))
            card.addView(TextView(this).apply {
                text = "›"
                textSize = 28f
                setTextColor(BRAND_BLUE)
                gravity = Gravity.CENTER
            }, LinearLayout.LayoutParams(dp(25), -1))
            panel.addView(card, LinearLayout.LayoutParams(-1, dp(126)).apply { bottomMargin = dp(14) })
        }
        infoButton("🚕", "Transportes", "Taxi, carga pesada y mudanzas") {
            openInfoRoute(Screen.TRANSPORTS, TRANSPORTS_URL)
        }
        infoButton("💳", "Pagos y entregas", "Métodos de pago, domicilios y recogida") {
            openInfoRoute(Screen.PAYMENTS, PAYMENTS_URL)
        }
        panel.addView(TextView(this).apply {
            text = "Puedes consultar esta información antes de realizar tu pedido."
            textSize = 12f
            gravity = Gravity.CENTER
            setTextColor(TEXT_MUTED)
            setPadding(dp(8), dp(10), dp(8), 0)
        })
        return panel
    }

    private fun createTaxiBannerArt(): View = object : View(this) {
        private val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
        override fun onDraw(canvas: android.graphics.Canvas) {
            super.onDraw(canvas)
            val sx=width/320f; val sy=height/112f
            canvas.save(); canvas.scale(sx,sy)
            p.style=android.graphics.Paint.Style.FILL
            p.color=Color.rgb(190,220,255);canvas.drawRect(0f,0f,320f,112f,p)
            p.color=Color.rgb(151,190,239)
            val buildings=listOf(0f to 52f,24f to 38f,53f to 60f,82f to 43f,112f to 29f,146f to 50f,177f to 35f,210f to 56f,243f to 40f,276f to 27f,300f to 50f)
            buildings.forEach { (x,h) ->
                canvas.drawRect(x,72f-h,x+20f,72f,p)
                p.color=Color.rgb(222,237,255)
                for(row in 0..2) for(col in 0..1) canvas.drawRect(x+4+col*8,78f-h+row*10,x+8+col*8,83f-h+row*10,p)
                p.color=Color.rgb(151,190,239)
            }
            p.color=Color.rgb(15,62,137);canvas.drawRect(0f,78f,320f,112f,p)
            p.color=Color.rgb(255,190,20)
            canvas.drawRoundRect(78f,55f,246f,96f,15f,15f,p)
            val roof=android.graphics.Path().apply{moveTo(112f,56f);lineTo(132f,32f);quadTo(139f,26f,150f,26f);lineTo(194f,26f);quadTo(204f,26f,212f,39f);lineTo(225f,56f);close()}
            canvas.drawPath(roof,p)
            p.color=Color.rgb(20,74,144);canvas.drawRoundRect(139f,33f,185f,51f,5f,5f,p)
            p.color=Color.WHITE;canvas.drawRect(143f,36f,160f,48f,p);canvas.drawRect(164f,36f,181f,48f,p)
            p.color=Color.rgb(255,255,255);canvas.drawCircle(115f,94f,14f,p);canvas.drawCircle(211f,94f,14f,p)
            p.color=Color.rgb(28,43,65);canvas.drawCircle(115f,94f,7f,p);canvas.drawCircle(211f,94f,7f,p)
            p.color=Color.rgb(255,255,255);canvas.drawRoundRect(154f,16f,175f,25f,3f,3f,p)
            p.color=Color.rgb(15,62,137);p.textSize=7f;p.typeface=android.graphics.Typeface.DEFAULT_BOLD
            canvas.drawText("TAXI",158f,23f,p)
            canvas.restore()
        }
    }

    private fun createTaxiPanel(): android.widget.ScrollView {
        val scroll = android.widget.ScrollView(this).apply {
            isFillViewport = true
            visibility = View.GONE
            setBackgroundColor(Color.rgb(247, 249, 252))
            isVerticalScrollBarEnabled = false
        }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(26))
        }
        scroll.addView(content)

        val intro = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(20), dp(20), dp(20))
            background = android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(Color.rgb(11, 45, 104), Color.rgb(21, 94, 239))
            ).apply { cornerRadius = dp(20).toFloat() }
        }
        intro.addView(createTaxiBannerArt(), LinearLayout.LayoutParams(-1, dp(112)).apply { bottomMargin = dp(12) })
        intro.addView(TextView(this).apply {
            text = "🚕  TU VIAJE COMIENZA AQUÍ"
            textSize = 11f
            letterSpacing = .08f
            setTextColor(Color.rgb(214, 229, 255))
            setTypeface(null, android.graphics.Typeface.BOLD)
        })
        intro.addView(TextView(this).apply {
            text = "Solicita tu taxi"
            textSize = 26f
            setTextColor(Color.WHITE)
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, dp(9), 0, dp(5))
        })
        intro.addView(TextView(this).apply {
            text = "Cuéntanos dónde te recogemos y a dónde vas. Revisaremos tu solicitud contigo por WhatsApp."
            textSize = 13f
            setTextColor(Color.rgb(230, 239, 255))
            setLineSpacing(dp(3).toFloat(), 1f)
        })
        content.addView(intro, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(16) })

        fun section(title: String, subtitle: String? = null): LinearLayout {
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(16), dp(16), dp(16), dp(16))
                background = android.graphics.drawable.GradientDrawable().apply {
                    setColor(Color.WHITE)
                    cornerRadius = dp(17).toFloat()
                    setStroke(dp(1), Color.rgb(227, 233, 242))
                }
            }
            card.addView(TextView(this).apply {
                text = title
                textSize = 17f
                setTextColor(Color.rgb(11, 45, 104))
                setTypeface(null, android.graphics.Typeface.BOLD)
                setPadding(0, 0, 0, dp(4))
            })
            if (!subtitle.isNullOrBlank()) card.addView(TextView(this).apply {
                text = subtitle
                textSize = 12f
                setTextColor(Color.rgb(107, 120, 144))
                setPadding(0, 0, 0, dp(12))
            })
            content.addView(card, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(13) })
            return card
        }
        fun addLabel(card: LinearLayout, text: String) {
            card.addView(TextView(this).apply {
                this.text = text
                textSize = 13f
                setTextColor(Color.rgb(42, 57, 82))
                setTypeface(null, android.graphics.Typeface.BOLD)
                setPadding(0, dp(10), 0, dp(6))
            })
        }
        fun addInput(card: LinearLayout, label: String, hint: String, inputType: Int = android.text.InputType.TYPE_CLASS_TEXT): android.widget.EditText {
            addLabel(card, label)
            val edit = android.widget.EditText(this).apply {
                this.hint = hint
                this.inputType = inputType
                textSize = 15f
                setTextColor(Color.rgb(23, 36, 59))
                setHintTextColor(Color.rgb(143, 154, 172))
                setSingleLine(false)
                minHeight = dp(50)
                setPadding(dp(13), dp(11), dp(13), dp(11))
                background = android.graphics.drawable.GradientDrawable().apply {
                    setColor(Color.rgb(250, 252, 255))
                    cornerRadius = dp(11).toFloat()
                    setStroke(dp(1), Color.rgb(220, 228, 240))
                }
            }
            card.addView(edit, LinearLayout.LayoutParams(-1, -2))
            return edit
        }
        fun addSpinner(card: LinearLayout, label: String, values: List<String>): android.widget.Spinner {
            addLabel(card, label)
            val spinner = android.widget.Spinner(this).apply {
                adapter = android.widget.ArrayAdapter(
                    this@MainActivity,
                    android.R.layout.simple_spinner_item,
                    values
                ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
                background = android.graphics.drawable.GradientDrawable().apply {
                    setColor(Color.rgb(250, 252, 255))
                    cornerRadius = dp(11).toFloat()
                    setStroke(dp(1), Color.rgb(220, 228, 240))
                }
                setPadding(dp(9), dp(4), dp(9), dp(4))
            }
            card.addView(spinner, LinearLayout.LayoutParams(-1, dp(50)))
            return spinner
        }

        val route = section("📍  Ruta del viaje", "Indica las direcciones con el mayor detalle posible.")
        taxiOrigin = addInput(route, "Origen *", "Calle, número, entre calles, reparto y municipio")
        taxiDestination = addInput(route, "Destino *", "¿A dónde te llevamos?")

        val details = section("🚘  Detalles del viaje")
        taxiTransport = addSpinner(details, "Tipo de transporte *", listOf("Carro", "Motocicleta", "Microbús", "Triciclo"))
        taxiPeople = addInput(details, "Cantidad de personas *", "Ej. 2", android.text.InputType.TYPE_CLASS_NUMBER).apply { setText("1") }
        taxiPayment = addSpinner(details, "Método de pago *", listOf("Efectivo", "Transferencia"))
        taxiLuggage = android.widget.CheckBox(this).apply {
            text = "Viajo con equipaje"
            textSize = 14f
            setTextColor(Color.rgb(42, 57, 82))
            buttonTintList = android.content.res.ColorStateList.valueOf(BRAND_BLUE)
            setPadding(0, dp(8), 0, 0)
        }
        taxiPet = android.widget.CheckBox(this).apply {
            text = "Viajo con mascota"
            textSize = 14f
            setTextColor(Color.rgb(42, 57, 82))
            buttonTintList = android.content.res.ColorStateList.valueOf(BRAND_BLUE)
        }
        details.addView(taxiLuggage)
        details.addView(taxiPet)
        taxiNotes = addInput(details, "Notas o indicaciones", "Ej. Llevo una maleta grande, salgo a las 8:00 AM…").apply {
            minLines = 3
            maxLines = 4
            filters = arrayOf(android.text.InputFilter.LengthFilter(400))
            inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE or android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        }

        val contact = section("👤  Datos de contacto", "Necesitamos estos datos para confirmar tu viaje.")
        taxiName = addInput(contact, "Nombre *", "Tu nombre", android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_FLAG_CAP_WORDS)
        taxiPhone = addInput(contact, "Teléfono *", "Ej. +53 5XXXXXXX", android.text.InputType.TYPE_CLASS_PHONE)

        val note = TextView(this).apply {
            text = "Al continuar se abrirá WhatsApp con los datos del viaje. Revisa el mensaje y pulsa Enviar para completar la solicitud."
            textSize = 12f
            setTextColor(Color.rgb(107, 120, 144))
            setLineSpacing(dp(3).toFloat(), 1f)
            setPadding(dp(2), dp(2), dp(2), dp(12))
        }
        content.addView(note)
        val send = Button(this).apply {
            text = "ENVIAR SOLICITUD POR WHATSAPP  ›"
            textSize = 14f
            isAllCaps = false
            setTextColor(Color.WHITE)
            setTypeface(null, android.graphics.Typeface.BOLD)
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(BRAND_BLUE)
                cornerRadius = dp(14).toFloat()
            }
            setPadding(dp(12), dp(7), dp(12), dp(7))
            minHeight = dp(54)
            elevation = dp(3).toFloat()
            setOnClickListener { sendTaxiRequest() }
        }
        content.addView(send, LinearLayout.LayoutParams(-1, dp(56)))
        content.addView(TextView(this).apply {
            text = "El precio y la disponibilidad se confirman contigo por WhatsApp."
            textSize = 11f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(107, 120, 144))
            setPadding(0, dp(12), 0, 0)
        }, LinearLayout.LayoutParams(-1, -2))
        return scroll
    }

    private fun sendTaxiRequest() {
        val origin = taxiOrigin.text.toString().trim()
        val destination = taxiDestination.text.toString().trim()
        val name = taxiName.text.toString().trim()
        val phone = taxiPhone.text.toString().trim()
        val people = taxiPeople.text.toString().trim().toIntOrNull()
        if (origin.isEmpty()) {
            taxiOrigin.error = "Indica el origen"
            taxiOrigin.requestFocus()
            return
        }
        if (destination.isEmpty()) {
            taxiDestination.error = "Indica el destino"
            taxiDestination.requestFocus()
            return
        }
        if (people == null || people !in 1..20) {
            taxiPeople.error = "Indica entre 1 y 20 personas"
            taxiPeople.requestFocus()
            return
        }
        if (name.isEmpty()) {
            taxiName.error = "Escribe tu nombre"
            taxiName.requestFocus()
            return
        }
        if (phone.isEmpty()) {
            taxiPhone.error = "Escribe un teléfono de contacto"
            taxiPhone.requestFocus()
            return
        }
        val transport = taxiTransport.selectedItem.toString()
        val payment = taxiPayment.selectedItem.toString()
        val message = listOf(
            "🚕 *SOLICITUD DE TAXI — DE TODO UN TIN*",
            "",
            "*RUTA*",
            "📍 Origen: $origin",
            "📍 Destino: $destination",
            "",
            "*DETALLES DEL VIAJE*",
            "🚕 Transporte: $transport",
            "👩🏻‍🦰 Personas: $people",
            "💳 Pago: $payment",
            "🧳 Equipaje: ${if (taxiLuggage.isChecked) "Sí" else "No"}",
            "🐾 Mascota: ${if (taxiPet.isChecked) "Sí" else "No"}",
            *listOfNotNull(taxiNotes.text.toString().trim().takeIf { it.isNotEmpty() }?.let { "📝 Notas: $it" }).toTypedArray(),
            "",
            "*CONTACTO*",
            "Nombre: $name",
            "Teléfono: $phone",
            "",
            "Por favor, confirmar disponibilidad y precio del viaje."
        ).joinToString("\n")
        val encoded = java.net.URLEncoder.encode(message, "UTF-8")
        openExternal(Uri.parse("https://wa.me/5355133787?text=$encoded"))
    }

    private fun syncCartCountFromWeb() {
        val script = """
            (function(){
              try {
                var raw = localStorage.getItem('detodountin-cart') || '[]';
                var items = JSON.parse(raw);
                var count = Array.isArray(items) ? items.reduce(function(total,item){
                  return total + Math.max(0, Number(item && item.quantity) || 0);
                }, 0) : 0;
                if (window.AndroidNavigation) window.AndroidNavigation.updateCartCount(count);
              } catch (e) {
                if (window.AndroidNavigation) window.AndroidNavigation.updateCartCount(0);
              }
              if (!window.__dttCartSyncInstalled) {
                window.__dttCartSyncInstalled = true;
                var originalSetItem = Storage.prototype.setItem;
                Storage.prototype.setItem = function(key, value) {
                  originalSetItem.call(this, key, value);
                  if (key === 'detodountin-cart') {
                    try {
                      var items = JSON.parse(value || '[]');
                      var count = Array.isArray(items) ? items.reduce(function(total,item){
                        return total + Math.max(0, Number(item && item.quantity) || 0);
                      }, 0) : 0;
                      if (window.AndroidNavigation) window.AndroidNavigation.updateCartCount(count);
                    } catch (e) {}
                  }
                };
                var originalRemoveItem = Storage.prototype.removeItem;
                Storage.prototype.removeItem = function(key) {
                  originalRemoveItem.call(this, key);
                  if (key === 'detodountin-cart' && window.AndroidNavigation) window.AndroidNavigation.updateCartCount(0);
                };
                var originalClear = Storage.prototype.clear;
                Storage.prototype.clear = function() {
                  originalClear.call(this);
                  if (window.AndroidNavigation) window.AndroidNavigation.updateCartCount(0);
                };
              }
            })();
        """.trimIndent()
        webView.evaluateJavascript(script, null)
    }

    private fun applyAndroidPresentation() {
        if (currentScreen == Screen.HOME || currentScreen == Screen.TAXI || currentScreen == Screen.INFO) return
        val catalogFlag = currentScreen == Screen.CATALOG
        val screenCss = when (currentScreen) {
            Screen.HOME -> """
                #catalogo{display:none!important;}
                .hero{display:grid!important;grid-template-columns:minmax(0,1.08fr) minmax(112px,.92fr)!important;align-items:center!important;gap:10px!important;width:100%!important;max-width:100%!important;min-height:0!important;margin:0!important;padding:clamp(22px,5vw,38px) clamp(16px,4vw,26px) 18px!important;box-sizing:border-box!important;overflow:hidden!important;border-radius:0 0 28px 28px!important;background:radial-gradient(circle at 85% 48%,#d8e9ff 0,#eef5ff 35%,#fff 76%)!important;color:#0b2d68!important;position:relative!important;}
                .hero-copy{grid-column:1!important;grid-row:1!important;width:auto!important;max-width:none!important;min-width:0!important;z-index:2!important;}
                .hero .eyebrow{color:#155eef!important;font-size:clamp(9px,2.1vw,11px)!important;letter-spacing:.08em!important;line-height:1.4!important;}
                .hero h1{font-size:clamp(25px,7.4vw,38px)!important;line-height:1.06!important;margin:9px 0 9px!important;color:#0b2d68!important;overflow-wrap:anywhere!important;}
                .hero h1 em{color:#155eef!important;font-style:normal!important;}
                .hero-copy>p{font-size:clamp(12px,3.2vw,15px)!important;line-height:1.45!important;color:#244675!important;margin:0!important;max-width:100%!important;}
                .hero-art{grid-column:2!important;grid-row:1!important;width:100%!important;max-width:none!important;height:clamp(145px,42vw,220px)!important;min-height:0!important;margin:0!important;transform:none!important;display:grid!important;place-items:center!important;}
                .art-circle{border-color:#9fc4ff!important;}
                .circle-one{width:clamp(112px,31vw,185px)!important;height:clamp(112px,31vw,185px)!important;background:#d8e9ff!important;}
                .circle-two{width:clamp(88px,24vw,145px)!important;height:clamp(88px,24vw,145px)!important;background:#edf5ff!important;}
                .art-card{width:clamp(105px,29vw,168px)!important;height:clamp(112px,30vw,170px)!important;max-width:100%!important;border-radius:22px!important;background:linear-gradient(145deg,#fff,#eaf2ff)!important;color:#0b2d68!important;box-shadow:0 14px 30px rgba(11,45,104,.18)!important;transform:rotate(3deg)!important;}
                .art-card>span{font-size:clamp(8px,2vw,11px)!important;color:#155eef!important;}
                .art-card>strong{font-size:clamp(23px,7vw,36px)!important;}
                .art-goods{gap:5px!important;margin:8px 0!important;}
                .art-goods span{width:clamp(25px,7vw,37px)!important;height:clamp(25px,7vw,37px)!important;font-size:clamp(16px,4vw,22px)!important;}
                .art-card small{font-size:clamp(7px,1.8vw,10px)!important;}
                .sparkle{color:#f3a900!important;font-size:1.3rem!important;}
                .hero-actions{grid-column:1/-1!important;display:grid!important;grid-template-columns:repeat(2,minmax(0,1fr))!important;gap:10px!important;width:100%!important;max-width:none!important;margin:16px 0 0!important;}
                .hero-actions .button{width:100%!important;min-width:0!important;min-height:clamp(98px,25vw,132px)!important;box-sizing:border-box!important;display:flex!important;flex-direction:column!important;justify-content:center!important;align-items:center!important;gap:7px!important;padding:12px 8px!important;border:0!important;border-radius:22px!important;font-size:clamp(14px,3.8vw,18px)!important;line-height:1.15!important;font-weight:800!important;white-space:normal!important;text-align:center!important;box-shadow:0 9px 20px rgba(2,35,95,.17)!important;}
                .hero-actions .button svg{width:clamp(25px,7vw,34px)!important;height:clamp(25px,7vw,34px)!important;display:block!important;}
                .hero-actions .button-light{background:linear-gradient(145deg,#1684ff,#0756d8)!important;color:#fff!important;}
                .hero-actions .hero-taxi-button{background:linear-gradient(145deg,#0b4eaa,#082b66)!important;color:#fff!important;border:0!important;}
                .hero::after{content:'✓ Compra segura  |  ⚡ Entrega confiable  |  ♡ Atención personalizada'!important;grid-column:1/-1!important;display:block!important;width:100%!important;box-sizing:border-box!important;margin:4px 0 0!important;padding:16px 10px!important;border-radius:22px!important;background:linear-gradient(135deg,#eaf2ff,#f7faff)!important;color:#0b2d68!important;text-align:center!important;font-size:clamp(10px,2.7vw,13px)!important;line-height:1.65!important;font-weight:700!important;white-space:normal!important;}
                @media(min-width:600px){.hero{grid-template-columns:minmax(0,1.1fr) minmax(220px,.9fr)!important;padding:34px clamp(28px,6vw,64px) 24px!important}.hero-actions{gap:16px!important;margin-top:24px!important}.hero-actions .button{min-height:132px!important;font-size:18px!important;border-radius:25px!important}.hero::after{font-size:13px!important;padding:18px!important}}
                @media(max-width:360px){.hero{grid-template-columns:minmax(0,1fr) minmax(100px,.82fr)!important;padding-left:13px!important;padding-right:13px!important}.hero h1{font-size:24px!important}.hero-copy>p{font-size:11px!important}.hero-actions{gap:8px!important}.hero-actions .button{font-size:13px!important;border-radius:17px!important}}
            """.trimIndent()
            Screen.CATALOG -> """
                .hero{display:none!important;}
                #catalogo,.catalog-section{display:block!important;width:100%!important;max-width:none!important;min-width:0!important;box-sizing:border-box!important;margin:0!important;padding:clamp(18px,4vw,30px) clamp(13px,3.5vw,24px) 34px!important;background:#f7f9fc!important;}
                .section-heading{width:100%!important;box-sizing:border-box!important;align-items:flex-start!important;gap:8px!important;margin-bottom:17px!important;flex-wrap:wrap!important;}
                .section-heading h2{font-size:clamp(21px,5vw,29px)!important;color:#0b2d68!important;line-height:1.15!important;}
                .section-heading p{color:#6b7890!important;font-size:13px!important;line-height:1.4!important;}
                .section-heading .eyebrow{color:#155eef!important;}
                .result-count{background:#eaf2ff!important;color:#155eef!important;border-radius:30px!important;padding:7px 10px!important;font-size:11px!important;font-weight:800!important;white-space:nowrap!important;}
                .filters{display:grid!important;grid-template-columns:minmax(0,1fr)!important;gap:10px!important;width:100%!important;margin-bottom:17px!important;}
                .search-box,.select-box,.price-filter{width:100%!important;max-width:none!important;min-width:0!important;min-height:46px!important;box-sizing:border-box!important;border:1px solid #e3e9f2!important;border-radius:14px!important;background:#fff!important;padding:10px 12px!important;}
                .search-box input,.select-box select{min-width:0!important;width:100%!important;font-size:14px!important;}
                .product-grid{display:grid!important;width:100%!important;max-width:none!important;min-width:0!important;box-sizing:border-box!important;grid-template-columns:repeat(2,minmax(0,1fr))!important;gap:11px!important;margin:0!important;padding:0!important;}
                .product-card{display:flex!important;flex-direction:column!important;width:100%!important;min-width:0!important;max-width:none!important;box-sizing:border-box!important;border:1px solid #e3e9f2!important;border-radius:17px!important;overflow:hidden!important;background:#fff!important;box-shadow:0 5px 16px rgba(18,46,91,.08)!important;}
                .product-image{width:100%!important;height:clamp(112px,36vw,172px)!important;background:#eaf2ff!important;overflow:hidden!important;}
                .product-image img{width:100%!important;height:100%!important;object-fit:contain!important;}
                .product-info{width:100%!important;min-width:0!important;box-sizing:border-box!important;padding:10px!important;}
                .product-category{color:#155eef!important;font-size:9px!important;font-weight:800!important;}
                .product-info h3{font-size:clamp(12px,3.5vw,15px)!important;line-height:1.25!important;color:#17243b!important;margin:5px 0!important;overflow-wrap:anywhere!important;}
                .product-info>p{font-size:11px!important;line-height:1.35!important;color:#6b7890!important;height:auto!important;max-height:3em!important;overflow:hidden!important;margin:0 0 10px!important;}
                .product-bottom{display:flex!important;align-items:center!important;justify-content:space-between!important;gap:6px!important;flex-wrap:wrap!important;}
                .product-bottom>strong{font-size:13px!important;color:#0b2d68!important;}
                .add-button{font-size:10px!important;padding:8px 9px!important;border:0!important;border-radius:10px!important;background:#155eef!important;color:#fff!important;white-space:nowrap!important;}
                @media(min-width:600px){.filters{grid-template-columns:minmax(0,1fr) minmax(0,.8fr)!important}.price-filter{grid-column:1/-1!important}.product-grid{grid-template-columns:repeat(3,minmax(0,1fr))!important;gap:16px!important}}
                @media(min-width:900px){.product-grid{grid-template-columns:repeat(4,minmax(0,1fr))!important}}
            """.trimIndent()
            Screen.CART, Screen.PRODUCT -> """
                .inner-page{width:100%!important;max-width:900px!important;margin:0 auto!important;padding:22px 14px 34px!important;}
                .page-title{margin-bottom:20px!important;}
                .page-title h1{font-size:clamp(25px,6vw,34px)!important;color:#0b2d68!important;}
                .cart-layout{display:flex!important;flex-direction:column!important;gap:14px!important;}
                .cart-items,.summary-card{width:100%!important;box-sizing:border-box!important;border:1px solid #e3e9f2!important;border-radius:18px!important;background:#fff!important;}
                .cart-items{padding:0 12px!important;}
                .cart-item{display:flex!important;align-items:center!important;gap:10px!important;flex-wrap:wrap!important;padding:14px 0!important;}
                .cart-thumb{width:64px!important;height:64px!important;flex:0 0 64px!important;border-radius:13px!important;overflow:hidden!important;}
                .cart-product{flex:1 1 120px!important;min-width:0!important;}
                .cart-product h3{font-size:14px!important;overflow-wrap:anywhere!important;}
                .cart-line-total{margin-left:auto!important;gap:8px!important;}
                .summary-card{padding:17px!important;box-shadow:0 6px 18px rgba(18,46,91,.07)!important;}
                .summary-total strong{font-size:20px!important;}
                .button.full-button{min-height:48px!important;}
                .checkout-layout{display:flex!important;flex-direction:column!important;gap:14px!important;width:100%!important;min-width:0!important;}
                .checkout-form{width:100%!important;min-width:0!important;display:flex!important;flex-direction:column!important;gap:14px!important;}
                .form-card{width:100%!important;min-width:0!important;box-sizing:border-box!important;padding:clamp(14px,4vw,21px)!important;border:1px solid #e3e9f2!important;border-radius:18px!important;background:#fff!important;box-shadow:0 5px 18px rgba(18,46,91,.07)!important;}
                .form-card h2{font-size:18px!important;color:#0b2d68!important;margin:0 0 16px!important;}
                .form-card label{min-width:0!important;font-size:13px!important;line-height:1.45!important;gap:7px!important;}
                .form-card input:not([type=checkbox]):not([type=radio]),.form-card select,.form-card textarea{width:100%!important;max-width:100%!important;min-width:0!important;min-height:46px!important;box-sizing:border-box!important;border:1px solid #dce6f5!important;border-radius:12px!important;background:#fbfdff!important;padding:11px 12px!important;font-size:14px!important;}
                .privacy-note{font-size:12px!important;line-height:1.55!important;color:#6b7890!important;}
                .product-detail{display:flex!important;flex-direction:column!important;gap:20px!important;width:100%!important;min-width:0!important;background:#fff!important;border:1px solid #e3e9f2!important;border-radius:20px!important;overflow:hidden!important;box-shadow:0 8px 24px rgba(18,46,91,.08)!important;}
                .product-detail-image{width:100%!important;min-width:0!important;height:clamp(230px,65vw,380px)!important;background:#eaf2ff!important;display:grid!important;place-items:center!important;}
                .product-detail-image img{width:100%!important;height:100%!important;object-fit:contain!important;}
                .product-detail-info{padding:18px!important;min-width:0!important;}
                .product-detail-info h1{font-size:clamp(24px,6vw,34px)!important;color:#0b2d68!important;overflow-wrap:anywhere!important;}
                .product-detail-description{font-size:14px!important;line-height:1.6!important;color:#6b7890!important;}
                .product-detail-bottom{display:flex!important;align-items:center!important;justify-content:space-between!important;gap:12px!important;flex-wrap:wrap!important;margin:18px 0!important;}
                .product-detail-bottom strong{font-size:24px!important;color:#0b2d68!important;}
                .product-stock{border-radius:20px!important;background:#eaf2ff!important;color:#155eef!important;padding:7px 11px!important;font-size:12px!important;font-weight:700!important;}
                @media(min-width:720px){.checkout-layout{display:grid!important;grid-template-columns:minmax(0,1.4fr) minmax(260px,.8fr)!important;align-items:start!important;gap:20px!important}.product-detail{display:grid!important;grid-template-columns:minmax(0,1fr) minmax(0,.9fr)!important;align-items:center!important}.product-detail-image{height:430px!important}}
            """.trimIndent()
            Screen.TAXI, Screen.INFO, Screen.TRANSPORTS, Screen.PAYMENTS -> """
                .inner-page{width:100%!important;max-width:900px!important;margin:0 auto!important;padding:22px 14px 34px!important;}
                .page-title{margin-bottom:20px!important;}
                .page-title h1{font-size:clamp(25px,6vw,35px)!important;color:#0b2d68!important;}
                .page-title p{font-size:14px!important;line-height:1.55!important;}
                .form-card,.summary-card,.info-card,.transporte-card{background:#fff!important;border:1px solid #e3e9f2!important;border-radius:18px!important;box-shadow:0 5px 18px rgba(18,46,91,.07)!important;}
                .form-card{padding:clamp(15px,4vw,22px)!important;}
                .form-card h2,.summary-card h2,.info-card h2{color:#0b2d68!important;}
                .form-card input:not([type=checkbox]):not([type=radio]),.form-card select,.form-card textarea{border-radius:12px!important;min-height:46px!important;border-color:#dce6f5!important;background:#fbfdff!important;}
                .button-primary,.full-button{background:#155eef!important;color:#fff!important;border-radius:13px!important;}
                .info-grid,.transportes-grid{display:grid!important;grid-template-columns:repeat(2,minmax(0,1fr))!important;gap:12px!important;}
                .info-card{padding:17px!important;min-width:0!important;}
                .info-card p,.transporte-card p{font-size:13px!important;line-height:1.55!important;overflow-wrap:anywhere!important;}
                .info-icon{background:#eaf2ff!important;color:#155eef!important;border-radius:14px!important;}
                .transportes-hero{padding:22px!important;border-radius:20px!important;background:linear-gradient(135deg,#0b2d68,#155eef)!important;color:#fff!important;margin-bottom:22px!important;}
                .transportes-hero h1,.transportes-hero p{color:#fff!important;}
                .transporte-card{padding:16px!important;min-width:0!important;}
                .transporte-emoji{background:#eaf2ff!important;border-radius:13px!important;}
                .transportes-cta{padding:22px!important;border-radius:20px!important;background:linear-gradient(135deg,#0b2d68,#155eef)!important;color:#fff!important;}
                .transportes-cta h3,.transportes-cta p{color:#fff!important;}
                @media(max-width:420px){.info-grid,.transportes-grid{grid-template-columns:minmax(0,1fr)!important}.info-card{padding:18px!important}}
            """.trimIndent()
        }
        val script = """
            (function() {
              var id='dtt-android-native-theme';
              var style=document.getElementById(id);
              if(!style){style=document.createElement('style');style.id=id;document.head.appendChild(style);}
              style.textContent = `
                :root{color-scheme:light;--blue:#155eef;--blue-dark:#0b2d68;--sky:#eaf2ff;--ink:#17243b;--muted:#6b7890;--line:#e3e9f2;--bg:#f7f9fc}
                html,body{width:100%!important;min-height:100%!important;height:auto!important;max-width:100%!important;overflow-x:hidden!important;background:#f7f9fc!important}
                body{margin:0!important;padding:0 0 12px!important;color:#17243b!important;font-size:14px!important}
                *{box-sizing:border-box!important}
                img,svg,video{max-width:100%!important}
                .site-header,body>footer,.footer{display:none!important}
                main{width:100%!important;max-width:100%!important;padding:0!important;margin:0!important}
                a,button,input,select,textarea{-webkit-tap-highlight-color:transparent}
                .dtt-floating-cart{display:none!important}
                .section-heading{flex-wrap:wrap!important}
                .dtt-category-chips{display:flex!important;gap:8px!important;overflow-x:auto!important;white-space:nowrap!important;padding:1px 0 5px!important;scrollbar-width:none!important}
                .dtt-category-chips::-webkit-scrollbar{display:none!important}
                .dtt-category-chip{flex:0 0 auto!important;border:1px solid #e1e9f6!important;background:#fff!important;color:#253b60!important;border-radius:22px!important;padding:9px 14px!important;font-size:12px!important;font-weight:700!important}
                .dtt-category-chip.active{background:#0878ed!important;color:#fff!important;border-color:#0878ed!important;box-shadow:0 4px 10px rgba(8,120,237,.18)!important}
                .filters{min-width:0!important}
                .checkout-layout,.cart-layout{display:flex!important;flex-direction:column!important;gap:14px!important}
                .checkout-form{min-width:0!important;width:100%!important}
                .form-grid{grid-template-columns:repeat(2,minmax(0,1fr))!important;gap:12px!important}
                .span-two{grid-column:1/-1!important}
                .delivery-options{display:grid!important;grid-template-columns:repeat(2,minmax(0,1fr))!important;gap:10px!important}
                .delivery-option{min-width:0!important;padding:12px!important;overflow-wrap:anywhere!important}
                .order-summary{position:static!important}
                .cart-item{min-width:0!important}
                .cart-product{min-width:0!important}
                .cart-product h3{overflow-wrap:anywhere!important}
                .summary-row,.summary-total{gap:10px!important;flex-wrap:wrap!important}
                .summary-row strong,.summary-total strong{overflow-wrap:anywhere!important}
                .toast{left:12px!important;right:12px!important;bottom:12px!important;text-align:center!important}
                ${screenCss}
                @media(max-width:380px){.form-grid,.delivery-options{grid-template-columns:minmax(0,1fr)!important}.span-two{grid-column:auto!important}.product-grid{gap:8px!important}.product-info{padding:8px!important}}
              `;
              function dttRemoveFloatingCart(){var old=document.getElementById('dtt-floating-cart');if(old)old.remove();}
              dttRemoveFloatingCart();
              if(${catalogFlag}){
                var select=document.querySelector('.select-box select');
                if(select&&!document.querySelector('.dtt-category-chips')){
                  var chips=document.createElement('div');chips.className='dtt-category-chips';
                  Array.from(select.options).forEach(function(option,index){
                    var chip=document.createElement('button');chip.type='button';chip.textContent=index===0?'Todos':option.textContent;
                    chip.className='dtt-category-chip'+(option.value===select.value?' active':'');
                    chip.addEventListener('click',function(){
                      select.value=option.value;
                      select.dispatchEvent(new Event('change',{bubbles:true}));
                      chips.querySelectorAll('button').forEach(function(b){b.classList.remove('active')});
                      chip.classList.add('active');
                    });
                    chips.appendChild(chip);
                  });
                  select.closest('.select-box').style.display='none';
                  var searchBox=document.querySelector('.search-box');
                  if(searchBox)searchBox.insertAdjacentElement('afterend',chips);
                }
              }
              if(window.AndroidNavigation&&!window.__dttAndroidHooks){
                window.__dttAndroidHooks=true;
                document.addEventListener('click',function(event){
                  var link=event.target&&event.target.closest?event.target.closest('a'):null;if(!link)return;
                  var href=link.getAttribute('href')||'';
                  if(href==='#catalogo'||href.endsWith('/#catalogo')){event.preventDefault();window.AndroidNavigation.openCatalog();return;}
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
              if(${catalogFlag})setTimeout(function(){var el=document.getElementById('catalogo');if(el)el.scrollIntoView({block:'start'});},120);
              else window.scrollTo(0,0);
            })();
        """.trimIndent()
        webView.evaluateJavascript(script, null)
        syncCartCountFromWeb()
        updateNativeChrome()
    }

    private inner class StoreWebViewClient : WebViewClient() {
        override fun onPageStarted(view: WebView, url: String?, favicon: android.graphics.Bitmap?) {
            val pageUri = Uri.parse(url ?: HOME_URL)
            val trusted = pageUri.scheme == "https" && pageUri.host == STORE_HOST &&
                (pageUri.port == -1 || pageUri.port == 443)
            if (!trusted) {
                view.stopLoading()
                if (pageUri.scheme == "https" || pageUri.scheme == "http") openExternal(pageUri)
                return
            }
            super.onPageStarted(view, url, favicon)
        }

        override fun onPageFinished(view: WebView, url: String?) {
            super.onPageFinished(view, url)
            val pageUri = Uri.parse(url ?: HOME_URL)
            if (pageUri.scheme != "https" || pageUri.host != STORE_HOST || (pageUri.port != -1 && pageUri.port != 443)) {
                view.stopLoading()
                if (pageUri.scheme == "https" || pageUri.scheme == "http") openExternal(pageUri)
                return
            }
            installAndroidBridge()
            splashPanel.visibility = View.GONE
            val path = pageUri.path.orEmpty()
            if (path == "/admin" || path.startsWith("/admin/")) {
                view.loadUrl(HOME_URL)
                return
            }
            when {
                path == "/taxi" -> currentScreen = Screen.TAXI
                path == "/carrito" || path == "/pedido" -> currentScreen = Screen.CART
                path == "/transportes" -> currentScreen = Screen.TRANSPORTS
                path == "/informacion" -> currentScreen = Screen.PAYMENTS
                path.startsWith("/producto/") -> currentScreen = Screen.PRODUCT
                path == "/" && currentScreen == Screen.HOME -> currentScreen = Screen.HOME
            }
            syncCartCountFromWeb()
            applyAndroidPresentation()
        }

        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
            val uri = request.url
            val scheme = uri.scheme ?: return true
            val path = uri.path.orEmpty()
            if (scheme == "https" && uri.host == STORE_HOST && (uri.port == -1 || uri.port == 443)) {
                    when {
                        path == "/admin" || path.startsWith("/admin/") -> { navigateHome(); return true }
                        path == "/taxi" -> { navigateTaxi(); return true }
                        path == "/carrito" -> { navigateCart(); return true }
                        path == "/transportes" -> { openInfoRoute(Screen.TRANSPORTS, TRANSPORTS_URL); return true }
                        path == "/informacion" -> { openInfoRoute(Screen.PAYMENTS, PAYMENTS_URL); return true }
                        uri.fragment == "catalogo" -> { navigateCatalog(); return true }
                    }
                return false
            }
            if (scheme == "http" || scheme == "https") {
                openExternal(uri)
                return true
            }
            return true
        }

        override fun onReceivedSslError(view: WebView, handler: SslErrorHandler, error: android.net.http.SslError) {
            handler.cancel()
        }

        override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
            super.onReceivedError(view, request, error)
            if (request.isForMainFrame) {
                splashPanel.visibility = View.GONE
                webView.visibility = View.GONE
                errorPanel.visibility = View.VISIBLE
            }
        }
    }

    private fun installAndroidBridge() {
        val script = """
            (function() {
              var nativeBridge = window.AndroidNavigationNative;
              if (!nativeBridge || window.AndroidNavigation) return;
              window.AndroidNavigation = {
                updateCartCount: function(count) { nativeBridge.postMessage(JSON.stringify({action:'updateCartCount', count:Number(count)||0})); },
                openCatalog: function() { nativeBridge.postMessage(JSON.stringify({action:'openCatalog'})); },
                openTaxi: function() { nativeBridge.postMessage(JSON.stringify({action:'openTaxi'})); },
                openCart: function() { nativeBridge.postMessage(JSON.stringify({action:'openCart'})); },
                openHome: function() { nativeBridge.postMessage(JSON.stringify({action:'openHome'})); },
                openInfo: function() { nativeBridge.postMessage(JSON.stringify({action:'openInfo'})); }
              };
            })();
        """.trimIndent()
        webView.evaluateJavascript(script, null)
    }

    private fun openExternal(uri: Uri) {
        if (uri.scheme?.lowercase() !in setOf("https", "http", "tel", "mailto")) return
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
            currentScreen == Screen.INFO -> navigateHome()
            currentScreen == Screen.TRANSPORTS || currentScreen == Screen.PAYMENTS -> navigateInfo()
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
