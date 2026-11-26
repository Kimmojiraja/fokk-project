# Fokk Browser Proguard / R8 Rules
-renamesourcefileattribute Fokk
-keepattributes LineNumberTable,*Annotation*

# Keep DNS, Data Models & Services
-keep class com.adshield.app.model.** { *; }
-keep class com.adshield.app.service.** { *; }

# Keep WebKit JavascriptInterface classes & methods
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
-keepattributes JavascriptInterface

# Keep Brave adblock-rust JNI classes and native bindings
-keep class org.mlm.adblock.** { *; }
-keepclassmembers class org.mlm.adblock.** { *; }
-dontwarn org.mlm.adblock.**

# Keep Google Play Services Code Scanner & AndroidX
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.android.gms.**
-dontwarn androidx.webkit.**
-dontwarn androidx.biometric.**
-dontwarn org.slf4j.**
-dontwarn javax.annotation.**
