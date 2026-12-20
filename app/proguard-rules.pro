# Project-specific ProGuard / R8 rules for Arnab Earn

# Preserve @Keep annotated classes and Firestore data models
-keep @androidx.annotation.Keep class * { *; }
-keep class com.example.data.** { *; }

# Preserve Firestore PropertyName / DocumentId / ServerTimestamp annotations
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Firebase / Play Services / Credential Manager safety rules
-keepclassmembers class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }

# Hide source file paths in release stack traces while keeping line numbers
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
