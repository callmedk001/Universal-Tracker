# Universal Tracker R8 / ProGuard Release Keep Rules

# Keep kotlinx.serialization DTOs and generated serializers (Backup JSON / .utbak)
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep @kotlinx.serialization.Serializable class com.universaltracker.** { *; }
-keepclassmembers @kotlinx.serialization.Serializable class com.universaltracker.** {
    *;
}

# Keep Room database entities & generated implementations
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class com.universaltracker.** { *; }
-dontwarn androidx.room.paging.**

# Keep Hilt / Dagger generated classes
-dontwarn dagger.hilt.**
-dontwarn javax.inject.**

# Keep Tink / AndroidX Security Crypto classes if used
-dontwarn com.google.errorprone.annotations.**
-dontwarn javax.annotation.**

# Keep WorkManager workers invoked by reflection
-keep class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}

# Keep BroadcastReceivers
-keep class com.universaltracker.core.database.notifications.ReminderReceiver { *; }
