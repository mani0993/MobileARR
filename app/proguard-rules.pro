# MobileARR R8 / ProGuard rules
-keepattributes *Annotation*
-keep class dev.mobilearr.app.model.** { *; }
-dontwarn org.apache.commons.compress.**
-dontwarn org.tukaani.xz.**
-dontwarn com.github.luben.**
-dontwarn org.brotli.**
-dontwarn okhttp3.**
-dontwarn okio.**
