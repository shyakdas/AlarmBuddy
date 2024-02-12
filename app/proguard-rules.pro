# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile
#-keep class com.google.android.gms.ads.** { *; }
#    -dontwarn okio.**
#-keep class io.fabric.sdk.android.** { *; }
#-dontwarn io.fabric.sdk.android.**
#-dontnote com.google.android.exoplayer2.ext.ima.ImaAdsLoader
#-keepclassmembers class com.google.android.exoplayer2.ext.ima.ImaAdsLoader {
#  <init>(android.content.Context, android.net.Uri);
#}
#-keepattributes Signature
#-keepattributes *Annotation*
#-dontwarn sun.misc.**
#-keep class com.google.gson.examples.android.model.** { <fields>; }
#-keep class * implements com.google.gson.TypeAdapter
#-keep class * implements com.google.gson.TypeAdapterFactory
#-keep class * implements com.google.gson.JsonSerializer
#-keep class * implements com.google.gson.JsonDeserializer
#-keepclassmembers,allowobfuscation class * {
#  @com.google.gson.annotations.SerializedName <fields>;
#}
#-keep class * extends androidx.room.RoomDatabase
#-dontwarn androidx.room.paging.**
#-dontwarn retrofit.**
#-keep class retrofit.** { *; }
#-dontwarn sun.misc.Unsafe
#-dontwarn com.octo.android.robospice.retrofit.RetrofitJackson**
#-dontwarn retrofit.appengine.UrlFetchClient
#-keepattributes Signature
#-keepattributes Exceptions
#-keepclasseswithmembers class * {
#    @retrofit.http.* <methods>;
#}
#-keep class com.google.gson.** { *; }
#-keep class com.google.inject.** { *; }
#-keep class org.apache.http.** { *; }
#-keep class org.apache.james.mime4j.** { *; }
#-keep class javax.inject.** { *; }
#-keep class retrofit.** { *; }
#-dontwarn org.apache.http.**
#-dontwarn android.net.http.AndroidHttpClient
#-dontwarn retrofit.**
#
#-dontwarn sun.misc.**
#
#-keepclassmembers class rx.internal.util.unsafe.*ArrayQueue*Field* {
#   long producerIndex;
#   long consumerIndex;
#}
#
#-keepclassmembers class rx.internal.util.unsafe.BaseLinkedQueueProducerNodeRef {
#   long producerNode;
#   long consumerNode;
#}
#
## ALSO REMEMBER KEEPING YOUR MODEL CLASSES
#-keep class com.your.package.model.** { *; }
### Android architecture components: Lifecycle
## LifecycleObserver's empty constructor is considered to be unused by proguard
#-keepclassmembers class * implements android.arch.lifecycle.LifecycleObserver {
#    <init>(...);
#}
## ViewModel's empty constructor is considered to be unused by proguard
#-keepclassmembers class * extends android.arch.lifecycle.ViewModel {
#    <init>(...);
#}
## keep Lifecycle State and Event enums values
#-keepclassmembers class android.arch.lifecycle.Lifecycle$State { *; }
#-keepclassmembers class android.arch.lifecycle.Lifecycle$Event { *; }
## keep methods annotated with @OnLifecycleEvent even if they seem to be unused
## (Mostly for LiveData.LifecycleBoundObserver.onStateChange(), but who knows)
#-keepclassmembers class * {
#    @android.arch.lifecycle.OnLifecycleEvent *;
#}
#
#-keepclassmembers class * implements android.arch.lifecycle.LifecycleObserver {
#    <init>(...);
#}
#
#-keep class * implements android.arch.lifecycle.LifecycleObserver {
#    <init>(...);
#}
#-keepclassmembers class android.arch.** { *; }
#-keep class android.arch.** { *; }
#-dontwarn android.arch.**
#-keep class * implements android.arch.lifecycle.GeneratedAdapter {<init>(...);}
#-keep public class * implements com.bumptech.glide.module.GlideModule
#-keep class * extends com.bumptech.glide.module.AppGlideModule {
# <init>(...);
#}
#-keep public enum com.bumptech.glide.load.ImageHeaderParser$** {
#  **[] $VALUES;
#  public *;
#}
#-keep public class * extends android.support.v7.widget.RecyclerView$LayoutManager {
#    public <init>(android.content.Context, android.util.AttributeSet, int, int);
#    public <init>();
#}
#-keep class android.support.v7.widget.RoundRectDrawable { *; }
#
#-useuniqueclassmembernames
#-allowaccessmodification
#
#-dontusemixedcaseclassnames
#-dontskipnonpubliclibraryclasses
#-verbose
#-dontoptimize
#-dontpreverify
#
#-keepattributes *Annotation*
#-keep public class com.google.vending.licensing.ILicensingService
#-keep public class com.android.vending.licensing.ILicensingService
#
#-keepclasseswithmembernames class * {
#    native <methods>;
#}
#
#-keepclassmembers public class * extends android.view.View {
#   void set*(***);
#   *** get*();
#}
#
#-keepclassmembers class * extends android.app.Activity {
#   public void *(android.view.View);
#}
#
#-keepclassmembers enum * {
#    public static **[] values();
#    public static ** valueOf(java.lang.String);
#}
#
#-keepclassmembers class **.R$* {
#    public static <fields>;
#}
#-dontwarn android.support.**
#
#-keep class ** implements android.os.Parcelable {
#  public static final android.os.Parcelable$Creator *;
#}
#
#-keepclassmembernames class **.model.pojo.** {
#    <fields>;
#}
#
#-dontwarn rx.internal.util.unsafe.**
##-keepnames class rx.*
#
## Keep GSON stuff
#-keep class sun.misc.Unsafe { *; }
#-keep class sun.misc.Unsafe.** { *; }
#-keep class com.google.gson.** { *; }
#
## Keep these for GSON and Jackson
#-keepattributes Signature
#-keepattributes *Annotation*
#-keepattributes EnclosingMethod
#
#-keep class android.support.multidex.MultiDexApplication {
#    <init>();
#    void attachBaseContext(android.content.Context);
#}
#
#-keep public class * extends android.app.backup.BackupAgent {
#    <init>();
#}