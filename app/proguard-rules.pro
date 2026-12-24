# ProGuard / R8 rules for Google Play Release builds

# Preserve line numbers for Play Console crash deobfuscation
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Keep app Activities and BroadcastReceivers
-keep class com.example.quranapp.MainActivity { *; }
-keep class com.example.quranapp.ReaderActivity { *; }
-keep class com.example.quranapp.ReminderReceiver { *; }
-keep class com.example.quranapp.BootReceiver { *; }

# Keep data models used with SharedPreferences/JSON
-keep class com.example.quranapp.QuranBookmark { *; }
-keep class com.example.quranapp.QuranReminder { *; }
-keep class com.example.quranapp.ParaInfo { *; }
-keep enum com.example.quranapp.ReadingColorMode { *; }
-keep enum com.example.quranapp.BookmarkType { *; }
