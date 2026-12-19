# WENOVA — Technical decision log

This log records accepted implementation choices and unresolved questions. Revisit decisions when implementation or platform testing provides better evidence.

## Accepted decisions

### DEC-001 — Native Android application
**Status:** Implemented direction

Use Kotlin and Android APIs as the foundation. WENOVA is a real HOME application and integrates with Android launcher contracts. Jetpack Compose is used for the current Home UI.

### DEC-002 — One application with four modes
**Status:** Accepted; initial implementations merged

Minimal, Flow, Retro and Smart are presentation modes backed by shared app discovery, favourites and preferences. They are not separate applications. All four have initial runtime implementations. Their remaining work is mode-specific refinement, accessibility checks and physical-device validation—not building the modes from scratch.

### DEC-003 — Offline-first core
**Status:** Accepted

Core Home, app discovery, app launch, favourites and local search do not require network access or account creation. Optional Smart weather uses the network only after the user enables it and enters a city; other local dashboard features remain on-device.

### DEC-004 — Local-first persistence
**Status:** Implemented for current preferences

Preferences DataStore stores favourites and their order, selected mode, appearance, app grid/list and sorting preferences, Minimal settings/gestures, Smart card layout, reminders/focus state, named profiles and Retro digit shortcuts. Calendar events are read on demand from Android's local Calendar Provider only after explicit permission; event data is not uploaded. Cloud sync is not part of the current scope.

### DEC-005 — Upstream code requires license review
**Status:** Accepted

Evaluate Android Launcher3, Lawnchair and other projects as possible references or foundations. Before copying or adapting code, verify the exact repository license, notices, dependencies and compatibility. Keep attribution and license obligations. Do not assume the entire codebase has one license based on a component's license.

### DEC-006 — Focused custom launcher foundation
**Status:** Current implementation; revisit if scope changes

The current repository uses a focused, single-module Kotlin/Compose launcher shell with Android SDK APIs. It is not currently a fork of Launcher3 or another launcher. Reconsider reuse only after a code, maintenance and license audit demonstrates a concrete benefit.

### DEC-007 — Minimum and target Android versions
**Status:** Implemented configuration; validate device coverage

The app module currently uses minSdk 26, compileSdk 35 and targetSdk 35. Revisit these values when Android platform requirements or distribution plans change.

### DEC-008 — Persistence implementation
**Status:** DataStore implemented for simple preferences

Preferences DataStore is used for the launcher's current local settings and lightweight structured state, including profiles, reminders and keypad assignments. Room remains deferred until query complexity, data volume or transactional needs justify a database.

### DEC-013 — Minimal presentation and gestures
**Status:** Initial implementation

Keep first-pass Minimal customization local and lightweight: icon size, compact spacing and label visibility plus two optional vertical gestures. Persist settings with Preferences DataStore. Limit gesture recognition to the collapsed Minimal home surface to avoid competing with app-list scrolling. Revisit gesture affordances after physical-device testing.

### DEC-014 — System-aware appearance
**Status:** Implemented (initial)

Default to **Follow device**. On Android 12 and newer, use the platform's wallpaper-derived dynamic color palette and follow the system light/dark setting. Offer explicit Light and Dark WENOVA brand palettes for users who prefer a fixed appearance. Persist the selection locally in Preferences DataStore. Do not add a network dependency or request permissions for appearance.

### DEC-015 — First-run launcher setup
**Status:** Initial implementation

Show a one-time, skippable welcome after the first preference read. Let users select one of the four existing modes and provide a direct hand-off to Android's Home app settings. Never silently change the default Home app; Android remains the authority and the user makes the selection. Persist only the onboarding completion flag and chosen mode locally. Existing installations see the setup once after upgrading, with their currently saved mode preselected.

## Open decisions

### DEC-009 — Weather provider
**Status:** Initial implementation accepted; provider review remains open

The optional Smart Weather card currently uses Open-Meteo with a manually entered city. It is disabled by default, does not request device location and requires network access. Revisit provider reliability, terms, privacy and rate limits before a production release; weather is not a core launcher dependency.

### DEC-010 — Usage access and app blocking
**Status:** Open

Usage insights may require special user-granted access. True app blocking may require mechanisms unavailable to ordinary launchers. Do not promise hard blocking until a supported, policy-compliant implementation is proven.

### DEC-011 — License and distribution
**Status:** Open

Choose a project license after deciding how original source, artwork and any upstream code will be combined. Third-party assets and dependencies must retain their own terms.

### DEC-012 — UI state architecture
**Status:** Open; keep MVP simple

The current Home composable collects preference flows and owns screen-local state. Introduce ViewModels and repositories when state complexity, testability or lifecycle requirements justify them; avoid architecture for its own sake.

## Build and CI convention

The Android workflow uses JDK 17 and Gradle 8.9. It listens for pull requests closed against `main`, and the build job runs only when the pull request was merged. It checks out the merge commit, runs JVM unit tests, assembles a debug APK and uploads the artifact. Feature-branch pushes and pre-merge pull-request updates do not run Android CI by design; this saves runner usage but removes the pre-merge CI gate.

## Decision review checklist

Before accepting a technical decision, record:
- Context and problem.
- Options considered.
- Chosen approach and why.
- Trade-offs and risks.
- Validation needed.


### DEC-016 — Native app shortcuts in long-press actions
**Status:** Initial implementation

Use Android's `LauncherApps` API to discover up to four enabled dynamic, manifest or pinned shortcuts for the app being long-pressed. Show them ahead of WENOVA's existing favourite, App info and uninstall actions, and launch the selected `ShortcutInfo` directly. Query only while the menu is open; keep discovery on-device, permission-free and best-effort because Android may restrict access until WENOVA is the active Home app. Apps without available shortcuts retain the original menu behavior.

### DEC-017 — LightOS-inspired experience belongs to Minimal
**Status:** Accepted; implemented direction

The LightOS-inspired text-first experience is the design direction for the existing Minimal mode. WENOVA retains exactly four modes: Minimal, Flow, Retro and Smart. Do not add a fifth LightOS mode or duplicate app/favourite state. Reuse the shared catalogue, search and preferences, and keep device/accessibility validation separate from implementation status.
