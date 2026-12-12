# Storage Cleaner

An Android helper that ranks apps by their measured cache usage and shows only the 10 largest cache users.

## What it does

- Requests Android Usage access so it can read per-app storage statistics.
- Measures cache bytes using Android's StorageStatsManager API and each app's assigned storage volume (rather than assuming every app is on the default volume).
- Uses Android's native file-size formatter for system-style units and rounding. The cache figure comes directly from `StorageStats.getCacheBytes()`; external cache is already included when Android accounts for it, so it is not added a second time.
- Android controls when its storage-statistics snapshot is refreshed, so a third-party app cannot force Settings and its own reading to update at precisely the same instant.
- Sorts apps from highest cache usage to lowest and displays only the top 10 apps with measurable cache.
- Opens the selected app's Android App info screen so you can clear its cache manually.
- Provides a refresh action to update the ranking.

## Required Android access

On Android 8.0 and newer, enable **Usage access** for Storage Cleaner when prompted by the app. Android protects per-app storage statistics, so cache rankings are unavailable until this special access is granted.

Apps for which Android does not return storage statistics are skipped. The list is not a complete installed-app directory; it is a top-cache ranking.

## Important Android limitation

Android does not allow ordinary apps to silently clear another app's cache. Storage Cleaner only measures cache usage and opens Android's App info page. Choose Storage, then Clear cache. Do not choose Clear data unless you intend to reset that app.

## Build and signing

GitHub Actions builds a signed release APK. The signing keystore and passwords are stored as GitHub Actions repository secrets and are not committed to this repository.
