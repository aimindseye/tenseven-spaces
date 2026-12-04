package io.github.aimindseye.tenseven.spaces.admin

import android.app.admin.DeviceAdminReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent

/** TenSeven Spaces as the Work space's profile owner. It is never a device admin of the personal side. */
class SpacesAdminReceiver : DeviceAdminReceiver() {
    /** Sent inside the new Work space when this app becomes its admin; finishing is skipped until it is the owner. */
    override fun onEnabled(
        context: Context,
        intent: Intent,
    ) {
        WorkProfileSetup.finish(context)
    }

    /** Sent inside the new Work space when Android's setup has made it. */
    override fun onProfileProvisioningComplete(
        context: Context,
        intent: Intent,
    ) {
        WorkProfileSetup.finish(context)
    }

    companion object {
        fun component(context: Context): ComponentName = ComponentName(context, SpacesAdminReceiver::class.java)
    }
}
