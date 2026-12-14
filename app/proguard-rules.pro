# Kinetiq v2.0 ProGuard / R8 Rules
# Full code shrinking and optimization remain enabled; only reflection/runtime entry points are preserved.

# Debugging stack trace metadata
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Kotlin & Coroutines runtime safety
-keep class kotlin.Metadata { *; }
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}
-dontwarn kotlinx.coroutines.flow.**

# Room Database, Entities, and DAOs
-keep class * extends androidx.room.RoomDatabase
-keep class * extends androidx.room.RoomDatabase$Callback
-keep @androidx.room.Entity class * {
    <init>(...);
    <fields>;
}
-keep @androidx.room.Dao interface * { *; }
-keepclassmembers class * extends androidx.room.RoomDatabase {
    public <methods>;
}
-dontwarn androidx.room.paging.**

# Lifecycle ViewModel & SavedStateHandle
-keepclassmembers class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}
-keepclassmembers class * extends androidx.lifecycle.AndroidViewModel {
    <init>(android.app.Application);
}

# Stored enum name lookups (Room + JSON backup)
-keep enum com.example.data.model.** { *; }

# Jetpack Compose & Material3 rely on official consumer ProGuard rules bundled in their AARs
-dontwarn org.codehaus.mojo.animal_sniffer.IgnoreJRERequirement

# Google Mobile Ads SDK & UMP Consent SDK safety
-keep class com.google.android.gms.ads.** { *; }
-keep class com.google.android.ump.** { *; }
-dontwarn com.google.android.gms.ads.**
-dontwarn com.google.android.ump.**
