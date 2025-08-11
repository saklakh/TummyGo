package com.shaikhaklakh.tummygo.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shaikhaklakh.tummygo.data.FoodApi
import com.shaikhaklakh.tummygo.data.model.Deliveries
import com.shaikhaklakh.tummygo.data.model.DeliveriesListResponse
import com.shaikhaklakh.tummygo.data.model.GenericMsgResponse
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
class DeliveriesViewModel @Inject constructor(val foodApi: FoodApi) : ViewModel() {

    private val _deliveriesState = MutableStateFlow<DeliveryState>(DeliveryState.Loading)
    val deliveryState = _deliveriesState.asStateFlow()

    private val _deliveriesEvent = MutableSharedFlow<DeliveryEvent>()
    val deliveriesEvent = _deliveriesEvent.asSharedFlow()

    val deliveries = MutableStateFlow<DeliveriesListResponse?>(null)


    init {
        getDeliveries()
    }

    fun deliveryAccepted(delivery: Deliveries)
    {
        viewModelScope.launch {
            _deliveriesState.value = DeliveryState.Loading
            try {
                val response = safeApiCall { foodApi.acceptDelivery(delivery.orderId) }
                processDeliveryStateUpdate(response)
            } catch (e: Exception) {
                _deliveriesState.value = DeliveryState.Success(deliveries.value?.data!!)
            }
        }
    }


    fun deliveryRejected(delivery: Deliveries)
    {
        viewModelScope.launch {
            viewModelScope.launch {
                _deliveriesState.value = DeliveryState.Loading
                try {
                    val response = safeApiCall { foodApi.rejectDelivery(delivery.orderId) }
                    processDeliveryStateUpdate(response)
                } catch (e: Exception) {
                    _deliveriesState.value = DeliveryState.Success(deliveries.value?.data!!)
                }
            }
        }
    }

    private suspend fun processDeliveryStateUpdate(response: ApiResponse<GenericMsgResponse>)
    {
        when (response) {
            is ApiResponse.Success -> {
                _deliveriesState.value =
                    DeliveryState.Success(deliveries.value?.data!!)
                getDeliveries()
            }

            is ApiResponse.Error -> {
                _deliveriesState.value =
                    DeliveryState.Success(deliveries.value?.data!!)
                _deliveriesEvent.emit(DeliveryEvent.ShowError(response.message))
            }

            else -> {
                _deliveriesState.value =
                    DeliveryState.Success(deliveries.value?.data!!)
                _deliveriesEvent.emit(DeliveryEvent.ShowError("An error occurred"))
            }
        }

    }


    fun getDeliveries()
    {
        viewModelScope.launch {
            try {
                _deliveriesState.value = DeliveryState.Loading
                val response = safeApiCall { foodApi.getAvailableDeliveries() }
                when(response)
                {
                    is ApiResponse.Success -> {
                       _deliveriesState.value = DeliveryState.Success(response.data.data)
                       deliveries.value = response.data
                    }
                    is ApiResponse.Error -> {
                        _deliveriesState.value = DeliveryState.Error(response.message)
                    }
                    else -> {
                        _deliveriesState.value = DeliveryState.Error("An error occurred")
                    }
                }
            }
            catch (e: Exception)
            {
                _deliveriesState.value = DeliveryState.Error("An error occurred")
            }
        }
    }



    sealed class DeliveryState{
        object Loading : DeliveryState()
        data class Success(val deliveries: List<Deliveries>): DeliveryState()
        data class Error(val message: String): DeliveryState()
    }


    sealed class DeliveryEvent{
        object NavigateToOrderDetails : DeliveryEvent()
        data class ShowError(val message: String) : DeliveryEvent()
    }



}