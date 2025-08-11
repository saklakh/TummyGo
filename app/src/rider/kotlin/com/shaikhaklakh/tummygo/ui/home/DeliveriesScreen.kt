package com.shaikhaklakh.tummygo.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.shaikhaklakh.tummygo.ui.features.notifications.ErrorScreen
import com.shaikhaklakh.tummygo.ui.features.notifications.LoadingScreen
import com.shaikhaklakh.tummygo.utils.StringUtils

@Composable
fun DeliveriesScreen(
    navController: NavController,
    deliveriesViewModel: DeliveriesViewModel = hiltViewModel()
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
    )
    {
        Text(
            text = "Deliveries",
            color = Color.Black,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )

        val uiState = deliveriesViewModel.deliveryState.collectAsStateWithLifecycle()

        when (val state = uiState.value) {
            is DeliveriesViewModel.DeliveryState.Loading -> {
                LoadingScreen()
            }

            is DeliveriesViewModel.DeliveryState.Success -> {
                LazyColumn {
                    items(state.deliveries) { delivery ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp)
                                .shadow(4.dp, shape = RoundedCornerShape(8.dp))
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White)
                                .padding(8.dp)
                        ) {
                            Text(
                                text = delivery.customerAddress,
                                color = Color.Black,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(
                                text = delivery.restaurantAddress,
                                color = Color.Black,
                                style = MaterialTheme.typography.bodyMedium
                            )

                            Text(
                                text = delivery.orderId,
                                color = Color.Gray,
                                style = MaterialTheme.typography.bodyMedium
                            )

                            Text(
                                text = "${delivery.estimatedDistance} Km",
                                color = Color.Gray,
                                style = MaterialTheme.typography.bodyMedium
                            )


                            Text(
                                text = StringUtils.formatCurrency(delivery.estimatedEarning),
                                color = Color.Green,
                                style = MaterialTheme.typography.bodyMedium
                            )


                            Row {
                                Button(onClick = { deliveriesViewModel.deliveryAccepted(delivery) }) {
                                    Text(text = "Accept")
                                }

                                Button(onClick = { deliveriesViewModel.deliveryRejected(delivery) }) {
                                    Text(text = "Decline")
                                }

                            }


                        }

                    }
                }
            }

            is DeliveriesViewModel.DeliveryState.Error -> {
                ErrorScreen(message = state.message) {
                    deliveriesViewModel.getDeliveries()
                }
            }
        }


    }


}