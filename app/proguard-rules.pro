# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in the Android SDK tools.

# Keep AdMob classes
-keep class com.google.android.gms.ads.** { *; }
-keep class com.google.ads.** { *; }

# Keep custom views
-keep class com.mashaface.game.MashaFaceView { *; }
-keep class com.mashaface.game.MakeupCanvasView { *; }
