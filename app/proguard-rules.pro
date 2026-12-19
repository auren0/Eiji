# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.kts.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

-dontobfuscate

# Keep Google Drive sync serialization models and Play Services Auth classes in release builds
-keep @kotlinx.serialization.Serializable class ua.syt0r.kanji.core.sync.google.** { *; }
-keep class ua.syt0r.kanji.core.sync.google.**$Companion { *; }
-keep class ua.syt0r.kanji.core.sync.google.**$$serializer { *; }
-keep class com.google.android.gms.auth.api.identity.** { *; }