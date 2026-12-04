# Keep source information so release crash reports remain useful.
-keepattributes SourceFile,LineNumberTable

# ZXing is used through its public API only, but keeping it avoids R8
# stripping classes that are selected reflectively by some scanners.
-keep class com.google.zxing.** { *; }
-dontwarn com.google.zxing.**

-dontwarn org.jetbrains.annotations.**
