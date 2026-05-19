# Add project specific ProGuard rules here.
-keepattributes *Annotation*

# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *

# Gson
-keepattributes Signature
-keep class com.yjb.sync.data.db.entity.** { *; }

# OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**
