# WENOVA — Proposed architecture

> Architecture proposal, not a description of code that already exists. Validate platform APIs and the chosen launcher foundation before implementation.

## Technology direction

- Kotlin and Android SDK.
- Jetpack Compose for custom launcher surfaces where it integrates cleanly with Android launcher requirements.
- Native Android APIs for HOME integration, package discovery, app launching, widget hosting and media sessions.
- DataStore for simple preferences.
- Room only when structured local data and queries justify a database.
- Gradle for builds; GitHub Actions for CI and APK artifacts.

## System context

```mermaid
flowchart TB
  User[User] --> Home[WENOVA HOME activity]
  Home --> UI[Presentation layer]
  UI --> Modes[Mode renderer]
  UI --> Search[Search and app discovery]
  UI --> Widgets[Android widget host]
  UI --> Media[Media controls]
  Modes --> Domain[Shared domain models]
  Search --> Domain
  Widgets --> Android[Android framework]
  Media --> Android
  Domain --> Data[Repositories]
  Data --> Store[(Local preferences / database)]
  Android --> Packages[Package Manager]
  Android --> Home
```

## Suggested module boundaries

Start as a small, understandable application. Split Gradle modules only when ownership or build complexity justifies it.

| Boundary | Responsibility |
|---|---|
| app | Application, HOME activity, dependency wiring |
| launcher-ui | Home surfaces, app drawer, search UI and settings UI |
| launcher-domain | App item, favourite, profile and mode models; use cases |
| launcher-data | Package catalogue adapter and local persistence |
| launcher-platform | Android-specific adapters: intents, widgets, media, permissions |
| design-system | Tokens, typography, components, icons and motion |

These are logical boundaries; they do not all need to be separate Gradle modules in the first commit.

## Core domain concepts

- **AppEntry:** stable package identifier, user-visible label, icon reference and launch capability.
- **Favourite:** package identifier plus user-defined ordering.
- **LauncherMode:** Minimal, Flow, Retro or Smart.
- **Profile:** named presentation configuration and active mode.
- **Theme:** color, typography, icon and spacing configuration.
- **DashboardCard:** typed, optional data surface with an explicit provider and refresh policy.

Do not persist transient Android objects such as Activity, Context, Drawable or Intent instances in the database. Persist stable identifiers and reconstruct platform objects when needed.

## App discovery and package visibility

Use Android's PackageManager and current package visibility rules. Declare only the package queries needed for the product's supported discovery behavior. Review Google Play's package visibility policy before publishing; do not assume unrestricted package enumeration is permitted.

Package changes should invalidate or refresh the app catalogue. Handle apps that become unavailable between listing and launch.

## Android HOME integration

- Declare the activity with the appropriate HOME/DEFAULT intent filter.
- Follow current Android requirements for the launcher activity and exported state.
- Let Android present the system's default Home selection experience.
- Do not attempt to replace system UI surfaces that third-party launchers cannot control.
- Test gesture navigation, three-button navigation, task switching and device restart.

## Persistence strategy

| Data | Candidate storage |
|---|---|
| Theme, mode, simple preferences | DataStore |
| Favourites and ordering | DataStore initially; Room if richer queries emerge |
| Profiles | DataStore initially |
| Cached app metadata | In-memory cache; persist only if justified |
| Dashboard history | Avoid unless a user-facing feature requires it |

## UI state flow

Use unidirectional data flow:
1. UI emits an intent/action.
2. ViewModel invokes a use case.
3. Repository reads or updates data.
4. StateFlow exposes immutable UI state.
5. UI renders state.

Avoid putting Android package scanning, database operations or permission flows inside composables.

## Performance constraints

- Do not scan packages repeatedly on every recomposition.
- Cache icons and labels carefully; invalidate on package updates.
- Keep the Home first frame lightweight.
- Avoid unnecessary wake locks, polling and permanent background services.
- Use lazy lists for large app collections.
- Measure cold start, frame timing, memory and battery on physical devices.

## Testing strategy

- Unit tests for sorting, filtering, T9 matching, profile serialization and reducers.
- Instrumentation tests for HOME role, package discovery and app launch.
- UI tests for mode switching, search, favourites and large fonts.
- Manual device matrix for Android versions, navigation modes, foldable/large screens and OEM behavior.
