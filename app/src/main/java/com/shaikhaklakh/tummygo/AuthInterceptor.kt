package com.shaikhaklakh.tummygo

import com.shaikhaklakh.tummygo.data.FoodHubSession
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class AuthInterceptor @Inject constructor(
    private val session: FoodHubSession
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = session.getToken()
        val newRequest = if (!token.isNullOrEmpty()) {
            chain.request().newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        } else {
            chain.request()
        }
        return chain.proceed(newRequest)
    }
}