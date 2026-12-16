# TenSeven Spaces

[![Android](https://github.com/aimindseye/tenseven-spaces/actions/workflows/android.yml/badge.svg)](https://github.com/aimindseye/tenseven-spaces/actions/workflows/android.yml)
[![Checks](https://github.com/aimindseye/tenseven-spaces/actions/workflows/checks.yml/badge.svg)](https://github.com/aimindseye/tenseven-spaces/actions/workflows/checks.yml)
[![CodeQL](https://github.com/aimindseye/tenseven-spaces/actions/workflows/codeql.yml/badge.svg)](https://github.com/aimindseye/tenseven-spaces/actions/workflows/codeql.yml)
[![Security](https://github.com/aimindseye/tenseven-spaces/actions/workflows/security.yml/badge.svg)](https://github.com/aimindseye/tenseven-spaces/actions/workflows/security.yml)
[![Quality Gate Status](https://sonarcloud.io/api/project_badges/measure?project=aimindseye_tenseven-spaces&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=aimindseye_tenseven-spaces)
[![License: Apache 2.0](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](LICENSE)
[![Platform: Android 14+](https://img.shields.io/badge/Platform-Android_14+-167C80.svg)](#status)
[![Device: Unihertz Titan 2](https://img.shields.io/badge/Device-Unihertz_Titan_2-555.svg)](#status)
[![Permissions: install only](https://img.shields.io/badge/Permissions-install%20only-555.svg)](SECURITY.md)

<img src="docs/images/icon-preview.png" alt="TenSeven Spaces icon" width="264">

A separate **Work space** on your phone, with no company manager (MDM). TenSeven Spaces asks Android to make a work
profile and owns it itself, the way Shelter and Island do, so work apps get their own copy, their own accounts and
notifications, and a briefcase badge, and you can pause them when you are off. Built for the Unihertz Titan 2 and other
phones with a physical keyboard, and part of the TenSeven app family with the
[TenSeven launcher](https://github.com/aimindseye/tenseven-launcher),
[TenSeven Keyboard](https://github.com/aimindseye/tenseven-keyboard),
[TenSeven Terminal](https://github.com/aimindseye/tenseven-terminal) and
[TenSeven Cosgrove](https://github.com/aimindseye/tenseven-cosgrove).

Package: `io.github.aimindseye.tenseven.spaces`. Install from GitHub releases only (no Play Store). Verify the download
against `SHA256SUMS`.

## What it does

- **Setup** walks through four steps, one screen each: what a Work space is, the look, making the Work space
  (Android's own setup screens), and ready.
- **Play Store and Gmail are on in Work** as soon as it is made. Open the Gmail with the briefcase, add your work
  account there (Google Workspace or any mail account), then remove it from your personal Gmail. Personal and work
  mail, calendars and notifications then stay apart. The other apps Android puts in a new work profile (Contacts,
  Files and the like) are hidden, not removed: add them back from Add work apps.
- **Add apps you already have** to Work, several at once: tick them, then add. Calendar and other work apps are
  suggested first. Each gets its own copy with its own data. The list shows your personal apps too (such as TenSeven
  Terminal): a Play Store app opens on the work Play Store so it keeps updating; any other app is copied in, and
  Android asks you to confirm the install.
- **Two icons.** The personal TenSeven Spaces runs setup and opens the Work space. The one with the briefcase is the
  Work copy: adding apps, the Work space options and removing it are there. The personal side sends only its list of apps, and only to its own Work copy;
  it opens the Work copy the way the launcher does.
- **Work space options**, inside Work: block copying from work apps into personal ones, sharing into work apps, or
  screenshots of work apps (all Allowed until you change them), and set a **Work lock**, a separate PIN for work apps.
- **Work apps connected to personal** (on by default, a Work space option): every app in Work, plus TenSeven
  Calendar, Tasks and Notes, may connect to its own personal copy through Android's connected work and personal apps.
  An app uses it only if it asks for it, and you approve each one once in Android Settings > Connected work & personal
  apps. This is how TenSeven Calendar and Tasks show your Work items to the personal side, and so to Cosgrove ("how
  does my evening look?"), which stays in Personal. The list is kept up to date as you add apps. Turn the option off
  to disconnect them all.
- **Work contacts in personal apps.** Android's work-contacts search is left on, so personal apps such as the Phone,
  Messages and Cosgrove find a Work contact's name, number and email (not addresses or birthdays).
- **Remove the Work space** with every work app and its data. Asked inside Work, and only Y removes it.
- **TenSeven look by default** (black with the blue accent, like the other TenSeven apps); **phone theme** (Material
  You and light or dark) is a choice in setup and on the home screen.
- Keys: Up and Down choose, Enter opens, continues or adds, Space ticks an app, F finishes setup, R removes the Work
  space (inside Work), Back goes back.

## When it works, and when it cannot

A Work space you own satisfies accounts that ask for **no or basic mobile management**: a Google Workspace account
that already signs in to plain Gmail on the phone works the same way in work Gmail. It cannot satisfy an employer that
requires **Android Device Policy** (Workspace advanced management) or an enrolled, compliant device in **Intune**,
because those apps must own the work profile themselves. Android allows **one work profile per phone**: to switch to
your employer's manager later, remove this Work space first. Details, and what changed from the SableOS app, are in
[docs/STANDALONE_LIMITS.md](docs/STANDALONE_LIMITS.md).

## Status

Ported from Sable Spaces in SableOS (`aimindseye/zinwaq25-sableos`), with its tests and translations. Unit tests,
Android Lint, detekt, ktlint and the release build pass. **Not yet tested on a device as a standalone app.** Check on a
Titan 2: setup on a phone with no work profile, Play Store and Gmail present in Work, adding a work Google account,
adding Calendar, each option (including Work apps connected to personal, with TenSeven Calendar approved in Android
Settings), the Work lock, pausing from quick settings, and removing the Work space.

- `minSdk` 34 (Android 14, like the other TenSeven apps); built for and targeting Android 16.
- Permissions: only `REQUEST_INSTALL_PACKAGES`, to copy a picked app into Work when it is not on the Play Store
  (Android confirms each install). As the Work space's profile owner it asks only for the `wipe-data` admin policy,
  which for a profile owner removes the Work space and nothing else.
- 18 translations: Arabic, Chinese (simplified), Dutch, French, German, Greek, Hebrew, Hindi, Italian, Japanese,
  Korean, Polish, Portuguese, Russian, Spanish, Swedish, Turkish and Urdu.

## Release (GitHub install, signed)

Same script usage as `tenseven-launcher`, `tenseven-keyboard` and `tenseven-cosgrove`. Use the same release keystore
(`~/tenseven-release-2.jks`, alias `tenseven`) and never commit it.

```bash
bash tools/build-release.sh KEYSTORE ALIAS VERSION [VERSION_CODE]
# example: bash tools/build-release.sh ~/tenseven-release-2.jks tenseven 0.1.0
```

It asks for the keystore password (or reads `TENSEVEN_KEYSTORE_PASSWORD`), runs the tests and lint, builds the signed
release, checks the signature, package name, version and that it is not debuggable, then writes
`TenSeven-Spaces-VERSION.apk`, `SHA256SUMS` and `SOURCE_COMMIT.txt` to `~/Downloads/tenseven-spaces-release/VERSION`
(override with `TENSEVEN_RELEASE_DIR`) and prints the `gh release create` command. VERSION_CODE defaults to
MAJOR*10000 + MINOR*100 + PATCH. The repository must have no uncommitted tracked changes. Use the same key for every
release: Android refuses to update an app signed with a different one.

## Quality and CI

| Workflow | What it runs |
|---|---|
| Android | Unit tests, debug and release builds, Android Lint, detekt, ktlint, Kover; checks the release APK requests only the install permission and is not debuggable |
| Checks | `tests/run.sh`: shellcheck, XML, no tracked keys, only the install permission, only the wipe-data admin policy, no backup |
| CodeQL | Kotlin security-and-quality queries, on pull requests and weekly |
| Security | Gitleaks over the history (blocking) and a MobSF source scan (recorded) |
| SonarCloud | Quality gate with Kover coverage and the Lint report (needs the `SONAR_TOKEN` secret) |

Locally:

```bash
bash tests/run.sh
./gradlew :app:testDebugUnitTest :app:lintDebug :app:detekt :app:ktlintCheck -Ptenseven.strictQuality=true
```

See [CONTRIBUTING.md](CONTRIBUTING.md) and [SECURITY.md](SECURITY.md).

## Licence

Apache License 2.0. See [LICENSE](LICENSE), [NOTICE](NOTICE) and [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
