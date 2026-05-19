# Default ProGuard rules for ElderlyPhone
-keepattributes Signature
-keepattributes *Annotation*

# Keep Room entities
-keep class com.elderlyphone.app.data.model.** { *; }

# Keep Coil
-dontwarn coil.**
