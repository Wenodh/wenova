# WENOVA — LightOS-Inspired Minimalist Launcher Experience

> **Document type:** Product, UX and implementation specification  
> **Status:** Proposed direction — documentation only; no application behavior is changed by this document  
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
- Immediate search that helps users get to an app, contact or supported launcher destination.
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
│ SATURDAY, 19 DECEMBER       9:41 │
│                                  │
│ 09:41                            │
│                                  │
│ ──────────────────────────────── │
│                                  │
│ Search                           │
│ [ Find apps, contacts…        ]  │
│                                  │
│ FAVOURITES                       │
│                                  │
│ 01  Phone                     ›  │
│ 02  Messages                  ›  │
│ 03  Camera                    ›  │
│ 04  Maps                      ›  │
│ 05  WhatsApp                  ›  │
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
