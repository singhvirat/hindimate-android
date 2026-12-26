# HindiMate ProGuard / R8 Release Rules

# Preserve Hilt / Dagger annotations and injected members
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-keepclassmembers class * {
    @javax.inject.* *;
    @jakarta.inject.* *;
}

# Room entities and database classes
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Google ML Kit On-Device Translation & Language ID
-keep class com.google.mlkit.** { *; }
-dontwarn com.google.mlkit.**
-dontwarn com.google.android.gms.**

# Coroutines & Play Services Tasks
-keepnames class kotlinx.coroutines.android.AndroidExceptionPreHandler
-dontwarn kotlinx.coroutines.flow.**
