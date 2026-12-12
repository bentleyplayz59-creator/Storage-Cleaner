# Storage Cleaner

A lightweight Android helper for finding installed apps and opening their Android App info screens so you can clear cache manually.

## What it does

- Lists installed apps and supports searching by app name and package.
- Opens the selected app's Android App info screen.
- Provides a shortcut to Android storage settings.
- Explains the difference between Clear cache and Clear data.

## Important Android limitation

Android does not provide ordinary apps with unrestricted permission to clear another app's cache. This app does not claim to clean caches itself. You review the system screen and choose Clear cache manually. Do not choose Clear data unless you intend to reset that app.

The installed-app list uses QUERY_ALL_PACKAGES because its core purpose is to show installed apps. This build is intended for sideloaded APK distribution; Google Play has additional restrictions for this permission.

## Build

GitHub Actions builds a signed release APK on every push to main and on manual workflow dispatch. Version tags beginning with v also publish a GitHub Release.

The signing keystore and passwords are stored as GitHub Actions repository secrets. They are not committed to this repository.

## Download

Open the repository's Actions tab, select the latest successful Android APK run, and download the Storage-Cleaner-APK artifact.
