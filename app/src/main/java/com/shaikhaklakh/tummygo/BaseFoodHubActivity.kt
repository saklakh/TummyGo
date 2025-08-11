package com.shaikhaklakh.tummygo

import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import com.shaikhaklakh.tummygo.notification.TummyGoMessagingService
import dagger.hilt.android.AndroidEntryPoint
import kotlin.getValue

@AndroidEntryPoint
abstract class BaseFoodHubActivity : ComponentActivity(){

    val viewModel by viewModels<HomeViewModel>()

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        processIntent(intent, viewModel)
    }

    protected fun processIntent(intent: Intent, viewModel: HomeViewModel) {
        if (intent.hasExtra(TummyGoMessagingService.ORDER_ID)) {
            val orderID = intent.getStringExtra(TummyGoMessagingService.ORDER_ID)
            viewModel.navigateToOrderDetail(orderID!!)
            intent.removeExtra(TummyGoMessagingService.ORDER_ID)
        }
    }
}