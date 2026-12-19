# WENOVA — Design system and motion

## Design intent

WENOVA has one visual foundation and four distinct personalities. Modes should feel related through spacing, interaction feedback and shared components, while typography, density and color can change meaningfully.

This document defines the intended design language. It is not a claim that every listed component, animation or theme control is already implemented.

## Brand direction

- Product: **WENOVA**
- Tagline: **Your phone. Your experience.**
- Personality: calm, adaptive, playful, practical.
- Current UI foundation: Jetpack Compose and Material 3 components.
- System appearance uses Android wallpaper-derived Material You colors on Android 12+; older Android versions use WENOVA's restrained brand palettes.
- Users can force Light or Dark independently of the device theme; Follow device is the default.
- System status/navigation bars and icon contrast follow the selected palette.
- Retro mode may use LCD-inspired palettes; those colors must not leak into other modes unless selected. Its navigation bar follows the Retro surface palette; the status bar is hidden only while Retro is selected and restored when leaving the mode.

## Mode design language and status

| Mode | Layout concept | Visual character | Implementation |
|---|---|---|---|
| Minimal | Text-first favourites home, clock/date and separate All apps destination | Quiet, high contrast, low density; LightOS-inspired restraint | Initial implementation merged; responsive typography safeguard added; device/accessibility validation pending |
| Flow | Searchable app grid or vertical list | Clear app discovery, restrained surfaces and compact controls | Initial implementation with search, sorting and adaptive grid/list; visual refinement remains |
| Retro | Full-width immersive feature-phone display above a fixed keypad/control deck | Monochrome phosphor green, monospaced, tactile; status bar hidden while active, navigation gesture area preserved | Shell, T9, navigation, contextual app actions, dedicated dialler and immersive layout implemented; device/accessibility validation pending |
| Smart | Time-led dashboard with configurable daily-information cards | Calm overview with clear hierarchy and compact status | Initial dashboard and optional integrations implemented; device/accessibility validation pending |

## Concept visuals

The SVG files in this folder are original project concept illustrations. They are not screenshots of a working application.

- [Four-mode overview](assets/modes-overview.svg)
- [Interaction flow](assets/interaction-flow.svg)
- [Animated brand concept](assets/wenova-hero.svg)

## Current visual foundation

The first Flow polish pass establishes a clearer WENOVA identity without changing launcher behavior:

- The earlier Flow polish pass introduced a compact wordmark, mode descriptor and contained appearance/mode controls.
- The later shared-header simplification supersedes those persistent controls: the current home surface keeps one Settings entry, with mode selection and appearance inside Settings.
- Search uses a softly tinted, rounded surface with a visible clear action, a large touch target, TalkBack naming and a keyboard Search action that dismisses the IME.
- Flow app icons sit in restrained tonal tiles inside softly surfaced, rounded app cells, separating icon artwork from the wallpaper and giving the grid a clearer editorial rhythm. Minimal keeps its quieter favourites-first treatment, with slightly clearer tile contrast, restrained elevation and accessible launch semantics.
- Dark and light brand palettes use neutral surfaces with a restrained lime accent. Follow device continues to use Material You on supported Android versions.

The home surface now prioritizes the task of each mode rather than explaining the mode back to the user. The shared header contains the WENOVA wordmark and one Settings entry. Mode selection, appearance, profiles, widgets, media controls and backup are available inside Settings instead of occupying permanent home-screen controls. Minimal uses a quiet text-first favourites list and a separate All apps destination; Flow prioritizes search and the app catalogue; Retro pairs its LCD readout and keypad with live T9 matches and a prominent OPEN action; Smart retains its configurable daily-information cards. Concept illustrations remain concepts, not screenshots.

## Motion principles

Motion should explain state changes, not decorate every action.

| Interaction | Suggested motion | Target |
|---|---|---|
| Mode switch | Content-size transition; subtle system haptic on explicit mode change | 180–240 ms target |
| Dashboard card changes | Interruptible content-size transition | 180–220 ms target |
| Favourite toggle | Brief scale/opacity feedback | 100–140 ms target |
| Retro key press | Native pressed state and subtle system haptic | 70–100 ms target |
| Retro keypad | High-contrast tonal keys and monospaced digit readout | Implemented initial treatment |

Durations are design targets, not hard requirements. Content-size transitions are implemented on the main surface and configurable dashboard content; subtle haptics are used for mode changes and Retro keypad input. The complete set of spatial transitions is not implemented. Flow grid cells now use a restrained surface treatment, while Smart's date/time hero has a stronger elevation hierarchy and supporting battery/calendar cards receive subtle elevation. Android's animator duration scale should be respected; verify reduced-motion behavior and perceived intensity on device.

## Reduced motion

Respect Android animator duration scale and accessibility preferences. When reduced motion is requested:
- Replace spatial transitions with immediate state changes or subtle fades.
- Do not use looping decorative animation.
- Preserve clear focus and pressed-state feedback.

## Accessibility

- Support system font scaling without clipping.
- Maintain readable contrast for text and icons.
- Use touch targets appropriate to Android accessibility guidance.
- Provide semantic labels for icon-only controls.
- Do not communicate state through color alone.
- Ensure app list, keypad and dialogs are usable with TalkBack.
- Respect system light/dark preference where possible.

Initial improvements now include scrollable long-form settings dialogs, a larger A–Z rail touch target with spoken navigation labels, app labels that wrap without a fixed line limit, and keypad buttons that can grow with text. These changes are not a substitute for a complete TalkBack and physical-device audit. The release audit must cover all four modes, all primary dialogs, external keyboard navigation in Retro, notification permission-denied states and the responsive width/font-scale matrix; unit tests cannot prove OEM rendering or spoken navigation.

## Layout behavior

- Adapt to portrait, landscape, split-screen and larger screens.
- Use safe insets and avoid overlapping system gesture areas.
- Make grid columns and list density responsive.
- Keep primary actions reachable one-handed without making controls too small.

## Component inventory

Currently present in the initial UI:
- Compact WENOVA wordmark and a single Settings entry in the shared home header.
- Soft-surface app search with an explicit clear action.
- Tonal Flow app-icon tiles and refined neutral brand surfaces.
- Minimal locale-aware clock/date, text-first ordered favourites, search and separate All apps destination.
- Retro feature-phone shell with a scrollable upper display, one horizontal row of equal-height Up / Down / Left / Right / OK navigation buttons, a 12-key numeric keypad, fixed MENU / OK / BACK soft keys, contextual display hints and explicit T9 result selection.
- Smart dashboard greeting, date context, time hero, battery level bar, gently elevated primary information cards and animated content resizing.
- App icon and label.
- Favourite chip and toggle.
- Minimal's Manage favourites dialog with accessible Move up/Move down and Remove actions.
- App list row and adaptive grid item.
- Search field.
- Alphabet rail.
- App action menu.
- Settings dialog with mode selection and secondary launcher tools.
- Appearance selection (Follow device, Light and Dark) is available in Settings.
- The shared home surface keeps one Settings entry; mode selection and secondary tools are intentionally kept out of the everyday home header.

Implemented at an initial level:
- Minimal locale-aware clock/date and text-first favourites.
- Retro keypad, T9 result display, contextual app actions and persistent digit shortcuts.
- Smart dashboard cards for time/date, battery, favourites and optional calendar, reminders, focus and weather.
- Mode/profile selection in Settings and native Android widget hosting.

Planned refinements include additional typography controls, more mode-specific motion and icon-pack support.

## Motion implementation note

Prefer Compose animation APIs for Compose surfaces. Keep animations interruptible, state-driven and scoped to the component that changes. Avoid timers or infinite animations for purely decorative effects. Provide stable content descriptions and semantics independent of animation.


## Minimal text-first visual direction

The first Minimal implementation uses existing Material 3 semantic colors and typography rather than introducing a separate palette or hard-coded theme. The presentation hierarchy is:

1. **Time:** large, light-weight clock using the device's locale-aware 12/24-hour preference.
2. **Date:** small uppercase locale-formatted date in `onSurfaceVariant`.
3. **Search:** full-width text entry with a single divider; no filled card or oversized rounded container.
4. **Favourites:** readable full-width text rows, subtle separators and no app-icon tiles.
5. **Secondary actions:** All apps and Settings remain available at the bottom; management stays behind an explicit action.

The app library's default Minimal list follows the same text-first rule: app labels are primary, app icons and card surfaces are omitted, and the existing favourite toggle remains a secondary action. The optional grid view retains app icons.

No LightOS proprietary assets, fonts or copied interface resources are used. Flow, Retro and Smart keep their existing visual identities.

## Minimal clock responsiveness

The Minimal clock uses a width- and font-scale-aware base size so its time string remains a single line on compact windows and larger accessibility text settings. The system font scale is still respected by Compose; the base size is reduced proportionally to protect the available width. Verify the visual result on physical devices at multiple font scales and in landscape/split-screen.

## Four-mode visual contract

- **Minimal:** quiet, text-first and favourites-led; LightOS-inspired design belongs here.
- **Flow:** app-discovery-first; grid/list and search remain the primary tools.
- **Retro:** feature-phone display and keypad interaction; keep its visual language isolated from the other modes.
- **Smart:** information-led dashboard; optional cards must remain user-controlled.

These are four presentations within one launcher. A redesign or theme direction does not create another mode. All four have initial implementations; device validation and full accessibility sign-off remain open.


## Retro control-deck refinement

- D-pad order: Up / Left / OK / Right / Down, with OK centred.
- Upper-display MENU / OPEN-or-SELECT / BACK hints are actionable; do not repeat them in a bottom soft-key row.
- CALL opens the dedicated in-app dialler; the dialler keypad and number readout reuse the Retro key, type and contrast tokens. Its CONTACTS action uses Android's phone-contact picker, and its CALL action hands the number to ACTION_DIAL for user confirmation.
- The dialler does not access call history or SMS and adds no READ_CONTACTS, CALL_PHONE or READ_CALL_LOG permission. END exits the current Retro flow to Home and is not a cellular hang-up action.
- Numeric keys use a uniform fixed height, including digit 1 without a letter caption.
- Use reclaimed vertical space for useful phone actions while preserving minimum touch-target dimensions.
