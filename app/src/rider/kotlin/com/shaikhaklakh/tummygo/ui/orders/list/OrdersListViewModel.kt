package com.shaikhaklakh.tummygo.ui.orders.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shaikhaklakh.tummygo.data.FoodApi
import com.shaikhaklakh.tummygo.data.model.DeliveryOrder
import com.shaikhaklakh.tummygo.data.model.OrderItem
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
class OrdersListViewModel @Inject constructor(val foodApi: FoodApi) : ViewModel(){


    private val _state = MutableStateFlow<OrderListState>(OrderListState.Loading)
    val state = _state.asStateFlow()


    private val _event = MutableSharedFlow<OrderListEvent?>()
    val event get() = _event.asSharedFlow()

    init {
        getOrders()
    }

     fun getOrders() {
        viewModelScope.launch {
            _state.value = OrderListState.Loading
            val response = safeApiCall { foodApi.getActiveDeliveries() }
            when(response)
            {
                is ApiResponse.Success -> {
                    if (response.data.data.isEmpty())
                    {
                        _state.value = OrderListState.Empty
                        return@launch
                    }
                    _state.value = OrderListState.Success(response.data.data)
                }
                is ApiResponse.Error -> {
                    _state.value = OrderListState.Error(response.message)
                }
                else -> {
                    _state.value = OrderListState.Error("Something went wrong")
                }
            }
        }
    }


    sealed class OrderListEvent{
        object NavigateToOrderDetails : OrderListEvent()
    }

    sealed class OrderListState{
        object Loading : OrderListState()
        object Empty : OrderListState()
        data class Success(val orders: List<DeliveryOrder>): OrderListState()
        data class Error(val message: String) : OrderListState()

    }

}