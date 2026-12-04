# Security

Please report a vulnerability privately through GitHub: **Security > Report a vulnerability** on
https://github.com/aimindseye/tenseven-spaces (private vulnerability reporting must be switched on under
Settings > Code security). Do not open a public issue for it.

TenSeven Spaces makes and owns a work profile, so inside that profile it holds profile-owner powers. Its design keeps
those powers small and in the owner's hands:

- **No outside manager.** The Work space's profile owner is this app on this phone. There is no server, no account,
  no remote command channel and no analytics. The app requests **no permissions** (no network, contacts, storage,
  SMS, call, location or accessibility); CI fails if the release APK requests any.
- **One admin policy.** `device_admin.xml` lists only `wipe-data`. For a profile owner, `wipeData` removes the Work
  space and its data and nothing on the personal side. `tests/run.sh` fails if another policy is added.
- **No policy is set without the owner.** When the Work space is made, the app names it, forwards its own three
  actions into it, turns on Play Store and Gmail there, and enables the profile. Nothing else: the copy, share and
  screenshot options all start as Allowed and change only by a key press or tap on the options screen inside Work.
  It sets no network, logging, VPN, certificate, app-restriction or monitoring policy, and it never reads work data.
- **Requests from the personal side are confirmed inside Work.** Adding an app, opening the options and removing the
  Work space reach the Work copy through Android's cross-profile intent forwarding, which any personal app can also
  use. So each request is shown in full inside Work and needs the owner's Enter or Y there (removal needs Y). A
  package name from the other side must look like a package name, and its label is shown beside it, never instead.
  The screens do nothing unless this copy is the profile owner.
- **Provisioning screens are system-only.** The `GET_PROVISIONING_MODE` and `ADMIN_POLICY_COMPLIANCE` activities and
  the admin receiver require `BIND_DEVICE_ADMIN`, which only the system holds.
- **Nothing to leak.** Two settings (the look and whether setup is done) live in private preferences. Cloud backup and
  device-to-device transfer are off (`allowBackup=false`, `data_extraction_rules.xml`).

In scope: anything that lets another app add apps to Work, change its options or remove it without the owner's
confirmation; anything that widens the profile owner's powers; and the build, signing and CI configuration. Out of
scope: bugs in Android's managed-profile setup, in launchers, or in the apps the owner adds to Work.
