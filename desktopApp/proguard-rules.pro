# Avoid ProGuard optimization crash on Netty's optional Log4J2Logger incomplete class hierarchy
-dontoptimize

# Optional Java 21 virtual thread classes checked by okio at runtime on JDK 17
-dontwarn java.lang.Thread$Builder**

# Optional dependencies referenced by Ktor / Netty
-dontwarn io.netty.**
-dontwarn io.ktor.**
-dontwarn org.slf4j.**
-dontwarn org.apache.**
-dontwarn org.bouncycastle.**
-dontwarn org.conscrypt.**
-dontwarn org.eclipse.**
-dontwarn org.jboss.**
-dontwarn org.osgi.**
-dontwarn com.aayushatharva.**
-dontwarn com.github.**
-dontwarn com.google.**
-dontwarn com.jcraft.**
-dontwarn com.ning.**
-dontwarn com.oracle.**
-dontwarn lzma.sdk.**
-dontwarn net.jpountz.**
-dontwarn reactor.blockhound.**

# SQLite JDBC driver (JNI + DriverManager)
-keep class org.sqlite.** { *; }
-dontwarn org.sqlite.**

# JNA / FileKit native file dialogs & Windows DWM/DPAPI
-keep class com.sun.jna.** { *; }
-keep class * implements com.sun.jna.** { *; }
-keep interface * extends com.sun.jna.** { *; }
-keep class io.github.vinceglb.filekit.** { *; }
-dontwarn com.sun.jna.**
-dontwarn io.github.vinceglb.filekit.**

# Kotlinx Serialization & reflection
-keepattributes Signature,InnerClasses,EnclosingMethod,RuntimeVisibleAnnotations,AnnotationDefault
-keep @kotlinx.serialization.Serializable class ** { *; }
-keep class ua.syt0r.kanji.**$Companion { *; }
-keep class ua.syt0r.kanji.**$$serializer { *; }
