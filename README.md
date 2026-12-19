# WENOVA

<p align="center">
  <img src="docs/assets/wenova-hero.svg" alt="WENOVA — Your phone. Your experience." width="100%" />
</p>

<p align="center">
  <strong>A customizable Android launcher that brings minimalism, fast navigation, retro interaction and useful intelligence into one experience.</strong>
</p>

<p align="center">
  <em>Your phone. Your experience.</em>
</p>

> **Project status:** Product definition and documentation phase. WENOVA is not yet a functional launcher. Screens, flows and diagrams in this repository are design concepts, not screenshots of a working application.

---

## The idea

WENOVA combines four complementary launcher philosophies in one native Android application:

- **Minimal** — a calm, distraction-conscious home screen inspired by minimalist launchers.
- **Flow** — fast, one-handed app discovery through a searchable vertical list.
- **Retro** — keypad-inspired interaction, T9 search and nostalgic visual themes.
- **Smart** — a practical dashboard for the day, with glanceable information and shortcuts.

These are **four modes of one launcher**, not four separate apps. Users should be able to switch modes without losing their apps, favourites or preferences.

<p align="center">
  <img src="docs/assets/modes-overview.svg" alt="WENOVA's four visual modes: Minimal, Flow, Retro and Smart" width="100%" />
</p>

## Product principles

1. **Native first:** build for Android, not a web page wrapped in an APK.
2. **Fast by default:** app launch and search should feel immediate.
3. **User-controlled:** no forced automation, account or cloud dependency.
4. **Offline-first:** core launcher features work without an internet connection.
5. **Accessible:** respect system font scaling, contrast, touch targets and TalkBack.
6. **Composable:** modes share one app catalogue, settings model and launcher foundation.
7. **Honest privacy:** request permissions only when a feature needs them; explain why.

## Planned capabilities

| Area | Direction |
|---|---|
| Home screen | Clock, date, favourites, shortcuts and optional widgets |
| App discovery | Grid, vertical list, alphabetical index and categories |
| Search | App search first; optional contacts/settings and T9 |
| Personalization | Themes, typography, icon packs, spacing and layouts |
| Interaction | Configurable gestures, long-press actions and shortcuts |
| Smart dashboard | Calendar, reminders, weather and battery cards |
| Music | System media-session controls and track information |
| Wellbeing | Focus sessions, usage insights and user-configured app hiding |
| Profiles | Personal, Work, Minimal, Retro and custom configurations |
| Data | Local preferences, backup and restore |

The detailed scope and release boundaries live in [FEATURES.md](docs/FEATURES.md) and [ROADMAP.md](docs/ROADMAP.md).

## Design direction

WENOVA should feel modern and quiet by default, while allowing expressive retro and high-contrast themes. The visual language is original; reference products are used only as inspiration for interaction patterns.

<p align="center">
  <img src="docs/assets/interaction-flow.svg" alt="Conceptual WENOVA navigation and gesture map" width="100%" />
</p>

Motion is purposeful: quick transitions for navigation, restrained feedback for taps, and reduced-motion support. See [DESIGN_SYSTEM.md](docs/DESIGN_SYSTEM.md) for the motion principles and examples.

## Technical direction

The current preferred direction is:

- **Language:** Kotlin
- **Platform:** Android
- **UI:** Jetpack Compose for suitable custom surfaces, with native Android APIs where launcher integration requires them
- **Persistence:** DataStore for preferences; Room only where structured local data is justified
- **Launcher role:** Android HOME activity and the relevant launcher contracts
- **Build/release:** Gradle and GitHub Actions

We will evaluate Android Launcher3 and existing open-source launcher components before committing to a foundation. Any reused code must be reviewed for its exact license, attribution and compatibility. No upstream project is assumed to be permissively licensed without verification.

Read [ARCHITECTURE.md](docs/ARCHITECTURE.md) for the proposed module boundaries and [DECISIONS.md](docs/DECISIONS.md) for current technical decisions.

## Development status

WENOVA is in the planning stage. The first engineering milestone is a stable, installable launcher shell that can be selected as Android's default Home app, discovers installed apps, launches them, and persists favourites.

- [ ] Repository and Android project scaffold
- [ ] HOME activity and default-launcher flow
- [ ] Installed-app catalogue and app launching
- [ ] Favourites and basic home layout
- [ ] Search and app drawer
- [ ] Four presentation modes
- [ ] Settings, themes and profiles
- [ ] Widgets, media and wellbeing integrations
- [ ] Automated APK build and release

Do not interpret the roadmap as a claim that these features are already implemented.

## Documentation

| Document | Purpose |
|---|---|
| [Product vision](docs/PRODUCT_VISION.md) | Audience, problem, positioning and product principles |
| [Feature specification](docs/FEATURES.md) | Functional scope and acceptance criteria |
| [Architecture](docs/ARCHITECTURE.md) | Android integration and proposed code structure |
| [Design system](docs/DESIGN_SYSTEM.md) | Visual language, modes, motion and accessibility |
| [Roadmap](docs/ROADMAP.md) | Milestones, priorities and definition of done |
| [Technical decisions](docs/DECISIONS.md) | Decisions, trade-offs and open questions |
| [Contributing](CONTRIBUTING.md) | Development workflow and contribution expectations |

## Getting involved

At this stage, the most useful contributions are product feedback, UX reviews, Android launcher research and architecture review. Implementation guidance will be added as the project scaffold lands.

See [CONTRIBUTING.md](CONTRIBUTING.md).

## License

The repository's project license has not yet been selected. Until a license is added, do not assume the source or design assets are licensed for reuse. Third-party components will retain their own licenses and notices.
