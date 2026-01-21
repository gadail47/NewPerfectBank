# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Сохранить все классы в пакете responses
# -keep: указывает сохранить классы, которые соответствуют шаблону.
# class com.example.myapplication.network.responses.** { *; }:
#   - com.example.myapplication.network.responses.** : все классы (и подпакеты) внутри этого пакета.
#   - { *; }: сохранить всех членов (поля и методы) этих классов.

-keep class com.example.myapplication.network.responses.** { *; }


# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile