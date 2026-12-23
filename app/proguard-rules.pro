# Project-specific R8 / ProGuard keep rules for release APK builds.

# Room database entities and generated implementations
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }

# Moshi JSON models
-keep @com.squareup.moshi.JsonClass class * { *; }
-keepclassmembers class * {
    @com.squareup.moshi.Json <fields>;
}

# Preserve Compose / Kotlin metadata for serialization & reflection safety
-keepattributes Signature, InnerClasses, EnclosingMethod, *Annotation*

# Firebase AI Logic & App Check
-keep class com.google.firebase.ai.** { *; }
-keep class com.google.firebase.appcheck.** { *; }
-dontwarn com.google.firebase.appcheck.debug.**
