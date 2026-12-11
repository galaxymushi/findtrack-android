# FindTrack — Android App

**Find your devices. Stay connected.**

FindTrack is a Bluetooth Low Energy (BLE) device-finding app built to the approved
design mockups (green/white identity, bottom navigation: Home · Devices · Map · History).
It scans for nearby Bluetooth devices, estimates their distance from signal strength,
tracks them live with a persistent notification, and remembers where they were last seen —
fully offline. A short welcome flow lets people create an account (Clerk sign-in, Convex
cloud sync), or skip it and use the app on-device only. The only other server use is the
Google Maps tile layer (API key) and the GitHub Releases update check.

---

## Download the app

Scan this QR code with a phone camera, or open the direct link. The download starts at once.

<p align="center">
  <img src="findtrack-download-qr.png" alt="QR code that opens the FindTrack APK download" width="260">
</p>

**Direct APK link:** <https://github.com/galaxymushi/findtrack-android/releases/latest/download/app-release.apk>

After the download, open the file on the phone. Android asks you to allow installs from this source.

---

## 1. Deliverables in this folder

| Item | Location |
|---|---|
| **Debug APK (install now)** | `app/build/outputs/apk/debug/app-debug.apk` |
| **Release APK (signed, R8)** | `app/build/outputs/apk/release/app-release.apk` |
| Complete source code | `app/src/main/java/com/findtrack/app/…` |
| Unit tests | `app/src/test/java/com/findtrack/app/…` |
| Signing key | outside the repo, path in `local.properties` (see §6) |

---

## 2. Installation guide

### Option A — install on a phone (USB)
1. Enable **Developer options** → **USB debugging** on the phone.
2. Connect the phone and accept the debugging prompt.
3. Install:
   ```
   adb install -r app\build\outputs\apk\debug\app-debug.apk
   ```
4. Launch **FindTrack** from the app drawer.

### Option B — install without a computer
1. Copy `app-debug.apk` to the phone (cloud drive, cable, Bluetooth…).
2. Open it with the file manager and allow **"Install from this source"** when asked.
3. If Play Protect shows a warning, choose **"Install anyway"** — debug builds are
   not Play-verified. (Use the release APK + your own Play signing for distribution.)

### Option C — emulator
```
adb install -r app\build\outputs\apk\debug\app-debug.apk
adb shell am start -n com.findtrack.app/com.findtrack.app.MainActivity
```

### First launch
A welcome flow introduces the app, then asks for an account, then for permissions
(replayable from **Settings → Show welcome screen again**).

**1. Welcome** — what FindTrack does, with the promise that scanning stays on the phone.

**2. Account (optional)** — email + password sign-up with an emailed 6-digit code, or
sign in to an existing account. The step requires ticking **age 16+**, **Terms** and
**Privacy** (both open in a dialog). With no Clerk key in the build, the step shows
**Continue without an account** and the app runs fully offline.

**3. Access** — explains each permission before the system dialog appears.

FindTrack then asks for the permissions it needs and explains why:
- **Bluetooth (Scan/Connect)** — to discover nearby devices (Android 12+)
- **Location** — to remember *where* your devices were last seen (History)
- **Notifications** — to show the ongoing tracking notification (Android 13+)

Bluetooth scanning never derives your location (declared `neverForLocation`);
places in History come from the phone's own GPS.

### Update notifications
After onboarding, FindTrack quietly checks the public GitHub Releases page
(`galaxymushi/findtrack-android`) on launch. When a newer version exists it posts
one notification and shows a green **Update available** card on Home. Tapping
**Download** (in the app or in the notification) downloads the APK through
Android's DownloadManager with **live progress** in the card; when it finishes,
an **Install** button (and a **tap to install** notification) opens the system
installer. If the system downloader stalls or fails, the card offers **Retry**
and **Open in browser** instead of hanging. The same check is available any time
from **Settings → Check for updates**. It is best-effort: offline or blocked
notifications never affect scanning, tracking or history, and each version is
announced at most once.

---

## 3. Implemented features

### Screens (all from the approved design)
- **Welcome** — animated onboarding: radar sweep, marker explainer (blue dot vs
  green pin) and privacy/offline pages; persisted so it shows once.
- **Home** — brand header, live "Scanning for devices…" card with nearby count,
  nearby/found/saved stat tiles, stylized map with a **legend** (blue = you,
  green = Bluetooth device), zoom +/− and recenter controls, featured-device
  quick card with signal bars → device detail.
- **Devices** — search by name/address, sort by **strongest signal / most recent
  / name**, filter chips **All / Nearby / Saved** with live counts, refresh
  action with rotating icon, rows with icon, name, Nearby/Far badge, 4-bar
  signal meter, RSSI, age and estimated distance, one-tap bookmark, empty
  states per filter and for empty search results.
- **Device detail** — name + Nearby badge + "Last seen … • RSSI: …", map with the
  device pin and a "Last known location" card, **signal chart** of this session's
  readings, save/unsave (bookmark), primary **Start Tracking** button.
- **Tracking** — animated radar, live status copy ("Signal getting stronger /
  weakening / steady / lost"), signal meter, RSSI with strength tag,
  approximate distance, last-seen time, proximity beeps + vibration (mutable),
  **Stop Tracking**.
- **Finder Map** — full map with callout ("Last seen 2 min ago"), legend,
  device summary card and "Last seen location" from History.
- **History** — chronological device sightings with place, time and RSSI pill,
  tap → device detail, clear-history with confirmation, info card.
- **Settings** — **Account** (email, cloud sync state, sign out, **delete account**), permission status + fix buttons, Bluetooth state, **scan speed**
  (Fast / Balanced / Battery saver), **Demo mode** switch, proximity sound switch,
  replay welcome, **check for updates**, **export history (CSV)**, clear history,
  about.

### Real functionality (not placeholders)
- **BLE scanning** — reference-counted scan loop shared by UI and service;
  configurable duty cycle (**Fast** 6 s/1 s, **Balanced** 5 s/2 s, **Battery
  saver** 3 s/6 s) with matching `ScanSettings` mode; periodic restart for flaky
  stacks; exponentially smoothed RSSI; Bluetooth on/off hot-plug via broadcast
  receiver.
- **Distance estimation** — log-distance path-loss model (TxPower −59 dBm @ 1 m,
  exponent 2.2), clamped 0.3–99 m; drives Nearby/Far classification (≤ 30 m).
- **Live tracking service** — foreground service (`connectedDevice` type) keeps
  tracking in the background with a persistent notification showing live distance,
  Stop action, and **saves the last known location + notifies when the device
  goes out of range** (15 s silence).
- **Proximity feedback** — beep rate + vibration improve as you get closer.
- **Persistent storage (offline-first)** — Room database: saved devices and
  location history (10-minute coalescing per device); DataStore for settings.
  **Scanning, history and GPS work in airplane mode;** the only network uses are
  downloading Google Maps tiles (when an API key is configured) and the optional
  GitHub update check.
- **In-app updates** — checks `releases/latest` on the public repo, posts a
  one-per-version notification plus a Home card, downloads the APK with
  DownloadManager, and turns download completion into a **tap to install**
  notification. Falls back to the release page if a release has no APK asset.
- **Real GPS capture** — FusedLocationProvider with framework `LocationManager`
  fallback, offline reverse-geocoding against a bundled Tanzania gazetteer.
- **Custom names** — saved devices can be renamed (Room `saved_devices.customName`,
  schema v2 with a non-destructive `1→2` migration); the alias is used in lists,
  the detail screen, history sighting names and tracking notifications.
- **Directions** — the device detail map opens turn-by-turn navigation in any
  installed maps app (`geo:` intent) or Google Maps in a browser.
- **CSV export** — History can be shared as an RFC-4180 CSV via FileProvider
  (cache-only, read permission granted to the chosen app).
- **Demo mode** — a clearly-labeled simulator emitting the design's five sample
  devices (drifting RSSI) so every screen can be reviewed on any hardware,
  including the emulator. Off by default; labeled on Home whenever active.
- **Robust states** — loading (scanning), Bluetooth off, permission needed,
  empty list/history/map, scan failure, location unavailable, invalid RSSI.
- **Clear map semantics** — this phone is always the pulsing **blue dot**; BLE
  devices are **green pins** with an anchor dot colored by live signal
  (green/amber/red). A legend is shown on both maps.
- **Localized UI** — notification and app-level strings, welcome flow and time
  formatting switch to **Kiswahili** when the phone language is Swahili.
- **Accounts (optional)** — **Clerk** for sign-up, email-code verification and sign-in;
  **Convex** for cloud sync of the profile row and the saved device list. Every cloud
  call is best effort and wrapped, so an offline phone keeps every feature. No key set
  means no cloud code runs at all.
- **Security/privacy** — data stays on device; cloud backup is disabled
  (`allowBackup="false"`); `neverForLocation` BLE flag; no secrets in the APK.

---

## 4. Technology stack

| Layer | Choice |
|---|---|
| Language | Kotlin 2.4.21 |
| UI | Jetpack Compose (BOM 2024.09.03), Material 3, **Inter** typeface (bundled) |
| Maps | **Google Maps SDK for Android** (real tiles when API key configured) + offline stylized vector map fallback |
| Location | **FusedLocationProvider** (Google Play services) with LocationManager fallback |
| Navigation | Navigation-Compose 2.8.1 |
| Async | Kotlin coroutines + Flow |
| Storage | Room 2.8.5 (KSP), DataStore Preferences |
| Accounts | Clerk Android SDK 1.5.1 (email + password, email code) |
| Cloud | Convex Mobile 0.9.0 + clerk-convex-kotlin 0.16.0 |
| Bluetooth | Android BLE APIs (`BluetoothLeScanner`) |
| Background | Foreground `Service`, type `connectedDevice` |
| Build | Gradle 8.14.3, AGP 8.12.0, KSP 2.3.15, JDK 17 target |

**Compatibility:** minSdk 26 (Android 8.0) → targetSdk 35 (Android 15), compileSdk 36
(needed by the Clerk SDK).
Version 1.5.6. Phone, foldable and tablet layouts are responsive; the light design identity is kept in both system themes.

### Maps
Every phone shows **real street maps** out of the box. The app uses
**OpenStreetMap** tiles by default — no API key, no account, no billing. Tiles are
cached on disk, so places you opened once still draw when the phone is offline.
When the phone has no network at all, an offline map drawing is used.

### Google Maps setup (optional)
If you prefer Google Maps, add an API key and the app uses Google tiles instead.
1. Open [Google Cloud Console](https://console.cloud.google.com/) → create a project.
2. **APIs & Services → Library** → enable **"Maps SDK for Android"**.
3. **APIs & Services → Credentials → Create credentials → API key**.
   (Google gives free monthly credit for Maps; billing account required.)
4. Restrict the key: *Application restrictions* → Android apps → package
   `com.findtrack.app` (SHA-1 of your signing cert optional for debug).
5. Paste into `android/local.properties`:
   ```properties
   maps.api.key=AIzaSy...your-key...
   ```
6. Rebuild: `gradlew assembleDebug`. The key is injected via manifest placeholder
   and BuildConfig — it never appears in source code.

---

### Accounts setup (Clerk + Convex, optional)
The build has no keys by default, so the app runs offline and the account step can be
skipped. To turn accounts on:

1. Create a Clerk application at <https://dashboard.clerk.com>. Enable
   **Email + Password** and **Email verification code**.
2. Copy the **Publishable key** (`pk_test_…` or `pk_live_…`) into
   `android/local.properties` (or the repo root `local.properties` if you build from there):
   ```properties
   clerk.publishable.key=pk_test_...
   ```
3. Create a Convex project and deploy the backend in `convex/`:
   ```
   npx convex dev
   npx convex env set CLERK_JWT_ISSUER_DOMAIN https://your-app.clerk.accounts.dev
   ```
4. Add the deployment URL to the same `local.properties`:
   ```properties
   convex.deployment.url=https://your-deployment.convex.cloud
   ```
5. Rebuild. Settings → Account shows the signed-in email and **Synced** when the
   cloud calls succeed.

Both values reach the app through `BuildConfig`, so they never sit in source code.
`local.properties` is git-ignored.

### Delete an account
The signed-in user deletes the account in **Settings → Delete account**.
The app removes the Convex rows first, then deletes the Clerk account, then shows
the welcome flow again. Devices, places and settings on the phone stay.
Google Play asks for an in-app path like this. Keep a web page too, for people
who cannot open the app. The page must say how to ask for deletion.

---

## 5. Building from source

```
cd android
gradlew assembleDebug       # debug APK
gradlew testDebugUnitTest   # unit tests
gradlew assembleRelease     # signed release APK (for GitHub downloads)
gradlew bundlePlay          # signed AAB for Google Play (no self-update)
```
No backend setup is required — FindTrack stores everything on-device. Maps work
with no credential (OpenStreetMap); a Google Maps API key (§4) is optional, and so
are the Clerk/Convex account keys (§4).

---

## 6. Signing

- **Debug APK** is signed with the auto-generated Android debug keystore —
  ideal for installation and testing (deliverable for this phase).
- **Release APK and Play AAB** are signed with your own upload key. The key
  lives **outside** this repository (default: `~/.findtrack-upload/upload-keystore.jks`).
  Its path and passwords are read from `local.properties`:
  ```
  upload.keystore.path=C:/Users/you/.findtrack-upload/upload-keystore.jks
  upload.keystore.password=...
  upload.keystore.alias=findtrack
  upload.keystore.keyPassword=...
  ```
- If those lines are missing, Gradle falls back to the debug key, and Google
  Play rejects the upload.
- **Back up the keystore and its passwords.** Without them you cannot update the
  app on Google Play.
- **Updates install over the old version only with the same signing key.** The
  upload key replaced the old debug key in 1.5.4, so users who installed an
  older APK must uninstall it once before installing 1.5.4.
- **Two build types:** `release` is for GitHub and keeps the in-app APK updater.
  `play` is for Google Play and has no self-updater, and no
  `REQUEST_INSTALL_PACKAGES` permission, because Play updates the app.

---

## 7. Publishing a new version (so users get the notification)

1. Bump `versionCode` **and** `versionName` in `app/build.gradle.kts`
   (`versionCode` must increase or Android refuses the update).
2. Build the release APK: `gradlew assembleRelease`.
3. On GitHub, create a **Release** with tag `v<versionName>` (for example
   `v1.3.0`) and upload the APK as an asset (any `*.apk` name works).
4. Mark it as the latest release. Installed apps then find it via
   `releases/latest` on their next launch or Settings check and offer the
   download.

No app-store account or backend is involved — the GitHub release is the update
channel.

---

## 8. Testing performed

- Unit tests: distance model, signal levels, device classification, time/place
  formatting, bearing stability, version comparison, CSV escaping/naming —
  `gradlew testDebugUnitTest` (28 tests).
- Build verification: `assembleDebug`, `assembleRelease`, `bundlePlay` and the unit
  tests pass on 1.5.6.
- Account flow was checked only in the no-key build (the account step offers
  **Continue without an account**). Real sign-in and cloud sync need Clerk and Convex
  keys from §4, which this build does not have.
- On-device verification: installed and exercised on a running Android 34
  emulator (Pixel 6), including permission flow, all seven screens, demo mode,
  tracking session start/stop and history persistence (screenshots captured).

### Repeat the check on an emulator
Use these steps after a change that touches the welcome flow or Settings:

1. Start the emulator:
   ```
   emulator -avd emo_test -no-window -no-audio -no-boot-anim -no-snapshot-save
   ```
2. Keep the screen awake and clear apps that cover it:
   ```
   adb shell svc power stayon true
   adb shell input keyevent 224
   ```
3. Install and open the app:
   ```
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   adb shell am start -n com.findtrack.app/com.findtrack.app.MainActivity
   ```
4. Tap **Continue without an account**. The **Access** step must appear.
   Continue must not jump to Home.
5. Read the text on Welcome, Account and Access. Check that no word is cut.
6. Make a screenshot with a small screen size, so the file stays readable:
   ```
   adb shell wm size 540x1200
   adb exec-out screencap -p > shot.png
   adb shell wm size reset
   ```
7. Clear the app data to see the flow again:
   ```
   adb shell pm clear com.findtrack.app
   ```

## 9. Known limitations

- **Bearings on estimated pins are illustrative.** BLE gives distance, not direction;
  when a device has no stored GPS fix, its pin is placed at the correct *distance*
  radius around you at a stable pseudo-random bearing. Once a device has been seen
  while tracking, its **real last-known GPS coordinates** are stored and used on the
  Google Map.
- **Distance is an RSSI estimate** — obstructions/multipath make it approximate
  (±30-50 %), the same as every BLE finder.
- **BLE device names** depend on what devices advertise; unnamed advertisers
  appear as "Unknown device" (common for beacons/tags).
- **No crowd-finding network** (like Apple/Tile) — FindTrack finds devices that
  are in Bluetooth range of *this phone*.
- **Location labels** use a small bundled gazetteer; outside its coverage the
  History shows "Captured location" (coordinates are still stored).
- **Google Maps needs an API key** (§4); without it the app falls back to the
  built-in offline map. The map tile layer needs internet; everything else works
  offline.
- The design is light-identity only; the app keeps that identity in dark mode.
