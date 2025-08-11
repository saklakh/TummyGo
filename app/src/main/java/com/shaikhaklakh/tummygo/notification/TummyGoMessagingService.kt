package com.shaikhaklakh.tummygo.notification

import android.Manifest
import android.app.PendingIntent
import android.content.Intent
import androidx.annotation.RequiresPermission
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.shaikhaklakh.tummygo.MainActivity
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class TummyGoMessagingService : FirebaseMessagingService() {

    @Inject
    lateinit var tummyGoNotificationManager: TummyGoNotificationManager
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        tummyGoNotificationManager.updateToken(token)
    }

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val intent = Intent(this, MainActivity::class.java)
        val title = message.notification?.title ?: ""
        val messageText = message.notification?.body ?: ""
        val data = message.data
        val type = data["type"] ?: "general"
        if (type == "order") {
            val orderId = data["orderId"]
            intent.putExtra(ORDER_ID, orderId)
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            1,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notificationChannelType = when (type) {
            "order" -> TummyGoNotificationManager.NotificationChannelType.ORDER
            "general" -> TummyGoNotificationManager.NotificationChannelType.PROMOTION
            else -> TummyGoNotificationManager.NotificationChannelType.ACCOUNT
        }

        tummyGoNotificationManager.showNotification(
            title,messageText,13034,pendingIntent,
            notificationChannelType
        )

    }


    companion object {
        const val ORDER_ID = "orderId"
    }


}