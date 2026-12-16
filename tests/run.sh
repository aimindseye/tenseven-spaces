#!/usr/bin/env bash
# Static checks that need no Android SDK: shell scripts, XML resources, and a scan for files that must never be
# committed (keys, keystores, local SDK paths). CI runs this in .github/workflows/checks.yml.
set -euo pipefail
cd "$(dirname "$0")/.."

fail=0

echo "== shellcheck"
mapfile -t scripts < <(git ls-files '*.sh')
if ((${#scripts[@]})); then
    shellcheck "${scripts[@]}" || fail=1
fi

echo "== xmllint"
mapfile -t xml < <(git ls-files '*.xml')
for f in "${xml[@]}"; do
    xmllint --noout "$f" || fail=1
done

echo "== forbidden files"
if git ls-files | grep -E '(^|/)(keystore\.properties|local\.properties)$|\.(jks|keystore|p12|pem)$'; then
    echo "A key, keystore or local SDK file is tracked; remove it from git." >&2
    fail=1
fi

echo "== only the install permission"
# TenSeven Spaces works through Android's profile-owner APIs. Its one permission is REQUEST_INSTALL_PACKAGES, to copy
# an app the user picked into Work (Android confirms each install). No network, contacts, storage, SMS, call,
# location or accessibility (see SECURITY.md).
perms="$(grep -Eo '<uses-permission[^>]*android:name="[^"]+"' app/src/main/AndroidManifest.xml | grep -Eo '"[^"]+"$' || true)"
if [[ "$perms" != '"android.permission.REQUEST_INSTALL_PACKAGES"' ]]; then
    echo "TenSeven Spaces may request only REQUEST_INSTALL_PACKAGES (see SECURITY.md), found: $perms" >&2
    fail=1
fi

echo "== device admin policies"
# As the Work space's profile owner it asks only for wipe-data, which for a profile owner removes the Work space and
# nothing else. Any other policy needs a SECURITY.md update first.
policies="$(sed -n '/<uses-policies>/,/<\/uses-policies>/p' app/src/main/res/xml/device_admin.xml | grep -Eo '<[a-z-]+ ?/>' || true)"
if [[ "$policies" != "<wipe-data />" ]]; then
    echo "device_admin.xml may list only <wipe-data />, found: $policies" >&2
    fail=1
fi

echo "== no backup"
if ! grep -q 'android:allowBackup="false"' app/src/main/AndroidManifest.xml; then
    echo "The app must keep allowBackup=false." >&2
    fail=1
fi

exit "$fail"
