# Contributing

TenSeven Spaces is a small, private-by-design Work space manager for the Unihertz Titan 2 and other keyboard phones.
The most useful contributions are fixes found on a real device, launcher and OEM compatibility reports, and tests for
`core/`.

## Workflow

1. Branch from `main`; one change per pull request.
2. Before you push:
   - `bash tests/run.sh`
   - `./gradlew :app:testDebugUnitTest :app:lintDebug :app:detekt :app:ktlintCheck -Ptenseven.strictQuality=true`
3. The CI workflows run on the pull request (Android, Checks, CodeQL, Security, SonarCloud). Docs-only changes
   skip the build.
4. Keep decisions in pure Kotlin with a unit test (`core/`). Android calls live in `admin/` (profile owner setup),
   `platform/` (the personal side), `work/` (screens inside the Work space), `ui/` and the activity.

## Code style

- `.editorconfig` is authoritative: UTF-8, LF, 4-space Kotlin, `ktlint_official`, 120 columns (detekt's limit too).
  Composables are PascalCase.
- detekt uses SableOS's `config/detekt.yml` unchanged (provenance in `config/DETEKT_PROVENANCE.env`) plus
  `config/detekt-tenseven.yml`. `config/detekt-baseline.xml` is empty and must stay empty.
- Explicit imports, named constants instead of magic numbers, no blanket `@Suppress`.
- Translations: add every new string key to `SpacesText.EN`, `values/strings.xml` and every `values-<lang>`;
  `SpacesTextTest` keeps them equal.

## Rules that do not bend

- No permissions, no network, no analytics, no accessibility service.
- No device admin policy beyond `wipe-data`, and no profile policy that the owner did not set on the options screen
  inside Work. Every request from the personal side is confirmed inside Work.
- No keys, keystores, device identifiers or personal data in the repository. Releases are signed locally with
  `tools/build-release.sh`.
- Code from another project comes in only with a compatible licence and a line in `THIRD_PARTY_NOTICES.md`.
