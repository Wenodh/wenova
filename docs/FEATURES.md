# WENOVA — Feature specification

This document describes intended behavior. A feature is not implemented merely because it appears here.

## Priority definitions

- **P0 — Foundation:** required for the first installable launcher.
- **P1 — MVP:** needed for the first useful public test.
- **P2 — Follow-up:** valuable after core reliability is established.
- **Later:** exploratory or dependent on platform limitations.

## 1. Launcher foundation

| Feature | Priority | Expected behavior |
|---|---:|---|
| Android HOME role | P0 | Can be selected as the default Home app through Android settings/system role flow |
| Installed-app catalogue | P0 | Lists launchable apps and refreshes when packages change |
| Launch application | P0 | Opens the selected app using supported Android launch intents |
| Favourites | P0 | User can pin, reorder and remove favourite apps |
| Persist preferences | P0 | Layout and favourites survive process death and device restart |
| Handle no apps / errors | P0 | Empty and unavailable states are clear |
| Search apps | P1 | Search by app label, case-insensitively |
| App drawer | P1 | Grid and vertical-list presentations |
| Alphabet index | P1 | Quick navigation through app labels |
| App details/actions | P2 | App info and supported shortcuts via Android intents |

## 2. Four presentation modes

### Minimal
- Show time and date with configurable typography.
- Display a small user-selected set of favourites.
- Allow optional widgets and a restrained information area.
- Offer a focus presentation that hides user-selected distractions from WENOVA surfaces.
- Never claim to block an app at OS level unless a supported mechanism is implemented and disclosed.

### Flow
- Show favourites and a vertically browsable app list.
- Provide alphabetical navigation and app search.
- Optimize common actions for one-handed reach.
- Support configurable density, labels and list sorting.

### Retro
- Offer keypad-inspired navigation and a retro visual theme.
- Implement T9 matching against installed-app labels.
- Make keypad input available through touch; physical keyboard input is an enhancement.
- Provide optional key feedback; sound is off by default.
- Allow high-contrast LCD-inspired palettes and font choices.

### Smart
- Provide configurable cards for time/date, calendar, reminders, battery and other supported data.
- Cards can be hidden, reordered and configured.
- Network-backed information such as weather is optional and must show unavailable/offline states.
- Avoid background polling when a card is not visible or enabled.

## 3. Shared features

| Feature | Priority | Notes |
|---|---:|---|
| Theme engine | P1 | Light, dark and custom accent palettes |
| Icon packs | P2 | Use supported Android icon-pack conventions where feasible |
| Gesture configuration | P1 | Only gestures the launcher can reliably receive |
| Long-press menu | P1 | App info, favourite toggle and supported shortcuts |
| Android widgets | P2 | Use Android's supported widget hosting APIs |
| Media controls | P2 | Use Android media-session APIs; respect system output and permissions |
| Profiles | P2 | Save mode, layout, theme and favourites presentation presets |
| Backup/restore | P2 | Export user configuration; clearly define what is and is not backed up |
| Usage insights | Later | Requires careful permission disclosure and platform compatibility review |
| Focus schedules | Later | User-controlled schedules; do not imply OS-level app blocking |

## 4. Search behavior

Search should:
1. Open quickly from the configured launcher action.
2. Prioritize installed apps.
3. Match app labels without requiring exact casing.
4. Support T9 digit-to-letter matching in Retro mode.
5. Keep results keyboard- and TalkBack-accessible.
6. Avoid sending query text off-device by default.

Future search providers (contacts, settings, calendar) must be independently enabled and permission-gated.

## 5. Profiles and mode switching

- Switching modes must not reset favourites or installed-app data.
- A profile stores presentation preferences, not a second copy of the app catalogue.
- Users can duplicate, rename and delete custom profiles.
- The active profile must persist after restart.
- First-run setup must remain skippable.

## 6. Privacy and permissions

- No account required for core use.
- No analytics by default in the initial development builds.
- Request only permissions needed for an explicitly enabled feature.
- Explain permission purpose before triggering the Android permission flow.
- Avoid broad package visibility declarations; use Android's package visibility mechanisms appropriately.
- Usage access, contacts, calendar and notification access are optional integrations, never prerequisites for launching apps.

## 7. MVP acceptance criteria

The MVP is ready for external testing when:
- Android recognizes WENOVA as a Home app.
- A user can set and unset it as default using normal Android flows.
- Installed launchable apps appear and can be opened.
- Favourites can be added, removed, reordered and restored after restart.
- Search returns correct app results.
- At least Minimal and Flow modes are usable; Retro and Smart may initially be marked experimental if not complete.
- No mandatory network access or account is required.
- Core flows work with TalkBack and large system font settings.
- The app handles package changes and process recreation without corrupting user settings.
