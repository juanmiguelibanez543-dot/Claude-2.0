# Starlight

A tiny Android app I made for myself: a night sky you can draw on.

- **Tap** to place a star.
- **Drag** to leave a trail of stars joined into a constellation.
- **Undo** removes the last constellation, **Clear** wipes the sky.
- Stars twinkle, a shooting star crosses every so often, and your sky is saved when you close the app.

No libraries, just the Android platform and one custom `View` (`SkyView.java`).

## Get the app

Every push to `main` builds an APK on GitHub.

1. Open the **Actions** tab and click the latest **Build APK** run.
2. Download the **starlight-debug-apk** artifact (a zip containing `app-debug.apk`).
3. Unzip it, copy the APK to your phone, and open it. Android will ask you to allow installs from that app (your browser or file manager).

## Build it yourself

You need JDK 17, the Android SDK (platform 34) and Gradle 8.7 or newer:

```
gradle assembleDebug
```

The APK ends up in `app/build/outputs/apk/debug/`.

## Status

Written without a phone or Android SDK on hand, so it hasn't been run yet. If the build or the app misbehaves, that's the first place to look.
