# ScanMaster

Premium **100% offline** document scanner for Android.

## Stack

Kotlin · Jetpack Compose · MVVM · Clean Architecture · Hilt · Room (SQLCipher) · CameraX · OpenCV · ML Kit OCR · Paging 3

## Modules

```
app/
core/ (ui, common, designsystem, navigation, database, domain, utils)
features/ (splash, onboarding, home, camera, scanner, editor, ocr, pdf, files, search, settings)
```

## Build

```bash
./gradlew assembleDebug
```

Release:

```bash
./gradlew bundleRelease
```

Configure signing in `app/build.gradle.kts` with your keystore (not committed).

## Storage

`Android/media/com.scanmaster/` — Documents, Images, PDFs, Thumbnails, Backups

## Design

See [docs/FIGMA_DESIGN_SYSTEM.md](docs/FIGMA_DESIGN_SYSTEM.md)
