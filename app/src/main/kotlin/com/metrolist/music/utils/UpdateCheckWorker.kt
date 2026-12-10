/**
 * MUZY Project (C) 2026 Suhail Butt
 * Based on Meld / Metrolist | Licensed under GPL-3.0
 */

package com.metrolist.music.utils

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.metrolist.music.BuildConfig
import com.metrolist.music.R
import com.metrolist.music.constants.CheckForUpdatesKey
import com.metrolist.music.constants.UpdateChannel
import com.metrolist.music.constants.UpdateChannelKey
import com.metrolist.music.constants.UpdateNotificationsEnabledKey
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

class UpdateCheckWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        if (!BuildConfig.UPDATER_AVAILABLE) return Result.success()

        val prefs = applicationContext.dataStore.data.first()
        val enabled = prefs[CheckForUpdatesKey] ?: true
        val notificationsEnabled = prefs[UpdateNotificationsEnabledKey] ?: true
        if (!enabled) return Result.success()

        val channel = runCatching {
            UpdateChannel.valueOf(prefs[UpdateChannelKey] ?: UpdateChannel.STABLE.name)
        }.getOrDefault(UpdateChannel.STABLE)

        val (releaseInfo, hasUpdate) = Updater.checkForUpdate(forceRefresh = true, channel = channel)
            .getOrNull() ?: return Result.retry()

        if (hasUpdate && releaseInfo != null && notificationsEnabled) {
            val url = Updater.getDownloadUrlForCurrentVariant(releaseInfo) ?: return Result.success()
            val intent = Intent(Intent.ACTION_VIEW, url.toUri())
            val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            val pending = PendingIntent.getActivity(applicationContext, 1001, intent, flags)
            val notification = NotificationCompat.Builder(applicationContext, "updates")
                .setSmallIcon(R.drawable.small_icon)
                .setContentTitle(applicationContext.getString(R.string.update_available_title))
                .setContentText("MUZY ${releaseInfo.versionName} is available")
                .setContentIntent(pending)
                .setAutoCancel(true)
                .build()

            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(applicationContext, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
            ) {
                NotificationManagerCompat.from(applicationContext).notify(1001, notification)
            }
        }

        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "muzy_periodic_update_check"

        fun schedule(context: Context) {
            if (!BuildConfig.UPDATER_AVAILABLE) return
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            val request = PeriodicWorkRequestBuilder<UpdateCheckWorker>(12, TimeUnit.HOURS)
                .setConstraints(constraints)
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request,
            )
        }
    }
}
