# ==============================================================================
# OWASP MASVS-RESILIENCE-2: ProGuard / R8 Obfuscation & Security Rules
# ==============================================================================

# Code Shrinking & Aggressive Optimization
-dontusemixedcaseclassnames
-repackageclasses 'com.astra.agent.obf'
-allowaccessmodification

# Strip verbose logging and debugging metadata in release builds
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
}

# Preserve cryptographic security providers & algorithms
-keepclassmembers class * extends java.security.Provider {
    *;
}
-keep class javax.crypto.** { *; }
-keep class java.security.** { *; }

# Preserve Android Jetpack Compose Runtime
-keep class androidx.compose.** { *; }
-dontwarn androidx.compose.**

# Kotlinx Serialization Rules
-keepattributes *Annotation*, InnerClasses, Signature
-keepclassmembers class * {
    @kotlinx.serialization.SerialName <fields>;
}
-keepclassmembers class * {
    companion object;
}

# OkHttp & Coroutines
-dontwarn okhttp3.**
-dontwarn okio.**
-keepnames class okhttp3.internal.publicsuffix.PublicSuffixDatabase

# ASTRA Domain Models that are serialized/deserialized via JSON
-keep class com.astra.agent.domain.model.** { *; }
-keep class com.astra.agent.data.** { *; }

