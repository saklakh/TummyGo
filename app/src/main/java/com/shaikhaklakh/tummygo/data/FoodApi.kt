package com.shaikhaklakh.tummygo.data


import com.google.android.gms.common.api.Status
import com.shaikhaklakh.tummygo.data.model.AddToCartRequest
import com.shaikhaklakh.tummygo.data.model.AddToCartResponse
import com.shaikhaklakh.tummygo.data.model.Address
import com.shaikhaklakh.tummygo.data.model.AddressListResponse
import com.shaikhaklakh.tummygo.data.model.AuthResponse
import com.shaikhaklakh.tummygo.data.model.CartResponse
import com.shaikhaklakh.tummygo.data.model.CategoriesResponse
import com.shaikhaklakh.tummygo.data.model.ConfirmPaymentRequest
import com.shaikhaklakh.tummygo.data.model.ConfirmPaymentResponse
import com.shaikhaklakh.tummygo.data.model.DeliveriesListResponse
import com.shaikhaklakh.tummygo.data.model.FCMRequest
import com.shaikhaklakh.tummygo.data.model.FoodItem
import com.shaikhaklakh.tummygo.data.model.FoodItemListResponse
import com.shaikhaklakh.tummygo.data.model.FoodItemResponse
import com.shaikhaklakh.tummygo.data.model.GenericMsgResponse
import com.shaikhaklakh.tummygo.data.model.ImageUploadResponse
import com.shaikhaklakh.tummygo.data.model.NotificationListResponse
import com.shaikhaklakh.tummygo.data.model.OAuthRequest
import com.shaikhaklakh.tummygo.data.model.Order
import com.shaikhaklakh.tummygo.data.model.OrderListResponse
import com.shaikhaklakh.tummygo.data.model.PaymentIntentRequest
import com.shaikhaklakh.tummygo.data.model.PaymentIntentResponse
import com.shaikhaklakh.tummygo.data.model.Restaurant
import com.shaikhaklakh.tummygo.data.model.RestaurantResponse
import com.shaikhaklakh.tummygo.data.model.ReverseGeoCodeRequest
import com.shaikhaklakh.tummygo.data.model.RiderDeliveryOrderListResponse
import com.shaikhaklakh.tummygo.data.model.SignInRequest
import com.shaikhaklakh.tummygo.data.model.SignUpRequest
import com.shaikhaklakh.tummygo.data.model.UpdateCartItemRequest
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface FoodApi {


    @GET("/categories")
    suspend fun getCategories(): Response<CategoriesResponse>

    @GET("/restaurants")
    suspend fun getRestaurants(
        @Query("lat") lat: Double,
        @Query("lon") lon: Double
    ): Response<RestaurantResponse>

    @POST("/auth/signup")
    suspend fun signUp(@Body request: SignUpRequest): Response<AuthResponse>

    @POST("/auth/login")
    suspend fun signIn(@Body request: SignInRequest): Response<AuthResponse>

    @POST("/auth/oauth")
    suspend fun oAUth(@Body request: OAuthRequest): Response<AuthResponse>

    @GET("/restaurants/{restaurantId}/menu")
    suspend fun getFoodItemForRestaurant(@Path("restaurantId") restaurantId: String): Response<FoodItemResponse>

    // Add this method to your existing FoodApi interface
    @GET("/auth/validate")
    suspend fun validateToken(): Response<GenericMsgResponse>


    @POST("/cart")
    suspend fun addToCart(@Body request: AddToCartRequest): Response<AddToCartResponse>


    @GET("/cart")
    suspend fun getCart(
    ): Response<CartResponse>

    @PATCH("/cart")
    suspend fun updateCart(@Body request: UpdateCartItemRequest): Response<GenericMsgResponse>

    @DELETE("/cart/{cartItemId}")
    suspend fun deleteCartItem(@Path("cartItemId") cartItemId: String): Response<GenericMsgResponse>

    @GET("/addresses")
    suspend fun getUserAddress(): Response<AddressListResponse>

    @POST("/addresses/reverse-geocode")
    suspend fun reverseGeoCode(@Body request: ReverseGeoCodeRequest): Response<Address>

    @POST("/addresses")
    suspend fun storeAddress(@Body address: Address): Response<GenericMsgResponse>

    @POST("/payments/create-intent")
    suspend fun getPaymentIntent(@Body request: PaymentIntentRequest): Response<PaymentIntentResponse>

    @POST("/payments/confirm/{paymentIntentId}")
    suspend fun verifyPurchase(
        @Body request: ConfirmPaymentRequest,
        @Path("paymentIntentId") paymentIntentId: String
    ): Response<ConfirmPaymentResponse>

    @GET("/orders")
    suspend fun getOrders(): Response<OrderListResponse>

    @GET("/orders/{orderId}")
    suspend fun getOrderDetails(@Path("orderId") orderId: String): Response<Order>

    @PUT("/notifications/fcm-token")
    suspend fun updateToken(@Body request: FCMRequest): Response<GenericMsgResponse>


    @POST("/notifications/{id}/read")
    suspend fun readNotification(@Path("id") id: String): Response<GenericMsgResponse>

    @GET("/notifications")
    suspend fun getNotifications(): Response<NotificationListResponse>

    //restaurant endpoints
    @GET("/restaurant-owner/profile")
    suspend fun getRestaurantProfile(): Response<Restaurant>

    @GET("/restaurant-owner/orders")
    suspend fun getRestaurantOrders(@Query("status") status: String): Response<OrderListResponse>

    @PATCH("orders/{orderId}/status")
    suspend fun updateOrderStatus(
        @Path("orderId") orderId: String,
        @Body map: Map<String, String>
    ): Response<GenericMsgResponse>


    @GET("/restaurants/{id}/menu")
    suspend fun getRestaurantMenu(@Path("id") restaurantId: String): Response<FoodItemListResponse>


    @POST("/restaurants/{id}/menu")
    suspend fun addRestaurantMenu(
        @Path("id") restaurantId: String,
        @Body foodItem: FoodItem
    ): Response<GenericMsgResponse>


    @POST("/images/upload")
    @Multipart
    suspend fun uploadImage(@Part image: MultipartBody.Part) : Response<ImageUploadResponse>


    @GET("/rider/deliveries/available")
    suspend fun getAvailableDeliveries() : Response<DeliveriesListResponse>

    @POST("/rider/deliveries/{orderId}/reject")
    suspend fun rejectDelivery(@Path("orderId") orderId: String) : Response<GenericMsgResponse>

    @POST("/rider/deliveries/{orderId}/reject")
    suspend fun acceptDelivery(@Path("orderId") orderId: String) : Response<GenericMsgResponse>

    @GET("/rider/deliveries/active")
    suspend fun getActiveDeliveries() : Response<RiderDeliveryOrderListResponse>




}