package com.shaikhaklakh.tummygo.ui.feature.order_details

import android.R
import android.view.View
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shaikhaklakh.tummygo.data.FoodApi
import com.shaikhaklakh.tummygo.data.model.Order
import com.shaikhaklakh.tummygo.data.remote.ApiResponse
import com.shaikhaklakh.tummygo.data.remote.safeApiCall
import com.shaikhaklakh.tummygo.utils.OrdersUtils

import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class OrderDetailsViewModel @Inject constructor(val foodApi: FoodApi): ViewModel() {

    val listOfStatus = OrdersUtils.OrderStatus.entries.map { it.name }

    private val _uiState = MutableStateFlow<OrderDetailUiState>(OrderDetailUiState.Loading)
    val uiState = _uiState.asStateFlow()

    private val _event = MutableSharedFlow<OrderDetailEvent>()
    val event = _event.asSharedFlow()

    var order:Order? = null

    fun getOrderDetails(orderId: String)
    {
        viewModelScope.launch {
            _uiState.value = OrderDetailUiState.Loading
            val result = safeApiCall { foodApi.getOrderDetails(orderId) }
            when(result)
            {
                is ApiResponse.Success -> {
                    _uiState.value = OrderDetailUiState.Success(result.data)
                    order = result.data
                }
                is ApiResponse.Error -> {
                    _uiState.value = OrderDetailUiState.Error
                }
                else -> {
                    _uiState.value = OrderDetailUiState.Error
                }
            }
        }
    }

    fun updateOrderStatus(orderId: String,status: String)
    {
        viewModelScope.launch {
            val result = safeApiCall { foodApi.updateOrderStatus(orderId,mapOf("status" to status)) }
            when(result)
            {
                is ApiResponse.Success -> {
                    _event.emit(OrderDetailEvent.ShowPopup("Order status updated"))
                    getOrderDetails(orderId)
                }
                is ApiResponse.Error -> {
                    _uiState.value = OrderDetailUiState.Error
                }
                else -> {
                    _uiState.value = OrderDetailUiState.Error
                }
            }
        }
    }


    sealed class OrderDetailUiState{
        object Loading: OrderDetailUiState()
        data class Success(val order: Order) : OrderDetailUiState()
        object Error : OrderDetailUiState()
    }



    sealed class OrderDetailEvent{
        object NavigateToBack : OrderDetailEvent()
        data class ShowPopup(val msg: String) : OrderDetailEvent()
    }

}