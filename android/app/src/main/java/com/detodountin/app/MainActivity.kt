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

    private enum class Screen { HOME, CATALOG, TAXI, CART, INFO, TRANSPORTS, PAYMENTS }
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
            setTextColor(Color.rgb(220, 232, 255))
            letterSpacing = .08f
        }
        heading.addView(topTitle)
        heading.addView(topSubtitle, LinearLayout.LayoutParams(-2, -2).apply { topMargin = dp(2) })
        topBar.addView(heading, LinearLayout.LayoutParams(0, -2, 1f))
        val headerMark = TextView(this).apply {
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
        topBar.addView(headerMark, LinearLayout.LayoutParams(dp(44), dp(44)))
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
            Screen.INFO -> "Información"
            Screen.TRANSPORTS -> "Transportes"
            Screen.PAYMENTS -> "Pagos y entregas"
        }
        topSubtitle.text = when (currentScreen) {
            Screen.HOME -> "TODO LO QUE BUSCAS, MÁS CERCA"
            Screen.CATALOG -> "DESCUBRE Y ELIGE TUS PRODUCTOS"
            Screen.TAXI -> "TU VIAJE, MÁS FÁCIL"
            Screen.CART -> "REVISA TU SELECCIÓN"
            Screen.INFO -> "SERVICIOS Y DATOS DE LA TIENDA"
            Screen.TRANSPORTS -> "CONOCE NUESTROS SERVICIOS"
            Screen.PAYMENTS -> "OPCIONES PARA TU PEDIDO"
        }
        val isHome = currentScreen == Screen.HOME
        topBar.background = if (isHome) android.graphics.drawable.GradientDrawable().apply {
            setColor(Color.WHITE)
        } else android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(BRAND_DARK, BRAND_BLUE)
        )
        topTitle.setTextColor(if (isHome) BRAND_DARK else Color.WHITE)
        topSubtitle.setTextColor(if (isHome) BRAND_BLUE else Color.rgb(220, 232, 255))
        (topBar.getChildAt(0) as? FrameLayout)?.background = android.graphics.drawable.GradientDrawable().apply {
            shape = android.graphics.drawable.GradientDrawable.OVAL
            setColor(if (isHome) Color.rgb(239, 245, 255) else Color.WHITE)
        }
        (topBar.getChildAt(2) as? TextView)?.background = android.graphics.drawable.GradientDrawable().apply {
            shape = android.graphics.drawable.GradientDrawable.OVAL
            setColor(BRAND_BLUE)
            setStroke(dp(1), Color.rgb(215, 230, 255))
        }
        (topBar.getChildAt(2) as? TextView)?.setTextColor(Color.WHITE)
        buildBottomNavigation()
    }

    private fun navigateHome() {
        currentScreen = Screen.HOME
        errorPanel.visibility = View.GONE
        taxiPanel.visibility = View.GONE
        infoPanel.visibility = View.GONE
        webView.visibility = View.VISIBLE
        updateNativeChrome()
        if (webView.url.orEmpty().substringBefore("#").trimEnd('/') != HOME_URL.trimEnd('/')) webView.loadUrl(HOME_URL)
        else applyAndroidPresentation()
    }

    private fun navigateCatalog() {
        currentScreen = Screen.CATALOG
        errorPanel.visibility = View.GONE
        taxiPanel.visibility = View.GONE
        infoPanel.visibility = View.GONE
        webView.visibility = View.VISIBLE
        updateNativeChrome()
        if (webView.url.orEmpty().substringBefore("#").trimEnd('/') != HOME_URL.trimEnd('/')) webView.loadUrl(HOME_URL)
        else applyAndroidPresentation()
    }

    private fun navigateTaxi() {
        currentScreen = Screen.TAXI
        errorPanel.visibility = View.GONE
        splashPanel.visibility = View.GONE
        webView.visibility = View.GONE
        infoPanel.visibility = View.GONE
        taxiPanel.visibility = View.VISIBLE
        progress.visibility = View.GONE
        updateNativeChrome()
    }

    private fun navigateCart() {
        currentScreen = Screen.CART
        errorPanel.visibility = View.GONE
        taxiPanel.visibility = View.GONE
        infoPanel.visibility = View.GONE
        webView.visibility = View.VISIBLE
        updateNativeChrome()
        if (!webView.url.orEmpty().startsWith(CART_URL)) webView.loadUrl(CART_URL) else applyAndroidPresentation()
    }

    private fun navigateInfo() {
        currentScreen = Screen.INFO
        errorPanel.visibility = View.GONE
        splashPanel.visibility = View.GONE
        webView.visibility = View.GONE
        taxiPanel.visibility = View.GONE
        infoPanel.visibility = View.VISIBLE
        progress.visibility = View.GONE
        updateNativeChrome()
    }

    private fun openInfoRoute(screen: Screen, url: String) {
        currentScreen = screen
        infoPanel.visibility = View.GONE
        taxiPanel.visibility = View.GONE
        errorPanel.visibility = View.GONE
        webView.visibility = View.VISIBLE
        updateNativeChrome()
        if (webView.url.orEmpty().substringBefore("?").trimEnd('/') != url.trimEnd('/')) webView.loadUrl(url)
        else applyAndroidPresentation()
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
            text = "ℹ️"
            textSize = 42f
            gravity = Gravity.CENTER
        }, LinearLayout.LayoutParams(-1, dp(62)))
        panel.addView(TextView(this).apply {
            text = "Información"
            textSize = 26f
            gravity = Gravity.CENTER
            setTextColor(BRAND_DARK)
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, dp(8), 0, dp(5))
        })
        panel.addView(TextView(this).apply {
            text = "Conoce nuestros servicios y las opciones disponibles para tus compras."
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(TEXT_MUTED)
            setLineSpacing(dp(3).toFloat(), 1f)
            setPadding(dp(8), 0, dp(8), dp(24))
        })
        fun infoButton(icon: String, title: String, description: String, action: () -> Unit) {
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(16), dp(16), dp(14), dp(16))
                background = android.graphics.drawable.GradientDrawable().apply {
                    setColor(Color.WHITE)
                    cornerRadius = dp(17).toFloat()
                    setStroke(dp(1), Color.rgb(224, 232, 244))
                }
                isClickable = true
                isFocusable = true
                elevation = dp(2).toFloat()
                setOnClickListener { action() }
            }
            card.addView(TextView(this).apply {
                text = icon
                textSize = 29f
                gravity = Gravity.CENTER
                background = android.graphics.drawable.GradientDrawable().apply {
                    setColor(Color.rgb(234, 242, 255))
                    cornerRadius = dp(13).toFloat()
                }
            }, LinearLayout.LayoutParams(dp(54), dp(54)))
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
            panel.addView(card, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(14) })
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

    private fun applyAndroidPresentation() {
        if (currentScreen == Screen.TAXI) return
        val catalogFlag = currentScreen == Screen.CATALOG
        val screenCss = when (currentScreen) {
            Screen.HOME -> """
                #catalogo{display:none!important;}
                html,body{height:100%!important;max-height:100%!important;overflow:hidden!important;background:#f7f9ff!important;}
                body{padding:0!important;}
                .hero{position:fixed!important;inset:0!important;z-index:5!important;width:100%!important;height:100dvh!important;min-height:0!important;max-height:100dvh!important;box-sizing:border-box!important;overflow:hidden!important;display:flex!important;flex-direction:column!important;justify-content:flex-start!important;align-items:stretch!important;gap:0!important;padding:clamp(18px,3dvh,28px) 20px 12px!important;border-radius:0!important;background:radial-gradient(ellipse at 15% 38%,#e7f1ff 0%,#f7f9ff 56%,#dceaff 100%)!important;color:#0b2d68!important;}
                .hero::before{content:''!important;position:absolute!important;left:-12%!important;right:-12%!important;top:18%!important;height:23%!important;border-radius:50%!important;background:linear-gradient(110deg,#d7e8ff,#f8fbff)!important;z-index:-1!important;}
                .hero-copy{position:relative!important;z-index:2!important;width:67%!important;max-width:720px!important;margin:18% 0 0!important;flex:0 0 auto!important;}
                .hero .eyebrow{font-size:clamp(9px,1.7dvh,11px)!important;letter-spacing:.12em!important;color:#155eef!important;}
                .hero h1{font-size:clamp(28px,7.2vw,39px)!important;line-height:1.04!important;margin:8px 0 10px!important;color:#0b2d68!important;}
                .hero h1 em{color:#155eef!important;}
                .hero p{font-size:clamp(13px,3.5vw,17px)!important;line-height:1.35!important;color:#183b75!important;margin:0!important;}
                .hero-art{position:absolute!important;z-index:1!important;right:1%!important;top:21%!important;display:flex!important;justify-content:center!important;align-items:center!important;width:48%!important;height:clamp(145px,27dvh,215px)!important;min-height:0!important;margin:0!important;max-width:250px!important;flex:0 0 auto!important;transform:none!important;}
                .circle-one{width:clamp(128px,29vw,190px)!important;height:clamp(128px,29vw,190px)!important;background:linear-gradient(145deg,#dceaff,#b9d7ff)!important;}
                .circle-two{width:clamp(100px,23vw,150px)!important;height:clamp(100px,23vw,150px)!important;}
                .art-card{width:clamp(126px,35vw,170px)!important;height:clamp(112px,22dvh,155px)!important;border-radius:19px!important;transform:rotate(3deg)!important;box-shadow:0 12px 26px rgba(14,62,140,.2)!important;}
                .art-card>strong{font-size:clamp(1.7rem,7vw,2.15rem)!important;}
                .art-goods{gap:8px!important;margin:6px 0!important;}
                .art-goods span{width:31px!important;height:31px!important;font-size:1.05rem!important;}
                .art-card small{font-size:.58rem!important;}
                .sparkle{font-size:1.6rem!important;}
                .hero-actions{position:absolute!important;z-index:3!important;left:18px!important;right:18px!important;bottom:clamp(112px,19dvh,148px)!important;display:flex!important;flex-direction:row!important;gap:12px!important;margin:0!important;}
                .hero-actions .button{width:50%!important;min-height:clamp(118px,22dvh,165px)!important;box-sizing:border-box!important;display:flex!important;flex-direction:column!important;justify-content:center!important;align-items:center!important;gap:10px!important;border-radius:26px!important;font-size:clamp(16px,4.4vw,21px)!important;line-height:1.12!important;font-weight:800!important;letter-spacing:.01em!important;white-space:normal!important;text-align:center!important;box-shadow:0 9px 22px rgba(2,35,95,.2)!important;}
                .hero-actions .button svg{display:none!important;}
                .hero-actions .button::before{font-size:clamp(34px,9vw,48px)!important;line-height:1!important;display:block!important;}
                .hero-actions .button-light::before{content:'🛍️'!important;}
                .hero-actions .button-outline::before{content:'🚕'!important;}
                .hero-actions .button-light{background:linear-gradient(145deg,#1684ff,#0756d8)!important;color:#fff!important;border:0!important;}
                .hero-actions .button-outline{background:linear-gradient(145deg,#0b4eaa,#082b66)!important;border:0!important;color:#fff!important;}
                .hero::after{content:'⭐ ¿Por qué elegirnos?\\A 🛡 Compra segura     ⚡ Entrega confiable     🎧 Atención personalizada'!important;white-space:pre-wrap!important;position:absolute!important;left:18px!important;right:18px!important;bottom:10px!important;height:88px!important;box-sizing:border-box!important;padding:12px 8px!important;border-radius:24px!important;background:linear-gradient(135deg,#eaf2ff,#f7f9ff)!important;color:#0b2d68!important;text-align:center!important;font-size:clamp(10px,2.8vw,13px)!important;line-height:1.65!important;font-weight:700!important;display:block!important;}
                @media(max-height:700px){.hero{padding-top:8px!important}.hero-copy{margin-top:13%!important}.hero h1{font-size:27px!important;margin:5px 0 7px!important}.hero p{font-size:12px!important}.hero-art{top:17%!important;height:130px!important}.hero-actions{bottom:112px!important}.hero-actions .button{min-height:105px!important;border-radius:20px!important;font-size:15px!important}.hero::after{height:88px!important;font-size:10px!important}}
                @media(max-width:360px){.hero-copy{width:72%!important}.hero-art{right:-3%!important;width:44%!important}.hero-actions{left:12px!important;right:12px!important;gap:8px!important}.hero-actions .button{font-size:14px!important}}
            """.trimIndent()
            Screen.CATALOG -> """
                .hero{display:none!important;}
                #catalogo,.catalog-section{display:block!important;width:100%!important;max-width:none!important;min-width:0!important;box-sizing:border-box!important;margin:0!important;padding:22px 14px 34px!important;background:#f7f9fc!important;}
                .section-heading{width:100%!important;box-sizing:border-box!important;align-items:flex-start!important;margin-bottom:17px!important;}
                .section-heading h2{font-size:24px!important;color:#0b2d68!important;}
                .section-heading p{color:#6b7890!important;font-size:13px!important;}
                .section-heading .eyebrow{color:#155eef!important;}
                .result-count{background:#eaf2ff!important;color:#155eef!important;border-radius:30px!important;padding:7px 10px!important;font-size:11px!important;font-weight:800!important;white-space:nowrap!important;}
                .filters{display:flex!important;flex-direction:column!important;gap:10px!important;width:100%!important;margin-bottom:17px!important;}
                .search-box,.select-box,.price-filter{width:100%!important;max-width:none!important;box-sizing:border-box!important;border:1px solid #e3e9f2!important;border-radius:13px!important;background:#fff!important;padding:11px 13px!important;}
                .product-grid{display:grid!important;width:100%!important;max-width:none!important;min-width:0!important;box-sizing:border-box!important;grid-template-columns:repeat(2,minmax(0,1fr))!important;gap:11px!important;margin:0!important;padding:0!important;}
                .product-card{display:flex!important;flex-direction:column!important;width:100%!important;min-width:0!important;max-width:none!important;box-sizing:border-box!important;border:1px solid #e3e9f2!important;border-radius:16px!important;overflow:hidden!important;background:#fff!important;box-shadow:0 4px 14px rgba(18,46,91,.07)!important;}
                .product-image{width:100%!important;height:142px!important;background:#eaf2ff!important;}
                .product-image img{width:100%!important;height:100%!important;object-fit:contain!important;}
                .available-tag{background:#e7f8ee!important;color:#147d4a!important;border-radius:30px!important;font-size:9px!important;font-weight:800!important;}
                .product-info{width:100%!important;min-width:0!important;box-sizing:border-box!important;padding:11px!important;}
                .product-category{color:#155eef!important;font-size:10px!important;font-weight:800!important;}
                .product-info h3{font-size:14px!important;line-height:1.25!important;color:#17243b!important;margin:5px 0!important;overflow-wrap:anywhere!important;}
                .product-info p{font-size:11px!important;line-height:1.4!important;color:#6b7890!important;}
                .product-bottom{display:flex!important;align-items:center!important;justify-content:space-between!important;gap:6px!important;flex-wrap:wrap!important;}
                .product-bottom strong{font-size:14px!important;color:#0b2d68!important;}
                .add-button{font-size:11px!important;padding:9px 10px!important;border:0!important;border-radius:10px!important;background:#155eef!important;color:#fff!important;}
            """.trimIndent()
            Screen.CART -> """
                .dtt-floating-cart{background:#155eef!important;color:#fff!important;}
                .dtt-floating-cart-badge{background:#0b2d68!important;border-color:#f7f9fc!important;}
            """.trimIndent()
            Screen.TAXI, Screen.INFO, Screen.TRANSPORTS, Screen.PAYMENTS -> ""
        }
        val script = """
            (function() {
              var id='dtt-android-native-theme';
              var style=document.getElementById(id);
              if(!style){style=document.createElement('style');style.id=id;document.head.appendChild(style);}
              style.textContent = `
                :root{color-scheme:light}
                html,body{background:#f7f9fc!important;overflow-x:hidden!important}
                body{padding-bottom:8px!important;color:#17243b!important}
                .site-header,body>footer,.footer{display:none!important}
                main{padding-top:0!important}
                .dtt-home-featured,.dtt-home-featured-heading,.dtt-home-featured-list,.dtt-home-featured-all{display:none!important}
                .dtt-floating-cart{position:fixed!important;right:16px!important;bottom:15px!important;z-index:2147483000!important;width:58px!important;height:58px!important;border:0!important;border-radius:18px!important;background:#155eef!important;color:#fff!important;box-shadow:0 8px 22px rgba(21,94,239,.28)!important;display:flex!important;align-items:center!important;justify-content:center!important;font-size:25px!important;cursor:pointer!important;transition:transform .18s ease!important}
                .dtt-floating-cart:active{transform:scale(.93)!important}
                .dtt-floating-cart-badge{position:absolute!important;top:-5px!important;right:-5px!important;min-width:22px!important;height:22px!important;padding:0 5px!important;border:2px solid #f7f9fc!important;border-radius:20px!important;background:#0b2d68!important;color:#fff!important;font-size:11px!important;font-weight:800!important;display:flex!important;align-items:center!important;justify-content:center!important}
                .dtt-native-press,.hero-actions .button,.add-button{transition:transform .16s ease,opacity .16s ease!important}
                .dtt-native-press:active,.hero-actions .button:active,.add-button:active{transform:scale(.97)!important;opacity:.9!important}
                .filters{display:flex!important;flex-direction:column!important;gap:10px!important}
                .search-box,.select-box,.price-filter{width:100%!important;box-sizing:border-box!important}
                .checkout-layout,.cart-layout{display:flex!important;flex-direction:column!important;gap:14px!important}
                .form-card,.summary-card,.cart-item{border-radius:15px!important;box-shadow:0 3px 14px rgba(15,35,70,.06)!important}
                .cart-item{display:flex!important;gap:10px!important;padding:12px!important;flex-wrap:wrap!important}
                .cart-thumb{width:68px!important;height:68px!important;flex-shrink:0!important}
                .summary-card{padding:16px!important}
                .summary-total{font-size:17px!important}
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
                  button.classList.remove('dtt-cart-pulse');void button.offsetWidth;button.classList.add('dtt-cart-pulse');
                }
                button.dataset.count=String(count);
                if(badge){badge.textContent=count>99?'99+':String(count);badge.style.display=count>0?'flex':'none';}
                button.setAttribute('aria-label',count>0?'Abrir carrito, '+count+' artículos':'Abrir carrito');
              }
              function dttInstallFloatingCart(){
                var button=document.getElementById('dtt-floating-cart');
                if(!button){
                  button=document.createElement('button');
                  button.id='dtt-floating-cart';button.className='dtt-floating-cart dtt-native-press';button.type='button';
                  button.innerHTML='<span aria-hidden="true">🛒</span><span class="dtt-floating-cart-badge"></span>';
                  button.addEventListener('click',function(){
                    if(window.AndroidNavigation)window.AndroidNavigation.openCart();else window.location.href='/carrito';
                  });
                  document.body.appendChild(button);
                }
                dttUpdateFloatingCart();
                if(!window.__dttStorageHook){
                  window.__dttStorageHook=true;
                  var originalSetItem=Storage.prototype.setItem;
                  Storage.prototype.setItem=function(key,value){originalSetItem.apply(this,arguments);if(key==='detodountin-cart')window.dispatchEvent(new Event('dtt-cart-changed'));};
                  window.addEventListener('dtt-cart-changed',dttUpdateFloatingCart);
                }
              }
              dttRemoveFloatingCart();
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
        updateNativeChrome()
    }

    private inner class AndroidNavigationBridge {
        @JavascriptInterface fun openCatalog() { runOnUiThread { navigateCatalog() } }
        @JavascriptInterface fun openTaxi() { runOnUiThread { navigateTaxi() } }
        @JavascriptInterface fun openCart() { runOnUiThread { navigateCart() } }
        @JavascriptInterface fun openHome() { runOnUiThread { navigateHome() } }
        @JavascriptInterface fun openInfo() { runOnUiThread { navigateInfo() } }
    }

    private inner class StoreWebViewClient : WebViewClient() {
        override fun onPageFinished(view: WebView, url: String?) {
            super.onPageFinished(view, url)
            splashPanel.visibility = View.GONE
            val path = Uri.parse(url ?: HOME_URL).path.orEmpty()
            when {
                path == "/taxi" -> currentScreen = Screen.TAXI
                path == "/carrito" || path == "/pedido" -> currentScreen = Screen.CART
                path == "/transportes" -> currentScreen = Screen.TRANSPORTS
                path == "/informacion" -> currentScreen = Screen.PAYMENTS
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
                        uri.path == "/transportes" -> { openInfoRoute(Screen.TRANSPORTS, TRANSPORTS_URL); return true }
                        uri.path == "/informacion" -> { openInfoRoute(Screen.PAYMENTS, PAYMENTS_URL); return true }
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
