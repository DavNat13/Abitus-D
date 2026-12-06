# Project-specific R8 rules.

# Release builds drop android.util.Log calls (no logcat output in production).
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
    public static int w(...);
    public static int e(...);
}

# Retrofit with R8 full mode (Phase 10): keep the generic signatures of the service methods,
# including suspend functions, or Retrofit cannot pick a converter ("Unable to create converter
# for class java.lang.Object"). Rules from the Retrofit documentation for R8 full mode.
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations, AnnotationDefault
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation
-if interface * { @retrofit2.http.* <methods>; }
-keep,allowobfuscation interface <1>

# Network DTOs (Phase 10): R8 removed AcceptedDto because the app never reads its fields, and
# Retrofit then saw the return type as Object. Every class Retrofit reads or writes stays.
-keep class com.abitusd.app.core.network.dto.** { *; }
