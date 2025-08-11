package com.shaikhaklakh.tummygo.ui.feature.food_item_details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shaikhaklakh.tummygo.data.FoodApi
import com.shaikhaklakh.tummygo.data.model.AddToCartRequest
import com.shaikhaklakh.tummygo.data.remote.ApiResponse
import com.shaikhaklakh.tummygo.data.remote.safeApiCall
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FoodDetailsViewModel @Inject constructor(val foodApi: FoodApi): ViewModel() {

    private val _uiState = MutableStateFlow<FoodDetailsUiState>(FoodDetailsUiState.Nothing)
    val uiState = _uiState.asStateFlow()

    private val _event = MutableSharedFlow<FoodDetailsEvent>()
    val event = _event.asSharedFlow()

    private val _quantity = MutableStateFlow<Int>(0)
    val quantity = _quantity.asStateFlow()

    fun addToCart(restaurantId: String,foodItemId: String)
    {
        viewModelScope.launch {
            _uiState.value = FoodDetailsUiState.Loading
            val response = safeApiCall {
                foodApi.addToCart(
                    AddToCartRequest(
                        restaurantId= restaurantId,
                        menuItemId = foodItemId,
                        quantity = quantity.value
                    )
                )

            }
            when(response){
                is ApiResponse.Success -> {
                    _uiState.value = FoodDetailsUiState.Nothing
                    _event.emit(FoodDetailsEvent.addToCart)
                }
                is ApiResponse.Error -> {
                    _uiState.value = FoodDetailsUiState.Error(response.message)
                    _event.emit(FoodDetailsEvent.showErrorDialog(response.message))
                }
                else -> {
                    _uiState.value = FoodDetailsUiState.Error("Unknown Error")
                    _event.emit(FoodDetailsEvent.showErrorDialog("Unknown Error"))
                }
            }
        }
    }

    fun increaseQuantity()
    {
        if (quantity.value == 5)
        {
            return
        }
        _quantity.value += 1
    }

    fun decreaseQuantity()
    {
        if (quantity.value == 1)
        {
            return
        }
        _quantity.value -= 1
    }

    fun goToCart() {
        viewModelScope.launch {
            _event.emit(FoodDetailsEvent.goToCart)
        }
    }


    sealed class FoodDetailsUiState{
        object Nothing: FoodDetailsUiState()
        object Loading: FoodDetailsUiState()
        object Success: FoodDetailsUiState()
        data class Error(val message: String): FoodDetailsUiState()
    }

    sealed class FoodDetailsEvent{
        data class showErrorDialog(val message: String): FoodDetailsEvent()
        object addToCart : FoodDetailsEvent()
        object goToCart: FoodDetailsEvent()
    }

}