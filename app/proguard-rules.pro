# ProGuard rules for Parse SDK (Back4App)
# Parse uses reflection for @ParseClassName and registerSubclass
-keep class com.example.trabalho1.ChamadoParse { *; }
-keepclassmembers class * extends com.parse.ParseObject { *; }

# Keep Parse SDK internals
-keep class com.parse.** { *; }
-dontwarn com.parse.**
