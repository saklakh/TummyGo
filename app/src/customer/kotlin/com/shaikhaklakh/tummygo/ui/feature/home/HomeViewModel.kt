package com.shaikhaklakh.tummygo.ui.feature.home



import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shaikhaklakh.tummygo.data.FoodApi
import com.shaikhaklakh.tummygo.data.model.Category
import com.shaikhaklakh.tummygo.data.model.FoodItem
import com.shaikhaklakh.tummygo.data.model.Restaurant
import com.shaikhaklakh.tummygo.data.remote.ApiResponse
import com.shaikhaklakh.tummygo.data.remote.safeApiCall
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(private val foodApi: FoodApi): ViewModel() {

    private val _uiState = MutableStateFlow<HomeScreenState>(HomeScreenState.Loading)
    val uiState: StateFlow<HomeScreenState> = _uiState.asStateFlow()

    private val _navigationEvent = MutableSharedFlow<HomeScreenNavigationEvents?>()
    val navigationEvent = _navigationEvent.asSharedFlow()

    // Search related states
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    private val _searchResults = MutableStateFlow<SearchResults>(SearchResults())
    val searchResults: StateFlow<SearchResults> = _searchResults.asStateFlow()

    // Original data (unfiltered)
    private var allCategories = emptyList<Category>()
    private var allRestaurants = emptyList<Restaurant>()
    private var allFoodItems = mutableMapOf<String, List<FoodItem>>() // restaurantId -> foodItems

    // Filtered data for display
    var categories = emptyList<Category>()
        private set
    var restaurants = emptyList<Restaurant>()
        private set

    init {
        viewModelScope.launch {
            // Load initial data
            allCategories = getCategories()
            allRestaurants = getPopularRestaurants()

            // Load food items for each restaurant
            loadAllFoodItems()

            // Initialize display data
            categories = allCategories
            restaurants = allRestaurants

            if (allCategories.isNotEmpty() && allRestaurants.isNotEmpty()) {
                _uiState.value = HomeScreenState.Success
            } else {
                _uiState.value = HomeScreenState.Empty
            }
        }

        // Setup debounced search
        viewModelScope.launch {
            searchQuery
                .debounce(300) // Wait 300ms after user stops typing
                .distinctUntilChanged()
                .collect { query ->
                    if (query.isBlank()) {
                        clearSearch()
                    } else {
                        performLocalSearch(query)
                    }
                }
        }
    }

    private suspend fun getCategories(): List<Category> {
        var list = emptyList<Category>()
        val response = safeApiCall {
            foodApi.getCategories()
        }
        when(response) {
            is ApiResponse.Success -> {
                list = response.data.data
                Log.d("fetched", "getCategories: ${list.size}")
            }
            else -> {
                Log.d("fetched", "unknown error occurred")
            }
        }
        return list
    }

    private suspend fun getPopularRestaurants(): List<Restaurant> {
        var list = emptyList<Restaurant>()
        val response = safeApiCall {
            foodApi.getRestaurants(40.7128, -74.0060)
        }
        when(response) {
            is ApiResponse.Success -> {
                list = response.data.data
                Log.d("fetched", "getRestaurants: ${list.size}")
            }
            else -> {
                Log.d("fetched", "unknown error occurred")
            }
        }
        return list
    }

    private suspend fun loadAllFoodItems() {
        allRestaurants.forEach { restaurant ->
            try {
                val response = safeApiCall {
                    foodApi.getFoodItemForRestaurant(restaurant.id)
                }
                when(response) {
                    is ApiResponse.Success -> {
                        allFoodItems[restaurant.id] = response.data.foodItems
                        Log.d("fetched", "Food items for ${restaurant.name}: ${response.data.foodItems.size}")
                    }
                    else -> {
                        Log.d("fetched", "Error fetching food items for restaurant: ${restaurant.name}")
                        allFoodItems[restaurant.id] = emptyList()
                    }
                }
            } catch (e: Exception) {
                Log.e("fetched", "Exception fetching food items for ${restaurant.name}: ${e.message}")
                allFoodItems[restaurant.id] = emptyList()
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun clearSearch() {
        _searchQuery.value = ""
        _isSearching.value = false
        categories = allCategories
        restaurants = allRestaurants
        _searchResults.value = SearchResults()
    }

    private fun performLocalSearch(query: String) {
        _isSearching.value = true

        val lowercaseQuery = query.lowercase().trim()

        // Search restaurants by name and address
        val matchingRestaurants = allRestaurants.filter { restaurant ->
            restaurant.name.lowercase().contains(lowercaseQuery) ||
                    restaurant.address.lowercase().contains(lowercaseQuery)
        }

        // Search food items across all restaurants
        val matchingFoodItems = mutableListOf<FoodItem>()
        val restaurantsWithMatchingFood = mutableSetOf<Restaurant>()

        allFoodItems.forEach { (restaurantId, foodItems) ->
            val restaurantFoodMatches = foodItems.filter { foodItem ->
                foodItem.name.lowercase().contains(lowercaseQuery) ||
                        foodItem.description.lowercase().contains(lowercaseQuery)
            }

            if (restaurantFoodMatches.isNotEmpty()) {
                matchingFoodItems.addAll(restaurantFoodMatches)
                // Find the restaurant for these food items
                allRestaurants.find { it.id == restaurantId }?.let { restaurant ->
                    restaurantsWithMatchingFood.add(restaurant)
                }
            }
        }

        val searchResults = SearchResults(
            restaurants = matchingRestaurants,
            foodItems = matchingFoodItems,
            restaurantsWithMatchingFood = restaurantsWithMatchingFood.toList()
        )

        _searchResults.value = searchResults

        // Update display data - combine direct restaurant matches with restaurants that have matching food
        val allMatchingRestaurants = (matchingRestaurants + restaurantsWithMatchingFood).distinctBy { it.id }
        restaurants = allMatchingRestaurants
        categories = if (allMatchingRestaurants.isNotEmpty()) allCategories else emptyList()

        Log.d("search", "Local Search Results:")
        Log.d("search", "- Direct restaurant matches: ${matchingRestaurants.size}")
        Log.d("search", "- Food item matches: ${matchingFoodItems.size}")
        Log.d("search", "- Restaurants with matching food: ${restaurantsWithMatchingFood.size}")
        Log.d("search", "- Total restaurants shown: ${allMatchingRestaurants.size}")
    }

    fun onRestaurantSelected(restaurant: Restaurant) {
        viewModelScope.launch {
            _navigationEvent.emit(
                HomeScreenNavigationEvents.NavigateToDetail(
                    restaurant.name,
                    restaurant.imageUrl,
                    restaurant.id
                )
            )
        }
    }

    fun onFoodItemSelected(foodItem: FoodItem) {
        viewModelScope.launch {
            // Find the restaurant for this food item
            val restaurant = allRestaurants.find { it.id == foodItem.restaurantId }
            if (restaurant != null) {
                // Navigate to restaurant details (where food item can be found)
                _navigationEvent.emit(
                    HomeScreenNavigationEvents.NavigateToDetail(
                        restaurant.name,
                        restaurant.imageUrl,
                        restaurant.id
                    )
                )
            }
        }
    }

    fun onCategorySelected(category: Category) {
        // Filter restaurants by category
        val filteredRestaurants = allRestaurants.filter { it.categoryId == category.id }
        restaurants = filteredRestaurants

        // Clear search when category is selected
        if (_searchQuery.value.isNotEmpty()) {
            clearSearch()
        }
    }

    // Get food items for a specific restaurant (useful for other screens)
    fun getFoodItemsForRestaurant(restaurantId: String): List<FoodItem> {
        return allFoodItems[restaurantId] ?: emptyList()
    }

    sealed class HomeScreenState {
        object Loading : HomeScreenState()
        object Empty : HomeScreenState()
        object Success : HomeScreenState()
    }

    sealed class HomeScreenNavigationEvents {
        data class NavigateToDetail(val name: String, val imageUrl: String, val id: String) : HomeScreenNavigationEvents()
        data class NavigateToFoodDetail(val id: String, val name: String, val imageUrl: String) : HomeScreenNavigationEvents()
    }

    data class SearchResults(
        val restaurants: List<Restaurant> = emptyList(),
        val foodItems: List<FoodItem> = emptyList(),
        val restaurantsWithMatchingFood: List<Restaurant> = emptyList()
    ) {
        val isEmpty: Boolean
            get() = restaurants.isEmpty() && foodItems.isEmpty() && restaurantsWithMatchingFood.isEmpty()

        val totalResults: Int
            get() = restaurants.size + foodItems.size + restaurantsWithMatchingFood.size
    }


    /*
    private val _uiState = MutableStateFlow<HomeScreenState>(HomeScreenState.Loading)
    val uiState: StateFlow<HomeScreenState> = _uiState.asStateFlow()

    private val _navigationEvent = MutableSharedFlow<HomeScreenNavigationEvents?>()
    val navigationEvent = _navigationEvent.asSharedFlow()

    var categories = emptyList<Category>()
    var restaurants = emptyList<Restaurant>()




    init {
        viewModelScope.launch {
           categories = getCategories()
           restaurants = getPopularRestaurants()

            if (categories.isNotEmpty() && restaurants.isNotEmpty())
            {
                _uiState.value = HomeScreenState.Success
            }
            else{
                _uiState.value = HomeScreenState.Empty
            }


        }

    }



    private suspend fun getCategories() : List<Category>{

        var list = emptyList<Category>()
            val response = safeApiCall {
                foodApi.getCategories()
            }
            when(response){
                is ApiResponse.Success -> {
                    list = response.data.data
                    Log.d("fetched", "getCategories: ${list.size}")

                }
                else -> {
                    Log.d("fetched", "unknown error occured")
                }
            }
        return list
    }

    private suspend fun getPopularRestaurants(): List<Restaurant>{
        var list= emptyList<Restaurant>()
        val response = safeApiCall {
            foodApi.getRestaurants(40.7128, -74.0060)
        }
        when(response){
            is ApiResponse.Success -> {
                list = response.data.data

                Log.d("fetched", "getRestaurants: ${list.size}")

            }
            else -> {
                Log.d("fetched", "unknown error occured")
            }
        }
        return list
    }

    fun onRestaurantSelected(it: Restaurant) {
        viewModelScope.launch {
            _navigationEvent.emit(
                HomeScreenNavigationEvents.NavigateToDetail(
                    it.name,
                    it.imageUrl,
                    it.id
                )
            )
        }
    }


    sealed class HomeScreenState{
        object Loading : HomeScreenState()
        object Empty : HomeScreenState()
        object Success : HomeScreenState()
    }


    sealed class HomeScreenNavigationEvents{
        data class NavigateToDetail(val name: String,val imageUrl: String,val id: String) : HomeScreenNavigationEvents()
    }

     */


}