# WENOVA — Current and target architecture

This document separates the code that exists today from the architecture direction for future features. The target design is not a claim that every layer or module has already been implemented.

## Current implementation

WENOVA is currently a single-module Kotlin Android application using Jetpack Compose and native Android APIs.

| Area | Current implementation |
|---|---|
| Android entry point | `MainActivity`, declared for HOME/DEFAULT and regular LAUNCHER intents |
| Home UI | `HomeScreen` composable; Minimal now has a locale-aware clock/date, text-first favourites, a quiet search row and a list-first app library; Retro bypasses the shared max-width/padding, uses edge-to-edge width, hides only the status bar, preserves the navigation/gesture inset, and keeps Up/Left/OK/Right/Down navigation above the keypad with its dedicated dialler |
| App discovery | `data/AppCatalog`, using PackageManager launcher-activity queries |
| App model | `data/InstalledApp`, package name and display label |
| App launch | PackageManager launch intent from the Home UI; Retro phone-number handoff uses Android ACTION_DIAL and does not place calls directly |
| App shortcuts | `LauncherApps` queries dynamic, manifest and pinned shortcuts for the selected package; launches returned `ShortcutInfo` directly from the long-press menu |
| Package changes | BroadcastReceiver registered for the Home screen lifecycle |
| Preferences | `data/LauncherPreferences` using Preferences DataStore |
| Persisted values | Favourite package names/order, app sort mode/custom app order, launcher mode, app drawer grid/list choice, Minimal appearance/gesture settings, system/light/dark theme preference, first-run setup completion, Retro number shortcuts (digits 1–9), Smart dashboard card visibility/order, profiles and optional integrations |
| UI toolkit | Jetpack Compose and Material 3 |
| Search ranking | Pure Kotlin relevance ranking over the in-memory app catalogue; no network or persistence |
| Tests | JVM unit tests for app matching, search ranking, favourites ordering and ranked T9/app sorting |
| CI | GitHub Actions on merged pull requests targeting `main`; unit tests, debug APK assembly and artifact upload |

The current app does not yet use separate Gradle modules, a ViewModel/repository layer or Room. Profiles and native widget hosting are implemented in the existing single-module application. Keep changes proportionate to the current MVP; introduce abstractions when they reduce real complexity.

## Technology direction

- Kotlin and Android SDK.
- Jetpack Compose for custom launcher surfaces.
- Material 3 dynamic color APIs on Android 12+ when the user follows system appearance; brand palettes provide the fallback and forced Light/Dark modes.
- Native Android APIs for HOME integration, package discovery, app launching, widget hosting and media sessions.
- DataStore for simple preferences.
- Room only when structured local data and queries justify a database.
- Gradle for builds; GitHub Actions for CI and APK artifacts.

## System context

```mermaid
flowchart TB
  User[User] --> Home[WENOVA HOME activity]
  Home --> UI[Compose Home UI]
  UI --> Catalog[PackageManager app catalogue]
  UI --> Prefs[Preferences DataStore]
  UI --> Receiver[Lifecycle-scoped package receiver]
  Catalog --> Android[Android framework]
  Receiver --> Android
  UI --> Launch[App launch and system settings intents]
  Launch --> Android
```

The Smart dashboard currently reads local date/time and Android battery broadcasts directly while visible; the optional calendar card reads local Calendar Provider events through a small platform data adapter after READ_CALENDAR permission is granted; native widgets and media sessions are implemented as separate optional platform integrations. Media-session listeners are registered only while the controls dialog is resumed, removed on pause/dismissal, and refreshed when the user returns. The weather card uses Open-Meteo only when enabled and the user enters a city; it does not use device location. Local reminders use DataStore plus inexact AlarmManager notifications. Future incomplete reminders are rescheduled from DataStore after device boot, wall-clock changes and timezone changes. Notification delivery checks Android 13+ runtime permission and the system-level notification-enabled state before posting; reminders remain stored when delivery is unavailable.

## Target logical boundaries

Start with a small application. Split Gradle modules only when ownership or build complexity justifies it.

| Boundary | Responsibility |
|---|---|
| app | Application, HOME activity, dependency wiring |
| launcher-ui | Home surfaces, app drawer, search UI and settings UI |
| launcher-domain | App, favourite, profile and mode models; use cases |
| launcher-data | Package catalogue adapter and local persistence |
| launcher-platform | Android-specific adapters: intents, widgets, media, permissions |
| design-system | Tokens, typography, components, icons and motion |

These are proposed logical boundaries; they do not all need to become separate Gradle modules.

## Core domain concepts

Currently implemented:
- **InstalledApp:** package name and display label.
- **LauncherMode:** Minimal, Flow, Retro and Smart.
- **ThemeMode:** System, Light or Dark appearance preference; System uses Android dynamic colors on Android 12+ and brand palettes on older versions.
- **First-run setup:** completion flag and selected launcher mode are stored in Preferences DataStore; the Android Home role remains user-controlled.

Current domain concepts and persistence responsibilities:
- **Favourite:** package identifier plus user-defined ordering, persisted as a compact package-name sequence in Preferences DataStore.
- **App ordering:** installed package identifiers in a user-defined sequence, with alphabetical fallback for newly installed apps.
- **DashboardCard:** the Smart dashboard uses stable IDs (`day`, `battery`, `favorites`, optional `calendar`, `reminders` and `focus`) and persists visible-card order in Preferences DataStore; rendering remains in the Home UI for the MVP.
- **Profile:** named presentation configuration and active mode.

Do not persist transient Android objects such as Activity, Context, Drawable or Intent instances. Persist stable identifiers and reconstruct platform objects when needed.

## App discovery and package visibility

Use Android's PackageManager and current package visibility rules. The current manifest declares a query for MAIN/LAUNCHER activities. Review Google Play's package visibility policy before publishing; do not assume unrestricted package enumeration is permitted.

Package changes are observed while the Home screen is active and trigger a catalogue reload. Handle apps that become unavailable between listing and launch.

## Android HOME integration

- Declare the activity with the HOME/DEFAULT intent filter and a regular LAUNCHER entry.
- Follow current Android requirements for exported state and launcher activity behavior.
- Let Android present the system's Home selection experience.
- Do not attempt to replace system UI surfaces that third-party launchers cannot control.
- Test gesture navigation, three-button navigation, task switching and device restart.

## Persistence strategy

| Data | Current or target storage |
|---|---|
| Mode, grid/list choice, appearance mode and simple preferences | DataStore — implemented |
| Favourite package names | DataStore — implemented |
| Favourite ordering | Preferences DataStore — implemented; accessible move controls in Minimal mode |
| App sort mode and custom app ordering | Preferences DataStore — implemented for Flow and the app drawer |
| Smart dashboard card visibility/order | Preferences DataStore — implemented for initial cards |
| Profiles | DataStore — implemented (initial) |
| Cached app metadata | In-memory catalogue — current approach |
| Dashboard history | Avoid unless a user-facing feature requires it |
| Weather city | Preferences DataStore — implemented; manually entered city name only, no location permission |
| Focus session state | DataStore — implemented; selected duration, remaining time and end timestamp |

## UI state flow

The current Home composable collects DataStore flows and owns screen-local state. As the app grows, move longer-lived state and business logic into ViewModels/repositories where that improves testability and lifecycle clarity.

Avoid putting package scanning, database operations or permission flows inside recomposition paths. The current catalogue reload is dispatched to IO.

## Performance constraints

- Do not scan packages repeatedly on every recomposition.
- Cache icons and labels carefully; invalidate on package updates.
- Keep the Home first frame lightweight.
- Avoid unnecessary wake locks, polling and permanent background services.
- Use lazy lists/grids for large app collections.
- Measure cold start, frame timing, memory and battery on physical devices.

## Testing strategy

Current:
- JVM unit tests for app-label/package-name matching, favourite ordering and ranked T9 search.

Implemented test coverage includes JVM tests for app matching, search ranking, favourite ordering, T9 matching, app sorting and responsive clock sizing, with additional focused unit coverage for reminder scheduling. Still planned: instrumentation tests for HOME role/package discovery/app launch, Compose UI tests for mode switching/search/favourites/large fonts, and a recorded manual device matrix for Android versions, navigation modes, foldable/large screens and OEM behavior.


## Implemented Minimal presentation

The first LightOS-inspired runtime slice is implemented inside the existing `HomeScreen` rather than a new activity or mode. Minimal reuses the shared PackageManager catalogue, ranked search, favourite package/order flows, launch intents, contextual app actions, package-change receiver and DataStore preferences.

Minimal's default app-library presentation is a text-only list. Its existing shared grid/list preference is interpreted so Minimal defaults to list while Flow retains its existing grid default. The optional Minimal grid continues to use the existing icon-size and compact-spacing preferences; app labels remain visible. This is a presentation change only; it does not change app discovery, package identity or stored favourite data.


## Minimal search navigation behavior

Minimal search results and the All apps catalogue start at the first result after a query, destination or list/grid presentation change. The empty-search-result state offers a visible recovery action. Clearing the query retains input focus and requests the software keyboard, reducing the steps needed to try another search. The app catalogue remains local and uses the existing shared ranking function.

## Four-mode runtime boundary

The application has four presentation modes—Minimal, Flow, Retro and Smart—inside one Android HOME application. They share the installed-app catalogue, launch behavior and local preference store. LightOS-inspired Minimal is a redesign of the Minimal presentation, not a fifth mode or a separate activity. Keep mode-specific interaction state scoped to its screen while shared user data (notably favourites and launcher preferences) remains consistent across modes.

The current architecture is intentionally a single-module Compose implementation. Do not describe proposed ViewModel/repository/domain layers as existing code until they are introduced and tested.
