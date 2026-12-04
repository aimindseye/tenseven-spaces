# TenSeven Spaces as a standalone app

Sable Spaces shipped inside SableOS. It never needed the ROM's privileges: every call is a public
`DevicePolicyManager`, `CrossProfileApps` or `LauncherApps` API that any app may make for a work profile it owns. So the
standalone app keeps all of its behaviour. This page lists what changed, and what no app without an MDM can do.

## What changed from Sable Spaces

| Sable Spaces (SableOS) | TenSeven Spaces |
|---|---|
| `org.sableos.titan2.spaces`, `minSdk` 36 (SableOS images only) | `io.github.aimindseye.tenseven.spaces`, `minSdk` 34 like the other TenSeven apps |
| Preinstalled for the main user and in work profiles (`preinstalled-packages-sable-spaces.xml`) | Installed by the user; Android's provisioning copies it into the new Work space |
| No launcher icon: Sable Setup's Work space row opened it | Its own icon, its own five-step setup, then a home screen. The copy inside Work turns its own icon off, so the launcher shows one |
| Sable accent from the ROM's appearance provider | TenSeven colours by default, or the phone's theme (Material You), chosen in setup and on the home screen |
| Platform Views | Jetpack Compose with the TenSeven design components; the same keyboard keys |
| Work space started empty | Play Store and Gmail are turned on in Work when it is made; Calendar and other work apps are offered first |
| "Personal · Work switch on Start" | Pause from Android's quick settings or a launcher that supports it |
| Actions `org.sableos.spaces.action.*` | Actions `io.github.aimindseye.tenseven.spaces.action.*`, so the two never answer each other |

## What no app without an MDM can do

- **Satisfy an employer's own manager.** Google Workspace *advanced* mobile management needs Android Device Policy to
  own the work profile, and Intune device enrollment needs Company Portal to own it. Accounts with *no* or *basic*
  management work; a Workspace account that already signs in to plain Gmail on the phone is one of these.
- **Have two work profiles.** Android allows one per phone. Remove this Work space before letting an employer make
  theirs.
- **Pause or resume Work from the app.** `requestQuietModeEnabled` is allowed only for the default launcher or a
  privileged app, so the app points to quick settings (and the TenSeven launcher) instead.
- **Remove the Work space from the personal side directly.** Only its profile owner (the copy inside Work) or
  Android's Settings can; the app forwards the request into Work, where the owner confirms it.

## Device checks still to do

Not yet run on a Titan 2 with stock Android 16: making the Work space; Play Store and Gmail present in Work; adding a
work Google account in work Gmail; adding Calendar; each option and the Work lock; pausing from quick settings; work
notifications in the TenSeven launcher Hub; removing the Work space.
