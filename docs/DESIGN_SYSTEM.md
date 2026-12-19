# WENOVA — Design system and motion

## Design intent

WENOVA has one visual foundation and four distinct personalities. Modes should feel related through spacing, interaction feedback and shared components, while typography, density and color can change meaningfully.

## Brand direction

- Product: **WENOVA**
- Tagline: **Your phone. Your experience.**
- Personality: calm, adaptive, playful, practical.
- Default direction: dark-neutral or system-following surface, clear typography and one restrained accent.
- Retro mode may use LCD-inspired palettes; those colors must not leak into other modes unless selected.

## Mode design language

| Mode | Layout | Visual character |
|---|---|---|
| Minimal | Sparse clock, curated favourites | Quiet, high contrast, low density |
| Flow | Vertical app list and alphabet rail | Fast, typographic, touch-friendly |
| Retro | Keypad grid and compact readouts | LCD-inspired, deliberate, tactile |
| Smart | Modular information cards | Organized, glanceable, configurable |

## Concept visuals

The SVG files in this folder are original project concept illustrations. They are not screenshots of a working application.

- [Four-mode overview](assets/modes-overview.svg)
- [Interaction flow](assets/interaction-flow.svg)
- [Animated brand concept](assets/wenova-hero.svg)

## Motion principles

Motion should explain state changes, not decorate every action.

| Interaction | Suggested motion | Target |
|---|---|---|
| Mode switch | Crossfade with a small positional transition | 180–240 ms |
| Open app drawer | Short upward reveal | 180–220 ms |
| Search open | Fade + subtle scale | 140–180 ms |
| Favourite toggle | Brief scale/opacity feedback | 100–140 ms |
| Profile switch | Crossfade; preserve stable shared elements | 180–240 ms |
| Retro key press | Short pressed-state feedback | 70–100 ms |

Durations are design targets, not hard requirements. Measure on low-end devices and keep interaction responsive.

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

## Layout behavior

- Adapt to portrait, landscape, split-screen and larger screens.
- Use safe insets and avoid overlapping system gesture areas.
- Make grid columns and list density responsive.
- Keep primary actions reachable one-handed without making controls too small.

## Component inventory (planned)

- Clock/date block
- Favourite app tile
- Vertical app row
- Alphabet index
- Search field and result row
- Retro keypad key
- Dashboard card
- Mode/profile selector
- Theme and typography controls
- Widget container

## Motion implementation note

Prefer Compose animation APIs for Compose surfaces. Keep animations interruptible, state-driven and scoped to the component that changes. Avoid timers or infinite animations for purely decorative effects. Provide stable content descriptions and semantics independent of animation.
