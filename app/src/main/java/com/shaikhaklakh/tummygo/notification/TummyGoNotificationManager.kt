package com.shaikhaklakh.tummygo.notification

import android.Manifest
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import androidx.annotation.RequiresPermission
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.shaikhaklakh.tummygo.R
import com.shaikhaklakh.tummygo.data.FoodApi
import com.shaikhaklakh.tummygo.data.model.FCMRequest
import com.shaikhaklakh.tummygo.data.remote.safeApiCall
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TummyGoNotificationManager @Inject constructor(
    private val foodApi: FoodApi,
    @ApplicationContext val context: Context
) {
    private val notificationManager = NotificationManagerCompat.from(context)
    private val job = CoroutineScope(Dispatchers.IO + SupervisorJob())


    enum class NotificationChannelType(
        val id: String,
        val channelName: String,
        val channelDesc: String,
        val importance: Int
    ) {
        ORDER("1", "Order", "Order", NotificationManager.IMPORTANCE_HIGH),
        PROMOTION("2", "Promotion", "Promotion", NotificationManager.IMPORTANCE_DEFAULT),
        ACCOUNT("3", "Account", "Account", NotificationManager.IMPORTANCE_LOW)
    }

    fun createChannels() {
        NotificationChannelType.entries.forEach {
            val channel = NotificationChannelCompat.Builder(it.id, it.importance)
                .setDescription(it.channelDesc)
                .setName(it.channelName)
                .build()


            notificationManager.createNotificationChannel(channel)
        }
    }


    fun getAndStoreToken()
    {
        FirebaseMessaging.getInstance().token.addOnCompleteListener {
            if (it.isSuccessful)
            {
                updateToken(it.result)
            }
        }
    }

    fun updateToken(token: String)
    {
        job.launch {
            val res = safeApiCall { foodApi.updateToken(FCMRequest(token)) }
        }
    }



    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    fun showNotification(
        title: String,
        message: String,
        notificationId:Int,
        intent: PendingIntent,
        notificationChannelType: NotificationChannelType
    ){
        val notification = NotificationCompat.Builder(context,notificationChannelType.id)
            .setContentTitle(title)
            .setContentText(message)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentIntent(intent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(notificationId,notification)
    }







}