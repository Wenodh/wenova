# App drawer and navigation

WENOVA's app drawer is designed to make a large installed-app collection quick to scan without requiring an account or network access.

## Available interactions

- **Grid view:** adaptive icon grid for quick visual scanning.
- **List view:** compact vertical list with labels and favourite controls.
- **Search:** matches both app labels and package names, ignoring case.
- **Alphabet rail:** tap a visible initial to jump to the first matching app.
- **Long press:** opens app actions.
  - Add to favourites (shared with Minimal mode).
  - App info (Android system app-details screen).
  - Uninstall (Android system confirmation flow).

## Platform behavior

- WENOVA requests the Android system app-info screen rather than trying to modify app settings itself.
- Uninstall is a request to Android. System apps, device policy, or OEM restrictions may prevent removal; Android owns the final confirmation and result.
- The alphabet rail uses the first visible character of each app label and only displays A–Z initials.
- Search is local and uses the already-loaded installed-app catalogue.

## Current limitations

- App install, removal, and update broadcasts are not yet observed. Returning to/restarting WENOVA reloads the catalogue; automatic refresh is a follow-up.
- Alphabetical navigation currently jumps to the first matching item, not a draggable fast-scroll thumb.
- Grid/list choice is a transient UI preference in this milestone and is not persisted yet.
- Physical-device accessibility and large-font validation is still required.
