# WENOVA — Technical decision log

This log records current choices and unresolved questions. Revisit decisions when implementation or platform testing provides better evidence.

## Accepted direction

### DEC-001 — Native Android application
**Status:** Accepted direction

Use Kotlin and Android APIs as the foundation. WENOVA must act as a real HOME application and integrate with Android launcher contracts. Compose is preferred for custom UI surfaces, but platform integration should use the correct native APIs.

### DEC-002 — One application with four modes
**Status:** Accepted

Minimal, Flow, Retro and Smart are presentation modes backed by shared app discovery, favourites, profiles and settings. They are not separate applications.

### DEC-003 — Offline-first core
**Status:** Accepted

Core Home, app discovery, launch, favourites, themes and local search must not require network access or account creation. Optional data providers may use the network.

### DEC-004 — Local-first persistence
**Status:** Accepted

Use local storage for launcher preferences and user configuration. Cloud sync is not part of the initial scope.

### DEC-005 — Upstream code requires license review
**Status:** Accepted

Evaluate Android Launcher3, Lawnchair and other projects as possible references or foundations. Before copying or adapting code, verify the exact repository license, notices, dependencies and compatibility. Keep attribution and license obligations. Do not assume the entire codebase has one license based on a component's license.

## Open decisions

### DEC-006 — Launcher foundation
**Status:** Open

Options:
- Build a focused launcher shell with Android SDK APIs.
- Reuse selected Android Launcher3 components.
- Fork a compatible open-source launcher after a code and license audit.

Decision criteria: maintenance health, Android compatibility, Compose interoperability, widget support, code complexity, license obligations and ability to deliver the intended UX.

### DEC-007 — Minimum Android version
**Status:** Proposed: Android 12+

Validate API requirements and device coverage before locking minSdk. Target and compile SDK should follow current stable Android tooling at implementation time.

### DEC-008 — Persistence implementation
**Status:** Proposed: DataStore first; Room only when justified.

Avoid adding a database before there is a clear relational/query need.

### DEC-009 — Weather provider
**Status:** Open

Prefer no-key or user-configurable providers only after reviewing reliability, terms, privacy and rate limits. Weather is not a core launcher dependency.

### DEC-010 — Usage access and app blocking
**Status:** Open

Usage insights may require special user-granted access. True app blocking may require mechanisms unavailable to ordinary launchers. Do not promise hard blocking until a supported, policy-compliant implementation is proven.

### DEC-011 — License and distribution
**Status:** Open

Choose a project license after deciding how original source, artwork and any upstream code will be combined. Third-party assets and dependencies must retain their own terms.

## Decision review checklist

Before accepting a technical decision, record:
- Context and problem.
- Options considered.
- Chosen approach and why.
- Trade-offs and risks.
- Validation needed.
