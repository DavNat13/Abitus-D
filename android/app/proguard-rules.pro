# Project-specific R8 rules. Keep empty until a library requires one.

# Release builds drop android.util.Log calls (no logcat output in production).
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
    public static int w(...);
    public static int e(...);
}
