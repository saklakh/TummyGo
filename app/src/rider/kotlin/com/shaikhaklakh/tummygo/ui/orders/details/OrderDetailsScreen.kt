package com.shaikhaklakh.tummygo.ui.orders.details

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.shaikhaklakh.tummygo.ui.features.notifications.ErrorScreen
import com.shaikhaklakh.tummygo.ui.features.notifications.LoadingScreen
import com.shaikhaklakh.tummygo.utils.OrdersUtils
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OrderDetailsScreen(orderId: String, navController: NavController,
                       viewModel: OrderDetailsViewModel = hiltViewModel()
)
{

    LaunchedEffect(key1 = orderId) {
        viewModel.getOrderDetails(orderId)
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Text(text = "Order Details")
        LaunchedEffect(key1 = true) {
            viewModel.event.collectLatest {
                when (it) {
                    is OrderDetailsViewModel.OrderDetailEvent.NavigateToBack -> {
                        navController.popBackStack()
                    }

                    is OrderDetailsViewModel.OrderDetailEvent.ShowPopup -> {
                        Toast.makeText(navController.context, it.msg, Toast.LENGTH_SHORT).show()
                    }

                    else -> {

                    }
                }
            }
        }

        val uiState = viewModel.uiState.collectAsStateWithLifecycle()
        when (uiState.value) {
            is OrderDetailsViewModel.OrderDetailUiState.Loading -> {
                LoadingScreen()
            }

            is OrderDetailsViewModel.OrderDetailUiState.Error -> {
                ErrorScreen(message = "Something went wrong") {
                    viewModel.getOrderDetails(orderId)
                }
            }

            is OrderDetailsViewModel.OrderDetailUiState.Success -> {
                val order =
                    (uiState.value as OrderDetailsViewModel.OrderDetailUiState.Success).order
                Text(text = order.id)
                Spacer(modifier = Modifier.padding(8.dp))
                order.items.forEach {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(8.dp)
                            .background(Color.White)
                            .padding(16.dp)
                    ) {
                        Text(text = it.menuItemName ?: "")
                        Text(text = it.quantity.toString())
                    }
                }

                FlowRow(modifier = Modifier.fillMaxWidth()) {
                    viewModel.listOfStatus.forEach {
                        Button(
                            onClick = { viewModel.updateOrderStatus(orderId, it) },
                            enabled = order.status != it
                        ) {
                            Text(text = it)
                        }
                    }
                }
            }


        }
    }

}