# WENOVA — Roadmap

This roadmap tracks implementation outcomes, not calendar promises. A checked item means an initial implementation exists; it does not imply full device, accessibility or release validation.

## Milestone 0 — Product and repository foundation

- [x] Establish product name and repository.
- [x] Document product vision, features, architecture and design direction.
- [x] Define initial roadmap and decision log.
- [ ] Select project license after deciding source and asset reuse policy.
- [x] Create Android project scaffold and CI.

**Exit criteria:** repository conventions and a reproducible Android build exist. CI build history and artifact availability should be checked before each release.

## Milestone 1 — Launcher shell (P0)

- [x] HOME activity and system default-launcher selection flow.
- [x] Installed-app catalogue using PackageManager.
- [x] App icon/label rendering.
- [x] Launch selected apps.
- [x] Basic home surface and favourites.
- [x] Persist favourites and mode preference.
- [x] Handle app install/uninstall/update package broadcasts while the Home screen is active.

**Remaining validation:** physical-device Home navigation, package event behavior across OEMs and process recreation.

## Milestone 2 — Search and core navigation (P1)

- [x] App-label and package-name search with deterministic relevance ranking (exact, prefix, word-prefix, package-prefix, substring).
- [x] Adaptive app drawer grid.
- [x] Alphabetical tap-to-jump navigation.
- [x] Long-press app actions (favourite toggle, App info, uninstall request).
- [x] Show and launch app-published Android shortcuts from the long-press menu when the system exposes them to WENOVA.
- [x] Persist grid/list preference across restarts.
- [x] Minimal-mode swipe-up to All apps and swipe-down to focus search, with independent local toggles.
- [x] Initial accessibility and large-text improvements: scrollable settings dialogs, larger alphabet-rail targets and labels that can use additional lines.
- [ ] Full TalkBack, large-font and physical-device audit.
- [x] Initial adaptive layout pass: responsive content gutters, compact-safe header actions, adaptive Minimal favourites and width-aware app grid.
- [x] Persist custom favourite order and accessible Move up/Move down management in Minimal mode.
- [x] Direct drag-and-drop favourite sorting in Minimal's Manage dialog; accessible move controls remain available.
- [x] Custom app sorting in Minimal's app library (A–Z, Z–A and persisted custom order with accessible move controls).

**Exit criteria:** app discovery is fast, predictable and accessible.

- [x] Minimal appearance settings: icon size, compact spacing and app-label visibility, persisted in DataStore.

## Milestone 3 — Three modes

- [x] Minimal mode (initial favourites-focused surface).
- [x] Retro keypad mode (initial keypad and app results).
- [x] Refine Retro control deck: Up / Left / OK / Right / Down order, actionable upper soft-key hints, CALL/END actions and uniform numeric-key sizing.
- [x] Add a dedicated Retro in-app dialler with independent number entry, contact-picker handoff and Android ACTION_DIAL integration.
- [x] Give Retro an immersive full-width layout, hide the status bar while active, preserve the navigation/gesture inset and restore system bars in other modes.
- [x] T9 search (offline label-prefix matching; refinement and device validation remain).
- [x] Smart dashboard shell (time/date, battery and favourite shortcuts).
- [x] Smart card visibility, ordering and reset controls with DataStore persistence.
- [x] Mode switching without losing shared favourites.

**Exit criteria:** each mode is recognizable and functional, with shared favourites and preferences.

## Milestone 3A — Native experience polish (P1)

- [x] Persist System, Light and Dark appearance choices.
- [x] Follow Android wallpaper-derived Material You colors on Android 12+ when System appearance is selected.
- [x] Match status and navigation bar icon contrast to the active appearance.
- [x] First-run setup introduces the three modes, saves a starting mode and links to Android Home settings.
- [ ] Expand onboarding with optional guided customization after real-user feedback.
- [x] Add restrained native content transitions and subtle haptic feedback for mode switching and Retro keypad input; verify feel and reduced-motion behavior on device.
- [ ] Validate appearance behavior on Nothing OS and other Android OEMs.

**Exit criteria:** WENOVA respects device appearance by default, remains readable in forced light/dark modes, and feels consistent with Android system surfaces.

## Milestone 3B — Visual identity and mode refinement (P1)

- [x] Establish a stronger WENOVA header hierarchy.
- [x] Add a consistent visual foundation across all three experiences; the later simplified-home pass removes the persistent identity strip.
- [x] Replace the generic search field with a soft-surface search control and clear action.
- [x] Introduce tonal app-icon tiles and refine light/dark neutral surface palettes.
- [x] First Minimal redesign: spacious favourites grid, helpful empty state and app-library action (historical first pass; superseded by the later LightOS-inspired text-first Minimal home).
- [x] First Retro visual redesign: dedicated LCD terminal panel, monospaced readout, tactile high-contrast keypad and physical-keyboard guidance.
- [x] Consolidate Retro Up, Down, Left, Right and OK controls into one equal-width horizontal row with consistent button height.
- [x] Recompose Smart with a time-led greeting, date context, clearer time hero, battery status and progress treatment while preserving optional card order and settings.
- [x] Add restrained content-size transitions and subtle system haptic feedback for mode switching and Retro keypad input; Android animator scale can suppress motion.
- [ ] Capture real device screenshots for all three modes and validate on Nothing Phone (2).
- [x] Strengthen Smart's primary/supporting card elevation hierarchy.
- [x] Improve Minimal favourite-tile contrast, touch feedback and launch semantics; enlarge Retro keypad targets and distinguish action keys.
- [x] Give Minimal's app library an accessible app-search label and IME Search action.
- [x] Keep app catalogue content full-width beside the alphabet rail; constrain the rail so it cannot crowd the app list on narrow phones.
- [x] Bound Retro keypad keys to consistent responsive heights so the complete keypad remains compact and usable.
- [x] Adapt Retro keypad row spacing and minimum key height to shorter displays without dropping below accessible touch-target sizing.
- [ ] Refine each mode's typography, surface hierarchy and motion after reviewing physical-device screenshots.

**Exit criteria:** each mode has a recognizable visual identity, consistent component quality, accessible contrast and verified physical-device layouts.

- [x] Simplify the shared home header to the WENOVA wordmark and one Settings entry; move mode selection, profiles, widgets, media controls, appearance and backup into Settings.
- [x] Replace Retro's intermediate Launcher Settings popup with searchable, grouped inline settings in the upper display; retain dedicated child surfaces only for complex management tasks.
- [x] Remove persistent mode identity/explanatory copy and reduce redundant helper text across the home modes.
- [x] Add a prominent Retro OPEN action for the best live T9 match while preserving direct result taps and physical-keyboard Enter.

## Milestone 4 — Integrations

- [x] Initial native Android widget hosting: browse installed widget providers, request Android binding approval when needed, run provider configuration activities, display hosted widgets and remove them.
- [x] Initial media-session controls: discover active Android media sessions through the user-enabled notification-listener access and expose play/pause, previous/next, track, artist, source app and playback state.
- [x] Optional read-only calendar card for upcoming on-device events (runtime permission requested only when enabled).
- [x] Local reminders card with create, edit, complete and delete; DataStore persistence and optional notifications.
- [x] Optional Smart weather card using Open-Meteo, manual city entry and no location permission; disabled by default.
- [x] Battery information card (live status while dashboard is visible).
- [x] Initial named launcher profiles: save, apply, rename and delete up to 12 local presentation presets; profile settings are included in settings backup/restore.
- [x] Versioned local backup/restore for launcher preferences using Android's document picker; import is validated and requires confirmation.

**Exit criteria:** integrations are optional, permission-transparent and do not harm Home reliability. Native widget hosting is an initial implementation; provider compatibility, resize behavior, rotation and long-running host lifecycle still need physical-device validation. Widget instances are local and are not included in JSON settings backups. Media controls require the user to explicitly enable WENOVA in Android Notification access; WENOVA uses this only to discover media sessions and send transport commands, and does not inspect notification content. Session behavior varies by player and must be validated on-device.

## Milestone 5A — Focus Delay (P1)

A user-controlled pause before WENOVA launches selected apps, intended to interrupt automatic opening of games and social-media/entertainment apps without blocking them.

- [x] Add a master Focus Delay enable/disable switch in Settings; disabling preserves the user's configuration.
- [x] Default delay: 5 seconds; configurable choices: 3, 5, 10 or 15 seconds.
- [x] Let users select individual installed apps, search the app list and add editable suggested groups (Social, Games and Entertainment). Suggestions use Android categories where available plus app-name/package hints.
- [x] Show a themed countdown with the app name and remaining time, Cancel and optional immediate Open now.
- [x] Automatically launch when the countdown reaches zero; immediate bypass is configurable and enabled by default.
- [x] Apply through the shared launch handler in Minimal, Retro and Smart, including favourites, search, app lists, recent apps, app-published shortcuts and Retro numeric shortcuts.
- [x] Keep all apps unselected by default; essential apps are never preselected and users may explicitly select any installed app.
- [x] Persist settings locally and include them in existing JSON backup/restore. Older version-1 backups remain compatible; no account or network dependency is added.
- [x] Remove selections for apps no longer installed; replacing a pending countdown cancels the previous pending launch, and cancelling never launches the app.
- [x] Document the scope: only launches routed through WENOVA can be delayed. Notifications, other launchers and other apps are outside scope; no Accessibility Service, persistent overlay or background service is introduced.
- [x] Add JVM tests for supported durations and selected-app gating.
- [x] Add Compose UI coverage for countdown cancellation, immediate bypass visibility/action and Retro-specific presentation; run it on an Android emulator in post-merge CI.
- [x] Expose the remaining time as an explicit TalkBack description (for example, “4 seconds remaining”) without announcing every one-second tick as a live-region update.
- [ ] Complete accessibility, reduced-motion and Nothing Phone (2) validation.

**Acceptance criteria:** with Focus Delay enabled, selected apps launched through any WENOVA mode show the configured pause and then open automatically unless cancelled. Unselected apps and all apps when the master switch is off launch normally. The behavior is local, transparent and does not claim system-wide app blocking.

## Milestone 5 — Wellbeing and release readiness

- [x] Offline Smart focus-session card with 15/25/45/60-minute presets, pause/resume/reset and persisted countdown state.
- [ ] Usage insights feasibility and permission review.
- [ ] Performance and battery profiling.
- [x] Initial GitHub Actions debug APK build and unit-test workflow configuration.
- [ ] Verify a fresh post-merge main-branch CI run passes unit tests, Compose UI tests and debug APK artifact upload. Pre-merge CI is intentionally disabled by project decision.
- [x] Separate Linux unit-test/debug-APK work from emulator-based Compose UI tests.
- [x] Move Compose UI tests to the macOS 14 hosted runner to use native hardware virtualization instead of Linux TCG; the previous TCG run booted very slowly and then lost ADB/system-service communication.
- [x] Fix the unsupported Compose test assertion in PR #73; the remaining CI failure is emulator infrastructure, not test compilation.
- [x] Add ADB/device/logcat diagnostics for future UI-test failures.
- [ ] Compatibility testing across Android versions and OEMs.
- [ ] Complete TalkBack and large-font validation on physical devices; app tile state, keypad labels and narrow-window dialog/action layouts have received initial improvements, but the audit is not complete.
- [ ] Privacy policy and Play Store policy review if publishing.
- [ ] Release signing and distribution setup.

**Exit criteria:** release candidate passes documented functional, accessibility, compatibility and performance checks.

## Definition of done

A feature is complete only when:
- Its behavior and limitations are documented.
- Loading, empty, error and permission-denied states are handled.
- Unit/UI tests cover meaningful behavior.
- It works after process recreation.
- Accessibility semantics are present.
- It does not introduce avoidable network or background work.
- Documentation and screenshots reflect the actual implementation.
- Relevant physical-device behavior has been validated or clearly marked unverified.

## Next engineering tasks

1. Validate all three modes on Nothing Phone (2), including Minimal empty/short/long favourites, Minimal app-library search and sorting, Retro T9/assigned digits, and Smart cards/integrations.
2. Validate responsive layouts at 320/360/393/600/840+ dp widths, portrait/landscape, split-screen, foldable posture changes and 1.0×–2.0× font scales; refine any clipping found.
3. Validate app shortcuts on Nothing Phone (2) after setting WENOVA as the default launcher; compare apps with and without published shortcuts and confirm fallback actions remain available.
3. Install the latest debug APK on the Nothing Phone (2) and validate first-run setup, mode selection and default Home settings hand-off.
4. Validate Home selection, package broadcasts, Minimal customization/gestures and grid/list persistence on a physical device.
5. Validate custom app sorting and ordering persistence after package install/uninstall and process recreation.
6. Validate redesigned Retro mode on physical devices, including LCD contrast in sunlight/dark rooms, external keyboards, keypad focus, haptic intensity and accessibility.
7. Validate local reminder notification delivery, permission denial and reboot behavior on physical devices.
8. Validate focus timer persistence and countdown accuracy across app backgrounding, process recreation and device time changes.
9. Validate optional weather card with no network, invalid city, refresh and city changes.
10. Verify all three modes and dialogs at Android font scales of 1.0×, 1.3×, 1.5× and 2.0×; confirm no clipped actions or unreadable app names.
11. Complete TalkBack navigation checks for app discovery, alphabet navigation, dashboard customization and reorder actions.
12. Test backup export/import across devices or clean installs, including malformed and unsupported backup files.

## Retro Feature Phone Mode

The detailed product specification and phased implementation plan live in [RETRO_FEATURE_PHONE_MODE.md](RETRO_FEATURE_PHONE_MODE.md). It defines the persistent upper display/lower keypad layout, clickable upper soft-key hints, dedicated dialler and contact-picker handoff, predictive T9 digit-signature matching, WENOVA-launched Recent Apps, number shortcuts, visual tokens, accessibility, responsive behaviour and release acceptance criteria. Treat it as the source of truth for the Retro redesign. The persistent display/control-deck shell, initial menu navigation and horizontal navigation-control row are merged. T9 selection, keypad interaction and screen behavior are present in the current implementation; remaining work is validation and refinement, not an unstarted feature foundation. Physical-device and accessibility validation remain separate release gates. Device validation is tracked separately and is not claimed without physical-device evidence.


### Retro feature-phone implementation status

- [x] Phase 0 — shared Retro screen foundation and responsive constraints (device validation remains open).
- [x] Phase 1 — persistent upper display, fixed keypad and MENU / OK / BACK control deck.
- [x] Phase 2 — main menu, screen navigation and Back-stack behavior.
- [x] Phase 3 — predictive T9 selection and explicit launch; physical keyboard behavior still requires device validation.
- [x] Phase 4 — contextual app actions and configurable persistent number shortcuts (digits 1–9); stale assignments are cleared when apps disappear.
- [ ] Phase 5 — accessibility, visual polish and Nothing Phone (2) validation.

The Retro shell, menu/navigation surfaces, T9 search, explicit launch, horizontal navigation controls, dedicated number-entry dialler, contact-picker handoff, contextual app actions, persistent number shortcuts and immersive full-width/status-bar treatment are implemented. The full accessibility/device audit remains open. Implementation status does not imply OEM or physical-device validation.


## Milestone 3C — LightOS-inspired Minimal home (P1)

**Implementation:** merged into `main`.

- [x] Replace Minimal's tile-first home with a locale-aware clock/date and ordered text-first favourites.
- [x] Simplify Minimal search into an unobtrusive text entry row.
- [x] Make the Minimal app library list-first and remove app icons/card decoration from its default list rows.
- [x] Keep Grid view optional in Minimal's All apps destination.
- [x] Keep Settings accessible without a persistent multi-control header on Minimal.
- [x] Reuse existing app discovery, search ranking, favourites, package refresh, contextual actions and DataStore.
- [ ] Confirm the latest post-merge Android CI run is green across both Linux build and macOS emulator jobs; merge-only CI is intentional and does not provide pre-merge checks.
- [ ] Verify compact/standard/large layouts, landscape, split-screen and 1.0×–2.0× font scales.
- [ ] Validate keyboard focus, search selection, gestures, Back behavior and return-from-app behavior on a physical device.
- [ ] Complete Minimal, Retro and Smart regression checks.

**Exit criteria:** Minimal feels like a quiet, native-feeling text-first launcher without losing access to installed apps or existing management features. Do not claim physical-device validation until it has actually been performed.


### Milestone 3D — Minimal search and navigation polish (P1)

**Implementation:** merged into `main`

- [x] Reset Minimal search/app-library result scroll position when query or destination changes.
- [x] Add an actionable no-results state with Clear search.
- [x] Keep the search field focused and keyboard available after clearing a query.
- [x] Add a direct return-to-Home action for an empty app library.
- [x] Preserve existing search ranking and installed-app-only scope.
- [ ] Verify CI, IME and keyboard behavior on physical Android devices.
- [ ] Validate TalkBack announcement order and large font scales.
- [ ] Recheck Minimal, Retro and Smart for regressions.

**Exit criteria:** a user can search, recover from a misspelling and browse the app library without losing their place or needing to guess what to do next.

### Milestone 3E — Minimal responsive typography safeguard (P1)

**Implementation:** merged into `main`

- [x] Size the Minimal clock against available window width and Android font scale.
- [x] Keep the clock on one line in compact windows.
- [x] Add unit coverage for compact, standard and larger-font sizing.
- [ ] Verify clock rendering on physical devices at 1.0×, 1.3×, 1.5× and 2.0× font scales.
- [ ] Validate landscape, split-screen and foldable window changes.
- [ ] Complete TalkBack and three-mode regression checks.

**Exit criteria:** the Minimal clock remains readable without horizontal clipping across supported window sizes and system text settings.


## Project-wide quality completion pass

This section separates work that can be implemented and tested in the repository from work that requires a real Android device, a release account or a product/legal decision.

### Implemented in the quality-hardening pass
- [x] Restore future, incomplete local reminder alarms after device reboot.
- [x] Recalculate reminder alarms after system time or timezone changes.
- [x] Avoid attempting notification delivery when Android 13+ notification permission is absent or notifications are disabled at system level.
- [x] Add unit coverage for future, completed, due-now and overdue reminder scheduling decisions.
- [x] Keep reminder scheduling inexact and battery-conscious; no exact-alarm permission or persistent background service is introduced.

### Still requires physical-device validation
- [ ] TalkBack traversal and action announcements across Minimal, Retro and Smart.
- [ ] Font scales 1.0×, 1.3×, 1.5× and 2.0× at 320/360/393/600/840+ dp widths.
- [ ] Portrait, landscape, split-screen, foldable posture changes and safe-inset behavior.
- [ ] Nothing Phone (2) validation for Home role, package changes, app shortcuts, keypad/external keyboard, widgets, media sessions, notifications and reboot recovery.
- [ ] Performance, cold-start, frame-time, memory and battery measurements on representative hardware.
- [ ] Verify a clean main-branch CI run and retain the resulting debug APK as a test artifact.

### Release decisions / external setup
- [ ] Choose and add a project license after confirming source and asset reuse policy.
- [ ] Decide whether to publish; if yes, complete privacy disclosure and Google Play policy review, including package visibility and notification/calendar access.
- [ ] Configure release signing and a distribution channel. Do not commit signing keys or passwords.
- [ ] Conduct a small external-user test before adding optional onboarding complexity or usage-insights permissions.

### Exit rule
Do not mark a device, policy or release item complete from source inspection alone. Attach the tested device/Android version, font scale, window size, result and any known limitation to the relevant release checklist.

## Three-mode completion rule

Minimal, Retro and Smart each have an initial implementation in the repository. LightOS-inspired behavior is the design direction for Minimal. A mode's initial implementation checkbox does not close its device, accessibility, compatibility or release-validation work. Use [IMPLEMENTATION_STATUS.md](IMPLEMENTATION_STATUS.md) as the consolidated status source.


## Retro adaptive display refinement

- [x] Remove redundant outer screen margins and let the display occupy the remaining vertical space.
- [x] Size the keypad and navigation deck by their required control heights rather than proportional screen weights.
- [x] Hide the numeric keypad automatically on All Apps and provide an accessible header toggle to show it again.
- [x] Rename the Retro app-search destination to Find while preserving T9 and numeric matching behavior.
- [ ] Validate spacing, keypad toggle reachability and list scrolling on Nothing Phone (2), including compact-height and landscape windows.


## Milestone 3F — Retro pixel-era visual identity

- [x] Give the LCD display a crisp, squared frame and restrained accent outline.
- [x] Use boxier selection rows with a clear selected-state border.
- [x] Refine navigation, CALL/END and numeric keys with compact corners and subtle outlines.
- [x] Preserve existing keypad dimensions, responsive behavior, contrast palettes and accessible touch targets.
- [ ] Validate the visual treatment on Nothing Phone (2), including sunlight readability, dark-room contrast and large text.
- [ ] Decide whether to add a persistent Classic Pixel / Clean Retro preference after device review.
- [x] Add independent Retro key sound and vibration controls; sound defaults off, vibration defaults on, and both persist locally.
- [ ] Validate sound-effect settings, silent/vibrate behavior, haptic strength and repeated-key comfort on Nothing Phone (2).

This milestone changes visual styling only. It does not change app navigation, keypad visibility rules, number shortcuts, dialler behavior, status-bar handling or media-session behavior.


## Milestone 3G — Retro motion refinement

- [x] Animate keypad reveal/hide with a short vertical expand/collapse and fade.
- [x] Animate selected menu/app row color changes.
- [x] Keep T9 results updating in place without full-screen transitions.
- [x] Preserve keypad dimensions, shortcuts, focus and navigation behavior.
- [ ] Validate transition feel, interruption, reduced-motion behavior and frame pacing on Nothing Phone (2).
- [ ] Consider broader page transitions only after physical-device review.

## Milestone 3I — Retro Now Playing

- [x] Add a dedicated Menu → Now Playing destination in Retro.
- [x] Show available artwork, title, artist/album, source app and playback state from Android media sessions.
- [x] Add Previous, Play/Pause and Next controls, respecting actions advertised by the media app.
- [x] Explain and link to Android Notification access when permission is not granted; no silent permission prompt.
- [x] Keep session listeners scoped to the visible, resumed Now Playing screen.
- [x] Reuse Android playback controls; no in-launcher player, streaming service, audio storage or additional permission.
- [ ] Validate multiple media providers, access grant/revoke, artwork variants, Bluetooth/headphones and playback handoff on Nothing Phone (2).

## Milestone 3H — Retro sound and haptic feedback

- [x] Add independent Key sounds and Key vibration switches under Settings → Retro Key Feedback.
- [x] Keep sound disabled by default, enable vibration by default for a tactile keypad, and persist both choices locally.
- [x] Use Android system click effects and a short amplitude-controlled vibration pulse; declare only the normal VIBRATE permission, with no audio assets or added dependency.
- [x] Apply feedback to on-screen navigation, soft actions, app rows, keypad and CALL/END controls.
- [ ] Validate Android sound-effect settings, silent/vibrate modes, haptic settings and accessibility on Nothing Phone (2).


## Milestone 3J — Selectable themes and Liquid Glass (P1)

- [x] Introduce an independent theme-style setting alongside System / Light / Dark colour mode.
- [x] Preserve Classic as the default and retain Android dynamic wallpaper colours for Classic + Follow device.
- [x] Add Liquid Glass, AMOLED, Classic Pixel and Soft palettes.
- [x] Persist theme style, include it in backup/restore and saved launcher profiles with a backwards-compatible Classic default.
- [x] Add immediate theme switching under Settings → Appearance.
- [x] Add per-surface glass depth, restrained specular edge highlights and layered translucent treatments to Smart dashboard cards and non-text-only app rows.
- [x] Add compact visual preview swatches for all five theme styles in Appearance settings.
- [x] Animate key theme colour tokens during style/light-dark changes to avoid abrupt palette jumps.
- [ ] Add automated contrast/accessibility coverage; validate transparency and text contrast across wallpapers and light/dark modes.
- [ ] Evaluate true backdrop blur only if a reliable, low-cost Android implementation is available; current glass treatment intentionally avoids per-card blur.
- [ ] Validate all three launcher modes, especially Retro LCD readability, on Nothing Phone (2).

**Design boundary:** Liquid Glass is a visual treatment, not a new launcher mode. It must not alter navigation, app launch behavior, keypad dimensions or accessibility targets. Retro keeps its pixel-era geometry and LCD palette as its identity; theme integration must not flatten it into a generic glass UI.


### Liquid Glass drawing API compatibility fix

- [x] Render the glass highlight and edge using Compose `Path` operations for rectangle, rounded and generic outlines; remove the unavailable `drawOutline` reference.
- [ ] Confirm the merged correction passes post-merge Android CI, including unit tests, macOS hardware-virtualized emulator UI tests and debug APK artifact upload.
