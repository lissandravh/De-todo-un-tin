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
        private val BRAND_BLUE = Color.rgb(20, 91, 180)
        private val BRAND_DARK = Color.rgb(11, 61, 120)
        private val TEXT_MUTED = Color.rgb(100, 116, 139)
        private val SELECTED_BG = Color.rgb(235, 243, 255)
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
            setPadding(dp(18), 0, dp(18), 0)
            setBackgroundColor(Color.WHITE)
            elevation = dp(3).toFloat()
        }
        topBar.addView(ImageView(this).apply {
            setImageResource(com.detodountin.app.R.drawable.ic_store_logo)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }, LinearLayout.LayoutParams(dp(34), dp(34)))
        topTitle = TextView(this).apply {
            text = "De todo un Tin"
            textSize = 18f
            setTextColor(BRAND_DARK)
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(dp(10), 0, 0, 0)
        }
        topBar.addView(topTitle, LinearLayout.LayoutParams(0, -2, 1f))
        root.addView(topBar, LinearLayout.LayoutParams(-1, dp(58)))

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
            setBackgroundColor(Color.WHITE)
            setPadding(dp(4), dp(5), dp(4), dp(5))
            elevation = dp(8).toFloat()
        }
        root.addView(bottomNavigation, LinearLayout.LayoutParams(-1, dp(66)))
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
        addNavigationItem("▦", "Catálogo", Screen.CATALOG) { navigateCatalog() }
        addNavigationItem("🚕", "Taxi", Screen.TAXI) { navigateTaxi() }
        addNavigationItem("🛒", "Carrito", Screen.CART) { navigateCart() }
    }

    private fun addNavigationItem(symbol: String, label: String, screen: Screen, action: () -> Unit) {
        val selected = currentScreen == screen
        val item = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(2), dp(5), dp(2), dp(3))
            setBackgroundColor(if (selected) SELECTED_BG else Color.TRANSPARENT)
            isClickable = true
            isFocusable = true
            contentDescription = label
            setOnClickListener { action() }
        }
        item.addView(TextView(this).apply {
            text = symbol
            textSize = if (symbol == "🚕" || symbol == "🛒") 19f else 23f
            gravity = Gravity.CENTER
            setTextColor(if (selected) BRAND_BLUE else TEXT_MUTED)
        })
        item.addView(TextView(this).apply {
            text = label
            textSize = 10f
            gravity = Gravity.CENTER
            setTextColor(if (selected) BRAND_BLUE else TEXT_MUTED)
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
                .hero{display:flex!important;flex-direction:column!important;justify-content:center!important;align-items:stretch!important;box-sizing:border-box!important;min-height:calc(100vh - 10px)!important;padding:34px 22px 30px!important;border-radius:0 0 28px 28px!important;}
                .hero-copy{width:100%!important;max-width:720px!important;margin:0 auto!important;}
                .hero h1{font-size:clamp(30px,8vw,39px)!important;line-height:1.12!important;margin:14px 0!important;}
                .hero p{font-size:15px!important;line-height:1.65!important;max-width:620px!important;}
                .hero-art{display:flex!important;align-self:center!important;margin:24px auto 0!important;max-width:260px!important;transform:scale(.88)!important;transform-origin:center!important;}
                .hero-actions{display:flex!important;flex-direction:column!important;gap:12px!important;margin-top:24px!important;}
                .hero-actions .button{width:100%!important;min-height:54px!important;justify-content:center!important;border-radius:15px!important;font-size:15px!important;}
            """.trimIndent()
            Screen.CATALOG -> ".hero{display:none!important;} #catalogo{display:block!important;margin-top:8px!important;}"
            Screen.TAXI -> """
                .taxi-page{max-width:720px!important;margin:0 auto!important;padding:20px 14px 28px!important;}
                .taxi-page .page-title{margin-bottom:20px!important;}
                .taxi-page .page-title h1{font-size:29px!important;margin:8px 0!important;}
                .taxi-page .checkout-layout{display:flex!important;flex-direction:column!important;gap:16px!important;}
                .taxi-page .checkout-form{display:flex!important;flex-direction:column!important;gap:14px!important;width:100%!important;}
                .taxi-page .form-card{display:flex!important;flex-direction:column!important;gap:15px!important;padding:17px!important;margin:0!important;border:1px solid #e6edf5!important;border-radius:18px!important;background:#fff!important;box-shadow:0 4px 18px rgba(15,35,70,.06)!important;}
                .taxi-page .form-card h2{font-size:18px!important;margin:0 0 2px!important;color:#0b3d78!important;}
                .taxi-page .form-card label:not(.checkbox-label){display:flex!important;flex-direction:column!important;align-items:stretch!important;gap:8px!important;font-size:14px!important;line-height:1.4!important;font-weight:600!important;color:#24364b!important;}
                .taxi-page .form-card input:not([type=checkbox]),.taxi-page .form-card select,.taxi-page .form-card textarea{display:block!important;width:100%!important;min-height:52px!important;box-sizing:border-box!important;padding:12px 14px!important;border:1px solid #d7e1ed!important;border-radius:12px!important;background:#fff!important;font-size:16px!important;color:#172b44!important;}
                .taxi-page .form-card textarea{min-height:104px!important;resize:vertical!important;}
                .taxi-page .form-grid{display:grid!important;grid-template-columns:1fr!important;gap:14px!important;}
                .taxi-page .checkbox-group{display:flex!important;flex-direction:column!important;gap:12px!important;padding:4px 0!important;}
                .taxi-page .checkbox-label{display:flex!important;flex-direction:row!important;align-items:center!important;gap:11px!important;min-height:36px!important;font-size:14px!important;color:#24364b!important;}
                .taxi-page input[type=checkbox]{width:21px!important;height:21px!important;min-height:21px!important;flex:0 0 21px!important;accent-color:#145bb4!important;}
                .taxi-page .full-button{display:flex!important;width:100%!important;min-height:56px!important;justify-content:center!important;border-radius:14px!important;font-size:15px!important;font-weight:700!important;}
                .taxi-page .privacy-note{font-size:13px!important;line-height:1.55!important;margin:2px 0!important;}
                .taxi-page .taxi-summary{padding:17px!important;border:1px solid #e6edf5!important;border-radius:18px!important;background:#f8fbff!important;}
                .taxi-page .taxi-summary h2{font-size:18px!important;color:#0b3d78!important;}
                .taxi-page .taxi-summary strong{overflow-wrap:anywhere!important;}
                .taxi-page .back-link{align-self:flex-start!important;padding:8px 0!important;}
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
                html,body{background:#f7f9fc!important}
                body{padding-bottom:8px!important}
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
                .dtt-home-featured{padding:22px 14px 28px!important;background:#f7f9fc!important}
                .dtt-home-featured-heading{display:flex!important;align-items:end!important;justify-content:space-between!important;gap:8px!important;margin:0 0 14px!important}
                .dtt-home-featured-heading strong{font-size:19px!important;color:#0b3d78!important}
                .dtt-home-featured-heading span{font-size:11px!important;color:#64748b!important}
                .dtt-home-featured-list{display:flex!important;gap:11px!important;overflow-x:auto!important;padding:2px 1px 10px!important;scroll-snap-type:x mandatory!important}
                .dtt-home-featured-card{flex:0 0 168px!important;max-width:168px!important;scroll-snap-align:start!important;border-radius:15px!important;overflow:hidden!important;background:#fff!important;box-shadow:0 3px 14px rgba(15,35,70,.07)!important}
                .dtt-home-featured-card .product-image{height:120px!important}
                .dtt-home-featured-card .product-info{padding:10px!important}
                .dtt-home-featured-card .product-info h3{font-size:13px!important}
                .dtt-home-featured-card .product-info p{display:none!important}
                .dtt-home-featured-card .product-bottom{display:none!important}
                .dtt-home-featured-all{display:block!important;width:100%!important;min-height:48px!important;margin-top:8px!important;border:0!important;border-radius:13px!important;background:#e8f1ff!important;color:#145bb4!important;font-size:14px!important;font-weight:700!important}
                .dtt-floating-cart{position:fixed!important;right:17px!important;bottom:16px!important;z-index:2147483000!important;width:62px!important;height:62px!important;border:0!important;border-radius:50%!important;background:#145bb4!important;color:#fff!important;box-shadow:0 7px 22px rgba(20,91,180,.35)!important;display:flex!important;align-items:center!important;justify-content:center!important;font-size:27px!important;cursor:pointer!important;transition:transform .18s ease,box-shadow .18s ease!important}
                .dtt-floating-cart:active{transform:scale(.92)!important}
                .dtt-floating-cart-badge{position:absolute!important;top:-3px!important;right:-3px!important;min-width:23px!important;height:23px!important;padding:0 5px!important;border:2px solid #fff!important;border-radius:20px!important;background:#e53950!important;color:#fff!important;font-size:11px!important;font-weight:800!important;display:flex!important;align-items:center!important;justify-content:center!important}
                @keyframes dttCartPulse{0%{transform:scale(1)}45%{transform:scale(1.13)}100%{transform:scale(1)}}
                .dtt-cart-pulse{animation:dttCartPulse .32s ease!important}
                .dtt-native-press{transition:transform .16s ease,opacity .16s ease!important}
                .dtt-native-press:active,.hero-actions .button:active,.add-button:active,.full-button:active,.dtt-home-featured-all:active{transform:scale(.97)!important;opacity:.9!important}
                .hero-actions .button,.add-button,.full-button,.dtt-home-featured-all{transition:transform .16s ease,opacity .16s ease,box-shadow .16s ease!important}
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
              window.__dttHomeMode=${homeFlag};
              function dttRenderHomeFeatured(){
                if(!window.__dttHomeMode)return;
                var hero=document.querySelector('.hero');
                var catalog=document.getElementById('catalogo');
                if(!hero||!catalog)return;
                var intro=hero.querySelector('.hero-copy p');
                if(intro&&!intro.dataset.dttCopy){
                  intro.textContent='Compra productos para tu hogar o solicita un taxi en La Habana. Coordina tu pedido o viaje por WhatsApp de forma rápida y sencilla.';
                  intro.dataset.dttCopy='true';
                }
                var source=Array.prototype.slice.call(catalog.querySelectorAll('.product-card')).slice(0,4);
                var section=document.getElementById('dtt-home-featured');
                if(source.length===0){if(section)section.style.display='none';return;}
                if(!section){
                  section=document.createElement('section');
                  section.id='dtt-home-featured';
                  section.className='dtt-home-featured';
                  section.innerHTML='<div class="dtt-home-featured-heading"><strong>Productos destacados</strong><span>Descubre lo que tenemos</span></div><div class="dtt-home-featured-list"></div><button class="dtt-home-featured-all" type="button">Ver todo el catálogo</button>';
                  hero.insertAdjacentElement('afterend',section);
                  section.querySelector('.dtt-home-featured-all').addEventListener('click',function(){
                    if(window.AndroidNavigation)window.AndroidNavigation.openCatalog();
                  });
                }
                var list=section.querySelector('.dtt-home-featured-list');
                if(list.dataset.rendered==='true')return;
                source.forEach(function(card){
                  var clone=card.cloneNode(true);
                  clone.classList.add('dtt-home-featured-card');
                  var add=clone.querySelector('.add-button');
                  if(add)add.remove();
                  clone.addEventListener('click',function(){
                    if(window.AndroidNavigation)window.AndroidNavigation.openCatalog();
                  });
                  list.appendChild(clone);
                });
                list.dataset.rendered='true';
                section.style.display='block';
              }
              if(${catalogFlag}){dttInstallFloatingCart();}else{dttRemoveFloatingCart();}
              if(${homeFlag}){
                dttRenderHomeFeatured();
                if(!window.__dttHomeProductsObserver){
                  window.__dttHomeProductsObserver=true;
                  var catalogNode=document.getElementById('catalogo');
                  if(catalogNode){
                    new MutationObserver(function(){
                      var list=document.querySelector('#dtt-home-featured .dtt-home-featured-list');
                      if(!list||list.dataset.rendered!=='true')dttRenderHomeFeatured();
                    }).observe(catalogNode,{childList:true,subtree:true});
                  }
                }
              }else{
                var oldFeatured=document.getElementById('dtt-home-featured');
                if(oldFeatured)oldFeatured.remove();
              }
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
