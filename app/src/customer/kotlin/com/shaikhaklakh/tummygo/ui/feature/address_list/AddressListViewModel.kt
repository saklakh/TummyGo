package com.shaikhaklakh.tummygo.ui.feature.address_list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shaikhaklakh.tummygo.data.FoodApi
import com.shaikhaklakh.tummygo.data.model.Address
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
class AddressListViewModel @Inject constructor(val foodApi: FoodApi) : ViewModel() {


    private val _state = MutableStateFlow<AddressState>(AddressState.Loading)
    val state = _state.asStateFlow()

    private val _event = MutableSharedFlow<AddressEvent?>()
    val event = _event.asSharedFlow()

    init {
        getAddress()
    }

    fun getAddress()
    {
        _state.value = AddressState.Loading
        viewModelScope.launch {
            val result = safeApiCall {
                foodApi.getUserAddress()
            }
            when(result)
            {
                is ApiResponse.Success -> {
                    _state.value = AddressState.Success(result.data.addresses)
                }
                is ApiResponse.Error -> {
                    _state.value = AddressState.Error(result.message)
                }
                else -> {
                    _state.value = AddressState.Error("An error occurred")
                }
            }
        }
    }

    fun onAddAddressClicked() {
        viewModelScope.launch {
            _event.emit(AddressEvent.NavigateToAddAddress)
        }
    }

    fun onAddressSelected(address: Address) {
        viewModelScope.launch {
            _event.emit(AddressEvent.NavigateBack(address))
        }
    }


    sealed class AddressState{
        object Loading: AddressState()
        data class Success(val data: List<Address>) : AddressState()
        data class Error(val message: String): AddressState()
    }


    sealed class AddressEvent{
        data class NavigateToEditAddress(val address: Address): AddressEvent()
        object NavigateToAddAddress: AddressEvent()
        data class NavigateBack(val address: Address): AddressEvent()
        data class ShowSnackBar(val message: String): AddressEvent()
    }


}