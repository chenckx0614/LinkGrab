# Add project specific ProGuard rules here.
-keepattributes *Annotation*

# Kotlin Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers @kotlinx.serialization.Serializable class ** {
    *** Companion;
}
-keepclasseswithmembers class **$$serializer {
    *** INSTANCE;
}

# Retrofit
-keepattributes Signature
-keepattributes Exceptions
-keepattributes *Annotation*

# OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**
-keep class okhttp3.** { *; }

# Coil
-keep class coil3.** { *; }

# ITGSA SharedView Kit (小米/OPPO/vivo/荣耀统一一镜到底动画接口)
-dontwarn com.androidex.animation.sharedview.**
-keep class com.itgsa.animation.sharedview.** { *; }
-keep class com.androidex.animation.sharedview.** { *; }
