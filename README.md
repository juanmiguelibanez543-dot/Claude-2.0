# Starlight

A tiny Android app I made for myself: a night sky you can draw on.

- **Tap** to place a star.
- **Drag** to leave a trail of stars joined into a constellation.
- **Undo** removes the last constellation, **Clear** wipes the sky.
- Stars twinkle, a shooting star crosses every so often, and your sky is saved when you close the app.

No libraries, just the Android platform and one custom `View` (`SkyView.java`).

## Get the app

Download the latest APK from the **Releases** page (on the right side of the repo page), copy it to your phone, and open it. Android will ask you to allow installs from that app (your browser or file manager).

Every push to `main` also builds an APK on GitHub: open the **Actions** tab, click the latest **Build APK** run, and download the `starlight-debug-apk` artifact.

To publish a new release, create a release on GitHub with a new tag like `v1.1` (or push the tag). GitHub builds the APK and attaches it automatically.

## Build it yourself

You need JDK 17, the Android SDK (platform 34) and Gradle 8.7 or newer:

```
gradle assembleDebug
```

The APK ends up in `app/build/outputs/apk/debug/`.

## Status

Builds successfully on GitHub Actions. Not tested on a phone yet, so if the app misbehaves once installed, that's the first place to look.
