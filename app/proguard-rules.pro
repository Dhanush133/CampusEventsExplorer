# Add project specific ProGuard rules here.

# Keep data model classes for Gson parsing
-keep class com.campusevents.explorer.model.** { *; }

# Keep Room entities and DAOs
-keep class com.campusevents.explorer.data.database.** { *; }

# Gson
-keepattributes Signature
-keepattributes *Annotation*
-dontwarn sun.misc.**
-keep class com.google.gson.** { *; }
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer
