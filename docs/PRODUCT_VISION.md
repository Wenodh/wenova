# WENOVA — Product vision

## One-line vision

A native Android launcher that lets people choose how their phone feels: calm, fast, playful-retro or context-aware.

## The problem

Most launchers optimize for one interaction model. Some prioritize widgets and grids; others minimize the home screen or focus on search. People often have to choose one philosophy and give up the others.

WENOVA explores a different approach: a shared launcher foundation with distinct presentation modes and a consistent personal configuration.

## Who it is for

- People who want a less distracting home screen.
- People who prefer fast, one-handed app navigation.
- People who enjoy tactile, keypad-inspired retro interaction.
- People who want useful daily information without opening several apps.
- Android enthusiasts who value customization and local control.

## Product promise

**One launcher. Four personalities. Your rules.**

The four intended modes are:

| Mode | Promise | Primary interaction | Current status |
|---|---|---|---|
| Minimal | Reduce visual noise | Locale-aware clock/date, ordered text-first favourites, search and a separate app library | Initial implementation merged; device/accessibility validation pending |
| Flow | Reach apps quickly | Searchable app grid/list, sorting and alphabet rail | Initial implementation merged; visual/device refinement pending |
| Retro | Make interaction playful and deliberate | Feature-phone display, keypad navigation, T9 and persistent digit shortcuts | Initial implementation merged; device/accessibility validation pending |
| Smart | See what matters today | Configurable dashboard with battery, optional calendar, reminders, focus and weather | Initial implementation merged; device/accessibility validation pending |

## Product principles

### 1. The launcher stays a launcher

Launching apps, returning home, handling widgets and respecting Android navigation are foundational. Novelty must not compromise reliability.

### 2. Modes share the same personal data

Favourites, hidden-app choices, app labels and user preferences should not be duplicated per mode unless a setting is explicitly mode-specific.

### 3. Smart does not mean intrusive

Contextual suggestions and schedules must be optional, transparent and locally controllable.

### 4. Offline-first

App discovery, favourites, local search, themes and core home-screen navigation must work offline. Network-backed cards such as weather are optional integrations.

### 5. Accessible by design

Support dynamic font sizes, adequate contrast, keyboard navigation where applicable, TalkBack semantics and Android's reduced-animation preference.

## Non-goals for the first release

- Replacing the Android lock screen.
- Replacing the notification shade, Quick Settings or system status bar.
- Building a full personal assistant.
- Requiring a cloud account or subscription.
- Recreating another launcher's exact branding, artwork or proprietary implementation.
- Guaranteeing system-level app blocking on every Android version.

## Success measures

The first usable release should be judged on:
- Home action reliability and crash-free sessions.
- Time from Home to launching a chosen app.
- Search latency and result relevance.
- Smoothness on the Nothing Phone (2) and a representative range of Android devices.
- Battery impact and background work.
- Accessibility checks and user-reported friction.

These are goals; no performance or accessibility benchmark has been claimed yet.

## Product experience map

```mermaid
flowchart TD
  A[Press Home] --> B{Selected mode}
  B --> C[Minimal]
  B --> D[Flow]
  B --> E[Retro]
  B --> F[Smart]
  C --> G[Shared app catalogue]
  D --> G
  E --> G
  F --> G
  G --> H[Launch app / open shortcut]
  G --> I[Search]
  G --> J[Open Android widget]
  K[Settings and profiles] --> B
```

## Open product questions

- First-run setup recommends Flow by default while letting users choose any of the four modes. The choice is persisted locally.
- Should Smart dashboard cards be entirely user-arranged? Current proposal: yes.
- Which integrations are worth shipping without external API keys? Prefer Android-provided data and user-installed apps first.
- Which features need optional permissions? Document each permission next to the feature that needs it.

## Four-mode boundary

WENOVA has four modes only: Minimal, Flow, Retro and Smart. LightOS-inspired design describes the Minimal experience; it is not a separate mode. The modes share the same launcher foundation and user data, while offering different ways to reach and use installed apps.
