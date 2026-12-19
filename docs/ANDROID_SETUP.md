# Android development setup

## Project toolchain

The current app module is configured with:

- Minimum Android version: Android 8.0 (API 26).
- Compile SDK: 35.
- Target SDK: 35.
- JDK: 17.
- Gradle: 8.9 in CI.
- Kotlin and Jetpack Compose in a single Android application module.

Install Android Studio with Android SDK Platform 35 and a JDK 17 installation. The repository currently does not include the Gradle wrapper binary; CI installs Gradle 8.9 explicitly.

## Open and run

1. Clone the repository and open its root folder in Android Studio.
2. Allow Android Studio to sync the Gradle project.
3. Install Android SDK Platform 35 if prompted.
4. Select the `app` run configuration and run it on an Android 8.0+ device or emulator.

The project intentionally remains a single application module until there is a concrete need to split it.

## Set WENOVA as the default Home app

1. Install and launch WENOVA.
2. On first launch, choose a starting mode (Flow, Minimal, Retro or Smart), then tap **Set as default launcher** in the welcome setup. You can also tap **Start using WENOVA** and set it as default later using the home-screen action.
3. Select WENOVA in Android's Home app settings.
4. Press the device Home action to verify that WENOVA opens.
5. To switch back, use the same Android Home app settings and select another launcher.

The exact settings screen can vary by Android version and device manufacturer.

## Current implementation

- Android HOME/DEFAULT and regular LAUNCHER intent filters.
- PackageManager discovery of launchable activities, constrained by the manifest's launcher-activity package visibility query.
- App icon and label rendering, plus app launching.
- Initial Minimal, Flow, Retro and Smart surfaces.
- First-run setup with mode selection, a skippable welcome and a direct link to Android Home app settings; setup completion is persisted locally.
- Adaptive app grid and vertical list.
- Local search by app label and package name.
- A–Z navigation rail for visible app initials.
- Long-press actions for favourite toggle, Android App info and system uninstall request.
- Preferences DataStore persistence for favourites, mode, System/Light/Dark appearance, grid/list choice, Minimal icon size/spacing/labels and swipe gesture toggles, Smart dashboard card visibility/order, local reminders, offline focus sessions, optional city-based weather, up to 12 named launcher profiles and Retro keypad assignments (digits 1–9).
- Versioned JSON backup/restore for launcher preferences using Android's system document picker; restore confirms before replacing settings.
- Material You wallpaper-derived colors on Android 12+ when Follow device is selected; forced Light and Dark brand palettes are also available from the global Appearance control.
- Package-added, package-removed, package-replaced and package-changed refresh handling while the Home screen is active.
- JVM unit tests and a GitHub Actions debug APK build workflow.
- Initial large-text support: long settings dialogs scroll, app-grid labels wrap without a fixed line limit, the A–Z rail uses larger touch targets with spoken labels, and focus presets can scroll horizontally.

## Build and CI

The workflow at `.github/workflows/android-ci.yml` runs on pull-request **closed** events targeting `main`, and the build job runs only when `github.event.pull_request.merged == true`. It does not run Android build/test jobs for opened, synchronized or unmerged pull requests. On merge it checks out the merge commit, runs unit tests, assembles the debug APK and uploads the artifact. This intentionally trades pre-merge CI feedback for merge-only runner usage.

1. Checks out the source.
2. Sets up JDK 17 and Gradle 8.9.
3. Runs `gradle testDebugUnitTest`.
4. Runs `gradle assembleDebug`.
5. Uploads `app/build/outputs/apk/debug/app-debug.apk` as the `wenova-debug-apk` artifact.

The generated debug APK is suitable for development testing, not production distribution. No release-signing configuration is currently provided.

## Known MVP boundaries

- Minimal, Flow, Retro and Smart are implemented as initial functional surfaces; visual refinement and full validation remain ongoing.
- Favourites can be added, removed and reordered in Minimal mode using drag-and-drop and accessible Move up/Move down controls in the Manage dialog.
- Minimal appearance supports three icon sizes, compact spacing and optional app labels. Swipe-up opens All apps and swipe-down focuses search; both gestures can be disabled. They are active only on the collapsed Minimal home surface.
- Package broadcasts are observed only while the Home screen is composed. The catalogue is also loaded when the screen starts.
- The app catalogue currently deduplicates launchable activities by package name, so apps with multiple launcher activities appear once.
- The alphabet rail supports tap-to-jump, not draggable fast scrolling.
- Retro includes T9 search, contextual app actions and persistent long-press shortcuts on digits 1–9; assignments are cleared when their apps are removed. Smart has configurable date/time, battery and favourite-app cards plus optional calendar, reminders, focus and weather. Native Android widget hosting, foreground-scoped media controls, named profiles and versioned backup/restore are implemented at an initial level. Icon packs remain unimplemented.
- Core launcher features do not require network access. The optional Smart Calendar card requests READ_CALENDAR only after the user enables it; it reads on-device events and does not upload them.
- The optional Weather card uses Open-Meteo after the user enables it and enters a city. The city name is sent to Open-Meteo for geocoding; WENOVA does not request or access device location. Weather requires internet and is unavailable offline.
- Physical-device, accessibility and OEM-specific behavior still require validation.

## Device validation checklist

- [ ] Install the debug APK on the Nothing Phone (2).
- [ ] On a fresh install, verify welcome setup appears once, all four modes can be selected and the selected mode persists.
- [ ] Use the onboarding **Set as default launcher** action, choose WENOVA in Android settings and verify Home navigation.
- [ ] Skip onboarding and verify WENOVA remains usable and the persistent default-launcher action still works.
- [ ] Set WENOVA as the default Home app and verify Home navigation.
- [ ] Verify Follow device changes with Android's light/dark setting and wallpaper palette on Android 12+.
- [ ] Force Light and Dark modes, restart WENOVA and confirm the selection persists and system-bar icons remain readable.
- [ ] Verify app icons, labels and app launching.
- [ ] Pin and unpin favourites; force-stop and reopen WENOVA.
- [ ] In Minimal, manage favourites, move apps up/down, remove one and verify the saved order after restart.
- [ ] Switch between Minimal, Flow, Retro and Smart; confirm the mode survives restart.
- [ ] Save profiles for different modes, apply each, rename/delete profiles, verify the 12-profile limit and confirm profiles survive backup/restore.
- [ ] In Retro, verify T9 digit mapping, result filtering, clear and backspace.
- [ ] In Retro, assign an app to digits 1–9, long-press each assigned digit, restart WENOVA, restore a backup and verify assignments persist.
- [ ] Uninstall an app assigned to a Retro digit and verify its shortcut is cleared.
- [ ] In Smart, verify local time/date updates, battery/charging changes and favourite app shortcuts.
- [ ] In Smart, hide/show cards, reorder them, reset the layout and verify it survives force-stop/restart.
- [ ] Enable the optional Calendar card, grant/deny READ_CALENDAR, verify upcoming events and verify the card handles revoked permission.
- [ ] Create, edit, complete and delete local reminders; verify notification permission behavior and persistence after force-stop/restart.
- [ ] Start, pause, resume and reset each focus duration; verify countdown accuracy after backgrounding and force-stop/restart.
- [ ] Verify reminder notification delivery and document reboot behavior on the Nothing Phone (2).
- [ ] Enable Weather, enter a city, test refresh/city changes and confirm graceful offline/unknown-city states.
- [ ] Open Media controls without notification access; verify the explanation and Android Notification access hand-off.
- [ ] Enable WENOVA in Notification access, return to WENOVA and verify active media sessions are discovered.
- [ ] Test play/pause, previous and next with at least two media apps; verify unsupported actions are disabled and metadata/state update on track changes.
- [ ] Disable Notification access and verify WENOVA returns to the access explanation without crashing.
- [ ] Switch between grid and list; confirm the choice survives restart.
- [ ] Search by partial app labels and package names, including mixed case.
- [ ] Install, update and uninstall an app while WENOVA is open; verify the catalogue refreshes.
- [ ] Repeat package changes after returning to WENOVA from another app.
- [ ] Check gesture navigation and three-button navigation.
- [ ] Check font scaling at 1.0×, 1.3×, 1.5× and 2.0× in Minimal, Flow, Retro and Smart.
- [ ] Verify settings, reminder and dashboard dialogs remain scrollable and all actions remain reachable at large font sizes.
- [ ] Use TalkBack to navigate app rows/grid items, favourite actions, A–Z navigation, dashboard cards and card reorder controls.
- [ ] Check portrait, landscape, gesture navigation and three-button navigation.
- [ ] Switch back to the existing launcher.


## Responsive layout validation

Check WENOVA at compact phone widths, standard phone widths and tablet/foldable widths. Confirm the header action row can scroll without clipping, mode switching remains visible, Minimal favourites reflow, app grids recalculate columns, and dialogs remain usable in landscape and split-screen. Repeat at Android font scales 1.0×, 1.3×, 1.5× and 2.0×.

## Four-mode smoke-test map

Use the same shared test data and installed-app catalogue when switching modes. Minimal should be checked for its text-first favourites, search and All apps flow; Flow for search, grid/list, sorting and alphabet navigation; Retro for keypad/T9, explicit selection and assigned digits; Smart for card visibility/order and optional integrations. A successful build does not replace these runtime checks, and no physical-device validation should be recorded until it has been performed.
