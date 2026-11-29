package com.example

/**
 * Central configuration for NAMAJ YR.
 *
 * Update these values if you change entry files, WebView behavior, or external link routing.
 */
object Config {

    // Application display name (keep in sync with res/values/strings.xml -> app_name and metadata.json).
    const val APP_NAME = "NAMAJ YR"

    // Entry HTML file located inside app/src/main/assets/.
    const val START_PAGE = "index.html"

    // Secure virtual origin used by WebViewAssetLoader to serve local assets cleanly over HTTPS.
    const val ASSETS_DOMAIN = "appassets.androidplatform.net"
    const val ASSETS_PATH_PREFIX = "/assets/"

    // Enable JavaScript execution (required for prayer calculations, clocks, calendar, and Firebase verification).
    const val ENABLE_JAVASCRIPT = true

    // Enable HTML5 DOM storage / localStorage (required to persist verified member session).
    const val ENABLE_DOM_STORAGE = true

    // Enable or disable SwipeRefreshLayout pull-to-refresh gesture.
    const val ENABLE_PULL_TO_REFRESH = true

    // Enable or disable the thin Chrome-style loading progress bar at the top of the screen.
    const val ENABLE_PROGRESS_BAR = true

    // Enable WebView remote debugging (chrome://inspect) and verbose Logcat logs. Keep false in release builds.
    const val ENABLE_DEBUG_LOGGING = false

    // Double-back press window (ms) to prevent accidental app exit when at the root page.
    const val DOUBLE_BACK_EXIT_WINDOW_MS = 2000L

    // When true, external http/https links outside ASSETS_DOMAIN and ALLOWED_INTERNAL_DOMAINS open in the system browser.
    const val OPEN_EXTERNAL_LINKS_IN_BROWSER = true

    // Optional external hostnames permitted to navigate inside the WebView.
    val ALLOWED_INTERNAL_DOMAINS: List<String> = emptyList()

    // Non-HTTP URL schemes dispatched safely to native Android apps.
    val EXTERNAL_URI_SCHEMES: List<String> = listOf(
        "tel:",
        "mailto:",
        "sms:",
        "geo:",
        "whatsapp:",
        "intent:",
        "market:"
    )

    fun startUrl(): String {
        val cleanPage = START_PAGE.trimStart('/')
        return "https://$ASSETS_DOMAIN$ASSETS_PATH_PREFIX$cleanPage"
    }
}
