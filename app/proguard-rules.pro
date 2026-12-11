# FindTrack release rules.
# Room keeps entity/DAO metadata via kept generated code; nothing special required.
-keepattributes *Annotation*,InnerClasses
-dontnote kotlinx.coroutines.**

# Clerk + Convex use reflection and Kotlin serialization at runtime.
-keep class com.clerk.** { *; }
-keep class dev.convex.** { *; }
-keep class kotlinx.serialization.** { *; }
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }
