# Biciid (بِعِيدْ)

**Biciid** is a native Android application built with **Kotlin** and **Jetpack Compose (Material 3)** for Somali speakers learning the **Tripoli and Western Libyan Arabic** dialect. It runs 100% offline with **1,000 curated phrases**, structured levels, Somali teacher explanations, on-device Arabic text-to-speech (`ar-LY` with regional Arabic fallbacks), flashcards, dialogues, quizzes, word-matching games, a personal notebook, and hardware-backed **Android Keystore AES-256-GCM** encryption for profile details and custom notes.

> © **ENG.ZULTAN ABDIRISAK FARAH**

---

## Project Configuration

| Property | Value |
| --- | --- |
| App Name | `Biciid` |
| Application ID | `com.aistudio.baroliibiya.qtrpzm` |
| Namespace | `com.example` |
| Version | `1.0` (`versionCode = 1`) |
| Min SDK | `24` (Android 7.0) |
| Target / Compile SDK | `37` |
| Gradle | `9.3.1` (wrapper included) |
| Android Gradle Plugin | `9.1.1` |
| Kotlin | `2.4.21` |
| Java Bytecode Target | `11` (build with JDK 17 or JDK 21) |

---

## Prerequisites

- **JDK 21** (recommended) or JDK 17
- **Android Studio** (recent version supporting AGP 9.x and SDK 37) **or** Android Command-Line Tools with SDK Platform `37`
- **Git**

---

## Environment & Security Setup

- **No database or cloud backend is required** to run Biciid. Progress, profile metadata, and custom notes are stored locally in `SharedPreferences` with AES-256-GCM encryption via `AndroidKeyStore`.
- **No API keys are required.** The Secrets Gradle Plugin reads `.env` if present (defaulting to `.env.example`, where `GEMINI_API_KEY` is commented out). Never commit `.env` or private keys.
- **Firebase:** Optional Firebase dependencies (`firebase-ai`, `firebase-firestore`, `firebase-auth`) are commented out in `app/build.gradle.kts`, and `googleServices.missing.passthrough=true` allows building cleanly without `app/google-services.json`. If you ever enable Firebase in the future, download `google-services.json` from your Firebase Console into `app/` and keep your production credentials secure.

---

## Building the APK Locally

### 1. Clone the repository

```bash
git clone https://github.com/<your-username>/<your-repo-name>.git
cd <your-repo-name>
```

### 2. Prepare the Debug Keystore (for Debug APK)

`app/build.gradle.kts` signs debug builds using `debug.keystore` in the project root (password `android`, alias `androiddebugkey`). If `debug.keystore` is not yet present:

- **macOS / Linux:**
  ```bash
  tr -d '\r\n ' < debug.keystore.base64 | base64 --decode > debug.keystore
  ```
- **Or generate a fresh debug keystore (any OS with JDK):**
  ```bash
  keytool -genkeypair -v -keystore debug.keystore -storepass android \
    -alias androiddebugkey -keypass android -keyalg RSA -keysize 2048 \
    -validity 10000 -dname "CN=Android Debug,O=Android,C=US"
  ```

### 3. Build the Debug APK

- **macOS / Linux:**
  ```bash
  chmod +x gradlew
  ./gradlew :app:assembleDebug
  ```
- **Windows (PowerShell / CMD):**
  ```bat
  gradlew.bat :app:assembleDebug
  ```

**Output location:**
```
app/build/outputs/apk/debug/app-debug.apk
```

### 4. Build a Signed Release APK

Generate your own private upload keystore (keep it **outside** Git):

```bash
keytool -genkeypair -v -keystore my-upload-key.jks -alias upload \
  -keyalg RSA -keysize 2048 -validity 10000
```

Then pass the signing credentials via environment variables (matching `app/build.gradle.kts`):

- **macOS / Linux:**
  ```bash
  export KEYSTORE_PATH="/path/to/my-upload-key.jks"
  export STORE_PASSWORD="your-store-password"
  export KEY_PASSWORD="your-key-password"
  ./gradlew :app:assembleRelease
  ```
- **Windows (PowerShell):**
  ```powershell
  $env:KEYSTORE_PATH="C:\path\to\my-upload-key.jks"
  $env:STORE_PASSWORD="your-store-password"
  $env:KEY_PASSWORD="your-key-password"
  .\gradlew.bat :app:assembleRelease
  ```

**Output locations:**
- Release APK: `app/build/outputs/apk/release/app-release.apk`
- Release App Bundle (optional Google Play upload): run `./gradlew :app:bundleRelease` → `app/build/outputs/bundle/release/app-release.aab`

---

## Automated GitHub Actions APK Builds

The workflow at `.github/workflows/build-apk.yml` automatically:

1. Builds **`Biciid-debug.apk`** on every push to `main` or `master` (and on manual runs from the **Actions** tab).
2. Uploads it as a downloadable **Artifact** (`Biciid-APK`, retained 90 days).
3. Publishes it under **Releases → Biciid Latest APK**.

To also build a **signed `Biciid-release.apk`** automatically in GitHub Actions, add these three secrets under **Settings → Secrets and variables → Actions**:

- `RELEASE_KEYSTORE_BASE64`: Base64-encoded contents of your `my-upload-key.jks`
- `STORE_PASSWORD`: Your keystore password
- `KEY_PASSWORD`: Your `upload` key password

Never commit `my-upload-key.jks` or passwords directly to the repository.

---

## Installing the APK on an Android Phone

1. Download `app-debug.apk` (or `Biciid-debug.apk` / `Biciid-release.apk` from GitHub Releases) onto your Android phone.
2. Open your **Files** app or browser **Downloads** list and tap the APK file.
3. If prompted, allow **Install unknown apps** for your browser or file manager.
4. Tap **Install**, then open **Biciid**.
5. For best pronunciation audio, ensure an Arabic voice pack is installed under **Settings → System / Accessibility → Text-to-speech output** on your device.

---

## Permissions Used

- `ACCESS_COARSE_LOCATION` / `ACCESS_FINE_LOCATION` — optional runtime permission used during profile setup to display the learner's city/location label via Android `Geocoder`.
- **No broad storage permissions** — profile picture selection uses the zero-permission Android Photo Picker (`PickVisualMedia`).
- `<queries>` for `android.intent.action.TTS_SERVICE` — enables discovering on-device Arabic speech voices on Android 11+.
