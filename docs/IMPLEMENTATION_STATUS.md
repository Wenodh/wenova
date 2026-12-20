# WENOVA implementation status

Last reconciled: 2026-12-20

This is the consolidated source of truth for what is implemented, what remains code work, and what requires an external device/account/product decision. A merged code change is not the same as physical-device validation.

## Implemented in the repository

### Launcher modes
- [x] Minimal: LightOS-inspired text-first home, locale-aware clock/date, favourites, app library, search recovery and responsive clock sizing.
- [x] Retro: feature-phone shell, keypad, T9 search, explicit result selection, menu/navigation, contextual app actions, persistent long-press shortcuts on digits 1–9 and dedicated dialler flow.
- [x] Retro control-deck refinement: Up / Left / OK / Right / Down order, clickable upper soft-key hints, CALL/END actions, uniform numeric-key height and compact responsive spacing.
- [x] Retro adaptive layout: edge-to-edge display uses remaining height; All Apps hides the numeric keypad and an accessible header toggle restores it; directional and phone actions remain visible.
- [x] Dedicated Retro dialler: independent number entry, keypad editing, Android contact-picker handoff and ACTION_DIAL launch with user confirmation; no broad contacts, direct-call or call-log permission.
- [x] Retro immersive layout: full available width, no shared launcher max-width/side padding, status bar hidden only in Retro, navigation/gesture inset preserved, and system bars restored when leaving Retro.
- [x] Smart: configurable dashboard cards, battery, calendar (opt-in), reminders, focus timer and optional manually configured weather.
- [x] Shared: app discovery, package-change refresh, themes, onboarding, preferences, profiles, backup/restore, native widget hosting and foreground-scoped media controls.

### Focus Delay
- [x] Master enable/disable switch with local persistence.
- [x] 5-second default and 3/5/10/15-second choices.
- [x] Searchable individual app selection and editable Social, Games and Entertainment suggestions.
- [x] Automatic launch at countdown completion, Cancel and configurable immediate bypass (enabled by default).
- [x] Shared launch interception for Minimal, Retro and Smart, including Retro number shortcuts and app-published shortcuts.
- [x] Local backup/restore support with backward-compatible defaults for older backups.
- [x] JVM tests for duration normalization and selected-package gating.
- [x] Compose UI coverage for countdown cancellation, immediate bypass visibility/action and Retro-specific countdown presentation; scheduled in post-merge Android emulator CI.
- [x] Expose the countdown number with a descriptive accessibility label (for example, “4 seconds remaining”) without repeatedly interrupting TalkBack every second.
- [ ] TalkBack/reduced-motion and Nothing Phone (2) validation.
- **Scope:** only launches initiated through WENOVA are delayed. Notifications, other launchers and launches started by other apps are not intercepted; no Accessibility Service or persistent overlay is used.

### Retro number shortcuts
- [x] Long-press an app in Retro lists/home favourites to open contextual actions.
- [x] Assign the app to a number from 1 through 9.
- [x] Long-press the assigned keypad digit to launch the app.
- [x] Persist assignments in Preferences DataStore.
- [x] Include assignments in settings backup/restore.
- [x] Automatically clear assignments when their app is no longer installed.
- [x] Keep ordinary short-press digit input and T9 behavior unchanged.

## Retro launcher settings
- [x] Render launcher settings directly in Retro's upper display instead of opening the generic Launcher Settings popup.
- [x] Add inline Home Style, Focus Delay, app selection entry point, bypass, key sounds, haptics and vibration intensity controls.
- [x] Keep complex settings tasks available through focused Appearance/backup, Profiles, Widgets, Media and Android Home settings surfaces.
- [x] Add searchable settings, section descriptions and retain the Retro settings page while child management surfaces are open.
- [ ] Validate Retro settings scrolling, TalkBack traversal, large text and keypad navigation on Nothing Phone (2).
- **Scope:** existing DataStore preferences and backup/restore behavior are reused; no settings are reset or migrated.

## Engineering and CI
- [x] Android unit-test and debug-APK workflow is configured to run only after a pull request targeting main is merged.
- [x] Split post-merge CI into a Linux unit-test/debug-APK job and a dedicated macOS Compose UI-test job.
- [x] Move emulator UI tests to the macOS 14 hosted runner to use native hardware virtualization instead of unstable Linux TCG software emulation.
- [x] Keep the merge-only trigger and check out the exact pull-request merge commit in both jobs.
- [x] Add ADB, device-property and recent logcat diagnostics when Compose UI tests fail.
- [ ] Verify a fresh post-merge run completes Compose UI tests and uploads the debug APK.
- [x] Reminder rescheduling and foreground-scoped media-session listener lifecycle safeguards are implemented.
- [x] Feature, roadmap, architecture, setup and design documentation reconciled in the current implementation PR.

## Remaining implementation work

All three modes have initial implementations. The items below are follow-up product enhancements; they are not evidence that any of the three modes is unimplemented:
- [ ] Duplicate and reorder saved profiles. Save, apply, rename and delete are already supported; duplication and explicit profile ordering are not.
- [ ] Android icon-pack support, after selecting a compatible icon-pack convention and license approach.
- [ ] Guided onboarding beyond initial mode/default-launcher setup.
- [x] First Retro pixel-era visual pass: borderless upper display, outlined selection rows and boxier keypad/control keys.
- [x] Retro key feedback: optional system click sounds and native vibration, independently configurable; vibration defaults on and sound defaults off. Light / Medium / Strong vibration intensity is configurable and backed up.
- [x] Retro Now Playing: dedicated media-session screen with artwork, track metadata and previous/play-pause/next controls.
- [ ] Persistent Classic Pixel / Clean Retro appearance preference and richer per-mode motion treatments.
- [ ] Physical-device validation of Retro key sound/haptic behavior and user comfort, including Light / Medium / Strong intensity on Nothing Phone (2).
- [ ] Physical-device validation of Retro Now Playing across media providers, permission changes, Bluetooth and artwork.
- [ ] Persistent recent-app history across process recreation (current Retro recent list is in-memory/saveable UI state).
- [ ] Optional advanced search providers (contacts/settings/calendar) only after a privacy and permission review.
- [ ] Usage insights only if there is a clear user benefit and a permission/policy justification.

## Validation still required

These tasks cannot honestly be marked complete from source changes or JVM unit tests alone:
- [ ] Install and exercise the latest merged APK on Nothing Phone (2).
- [ ] Verify all three modes at 320, 360, 393, 600 and 840+ dp window widths.
- [ ] Verify portrait, landscape, split-screen and foldable/window resizing.
- [ ] Verify font scales 1.0x, 1.3x, 1.5x and 2.0x without clipped controls.
- [ ] Complete TalkBack traversal of home, app lists, Retro keypad, contextual dialogs, settings and Smart cards.
- [ ] Verify Android gesture and three-button navigation.
- [ ] Verify media-session grant/revoke and multiple media providers.
- [ ] Verify widget provider binding, configuration, resizing, rotation and process lifecycle.
- [ ] Verify reminders through reboot, time changes, timezone changes and notification permission denial.
- [ ] Measure cold start, frame timing, memory and battery on physical devices.
- [ ] Check OEM-specific behavior beyond Nothing OS.

## Release decisions / external setup

- [ ] Choose and add an open-source licence after reviewing code and asset provenance.
- [ ] Decide whether Google Play distribution is intended; if yes, complete current Play policy and Data safety review.
- [ ] Prepare privacy disclosures for package visibility, optional calendar access, notification access, weather requests and local data.
- [ ] Configure production signing without committing private keys or passwords.
- [ ] Choose distribution channel and produce a signed release candidate.
- [ ] Run an external-user test and resolve launch-blocking feedback.

## CI behavior

.github/workflows/android-ci.yml listens for pull requests closed against main; both jobs are gated by github.event.pull_request.merged == true. The Linux job checks out the merge commit, runs gradle testDebugUnitTest, assembles the debug APK and uploads it. The macOS 14 job checks out the same merge commit and runs Compose UI tests on a hardware-virtualized Android emulator, collecting ADB/logcat diagnostics on failure. Unmerged closures skip both jobs. This means no pre-merge Android status check is available by design.

## Definition of done for a release candidate

- All P0/P1 launcher journeys work without crashes.
- No known data-loss issue in preferences, profiles or backup/restore.
- Unit tests and post-merge Android build pass.
- Accessibility and responsive device matrix has recorded results.
- Permission-denied and external-integration failure states are graceful.
- Licence, privacy, signing and distribution decisions are resolved.
- A debug/release artifact has been installed and smoke-tested on the target device.

## Three-mode product boundary

The three modes are present in the current repository; none is a placeholder or a fourth-mode proposal:

| Mode | Current user-facing purpose | What is already implemented | Main remaining work |
|---|---|---|---|
| Minimal | Calm, text-first home | Locale-aware clock/date, ordered favourites, search, All apps, list-first library and responsive clock sizing | Device validation, TalkBack/large-font audit and visual refinement |
| Retro | Deliberate feature-phone interaction | Full-width immersive display/keypad, status-bar-free Retro screen, T9, explicit selection, menu/navigation, contextual actions, persistent 1–9 shortcuts and dedicated dialler/contact-picker handoff | Device validation, accessibility audit, external-keyboard checks and visual refinement |
| Smart | Glanceable daily dashboard | Configurable cards, battery, optional calendar, reminders, focus timer and optional city weather | Device validation, permission/recovery checks and visual refinement |

The LightOS-inspired experience is the design direction for **Minimal**. Minimal, Retro and Smart share the same installed-app catalogue and core launcher settings; mode-specific presentation does not imply separate app data.


## Theme system — Liquid Glass and selectable styles

**Implementation:** selectable themes are implemented; the Liquid Glass surface-refinement pass is now implemented in the current feature PR and awaiting merge/CI.

- [x] Separate visual theme style from System / Light / Dark colour mode.
- [x] Add Classic (default), Liquid Glass, AMOLED, Classic Pixel and Soft palettes.
- [x] Keep Classic + Follow device behavior, including Android dynamic wallpaper colours on supported devices.
- [x] Persist the selected style in Preferences DataStore and saved launcher profiles.
- [x] Include theme style in backup export and restore; older schema-v1 backups without this field fall back to Classic.
- [x] Add live theme selection in Settings → Appearance.
- [x] Restore theme style when applying a saved launcher profile; legacy profiles default to Classic.
- [x] Add layered translucent surface treatments, subtle specular edge highlights and depth to Smart dashboard cards and non-text-only app rows.
- [x] Add compact visual theme previews in Appearance settings for all five styles.
- [x] Animate key theme colour tokens during style/light-dark changes to avoid abrupt palette jumps.
- [ ] Add automated contrast/accessibility coverage and test every palette in both colour modes.
- [ ] Evaluate true backdrop blur only if a reliable, low-cost Android implementation is available; the current treatment intentionally avoids per-card blur.
- [ ] Validate contrast, transparency, OLED appearance, TalkBack and large text on Nothing Phone (2).
- [x] Keep the Retro LCD screen, keypad and pixel geometry outside the shared glass-surface treatment.
- [ ] Confirm Retro readability and theme boundaries on Nothing Phone (2).

**Design note:** the first Liquid Glass pass uses translucent palette surfaces and restrained outlines, not an expensive always-on blur layer. Android/Compose does not provide a universal backdrop-blur surface through the current dependency set; do not describe this pass as full native blur. Retro's LCD screen and control geometry remain intentionally distinct.


## Android emulator CI startup correction

- [x] Confirm the previous CI failure was caused by the emulator process exiting because the hosted Linux runner had no hardware acceleration and the emulator rejected `-accel off`.
- [x] Enable the emulator's documented TCG software-emulation fallback through `ANDROID_I_WANT_MY_TCG=yes` and increase boot timeout to 20 minutes.
- [ ] Verify a fresh post-merge run reaches Compose UI tests and debug-APK assembly/upload. Software emulation may be slower than KVM; no successful emulator run is claimed yet.

## Liquid Glass CI correction

- [x] Replace the unavailable `drawOutline` call with Compose `Path` drawing for rectangle, rounded and generic shape outlines.
- [ ] Confirm the merged correction passes the post-merge Android unit-test, Compose UI-test and debug-APK workflow.


## Android emulator CI reliability correction

- [x] Stop using Linux TCG software emulation for Compose UI tests; the latest run showed the emulator taking over ten minutes to boot and then returning broken-pipe errors from Android system services through ADB.
- [x] Run Compose UI tests on the macOS 14 hosted runner, using native host virtualization for the x86_64 API 35 emulator.
- [x] Keep unit tests, debug APK assembly and artifact upload on the Linux runner.
- [x] Collect connected-device state, Android properties and recent logcat output when UI tests fail.
- [ ] Confirm a fresh post-merge run passes both jobs and retains the debug APK artifact.



## Installable upgrades and native floating-window compatibility

- [x] Keep the Android application ID stable as `com.wenodh.wenova`.
- [x] Add Gradle-overridable versionCode/versionName values so CI can produce monotonically versioned APKs.
- [x] Add optional release signing sourced only from external Gradle properties; do not store signing keys or passwords in the repository.
- [x] Extend post-merge CI to publish versioned debug APKs and, when all four persistent signing secrets are configured, signed release APKs.
- [x] Document the one-time signing-certificate comparison required before updating the APK currently installed on a device.
- [x] Confirm all three launcher modes share the same ordinary Android package launch path; WENOVA does not add custom task/window flags or create floating overlays for launched apps.
- [ ] Configure the persistent release keystore in GitHub Actions secrets.
- [ ] Compare the currently installed APK certificate with the persistent release certificate before the first in-place update; if they differ, make a one-time migration with a WENOVA settings backup.
- [ ] Validate signed APK replacement on Nothing Phone (2), confirming preferences, profiles and launcher mode remain intact.
- [ ] Validate Nothing OS Pop-up View from apps launched through Minimal, Retro and Smart. This remains an OEM/device test; WENOVA cannot force unsupported apps into floating mode.

**Important:** source changes alone cannot establish signing continuity with an APK already installed on a phone. Android requires the same package ID and signing certificate plus a higher versionCode for an in-place APK update. The persistent release key must be configured and compared before claiming the current installation can update without uninstalling.


## Android system navigation compatibility

- [x] Handle Back consistently: close Minimal's app-list/search destination; keep the Home root stable instead of allowing the Home activity to finish and be recreated.
- [x] Preserve Retro's nested Back stack; Back at Retro home remains at home.
- [x] Document Android-owned notification shade, Quick Settings, lock screen and authentication boundaries.
- [ ] Validate edge Back, top-edge notification shade, Quick Settings, lock/unlock, Home and Recents on Nothing Phone (2) in all three modes.
- [ ] Verify system gestures with both gesture navigation and three-button navigation; document any Nothing OS-specific exception.

WENOVA does not implement a custom lock screen, notification shade or Quick Settings panel. Android/Nothing OS remains the source of truth for system notifications and device authentication. The existing Retro immersive status-bar treatment may require revealing transient system bars before expanding the notification shade.
