# Storage Cleaner

<p align="center">
  <img src="https://img.shields.io/badge/Storage-Cleaner-0C2344?style=for-the-badge&logo=android&logoColor=white" alt="Storage Cleaner" />
  <img src="https://img.shields.io/badge/Android-6.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android 6.0 and newer" />
  <img src="https://img.shields.io/badge/Cleanup-Manual%20Only-168C83?style=for-the-badge" alt="Manual cleanup only" />
</p>

<p align="center">
  <a href="https://github.com/bentleyplayz59-creator/Storage-Cleaner/releases/latest">
    <img src="https://img.shields.io/badge/⬇%20DOWNLOAD%20APK-LATEST%20RELEASE-176B59?style=for-the-badge" alt="Download the latest APK" />
  </a>
  &nbsp;
  <a href="https://github.com/bentleyplayz59-creator/Storage-Cleaner/actions/workflows/android.yml">
    <img src="https://img.shields.io/badge/BUILD-GITHUB%20ACTIONS-355F83?style=for-the-badge&logo=githubactions&logoColor=white" alt="GitHub Actions build workflow" />
  </a>
  &nbsp;
  <a href="https://github.com/bentleyplayz59-creator/Storage-Cleaner/issues">
    <img src="https://img.shields.io/badge/REPORT-AN%20ISSUE-6B7280?style=for-the-badge" alt="Report an issue" />
  </a>
</p>

<p align="center">
  <strong>See which apps are using the most cache. Decide what to clear. Stay in control.</strong>
</p>

---

## A cleaner approach to storage

Are you tired of seeing cleaning apps make big promises, flood the screen with pop-ups, or pressure people into tapping a one-button “fix everything” tool?

**Storage Cleaner takes a different approach.**

It does not pretend to be a magic phone optimizer. It does not automatically clean your device, silently remove files, or make storage changes for you. It checks which apps are using the most cache, sorts the results, and gives you a direct way to open Android's App info screen.

**We show you the information. You decide what happens next.**

This straightforward approach can also make storage easier to understand for parents, grandparents, and anyone who wants a simple view of which apps are building up temporary files—without handing control to an automated cleaner.

## What it does

- **Ranks the top 10 cache users** — see the apps with the largest measurable cache first.
- **Uses Android storage statistics** — reads per-app cache information through Android's <code>StorageStatsManager</code> API.
- **Uses each app's assigned storage volume** — avoids assuming every app is stored on the default volume.
- **Displays system-style file sizes** — uses Android's native size formatter.
- **Opens Android App info** — jump to the selected app's system settings when you want to review its storage.
- **Refreshes on demand** — update the ranking when you want another reading.

## What it deliberately does not do

| Storage Cleaner does | Storage Cleaner does not |
| --- | --- |
| Measure and rank app cache | Automatically clear cache |
| Show the highest cache users | Delete photos, videos, or documents |
| Open Android App info | Clear app data or reset accounts |
| Let you choose what to do | Run background cleanup tasks |
| Keep cleanup under your control | Claim to magically speed up your phone |

**No automated cleanup. No silent deletion. You remain in control.**

## How to use it

1. Install and open Storage Cleaner.
2. When prompted, enable **Usage access** for Storage Cleaner in Android Settings.
3. Return to the app. It will measure available per-app cache statistics.
4. Review the list, which is sorted from the largest cache reading to the smallest.
5. Tap **Open** beside an app to visit its Android App info screen.
6. If you choose to clear something, use Android's **Clear cache** option yourself.
7. Return to Storage Cleaner and refresh the ranking.

> **Important:** Choose **Clear cache**, not **Clear data**, when your goal is only to remove temporary files. Clearing app data can reset the app, sign you out, or remove locally stored information such as drafts.

## Understanding the numbers

Storage Cleaner reads cache bytes reported by Android's public storage-statistics API. It uses the app's assigned storage volume where available and Android's own file-size formatter for display.

Android controls when its storage-statistics snapshot is refreshed. As a result, a reading can briefly differ from the figure shown in the phone manufacturer's Settings app if the two screens are using snapshots from different moments. Storage Cleaner does not invent or adjust values to force a match.

Apps for which Android does not provide readable statistics are skipped. The list is a ranking of the **10 largest measurable cache users**, not a directory of every installed app.

## Requirements and permissions

- Android 6.0 (API 23) or newer.
- **Usage access** is required to query per-app storage statistics. Android treats this as special app access; it is not an ordinary runtime permission.
- The app uses package visibility to identify launchable apps that can be ranked.
- Some apps may not appear if Android does not return storage statistics for them.

## Download and installation

1. Open the [latest release](https://github.com/bentleyplayz59-creator/Storage-Cleaner/releases/latest).
2. Download <code>app-release.apk</code>.
3. Install the APK on your Android device. Android may ask you to allow installation from the source you used.
4. Open Storage Cleaner and grant Usage access when prompted.

The release contains the signed APK directly. GitHub Actions updates the rolling **Latest APK** release after each successful push to the main branch. Version tags beginning with <code>v</code> also create separate versioned releases.

## Privacy and control

Storage Cleaner is designed to report cache usage and open the relevant Android settings page. It does not need to clear another app's cache to perform its main function, and it does not perform automatic cleanup.

Review the permissions requested by any app before granting them. Usage access is needed here because Android restricts access to per-app storage statistics.

## Issues and feedback

Found a bug, an incorrect reading, or an app that should have appeared in the ranking? Open an [issue](https://github.com/bentleyplayz59-creator/Storage-Cleaner/issues) and include:

- Your Android version and device manufacturer.
- The app whose cache reading looks incorrect.
- The value shown by Storage Cleaner and the value shown by Android Settings.
- Whether you refreshed both readings around the same time.

Please do not post passwords, account details, or other private information in an issue.

## Project details

- **Application:** Storage Cleaner
- **Package:** <code>com.bentleyplayz.storagecleaner</code>
- **Current app version:** <code>1.0.0</code>
- **Minimum Android version:** Android 6.0 (API 23)
- **Build:** Signed release APK generated with GitHub Actions

---

<p align="center">
  <strong>Storage Cleaner</strong><br />
  <sub>Measure first. Choose for yourself.</sub>
</p>
