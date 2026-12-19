# WENOVA — LightOS-Inspired Minimalist Launcher Experience

> **Document type:** Product, UX and implementation specification  
> **Status:** Product and UX specification. The first Minimal runtime slice and subsequent search/navigation and responsive-clock polish are merged. See the repository-alignment status at the end of this document; device and accessibility validation remain open.  
> **Target:** Existing WENOVA Android launcher  
> **Platform:** Native Android, Kotlin and Jetpack Compose  
> **Design reference:** Light Phone III / LightOS interaction philosophy  
> **Product principle:** Your phone. Your experience.

---

## 1. Executive summary

This specification defines a calmer, text-first experience for WENOVA, inspired by the Light Phone III's restrained interface and focused tool navigation.

WENOVA will remain a full Android launcher. It will not attempt to become a Light Phone operating system, replace Android, or remove the user's installed applications. Instead, it will borrow the strongest interaction ideas:

- A quiet home screen with a strong clock and a small number of useful entry points.
- Text-led navigation instead of a dense wall of colourful app icons.
- Immediate search that helps users get to an installed app or supported WENOVA destination.
- A deliberately organised favourites list.
- A predictable, alphabetically browsable app library.
- Consistent back, home and selection behaviour.
- A monochrome-first visual language with carefully limited accent use.
- Secondary controls kept out of the everyday home surface.

The result should feel like a purpose-built, minimalist phone interface while preserving Android compatibility, normal app behavior and WENOVA's existing modes.

### Product decision

**Evolve WENOVA's existing Minimal mode into the LightOS-inspired experience**, while borrowing shared navigation and design-system improvements where they do not compromise the other modes. Do not delete or silently collapse Flow, Retro or Smart. Keep those as distinct WENOVA experiences, sharing the same app catalogue, favourites, search foundation, preferences and accessibility standards. This is a redesign of the current Minimal experience, not a fifth mode.

### Success statement

A person should be able to unlock the phone, identify the time, find a favourite app or search for any installed app, and launch it with almost no visual or cognitive friction.

---

## 2. Goals and non-goals

### 2.1 Goals

1. Make the first screen calm, useful and understandable without onboarding.
2. Make app search the fastest route to any installed application.
3. Make favourites immediately accessible without turning the home screen into an app grid.
4. Make the full app library easy to scan using text, alphabet navigation and optional grid/list presentation.
5. Keep settings, profiles, widgets and advanced controls out of the primary home hierarchy.
6. Preserve native Android app launching, HOME behavior, lifecycle handling and system-owned flows.
7. Work on compact phones, standard phones, landscape, split-screen and larger displays.
8. Respect Android font scaling, TalkBack, touch target and reduced-motion preferences.
9. Keep core launcher behavior offline and local-first.
10. Provide a coherent design system that can be reused by Minimal and the other WENOVA modes.

### 2.2 Non-goals

- Rebuilding LightOS or copying its proprietary implementation.
- Replacing Android System UI, lock screen, notification shade, dialer or Settings app.
- Preventing users from opening or installing normal Android apps.
- Building a new app store or restricting the installed-app catalogue.
- Adding a social feed, news feed, advertising, engagement streaks or infinite content.
- Requiring an account, cloud service or network connection for core launcher functionality.
- Replacing the existing Kotlin/Compose project or starting a separate repository.
- Removing WENOVA's Flow, Retro or Smart modes.
- Claiming that a launcher can control every system-level gesture or hardware button on every OEM.

---

## 3. Product principles

| Principle | Product interpretation | Design consequence |
|---|---|---|
| Calm by default | The home screen should not compete for attention | Few elements, restrained contrast and no decorative cards |
| Text before decoration | Labels communicate destinations directly | Text rows are the primary navigation pattern |
| Search is a first-class action | Users should not need to browse a long list | Search is immediately available and keyboard-ready |
| Progressive disclosure | Advanced choices appear only when requested | Settings and management actions live in secondary surfaces |
| User control | The launcher must not make surprising changes | Explicit actions, undo where practical and persistent preferences |
| Native Android | The launcher should behave like a real HOME app | Use Android intents, PackageManager and platform-owned screens |
| Offline-first | Essential navigation should work without internet | Local catalogue, local ranking and local preferences |
| Accessible minimalism | Simplicity must not mean tiny text or hidden controls | Scalable type, semantics, focus order and adequate touch targets |
| Consistency | The same action should behave the same way | Shared navigation and interaction components |
| Honest boundaries | OEM and Android restrictions must be respected | Explain or delegate unsupported system actions |

---

## 4. Information architecture

The launcher has four primary levels:

1. **Home** — time, date, search entry and favourites.
2. **Search** — ranked results for apps and supported local destinations.
3. **All apps** — complete installed-app catalogue with alphabetical navigation.
4. **Settings and management** — appearance, home layout, favourites, folders, gestures and advanced WENOVA features.

### 4.1 Navigation map

```mermaid
flowchart TD
    H[Home] --> S[Search]
    H --> F[Favourites]
    H --> A[All apps]
    H --> SET[Settings]
    S --> APP[Launch selected app]
    S --> A
    F --> APP
    A --> APP
    A --> DETAIL[App actions]
    DETAIL --> INFO[Android App info]
    DETAIL --> F
    SET --> APPEAR[Appearance]
    SET --> HOME[Home layout]
    SET --> MANAGE[Manage favourites and folders]
    SET --> GEST[Gestures]
    SET --> ADV[Advanced WENOVA features]
    APP --> H
```

Android owns the actual application transition and system Back behavior. WENOVA should not imitate or intercept another app's screens.

### 4.2 Global navigation rules

- A Home action always returns to WENOVA's home surface when WENOVA is the active HOME app.
- Back returns to the previous WENOVA surface or dismisses the current overlay.
- Back from the root home surface must not create a confusing blank launcher state.
- Opening an application uses its Android launch intent.
- Returning from an app should restore the last sensible launcher state without stale search text or broken selection.
- Search and app-list scroll positions may be restored for a short navigation round-trip, but must not become surprising persistent state.
- System dialogs, App info, uninstall confirmation, permission requests and default-home selection remain Android-owned.

---

## 5. Home screen specification

### 5.1 Purpose

The home screen is a quiet starting point, not a dashboard. It should answer three questions:

- What time is it?
- Where can I go immediately?
- How do I find anything else?

### 5.2 Recommended hierarchy

1. Small date row; rely on Android's native status bar for battery/network indicators.
2. Large, readable clock.
3. Search field or search affordance.
4. Favourites as a clean text-led vertical list (the redesign replaces the current Minimal tile/grid-first home presentation).
5. A subtle All apps affordance.
6. One low-emphasis Settings entry.
7. No greeting by default; it may remain an optional preference only if it does not consume primary space.

Do not show permanent mode selectors, profile pickers, widget controls, media configuration, explanatory paragraphs or decorative feature cards on the home screen.

### 5.3 Conceptual wireframe

This is a layout specification, not a screenshot or exact pixel measurement.

```text
┌──────────────────────────────────┐
│ SATURDAY, 19 DECEMBER            │
│                                  │
│ 09:41                            │
│                                  │
│ ──────────────────────────────── │
│                                  │
│ Search                           │
│ [ Find apps…                   ] │
│                                  │
│ FAVOURITES                       │
│                                  │
│ Phone                          › │
│ Messages                       › │
│ Camera                         › │
│ Maps                           › │
│ WhatsApp                       › │
│                                  │
│                                  │
│ All apps ↑              Settings │
└──────────────────────────────────┘
```

### 5.4 Home content rules

- Clock is the strongest typographic element.
- Date is secondary and should respect device locale.
- Do not hardcode a greeting based on assumptions about the user's schedule.
- Favourites are labels first. The default LightOS-inspired Minimal presentation is a text-led row without colourful icon tiles. Preserve an optional small monochrome/app-icon preference only if it does not undermine the hierarchy; do not make icon tiles the default.
- No app count, memory meter, battery card or usage statistic by default.
- Status information should not duplicate Android's status bar unnecessarily.
- If the device has no favourites, show one concise instruction and a direct route to All apps; do not show an empty decorative card.
- If a favourite app is uninstalled or unavailable, remove or reconcile its stale entry safely and preserve the remaining order.
- The screen must scroll when required by large font sizes or short displays; do not clip the bottom actions.

### 5.5 Favourites behavior

- Favourites are shared with the existing WENOVA favourite model and must not create a second source of truth.
- The current Minimal implementation uses a favourites-focused tile/grid surface; this redesign intentionally changes its presentation to a text-led list while preserving membership and order.
- Add/remove and reorder operations persist locally.
- Reordering uses drag-and-drop where practical and accessible Move up/Move down alternatives.
- Long-press or an explicit Manage action opens management; it must not accidentally launch the app.
- The default home list should have a sensible visible limit based on available height, with the rest reachable by scrolling or All apps.
- Do not silently reorder favourites based on usage.
- Do not add suggested apps or sponsored placements.

---

## 6. Search experience

Search is a core navigation surface, not a secondary utility.

### 6.1 Entry points

- Tap the home search field.
- Use the configured swipe gesture if enabled.
- Use keyboard input when a hardware keyboard is connected.
- Provide a clear search action in All apps.

### 6.2 Search scope

**Initial scope:**
- Installed launchable apps by display label.
- Package name as a secondary matching field.
- Existing WENOVA destinations such as Settings, where explicitly supported.

**Future optional scope:**
- Contacts, only after a clear user opt-in and the appropriate Android permission.
- Other local launcher destinations that can be resolved safely.

Do not silently search message contents, call history, private files or cloud accounts.

### 6.3 Search layout

```text
┌──────────────────────────────────┐
│ ‹  [ whatsapp                 × ]│
│                                  │
│ APPS                             │
│ WhatsApp                      ↵  │
│ WhatsApp Business             ↵  │
│                                  │
│ SETTINGS                         │
│                                  │
│ No matching settings             │
└──────────────────────────────────┘
```

### 6.4 Search behavior

- Focus the input and show the keyboard when the user explicitly opens Search.
- Results update as the query changes.
- Keep the query visible and editable.
- Show a clear action when the query is non-empty.
- Empty query may show a small, useful recent/favourite section only if it improves speed; it must not become a feed.
- Rank exact app-label matches first, then label prefixes, word prefixes, package prefixes and substring matches.
- Use deterministic tie-breaking, preferably alphabetical label then package name.
- Search must be case-insensitive and trim surrounding whitespace.
- A blank or whitespace-only query must not show a misleading no-results message.
- The keyboard Search action should launch the selected result only when selection is explicit; otherwise it should select the top result predictably and announce that behavior.
- Never auto-launch an app simply because a query has one result.
- No network request is required for installed-app search.

### 6.5 Search states

| State | Required presentation |
|---|---|
| Idle | Search prompt, no unnecessary result list |
| Typing | Keyboard visible, query retained, results update |
| Results | Ranked list with clear app labels |
| No results | Concise message and clear-query action |
| Loading | Only when a real asynchronous operation exists |
| Permission needed | Explain the optional feature and offer a clear choice |
| Error | Recoverable message; preserve the query |

### 6.6 Numbered selection

Numbered selection is an optional interaction mode, not a mandatory visual decoration.

- If enabled, show small, stable indices beside the currently visible results.
- Number keys select the corresponding visible item only while the result list has focus.
- Do not imply that every app has a permanent number.
- Do not steal numeric input from the search field when the user is typing a query.
- Provide clear visual and TalkBack feedback for the selected result.
- Avoid placing unexplained numbers in the home header or unrelated screens.

---

## 7. All apps / app library

### 7.1 Purpose

All apps is the complete, reliable escape hatch: every launchable app discoverable by WENOVA should be reachable here.

### 7.2 Default presentation

- Text-led vertical list is the default for the LightOS-inspired Minimal experience. This is a deliberate change from the current Minimal home favourites tiles; it does not require removing the app drawer's existing adaptive grid/list choices.
- Each row shows the app label and may show a small icon if the user enables it.
- Alphabetical order is the default.
- Search remains available at the top.
- An A–Z rail may be used when it is useful and remains accessible on narrow screens.
- Grid view remains an optional preference for users who prefer visual scanning.

### 7.3 App row behavior

- Tap launches the app.
- Long-press opens a compact action menu.
- Menu actions include favourite toggle, Android App info and system uninstall request where available.
- App-published Android shortcuts may be exposed when supported by the existing implementation and Android grants access.
- A disabled or unavailable launch target must provide feedback rather than silently doing nothing.

### 7.4 Sorting and grouping

- A–Z default.
- Z–A optional.
- Custom order may remain available as an advanced preference.
- Do not group by arbitrary categories unless reliable metadata exists.
- Newly installed apps should appear without requiring a device restart.
- Package add/remove/update events should refresh the catalogue using the existing lifecycle-scoped receiver.

### 7.5 Empty and exceptional states

- No launchable apps: explain that Android currently exposes no launchable apps; keep Settings available.
- App removed: reconcile stale favourites and custom order.
- Duplicate launcher activities: follow the existing package-level deduplication policy unless a future product decision explicitly supports multiple activities.
- Restricted app: show the app if Android exposes it; let Android decide whether it can launch.

---

## 8. Folders and organisation

Folders are a secondary organisation feature. They must not make the home screen feel like a conventional crowded launcher.

### 8.1 Folder model

- User-created folders have a name and an ordered list of package identifiers.
- Folder contents reference installed apps; do not duplicate app records.
- A package can belong to at most one user folder in the initial version, unless a later product decision establishes a useful multi-folder model.
- Removing an app from a folder does not uninstall it.
- Deleting a folder does not uninstall its apps; apps return to All apps and may remain favourites.
- Folder order is user-controlled and persisted locally.

### 8.2 Folder UI

- Use a simple text list of folder names.
- Opening a folder shows a compact list of its apps.
- Offer Rename, Reorder and Delete in a contextual management surface.
- Empty folders should be removed or clearly represented with an Add apps action.
- Do not create folders automatically based on app categories or usage.

### 8.3 MVP priority

Folders are not required to deliver the first minimalist home/search redesign. Implement only after Home, Search and All apps are stable.

---

## 9. Notifications and quick settings boundaries

A launcher is not the Android notification shade.

### 9.1 Notifications

- The Android notification shade remains the primary notification experience.
- WENOVA may offer a minimal notification summary surface only if it can be implemented with clear permission, privacy and lifecycle behavior.
- Never read notification content merely to decorate the home screen.
- Notification access is a sensitive capability and must be opt-in, purpose-limited and clearly explained.
- Do not reproduce notification shade controls that Android does not expose to third-party launchers.

### 9.2 Quick settings

- Do not promise a replacement quick-settings panel.
- Provide shortcuts that open Android's supported system panels or Settings screens where available.
- Directly toggling Wi-Fi, mobile data, Bluetooth or other restricted system settings is subject to Android version, permission and OEM restrictions.
- A shortcut should clearly open the relevant system UI rather than pretend the state changed inside WENOVA.

### 9.3 Status bar

- Keep the native status bar visible unless a tested, user-controlled immersive mode is introduced.
- Ensure status-bar icon contrast follows the selected theme.
- Do not draw duplicate battery, network or time information that creates confusion.

---

## 10. Settings information architecture

Settings must be complete but should not dominate the home screen.

### 10.1 Top-level sections

1. **Appearance**
   - Follow device / Light / Dark.
   - Monochrome Minimal palette.
   - Typography scale.
   - Row density and spacing.
   - Optional app icons in lists.
   - Accent color, only if it remains restrained.

2. **Home screen**
   - Favourites visibility and order.
   - Clock/date visibility.
   - Search presentation.
   - All apps entry.
   - Optional greeting.
   - Home content density.

3. **App library**
   - List / grid.
   - App label and icon visibility.
   - Sorting.
   - Alphabet rail behavior.

4. **Gestures**
   - Swipe up action.
   - Swipe down action.
   - Disable individual gestures.
   - Explain gesture conflicts and OEM limitations.

5. **Organisation**
   - Manage favourites.
   - Manage folders.
   - Restore default ordering.

6. **Advanced**
   - WENOVA mode selection.
   - Profiles.
   - Widgets.
   - Media controls.
   - Smart dashboard configuration.
   - Backup and restore.
   - About and diagnostics.

### 10.2 Settings interaction rules

- Use clear labels and short explanations only where necessary.
- Group related settings.
- Persist local preferences immediately or at a clearly defined Save action.
- Destructive/reset actions require confirmation.
- Offer reset-to-default for appearance and home layout.
- Do not put advanced options on the main home screen.
- Do not show controls that are not implemented.
- Settings should be scrollable at large font scales and on compact screens.

---

## 11. Visual design system

### 11.1 Direction

The default Minimal experience uses a near-monochrome interface inspired by LightOS. This is a WENOVA design direction, not an attempt to reproduce Light Phone assets or exact screens.

### 11.2 Color tokens

Suggested initial tokens (validate contrast in implementation):

| Token | Light theme | Dark theme | Usage |
|---|---|---|---|
| Background | `#F7F7F5` | `#080808` | Main surface |
| Surface | `#FFFFFF` | `#151515` | Search and dialogs |
| Primary text | `#111111` | `#F5F5F5` | Main labels |
| Secondary text | `#666666` | `#A5A5A5` | Date and supporting labels |
| Divider | `#DADADA` | `#353535` | Subtle separation |
| Accent | `#343434` | `#D8D8D8` | Selected/focused state |
| Focus indicator | Theme-aware, high contrast | Theme-aware, high contrast | Keyboard/accessibility focus |
| Error | Semantic error token | Semantic error token | Errors only |

Color tokens must be implemented through the existing design system/Material 3 theme rather than scattered literals. System Follow appearance remains available. The strict monochrome palette is specific to the Minimal presentation and must not unexpectedly recolor Retro or Smart.

### 11.3 Typography

- Use a readable system sans-serif for normal labels and body text.
- Use tabular numerals for the clock where supported.
- Clock is large but must not push essential actions below the fold.
- App labels use medium or regular weight; avoid excessive bold.
- Section labels are small, uppercase only when legible and not overused.
- Support Android font scaling without clipping or truncation of essential labels.
- Avoid decorative fonts and tiny metadata.

Suggested hierarchy (relative, not fixed dp):

| Element | Relative size | Weight |
|---|---:|---|
| Clock | 3.0–3.8× body | Regular/medium |
| Screen title | 1.5× body | Medium |
| App row | 1.15–1.25× body | Medium |
| Section label | 0.8–0.9× body | Medium |
| Supporting text | 0.9–1.0× body | Regular |

### 11.4 Spacing and geometry

- Use a consistent spacing scale from the existing design system.
- Prefer generous vertical breathing room on the home screen.
- App rows should be easy to tap without feeling like oversized cards.
- Use subtle dividers rather than a card around every item.
- Search may use a softly surfaced rounded container.
- Avoid excessive corner radii, shadows, gradients and elevation.
- Keep content gutters responsive to width and fold posture.

### 11.5 Icons

- Text is the primary label.
- Use simple monochrome icons only where they improve recognition or communicate an action.
- Avoid colourful icon tiles in strict Minimal mode.
- Preserve actual app icons in optional icon-enabled list/grid presentations.
- Use the existing icon library and licensing policy; do not import proprietary Light Phone artwork.

### 11.6 Motion and haptics

- Motion communicates navigation and state change; it is not decoration.
- Use short, interruptible transitions.
- Keep list scrolling and search responsive.
- Avoid parallax, bouncing, spring-heavy transitions and perpetual animation.
- Respect Android animator duration scale and reduced-motion expectations.
- Use haptics sparingly for meaningful selection or confirmation, never for every list row.
- No sound effects for routine navigation.

---

## 12. Responsive behavior and accessibility

### 12.1 Window sizes

The experience must support:

- Compact portrait phones.
- Standard portrait phones.
- Large phones.
- Landscape.
- Split-screen and freeform windows where available.
- Foldables and posture changes.
- Large system font sizes.
- Display-size scaling.

### 12.2 Responsive rules

- Use available window size, not hardcoded device assumptions.
- Keep the home clock proportional but bounded.
- Allow the home content to scroll when space is constrained.
- Reduce horizontal gutters on narrow screens without reducing touch targets.
- Use wider layouts for multi-column app browsing only when useful.
- Keep search and app rows readable in landscape.
- Avoid layouts that rely on a fixed keypad or a fixed bottom control deck in Minimal mode.
- Recalculate layout after window-size and posture changes.

### 12.3 Accessibility acceptance

- Every interactive element has a meaningful TalkBack label and role.
- App rows announce app name and relevant state (for example, favourite).
- Search field has a clear label and IME action.
- Focus order follows visual reading order.
- Keyboard/D-pad navigation is supported where practical.
- Selected and focused states are distinguishable without color alone.
- Touch targets should meet Android accessibility guidance (generally at least 48dp).
- Text remains legible at large font scales.
- No essential information is conveyed only by position, color or icon.
- Dialogs and menus are scrollable and dismissible.
- Drag-and-drop management has accessible non-drag alternatives.
- Verify contrast for primary, secondary, disabled and focused states.

---

## 13. Android platform and technical constraints

### 13.1 Existing foundation to preserve

WENOVA already has a native Kotlin/Jetpack Compose launcher foundation. The implementation should extend it rather than replace it.

Preserve and reuse the current implementation described in the repository's Architecture, Features, Design System and Roadmap documents. In particular, the existing app is a single-module Kotlin/Jetpack Compose application; do not assume the proposed logical boundaries below already exist.

Preserve and reuse:

- Android HOME/DEFAULT activity integration.
- PackageManager-based launchable-app discovery.
- Package-level app model and app launching.
- Existing search ranking and app catalogue.
- Preferences DataStore.
- Shared favourites and custom order, including existing accessible reorder controls.
- Lifecycle-scoped package-change receiver.
- Existing app actions and Android App info/uninstall flows.
- Existing four-mode architecture.
- Existing adaptive app grid/list and alphabet navigation.
- Existing accessibility and responsive-layout improvements.
- Existing CI and debug APK workflow.

### 13.2 Architecture guidance

Keep the current single-module architecture proportionate to the MVP. Do not introduce extra Gradle modules, Room or a large state-management framework solely for this redesign.

Suggested logical separation inside the current app:

| Area | Responsibility |
|---|---|
| Home presentation | Clock/date, search entry, favourites, All apps entry |
| Search presentation | Query state, result selection and empty states |
| App library presentation | List/grid, alphabet navigation and app actions |
| Shared launcher state | App catalogue, favourites, mode and appearance |
| Preferences | Persist user-selected layout and behavior |
| Platform integration | PackageManager, intents, system panels and permissions |
| Design system | Color, typography, spacing, rows, search and motion |

Use state hoisting and stable keys in Compose lists. Keep package queries and sorting off the main thread when needed. Avoid repeatedly querying PackageManager during recomposition.

### 13.3 Persistence

Use Preferences DataStore for simple preferences, consistent with the existing project.

Potential preference groups (final keys should follow current naming conventions):

- Minimal home clock/date visibility.
- Minimal app-icon visibility.
- Home row density.
- Search entry style.
- Favourites visibility/limit.
- All-apps list/grid preference.
- App sorting preference.
- Gesture assignments.
- Monochrome theme preference if not already covered by global appearance.

Folder metadata may justify structured persistence later; start with a small local representation only if the feature is approved for implementation. Do not add a database before the data model requires one.

### 13.4 Performance

- Home should render from already available local state as quickly as practical.
- Avoid blocking the main thread for app discovery, sorting or persistence.
- Use lazy Compose containers for long lists.
- Avoid loading every app icon if the current presentation does not display icons.
- Debounce only expensive work; local in-memory search should feel immediate.
- Keep animations interruptible.
- Avoid a permanent background service for launcher-only behavior.
- Do not add network dependencies to core Home, Search or All apps.

### 13.5 Privacy

- Core launcher features require no account.
- App labels and package identifiers remain local.
- Do not transmit installed-app lists.
- Contacts search is opt-in and requires an explicit permission explanation.
- Notification access is not required for the core minimalist experience.
- Weather or other network-backed Smart features remain separate optional WENOVA features.
- Do not request location, contacts, notification or usage access merely to make the home screen look complete.

---

## 14. Interaction specifications

### 14.1 Home

| User action | Expected result |
|---|---|
| Tap search | Open Search and focus input |
| Tap favourite | Launch selected app |
| Long-press favourite | Open favourite management actions |
| Tap All apps | Open complete app library |
| Tap Settings | Open WENOVA settings |
| Swipe up (if enabled) | Open All apps |
| Swipe down (if enabled) | Focus Search |
| Android Home action | Return to WENOVA root home |

### 14.2 Search

| User action | Expected result |
|---|---|
| Type query | Update ranked local results |
| Tap result | Launch selected app |
| Clear query | Return to idle search state |
| Back | Dismiss keyboard first, then return to Home |
| No result | Show concise empty state |
| Press keyboard Search | Follow documented selection behavior; never surprise-launch |

### 14.3 App library

| User action | Expected result |
|---|---|
| Tap app row | Launch app |
| Long-press app row | Open contextual actions |
| Tap alphabet letter | Jump to matching section |
| Change list/grid | Persist selection |
| Favourite toggle | Update shared favourite state |
| Android Back | Return to prior launcher surface |

### 14.4 Management

| User action | Expected result |
|---|---|
| Reorder favourite | Persist new order |
| Remove favourite | Remove from home, keep installed app |
| Create folder | Create local folder |
| Move app to folder | Update folder membership |
| Delete folder | Delete folder only; never uninstall apps |
| Reset home layout | Confirm, then restore default layout |

---

## 15. Delivery plan

Deliver in small, reviewable increments. Each phase should keep the app installable and preserve existing functionality.

### Phase 0 — Documentation and baseline

- [ ] Review this specification against the current code and docs.
- [ ] Capture current app behavior and identify reusable components.
- [ ] Confirm no existing Minimal, Flow, Retro or Smart behavior is unintentionally removed.
- [ ] Establish screenshots on a compact and standard emulator/device.

**Exit:** scope and baseline are understood.

### Phase 1 — Minimal visual foundation

- [ ] Introduce/confirm monochrome Minimal color tokens.
- [ ] Refine typography, spacing, dividers and row components.
- [ ] Remove unnecessary home-screen header content and secondary controls.
- [ ] Implement the clock/date/search/favourites hierarchy.
- [ ] Preserve Settings as the single secondary configuration entry.
- [ ] Validate Follow device, Light and Dark appearance.

**Exit:** the home screen feels calm and coherent at supported sizes.

### Phase 2 — Search-first navigation

- [ ] Make search immediately discoverable.
- [ ] Implement focus, keyboard, clear and result states.
- [ ] Reuse the existing ranked app-search logic.
- [ ] Make result selection and keyboard behavior predictable.
- [ ] Add explicit no-results and recovery states.

**Exit:** any installed app can be found and launched quickly.

### Phase 3 — Text-first app library

- [ ] Implement/refine the text-led list presentation.
- [ ] Retain optional grid presentation.
- [ ] Preserve A–Z navigation and sorting.
- [ ] Refine long-press app actions.
- [ ] Verify package changes refresh the list and favourites.

**Exit:** app discovery works for a large installed-app collection.

### Phase 4 — Home organisation

- [ ] Refine favourite ordering and management.
- [ ] Add optional folder support only after the first three phases are stable.
- [ ] Add clear reset and empty states.
- [ ] Validate persistence across process death and reboot.

**Exit:** organisation remains predictable and local.

### Phase 5 — Platform integration and polish

- [ ] Validate gestures on Nothing OS and at least one other Android implementation.
- [ ] Add only supported system-panel shortcuts.
- [ ] Verify notification shade and status bar remain native.
- [ ] Complete TalkBack, keyboard and large-font checks.
- [ ] Test landscape, split-screen and compact devices.
- [ ] Profile launch, search, scrolling and recomposition.
- [ ] Verify CI and debug APK artifact.

**Exit:** no critical usability, accessibility, lifecycle or performance regressions.

---

## 16. Acceptance criteria

The redesign is not complete because it looks minimalist in one screenshot. It is complete when the following behavior is reliable.

### Home

- [ ] Time and date are readable and locale-aware.
- [ ] Home contains only the agreed primary actions.
- [ ] No permanent profile, mode, widget or feature-management clutter appears.
- [ ] Favourites launch reliably and preserve their order.
- [ ] Empty favourites state gives a clear next action.
- [ ] Home remains usable at large font sizes and on short screens.

### Search

- [ ] Search opens with focus and keyboard when explicitly requested.
- [ ] Results update quickly from the local app catalogue.
- [ ] Existing ranking behavior is preserved or demonstrably improved.
- [ ] Clear, no-results and Back behavior are correct.
- [ ] No result is auto-launched unexpectedly.
- [ ] Search works offline.

### App library

- [ ] Every available launchable app is reachable.
- [ ] Text list and optional grid work.
- [ ] A–Z navigation works.
- [ ] App actions delegate correctly to Android.
- [ ] Install/update/uninstall changes are reflected.

### Visual quality

- [ ] Monochrome theme is consistent across Home, Search and app list.
- [ ] Typography and spacing establish clear hierarchy.
- [ ] No unnecessary cards, badges, explanatory text or decorative headers.
- [ ] Selected, pressed, focused and disabled states are clear.
- [ ] Motion is restrained and respects system settings.

### Platform and quality

- [ ] WENOVA remains selectable as the Android default launcher.
- [ ] Launching and returning from apps works.
- [ ] No main-thread disk or package-query work causes visible jank.
- [ ] Preferences survive process recreation.
- [ ] TalkBack labels and focus order are verified.
- [ ] Compact, standard, large-font and landscape layouts are tested.
- [ ] Existing Flow, Retro, Smart, widgets, media and backup features are not regressed.
- [ ] CI tests pass and a debug APK is produced.

---

## 17. Risks and mitigations

| Risk | Impact | Mitigation |
|---|---|---|
| Minimal UI becomes too sparse | Users cannot discover actions | Keep search and All apps visible; use clear labels |
| Text-only app rows reduce recognition | Slower discovery for some users | Offer optional app icons and grid mode |
| Search keyboard obscures results | Poor small-screen usability | Use scrollable results and IME-aware layout |
| Gestures conflict with Android/OEM gestures | Unreliable navigation | Make gestures optional and test on devices |
| Too many settings leak onto Home | Visual clutter returns | Keep advanced controls in Settings |
| Folders delay core redesign | MVP delivery slows | Defer folders until Home/Search/Library are stable |
| Accessibility regresses during simplification | Excludes users | Include TalkBack and large-font checks in every phase |
| Android system restrictions are misunderstood | False product promises | Delegate to supported Android system screens |
| Existing modes are accidentally removed | Product regression | Preserve shared state and add regression tests |

---

## 18. Product decisions and open questions

### Accepted for this specification

- LightOS is a design reference, not a code or asset source.
- WENOVA remains a full native Android launcher.
- Minimal becomes the primary LightOS-inspired experience.
- Flow, Retro and Smart remain available.
- Text-first app navigation is the default for Minimal.
- Search is a first-class home action.
- Favourites remain local, user-controlled and reorderable.
- Advanced features stay in Settings.
- The native Android notification shade, lock screen, dialer and system Settings remain authoritative.
- Core launcher behavior stays offline-first.

### Defer until usability evidence exists

- Whether app icons should be hidden by default on every device size.
- Whether the home clock should be configurable beyond 12/24-hour system preference.
- Whether recent apps belong on Home or only in search/library navigation.
- Whether contacts should be searchable from the global launcher search.
- Whether folders are necessary for the first release.
- Whether numbered search selection is enabled by default.
- Whether a minimal notification summary adds enough value to justify its permission and maintenance cost.

Do not block the first home/search redesign on these deferred decisions. Use the least surprising default and keep optional behavior configurable.

---

## 19. Reference and attribution notes

- Primary inspiration: Light Phone III and its LightOS philosophy of restrained, text-led, purpose-focused interaction.
- WENOVA implementation must use original project code, original design tokens and appropriately licensed assets.
- Do not copy proprietary Light Phone source, graphics, fonts, screenshots or branding.
- Verify current Light Phone product/software details from official Light sources before making factual comparisons in public-facing marketing.
- This document specifies a WENOVA product direction; it is not an official Light Phone specification and does not claim pixel-perfect parity.

---

## 20. Definition of done

The LightOS-inspired WENOVA experience is ready for release consideration when:

1. Home, Search and All apps satisfy the acceptance criteria.
2. Existing launcher features and all four modes remain functional.
3. Responsive and accessibility validation has been completed on real devices.
4. Android system boundaries are respected and documented.
5. Core navigation is fast, offline and predictable.
6. No critical crash, data-loss or navigation regression remains.
7. Automated CI passes and the debug APK is available for device testing.
8. Product documentation and screenshots reflect the actual implementation, not only the concept.

**The product test:** the interface should feel quieter without making the phone less capable.


---

## 21. Implementation-ready specification and repository alignment

This section makes the product brief actionable against the current WENOVA codebase. It deliberately distinguishes existing foundations from the new behavior required by this redesign.

### 21.1 Current repository baseline — preserve, do not rebuild

The current repository documentation describes a single-module Kotlin Android application using Jetpack Compose, Material 3, native Android APIs and Preferences DataStore. The redesign must extend that foundation.

**Existing capabilities to reuse (initial implementations; device validation may remain outstanding):**

- Android HOME/DEFAULT activity and first-run hand-off to Android Home settings.
- PackageManager-based installed-app catalogue, deduplicated by package.
- Native app launch intents and handling for unavailable apps.
- Package-change receiver while the Home screen is active.
- Shared favourites membership and ordering in Preferences DataStore.
- Local app-label/package-name search with deterministic relevance ranking.
- Adaptive app drawer grid/list, alphabetical navigation and sorting.
- App long-press actions including favourite toggle, Android App info, uninstall request and supported app-published shortcuts.
- Four existing modes: Minimal, Flow, Retro and Smart.
- Minimal swipe-up to All apps and swipe-down to focus search, independently configurable and scoped to the collapsed Minimal surface.
- Global Follow device / Light / Dark appearance.
- Existing first-run setup, profiles, backup/restore, widgets, media-session controls and Smart dashboard cards.

**Do not duplicate these systems.** Before implementation, inspect the current source and tests because documentation can lag code. Update Architecture, Features, Design System and Roadmap when behavior changes; do not mark physical-device validation complete based only on emulator or CI results.

### 21.2 Exact scope of the redesign

**In scope for Minimal:**

- Replace the current favourites tile/grid-first home composition with a calm, text-led list.
- Introduce the large clock/date hierarchy and immediately discoverable search.
- Make the full app library a simple, predictable text-led list by default, retaining the existing optional grid presentation where it is already supported.
- Refine row selection, focus, launch feedback, empty states and back behavior.
- Move any remaining advanced controls away from the home surface and into existing Settings.
- Reuse the shared app catalogue, favourites, search, appearance and preference models.

**Not in scope for the first redesign:**

- Rebuilding Flow, Retro or Smart.
- Replacing the system status bar, navigation bar, lock screen, notification shade, dialer or Settings.
- Adding contacts search, notification mirroring, a new Tool Library, cloud search or a new account.
- Adding a permanent Recent Apps section to Minimal without a separate product decision.
- Removing app icons from Flow/Retro or breaking existing app shortcuts.
- Changing profile, backup, widget or media-session semantics.

### 21.3 Home screen — detailed layout contract

The home screen should use a single vertically scrollable content column inside safe drawing insets.

**Top-to-bottom order:**

1. Date label, formatted using the user's locale and calendar settings.
2. Large clock, using the system 12/24-hour preference. Do not render a second battery/network row; Android already owns those indicators.
3. Search field with a leading search affordance and a clear action only when text exists.
4. Small section label such as FAVOURITES.
5. Ordered favourite rows.
6. Bottom navigation affordances: All apps and Settings.

The date/clock may be hidden independently only if the existing preference architecture can support it without cluttering the initial Settings experience. Default both visible. The greeting is off by default and is not part of the required MVP.

**Home row contract:**

- Full-width tappable row with app display label and a restrained trailing affordance, if needed.
- Minimum 48dp touch target; aim for a comfortable 56–64dp row at default font scale, subject to available height.
- No coloured icon tile, card background, badge, usage count or explanatory subtitle by default.
- Pressed/focused state uses a subtle tonal surface or clear underline/indicator; never rely on color alone.
- Tap launches immediately.
- Long-press opens a compact contextual menu; it must not launch the app.
- Reorder remains an explicit Manage action with drag-and-drop plus accessible Move up/Move down controls.
- Do not show permanent numeric prefixes such as 01/02 unless a user explicitly enables numbered navigation. The list should feel editorial, not like a debug menu.
- If the list is longer than the viewport, the entire page scrolls; no fixed footer may cover the last row.
- Do not auto-scroll the home screen on every return from an app unless the prior scroll position is no longer valid.

**Empty favourites state:**

- One concise sentence: “No favourites yet”.
- One primary action: “Choose apps”.
- Choose apps opens the existing app library in a management/select state if that can be supported cleanly; otherwise open All apps and provide the existing long-press Add to favourites action.
- No illustration, marketing paragraph, tutorial carousel or empty decorative card.

**Home visual wireframe:**

~~~text
┌────────────────────────────────────┐
│ SATURDAY, 19 DECEMBER               │
│                                    │
│ 09:41                              │
│                                    │
│ [ Search apps…                  ]  │
│                                    │
│ FAVOURITES                         │
│                                    │
│ Phone                           ›  │
│ Messages                        ›  │
│ Camera                          ›  │
│ Maps                            ›  │
│ WhatsApp                        ›  │
│                                    │
│                                    │
│ All apps                    Settings│
└────────────────────────────────────┘
~~~

The wireframe is conceptual. Actual spacing must be responsive and tested with system insets and large font scales.

### 21.4 Clock and date behavior

- Use Android's current local time and locale; do not hardcode sample dates or English weekday names.
- Respect 12/24-hour device preference and locale-specific date ordering.
- Update across minute boundaries without keeping the screen awake or running a permanent service.
- Refresh after timezone, locale, date and time changes.
- Avoid per-second recomposition unless a seconds display is explicitly introduced; seconds are not part of this design.
- Use tabular numerals where supported to reduce visual width jitter.
- Clock text must scale and wrap gracefully on narrow windows and at 2.0× font scale.
- Do not display a stale time after returning from background; refresh on resume.

### 21.5 Search — exact ranking and interaction contract

Search must use the existing in-memory app catalogue and existing deterministic matcher. The target order should remain consistent with the repository's current relevance model:

1. Exact display-label match.
2. Display-label prefix match.
3. Word-prefix match.
4. Package-name prefix match.
5. Substring match.
6. Stable alphabetical/package-name tie-break.

If the current implementation has additional ranking rules or tests, preserve those rather than replacing them solely to match this illustrative order.

**Interaction details:**

- Opening Search focuses the field and requests the IME because the user explicitly initiated search.
- Typing filters locally; no network access.
- The clear button clears the query but keeps Search open and focused.
- Back first dismisses the IME when it is visible; a subsequent Back returns to the prior launcher surface.
- Tapping a result launches that app.
- Keyboard/D-pad selection must have a visible focus state and TalkBack announcement.
- IME Search launches only a deliberately selected result. If no explicit result is selected, do not silently launch a match; use a predictable selection/focus behavior.
- A single result is not an instruction to auto-launch.
- Search opened from All apps returns to All apps when dismissed; Search opened from Home returns Home.
- Preserve query and selection only for the immediate back-and-forward navigation flow, not indefinitely across unrelated sessions.
- Do not show fake loading states for an in-memory operation.
- No results: retain the query, show “No apps found” and a clear action.
- Empty query: show a calm prompt, not an unrequested recent-activity feed.

**Search result row:**

- App label is primary.
- Optional icon follows the user's icon-visibility preference.
- Matching text may be highlighted subtly, but the full label remains readable.
- No package name in normal UI.
- Result rows meet touch-target requirements.
- Result order does not jump unpredictably while the user is typing.

### 21.6 All apps — detailed behavior

- Default Minimal presentation: alphabetical text list.
- Search remains available without consuming excessive vertical space.
- Keep the existing app catalogue and package-level deduplication.
- App icons may be hidden in strict text mode; if enabled, use small, unframed or restrained monochrome-compatible icons, not large colourful tiles.
- Alphabet rail is optional and should only appear when it improves navigation for the current width and app count.
- On compact widths, use a scrollable A–Z index or section jump control rather than squeezing the list.
- Keep the existing grid option available for users who prefer visual scanning; its preference must not leak into Flow's independent layout unless the existing app intentionally shares that setting.
- Maintain stable sort order when apps are installed, updated or removed.
- When an app disappears between rendering and tap, show concise feedback and refresh the catalogue.
- Long-press opens existing contextual actions. App Info and uninstall must continue to use Android-owned flows.
- Do not add category groupings, suggested apps, promotional placements or hidden apps without a separate specification.

### 21.7 Navigation state machine

Treat Home, Search, All apps, Manage favourites, Settings and contextual menus as explicit UI states. Avoid multiple independent booleans that permit impossible combinations (for example, Search and Manage favourites both appearing active).

Suggested conceptual states:

| State | Entry | Back behavior | Primary action |
|---|---|---|---|
| Home | Android HOME / Back to root | Remain at root | Search, favourite, All apps |
| Search(Home) | Tap home search | Hide IME, then Home | Launch selected app |
| All apps | Tap All apps / swipe-up | Return to origin | Launch selected app |
| Search(All apps) | Search from app library | Hide IME, then All apps | Launch selected app |
| Manage favourites | Explicit Manage action | Dismiss without losing changes | Reorder/remove |
| App actions | Long-press row | Dismiss menu | Favourite/App info/Uninstall |
| Settings | Settings entry | Return to origin | Change preference |

The actual implementation may use Compose navigation, a small sealed UI state or the current screen-state pattern. Do not add Navigation Compose or a new state-management framework just for this redesign if the existing implementation is simpler and testable.

### 21.8 Gesture behavior and OEM limitations

Current Minimal gestures already provide swipe-up to All apps and swipe-down to focus search, with independent preferences and a scope that avoids stealing app-list scrolling.

- Preserve these existing defaults and settings unless physical-device validation identifies a concrete conflict.
- Do not make a global edge gesture that competes with Android's system Back gesture.
- Do not intercept gestures over interactive rows, text fields or scrollable lists.
- Use touch slop and direction locking so vertical scrolling does not accidentally trigger a launcher action.
- Gesture actions must also have visible touch alternatives.
- Provide a way to disable each gesture independently.
- Test Nothing OS gesture navigation and three-button navigation.
- A third-party launcher cannot guarantee control of OEM-specific system gestures; document limitations rather than claiming universal behavior.

### 21.9 Settings and configuration — keep it lean

Reuse the existing Settings entry and existing settings infrastructure. The redesign should not introduce a large new settings dashboard.

**Minimal appearance settings (first release):**

- Theme: Follow device / Light / Dark (existing global setting).
- Text size: use Android system font scaling; do not add a duplicate slider initially.
- App icons in Minimal: Off by default; optional On if current icon rendering supports it cleanly.
- Favourite management: existing Manage flow.
- Home gestures: existing independent swipe-up and swipe-down toggles.
- Reset Minimal layout: restore Minimal presentation defaults while preserving installed apps, favourite membership and unrelated mode settings.

Do not expose settings for features that do not exist. Advanced features already in WENOVA (profiles, widgets, media controls, backup, Smart cards) remain in the existing Settings/Advanced surfaces and must not be copied onto Home.

### 21.10 Visual tokens — implementation guidance

Use centralized Material 3 color schemes and existing theme infrastructure. These are initial design targets, not a mandate to scatter hardcoded values:

| Token | Dark Minimal | Light Minimal | Use |
|---|---|---|---|
| Background | #080808 | #F7F7F5 | Main window |
| Surface | #151515 | #FFFFFF | Search and menus |
| Primary text | #F5F5F5 | #111111 | Clock and app labels |
| Secondary text | #A5A5A5 | #666666 | Date and section labels |
| Divider | #353535 | #DADADA | Section separation |
| Focus/selection | #D8D8D8 with dark text | #343434 with light text | Keyboard/D-pad selection |
| Error | Material semantic error | Material semantic error | Failure only |

- Strict monochrome applies to Minimal only.
- Follow device must retain the existing Android 12+ dynamic-color behavior where the product currently promises it; decide explicitly whether Minimal's strict monochrome overrides dynamic colors. Recommended: strict monochrome for Minimal while retaining Follow device for other modes, with an explicit theme option only if users request it.
- Never use a low-contrast grey for primary app labels.
- Validate all text, focus, disabled and pressed states using contrast testing.
- Use existing Material typography roles where possible; only clock and small section labels need dedicated styles.
- Avoid shadows, gradient backgrounds, excessive rounded cards and animation-heavy transitions.

### 21.11 Responsive layout rules

Use window size and safe insets rather than device model checks.

| Window width (dp) | Layout guidance |
|---:|---|
| < 360 | Compact gutters; single column; no persistent alphabet rail |
| 360–599 | Standard single-column home; optional scrollable A–Z index in All apps |
| 600–839 | Constrain reading width; avoid stretching rows edge-to-edge across a tablet |
| ≥ 840 | Center a readable content column or use a deliberate two-pane app-library layout; do not simply enlarge the clock indefinitely |

These are guidance bands, not hard-coded breakpoints. Also test short-height landscape, split-screen and foldable posture changes.

**Vertical constraints:**

- Use WindowInsets / safe drawing insets correctly.
- Home content scrolls as one column.
- Search results and app lists have their own scroll state only when needed.
- Do not place fixed bottom actions over scrollable content.
- IME appearance must resize or pan content without hiding the active result.
- Keep row touch targets at least 48dp at all supported sizes.
- At 1.3×, 1.5× and 2.0× font scales, allow text to wrap and let content scroll; never clip app labels or actions.

### 21.12 Accessibility and input contract

- TalkBack reads date, clock, search, section label and app rows in logical order.
- Clock/date should be announced as meaningful localized text, not separate digits with no context.
- Search exposes a label, hint and clear-button description.
- Each app row announces its app name and whether it is a favourite when that state is relevant.
- Long-press alternatives are available through a visible overflow/context action for users who cannot long-press.
- Reordering supports both drag and accessible Move up/Move down controls.
- Focus is visible for keyboard, D-pad and Switch Access.
- No state relies on colour alone.
- Support font scaling and display-size scaling.
- Respect animator duration scale and remove nonessential motion when reduced motion is requested.
- Test TalkBack with the IME open, in no-results state, in the app list, in the Manage dialog and in contextual menus.
- Ensure focus returns to the invoking row after a menu/dialog closes.

### 21.13 Android lifecycle and platform behavior

- The HOME activity must continue to be selectable through Android's normal Home app settings.
- Do not silently set WENOVA as default.
- Use Android's app launch intents; handle missing or disabled launch targets.
- Keep PackageManager discovery outside composable recomposition.
- Refresh catalogue after package add/remove/replace/change events using the existing lifecycle-scoped receiver.
- Invalidate stale icon/label cache entries after package updates.
- Reconstruct transient Intent/Drawable/Context objects; never persist them.
- Restore screen state sensibly after returning from an external app or process recreation.
- Avoid permanent services, wake locks or periodic polling for clock/search/home.
- Keep system dialogs and privileged actions Android-owned.
- Respect package visibility declarations and review Google Play policy before distribution.

### 21.14 Performance budgets and quality signals

These are engineering targets to measure, not claims about current performance:

- Home first meaningful content should appear without waiting for network or a fresh full package scan.
- Typing into local app search should feel immediate; target a p95 local filtering time below 50 ms for a typical catalogue of 300 apps on the reference device.
- Scrolling a 300+ app list should avoid sustained jank; use LazyColumn/Lazy grids and stable keys.
- No package query, disk read or icon decode should run synchronously on the main thread.
- Avoid loading app icons when strict text mode hides them.
- Avoid unnecessary recompositions of the clock, search results and unrelated settings.
- Measure cold start, frame timing, memory and battery on Nothing Phone (2), then one compact/low-memory Android device.
- Do not add analytics or telemetry merely to measure local UI performance; use local profiling and test builds first.

### 21.15 Error, empty and recovery states

| Scenario | Required behavior |
|---|---|
| No favourites | Simple message + Choose apps action |
| No launchable apps | Explain briefly; retain Settings and recovery |
| App uninstalled | Remove stale row/favourite safely and refresh catalogue |
| Launch intent unavailable | Brief feedback; refresh catalogue |
| Search has no match | Preserve query; show No apps found + clear |
| Search interrupted by rotation/window resize | Preserve query and selection where possible |
| DataStore read/write failure | Keep app usable with safe in-memory/default state; log diagnostic details without user data |
| Gesture disabled | Visible All apps/Search affordance remains |
| Permission denied for optional feature | Core launcher remains fully usable; do not repeatedly prompt |
| Theme change | Update surfaces/status-bar contrast without losing navigation state |

### 21.16 Test plan — required before declaring the redesign complete

**Unit tests:**

- Existing app matching and ranking remains deterministic.
- Favourite membership/order serialization and stale-package reconciliation.
- Home display list derives from shared favourites without mutating them.
- Search state transitions and Back stack.
- Preference defaults and migration/compatibility for existing installations.
- Clock/date formatting for 12/24-hour and representative locales.
- Sorting behavior when apps are added, removed or renamed.

**Compose UI tests:**

- Home hierarchy and absence of removed clutter.
- Empty, one-favourite, several-favourites and long-favourites states.
- Search focus, IME visibility, clear, result selection, no-results and Back behavior.
- Text-led All apps list, optional grid preference and alphabet navigation.
- Long-press/context actions and accessible alternatives.
- Reorder controls and persistence.
- Theme changes and system bar contrast.
- Large font and compact-window scrolling.

**Instrumentation/device tests:**

- Set WENOVA as default HOME using Android settings.
- Launch apps with and without launch intents where reproducible.
- Install/update/uninstall an app while WENOVA is active.
- Return from external apps and validate restored state.
- Test gesture navigation and three-button navigation.
- Test process death/recreation and device restart.
- Test Nothing OS on the Nothing Phone (2), plus a standard Android emulator/device.
- Test TalkBack, keyboard/D-pad, 1.0×, 1.3×, 1.5× and 2.0× font scales.
- Test portrait, landscape, split-screen and compact width.
- Test offline mode and confirm Home/Search/All apps still work.

**Release gate:** no P0/P1 navigation, data-loss, crash, accessibility or layout defects. Any untested OEM behavior must be marked unverified, not passed.

### 21.17 Rollout, compatibility and rollback

- Keep the redesign inside the existing Minimal mode and preserve the other three modes.
- Preserve current DataStore keys and serialized favourite membership/order. A visual redesign must not require a destructive preference migration.
- If a new preference is required, provide a safe default for existing users and a migration test.
- Keep a simple route back to the prior Minimal presentation during development (debug flag or reversible preference) until the new UI has passed device validation; do not expose experimental toggles to ordinary users without a product decision.
- Do not alter profile/backup schemas unless the new preference must be backed up; if changed, version and test import from older backups.
- If the redesign causes a regression, revert the presentation change independently of the shared app catalogue/favourites foundation.
- Update screenshots and docs only after the actual implementation is verified.

### 21.18 Documentation synchronization

When implementation begins or changes, keep these files consistent:

- `docs/LIGHTOS_INSPIRED_EXPERIENCE.md`: detailed target behavior and acceptance.
- `docs/FEATURES.md`: implemented/planned status, with no feature marked implemented before it exists.
- `docs/DESIGN_SYSTEM.md`: actual Minimal tokens, component inventory and motion behavior.
- `docs/ARCHITECTURE.md`: only real architecture changes; keep current vs target clearly separated.
- `docs/ROADMAP.md`: phased implementation and physical-device validation status.

Do not update the roadmap by checking every target item merely because this specification exists.

### 21.19 Implementation task breakdown

Recommended PR-sized sequence after this specification is accepted:

1. **Baseline and screenshot audit:** capture current Minimal on Nothing Phone (2), emulator compact/standard widths and large font; list current components and preferences to preserve.
2. **Design tokens and shared row:** centralize Minimal monochrome tokens; build/test reusable text row, section label, search field and clock/date components.
3. **Home composition:** replace Minimal tile-first favourites presentation with the agreed vertical list; preserve membership, order, Manage and empty-state behavior.
4. **Search refinement:** connect the home search entry to the existing matcher; add explicit focus, IME, selection and back-stack tests.
5. **All apps refinement:** make text list the default in Minimal while preserving existing optional grid, app actions and alphabet navigation.
6. **Responsive/accessibility pass:** validate insets, font scales, TalkBack, D-pad, landscape, split-screen and compact screens.
7. **Device validation and cleanup:** Nothing Phone (2) test, performance profiling, screenshots, docs synchronization and CI.

Each PR must be independently buildable, preserve existing modes and include tests for the behavior it changes.

### 21.20 Final product quality bar

The redesign succeeds only if it is simpler without becoming harder to use:

- A first-time user can find Search and All apps without explanation.
- A favourite app launches in one tap.
- Any installed app is discoverable without knowing its icon.
- Search never launches the wrong app automatically.
- Favourites never disappear or reorder unexpectedly.
- Android's own system controls remain accessible and familiar.
- The UI is readable and navigable with TalkBack and large text.
- The minimalist appearance does not slow down the existing app catalogue or compromise other WENOVA modes.

**The test:** WENOVA should feel quieter at first glance and faster in everyday use, while remaining a capable Android launcher.


---

# Appendix A — LightOS interaction model: in-depth product specification

> This appendix translates the Light Phone / LightOS design philosophy into an original WENOVA experience. It is a behavioral and visual reference, not a pixel-for-pixel reproduction or a claim that WENOVA runs LightOS. The target remains a normal Android launcher.

## A1. What “LightOS-inspired” means for WENOVA

LightOS should be understood as a focused, tool-oriented interaction model rather than simply a black-and-white skin. Its defining product ideas are:

1. **Tools, not feeds:** the interface presents useful destinations and actions instead of trying to keep the user scrolling.
2. **A legible starting point:** time and the next useful action are immediately apparent.
3. **A short navigation path:** users can reach a tool by direct selection or a small number of predictable steps.
4. **Low visual noise:** restrained colour, few containers, consistent alignment and typography doing most of the work.
5. **Intentional friction:** destructive or consequential actions require confirmation; ordinary navigation remains fast.
6. **User-directed use:** the launcher does not create engagement loops, autoplay, streaks, badges or usage pressure.
7. **A coherent tool list:** destinations feel like parts of one system even when they open separate Android applications.

For WENOVA, these principles apply to the redesigned Minimal mode. WENOVA remains an Android launcher and does not become a closed device operating system. Installed Android apps remain available through All apps and search.

### A1.1 What to borrow and what not to copy

| Borrow as a design principle | WENOVA implementation |
|---|---|
| Tool-first navigation | A simple, ordered list of useful destinations |
| Quiet home surface | Clock, date, search, favourites and All apps |
| Text-led presentation | App and destination labels are primary |
| Restrained palette | Near-monochrome surfaces with one optional accent |
| Predictable movement | Explicit Back, Home, open and dismiss behavior |
| Reduced visual stimulation | No feed, promotional cards, badges or decorative metrics |
| Focus on the task | Launch the selected Android app without an unnecessary intermediate screen |

Do not copy proprietary assets, logos, exact artwork, typography files, source code or undocumented behavior. Do not imply that WENOVA has the same hardware, system privileges or built-in tools as a Light Phone.

## A2. Experience modes and identity

LightOS-inspired is the design direction for **Minimal**, not an additional mode.

| WENOVA mode | Product identity | Expected visual character |
|---|---|---|
| Minimal | Calm, text-first, tool-oriented | Monochrome, spacious, low decoration |
| Flow | Fast access and efficient navigation | More information density, quick actions |
| Retro | Deliberately nostalgic interface | Retro visual language and controls |
| Smart | Contextual information and launcher assistance | Richer cards and contextual surfaces |

Mode selection remains a WENOVA-level preference. It should live in Settings or the existing mode-management surface, never as a permanent home-screen header. Switching modes must not reset favourites, installed-app discovery, app ordering, profiles or user data.

## A3. Minimal home: exact content hierarchy

The Minimal home should be composed in this order:

1. Native Android status bar, where the device configuration allows it.
2. Date, aligned consistently with the clock.
3. Large digital clock.
4. A subtle divider or spacing boundary, not a card.
5. Search entry.
6. A small section label such as “Favourites”.
7. Ordered text rows for the user's favourites.
8. A bottom navigation affordance for All apps.
9. A low-emphasis Settings entry, available without competing with the main actions.

The screen must not contain a mode picker, profile switcher, widget manager, media setup card, onboarding explanation, memory meter, app-count statistic, promotional message or persistent numeric row prefixes.

### A3.1 Home wireframe

```text
┌────────────────────────────────────┐
│ SATURDAY, 19 DECEMBER         9:41 │
│                                    │
│ 09:41                              │
│                                    │
│ ────────────────────────────────── │
│                                    │
│ Search apps                        │
│                                    │
│ FAVOURITES                         │
│ Phone                            › │
│ Messages                         › │
│ Camera                           › │
│ Maps                             › │
│ Music                            › │
│                                    │
│                                    │
│ All apps                     ⚙     │
└────────────────────────────────────┘
```

This is a hierarchy sketch, not a fixed pixel layout. The native status bar may already show the time; the large clock is still a deliberate home-screen anchor. Avoid duplicating status information in a way that looks like two competing system clocks.

### A3.2 Clock and date

- Use the device's local time zone and locale.
- Respect the user's 12-hour or 24-hour system preference.
- Update at the correct minute boundary; do not continuously animate seconds by default.
- Use tabular numerals where the selected font supports them, preventing digit-width jitter.
- Date formatting follows the device locale. Do not hardcode English weekday or month names.
- The clock must remain readable with large font settings and landscape layout.
- A clock tap has no action by default. An optional clock action may open the system Clock app if a clear preference is added.
- If the system time changes, the displayed value must refresh without requiring launcher restart.
- Do not show weather, battery percentage, steps, calendar agenda or motivational text by default. These may be considered later as explicitly enabled, low-noise options.

### A3.3 Favourites list

- Each row is a full-width, easy-to-tap destination with a clear label.
- The default row contains the app label and a subtle trailing affordance only if it improves discoverability.
- App icons are off by default in Minimal. If offered, use a small, visually quiet treatment; never restore large colourful tiles as the default.
- No permanent ordinal numbers.
- Tap launches immediately.
- Long-press opens a contextual menu; it must not launch the app.
- Reordering is available through an explicit Manage favourites surface or an intentional drag gesture.
- Provide accessible Move up and Move down actions as an alternative to drag.
- Favourites retain their order and membership when the user switches to another WENOVA mode.
- A removed app is reconciled safely; the launcher must not crash or leave a dead row.
- Do not automatically promote frequently used apps. Any future suggestions must be opt-in and clearly distinguishable from user-pinned favourites.

### A3.4 Empty and short-list home

- With zero favourites, show a short explanation such as “Add apps to favourites” and a direct All apps action.
- With one or two favourites, do not fill space with decorative cards or suggested content.
- With many favourites, allow vertical scrolling while keeping All apps reachable.
- On short screens, content scrolls rather than clipping the final row or bottom actions.
- On very large screens, do not stretch row spacing excessively; use a readable content width and consistent left alignment.

## A4. Tool-oriented navigation model

LightOS-inspired navigation should feel like moving through a concise list of tools. In WENOVA, a “tool” is a destination, not necessarily a native feature implemented by the launcher.

### A4.1 Destination categories

| Destination type | Examples | WENOVA behavior |
|---|---|---|
| Installed app | Phone, Messages, Camera, Maps, Music | Launch the app through Android |
| Launcher surface | Search, All apps, Favourites | Navigate within WENOVA |
| WENOVA management | Appearance, Gestures, Favourites | Open the relevant Settings screen |
| Android system surface | App info, system settings, default-home selection | Delegate to supported Android intents |
| Future first-party tool | A WENOVA utility implemented in-app | Open only when the feature is complete and supported |

Do not display fake first-party tools that simply lead to an unavailable screen. If an app is not installed, either omit it from the default tool list or show it only in a clearly identified optional shortcut-management surface.

### A4.2 Tool-list behavior

- Use a single-column vertical list in Minimal.
- Sort user-pinned destinations by user-defined order.
- Keep the All apps catalogue alphabetically sorted by default.
- Distinguish pinned destinations from the complete app catalogue.
- A row must have one obvious primary action: open.
- Secondary actions belong in a contextual menu, not as multiple tiny icons in every row.
- Use consistent row height, baseline, left edge and divider treatment.
- Avoid category headers unless they genuinely improve scanning.
- If categories are introduced later, users must be able to understand and change them; never silently classify apps based on unreliable guesses.

### A4.3 Opening a destination

1. User taps a row or result.
2. WENOVA resolves the installed launch target using the existing app catalogue.
3. WENOVA invokes the Android launch intent.
4. Android owns the app transition.
5. When the user returns, WENOVA restores a sensible home or prior launcher surface.

If launch resolution fails because the app was removed, disabled or restricted, show concise feedback and refresh the catalogue. Do not leave the user on a dead screen or repeatedly retry an invalid intent.

## A5. Search: the universal shortcut

Search should be the fastest way to reach an installed app that is not already visible.

### A5.1 Search entry

- Search is visible on the home screen as a simple text field or clearly labeled row.
- Tapping it opens a dedicated search surface and focuses the input.
- The keyboard appears because the user explicitly requested search.
- The input remains visible above the results and does not disappear behind the keyboard.
- A clear button appears when there is a query.
- Back first dismisses the keyboard when the platform's normal IME behavior requires it; a subsequent Back returns to the prior launcher surface.
- Returning from an opened app should not unexpectedly restore an old query unless the user is returning to the same search session.

### A5.2 Search ranking

Use the existing local search implementation and make the ranking deterministic:

1. Exact display-label match.
2. Display-label prefix match.
3. Word-prefix match.
4. Package-name prefix match.
5. Display-label substring match.
6. Package-name substring match.

Tie-break alphabetically by normalized display label, then package name. Search should be case-insensitive, whitespace-trimmed and accent-tolerant where practical. Avoid network search for the installed-app catalogue.

### A5.3 Search result design

- One result per launchable app under the repository's existing package deduplication policy.
- Show the app's display label clearly.
- A small icon is optional; text remains dominant.
- Do not show irrelevant package identifiers unless useful for disambiguation.
- Highlight the matching text only if it remains subtle and accessible.
- Result rows should have generous touch targets.
- Do not show arbitrary usage scores, app install dates or popularity indicators.

### A5.4 Keyboard and selection behavior

- Typing always edits the query; number keys must never be intercepted as result shortcuts while the text field owns focus.
- Enter/Search launches the explicitly selected result.
- If there is no explicit selection, the first result may be selected as a visible default, but do not auto-launch merely because there is one match.
- Arrow-key navigation must work for hardware keyboards.
- TalkBack must announce the app label and selection state.
- No-results state offers a clear-query action and a route to All apps.
- Search must never silently broaden into contacts, messages, call history, files or cloud accounts. Any future non-app search scope requires explicit opt-in and appropriate permission.

## A6. All apps: complete catalogue, quiet presentation

All apps is the complete escape hatch and must remain comprehensive even though the home screen is intentionally sparse.

### A6.1 Default list

- Single-column alphabetical list in Minimal.
- Search available at the top.
- Optional A–Z fast-scroll rail when the screen has enough room.
- App labels are the primary content.
- Small app icons may be enabled as a preference.
- Alphabetical ordering is the default; optional sort choices can remain in the existing app drawer settings.
- Preserve the existing optional grid/list drawer presentation where supported. Minimal defaults to list; this does not mean removing grid mode from WENOVA.

### A6.2 A–Z navigation

- Tapping a letter jumps to the first matching label.
- Letters with no matching apps should be disabled or skipped.
- On narrow displays, prefer a compact accessible control over a rail that steals width from labels.
- Provide an equivalent non-gesture route, such as an alphabet picker or search.
- TalkBack users must be able to navigate the same content without relying on a visual rail.

### A6.3 Context menu

Long-press or an explicit overflow action may expose:
- Add to favourites / Remove from favourites.
- App info (Android-owned).
- Uninstall (Android-owned confirmation flow, where available).
- App shortcuts published by the app and exposed by Android.
- Hide from a WENOVA surface, only if a clear reversible hidden-app model exists.

Do not put destructive actions directly beside the primary row tap. Do not claim an app was uninstalled until Android confirms the system flow.

## A7. Visual design language

The visual system should communicate calm and clarity, not imitate an e-ink display literally. WENOVA runs on varied Android screens, including OLED and LCD panels.

### A7.1 Palette

Recommended semantic tokens:

| Token | Light theme | Dark theme | Usage |
|---|---|---|---|
| Background | Warm off-white | Near-black charcoal | Main screen |
| Surface | White / very light neutral | Deep charcoal | Only for necessary overlays |
| Primary text | Near-black | Warm white | Clock, labels |
| Secondary text | Mid neutral grey | Soft grey | Date, helper text |
| Divider | Very light neutral | Dark neutral | Section separation |
| Accent | Muted single accent | Same accent adjusted for contrast | Focus and selected state |
| Destructive | Accessible red | Accessible red | Destructive confirmation only |

Use semantic Material 3 colour roles where possible, but avoid Material's default high-colour card-heavy appearance in Minimal. Validate text contrast rather than choosing low contrast merely to look subtle.

### A7.2 Colour rules

- Monochrome is the default, not a forced restriction.
- One restrained accent is enough for selected/focused states.
- Do not colour each app row using its app icon.
- No gradients, glass effects, heavy shadows, glowing borders or decorative backgrounds in Minimal.
- Colour must communicate state, not decoration.
- Error and destructive colours are reserved for actual errors and destructive actions.
- Respect Android's system contrast and theme preferences where possible.

### A7.3 Typography

- Use a clean system sans-serif or the existing approved font stack.
- Clock: largest text on the screen, with stable digit widths.
- Section label: small but readable, medium weight, optional modest letter spacing.
- App labels: comfortable body size and regular/medium weight.
- Secondary metadata: smaller, but never below accessible readability.
- Avoid excessive all-caps text.
- Respect Android font scale; do not clamp users to a fixed size.
- Long app names should wrap or ellipsize predictably without overlapping trailing actions.

### A7.4 Spacing and geometry

- Use a consistent spacing scale based on the existing WENOVA design system.
- Align date, clock, search and favourites to a common content edge.
- Use whitespace to separate groups; do not wrap every group in a card.
- Rows should be comfortably tappable (target at least 48dp high).
- Keep visual separators subtle and consistent.
- Use rounded corners sparingly for overlays or controls that need a boundary, not as decoration on every row.

## A8. Motion, transitions and feedback

Motion should explain state changes, not entertain.

- Use short, restrained transitions when moving between Home, Search and All apps.
- Avoid parallax, bouncing, spring-heavy movement, continuous animation and animated backgrounds.
- Respect Android's animator-duration scale and reduced-motion preferences.
- Do not animate the clock every second.
- Search result updates should not cause the entire list to visibly jump; preserve stable keys and scroll position where possible.
- Launching an app should use normal Android activity transitions.
- Reordering favourites should provide clear drag feedback and a completion state.
- A successful favourite toggle should be acknowledged with a subtle state change or accessible announcement.
- Errors should be communicated through a concise message, not a blocking full-screen dialog unless user action is required.

## A9. Gesture and hardware interaction contract

Gestures are optional accelerators. Visible controls remain available for discoverability and accessibility.

| Gesture / input | Proposed Minimal behavior | Fallback |
|---|---|---|
| Tap favourite | Launch app | Same |
| Tap Search | Open focused search | Search remains visible |
| Swipe up on home | Open All apps if enabled | Tap All apps |
| Swipe down on home | Open Search if enabled | Tap Search |
| Back | Close keyboard/overlay or return to prior launcher surface | Android Back |
| Home | Return to launcher home when WENOVA is active HOME | System HOME |
| Long-press favourite | Open contextual actions | Manage favourites |
| Hardware keyboard arrows | Move through results/list | Touch navigation |

- Keep existing independently configurable swipe settings.
- Do not claim that WENOVA can override every OEM edge gesture, notification gesture, navigation mode or hardware button.
- Avoid gesture conflicts with Android system navigation and accessibility services.
- Do not make a hidden gesture the only way to reach a core feature.

## A10. Settings designed around the minimalist model

Settings is a secondary destination, not a dashboard.

### A10.1 Minimal settings structure

1. **Appearance**
   - Follow system / Light / Dark.
   - Minimal colour treatment.
   - Typography and density.
   - Optional small app icons.
2. **Home**
   - Clock and date visibility.
   - Favourite management.
   - Search entry presentation.
   - All apps entry.
3. **Navigation**
   - Swipe-up and swipe-down actions.
   - Gesture enable/disable.
   - Back and keyboard behavior guidance.
4. **Apps**
   - App drawer list/grid.
   - Sorting and alphabet navigation.
   - Hidden-app management, if implemented.
5. **Modes**
   - Minimal, Flow, Retro and Smart selection.
   - Brief descriptions of how each mode changes the experience.
6. **Advanced**
   - Existing profiles, widgets, media, backup/restore and other WENOVA capabilities.
   - Keep these features available; do not put their controls on the Minimal home screen.
7. **About**
   - Version, permissions explanation, open-source/licence notices where applicable and support information.

### A10.2 Settings behavior

- Use clear labels and short descriptions.
- Group related settings.
- Explain consequences before changing a setting that alters navigation or removes content.
- Persist preferences using the existing DataStore model.
- Preserve existing preference keys where possible; migrations must be explicit and tested.
- Provide reset-to-default for Minimal presentation without resetting favourites or other user data.
- Do not add a setting unless it controls a real behavior.

## A11. Android platform integration and boundaries

WENOVA is a launcher application, not a system image or custom Android ROM.

- Launch apps with Android intents and the existing PackageManager catalogue.
- Let Android own permissions, uninstall confirmation, app info, notification shade, quick settings, lock screen, dialer and system Settings.
- Use supported system-panel or Settings intents for system destinations.
- Do not promise silent toggling of restricted connectivity or privacy settings.
- Do not request notification access, contacts access, accessibility service privileges or device-admin privileges just to create a minimalist appearance.
- Request a permission only when a shipped feature requires it, explain why, and provide a useful experience when declined.
- Keep package-change observation lifecycle-scoped and avoid leaking receivers.
- Reconcile disabled, suspended, removed, archived or otherwise unavailable packages safely.
- Handle OEM-specific launch-intent differences without assuming every manufacturer behaves identically.

## A12. Responsive behavior

The LightOS-inspired experience must not be designed for one screenshot size only.

### A12.1 Compact phones

- Keep one content column.
- Prioritize clock, Search and a useful number of favourites.
- Avoid a narrow A–Z rail if it makes app labels unreadable.
- Allow scrolling instead of compressing text.

### A12.2 Standard phones

- Use the recommended hierarchy and balanced whitespace.
- Keep content aligned to a consistent left edge.
- Ensure bottom actions are reachable above system navigation insets.

### A12.3 Large phones and foldables

- Avoid stretching text across the full width.
- Use a centered or bounded content column.
- On unfolded screens, preserve the same hierarchy with more whitespace rather than adding dashboard widgets.
- On fold transitions, recalculate available space and retain the user's current query and sensible list position.

### A12.4 Landscape and split-screen

- Reduce oversized vertical spacing.
- Keep Search and All apps usable.
- Allow the content to scroll.
- Do not assume the launcher always occupies the full screen.
- Recalculate insets and dimensions after configuration changes.

### A12.5 Font scaling

- Test at default, 1.3x and 2.0x font scales.
- Allow labels to wrap when necessary.
- Avoid fixed-height containers that clip large text.
- Ensure the clock does not push all navigation controls off-screen without a scroll path.

## A13. Accessibility and inclusive interaction

Minimalism is not an excuse to remove labels or shrink controls.

- Every tappable row has a meaningful TalkBack label and role.
- Touch targets are at least 48dp where practical.
- Colour is never the only indication of selection or error.
- Focus order follows the visible top-to-bottom hierarchy.
- Hardware keyboard navigation is supported.
- Drag-and-drop has non-drag alternatives.
- Text contrast meets WCAG AA guidance for applicable text sizes.
- Dynamic type and display scaling are respected.
- Reduced motion is honored.
- Search results announce updates without reading the entire list repeatedly.
- Avoid ambiguous icon-only controls; label Settings and Search.
- Test with TalkBack and switch access where feasible.

## A14. Privacy and attention policy

The default Minimal experience should be local-first and quiet.

- No analytics or tracking is required for core launcher navigation.
- No app usage tracking to reorder favourites.
- No notification-content reading for home-screen decoration.
- No contact/message indexing by default.
- No advertisements, sponsored apps or promoted placements.
- No engagement streaks, badges, nudges or guilt-oriented reminders.
- Keep app labels, favourites and preferences on-device unless the user explicitly uses an existing backup feature.
- If backup includes launcher preferences, explain what is included and where the backup is stored.

## A15. Performance and reliability expectations

- Home should render from already available local state without a network dependency.
- Avoid blocking the first frame on full app-catalogue processing.
- Keep app list stable during package refresh.
- Use stable keys for app rows.
- Avoid recomputing expensive search ranking on every unrelated recomposition.
- Debounce only if profiling shows it is needed; local app search should feel immediate.
- Preserve scroll position when appropriate.
- Handle empty, loading and error states explicitly.
- Never crash because an app disappears between listing and launch.
- Avoid adding a new database or duplicate app catalogue for this design.

## A16. State and navigation model

Recommended high-level states:

| State | Entry | Back behavior | Primary action |
|---|---|---|---|
| Home | Launcher root | Remain on home / normal system behavior | Search, favourite, All apps |
| Search | Tap Search or configured gesture | Dismiss IME, then return to previous surface | Launch selected result |
| All apps | Tap All apps or configured gesture | Return to prior surface | Launch or manage app |
| App actions | Long-press app row | Dismiss menu | Favourite, App info, shortcut |
| Settings | Settings entry | Return to invoking surface | Change preference |
| Android system surface | App info / system intent | Android controls return | Complete or cancel system action |

Use a single source of truth for the current launcher destination. Avoid independent booleans that can create impossible combinations such as Search and Settings both appearing active. Restore state safely after process recreation; do not persist transient keyboard visibility or stale selection as durable preferences.

## A17. Acceptance criteria for the LightOS-inspired Minimal experience

The implementation is not complete until all of the following are true:

### Home
- [ ] Home shows date, large clock, Search, favourites, All apps and a secondary Settings route.
- [ ] No permanent numeric prefixes appear beside favourite apps.
- [ ] No profile, widget, media setup or mode controls clutter the home surface.
- [ ] Favourites are text-first by default.
- [ ] Empty favourites state gives a clear route to add apps.
- [ ] Home scrolls correctly on short screens and large font sizes.

### Search
- [ ] Search focuses the input and opens the keyboard on explicit entry.
- [ ] Results update locally as the user types.
- [ ] Ranking is deterministic and case-insensitive.
- [ ] Numeric typing is never stolen by result shortcuts.
- [ ] No result auto-launches without user action.
- [ ] Back and keyboard dismissal are predictable.

### App library
- [ ] Every launchable app exposed by the existing catalogue is reachable.
- [ ] Alphabetical list is the Minimal default.
- [ ] Existing optional grid/list support is preserved.
- [ ] App actions delegate to Android where required.
- [ ] Package changes reconcile the visible list and favourites.

### Design and accessibility
- [ ] Light and dark themes are readable and contrast-checked.
- [ ] App labels, clock and date respect system font scaling and locale.
- [ ] Tap targets, TalkBack semantics and keyboard focus order are verified.
- [ ] Reduced-motion settings are respected.
- [ ] Compact, standard, large, landscape and split-screen layouts are tested.

### Compatibility
- [ ] Flow, Retro and Smart still work as separate modes.
- [ ] Favourites and app catalogue are not duplicated.
- [ ] Existing preference data and backups remain compatible or have tested migrations.
- [ ] Android-owned system surfaces remain Android-owned.
- [ ] No network is required for core Minimal navigation.

## A18. Delivery sequence

Implement in vertical slices and keep the launcher usable after each slice.

1. **Foundation:** confirm shared app catalogue, favourites, navigation state and preference keys.
2. **Home composition:** build the text-first Minimal home with clock, date, Search, favourites and bottom actions.
3. **Search polish:** focus/IME behavior, ranking, selection, empty state and Back behavior.
4. **All apps polish:** list-first Minimal presentation, alphabet navigation and contextual actions.
5. **Visual system:** monochrome semantic tokens, typography, spacing, light/dark themes and restrained motion.
6. **Settings integration:** expose only meaningful Minimal preferences; retain advanced WENOVA features.
7. **Responsive/accessibility pass:** font scaling, TalkBack, keyboard, landscape, foldable and split-screen.
8. **Regression:** verify Flow, Retro, Smart, backup/restore, profiles, package updates and app launch behavior.

Do not combine a full visual redesign with a risky rewrite of app discovery, storage or Android intent handling. Keep the change reversible and isolate Minimal-specific presentation from shared launcher services.

## A19. Explicit product decisions and deferred ideas

| Topic | Decision for first implementation | Revisit only when |
|---|---|---|
| App icons on Minimal home | Off by default; optional small icons may be offered | Usability testing shows labels alone reduce recognition |
| Permanent item numbers | Do not show | A specific keyboard-first mode is designed |
| Widgets on Minimal home | Not in the default layout | A single genuinely useful, opt-in widget is proven |
| Notification summary | Not part of MVP | Privacy model and Android permission flow are designed |
| Contacts in search | Not in MVP | User opt-in and permission UX are implemented |
| Built-in phone/messages tools | Use installed Android apps | WENOVA commits to building and maintaining native replacements |
| Usage-based suggestions | Off | Explicit opt-in model and clear user value are validated |
| New LightOS mode | Do not add | A distinct mode is justified beyond the Minimal redesign |
| Exact LightOS replication | Not a goal | Never; maintain WENOVA's own identity |

## A20. Product quality bar

A successful result should feel quiet without feeling empty, minimal without hiding functionality, and simple without being simplistic. The user should understand where they are, what a row does, how to get back, and how to reach every installed app. The visual design should be recognizable as WENOVA, while the interaction philosophy is inspired by LightOS.

The final test is practical: a first-time user should be able to launch a favourite, search for an unfamiliar app, browse All apps, return Home and change a basic setting without explanation or onboarding.


---

## Implementation status — first vertical slice

**Branch:** `feat/lightos-minimal-first-implementation`

The first runtime slice applies the core Minimal home hierarchy without introducing a new launcher mode or replacing shared Android services.

### Implemented in this slice

- Replaced the Minimal wordmark/settings header with a locale-aware date and a large live clock. The clock follows the device's 12/24-hour preference and refreshes while Minimal is active.
- Removed the rounded search card from Minimal. Search is now a quiet, full-width text entry row with a thin divider and a clear-query action.
- Replaced the favourite icon-tile grid on the Minimal home with ordered, full-width text rows. Tapping a row launches the app; the existing favourite manager still owns membership and ordering.
- Replaced the empty decorative favourite card with short, actionable guidance and a direct All apps route.
- Made All apps a distinct destination from the collapsed Minimal home rather than stacking the home favourites above the catalogue.
- Added an explicit Home action and predictable Android Back handling: Back dismisses the keyboard, clears the transient query and returns from All apps to the Minimal home.
- Made the Minimal app library list-first. Its list rows use app names without app icons or card surfaces; favourite toggles and contextual long-press actions remain available. Grid view remains optional.
- Kept Settings available from the Minimal home footer and from the app/search results toolbar.
- Preserved the existing app catalogue, search ranking, package refresh, app launch intents, favourites, A–Z navigation, sort controls and DataStore preferences.
- Left Flow, Retro and Smart rendering paths unchanged.

### Deliberate boundaries

- The shared grid/list preference is interpreted in reverse only while Minimal is active so the existing default produces a list in Minimal and a grid in the other modes. No new preference key or migration is introduced.
- Minimal-specific icon-size and compact-spacing preferences remain relevant to its optional grid presentation; app names remain visible in both list and grid presentations.
- The app catalogue and search remain installed-app-only. Contacts, notification content and cloud search are not added.
- The date and time use Android locale and time-format settings. No network access or background service is required.

### Validation still required

- Android CI and unit-test results for this implementation branch.
- Compose visual inspection at compact and standard widths, landscape and larger font scales.
- Physical-device checks for Nothing Phone (2), especially keyboard focus, swipe-to-search, swipe-to-apps, system Back and returning from a launched app.
- Regression checks for Flow, Retro and Smart.

This is the first vertical slice, not the completion of the entire interaction specification. Follow-up slices should refine search focus/selection and app-library interactions, then complete responsive/accessibility and physical-device validation.


---

## Implementation status — Minimal search/navigation polish

**Branch:** `feat/minimal-search-navigation-polish`

This follow-up slice improves the transition between the Minimal home, search and app library without changing shared search ranking or app discovery.

- A new Minimal query or a switch between Home/All apps and list/grid presentation resets the active results viewport to the first item. Results therefore do not inherit a stale scroll position from an earlier query.
- A no-results search state now explains what happened and offers a visible **Clear search** action.
- Clear search keeps the search field focused and reopens the keyboard so the user can immediately try another term.
- An empty All apps state offers a direct return to Home.
- Search matching, ranking, package-name matching and installed-app scope are unchanged.
- Flow and Retro search behavior is intentionally unchanged.

Validation still required: CI, keyboard/IME behavior on physical Android devices, TalkBack announcement order, large font scales and regression checks for all four modes.

## Responsive clock and large text

The Minimal clock now derives its base text size from the available window width and Android's configured font scale. It stays on one line in narrow windows and reduces its base size as system text scaling increases, while remaining large on standard and wide layouts. This is an initial layout safeguard, not a substitute for full device testing at 1.0×–2.0× font scales.

## Repository alignment and current status — 2026-12-19

This specification remains the detailed product/UX source for the LightOS-inspired **Minimal** mode. It is not a fifth mode and does not replace Flow, Retro or Smart.

Merged runtime slices now cover:
- Locale-aware live clock/date and a text-first, ordered favourites home.
- Quiet search entry, local ranked results and explicit Clear Search recovery.
- A list-first All apps destination with optional grid presentation.
- Search/result scroll reset, empty-catalogue recovery and Back navigation.
- Responsive clock sizing for narrow windows and larger Android font scales.

Still not claimed as complete:
- Physical-device validation on Nothing Phone (2) and other OEMs.
- Full TalkBack and large-font audit across all modes.
- Landscape, split-screen, foldable and process/lifecycle validation.
- Deferred concepts in this specification (such as folders, alternate search providers or deeper customization) that are not listed as implemented in the repository's [implementation status](IMPLEMENTATION_STATUS.md).

When this document's earlier delivery-plan wording conflicts with the current repository status, use [IMPLEMENTATION_STATUS.md](IMPLEMENTATION_STATUS.md) for what is merged and [ROADMAP.md](ROADMAP.md) for remaining project work.
