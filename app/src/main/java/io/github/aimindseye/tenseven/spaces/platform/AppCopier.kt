package io.github.aimindseye.tenseven.spaces.platform

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.content.pm.PackageManager
import android.net.Uri
import android.util.Log
import io.github.aimindseye.tenseven.spaces.core.AppChoice
import java.io.File
import java.util.concurrent.ConcurrentHashMap

/**
 * Inside the Work space: puts an app the user picked into Work when turning it on cannot. A Play Store app opens on
 * the work Play Store, so it installs and updates from there; any other app is copied from its files on the phone,
 * and Android asks the user to confirm the install (a Work space with no company manager cannot install silently).
 */
class AppCopier(
    private val context: Context,
) {
    /** Opens [app]'s page on the work Play Store. False when there is no Play Store in Work. */
    fun openOnPlay(app: AppChoice): Boolean =
        runCatching {
            val page =
                Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=${app.packageName}"))
                    .setPackage(PLAY_STORE)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(page)
        }.onFailure { Log.w(TAG, "Could not open the work Play Store", it) }
            .isSuccess

    /** Starts copying [app] into Work from its files; Android then asks the user. False when that could not start. */
    fun copy(app: AppChoice): Boolean =
        runCatching {
            val installer = context.packageManager.packageInstaller
            val params =
                PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL).apply {
                    setAppPackageName(app.packageName)
                    setInstallReason(PackageManager.INSTALL_REASON_USER)
                }
            val id = installer.createSession(params)
            installer.openSession(id).use { session ->
                app.apks.forEachIndexed { i, path ->
                    val file = File(path)
                    file.inputStream().use { input ->
                        session.openWrite("part$i.apk", 0, file.length()).use { output ->
                            input.copyTo(output)
                            session.fsync(output)
                        }
                    }
                }
                val done =
                    Intent(context, CopyResultReceiver::class.java).putExtra(EXTRA_PACKAGE, app.packageName)
                val flags = PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                session.commit(PendingIntent.getBroadcast(context, id, done, flags).intentSender)
            }
            Copies.started(app.packageName)
        }.onFailure { Log.w(TAG, "Could not copy ${app.packageName} into Work", it) }
            .isSuccess

    companion object {
        const val EXTRA_PACKAGE = "io.github.aimindseye.tenseven.spaces.extra.COPY_PACKAGE"
        private const val PLAY_STORE = "com.android.vending"
        private const val TAG = "TenSevenSpaces"
    }
}

/** Copies under way in this process and how each ended: true installed, false failed or turned down. */
object Copies {
    private val ended = ConcurrentHashMap<String, Boolean>()

    fun started(pkg: String) {
        ended.remove(pkg)
    }

    fun ended(
        pkg: String,
        installed: Boolean,
    ) {
        ended[pkg] = installed
    }

    /** How the copy of [pkg] ended, or null while Android is still asking. */
    fun result(pkg: String): Boolean? = ended[pkg]
}

/**
 * Android's answers about a copy: when it needs the user's OK, this shows Android's own install screen; when it is
 * done, it records how it ended for the Added screen. Not exported: only Android's installer calls it, through the
 * app's own PendingIntent.
 */
class CopyResultReceiver : BroadcastReceiver() {
    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        val pkg = intent.getStringExtra(AppCopier.EXTRA_PACKAGE) ?: return
        when (val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)) {
            PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                val confirm = intent.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)
                confirm?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)?.let(context::startActivity)
            }

            else -> {
                Log.i("TenSevenSpaces", "Copy of $pkg ended: $status")
                Copies.ended(pkg, status == PackageInstaller.STATUS_SUCCESS)
            }
        }
    }
}
