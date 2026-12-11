# Reglas de ProGuard / R8 para Campo Fresco
# Elementos de seguridad: ofuscación básica en release

-keepattributes *Annotation*
-keepattributes Signature
-keepattributes EnclosingMethod

# Firebase
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**
