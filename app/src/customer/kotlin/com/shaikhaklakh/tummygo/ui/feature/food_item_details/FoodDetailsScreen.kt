package com.shaikhaklakh.tummygo.ui.feature.food_item_details

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.shaikhaklakh.tummygo.R
import com.shaikhaklakh.tummygo.data.model.FoodItem
import com.shaikhaklakh.tummygo.ui.BasicDialog
import com.shaikhaklakh.tummygo.ui.feature.restaurants_detail.RestaurantDetails
import com.shaikhaklakh.tummygo.ui.feature.restaurants_detail.RestaurantDetailsHeader
import com.shaikhaklakh.tummygo.ui.navigation.Cart
import com.shaikhaklakh.tummygo.ui.navigation.FoodDetails
import kotlinx.coroutines.flow.collectLatest


@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SharedTransitionScope.FoodDetailsScreen(
    navController: NavController,
    foodItem: FoodItem,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onItemAddedToCart:()-> Unit,
    viewModel: FoodDetailsViewModel = hiltViewModel()
) {
    val snackbarHostState = remember { androidx.compose.material3.SnackbarHostState() }
    val showsSuccessDialog = remember {
        mutableStateOf(false)
    }
    val showsErrorDialog = remember {
        mutableStateOf(false)
    }
    val count = viewModel.quantity.collectAsStateWithLifecycle()
    val uiState = viewModel.uiState.collectAsStateWithLifecycle()
    val isLoading = remember {
        mutableStateOf(false)
    }

    when (uiState.value) {
        FoodDetailsViewModel.FoodDetailsUiState.Loading -> {
            isLoading.value = true
        }

        else -> {
            isLoading.value = false
        }
    }

    LaunchedEffect(Unit) {
        viewModel.event.collectLatest {
            when (it) {
                is FoodDetailsViewModel.FoodDetailsEvent.addToCart -> {
                    showsSuccessDialog.value = true
                    onItemAddedToCart()
                    snackbarHostState.showSnackbar("Item added to cart")
                }

                is FoodDetailsViewModel.FoodDetailsEvent.showErrorDialog -> {
                    showsErrorDialog.value = true
                    snackbarHostState.showSnackbar(it.message)

                }

                is FoodDetailsViewModel.FoodDetailsEvent.goToCart -> {
                    navController.navigate(Cart)

                }
            }
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {


        RestaurantDetailsHeader(
            imageUrl = foodItem.imageUrl,
            restaurantId = foodItem.id?:"",
            animatedVisibilityScope = animatedVisibilityScope,
            onBackButton = { navController.popBackStack() },
        ) {}

        RestaurantDetails(
            title = foodItem.name,
            description = foodItem.description,
            restaurantId = foodItem.id?:"",
            animatedVisibilityScope = animatedVisibilityScope,
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "₹${foodItem.price}", color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.headlineLarge
            )
            Spacer(modifier = Modifier.weight(1f))
            FoodItemCounter(
                onCounterIncrement = {
                    viewModel.increaseQuantity()
                },
                onCounterDecrement = {
                    viewModel.decreaseQuantity()
                },
                count = count.value
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(onClick = {
            viewModel.addToCart(
                restaurantId = foodItem.restaurantId,
                foodItemId = foodItem.id?:""
            )
        }, enabled = !isLoading.value, modifier = Modifier.padding(8.dp)) {
            Row(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(horizontal = 8.dp)
                    .clip(RoundedCornerShape(32.dp)),
                verticalAlignment = Alignment.CenterVertically
            )
            {

                AnimatedVisibility(visible = !isLoading.value) {
                    Row(verticalAlignment = Alignment.CenterVertically){
                        Image(
                            painter = painterResource(id = R.drawable.cart),
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = "Add to Cart".uppercase(),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                }

                AnimatedVisibility(visible = isLoading.value) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                }

            }
        }


    }



    if (showsSuccessDialog.value) {
        ModalBottomSheet(onDismissRequest = { showsSuccessDialog.value = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "Item added to Cart",
                    style = MaterialTheme.typography.headlineMedium
                )

                Spacer(modifier = Modifier.size(16.dp))
                Button(onClick = {
                    showsSuccessDialog.value = false
                    viewModel.goToCart()
                }, modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()) {
                    Text(text = "Go to Cart")
                }
                Button(onClick = {
                    showsSuccessDialog.value = false
                }, modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()) {
                    Text(text = "Ok")
                }
            }
        }
    }

    if (showsErrorDialog.value){
        ModalBottomSheet(onDismissRequest = {showsSuccessDialog.value = false}) {
            BasicDialog(title = "Error", description = (uiState.value as? FoodDetailsViewModel.FoodDetailsUiState.Error)?.message ?: "Failed to add to cart"){
                showsErrorDialog.value = false
            }
        }
    }

}

@Composable
fun FoodItemCounter(
    onCounterIncrement:() -> Unit,
    onCounterDecrement:() -> Unit,
    count:Int
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Image(
            painter = painterResource(id = R.drawable.add),
            contentDescription = null,
            modifier = Modifier
                .clip(CircleShape)
                .clickable { onCounterIncrement.invoke() })
        Spacer(modifier = Modifier.size(8.dp))
        Text(text = "${count}", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.size(8.dp))
        Image(
            painter = painterResource(id = R.drawable.minus),
            contentDescription = null,
            modifier = Modifier
                .clip(CircleShape)
                .clickable { onCounterDecrement.invoke() })
    }
}











