# NAMAJ YR ProGuard / R8 Rules

# Keep WebView JavaScript interfaces if added in future extensions
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

# Keep AndroidX WebKit classes
-keep class androidx.webkit.** { *; }

# Keep custom Config object
-keep class com.example.Config { *; }

# Preserve line numbers for readable crash stack traces
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
