# Work Time Tracker (Android)

Offline-first Android app. Sessions are stored in a local SQLite database. No account, API key, network permission, or subscription is required.

## Build APK with GitHub (no PC required)
1. On your phone, sign in to GitHub and create a **new empty repository**.
2. Download this ZIP, extract it using your phone's file manager, then upload the **contents** of the folder to the repository (not the outer ZIP). GitHub mobile web: repository → Add file → Upload files.
3. Ensure `.github/workflows/build-apk.yml` is included. If GitHub hides dot-folders during upload, use GitHub's web editor to create `.github/workflows/build-apk.yml` and paste its contents from this project.
4. Open the repository → **Actions** → **Build Android APK** → **Run workflow** (or wait for the push build).
5. Open the completed workflow run → Artifacts → `WorkTimeTracker-debug-apk` → download and extract the artifact ZIP.
6. Install `app-debug.apk` on Android. Allow “Install unknown apps” for the browser/file manager if Android asks.

## Features
- Start/end timestamped sessions; one active session at a time.
- Multiple sessions per day; no automatic lunch deduction.
- Manual add/edit/delete; validates end >= start.
- Monthly calendar indicators and selected-day sessions.
- Current-month totals, days worked, sessions, average per workday.
- History, CSV export/share, JSON backup/share and restore with duplicate detection.
- Local SQLite persistence; works offline.

## Notes / limitations
- The app uses a compact native Android interface and 24-hour time.
- Calendar/history show sessions by their start date; sessions are not split across midnight.
- Manual date/time entry uses `yyyy-MM-dd HH:mm`.
- CSV/JSON files are shared through Android's share sheet. Restore accepts this app's JSON backup format.
- This repository contains source code and a GitHub Actions build workflow. An APK is produced by GitHub after you upload it and run the workflow; no APK has been prebuilt or tested in this environment.
