# 📍 FindTrack — Find it before you lose it

**Lost your keys? Headphones? Bag? Phone ringing somewhere in the house?**

Open FindTrack. It finds Bluetooth things near you.
It shows how far they are.
It beeps faster as you get closer.
Like a metal detector — for your stuff.

> **No account. No cloud. No tracking you.**
> Your devices, places and history stay on **your phone only**.

---

<p align="center">
  <img src="findtrack-download-qr.png" alt="QR code to download FindTrack" width="220">
</p>

<p align="center"><b>Scan to download</b> &nbsp;·&nbsp; or tap below</p>

<p align="center">
  <a href="https://github.com/galaxymushi/findtrack-android/releases/latest/download/app-release.apk"><b>⬇️ Download FindTrack 1.5.7 — free</b></a>
</p>

Open the file after download. Android will ask you to allow installs from this source. Tap **Install**.

Need Android 8.0 or newer. English + Kiswahili.

---

## ✨ What it does

|  |  |
|---|---|
| 🔍 **Find nearby devices** | Scans Bluetooth around you. Headphones, watches, speakers, tags, beacons — see what is near, now. |
| 📏 **See the distance** | Signal strength becomes a distance estimate. Strong = close. Weak = far. |
| 🎵 **Hear you getting closer** | Start Tracking. Beeps and vibration speed up as you walk toward it. Slow down when it is far. |
| 🗺️ **See it on a map** | You are the blue dot. Your device is a green pin. One tap for directions. |
| 🕘 **Remember where you last saw it** | History saves the place and time. Left your bag at the office? Check History. |
| 🔔 **Alert when it is left behind** | Tracking runs in the background. If the device goes out of range, FindTrack saves the spot and alerts you. |
| 🔖 **Save and rename** | Save “My headphones”, not `XX:XX:XX:12`. Your names. Your phone. |
| 📤 **Export your history** | Share a CSV file anytime. Your data is yours. |

Works in **airplane mode**. Maps may need internet for street tiles. Everything else works offline.

---

## 🚀 New in 1.5.7

- **No sign-up. No cloud.** Removed. All data stays on your phone.
- **Faster bottom buttons.** Home responds at once. Bigger tap area, no stuck taps.
- **Smaller, cleaner app.** Cloud code and libraries removed.
- Same finder. Same maps. Same tracking. Less waiting.

---

## 📱 How to use it

1. Open FindTrack and tap **Get started**.
2. Allow Bluetooth, Location and Notifications. The app explains each one first.
3. Tap **Devices** to see what is near you right now.
4. Tap a device, then **Start Tracking**.
5. Follow the beeps. Faster beep = you are close.
6. Tap **Stop Tracking** when you find it.

Helpful extras:

- **Devices:** search, sort by signal / recent / name, filter All · Nearby · Saved.
- **Map:** legend, zoom, recenter, last-seen card.
- **History:** place, time and signal for each sighting. Tap one to open it.
- **Settings:** scan speed (Fast / Balanced / Battery saver), demo mode, sound on/off, export CSV, check for updates, replay welcome.

**Demo mode** shows five sample devices so you can try every screen with no Bluetooth gear. It is off by default and clearly labelled when on.

---

## 🔒 Private by design

- **No account** — nothing to sign up for, nothing to leak.
- **No cloud sync** — saved devices and history live in a database on this phone.
- **No ads. We never sell your data.**
- Bluetooth scanning is declared `neverForLocation`. Location comes only from your phone GPS, to save last-seen places.
- Backup is off in the app settings, so Android cloud backup does not copy this data.

Simple rule: **your phone finds it, your phone remembers it. Nobody else.**

---

## 🔄 Updates

FindTrack checks GitHub Releases on launch — only to tell you a new version exists.
If one is ready, you get one notification and an **Update available** card on Home.
Tap **Download**, wait for the progress, then tap **Install**.

You can also check anytime in **Settings → Check for updates**.

---

## 🛠️ For developers

A clean, offline-first Android app. Kotlin + Jetpack Compose.

| Layer | Choice |
|---|---|
| Language / UI | Kotlin 2.4.21 · Jetpack Compose (BOM 2024.09.03) · Material 3 |
| Bluetooth | Android BLE (`BluetoothLeScanner`) |
| Distance | Log-distance model from RSSI, clamped 0.3–99 m |
| Background tracking | Foreground service with live notification |
| Storage | Room 2.8.5 + DataStore — **on-device only** |
| Maps | OpenStreetMap by default (no key, cached tiles) · Google Maps optional |
| Location | FusedLocationProvider with LocationManager fallback |
| Navigation | Navigation-Compose 2.8.1 |
| Updates | GitHub Releases via DownloadManager |

**Compatibility:** Android 8.0 (API 26) to Android 15 (target 35). Phone, foldable and tablet layouts.

### Build it

```bash
git clone https://github.com/galaxymushi/findtrack-android.git
cd findtrack-android
./gradlew assembleDebug        # debug APK
./gradlew testDebugUnitTest    # unit tests
./gradlew assembleRelease      # signed release APK for GitHub
./gradlew bundlePlay           # signed AAB for Google Play (no self-update)
```

No backend. No sign-up keys. Optional only: add `maps.api.key=AIza...` to `local.properties` to use Google Maps instead of OpenStreetMap. The key is injected at build time and never committed.

### Signing

Release and Play builds use your own upload key, kept **outside** the repo. Put this in `local.properties` (git-ignored):

```properties
upload.keystore.path=C:/Users/you/.findtrack-upload/upload-keystore.jks
upload.keystore.password=...
upload.keystore.alias=findtrack
upload.keystore.keyPassword=...
```

Back up the keystore and passwords. Without them you cannot update the app. Updates install over the old version only with the same key.

- **`release`** — for GitHub downloads, with the in-app updater.
- **`play`** — for Google Play, no self-updater, no install-packages permission.

### Publish a new version

1. Bump `versionCode` and `versionName` in `app/build.gradle.kts`.
2. Run `./gradlew assembleRelease`.
3. Create a GitHub Release with tag `v<versionName>` (for example `v1.5.7`) and upload the APK.
4. Mark it **Latest**. Installed apps will find it on next launch.

---

## ⚠️ Honest limits

- **Distance is an estimate.** Signal is affected by walls, bodies and metal. Expect roughly ±30–50%. Move slowly and watch the beeps.
- **Bluetooth gives distance, not direction.** A pin with no real GPS fix sits at the right distance, at an illustrative bearing. Once seen while tracking, the real GPS spot is saved and shown.
- **Names depend on the device.** Some tags broadcast no name and appear as “Unknown device”.
- **No crowd network.** FindTrack finds devices near *this* phone. It is not Tile or Apple Find My.
- **Place names** use a small built-in gazetteer (Tanzania focus). Outside it, History shows “Captured location” — coordinates are still saved.

---

## ❤️ Made for the moment you say “where did I put it?”

FindTrack v1.5.7 · Free · Offline-first · English / Kiswahili

**[⬇️ Download now](https://github.com/galaxymushi/findtrack-android/releases/latest/download/app-release.apk)**
