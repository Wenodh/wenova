# WENOVA — Roadmap

This roadmap is a sequence of outcomes, not calendar promises. Priorities may change after device testing.

## Milestone 0 — Product and repository foundation

- [x] Establish product name and repository.
- [x] Document product vision, features, architecture and design direction.
- [x] Define initial roadmap and decision log.
- [ ] Select project license after deciding source and asset reuse policy.
- [x] Create Android project scaffold and CI.

**Exit criteria:** repository conventions and a reproducible Android build exist.

## Milestone 1 — Launcher shell (P0)

- [x] HOME activity and system default-launcher selection.
- [x] Installed-app catalogue.
- [x] App icon/label rendering.
- [x] Launch selected apps.
- [x] Basic home surface and favourites.
- [x] Persist favourites and settings.
- [x] Handle app install/uninstall/update events while the launcher is active.

**Exit criteria:** install APK, set WENOVA as Home, launch apps, restart device and retain favourites.

## Milestone 2 — Search and core navigation (P1)

- [x] App-label and package-name search.
- [x] Flow vertical app list.
- [x] App drawer grid.
- [x] Alphabetical navigation.
- [x] Long-press app actions (favourites, app info, uninstall request).
- [x] Persist grid/list preference across restarts.
- [ ] Gesture configuration.
- [ ] Accessibility and large-font pass.

**Exit criteria:** app discovery is fast, predictable and accessible.

## Milestone 3 — Four modes

- [x] Minimal mode (initial surface).
- [x] Flow mode (initial vertical list and grid).
- [ ] Retro keypad mode.
- [ ] T9 search.
- [ ] Smart dashboard shell.
- [x] Mode switching without losing shared favourites.

**Exit criteria:** each mode is recognizable and functional, with shared favourites and preferences.

## Milestone 4 — Integrations

- [ ] Android widget hosting.
- [ ] Media-session controls.
- [ ] Calendar/reminder cards (opt-in).
- [ ] Weather provider evaluation (optional, offline-aware).
- [ ] Battery information card.
- [ ] Profiles and backup/restore.

**Exit criteria:** integrations are optional, permission-transparent and do not harm Home reliability.

## Milestone 5 — Wellbeing and release readiness

- [ ] Focus sessions.
- [ ] Usage insights feasibility and permission review.
- [ ] Performance and battery profiling.
- [x] Initial GitHub Actions debug APK build and unit-test workflow.
- [ ] Compatibility testing across Android versions and OEMs.
- [ ] Privacy policy and Play Store policy review if publishing.

**Exit criteria:** release candidate passes documented functional, accessibility and performance checks.

## Definition of done

A feature is complete only when:
- Its behavior and limitations are documented.
- Loading, empty, error and permission-denied states are handled.
- Unit/UI tests cover meaningful behavior.
- It works after process recreation.
- Accessibility semantics are present.
- It does not introduce avoidable network or background work.
- Documentation and screenshots reflect the actual implementation.

## Next engineering tasks

1. Validate package broadcasts and launcher behavior on a physical device.
2. Improve Minimal layout and add drag-to-reorder favourites.
3. Implement Retro/T9 and Smart as shared-data presentation modes.
