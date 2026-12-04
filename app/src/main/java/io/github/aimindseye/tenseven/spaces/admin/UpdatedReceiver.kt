package io.github.aimindseye.tenseven.spaces.admin

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * After an update, in every profile where TenSeven Spaces runs: inside the Work space it finishes setup again, so a
 * Work space made by an earlier version is brought up to date without being made again. Elsewhere it does nothing.
 */
class UpdatedReceiver : BroadcastReceiver() {
    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        if (intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) WorkProfileSetup.finish(context)
    }
}
