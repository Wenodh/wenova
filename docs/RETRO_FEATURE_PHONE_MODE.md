# WENOVA Retro — Feature Phone Mode Specification

> Status: Retro shell, navigation, T9, contextual app actions and persistent keypad shortcuts implemented. Physical-device and accessibility validation remain outstanding  
> First validation device: Nothing Phone (2)  
> Scope: Retro mode only. The specification distinguishes merged runtime behavior from target refinements and validation requirements.

## 1. Product vision

Retro should feel like a thoughtfully modern feature phone running on a smartphone—not a conventional Android app drawer with a retro skin.

- **Permanent upper display:** changes contextually between Home, Menu, Search, app lists and Settings.
- **Permanent lower control deck:** directional pad, numeric keypad and contextual soft keys.
- **Predictable navigation:** Menu → section → item → action.
- **Live T9 search:** results appear in the upper display while the keypad remains visible.
- **Real Android apps:** selecting an app launches the installed application through Android.

### Product principles
1. Stable controls: the lower keypad remains visible during normal launcher navigation.
2. One display, many contexts: all launcher screens render in the upper display.
3. No unnecessary confirmation: selecting an app launches it.
4. Visible affordances: Menu, OK and Back always have understandable current actions.
5. Touch-first, keyboard-friendly and accessible.
6. Back restores the previous launcher context and selection/query where appropriate.
7. WENOVA launches real apps; it does not embed or imitate them.

## 2. Screen composition

### 2.1 Full-screen window and usable area

Retro is an immersive, edge-to-edge launcher mode. While Retro is active, WENOVA hides the Android status bar so the phone clock, signal, battery and notification icons do not consume the upper display area. The Android navigation/gesture bar remains available, uses the current Retro light/dark surface color, and keeps its normal system gesture behavior. A swipe from the top edge can temporarily reveal system bars. Leaving Retro restores the status bar and the normal window presentation for the other launcher modes.

Retro bypasses the shared launcher content max-width, centered layout and responsive side padding. Its display and control deck use the full app width, retaining only a small 4dp safety margin for the physical screen edge. The bottom navigation-bar inset is respected so the keypad and END/CALL actions do not sit underneath Android's gesture area. The upper display and lower control deck expand to share the newly available width and height.

## 2.2 Primary split

| Region | Target share | Responsibility |
|---|---:|---|
| Upper display | ~44–48% | Home, menu, search results, app lists, settings |
| Lower control deck | ~52–56% | D-pad/OK, numeric keypad, soft keys |

The split is adaptive, not a fixed pixel rule. Use the upper/lower proportions as a starting point, then calculate against usable height after system insets. Keep all 12 numeric keys, D-pad and three soft keys visible without scrolling. The upper display scrolls independently. On compact-height windows, reduce display share and decorative spacing before shrinking touch targets; never let the keypad become part of the display's scroll area.

### 2.3 Persistent layout wireframe

~~~text
┌──────────────────────────────────────┐
│ STATUS / WENOVA                      │
│                                      │
│          UPPER DISPLAY               │
│                                      │
│  Home / Menu / Search / App list     │
│  Settings / contextual information  │
│                                      │
│  MENU            OPEN          BACK  │
├──────────────────────────────────────┤
│    ▲     ◀     OK     ▶     ▼         │
│                                      │
│       1       2       3              │
│       4       5       6              │
│       7       8       9              │
│       *       0       #              │
│                                      │
│          CALL          END           │
└──────────────────────────────────────┘
~~~

Upper soft-key labels are contextual hints mapped positionally to the three lower soft keys: left, centre and right. The upper display's MENU / OPEN-or-SELECT / BACK hints are the actual clickable soft actions. The separate duplicate bottom soft-key row is intentionally omitted. The five navigation keys remain Up / Left / OK / Right / Down. CALL opens WENOVA's dedicated in-app dialler; from that screen the user can open Android's system dialler with the entered number. END exits the current Retro flow to Home and does not terminate an active cellular call.

### 2.4 Navigation-row layout

The five navigation actions (Up, Left, OK, Right and Down) share one horizontal row above the numeric keypad. They must never wrap into a cross-shaped D-pad on narrow portrait layouts. Each action receives an equal share of the available width, the same fixed height and consistent spacing. Keep labels/icons centred and preserve accessible touch targets. If space is constrained, reduce horizontal gaps before reducing key size; do not allow OK to become taller or shorter than its neighbours.

### 2.5 Sizing guidance
- Use the full available app width; do not inherit the shared 840dp launcher max-width or its centered horizontal padding.
- Use available content height after the status bar is hidden and the navigation/gesture inset is reserved, not raw screen pixels.
- Keep the Android status bar hidden only while Retro is active; keep the navigation/gesture bar visible and palette-matched.
- Upper display: normally 46–50% of usable height.
- Control deck: normally 50–54%.
- Navigation controls: place Up, Left, OK, Right and Down in one horizontal row. All five controls use equal width and exactly the same height; keep consistent gaps and touch targets.
- Numeric keys: 3 columns × 4 rows, equal width and consistent height.
- Soft actions: clickable MENU / OPEN-or-SELECT / BACK hints in the upper display; no duplicate bottom row. A compact CALL / END row sits between navigation and numeric keys.
- Upper display scrolls independently when content exceeds its viewport. Keypad never scrolls with it.
- On short windows, compact gaps and decorative spacing while preserving accessible touch targets.
- Landscape/multi-window may use an adaptive composition if a vertical split cannot keep controls usable.

## 3. Navigation model

### 3.1 Control vocabulary

| Control | Primary action | Notes |
|---|---|---|
| Menu | Open main menu | From Home; contextual options may exist on sub-pages |
| OK | Select / confirm | Launches highlighted app or opens highlighted menu item |
| Back | Navigate back | Restores previous screen and selection |
| D-pad Up/Down | Move selection | Scrolls lists and grids |
| D-pad Left/Right | Move columns or tabs | Only where meaningful |
| Numeric 0–9 | T9 or numeric input | Never silently triggers a call |
| * | Special character / input-mode action | Context-sensitive, visibly hinted |
| # | Cycle input mode or result focus | Context-sensitive, visibly hinted |
| Open | Context label for the centre OK action | Not a separate physical soft key |
| Delete (`*`) | Remove last query character | Long press clears the query |
| Long-press number | Launch assigned shortcut | Only when configured and editable |

### 3.2 Contextual soft keys
- **Left soft key:** MENU on Home; OPTIONS when contextual actions are available; CANCEL where an edit can be abandoned.
- **Centre soft key:** OK physically; its upper hint is OPEN / SELECT / SAVE / DONE according to focus.
- **Right soft key:** BACK normally; DONE only when completing a clearly bounded flow.

The upper display's MENU / OPEN-or-SELECT / BACK hints are clickable and invoke the same actions as their labels. The lower deck has no duplicate MENU / OK / BACK row. CALL opens the in-app dialler. On that screen, CALL passes the entered number to Android with ACTION_DIAL; it never places a call automatically. CONTACTS opens Android's phone-contact picker and returns only the selected phone number. END returns the Retro interface to Home. Android's ordinary launcher permission model does not allow WENOVA to hang up an active cellular call, so END must not be represented as a call-termination control.

Labels are hints for the lower deck's left, centre and right soft keys. Keep them short and update them whenever context changes.

### 3.3 Navigation state flow

~~~mermaid
flowchart TD
    H[Home display] -->|Menu| M[Main menu]
    H -->|Number key| S[Live T9 search]
    H -->|D-pad / OK| F[Favourites]
    M -->|All Apps| A[App list]
    M -->|Favourites| F
    M -->|Recent| R[Recent apps]
    M -->|Search| S
    M -->|Settings| T[Settings]
    A -->|OK / Open| X[Launch Android app]
    F -->|OK / Open| X
    R -->|OK / Open| X
    S -->|OK / Open| X
    T -->|Back| M
    A -->|Back| M
    F -->|Back| M
    R -->|Back| M
    S -->|Back| H
    X -->|Return| H
~~~

Back-stack rules:
- Menu from Home returns to Home.
- A menu section returns to Main Menu.
- A detail/settings page returns to its parent.
- Search opened from Home returns Home; search opened from All Apps returns All Apps.
- Returning from an external app restores last WENOVA screen, query and selection where lifecycle permits.
- Repeated Back from Home follows Android launcher conventions; do not unexpectedly close WENOVA.

## 4. Screen specifications

### 4.1 Home / idle
Purpose: glanceable starting point, not a dashboard full of cards.

On first entry to Retro, show a small one-time guide explaining Menu, numeric T9 search, OK to open and Back to return. It must be dismissible, must not block the keypad, and must be replayable from Settings → Help.

Show:
- Large clock and date/day.
- Small row or compact list of 3–4 favourites or recent apps.
- Optional subtle battery indicator only if reliable system data is available.
- Contextual soft-key hints: MENU / OPEN / BACK.

Do not show permanent profile, widget or media-management cards; long mode descriptions; multiple explanatory cards; decorative statistics; or redundant labels.

Interactions:
- Tap a favourite to launch immediately.
- D-pad focuses visible shortcuts; OK launches focused shortcut.
- Menu opens Main Menu.
- Numeric key starts T9 search and changes the upper display to Search.

### 4.2 Main Menu
Recommended order:
1. All Apps
2. Favourites
3. Recent Apps
4. Search
5. Settings

Use a compact 2- or 3-column icon grid according to available width. Show one clearly selected item, short labels and no unnecessary descriptions. D-pad moves in predictable row-major order; OK opens; touch opens directly; Back returns Home.

Do not put Profiles, Widgets or Media Sessions in the top-level menu initially. Keep them in Settings / Advanced only if there is a validated need.

### 4.3 All Apps
- Compact list with app icon and display name.
- Alphabetical by default; search may rank by relevance.
- Keep selection visible during navigation.
- D-pad navigates; OK/Open launches; tapping a row launches immediately.
- Long press opens actions: Add/Remove Favourite, Assign Number Shortcut, App Info.
- Pressing a number starts filtering/search.
- Never show package names or technical metadata in normal UI.

### 4.4 Live T9 Search
This is a core interaction and must feel instantaneous.
- First numeric press changes the upper display to Search without changing the keypad.
- Show entered sequence and interpreted query near the top.
- Matching apps update as keys are pressed; no separate search page or keyboard.
- Highlight best match, but **never auto-launch** solely because it matches.
- D-pad Up/Down changes selected result.
- OK/Open or tapping a result launches it.
- `*` removes the last entered character; long-press `*` clears the complete query.
- `0` inserts a word separator/space when in T9 mode.
- `#` toggles between T9 and literal numeric input; show the active mode clearly.
- `1` inserts punctuation in T9 mode and the literal digit in numeric mode.
- Back clears a non-empty query first; a subsequent Back returns to the originating screen. Hint this behaviour.
- No matches shows a calm "No apps found" state and retains keypad.
- Empty query returns to originating idle/list state.
- Results scroll independently inside upper display.
- Preserve query and selected result when possible.

T9 mapping:

| Key | Letters |
|---|---|
| 2 | ABC |
| 3 | DEF |
| 4 | GHI |
| 5 | JKL |
| 6 | MNO |
| 7 | PQRS |
| 8 | TUV |
| 9 | WXYZ |
| 0 | Space / word separator |
| 1 | Punctuation or literal digit, according to input mode |
| * | Toggle input mode / special characters |
| # | Cycle candidate interpretation or result focus |

Convert each app's normalized name into a telephone-keypad digit signature using the mapping above (for example, HOME → 4663, BOOK → 2665, YOU → 968). Convert typed digits into the same signature space and match app-name signatures, not merely literal label prefixes. Rank exact signature matches first, then signature prefixes, then partial/in-order matches; use the existing app relevance ranking as a stable tie-breaker. Show multiple matches, keep one result visibly selected, and require OK/tap to launch—never auto-launch. `#` switches input mode rather than cycling result focus; D-pad Up/Down changes result selection. Reuse the on-device app catalogue and keep search local/offline.

### 4.5 Favourites
- Compact list/grid of user-selected favourites.
- D-pad navigation and direct touch launch.
- Long press opens shortcut/favourite actions.
- Favourites remain shared with other WENOVA modes.
- Mode switching must not silently change favourite membership.

### 4.6 Recent Apps
- Track apps launched through WENOVA and show those entries; do not request usage-access permission or claim to show every Android task.
- Deduplicate entries and use installed app icon/name.
- Friendly empty state linking to All Apps.
- Remove stale entries when apps are uninstalled/disabled.

### 4.7 Settings
Settings render directly in the upper display; do not open a separate Launcher Settings popup from Retro. Keep the lower keypad visible and make the upper display vertically scrollable.

Use clearly separated groups:
- Home Style: switch between Minimal, Retro and Smart without losing shared preferences.
- Digital Wellbeing: Focus Delay enablement, 3/5/10/15-second duration, selected-app count/management and immediate bypass.
- Sound & Haptics: independent key sounds and vibration switches plus Light / Medium / Strong intensity.
- Android: default Home-app settings with Android's Default apps fallback.
- Personalisation: Appearance & backup, saved Profiles, Widgets and Media controls.

Use inline switches and compact choice controls for simple preferences. Open existing focused management surfaces only for complex tasks (app selection, appearance/backup, profile editing, widget management and media configuration). Include short descriptions, a searchable settings list, persistent preference storage and a scroll position that is retained when returning from a child task. Settings should remain usable on compact-height screens and with large text.

### 4.8 Contextual action sheet
Long-press an app/shortcut to show a compact anchored sheet in the upper display:
- Open
- Add to / Remove from Favourites
- Assign Number Shortcut
- App Info

Never cover the lower keypad. Back or outside tap dismisses. TalkBack announces the sheet and moves focus into it.

### 4.9 External app launch and return
Launch the real installed Android application through Android. Do not recreate third-party screens or intercept their normal interactions. On WENOVA resume, restore last launcher context where lifecycle permits. Handle an app removed between list render and tap gracefully.

## 5. Visual design system

### 5.1 Art direction
**Modern monochrome feature phone.** Use a dark, calm, LCD-inspired display and tactile-looking controls. Avoid novelty skeuomorphism, excessive gradients, shiny chrome, oversized cards or direct cloning of a branded phone.

The interface should be quiet, focused, legible at a glance, tactile without pretending the screen is physical hardware, and consistent across Home, Menu, Search and Settings.

### 5.2 Dark colour tokens

| Token | Hex | Usage |
|---|---|---|
| retro.background | #101714 | Main display and control-deck background |
| retro.surface | #1C2921 | Secondary display surfaces |
| retro.key | #26362B | Numeric and navigation key surfaces |
| retro.keyPressed | #344A39 | Pressed / focused key |
| retro.accent | #416D4A | Primary selection, OK/Open emphasis |
| retro.accentBright | #B9E8C0 | Icons and secondary highlights |
| retro.textPrimary | #E5F5E7 | Primary text |
| retro.textSecondary | #A7C9AE | Supporting labels |
| retro.outline | #405347 | Dividers and subtle borders |
| retro.danger | #B85C55 | Destructive actions |
| retro.disabled | #68756B | Disabled controls/text |

Rules:
- Use accent for one primary action/selection at a time.
- Do not use bright green for every icon or surface.
- Maintain high text contrast.
- Disabled controls remain readable.
- Use danger sparingly and provide undo where practical.
- Focus must not rely on colour alone; add shape, border, icon or tonal change.

### 5.3 Light colour tokens

| Token | Suggested hex | Usage |
|---|---|---|
| retro.background | #F1F5F0 | Main background |
| retro.surface | #FFFFFF | Display panels |
| retro.key | #E1E9E0 | Key surfaces |
| retro.keyPressed | #CBDCCB | Pressed/focused keys |
| retro.accent | #356B43 | Primary action |
| retro.accentBright | #245533 | Strong accent text/icons |
| retro.textPrimary | #17231A | Main text |
| retro.textSecondary | #526455 | Supporting text |
| retro.outline | #C2D0C3 | Dividers/borders |
| retro.danger | #A63F38 | Destructive actions |

### 5.4 Typography
- Clock: large tabular numerals, target 34–44sp by available height.
- Screen title: 18–20sp, medium/semibold.
- App names/list rows: 15–16sp.
- Key digits: 22–26sp, medium.
- T9 letters: 9–11sp, medium.
- Soft-key labels/helper hints: 10–12sp, medium.
- Use tabular numerals to prevent clock/query jitter.
- Reserve all-caps for compact labels.
- Respect Android font scaling; wrap or ellipsize safely.

### 5.5 Shape, spacing and elevation

| Element | Guidance |
|---|---|
| Numeric key radius | 12–16dp |
| D-pad outer radius | 16–20dp |
| App row radius | 10–12dp |
| Menu tile radius | 12–16dp |
| Key gap | 8–10dp; compact 6dp |
| Display horizontal padding | 16–20dp |
| App row vertical padding | 10–12dp |
| Key minimum touch target | 48dp preferred |
| D-pad centre target | 48dp minimum |
| Soft-key target | 48dp minimum |
| Elevation | Very subtle; prefer tonal surfaces over shadows |

Avoid nested cards. The display should read as one coherent screen with rows and restrained separators.

### 5.6 Motion and feedback
- Key press: immediate tonal/scale feedback, ~80–120ms.
- D-pad focus: ~100–150ms.
- Home → Menu: short fade/slide, ~140–180ms.
- T9 results update in place, without a full-screen transition.
- No bounce on result selection.
- App launch uses Android's normal transition.
- Key vibration is enabled by default for a tactile Retro experience and can be disabled in Settings → Retro Key Feedback. It uses a short, amplitude-controlled vibration pulse (30ms at a noticeable but restrained intensity); the device-wide haptic setting is respected.
- Key sounds are optional and off by default; they use Android system click effects and respect the device sound-effects setting.
- Respect system animation scale and reduced-motion preferences.

## 6. Interaction and state behaviour

### 6.1 Focus model
One primary focused item in the upper display. It must be visually obvious and accessibility-readable.
- Entering a screen selects first meaningful item or restores last selection.
- D-pad wraps only where intuitive; list ends should not unexpectedly jump to top.
- Grid movement selects nearest item in the requested direction.
- OK activates focus.
- Touching an app/menu row updates focus and activates it.
- Scroll focused items into view without moving keypad.

### 6.2 Input modes
- Home: numeric key starts T9 search.
- Search: numeric key adds T9 input.
- All Apps: numeric key starts filtering.
- Shortcut settings: digit enters an assignment.
- The dedicated Retro Dialler has its own number-entry state. Digits, star, hash, Backspace and long-press 0 (plus) edit the number without affecting T9 app search.
- The upper-left CONTACTS action opens Android's phone-contact picker. WENOVA reads only the selected phone-number URI; it does not request broad contacts access.
- CALL on the dialler screen launches Android's system dialler with the entered number through ACTION_DIAL. The user reviews and confirms the call in Android; WENOVA does not place calls directly.
- No READ_CONTACTS, CALL_PHONE or READ_CALL_LOG permission is requested. There is no call-history or SMS access in this slice.

Show current input mode when *, # or 1 changes interpretation.

### 6.3 Number shortcuts
Default to no preassigned shortcuts.
- Long press a digit to launch its assigned app.
- If unassigned, offer to assign one.
- Assignments are configurable and persisted.
- Validate target app remains installed and launchable.
- Provide a settings list of digits and assigned apps.
- Long press is distinct from normal T9 tap.
- Provide an accessible alternative to long-press-only actions.

### 6.4 Empty and error states
- No matches: "No apps found" and a hint to edit/clear.
- No favourites: "No favourites yet" plus Add from All Apps.
- No recents: "Your recently opened apps will appear here."
- App unavailable: explain and remove stale history.
- Shortcut unassigned: "No app assigned" with Assign action.
- Optional system feature unavailable: explain without breaking the launcher.

## 7. Accessibility and usability
- Every key has meaningful TalkBack label, role and action.
- Numeric keys announce digit and letter mapping (e.g. "2, ABC").
- D-pad directions and centre OK are individually accessible.
- Focus is not communicated by colour alone.
- Maintain 48dp touch targets wherever practical.
- Support font scale up to 2.0 without clipping essential controls.
- Upper display must not trap focus or move keypad.
- Respect system contrast and motion settings.
- Provide alternatives to long-press-only actions.
- Avoid haptic-only or sound-only feedback.
- Test TalkBack, Switch Access and Android keyboard navigation.

## 8. Responsive behaviour

First validation target: Nothing Phone (2), then compact and large Android windows.

| Scenario | Expected behaviour |
|---|---|
| Normal portrait | Split display/control deck; all keys visible |
| Short-height portrait | Reduce display share and decorative spacing; keypad stays visible |
| Large font scale | Upper display scrolls; labels wrap; keys remain usable |
| Landscape | Adaptive compact layout; no clipped keypad |
| Split-screen | Recalculate using current window size |
| Foldable/resized window | Recompose based on available bounds |
| System navigation insets | Controls remain above navigation area |
| Display cut-out | Header respects safe insets |

No fixed screen-pixel assumptions. Use Compose constraints/window size classes and test actual window bounds.

## 9. Additional product recommendations

1. Keep Retro self-contained; no permanent mode/profile/widget/media controls on Home.
2. Make the upper display contextual: Home, Menu, Search, lists and Settings share the same region.
3. Never auto-launch a T9 match; require explicit OK/Open/tap.
4. Preserve state on return from another app.
5. Keep number shortcuts opt-in.
6. Make soft-key labels contextual and truthful.
7. Use one source of truth for app catalogue and favourites across modes.
8. Keep profiles, backup/restore, widgets and media controls in Settings/Advanced.
9. Use progressive disclosure: common actions visible, uncommon actions on long press or Settings.
10. Optimise for faster, calmer navigation—not nostalgia alone.

## 10. Implementation roadmap

**Status convention:** Planned = documented but not implemented; In progress = active implementation; Implemented = code merged; Device validated = verified on a physical device with recorded evidence. A specification or passing documentation-only CI must never be described as runtime implementation.

| Phase | Current status | Evidence required to advance |
|---|---|---|
| Phase 0 — Foundation and design tokens | Implemented (initial) | Responsive shell and state model merged; device validation remains open |
| Phase 1 — Persistent feature-phone shell | Implemented (initial) | Display, fixed keypad and soft-key mapping merged; portrait device check remains open |
| Phase 2 — Menu and navigation | Implemented (initial) | Main menu, sections and Back-stack behavior merged |
| Phase 3 — T9 search and app launch | Implemented (initial) | T9 search and explicit selection merged; physical keyboard behavior remains unverified |
| Phase 4 — Context actions and number shortcuts | Implemented (initial) | Context menu, persistent 1–9 assignments and uninstall cleanup merged |
| Phase 5 — Polish, accessibility and validation | In progress | TalkBack, responsive audit and Nothing Phone (2) evidence remain open |

Deliver in small testable increments. Reuse existing app catalogue, favourite storage, app launching and search ranking wherever possible.

### Phase 0 — Foundation and design tokens
- Audit current Retro screen and reusable components.
- Define display/control-deck layout and responsive constraints.
- Centralise dark/light colour, typography, shape and spacing tokens.
- Establish screen-state model and predictable Back stack.
- Add previews for Home, Menu, Search, All Apps and Settings.

### Phase 1 — Persistent feature-phone shell
- Stable upper display and lower control deck.
- D-pad with central OK.
- Numeric keypad and three contextual soft keys.
- All controls visible at target portrait size.
- Pressed/focused states and accessible labels.

### Phase 2 — Menu and navigation
- Home → Main Menu → sections.
- All Apps, Favourites, Recent Apps, Search and Settings.
- Consistent Menu, OK, Back, D-pad and touch behaviour.
- Restore previous screen and selected item.

### Phase 3 — T9 search and app launch
- Connect numeric input to existing local search/ranking.
- Render live results in upper display only.
- Keep keypad fixed during input and result scrolling.
- Delete, clear, zero/space, input-mode hints and no-match state.
- Launch selected apps through Android and restore launcher state on return.

### Phase 4 — Context actions and number shortcuts
- Long-press app action sheet.
- Configurable long-press digit assignments.
- Shortcut assignment is available from the Retro app contextual dialog; a dedicated Settings overview/clear-all screen remains optional follow-up work.
- Handle removed/unavailable apps.

### Phase 5 — Polish, accessibility and validation
- Motion, haptics and optional sound.
- Dark/light theme validation.
- TalkBack, font scaling, short screens, landscape and split-screen.
- Real screenshots on Nothing Phone (2).
- Update README, FEATURES, DESIGN_SYSTEM and ROADMAP to match shipped behaviour.

## 11. Acceptance criteria

- [ ] Upper display and lower control deck remain present during Home, Menu, Search, lists and Settings.
- [ ] All numeric keys and soft keys are visible on target portrait device without scrolling.
- [ ] Menu opens Main Menu; Back returns to correct parent.
- [ ] D-pad moves focus predictably; OK activates focused item.
- [ ] Tapping an app row launches immediately.
- [ ] Numeric input updates T9 results in upper display without moving/hiding keypad.
- [ ] Result selection is explicit; no automatic launch.
- [ ] Search results scroll independently of keypad.
- [ ] Delete, clear, empty query and no-match states work.
- [ ] Android launches the real installed application.
- [ ] Returning from an app restores previous WENOVA context where lifecycle permits.
- [ ] Long-press actions are discoverable and have accessible alternatives.
- [x] Number shortcuts 1–9 are configurable, persistent and cleared when the assigned app is uninstalled.
- [ ] Dark/light themes maintain contrast and focus visibility.
- [ ] TalkBack labels/actions are meaningful.
- [ ] Font scaling, short-height, landscape and split-screen do not clip essential controls.
- [ ] Shared app catalogue, favourites and other modes remain unaffected.
- [ ] Documentation and screenshots match shipped implementation.

## 12. Validation plan

First device: Nothing Phone (2). Capture screenshots or a short recording of:
1. Home idle state.
2. Main Menu.
3. All Apps with selection movement.
4. T9 search after multiple key presses.
5. Search with zero results.
6. Favourites.
7. Settings.
8. Contextual long-press actions.
9. Dark and light themes.
10. Short-height or landscape layout.

Manual questions:
- Can a first-time user discover Menu, OK and Back without explanation?
- Can a frequently used app be launched in a few deliberate actions?
- Does typing always show results in the upper half?
- Does keypad remain stable and visible?
- Is selection obvious at reduced brightness and in bright ambient light?
- Does the screen feel calm rather than crowded?

## 13. Scope boundaries

Included: Retro UI/navigation, local search, app selection, shortcuts, visual system, responsive layout, accessibility, validation and integration with existing app catalogue/favourites.

Not included by default:
- Building a replacement default Phone app, call-screen/telephony service, contacts manager or SMS client. The in-app Retro dialler is a number-entry and contact-picker surface only.
- Intercepting calls/messages.
- Recreating third-party app interfaces inside WENOVA.
- Network-backed app search.
- Mandatory key sounds/haptics.
- Replacing the other WENOVA modes.

## 14. Decision summary

The product direction is a modern feature-phone-inspired launcher with a persistent split display, keypad and a self-contained Retro dialler surface. The upper display is contextual; the lower control deck is stable, with fixed MENU / OK / BACK soft keys. Numeric input uses real telephone-keypad digit signatures for predictive T9 matching; results are explicit and never auto-launch. Recent Apps records launches initiated through WENOVA only. The dedicated in-app dialler is reached through CALL or the Main Menu; it is not a permanent hardware-style soft key. Implement phase by phase and review physical-device screenshots before visual sign-off.

## Current implementation boundary

The initial Retro shell, keypad/T9 interaction, menu/navigation, one-row navigation controls, dedicated dialler, contact-picker handoff, contextual app actions and persistent 1–9 number shortcuts are implemented. The remaining Phase 5 work is refinement and evidence-based validation: it does not mean the Retro mode itself is unimplemented. Physical-device, TalkBack, external-keyboard and responsive checks remain open.


## Control-deck refinement

- Navigation order is Up / Left / OK / Right / Down, with OK in the visual centre.
- The upper display's MENU / OPEN-or-SELECT / BACK hints are interactive; the duplicate bottom soft-key row is removed.
- CALL from Retro Home/control deck opens the dedicated in-app dialler. It has separate number-entry state and supports digits, star, hash, delete and long-press 0 for plus. CONTACTS opens Android's phone-contact picker; only the selected number is read. No broad contacts permission is requested. CALL from the dialler opens Android's system dialler with the entered number using ACTION_DIAL. The user remains in control of placing the call; WENOVA does not request CALL_PHONE or access call logs.
- END clears the current Retro search/navigation context and returns to Retro Home. It does not hang up an active phone call.
- All twelve numeric keys use the same fixed 54dp height, including digit 1 when it has no letter subtitle.
- The deck uses the freed space for clear CALL and END actions without shrinking the numeric-key touch targets.


## Dedicated Retro dialler

The Retro dialler is a first-party WENOVA screen, not merely a shortcut that opens another app. It is reachable from the Retro control-deck CALL action and the Main Menu's Dialler item.

- Number entry is isolated from the Retro T9 app-search query.
- The on-screen keypad and physical number-row/numpad enter digits. Star and hash are accepted; Backspace removes the last character; long-press 0 adds the international plus prefix.
- CONTACTS launches Android's phone-number contact picker. WENOVA reads the selected phone-number URI only; it does not request broad READ_CONTACTS permission.
- CALL passes the entered number to Android with ACTION_DIAL. Android owns call confirmation and the actual call; WENOVA does not use ACTION_CALL or request CALL_PHONE.
- The feature does not read call history or SMS and does not request READ_CALL_LOG.
- Back and END return to Retro Home. END is not a cellular hang-up command.
- If no compatible contacts or dialler app is available, the integration fails gracefully and the user can continue using the manual keypad.

This provides a native-feeling dialler entry flow while leaving telephony, call lifecycle, emergency-call handling and system in-call UI to Android and the user's phone app.


## Adaptive display and keypad layout

- The upper display is edge-to-edge within the Retro content area; do not add a second outer margin around the screen.
- The display consumes all vertical space left after the fixed control deck. Do not split the screen into arbitrary percentage weights that leave unused space below the keypad.
- Keep the directional controls and CALL / END actions compact, consistently spaced and at least 48dp high.
- Keep the numeric keypad at a consistent 56dp key height on standard-height windows and reduce to 48dp only on compact-height windows. All twelve keys remain equal in height.
- Entering **All Apps** automatically hides the numeric keypad so the app list can use the available display space. A clearly labelled, accessible KEYPAD control in the display header restores it; the same control hides it again.
- Returning to other Retro destinations restores the keypad by default. T9 / Find remains available from the keypad and physical keyboard.
- The Retro menu calls the app-discovery destination **Find**, not Search. The internal implementation page may retain its existing search state name.
- Hiding the keypad must not remove the directional controls, CALL / END actions, display menu actions or Back navigation.


## Pixel-era visual refinement

The Retro shell uses a restrained pixel-era visual language while preserving its current layout and touch behavior.

- Display frame: crisp 4dp corners with a thin accent outline.
- Selection rows: squared selection surface and a visible accent border.
- Navigation, CALL/END and numeric keys: compact 3dp corners with subtle one-pixel-style outlines.
- The centre numeric key remains visually distinguished.
- Monospaced labels, uppercase headings and existing green LCD-inspired palette remain the foundation.
- No scanline overlay, flashing effect, custom bitmap font or decorative animation is enabled in this pass; readability, contrast and battery efficiency take priority.
- Existing 48dp directional controls and responsive 48/56dp numeric-key sizing are unchanged.

This is the first visual pass. A persistent Classic Pixel / Clean Retro preference and optional texture treatment are deferred until the visual direction has been checked on a physical device.


## Now Playing and music controls

- Open **Menu → Now Playing** to see the current media session inside the Retro display.
- Show album artwork when published by the media app, track title, artist/album fallback, source app and playback state.
- Provide Previous, Play/Pause and Next controls, enabled only when the active session advertises the matching action.
- Support music and podcast apps that publish Android media sessions; WENOVA does not play, stream, download or store audio.
- Android Notification access is required to discover active media sessions. If it is not enabled, show a clear explanation and a direct link to Android settings; the user grants access manually.
- Observe media sessions only while the Now Playing destination is active and resumed; unregister listeners when leaving or pausing the screen.
- Android and the media app remain responsible for audio focus, playback, lock-screen controls and external app behavior.
- If no supported session is active, show a calm empty state and keep the rest of Retro navigation available.
- Opening Now Playing hides the numeric keypad by default to give artwork and controls more room; the display header can restore it at any time.

## Motion and keypad transitions

The Retro control deck keeps its existing geometry and behavior while adding restrained motion:

- Showing the numeric keypad expands it downward from the display/control-deck boundary with a short fade (180ms expand; 120ms fade).
- Hiding the keypad contracts it toward the same boundary (150ms collapse; 100ms fade).
- Selected app/menu rows animate their background-color change over 110ms.
- The keypad remains present in the composition only while visible; no invisible overlay intercepts touch input.
- Search results continue to update in place as digits are entered. No full-screen transition interrupts T9 typing.
- External Android app launch/return animations remain system-controlled; WENOVA does not claim to animate third-party app windows.
- All transitions are short and decorative only. Existing navigation, focus, selection, numeric shortcuts, keypad sizing and touch targets remain unchanged.

Motion is intentionally limited in this pass. A broader page-to-page transition will be considered only if it can preserve list state, keyboard focus and reduced-motion behavior without making keypad navigation feel slower.


## Haptic intensity and default launcher access

- Retro key vibration has three locally saved intensity levels: Light, Medium and Strong.
- Strong is the default for new installs and older backups; the setting is included in backup/restore.
- Intensity controls the vibration amplitude where the device supports amplitude control. Devices without amplitude control use Android's default vibration strength, so the three levels may not be distinguishable on every phone.
- The pulse remains short (35ms) to keep key feedback crisp rather than buzzy. Android's global haptic-feedback setting is still respected.
- Retro Settings includes **Default launcher options**, which opens Android's Home app/default launcher settings so the user can choose WENOVA. If that screen is unavailable, WENOVA falls back to Android's Default apps settings and explains the manual path.
- Android remains in charge of the final default-home selection; WENOVA cannot silently assign itself as the default launcher.
