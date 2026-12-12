# PhantomGuard

A native Android personal phone-security app with failed-credential event logging, movement alerts, a visible front-camera evidence capture screen, and a local evidence gallery.

## Features
- Logs Android failed device-credential callbacks when the user explicitly enables Device Admin and the device reports them.
- Logs generic lock-screen dismissal events while the user-enabled protection service is running.
- Detects noticeable accelerometer movement and records a movement event.
- Stores the latest 100 incident records locally.
- Opens the front camera from the app while the app is visible; the user sees the live preview and explicitly taps Capture evidence photo.
- Saves evidence photos in the app-specific pictures folder on the phone and lists them in the in-app gallery.
- Adds an Open evidence camera action to incident notifications, so the user can open the visible camera screen from a notification.
- Keeps protection status visible through an ongoing foreground-service notification.

## Camera and Android privacy limitations
The camera is deliberately foreground-only. Android restricts camera foreground services and while-in-use camera permission when an app is in the background. A failed-PIN callback arrives in the background, so an ordinary third-party app cannot reliably launch a camera and silently photograph whoever entered the PIN. PhantomGuard therefore never claims to take an automatic intruder selfie. An incident notification can offer a shortcut to the camera, but a person must tap it and the camera preview is visible before capture.

Photos remain in app-specific storage on the device. There is no cloud upload, remote access, or hidden camera operation. Clearing app data or uninstalling the app can remove locally stored evidence. Grant camera permission only if you want to use the visible evidence camera.

Other limitations:
- Android does not expose every lock-screen tap to ordinary apps.
- Failed credential callbacks may not include biometric failures and can vary by device/manufacturer configuration.
- Movement alerts cannot identify who moved the phone.
- A generic unlock event may be your own unlock.
- Protection uses a persistent notification while active; Android or Motorola battery management may stop background work.

## Install a debug APK
The GitHub Actions workflow at `.github/workflows/android.yml` builds a debug APK in the cloud; Android Studio is not required locally.

1. Open the repository's Actions tab.
2. Open the latest successful **Build PhantomGuard APK** run.
3. Download the **PhantomGuard-debug-apk** artifact and extract the ZIP.
4. Install `app-debug.apk` on your Android phone. Allow installation from that source if Android asks.
5. Open PhantomGuard and grant notifications.
6. Tap **Enable failed-unlock monitoring** and accept the Android Device Admin prompt.
7. Tap **Enable protection** to start movement and unlock event monitoring.
8. To use camera evidence, tap **Open front camera**, grant camera permission, wait for the visible preview, and tap **Capture evidence photo**. Open **View saved evidence** to review photos.

## Safe testing
- Test the camera from the app while the phone is unlocked; confirm the preview is visible and a saved photo appears in the gallery.
- Test movement detection with gentle movement while the app's protection service is active.
- If testing failed-PIN callbacks, use your own device and avoid repeated incorrect attempts that could trigger security delays.
- Your own successful unlocks can also be recorded as generic unlock events.

## Motorola battery settings
For more reliable background event monitoring, open Android Settings > Apps > PhantomGuard > App battery usage and allow background use if that option is available. Motorola software may still stop background work; test after reboot and normal use.

## Project details
- Package: `com.phantomguard`
- Version: `0.2.0`
- minSdk: 26
- targetSdk / compileSdk: 35
- Java/Kotlin JVM target: 17
- Gradle: 8.9
- Android Gradle Plugin: 8.7.3
- CameraX: 1.4.2

This is an unsigned debug APK for personal testing, not a Play Store release.
