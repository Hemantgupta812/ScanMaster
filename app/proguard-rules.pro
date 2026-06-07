# ScanMaster release rules
-keep class com.scanmaster.core.database.** { *; }
-keep class com.scanmaster.core.domain.** { *; }
-keepclassmembers class * {
    @androidx.room.* <methods>;
}
-keep @androidx.room.Entity class *
-dontwarn org.opencv.**
-dontwarn net.sqlcipher.**
-keep class com.google.mlkit.** { *; }
