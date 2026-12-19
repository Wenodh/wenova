# Contributing to WENOVA

Thanks for your interest in WENOVA. The repository contains an early, installable native Android launcher foundation. Minimal and Flow have initial implementations; Retro and Smart are still product and engineering work in progress.

## Before contributing

- Read [README.md](README.md) for the current implementation snapshot.
- Review [PRODUCT_VISION.md](docs/PRODUCT_VISION.md), [FEATURES.md](docs/FEATURES.md) and [ARCHITECTURE.md](docs/ARCHITECTURE.md).
- Check [DECISIONS.md](docs/DECISIONS.md) before proposing a change that affects architecture or product scope.
- For UI changes, follow [DESIGN_SYSTEM.md](docs/DESIGN_SYSTEM.md).
- For the current app drawer behavior, see [APP_DRAWER.md](docs/APP_DRAWER.md).
- Follow [ANDROID_SETUP.md](docs/ANDROID_SETUP.md) to build and validate locally.

## Contribution priorities

Current high-value areas include:
- Physical-device validation on Nothing Phone (2) and other Android devices.
- Launcher lifecycle, HOME selection and package-change reliability.
- Accessibility, TalkBack and large-font support.
- Favourite ordering and gesture behavior.
- Retro/T9 implementation and Smart dashboard foundations.
- Unit/UI tests, performance profiling and documentation.

## Development expectations

- Prefer Kotlin and native Android APIs for launcher functionality.
- Keep core features offline-first.
- Do not introduce paid services or mandatory accounts.
- Avoid unnecessary permissions and background services.
- Keep mode-specific UI separate from shared app and preference state.
- Add tests for behavior, not only implementation details.
- Update documentation when implementation, scope or platform behavior changes.
- Do not mark a feature complete in documentation until the code and relevant validation support that claim.

## Pull requests

A good pull request should:
1. Explain the user problem.
2. Describe the behavior change and any limitations.
3. Include screenshots or a short recording for visual changes.
4. Include tests and device/API information.
5. Mention permissions, background work, network access and privacy implications.
6. Update all affected documentation.
7. State what was actually validated and what remains unverified.

## CI behavior

The Android GitHub Actions workflow is intentionally configured to run on pushes to `main`, not on every feature-branch commit or pull-request update. A merge to `main` triggers unit tests, debug APK assembly and artifact upload. Until then, contributors should run the relevant Gradle tasks locally when possible and report the exact validation performed.

## Visual assets and inspiration

Use original WENOVA assets or assets with compatible, documented licenses. Reference launchers may inform broad interaction ideas, but do not copy proprietary artwork, branding, screenshots or source code without permission and license review.

## Current project license

The project license is not yet selected. Until a license is added, contributions and reuse are subject to the repository owner's terms; do not assume an open-source license.
