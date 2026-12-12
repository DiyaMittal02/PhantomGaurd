# PhantomGuard (Android starter)

A small native Android starter project for a personal phone-security experiment.

## What this first build does
- Logs Android failed device-credential attempts when the user explicitly enables the Device Admin permission.
- Logs a generic device-unlocked event while the user-enabled foreground protection service is running.
- Detects noticeable accelerometer movement and logs a movement event.
- Stores the latest 100 incident records locally in app-private SharedPreferences.
- Shows a persistent foreground-service notification while movement monitoring is active.

## Important limitations
- Ordinary Android apps cannot observe every touch on the lock screen. This app does not record individual lock-screen taps.
- Movement is only a signal that the phone moved; it cannot identify the person who moved it.
- ACTION_USER_PRESENT only means the lock screen was dismissed. It may be the owner's own unlock.
- Device Admin's watch-login callback reports failed device credential attempts on supported configurations. It does not expose the PIN/password and may behave differently with biometrics, manufacturer changes, or work profiles.
- This starter does not take photos. Android restricts background camera access; a normal app cannot reliably and silently take a photo after an arbitrary touch or unlock.
- The foreground service is visible through Android's ongoing notification. This project intentionally does not hide itself.
- No cloud upload is implemented. Logs remain on the phone.

## Build
The repository includes a GitHub Actions workflow at .github/workflows/android.yml. It builds a debug APK in the cloud, so Android Studio is not required locally.

1. Open the repository's Actions tab and enable GitHub Actions if prompted.
2. Run "Build PhantomGuard APK" using Run workflow, or push a commit to main.
3. Open the completed workflow run and download the PhantomGuard-debug-apk artifact.
4. Extract the artifact ZIP and install app-debug.apk on your Android phone.
5. Grant notification permission, enable failed-unlock monitoring from the app, then enable protection.

## Test safely
- Test movement detection by placing the phone on a table and gently moving it.
- To test failed unlock callbacks, deliberately enter an incorrect credential once on your own phone. Do not repeatedly guess or risk security delays.
- Unlock normally and check that the app records a generic unlock event. Your own unlock may be recorded too.

## Motorola battery settings
For more reliable background operation, open Android Settings > Apps > PhantomGuard > App battery usage and allow background use if available. Motorola software may still stop background work; test after reboot and normal use.

## Project details
- Package: com.phantomguard
- minSdk: 26
- targetSdk / compileSdk: 35
- Java: 17
- Gradle: 8.9
- Android Gradle Plugin: 8.7.3

This is an unsigned debug APK intended for personal testing, not Play Store release.
