# WENOVA — Feature specification and implementation status

This document describes intended behavior and marks what is implemented today. A feature is not implemented merely because it appears in a specification.

## Status definitions

- **Implemented (initial):** present in the current app, but may still need device, accessibility or edge-case validation.
- **Planned:** specified but not implemented.
- **Not committed:** exploratory or dependent on platform limitations.

## 1. Launcher foundation

| Feature | Priority | Status | Current behavior / acceptance |
|---|---:|---|---|
| Android HOME role | P0 | Implemented (initial) | HOME/DEFAULT intent filter; first-run setup opens Android Home settings so the user selects WENOVA |
| Installed-app catalogue | P0 | Implemented (initial) | PackageManager query for launchable activities; deduplicated by package |
| Launch application | P0 | Implemented (initial) | Opens package launch intent when available |
| Favourites | P0 | Implemented (initial) | Add/remove package names; custom order persists locally; accessible move controls in Minimal's Manage dialog |
| Persist preferences | P0 | Implemented (initial) | Favourites, three modes, app sorting/order, grid/list, Minimal appearance and gesture preferences use DataStore |
| Handle unavailable apps | P0 | Implemented (initial) | Missing launch intent is handled with user feedback; catalogue refresh is requested on launch failure |
| Search apps | P1 | Implemented (initial) | Local, case-insensitive app-label and package-name matching; exact labels, label prefixes, word prefixes, package prefixes and substring matches are ranked by relevance with deterministic ties |
| App drawer | P1 | Implemented (initial) | Adaptive grid and vertical list |
| Alphabet index | P1 | Implemented (initial) | Tap A–Z initial to jump to first matching app |
| App details/actions | P1 | Implemented (initial) | Minimal long-press menu: app-published Android shortcuts, favourite toggle, App info and uninstall. Retro long-press contextual dialog: open, favourite toggle and assign keypad digit 1–9 |
| Package-change refresh | P0 | Implemented (initial) | Package add/remove/replace/change receiver while Home screen is active |

## 2. Three presentation modes

### Minimal — initial implementation

- Shows a favourites-focused surface in the user's saved order.
- Manage opens a dialog with drag-and-drop reordering, accessible Move up/Move down controls and Remove actions; changes persist immediately.
- Allows users to open All apps.
- Customize icon size, compact spacing and app-label visibility; settings persist locally.
- Swipe up opens All apps; swipe down focuses search. Both gestures can be disabled independently.
- Gestures are active only on the collapsed Minimal home surface so app-list scrolling remains unaffected.
- Uses the shared installed-app catalogue, search and favourite state.
- Minimal displays a locale-aware clock/date and ordered text-first favourites. Native widgets are hosted through the shared Widgets settings panel; focus sessions are provided by the Smart dashboard rather than the Minimal home.

### Retro — feature-phone shell (first implementation phase)

- Persistent upper display and fixed lower control deck replace the old stacked search panel/app catalogue. Retro uses an edge-to-edge full-width layout instead of the shared 840dp centered container, hides the Android status bar while active, and preserves the bottom navigation/gesture inset; other modes retain their normal system bars.
- Fixed lower soft keys: MENU / OK / BACK; contextual hints appear in the upper display.
- Main Menu opens All Apps, Favourites, Recent Apps, Search and Settings.
- Home shows a clock and a compact favourites list; All Apps, Favourites, Recent Apps and T9 results render in the upper display.
- Up, Left, OK, Right and Down navigation controls sit together in one horizontal row with equal widths and matching fixed heights; the upper display's MENU / OPEN-or-SELECT / BACK hints are clickable, with no duplicate bottom soft-key row. CALL opens a dedicated in-app dialler; its keypad supports digits, star, hash, delete and long-press 0 for plus. CONTACTS opens Android's phone-contact picker and imports only the selected number. CALL from the dialler hands the number to Android via ACTION_DIAL for user confirmation. No direct call placement, broad contacts permission or call-log access is used. END returns to Retro Home and does not hang up calls; Up/Down move selection and Left/Right are reserved for meaningful horizontal navigation contexts. OK launches only the explicitly selected app. Results never auto-launch.
- Numeric keys start live T9 search; `*` deletes (long-press clears), `0` inserts a word separator and `#` toggles literal numeric search.
- Predictive T9 uses telephone-keypad digit signatures, exact/prefix/word/partial ranking and deterministic ties. Search remains offline.
- Recent Apps tracks launches initiated through the current Retro session; no usage-access permission is requested. The Retro dialler does not read call history or SMS data.
- Settings opens the existing launcher settings panel. Long-pressing an app opens Open, favourite toggle and digit 1–9 assignment actions; long-pressing an assigned keypad digit launches that app. Assignments persist locally and are removed automatically when the assigned app disappears. Persistent recent history, first-use guide and device validation remain follow-up work.
- Physical keyboard Enter opens the selected result; number-row/numpad input remains supported.


### Smart — initial implementation

- Live local time and date card, refreshed while the dashboard is visible.
- Battery percentage and charging state from Android battery broadcasts; no special permission required.
- Quick-launch row for the user's existing favourite apps.
- Users can show/hide the initial date/time, battery and favourite-app cards, reorder them with accessible up/down controls, and reset the default layout.
- Card visibility and order persist locally in Preferences DataStore.
- Optional Calendar card reads the next 7 days of on-device events after the user explicitly grants Android's READ_CALENDAR permission. It is read-only, refreshes while the dashboard is visible and does not send calendar data over the network.
- Local Reminders card supports creating, editing, completing and deleting reminders. Titles, due times and completion state persist in Preferences DataStore. Notifications use Android inexact alarms and are optional; Android 13+ asks for notification permission when the user first saves a reminder. If permission is denied, reminders remain visible in the dashboard without notifications. Future incomplete alarms are restored automatically after device reboot and re-evaluated after system time/timezone changes. Notification permission and Android's system-level notification-enabled state are checked before posting.
- Focus Session card is optional and fully offline. It offers 15, 25, 45 and 60-minute sessions, pause/resume/reset, and persists the end timestamp so the countdown remains accurate after leaving and reopening WENOVA. It does not block apps, run a foreground service or request notification permission; completion is shown when the dashboard is next visible.
- Optional Weather card uses Open-Meteo current conditions for a city entered manually by the user. It is disabled by default, refreshes every 30 minutes while visible, and supports manual refresh and city changes. It does not request GPS or any location permission. Network failures and unknown cities are shown in the card; weather is not available offline. Weather requests require the Android INTERNET permission. The entered city name is sent to Open-Meteo for geocoding; no device coordinates are accessed or stored.


## First-run setup

- Shown once when WENOVA is first opened, including after an upgrade for existing installations.
- Explains the three modes and lets the user choose Minimal, Retro or Smart as the starting experience; Minimal is the default.
- **Start using WENOVA** saves the selected mode and completes setup.
- **Set as default launcher** opens Android's Home app settings; WENOVA does not attempt to silently change the system default.
- **Not now** skips setup. The user can still set WENOVA as default later through Android Home settings.
- Setup completion and mode choice are stored locally in Preferences DataStore. No account or new permission is required.

## 3. Shared features

| Feature | Priority | Status | Notes |
|---|---:|---|---|
| Large text and accessibility foundations | P1 | Implemented (initial) | Uses scalable Material typography; app-grid labels wrap without a fixed line limit, the A–Z rail has larger touch targets and spoken labels, and long settings dialogs scroll. Full TalkBack and device validation remains outstanding. |
| Theme engine | P1 | Implemented (initial) | System, Light and Dark choices persist locally. System follows Android light/dark mode and uses wallpaper-derived Material You colors on Android 12+; older versions use WENOVA's brand palettes. |
| Icon packs | P2 | Planned | Optional enhancement; use supported Android icon-pack conventions where feasible |
| Gesture configuration | P1 | Implemented (initial) | Minimal swipe-up to All apps and swipe-down to focus search; independently configurable and scoped to the collapsed Minimal surface |
| Long-press menu | P1 | Implemented (initial) | Favourite toggle, App info and uninstall request |
| Android widgets | P2 | Implemented (initial) | The Settings panel opens a native host panel. Users can browse installed providers, approve binding through Android when required, complete provider configuration, display interactive AppWidgetHostView instances and remove them. Widget IDs persist locally; no account, network request or broad permission is added. Widget instances/content are not part of settings backup. Provider sizing, rotation and OEM behavior still need device validation. |
| Media controls | P2 | Implemented (initial) | The Settings panel opens a media panel. Uses MediaSessionManager and MediaController to discover the active session and send previous/play/pause/next transport commands; displays track, artist, source app and playback state. Requires the user to explicitly enable WENOVA in Android Notification access. WENOVA does not inspect notification content. The listener is active only while the media controls dialog is in the foreground and is removed on pause or dismissal. No audio is played or routed by WENOVA; the source app and Android retain playback/output ownership. Validate provider compatibility on physical devices. |
| Profiles | P2 | Implemented (initial) | Save, apply, rename and delete up to 12 local profiles. Captures mode, appearance, grid/list, app sorting/order, favourite order, Smart cards and Minimal appearance/gestures. Actual favourite membership, installed apps, reminders and widget instances remain shared/local and are not changed. Profiles are included in settings backup/restore. |
| Backup/restore | P1 | Implemented (initial) | Versioned JSON export/import through Android's document picker; includes launcher preferences, favourites, app ordering, dashboard layout, reminders, focus session and Focus Delay settings. Restore validates format/version and confirms before replacing local settings. Installed apps and widget data are not included. |
| Focus Delay | P1 | Implemented (initial) | Optional pre-launch countdown for selected apps; 5-second default, 3/5/10/15-second choices, app search/selection, suggested groups, master switch, Cancel and configurable immediate bypass. Applies only to launches routed through WENOVA. |
| Usage insights | Later | Not committed | Requires special permission and platform compatibility review |
| Focus sessions | P1 | Implemented (initial) | Local countdown only; no app blocking or notification delivery |

### Focus Delay (initial implementation)

- Optional pre-launch pause for apps the user selects, especially games and social-media/entertainment apps.
- Master enable/disable switch; disabling preserves the app list and delay preferences.
- 5-second default with 3, 5, 10 and 15-second choices.
- Users can search and select individual installed apps, with editable suggested groups for Social, Games and Entertainment. Suggestions use Android categories where available and app-name/package hints; they are conveniences, not authoritative classifications.
- The countdown identifies the app, displays the remaining seconds and offers Cancel. The app opens automatically at zero. Immediate Open now is configurable and enabled by default.
- Applies to app launches initiated by WENOVA in Minimal, Retro and Smart (favourites, search, app lists, recent apps, app-published shortcuts and Retro numeric shortcuts).
- No apps are selected by default, so phone, dialler, Settings, maps and other essential apps are not delayed unless the user explicitly selects them.
- Settings are stored locally and included in JSON backup/restore; older version-1 backups remain compatible. No account, network request, Accessibility Service, persistent overlay or background service is used.
- Scope limitation: Android does not give a normal launcher a reliable way to intercept launches started by notifications, other launchers or other apps. Focus Delay is not system-wide blocking.

### Appearance and system integration

- A single Settings entry is available from the home surface in all three modes. Appearance, mode selection and secondary tools are managed inside Settings rather than occupying a persistent multi-control home header.
- **Follow device** is the default. On Android 12+, WENOVA uses the system's wallpaper-derived dynamic color palette and follows the device light/dark setting.
- **Light** and **Dark** force WENOVA's brand palettes independently of the device setting.
- On Android versions before 12, Follow device uses WENOVA's brand palette in the current system light/dark mode.
- The choice persists locally in Preferences DataStore. No account, network request or runtime permission is needed.
- Status and navigation bar colors and icon contrast follow the active WENOVA palette.

## 4. Search behavior

Current:
1. Searches installed apps locally.
2. Matches app labels and package names without requiring exact casing.
3. Trims surrounding whitespace.
4. Supports offline T9 digit matching in Retro mode, ranked by match quality.
5. Supports physical number-row/numpad input, Backspace, clear and Enter-to-launch while Retro is focused.
6. Does not send query text off-device.

Planned:
- Configurable search activation and keyboard behavior.
- Optional search providers (contacts, settings, calendar), independently enabled and permission-gated.

## 5. Profiles and mode switching

Current:
- Minimal, Retro and Smart can be switched.
- Favourites remain shared across all modes.
- Mode selection persists locally.

Planned:
- Duplicate and reorder profiles remain future enhancements; save, apply, rename and delete are implemented.
- First-run setup is skippable; users can choose a mode immediately or set WENOVA as default later.

## 6. Privacy and permissions

- No account required for core use. The optional weather card makes network requests only after the user enables it and enters a city; it does not access device location.
- Core launcher features require no network access or runtime permission. The optional weather card uses network access only when enabled; it never requests location permission.
- App discovery uses the manifest's launcher-activity package visibility query.
- Future usage access, contacts and notification integrations must be optional and clearly explained. Calendar access is requested only when the user enables the Calendar dashboard card.
- Avoid broad package visibility declarations; review Play policy before distribution.

## 7. MVP acceptance criteria

The MVP is ready for external testing only when:
- Android recognizes WENOVA as a Home app.
- A user can set and unset it as default using normal Android flows.
- Installed launchable apps appear and can be opened.
- Favourites can be added, removed, reordered with the Manage controls and restored after restart.
- Grid/list selection persists after restart.
- Search returns correct app results.
- Package changes refresh the app catalogue reliably.
- All three modes have initial usable implementations: Minimal is text-first with a complete app library, Retro provides keypad/T9 navigation, and Smart provides a configurable dashboard.
- Core flows work without mandatory network access or an account.
- Core flows pass TalkBack and large-font checks.
- Process recreation, OEM behavior and Home navigation are validated on physical devices.


### Native app shortcuts

- Long-press an app in Minimal's All apps surface to see up to four shortcuts published by that app, when Android makes them available to WENOVA.
- Selecting a shortcut launches the app's own destination directly; the existing favourite, App info and uninstall actions remain below the shortcut section.
- Shortcut discovery uses Android's `LauncherApps` API on-device. It adds no permission, account, network request or persistent data.
- Apps without shortcuts continue to show the existing actions. Android may restrict shortcut discovery until WENOVA is selected as the default Home app; unavailable shortcuts fail gracefully.


## Responsive layout behavior

- Home content gutters adapt to compact, standard and wide screen widths.
- The shared home header is intentionally reduced to the WENOVA identity and a single Settings entry; mode selection, appearance, media, widgets and backup are accessed from Settings.
- Minimal home favourites use a text-first vertical list; its optional app-library grid adapts to available width.
- The app drawer and A–Z navigation retain adaptive grid sizing and a separate list layout.
- Large text remains governed by Android font scaling; long device, landscape, split-screen and foldable combinations remain part of physical-device validation.


### Named launcher profiles

- Open **Profiles** from Settings to save the current presentation as a named profile.
- Apply a saved profile to restore its mode, appearance, grid/list choice, app sorting/order, favourite ordering, Smart dashboard card order and Minimal appearance/gesture preferences.
- Rename or delete saved profiles. Up to 12 profiles are stored locally in Preferences DataStore.
- Profiles intentionally do not snapshot installed apps, actual favourite membership, reminders, focus-session progress, weather city, calendar data or widget instances. These remain shared or device-local so switching a work/personal presentation cannot silently remove apps or personal data.
- Profiles are included in JSON settings backup/restore. Older version-1 backups without profile data remain supported.


### Responsive behavior — expanded

- Home content is centered and capped at 840 dp on wide windows, while compact windows use the full available width.
- Content gutters, Minimal favourite tile widths, app-grid cell widths and grid spacing respond to the current app-window width, including split-screen resizing.
- Long mode subtitles truncate cleanly rather than pushing navigation controls off-screen.
- Automated unit coverage protects the width breakpoints and spacing tokens. Landscape, foldable posture, large-font and physical OEM checks remain required before release.


### Accessibility foundations — implemented (initial); validation pending

- App grid/list items expose a single clear TalkBack action label and favourite state.
- Retro keypad controls announce their digit/action and act as buttons.
- Profile actions wrap to additional lines on narrow windows and at larger font scales.
- Reminder actions move below reminder content when needed, avoiding cramped single-row controls.
- Full TalkBack traversal, switch access, contrast and font-scale validation remains a release requirement.

## Three-mode status and scope boundary

Minimal, Retro and Smart have initial runtime implementations. The LightOS-inspired text-first experience is the design direction for Minimal. The three modes share installed-app discovery and favourite state; they differ in presentation and primary interaction. Use [IMPLEMENTATION_STATUS.md](IMPLEMENTATION_STATUS.md) for the consolidated list of merged behavior and [ROADMAP.md](ROADMAP.md) for validation and release work.


### Retro Now Playing

- Menu → Now Playing displays metadata and album artwork supplied by Android media sessions.
- Previous, Play/Pause and Next controls are enabled only when supported by the active media app.
- Requires the user to enable WENOVA under Android Notification access; the launcher provides a direct settings shortcut and a clear no-access state.
- Session observation is scoped to the visible/resumed Now Playing destination and is released when leaving it.
- WENOVA controls playback through Android media sessions. It is not a music player and does not stream, download or store audio.

### Retro pixel-era visual identity

- Squared LCD display frame with a subtle accent outline.
- Boxier selected rows with a clear border.
- Crisp navigation and keypad keys with restrained outlines.
- Existing touch-target sizing, keypad behavior and light/dark palettes are preserved.
