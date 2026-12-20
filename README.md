# WENOVA

<p align="center">
  <img src="docs/assets/wenova-hero.svg" alt="WENOVA — Your phone. Your experience." width="100%" />
</p>
<p align="center"><strong>A customizable native Android launcher combining minimalism, fast app discovery, retro interaction and useful intelligence.</strong></p>
<p align="center"><em>Your phone. Your experience.</em></p>

> **Project status:** Installable native Android launcher with three implemented presentation modes (Minimal, Retro and Smart) and shared app discovery, favourites, settings, profiles and backup/restore. Core functionality is present at an initial level; comprehensive device/accessibility validation and release hardening remain outstanding.

## The idea

WENOVA combines three complementary launcher philosophies in one native Android application:

- **Minimal** — a calm home screen centred on favourites.
- **Retro** — keypad-inspired interaction, T9 search and nostalgic visual themes.
- **Smart** — a configurable dashboard for useful daily information.

These are three modes of one launcher, backed by shared app discovery, favourites and preferences.

<p align="center"><img src="docs/assets/modes-overview.svg" alt="WENOVA's three visual modes" width="100%" /></p>

## Current implementation

The current Android app includes:

- Native Android HOME activity and regular app-launcher entry.
- Launchable-app discovery through PackageManager, using the declared launcher-activity query.
- App icon and label display, plus app launching.
- Three presentation modes with a deliberately quiet shared header; Minimal keeps the focus on favourites and app discovery, Retro on T9 search and Smart on useful daily information.
- A single Settings entry keeps mode selection, appearance, profiles, widgets, media controls and backup out of the everyday home surface.
- Retro provides a feature-phone experience: an upper display changes between Home, Menu, app lists and T9 results while a fixed keypad/control deck remains visible below. It includes T9 search, explicit result selection, contextual app actions and persistent long-press shortcuts on digits 1–9.
- Adaptive app grid and vertical list views, with a compact alphabet rail that preserves the full-width app catalogue on narrow screens. Retro keypad buttons use bounded responsive heights rather than expanding to fill unused screen space.
- Local search by app label and package name, ranked by exact match, label prefix, word prefix, package prefix and substring relevance; includes an accessible search label and keyboard Search action.
- Minimal keeps app discovery direct, with a text-first home and a dedicated All apps destination; Retro keypad spacing adapts to shorter displays.
- Retro mode with an offline T9 keypad for app-label prefix matching and explicit result selection.
- Smart dashboard with live time/date, battery status, favourite-app shortcuts, an optional read-only calendar card, a local reminders card, an offline focus timer and an optional city-based weather card; visibility and ordering are customizable and persisted locally. Weather is opt-in, uses Open-Meteo and does not request device location. Calendar access is requested only when the user enables that card.
- A–Z rail that jumps to the first matching app initial.
- Native Android widget host: browse installed widget providers, complete Android binding/configuration flows, display interactive widgets and remove them from the WIDGETS panel. Widget instances remain local to this device.
- Media controls for active music/podcast sessions: track, artist, source app, playback state and previous/play/pause/next controls. Requires the user to enable WENOVA in Android Notification access; WENOVA does not inspect notification content or play audio itself.
- Long-press actions to toggle favourites, open Android App info, or request uninstall through Android.
- Persistent favourites and custom favourite order, mode selection, grid/list preference, Minimal appearance/gesture settings, Smart card layout and up to 12 named launcher profiles using Preferences DataStore.
- Minimal customization for icon size, spacing and label visibility, plus configurable swipe-up and swipe-down home gestures.
- Package-added, package-removed, package-replaced and package-changed refresh handling while the Home screen is active.
- Initial accessibility improvements for large text, scrollable settings dialogs, larger A–Z navigation targets and spoken alphabet-rail labels.
- Global Appearance setting with Follow device, Light and Dark choices; Android 12+ uses wallpaper-derived Material You colors in Follow device mode.
- First-run setup introduces all three modes, lets users choose their starting experience and links directly to Android's default Home app settings.
- GitHub Actions workflow for JVM unit tests, versioned debug APKs and optional persistently signed release APKs.

The app catalogue is refreshed on launcher screen entry and after supported package broadcasts. The broadcast receiver is scoped to the active Home screen; WENOVA does not run a permanent background service for this.

## Remaining work

- Additional Retro themes and richer per-mode motion treatments.
- Duplicate and reorder saved launcher profiles.
- Advanced onboarding and guided customization.
- Android icon-pack support and advanced per-mode customization.
- Usage insights (subject to Android permission and policy review).
- Comprehensive TalkBack, large-font, OEM and physical-device validation.
- Performance/battery profiling, licence, privacy/policy review, release signing and distribution decisions.

Retro now includes persistent long-press number shortcuts (1–9), contextual app actions and stale-assignment cleanup. See [the roadmap](docs/ROADMAP.md), [feature specification](docs/FEATURES.md) and [implementation status](docs/IMPLEMENTATION_STATUS.md) for the consolidated completion matrix.

## Build and install

See [Android development setup](docs/ANDROID_SETUP.md) for requirements, Android Studio setup, Home selection and device validation.

The GitHub Actions workflow runs only after a pull request targeting `main` is closed as merged. It runs JVM unit tests, assembles a versioned debug APK and uploads it as `wenova-debug-apk`. When persistent release-signing secrets are configured, it also assembles and uploads a signed release APK as `wenova-release-apk`. See [Android setup](docs/ANDROID_SETUP.md) for signing and in-place upgrade requirements. There are intentionally no pre-merge Android CI checks.

## Product principles

1. **Native first:** build for Android, not a web page wrapped in an APK.
2. **Fast by default:** app launch and search should feel immediate.
3. **User-controlled:** no forced automation, account or cloud dependency.
4. **Offline-first:** core launcher features work without an internet connection.
5. **Accessible:** respect system font scaling, contrast, touch targets and TalkBack.
6. **Composable:** modes share app discovery, settings and favourite state.
7. **Honest privacy:** request permissions only when a feature needs them; explain why.

## Documentation

| Document | Purpose |
|---|---|
| [Product vision](docs/PRODUCT_VISION.md) | Audience, problem, positioning and product principles |
| [Feature specification](docs/FEATURES.md) | Intended scope, implementation status and acceptance criteria |
| [Architecture](docs/ARCHITECTURE.md) | Current code structure and target architecture |
| [Design system](docs/DESIGN_SYSTEM.md) | Visual language, mode concepts, motion and accessibility |
| [Roadmap](docs/ROADMAP.md) | Milestones, priorities and definition of done |
| [Implementation status](docs/IMPLEMENTATION_STATUS.md) | Consolidated implemented features, remaining work, validation and release gates |
| [Technical decisions](docs/DECISIONS.md) | Accepted choices, trade-offs and open questions |
| [App drawer](docs/APP_DRAWER.md) | Implemented app discovery and navigation behavior |
| [Android setup](docs/ANDROID_SETUP.md) | Build, install and device validation |
| [Contributing](CONTRIBUTING.md) | Development workflow and contribution expectations |

## License

The repository's project license has not yet been selected. Until a license is added, do not assume the source or design assets are licensed for reuse. Third-party components retain their own licenses and notices.


## Responsive layouts

WENOVA adapts its home surface to compact phones, standard phones and wider displays. The shared header stays intentionally compact with a single Settings entry; mode selection and secondary tools live inside Settings. Content gutters and app-grid sizing adapt to available width; Minimal home favourites use a text-first vertical list; its optional app-library grid remains adaptive rather than fixed to three columns. The app library continues to use adaptive grid cells and a scrollable list option. Dialogs use Material 3's bounded dialog sizing. Physical validation is still required for landscape, split-screen, foldables and Android font scaling.

## Three-mode status

All three modes have initial runtime implementations. LightOS-inspired design applies to Minimal only; it is not a fifth mode. The [implementation status](docs/IMPLEMENTATION_STATUS.md) separates implemented behavior from optional enhancements and validation that still requires real Android devices.
