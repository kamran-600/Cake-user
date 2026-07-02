package com.cakecom.firebase

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.TaskStackBuilder
import com.cakecom.R
import com.cakecom.ui.notification.NotificationActivity
import com.cakecom.utils.SharedPreference
import com.google.android.datatransport.runtime.firebase.transport.LogEventDropped
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

import java.lang.ref.WeakReference

class MyFirebaseMessagingService : FirebaseMessagingService() {
    private val contextRef: WeakReference<Context> = WeakReference(this)

    //New Token..............s
    override fun onNewToken(deviceToken: String) {
        SharedPreference.get(this).deviceToken=deviceToken
    }

    override fun onMessageReceived(p0: RemoteMessage) {
        if (p0.notification != null) {
            val title = p0.notification?.title
            val body = p0.notification?.body

            sendNotificationData(contextRef.get(), body, title)
        } else {
            sendNotificationData(
                contextRef.get(),
                "hello",
                resources.getString(R.string.app_name)
            )        }
    }

    private fun sendNotificationData(
        context: Context?,
        body: String?,
        title: String?
    ) {
        val intent = Intent(this, NotificationActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)

        // I am this because I want home Activity as the parent of Notification Activity
        // I have also declared android:parentActivityName=".ui.home.HomeActivity"
        val pendingIntent = TaskStackBuilder.create(this).run {
            // Add the intent, which inflates the back stack.
            addNextIntentWithParentStack(intent)
            // Get the PendingIntent containing the entire back stack.
            getPendingIntent(
                0,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        val channelId = context!!.getString(R.string.default_notification_channel_id)
        val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        val notificationBuilder =
            NotificationCompat.Builder(context, channelId).setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title).setContentText(body).setAutoCancel(true)
                .setBadgeIconType(NotificationCompat.BADGE_ICON_SMALL)
                .setPriority(NotificationCompat.PRIORITY_HIGH).setSound(defaultSoundUri)
                .setContentIntent(pendingIntent)

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Since android Oreo notification channel is needed.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId, getString(R.string.app_name), NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(channel)
        }
        notificationManager.notify(0, notificationBuilder.build())
    }
}