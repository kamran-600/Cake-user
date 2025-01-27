package com.cakecom.firebase

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import com.cakecom.R
import com.cakecom.utils.SharedPreference
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

import java.lang.ref.WeakReference

class MyFirebaseMessagingService : FirebaseMessagingService() {
    private val contextRef: WeakReference<Context> = WeakReference(this)

    //New Token..............s
    override fun onNewToken(deviceToken: String) {
        SharedPreference.get(this).deviceToken=deviceToken
    }

    @RequiresApi(Build.VERSION_CODES.M)
    override fun onMessageReceived(p0: RemoteMessage) {
        if (p0.notification != null) {
            val title = p0.notification?.title
            val body = p0.notification?.body
            val type = p0.data["notificationType"]
            val bookingID = p0.data["bookingId"]

            val intent = Intent("custom-event-name")
            // if (!LocalBroadcastManager.getInstance(this).sendBroadcast(intent))
            if (bookingID != null) {
                sendNotificationData(contextRef.get(), body, title, type, bookingID, p0)
            }
            // LocalBroadcastManager.getInstance(this).sendBroadcast(intent)

        } else {
            sendNotificationData(
                contextRef.get(),
                "hello",
                resources.getString(R.string.app_name),
                "0",
                "0",
                null
            )
        }
    }

    private fun sendNotificationData(
        context: Context?,
        body: String?,
        title: String?,
        type: String?,
        bookingId: String,
        p0Value: RemoteMessage?,
    ) {
        var pendingIntent: PendingIntent? = null
        var intent: Intent? = null
       /* intent = Intent(context, BookingDetailActivity::class.java).putExtra("bookingId", bookingId)

        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)*/

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            pendingIntent = PendingIntent.getActivity(
                this,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
            )
        } else {
            pendingIntent = PendingIntent.getActivity(
                this,
                0, intent, PendingIntent.FLAG_UPDATE_CURRENT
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