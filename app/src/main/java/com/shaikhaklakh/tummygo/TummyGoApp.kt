package com.shaikhaklakh.tummygo

import android.app.Application
import com.shaikhaklakh.tummygo.notification.TummyGoNotificationManager
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class TummyGoApp: Application() {

    @Inject
    lateinit var tummyGoNotificationManager: TummyGoNotificationManager
    override fun onCreate() {
        super.onCreate()
        tummyGoNotificationManager.createChannels()
        tummyGoNotificationManager.getAndStoreToken()

    }

}