-keep class com.premium.weather.data.** { *; }
-keepclassmembers class * {
    @com.squareup.moshi.Json *;
}
-keep class androidx.room.** { *; }
