# Add project specific ProGuard rules here.

# Keep Room entities
-keep class com.cardapp.data.local.entity.** { *; }

# Keep domain models
-keep class com.cardapp.domain.model.** { *; }

# Keep backup models for serialization
-keep class com.cardapp.data.backup.** { *; }

# ML Kit
-keep class com.google.mlkit.** { *; }
-dontwarn com.google.mlkit.**

# ZXing
-keep class com.google.zxing.** { *; }
-dontwarn com.google.zxing.**

# Google Sign-In & Drive API
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.android.gms.**
-keep class com.google.api.** { *; }
-dontwarn com.google.api.**

# Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}

# Kotlin Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.cardapp.**$$serializer { *; }
-keepclassmembers class com.cardapp.** {
    *** Companion;
}
-keepclasseswithmembers class com.cardapp.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Compose
-dontwarn androidx.compose.**

# OkHttp (used by Google API client)
-dontwarn okhttp3.**
-dontwarn okio.**

# Gson (used by Google API client)
-keepattributes Signature
-keepattributes *Annotation*
-dontwarn sun.misc.**
-keep class com.google.gson.** { *; }

# Apache HTTP client (used by Google API client)
-dontwarn org.apache.http.**
-dontwarn javax.naming.**
-dontwarn org.ietf.jgss.**
