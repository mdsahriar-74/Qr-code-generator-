# ProGuard Rules - Minification
-keepattributes SourceFile,LineNumberTable
-keep class com.google.zxing.** { *; }

# Keep QR code related classes
-keep class androidx.** { *; }
-dontwarn androidx.**
