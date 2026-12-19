# Contributing to WENOVA

Thanks for your interest in WENOVA. The project is currently in product definition and early engineering setup.

## Before contributing

- Read [README.md](README.md).
- Review [PRODUCT_VISION.md](docs/PRODUCT_VISION.md), [FEATURES.md](docs/FEATURES.md) and [ARCHITECTURE.md](docs/ARCHITECTURE.md).
- Check [DECISIONS.md](docs/DECISIONS.md) before proposing a change that affects architecture or product scope.
- For UI changes, follow [DESIGN_SYSTEM.md](docs/DESIGN_SYSTEM.md).

## Contribution priorities

At this stage, useful contributions include:
- Android HOME activity and launcher compatibility research.
- Package discovery and app launch reliability.
- Accessibility reviews.
- UX flows for the four modes.
- Performance profiling on real devices.
- Tests and documentation.

## Development expectations

- Prefer Kotlin and native Android APIs for launcher functionality.
- Keep core features offline-first.
- Do not introduce paid services or mandatory accounts.
- Avoid unnecessary permissions and background services.
- Keep mode-specific UI separate from shared app and preference state.
- Add tests for behavior, not only implementation details.
- Update documentation when scope or behavior changes.

## Pull requests

A good pull request should:
1. Explain the user problem.
2. Describe the behavior change.
3. Include screenshots or a short recording for visual changes.
4. Include tests and device/API information.
5. Mention permissions, background work, network access and privacy implications.
6. Update relevant documentation.

## Visual assets and inspiration

Use original WENOVA assets or assets with compatible, documented licenses. Reference launchers may inform broad interaction ideas, but do not copy proprietary artwork, branding, screenshots or source code without permission and license review.

## Current status

The project license is not yet selected. Until a license is added, contributions and reuse are subject to the repository owner's terms; do not assume an open-source license.
