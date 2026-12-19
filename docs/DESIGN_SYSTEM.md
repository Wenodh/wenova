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
- Retro mode may use LCD-inspired palettes; those colors must not leak into other modes unless selected.

## Mode design language and status

| Mode | Layout concept | Visual character | Implementation |
|---|---|---|---|
| Minimal | Favourites-focused home surface | Quiet, high contrast, low density | Initial functional surface and mode identity strip |
| Flow | Searchable app grid or vertical list | Quiet editorial hierarchy, soft icon tiles, clear search and compact controls | Initial visual polish and mode identity strip implemented; deeper refinement in progress |
| Retro | T9 terminal with LCD readout and keypad | Monochrome phosphor green, monospaced, tactile | Initial visual redesign and mode identity strip implemented; physical keyboard and offline T9 preserved |
| Smart | Time-led greeting, prominent clock/date, device-power summary and configurable supporting cards | Calm daily overview with clear hierarchy and compact status | First visual redesign implemented; card visibility, order and reset remain intact |

## Concept visuals

The SVG files in this folder are original project concept illustrations. They are not screenshots of a working application.

- [Four-mode overview](assets/modes-overview.svg)
- [Interaction flow](assets/interaction-flow.svg)
- [Animated brand concept](assets/wenova-hero.svg)

## Current visual foundation

The first Flow polish pass establishes a clearer WENOVA identity without changing launcher behavior:

- A compact wordmark and mode-specific uppercase descriptor replace the generic title/subtitle treatment.
- Appearance settings sit in a contained circular control; mode switching uses a filled tonal pill.
- Search uses a softly tinted, rounded surface with a visible clear action, a large touch target, TalkBack naming and a keyboard Search action that dismisses the IME.
- Flow app icons sit in restrained tonal tiles inside softly surfaced, rounded app cells, separating icon artwork from the wallpaper and giving the grid a clearer editorial rhythm. Minimal keeps its quieter favourites-first treatment, with slightly clearer tile contrast, restrained elevation and accessible launch semantics.
- Dark and light brand palettes use neutral surfaces with a restrained lime accent. Follow device continues to use Material You on supported Android versions.

A compact mode identity strip now reinforces the selected experience with a distinct accent, a short purpose statement and a consistent position indicator. It is deliberately shared in structure while keeping each mode's personality clear. The shared foundation is now paired with a first Minimal redesign: a spacious favourites grid, a helpful empty state, an explicit app-library action and gesture guidance. Retro has a dedicated dark terminal shell, LCD-style input display and high-contrast keypad. Smart now uses a time-led greeting, a prominent clock/date hero, a battery percentage and level bar, and clearer empty-dashboard guidance while retaining configurable card order. Concept illustrations remain concepts, not screenshots.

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

Initial improvements now include scrollable long-form settings dialogs, a larger A–Z rail touch target with spoken navigation labels, app labels that wrap without a fixed line limit, and keypad buttons that can grow with text. These changes are not a substitute for a complete TalkBack and physical-device audit.

## Layout behavior

- Adapt to portrait, landscape, split-screen and larger screens.
- Use safe insets and avoid overlapping system gesture areas.
- Make grid columns and list density responsive.
- Keep primary actions reachable one-handed without making controls too small.

## Component inventory

Currently present in the initial UI:
- Compact WENOVA wordmark, mode descriptor, mode identity strip and contained appearance/mode controls.
- Soft-surface app search with an explicit clear action.
- Tonal Flow app-icon tiles and refined neutral brand surfaces.
- Minimal favourites tiles, pinned-count context, an empty-state invitation and a full-width app-library action.
- Retro terminal shell with an LCD input display, offline indicator, monospaced keypad labels, dedicated action keys and subtle keypad haptics.
- Smart dashboard greeting, date context, time hero, battery level bar, gently elevated primary information cards and animated content resizing.
- App icon and label.
- Favourite chip and toggle.
- Minimal's Manage favourites dialog with accessible Move up/Move down and Remove actions.
- App list row and adaptive grid item.
- Search field.
- Alphabet rail.
- App action menu.
- Minimal/Flow mode switch.
- Global Appearance control for Follow device, Light and Dark.

Planned:
- Clock/date block (initial Smart dashboard).
- Retro keypad key and T9 result display (initial treatment implemented).
- Dashboard cards for time/date, battery and favourite shortcuts, with an accessible customization dialog.
- Mode/profile selector.
- Typography controls.
- Android widget container.

## Motion implementation note

Prefer Compose animation APIs for Compose surfaces. Keep animations interruptible, state-driven and scoped to the component that changes. Avoid timers or infinite animations for purely decorative effects. Provide stable content descriptions and semantics independent of animation.
