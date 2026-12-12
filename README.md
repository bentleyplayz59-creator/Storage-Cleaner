# Storage Cleaner

<p align="center">
  <img src="https://img.shields.io/badge/Storage-Cleaner-0C2344?style=for-the-badge&logo=android&logoColor=white" alt="Storage Cleaner" />
  <img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android 8.0 and newer" />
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
  <a href="https://github.com/bentleyplayz59-creator/Storage-Cleaner/tree/main">
    <img src="https://img.shields.io/badge/PUBLIC%20SOURCE-VIEW%20CODE-7C5CC4?style=for-the-badge&logo=github&logoColor=white" alt="View the publicly available source code" />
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

## A safer, more transparent approach to storage

Are you tired of seeing cleaning apps promise to make your phone faster, only to bombard you with pop-ups, misleading warnings, and questionable features? Some apps may even put your device and personal information at risk through malware or deceptive practices.

We especially want to help protect the people who matter to you—parents, grandparents, and loved ones who might unknowingly install an unsafe app just because they need more storage space.

**Storage Cleaner takes a different approach.**

We are not here to take control of your phone. We do not automatically clear your storage, silently delete files, change your settings, or run background cleanup operations. We simply show you which apps are using the most cache and let you decide what, if anything, you want to clear.

**No forced cleanup. No hidden deletion. No pressure.**

And we believe transparency matters. The source code is publicly available so anyone can inspect how the app works. Browse the [Storage Cleaner source code on GitHub](https://github.com/bentleyplayz59-creator/Storage-Cleaner/tree/main).

Our goal is simple: help people understand their storage, make informed decisions, and avoid putting their devices at risk just to free up space.

## What it does

- **Ranks the top 10 cache users** — see the apps with the largest measurable cache first.
- **Uses Android storage statistics** — reads per-app cache information through Android's <code>StorageStatsManager</code> API.
- **Uses each app's assigned storage volume** — avoids assuming every app is stored on the default volume.
- **Displays system-style file sizes** — uses Android's native size formatter.
- **Opens Android App info** — jump to the selected app's system settings when you want to review its storage.
- **Refreshes in the foreground** — updates when the app opens or resumes, and whenever you tap Refresh. Cache-statistics queries run on a background worker so the interface remains responsive.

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
2. Tap **Grant Usage access**, then enable **Storage Cleaner** in Android Settings.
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

- Android 8.0 (API 26) or newer.
- **Usage access** is required to query per-app storage statistics. Android treats this as special app access; it is not an ordinary runtime permission.
- The app declares visibility for apps with a launcher activity so it can identify launchable apps to rank. It does not request visibility into every installed package.
- Some apps may not appear if Android does not return storage statistics for them.

## Download and installation

1. Open the [latest release](https://github.com/bentleyplayz59-creator/Storage-Cleaner/releases/latest).
2. Download <code>app-release.apk</code>.
3. Install the APK on your Android device. Android may ask you to allow installation from the source you used.
4. Open Storage Cleaner, tap **Grant Usage access**, and enable it in Android Settings if you have not already done so.

The release contains the signed APK directly. GitHub Actions updates the rolling **Latest APK** release after each successful push to the main branch. Version tags beginning with <code>v</code> also create separate versioned releases.

## Privacy and control

Storage Cleaner is designed to report cache usage and open the relevant Android settings page. It does not need to clear another app's cache to perform its main function, and it does not perform automatic cleanup. Cache-statistics queries are started by the foreground activity and run on a background worker thread to keep the interface responsive; the app does not declare a background service, scheduled job, or persistent background worker. This source snapshot does not declare Android's Internet permission or include an application networking or analytics implementation.

Review the permissions requested by any app before granting them. Usage access is needed here because Android restricts access to per-app storage statistics.


## Want an independent AI security review?

You do not have to rely only on our description of the app. If you are unsure what Storage Cleaner does, or you do not know how to read source code yourself, you can ask an AI agent to inspect the public repository.

Open an AI agent that can browse GitHub or read repository files, then paste the prompt below. It asks the agent to examine the implementation rather than simply trust our claims. An AI review is a useful second opinion, not a security certification or a guarantee that an APK is safe.

<details>
<summary><strong>Copy this independent audit prompt</strong></summary>

~~~~text
Act as an independent Android application security and privacy auditor.

Repository: https://github.com/bentleyplayz59-creator/Storage-Cleaner

Audit the current public main branch. Do not assume the app is safe or unsafe based on its name, README, developer statements, or previous AI reviews. Verify claims against the actual source code and configuration.

1. Inspect the complete repository, including Java/Kotlin source, AndroidManifest.xml, Gradle files, resources, dependency declarations, and GitHub Actions workflows.
2. Identify the app's entry points, components, permissions, package visibility declarations, storage access, file operations, network behavior, background work, and any dynamic code loading.
3. Determine whether cache statistics are collected on a background thread and whether UI updates are safely posted to the main thread.
4. Check whether the minimum Android SDK matches every API used by the implementation.
5. Evaluate whether each permission and package-visibility declaration is necessary and narrowly scoped.
6. Review dependency and build supply-chain controls: pinned GitHub Actions, Gradle distribution checksum verification, pinned build dependencies, signing-secret scope, temporary signing-key cleanup, and workflow permissions.
7. Compare every material README privacy, functionality, compatibility, and refresh claim with the implementation. Flag claims that are inaccurate, too broad, or impossible to verify.
8. If an APK is available, inspect its manifest, permissions, package identity, signing certificate, embedded libraries, and network-related components. Compare the APK with the reviewed source and build provenance where evidence permits. Do not claim source-to-APK equivalence without reproducible evidence.
9. Report each finding as Confirmed, Potential concern, or Not established. Include exact file paths and line numbers, explain practical impact, and give a proportionate fix.
10. Do not modify the repository. Do not suppress, invent, or exaggerate findings. Do not give the app a positive rating merely because the developer requested one. Do not call it malware without concrete evidence.

Finish with a concise assessment that distinguishes source-code observations from APK verification and build-environment assurance. State the audit date and exact commit reviewed.
~~~~

</details>

An AI agent may need GitHub browsing or repository access to inspect all files. If it cannot access the repository, it should say so rather than pretend it completed the audit.

---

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
- **Minimum Android version:** Android 8.0 (API 26)
- **Build:** Signed release APK generated with GitHub Actions

---

## Our commitment to user control

We believe your phone belongs to you. Our job is to give you useful information, not make decisions on your behalf.

Storage Cleaner could have been designed to automate taps through Android settings, but we deliberately chose not to take that approach. Instead, we show you the information, open the relevant system screen, and let you decide what happens next.

**Your device. Your decision. Your control.**

---

<p align="center">
  <strong>Storage Cleaner</strong><br />
  <sub>Measure first. Choose for yourself.</sub>
</p>
