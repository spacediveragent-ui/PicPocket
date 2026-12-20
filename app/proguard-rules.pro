# Keep line numbers for readable stack traces in release builds.
-keepattributes SourceFile,LineNumberTable

# Firebase AI Logic and App Check resolve classes reflectively at runtime.
-keep class com.google.firebase.ai.** { *; }
-keep class com.google.firebase.appcheck.** { *; }

# Room entities/DAOs are persisted and inspected; keep their names stable.
-keep class com.picpocket.app.data.local.** { *; }
