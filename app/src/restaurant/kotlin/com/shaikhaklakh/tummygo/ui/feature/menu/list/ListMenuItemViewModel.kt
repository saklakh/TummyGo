package com.shaikhaklakh.tummygo.ui.feature.menu.list


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shaikhaklakh.tummygo.data.FoodApi
import com.shaikhaklakh.tummygo.data.FoodHubSession
import com.shaikhaklakh.tummygo.data.model.FoodItem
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
class ListMenuItemViewModel @Inject constructor(val foodApi: FoodApi,
    val session: FoodHubSession) : ViewModel() {

    private val _listMenuItemState = MutableStateFlow<ListMenuItemState>(ListMenuItemState.Loading)
    val listMenuItemState = _listMenuItemState.asStateFlow()

    private val _menuItemEvent = MutableSharedFlow<MenuItemEvent>()
    val menuItemEvent = _menuItemEvent.asSharedFlow()

    init {
        getListItem()
    }

    private fun getListItem()
    {
        viewModelScope.launch {
            val restaurantId = session.getRestaurantId() ?: ""
            val response = safeApiCall { foodApi.getRestaurantMenu(restaurantId) }
            when(response)
            {
                is ApiResponse.Success -> {
                    val foodItems = response.data.foodItems
                    if (foodItems != null) {
                        _listMenuItemState.value = ListMenuItemState.Success(foodItems)
                    } else {
                        _listMenuItemState.value = ListMenuItemState.Success(emptyList())
                        // Or show error: _listMenuItemState.value = ListMenuItemState.Error("No menu items found")
                    }
                    //_listMenuItemState.value = ListMenuItemState.Success(response.data.foodItem)
                }
                is ApiResponse.Error -> {
                   _listMenuItemState.value = ListMenuItemState.Error(response.message)
                }
                is ApiResponse.Exception -> {
                    _listMenuItemState.value = ListMenuItemState.Error("An error occurred")
                }
            }
        }
    }



    fun retry()
    {
        getListItem()
    }

    fun onAddItemClick()
    {
        viewModelScope.launch {
            _menuItemEvent.emit(MenuItemEvent.AddNewMenuItem)
        }
    }

    sealed class MenuItemEvent{
        object AddNewMenuItem : MenuItemEvent()
    }

    sealed class ListMenuItemState{
        object Loading: ListMenuItemState()
        data class Success(val data: List<FoodItem>): ListMenuItemState()
        data class Error(val message: String): ListMenuItemState()
    }


}