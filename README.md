# VantaFrame

An independent, free Android video utility.

## Current MVP

- Select a local video using Android's document picker.
- Preview the selected video.
- Export the selected video to MP4 using AndroidX Media3 Transformer.
- Build a debug APK automatically with GitHub Actions.

## Status and limitations

This is the first MVP, not a complete feature-for-feature replacement yet. It currently performs a straightforward MP4 export; image adjustments, crop/frame tools, speed controls, metadata/quality presets, online imports, and richer export/share flows are not implemented yet. They will be added in separate tested steps.

VantaFrame focuses on ordinary editing and enhancement. It will not include features intended to disguise ownership or evade copyright detection.

## Build locally

Requires JDK 17, Android SDK 35, and Gradle 8.9:

```bash
gradle assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`

## License

Project source is independently authored. Third-party dependencies retain their respective licenses.
