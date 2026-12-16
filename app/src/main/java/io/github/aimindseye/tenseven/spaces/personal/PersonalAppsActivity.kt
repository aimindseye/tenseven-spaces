package io.github.aimindseye.tenseven.spaces.personal

import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.Intent
import android.os.Bundle
import android.util.Log
import io.github.aimindseye.tenseven.spaces.core.PersonalAnswer
import io.github.aimindseye.tenseven.spaces.core.WorkSpace
import io.github.aimindseye.tenseven.spaces.platform.PersonalApps

/**
 * On the personal side, with no screen: answers the Work copy's request for the personal apps, so Add work apps can
 * list them (Android does not show the Work copy apps that are not installed in Work). Reached only through the
 * forwarding the Work copy sets up, and it answers only TenSeven Spaces itself: anyone else gets nothing.
 */
class PersonalAppsActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val isWorkCopy = getSystemService(DevicePolicyManager::class.java).isProfileOwnerApp(packageName)
        Log.i("TenSevenSpaces", "Personal side asked by $callingPackage (work copy $isWorkCopy, referrer $referrer)")
        if (isWorkCopy || callingPackage != packageName) {
            setResult(RESULT_CANCELED)
        } else {
            val apps = runCatching { PersonalApps(this).launchable() }.getOrDefault(emptyList())
            val answer =
                Intent()
                    .putStringArrayListExtra(PersonalAnswer.EXTRA_PACKAGES, ArrayList(apps.map { it.packageName }))
                    .putStringArrayListExtra(PersonalAnswer.EXTRA_LABELS, ArrayList(apps.map { it.label }))
                    .putExtra(PersonalAnswer.EXTRA_FROM_PLAY, apps.map { it.fromPlay }.toBooleanArray())
                    .putStringArrayListExtra(
                        PersonalAnswer.EXTRA_APKS,
                        ArrayList(apps.map { PersonalAnswer.joinApks(it.apks) }),
                    )
            setResult(RESULT_OK, answer)
        }
        finish()
    }
}
