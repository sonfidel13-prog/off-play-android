# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.kts.

# Keep NewPipeExtractor classes
-keep class org.schabi.newpipe.extractor.** { *; }

# Keep YouTubeDL-Android classes
-keep class com.github.yausername.youtubedl_android.** { *; }

# Keep Jaudiotagger classes
-keep class org.jaudiotagger.** { *; }

# Media3 ExoPlayer
-keep class androidx.media3.** { *; }

# Kotlin Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}

# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**
