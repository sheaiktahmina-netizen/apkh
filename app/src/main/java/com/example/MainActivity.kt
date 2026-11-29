package com.example

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import android.view.ViewGroup
import android.webkit.ConsoleMessage
import android.webkit.JsPromptResult
import android.webkit.JsResult
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import androidx.webkit.WebViewAssetLoader
import com.example.ui.theme.DeepEmeraldBg
import com.example.ui.theme.NamajYrTheme

class MainActivity : ComponentActivity() {

    private lateinit var connectivityMonitor: ConnectivityMonitor
    private var isSplashReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        splashScreen.setKeepOnScreenCondition { !isSplashReady }
        Handler(Looper.getMainLooper()).postDelayed({ isSplashReady = true }, 900L)

        val darkScrim = DeepEmeraldBg.toArgb()
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(darkScrim),
            navigationBarStyle = SystemBarStyle.dark(darkScrim)
        )

        connectivityMonitor = ConnectivityMonitor(this)

        setContent {
            NamajYrTheme {
                NamajYrScreen(
                    connectivityMonitor = connectivityMonitor,
                    onInitialPageReady = { isSplashReady = true },
                    onExitRequested = { finish() }
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        connectivityMonitor.start()
    }

    override fun onStop() {
        super.onStop()
        connectivityMonitor.stop()
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun NamajYrScreen(
    connectivityMonitor: ConnectivityMonitor,
    onInitialPageReady: () -> Unit,
    onExitRequested: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val isOnline by connectivityMonitor.isOnline.collectAsStateWithLifecycle()

    var progress by remember { mutableIntStateOf(0) }
    var isLoading by remember { mutableStateOf(true) }
    var pageError by remember { mutableStateOf<PageErrorState?>(null) }
    var jsDialogState by remember { mutableStateOf<JsDialogState?>(null) }
    var lastBackPressTimeMs by remember { mutableLongStateOf(0L) }

    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var swipeRefreshRef by remember { mutableStateOf<SwipeRefreshLayout?>(null) }

    val assetLoader = remember(context) {
        WebViewAssetLoader.Builder()
            .setDomain(Config.ASSETS_DOMAIN)
            .addPathHandler(
                Config.ASSETS_PATH_PREFIX,
                WebViewAssetLoader.AssetsPathHandler(context)
            )
            .build()
    }

    val webView = remember {
        WebView.setWebContentsDebuggingEnabled(Config.ENABLE_DEBUG_LOGGING)
        WebView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(DeepEmeraldBg.toArgb())

            settings.apply {
                javaScriptEnabled = Config.ENABLE_JAVASCRIPT
                domStorageEnabled = Config.ENABLE_DOM_STORAGE
                allowFileAccess = false
                allowContentAccess = false
                useWideViewPort = true
                loadWithOverviewMode = true
                setSupportZoom(false)
                builtInZoomControls = false
                displayZoomControls = false
                mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            }

            webViewClient = object : WebViewClient() {
                override fun shouldInterceptRequest(
                    view: WebView?,
                    request: WebResourceRequest?
                ): WebResourceResponse? {
                    val uri = request?.url ?: return null
                    return assetLoader.shouldInterceptRequest(uri)
                }

                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?
                ): Boolean {
                    val uri = request?.url ?: return false
                    val urlString = uri.toString()

                    if (Config.EXTERNAL_URI_SCHEMES.any { urlString.startsWith(it, ignoreCase = true) }) {
                        openExternalUri(context, uri)
                        return true
                    }

                    val host = uri.host?.lowercase()
                    val isInternal = host == Config.ASSETS_DOMAIN ||
                        (host != null && Config.ALLOWED_INTERNAL_DOMAINS.any {
                            host.equals(it, ignoreCase = true)
                        })

                    if (isInternal) {
                        return false
                    }

                    if (Config.OPEN_EXTERNAL_LINKS_IN_BROWSER &&
                        (uri.scheme == "http" || uri.scheme == "https")
                    ) {
                        openExternalUri(context, uri)
                        return true
                    }

                    return false
                }

                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                    super.onPageStarted(view, url, favicon)
                    pageError = null
                    isLoading = true
                }

                override fun onPageCommitVisible(view: WebView?, url: String?) {
                    super.onPageCommitVisible(view, url)
                    onInitialPageReady()
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    isLoading = false
                    progress = 100
                    swipeRefreshRef?.isRefreshing = false
                    onInitialPageReady()
                }

                override fun onReceivedError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    error: WebResourceError?
                ) {
                    super.onReceivedError(view, request, error)
                    if (request?.isForMainFrame == true) {
                        isLoading = false
                        swipeRefreshRef?.isRefreshing = false
                        onInitialPageReady()
                        val errorCode = error?.errorCode ?: WebViewClient.ERROR_UNKNOWN
                        val description = error?.description?.toString().orEmpty()
                        pageError = PageErrorState(
                            description = description.ifBlank { "Error $errorCode" },
                            isOfflineError = !isOnline || isNetworkError(errorCode)
                        )
                    }
                }
            }

            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    progress = newProgress
                    isLoading = newProgress < 100
                }

                override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean {
                    if (Config.ENABLE_DEBUG_LOGGING && consoleMessage != null) {
                        Log.d(
                            "NamajYrConsole",
                            "[${consoleMessage.messageLevel()}] ${consoleMessage.message()} " +
                                "(${consoleMessage.sourceId()}:${consoleMessage.lineNumber()})"
                        )
                    }
                    return Config.ENABLE_DEBUG_LOGGING
                }

                override fun onJsAlert(
                    view: WebView?,
                    url: String?,
                    message: String?,
                    result: JsResult?
                ): Boolean {
                    jsDialogState = JsDialogState.Alert(
                        title = Config.APP_NAME,
                        message = message.orEmpty(),
                        onDismissed = {
                            result?.confirm()
                            jsDialogState = null
                        }
                    )
                    return true
                }

                override fun onJsConfirm(
                    view: WebView?,
                    url: String?,
                    message: String?,
                    result: JsResult?
                ): Boolean {
                    jsDialogState = JsDialogState.Confirm(
                        title = Config.APP_NAME,
                        message = message.orEmpty(),
                        onResult = { confirmed ->
                            if (confirmed) result?.confirm() else result?.cancel()
                            jsDialogState = null
                        }
                    )
                    return true
                }

                override fun onJsPrompt(
                    view: WebView?,
                    url: String?,
                    message: String?,
                    defaultValue: String?,
                    result: JsPromptResult?
                ): Boolean {
                    jsDialogState = JsDialogState.Prompt(
                        title = Config.APP_NAME,
                        message = message.orEmpty(),
                        defaultValue = defaultValue.orEmpty(),
                        onResult = { input ->
                            if (input != null) result?.confirm(input) else result?.cancel()
                            jsDialogState = null
                        }
                    )
                    return true
                }
            }

            loadUrl(Config.startUrl())
        }
    }

    LaunchedEffect(webView) {
        webViewRef = webView
    }

    DisposableEffect(lifecycleOwner, webView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> webView.onResume()
                Lifecycle.Event.ON_PAUSE -> webView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            (webView.parent as? ViewGroup)?.removeView(webView)
            webView.stopLoading()
            webView.destroy()
        }
    }

    // Prevent accidental app exit: navigate WebView history first, or require double-back at root
    BackHandler {
        val currentWebView = webViewRef
        if (currentWebView != null && currentWebView.canGoBack()) {
            currentWebView.goBack()
        } else {
            val now = SystemClock.elapsedRealtime()
            if (now - lastBackPressTimeMs <= Config.DOUBLE_BACK_EXIT_WINDOW_MS) {
                onExitRequested()
            } else {
                lastBackPressTimeMs = now
                Toast.makeText(
                    context,
                    context.getString(R.string.press_back_again_to_exit),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            WebProgressIndicator(
                progress = progress,
                isLoading = isLoading
            )
            OfflineStatusBanner(visible = !isOnline)

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        SwipeRefreshLayout(ctx).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            isEnabled = Config.ENABLE_PULL_TO_REFRESH
                            setOnChildScrollUpCallback { _, _ -> webView.scrollY > 0 }
                            setOnRefreshListener {
                                pageError = null
                                webView.reload()
                            }
                            addView(webView)
                            swipeRefreshRef = this
                        }
                    },
                    update = { swipeLayout ->
                        swipeLayout.isEnabled = Config.ENABLE_PULL_TO_REFRESH
                    }
                )

                val currentError = pageError
                if (currentError != null) {
                    WebErrorOverlay(
                        error = currentError,
                        onRetry = {
                            pageError = null
                            webView.reload()
                        },
                        onGoHome = {
                            pageError = null
                            webView.loadUrl(Config.startUrl())
                        }
                    )
                }
            }
        }
    }

    JsDialogHost(dialogState = jsDialogState)
}

private fun openExternalUri(context: Context, uri: Uri) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        if (Config.ENABLE_DEBUG_LOGGING) {
            Log.w("NamajYr", "No activity found to handle URI: $uri", e)
        }
    }
}

private fun isNetworkError(errorCode: Int): Boolean {
    return errorCode == WebViewClient.ERROR_HOST_LOOKUP ||
        errorCode == WebViewClient.ERROR_CONNECT ||
        errorCode == WebViewClient.ERROR_TIMEOUT
}
