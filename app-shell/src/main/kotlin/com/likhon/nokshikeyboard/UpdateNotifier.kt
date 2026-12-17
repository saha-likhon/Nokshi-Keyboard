package com.likhon.nokshikeyboard

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.likhon.nokshikeyboard.ui.NokshiImeService
import com.likhon.nokshikeyboard.ui.R as UiR

/**
 * The update notification: "your keyboard needs an update — update it".
 *
 * Honest limit: GitHub cannot push to the phone. The notification appears when the app
 * itself checks (on launch, at most once a day — see [AppUpdater.autoCheck]), not the
 * second a release is published. Tapping it opens the About page, where the update card
 * downloads and installs the new version inside the app — no uninstall, settings,
 * snippets and themes stay.
 *
 * All words go through [tr], so the notification follows the app's language, not the
 * phone's locale: Bengali when the app is in Bengali, English when it is in English.
 */
object UpdateNotifier {
    private const val CHANNEL_ID = "nokshi_updates"
    private const val NOTIFICATION_ID = 1001

    /** Title, body and action button, in the app's language. */
    fun title(): String = tr("Nokshi Keyboard update available", "নকশী কিবোর্ডের আপডেট এসেছে")

    fun body(version: String): String = tr(
        "Version $version is available. Tap to update.",
        "ভার্সন ${version.digits()} এসেছে। আপডেট করতে ট্যাপ করুন।",
    )

    fun action(): String = tr("Update now", "আপডেট করুন")

    /**
     * Shows the notification for [release], once per call — [AppUpdater.autoCheck] only
     * calls this once per version. Android 13+ needs the notification permission: without
     * it nothing is posted (and nothing crashes); the in-app update card still shows.
     */
    fun postUpdateNotification(context: Context, release: LatestRelease): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return false
        val app = context.applicationContext
        val manager = app.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID,
                    tr("App updates", "অ্যাপ আপডেট"),
                    NotificationManager.IMPORTANCE_DEFAULT,
                ).apply { description = tr("When a new Nokshi Keyboard is available", "নতুন নকশী কিবোর্ড এলে") },
            )
        }
        // Tap (or the button): open the app at About, where the update card lives.
        val open = Intent(app, MainActivity::class.java).apply {
            putExtra(NokshiImeService.EXTRA_SCREEN, "about")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pending = PendingIntent.getActivity(
            app, 0, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(app, CHANNEL_ID)
            .setSmallIcon(UiR.drawable.ms_system_update)
            .setContentTitle(title())
            .setContentText(body(release.version))
            .setContentIntent(pending)
            .addAction(0, action(), pending)
            .setAutoCancel(true)            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        return runCatching { manager.notify(NOTIFICATION_ID, notification) }.isSuccess } fun cancelUpdateNotification(context: Context) { val manager = context.applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager; manager?.cancel(NOTIFICATION_ID)
    }
}
