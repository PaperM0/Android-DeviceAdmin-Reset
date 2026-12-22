# Keep manifest entry points stable; internal members/classes are obfuscated.
-keepnames class com.example.deviceadminreset.MainActivity
-keepnames class com.example.deviceadminreset.AdminReceiver

-allowaccessmodification
-repackageclasses 'x'
-renamesourcefileattribute Source
-keepattributes !SourceFile,!LineNumberTable

-assumenosideeffects class android.util.Log {
    public static *** v(...);
    public static *** d(...);
    public static *** i(...);
    public static *** w(...);
    public static *** e(...);
}
