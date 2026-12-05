# Aditya Online Center — Android App v2.1.0 (Kateya, Gopalganj, Bihar)

Official mobile application for **Aditya Online Center**, Main Market, Kateya, District Gopalganj, Bihar.

## 📱 Android Version & Compatibility

| Property | Value |
| :--- | :--- |
| **App Name** | Aditya Online (`Aditya Online Center`) |
| **Package ID (`applicationId`)** | `com.aistudio.adityaonline.ktybhr` |
| **App Version** | **`2.1.0`** (`versionCode = 3`) |
| **Minimum Android Version (`minSdk`)** | **Android 7.0 (Nougat / API Level 24)** |
| **Target & Compile SDK (`targetSdk`)** | **Android 16 (API Level 36)** |
| **Supported Languages** | English & Hindi (हिंदी / EN 1-tap toggle) |

---

## Android CI and signed builds

Android CI runs unit tests and lint separately from the signed release job. The backend rules job uses Firestore and Storage emulators with the `demo-no-project` project.

The signed release job runs through manual dispatch on `main` or `release/android` with `build_release` enabled. It requires `PRODUCTION_GOOGLE_SERVICES_JSON`, `RELEASE_KEYSTORE_BASE64`, `STORE_PASSWORD`, and `KEY_PASSWORD` as GitHub Actions secrets. Use the signing key for the existing APK with the `upload` alias so users can update in place. The workflow publishes the verified APK and its checksum to GitHub Releases after the Android and backend checks pass.
