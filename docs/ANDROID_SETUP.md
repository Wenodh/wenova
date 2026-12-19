# Android development setup

## Requirements

- Android Studio with Android SDK Platform 35 installed.
- JDK 17 and Gradle 8.9 (CI installs this Gradle version).
- An Android device or emulator running Android 8.0 (API 26) or newer.

## Open and run

1. Clone the repository and open its root folder in Android Studio.
2. Allow Android Studio to sync the Gradle project.
3. Install Android SDK Platform 35 if prompted.
4. Select the `app` run configuration and run it on a device or emulator.

The first scaffold uses a single Android application module. It intentionally avoids a multi-module setup until there is a concrete need.

## Set WENOVA as the default Home app

1. Install and launch WENOVA.
2. Tap **Set as default launcher**.
3. Select WENOVA in Android's Home app settings.
4. Press the device Home action to verify that WENOVA opens.
5. To switch back, use the same Android Home app settings and select another launcher.

The exact settings screen can vary by Android version and device manufacturer.

## Current implementation

- Android HOME and regular launcher intent filters.
- Launchable-app discovery through PackageManager and the Android package visibility query for launcher activities.
- App launching through package launch intents.
- Local favourites and Minimal/Flow mode preference using Preferences DataStore.
- Local app-label search.
- Debug APK build and JVM unit tests in GitHub Actions.

## Known MVP boundaries

- Minimal and Flow are early functional surfaces, not final visual designs.
- Favourites can be pinned/unpinned; drag-to-reorder is not implemented yet.
- The app catalogue refreshes on initial Home screen load. Full package install/update/uninstall event handling is a follow-up.
- Widgets, gestures, Retro/T9, Smart dashboard, media controls, icon packs and backup/restore are not included yet.
- No network access, account, analytics or runtime permissions are required by this scaffold.
- This PR does not include a Gradle wrapper binary. Android Studio can import the project; CI installs Gradle 8.9 explicitly.

## Device validation checklist

- [ ] Install the debug APK on the Nothing Phone (2).
- [ ] Set WENOVA as the default Home app.
- [ ] Verify app icons, labels and app launching.
- [ ] Pin and unpin favourites; force-stop and reopen WENOVA.
- [ ] Switch between Minimal and Flow; confirm the mode survives restart.
- [ ] Search by partial and mixed-case app labels.
- [ ] Switch back to the existing launcher.
- [ ] Check gesture navigation and three-button navigation.
