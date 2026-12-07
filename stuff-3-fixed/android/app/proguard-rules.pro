# ProGuard rules for Things 3 Android
-keep class androidx.room.** { *; }
-keep class androidx.compose.** { *; }
-keep class com.things3.android.** { *; }

-dontwarn androidx.room.**
-dontwarn androidx.compose.**

-keepnames class kotlinx.coroutines.** { *; }
