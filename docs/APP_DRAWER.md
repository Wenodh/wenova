# App drawer and navigation

WENOVA's app drawer makes a large installed-app collection quick to scan without an account or network access.

## Available interactions

- **Grid view:** adaptive icon grid for visual scanning.
- **List view:** vertical list with app labels and favourite controls.
- **Search:** matches app labels and package names, ignoring case and trimming surrounding whitespace.
- **Alphabet rail:** tap a visible A–Z initial to jump to the first matching app.
- **Favourite toggle:** pin or unpin an app from the list; the same favourite state is used by Minimal mode.
- **Favourite order:** Minimal's Manage dialog supports drag-and-drop reordering, accessible Move up/Move down controls and Remove actions; order is saved locally and also used by Smart quick launch. The same favourites are shared across all three modes.
- **App sorting:** Minimal's All apps view offer A–Z, Z–A and a custom order. Custom order is managed with accessible move controls and saved locally; newly installed apps are appended alphabetically.
- **Long press:** opens app actions:
  - Add to favourites or remove from favourites.
  - App info, using Android's application-details settings screen.
  - Uninstall, by requesting Android's system confirmation flow.

## Persistence

The selected grid/list layout is stored in Preferences DataStore under `app_drawer_grid_view`. Minimal's All apps view defaults to the text-first list when no value has been saved; users can switch to the adaptive grid. The preference is used only by Minimal's All apps view.

Favourite package names/order, app sort mode/custom app order and the selected launcher mode are stored locally using Preferences DataStore.

## Package catalogue refresh

The catalogue is loaded when the Home screen starts. While the Home screen is active, WENOVA registers a receiver for:

- `ACTION_PACKAGE_ADDED`
- `ACTION_PACKAGE_REMOVED`
- `ACTION_PACKAGE_REPLACED`
- `ACTION_PACKAGE_CHANGED`

A package event triggers a catalogue reload off the main thread. During an app update Android can emit a temporary package-removed event with `EXTRA_REPLACING`; WENOVA ignores that intermediate removal and refreshes when the replacement event arrives. The receiver is unregistered when the Home screen is disposed.

This is an in-process, screen-lifecycle-scoped receiver, not a permanent background service. If WENOVA is not active, it reloads the catalogue the next time the Home screen starts.

## Platform behavior and limitations

- App discovery uses PackageManager launcher-activity queries and the manifest's corresponding package-visibility query.
- Multiple launcher activities belonging to one package are currently collapsed into one app entry.
- App info and uninstall are delegated to Android. System apps, device policy or OEM restrictions may prevent removal; Android owns the final confirmation and result.
- The alphabet rail displays A–Z initials only and jumps to the first matching item. It is not a draggable fast-scroll control.
- Custom app ordering applies to Minimal's All apps destination; it is independent of Minimal home-favourites ordering. App sort mode and custom order persist in Preferences DataStore.
- Physical-device accessibility and large-font validation is still required.


## Minimal search and result navigation

Minimal resets its app-list/grid scroll position to the beginning whenever the query, destination or presentation changes. A no-results query presents a direct Clear search action; clearing retains search focus and requests the keyboard so another query can be entered immediately. An empty All apps view offers a return-to-Home action.

Search matching and ranking remain shared with the existing installed-app catalogue. No contacts, notification content, cloud results or additional permissions are introduced.

## Mode boundaries

The app catalogue is shared by Minimal and Retro, while Smart exposes its configured quick-launch favourites. Minimal's LightOS-inspired text-first home is a presentation choice, not a separate catalogue or mode. Search remains local and installed-app-focused across the launcher; it does not silently expand into contacts, web or other providers.
