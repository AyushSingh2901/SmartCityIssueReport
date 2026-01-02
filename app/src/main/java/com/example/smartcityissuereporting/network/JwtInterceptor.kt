package com.example.smartcityissuereporting.network

import android.content.Context
import okhttp3.Interceptor
import okhttp3.Response

class JwtInterceptor(
    private val context: Context
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()

        // Read token FRESH from SharedPreferences for every request
        val prefs = context.getSharedPreferences("ADMIN_PREF", Context.MODE_PRIVATE)
        val token = prefs.getString("JWT_TOKEN", null)

        val newRequestBuilder = request.newBuilder()

        // Add header only if we have a token
        if (!token.isNullOrEmpty()) {
            newRequestBuilder.addHeader("Authorization", "Bearer $token")
        }

        return chain.proceed(newRequestBuilder.build())
    }
}
