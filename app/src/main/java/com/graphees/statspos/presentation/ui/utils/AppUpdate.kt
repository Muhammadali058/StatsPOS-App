package com.graphees.statspos.presentation.ui.utils

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.net.toUri
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.ktx.requestAppUpdateInfo
import com.google.android.play.core.install.model.UpdateAvailability
import com.graphees.statspos.utils.showToast
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration.Companion.milliseconds

private const val UPDATE_CHECK_TIMEOUT_MS = 3_000L

/**
 * Asks Google Play whether a newer version of this app is available.
 *
 * Returns false when the check fails or takes too long (no internet, no Play Store,
 * app not installed from Play Store), so it never blocks the user from logging in.
 */
suspend fun isAppUpdateAvailable(context: Context): Boolean {
    return try {
        withTimeoutOrNull(UPDATE_CHECK_TIMEOUT_MS.milliseconds) {
            val info = AppUpdateManagerFactory
                .create(context.applicationContext)
                .requestAppUpdateInfo()

            info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE
        } ?: false
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.w("AppUpdate", "Update check failed", e)
        false
    }
}

fun openPlayStore(context: Context) {
    val packageName = context.packageName

    try {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, "market://details?id=$packageName".toUri()).apply {
                setPackage("com.android.vending")
            }
        )
    } catch (e: ActivityNotFoundException) {
        // Play Store app is missing, fallback to browser
        try {
            context.startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    "https://play.google.com/store/apps/details?id=$packageName".toUri()
                )
            )
        } catch (e: ActivityNotFoundException) {
            context.showToast("No application found to open Play Store.")
        }
    }
}
