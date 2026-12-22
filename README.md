# Somewhere — Native Android (Kotlin + Rust)

Somewhere is being rebuilt as a **native Android app**. Kotlin and Jetpack Compose own the Android application, while a small Rust library is called through JNI for deterministic core behaviour. There is no WebView in the day-to-day app interface. A small, invisible WebView remains only for the optional one-time transfer from the previous Capacitor version because Android WebView owns that old app's local storage.

## Language split

- **Kotlin + Jetpack Compose:** screens, navigation, animations, Android lifecycle, local database, preferences, notifications, haptics, audio and file access.
- **Rust:** the task gesture state machine is the first Rust-owned core function. It decides how a task moves between open, ready, delete-pending and done states, or when Kotlin should open the existing delete confirmation.
- **JNI:** `SomewhereRust.kt` is the small bridge between the Kotlin app and `libsomewhere_core.so`.

This is intentionally a gradual integration. Rust is not being used to rewrite the Android UI, and the project does not gain much from moving every screen into Rust. More platform-independent logic can move into the Rust core later when it has a clear benefit.

## Current native app features

- Native Compose screens for Home, Tasks, Writing, Journal, Notes, Projects, Music, People, Library, More, Settings and Search.
- Room database for organiser records; DataStore for preferences.
- Section-based colours with separate light and dark palettes.
- Two-stage task swipes: right prepares, right again completes; left marks for deletion, left again asks for confirmation; right cancels a pending deletion. The state transition is executed by Rust.
- Press-and-hold end-of-day control with a green fill before completed tasks are archived.
- Theme crossfade, local reminders, music attachment playback and person profile photos.
- JSON export and restore.
- Optional same-device migration of the previous app's localStorage and IndexedDB blobs.

This remains an **alpha migration build**. It is not a claim that every interaction from v8 has been reproduced or physically tested. Keep v8 and a separate JSON export as fallbacks until the native app is verified on the device.

## Android identity and compatibility

- Android application ID: `app.somewhere.personal`
- Native version: `9.1.0-native-alpha2-rust` (versionCode 10)
- Minimum Android API: 23 (Android 6.0), so Android 7.1.2 is within the app's declared range.
- Native libraries are built for `arm64-v8a`, `armeabi-v7a` and `x86_64`.
- The release build is designed to use the existing Somewhere PKCS12 release key. Do not change the application ID or signing key if the goal is an in-place update of v8.

The release key is handled separately through GitHub Actions secrets. Do not commit the keystore or its Base64 contents to the repository. Required secrets for a release build are `ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS` and `ANDROID_KEY_PASSWORD`. The alias currently used by the project is `somewhere`.

## Build on GitHub Actions

The included `.github/workflows/build-native.yml` builds Rust first, places the resulting `.so` libraries under `app/src/main/jniLibs/<abi>/`, and then packages them into the Android APK with Gradle. It also runs Rust formatting and unit tests before cross-compiling.

1. Upload the contents of this project to the root of a GitHub repository.
2. Open **Actions → Build Somewhere Native** and choose **Run workflow**.
3. Choose `debug` for a separate test installation. Choose `release` only after adding the four signing secrets above.
4. Download the `somewhere-native-debug` or `somewhere-native-release` artifact from the completed run.

A debug APK uses application ID `app.somewhere.personal.debug`; it can be installed alongside v8 for testing but cannot read v8's private app data. A signed release APK uses the original application ID and signing key, which is required for an in-place update and the optional same-device migration.

### Phone-only upload using the ZIP

If uploading every folder individually is awkward, upload `somewhere-native-kotlin-rust-alpha3-source.zip` to the repository root. Copy `BOOTSTRAP-build-native-from-zip.yml` into `.github/workflows/build-native-from-zip.yml`, commit it, then run **Actions → Build Somewhere Native from ZIP**. That workflow unpacks the ZIP, builds the Rust library and then builds the APK.

## Moving data from v8

1. Export a JSON backup from v8 first.
2. Do not uninstall v8 or clear its storage.
3. Install the **release** APK over v8 using the same signing key.
4. Open native Somewhere → More → Settings → Move from the previous version → Import previous app data.
5. Check tasks, journal, notes, projects, songs, people and attachments before removing the old installation.

Direct transfer only works when Android preserved the old WebView data during the in-place update. If it reports that no old data was found, use v8's JSON export and native Somewhere's **Restore** option instead. JSON backups do not contain audio/file blobs; those require direct migration or manual reattachment.

## Intentionally deferred

- Account registration and sign-in.
- Device-to-device or cloud sync.
- Remote backup and conflict resolution.

Those are deliberately outside this build. The current data model remains local-first; account and sync design should be handled after the native app is built and its on-device behaviour is stable.

## Known limitations and verification

- The v8 long-press drag-to-reorder task gesture is not restored yet.
- The theme change currently uses a 720 ms native crossfade; it is not yet the original radial snapshot/water-edge reveal from v8.
- The native app and Rust JNI bridge have not been compiled or run on a physical device in this environment. The GitHub Actions build must succeed, and the resulting debug APK must be installed and tested before treating this integration as verified.
- The record model stores feature data as JSON inside Room to preserve the old data shape during migration. It can be normalised later after data migration is proven.
- Reminders use Android's inexact idle-compatible alarm scheduling; battery restrictions may delay them.
- Cloud sync and end-to-end encryption are not part of this alpha.
