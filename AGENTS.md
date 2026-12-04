# TenSeven Spaces — instructions for coding agents

Read this, `CONTRIBUTING.md`, `SECURITY.md`, `.editorconfig`, `config/detekt*.yml` and the workflows under
`.github/workflows/` before every task. CI is authoritative; if a rule here conflicts with a check, report it instead
of weakening either.

1. Check `git status` first and preserve existing work. Do not reset, stash, rebase or force-push without approval.
2. New or changed Kotlin must pass `-Ptenseven.strictQuality=true` (detekt, ktlint, Lint) with no new baseline entries.
3. Put behaviour in pure, unit-tested Kotlin under `core/`; keep activities, Compose and Android calls thin.
4. Never add a permission, a device admin policy other than `wipe-data`, or a profile policy the owner did not choose
   on the options screen inside Work, without explicit approval and a SECURITY.md update. Requests that cross from the
   personal side into Work stay confirmed inside Work.
5. Never touch signing keys or publish a release; `tools/build-release.sh` is run by the maintainer.
6. Every user-visible line lives in `core/SpacesText.kt`, `res/values/strings.xml` and each `values-<lang>`;
   `SpacesTextTest` keeps them equal. Add a key to all of them.
7. Say what was verified on a device and what was not.
