# JNI bridge entry points and terminal emulator callbacks.
-keep class dev.terje.engine.terminal.PtyNative { *; }
-keep class com.termux.terminal.** { *; }
-keep class com.termux.view.** { *; }

# Preserve native method names used by JNI.
-keepclasseswithmembernames class * {
    native <methods>;
}
