# Add project specific ProGuard / R8 rules here.
-keepattributes *Annotation*

# Preserve line numbers for deobfuscated stack traces in Google Play Console
# while anonymizing source file names.
-renamesourcefileattribute SourceFile
-keepattributes SourceFile,LineNumberTable

# Suppress benign warnings for optional JVM-only TLS providers referenced by OkHttp
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
