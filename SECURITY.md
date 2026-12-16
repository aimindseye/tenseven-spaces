# Security

Please report a vulnerability privately through GitHub: **Security > Report a vulnerability** on
https://github.com/aimindseye/tenseven-spaces (private vulnerability reporting must be switched on under
Settings > Code security). Do not open a public issue for it.

TenSeven Spaces makes and owns a work profile, so inside that profile it holds profile-owner powers. Its design keeps
those powers small and in the owner's hands:

- **No outside manager.** The Work space's profile owner is this app on this phone. There is no server, no account,
  no remote command channel and no analytics. The app requests **one permission**, `REQUEST_INSTALL_PACKAGES`, used
  only inside Work to copy an app the user picked there from its files on the phone, when the app is not on the
  Play Store (Play Store apps open on the work Play Store instead). Android shows its own confirm screen for every
  such install. No network, contacts, storage, SMS, call, location or accessibility; CI fails if the release APK
  requests any other permission.
- **Its own copy only.** The Work copy lists the personal side's apps by asking the personal copy through one
  forwarded intent (`LIST_APPS`); the personal copy answers only when the caller is its own package, and the Work copy
  checks every name and path in the answer before showing it.
- **One admin policy.** `device_admin.xml` lists only `wipe-data`. For a profile owner, `wipeData` removes the Work
  space and its data and nothing on the personal side. `tests/run.sh` fails if another policy is added.
- **No policy is set without the owner.** When the Work space is made, the app names it, turns on Play Store and
  Gmail there once, hides the other apps Android put there (each can be added back), and enables the profile. Nothing else: the copy, share and
  screenshot options all start as Allowed and change only by a key press or tap on the options screen inside Work.
  At the owner's request it also lets apps in Work connect to their own personal copies (`setCrossProfilePackages`,
  Android's connected work and personal apps): every app in Work plus TenSeven Calendar, Tasks and Notes, kept up to
  date as apps are added. It is an option inside Work that starts as Allowed. Each app must still ask, and the user
  approves each one in Android Settings > Connected work & personal apps.
  It sets no network, logging, VPN, certificate, app-restriction or monitoring policy, and it never reads work data.
- **Nothing crosses from the personal side.** No cross-profile intent filters are set (and any an earlier version
  set are cleared). The personal copy only opens the Work copy's launcher screen, as the launcher does; adding apps,
  the options and removing the Work space happen on the Work copy's own screens, by the owner's taps or keys there
  (removal needs Y). Those screens are not exported and do nothing unless this copy is the profile owner.
- **Provisioning screens are system-only.** The `GET_PROVISIONING_MODE` and `ADMIN_POLICY_COMPLIANCE` activities and
  the admin receiver require `BIND_DEVICE_ADMIN`, which only the system holds.
- **Nothing to leak.** A few settings (the look, whether setup is done, and whether the Work space's first
  apps were set up) live in private preferences. Cloud backup and
  device-to-device transfer are off (`allowBackup=false`, `data_extraction_rules.xml`).

In scope: anything that lets another app add apps to Work, change its options or remove it without the owner's
confirmation; anything that widens the profile owner's powers; and the build, signing and CI configuration. Out of
scope: bugs in Android's managed-profile setup, in launchers, or in the apps the owner adds to Work.
