# WENOVA

<p align="center">
  <img src="docs/assets/wenova-hero.svg" alt="WENOVA — Your phone. Your experience." width="100%" />
</p>
<p align="center"><strong>A customizable Android launcher that brings minimalism, fast navigation, retro interaction and useful intelligence into one experience.</strong></p>
<p align="center"><em>Your phone. Your experience.</em></p>

> **Project status:** Early Android implementation. The repository now contains an installable launcher foundation; the four-mode product vision remains a roadmap, not a claim that every mode is complete.

## The idea

WENOVA combines four complementary launcher philosophies in one native Android application:

- **Minimal** — a calm, distraction-conscious home screen.
- **Flow** — fast, one-handed app discovery through a searchable vertical list.
- **Retro** — keypad-inspired interaction, T9 search and nostalgic visual themes.
- **Smart** — a practical dashboard for the day, with glanceable information and shortcuts.

These are four modes of one launcher, backed by shared app discovery, favourites and preferences.

<p align="center"><img src="docs/assets/modes-overview.svg" alt="WENOVA's four visual modes" width="100%" /></p>

## Current implementation

- Native Android HOME activity and regular app launcher entry.
- Installed launchable-app discovery using PackageManager.
- App launching.
- Minimal and Flow presentation modes.
- Local app search.
- Persistent favourites and mode preference using Preferences DataStore.
- GitHub Actions build, unit tests and debug APK artifact.

**Not implemented yet:** Retro/T9, Smart dashboard, widgets, gesture customization, media controls, icon packs, drag-to-reorder favourites and package-change event handling.

## Build and install

See [Android development setup](docs/ANDROID_SETUP.md) for Android Studio setup, default launcher instructions and device validation.

The CI workflow produces an unsigned debug APK named `app-debug.apk` for testing. It is not a Play Store release package.

## Product principles

1. **Native first:** build for Android, not a web page wrapped in an APK.
2. **Fast by default:** app launch and search should feel immediate.
3. **User-controlled:** no forced automation, account or cloud dependency.
4. **Offline-first:** core launcher features work without an internet connection.
5. **Accessible:** respect system font scaling, contrast, touch targets and TalkBack.
6. **Composable:** modes share one app catalogue, settings model and launcher foundation.
7. **Honest privacy:** request permissions only when a feature needs them; explain why.

## Documentation

| Document | Purpose |
|---|---|
| [Product vision](docs/PRODUCT_VISION.md) | Audience, problem, positioning and product principles |
| [Feature specification](docs/FEATURES.md) | Functional scope and acceptance criteria |
| [Architecture](docs/ARCHITECTURE.md) | Android integration and proposed code structure |
| [Design system](docs/DESIGN_SYSTEM.md) | Visual language, modes, motion and accessibility |
| [Roadmap](docs/ROADMAP.md) | Milestones, priorities and definition of done |
| [Technical decisions](docs/DECISIONS.md) | Decisions, trade-offs and open questions |
| [Android setup](docs/ANDROID_SETUP.md) | Build, install and device validation |
| [Contributing](CONTRIBUTING.md) | Development workflow and contribution expectations |

## License

The repository's project license has not yet been selected. Until a license is added, do not assume the source or design assets are licensed for reuse. Third-party components retain their own licenses and notices.
