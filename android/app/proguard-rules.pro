# Retrofit & Gson rules
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}
-keep class id.kostkus.app.data.model.** { *; }
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken

# Compile-only annotations referenced by Tink / OkHttp
-dontwarn com.google.errorprone.annotations.**
-dontwarn okhttp3.**
-dontwarn okio.**
