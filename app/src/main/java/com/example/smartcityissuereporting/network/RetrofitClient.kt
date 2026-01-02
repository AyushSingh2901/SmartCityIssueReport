package com.example.smartcityissuereporting.network

import android.content.Context
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private const val BASE_URL = "http://10.0.2.2:9090"   // Emulator → localhost:9090

    lateinit var api: ApiService
        private set

    private var initialized = false

    fun init(context: Context) {
        if (initialized) return   // avoid recreating

        val client = OkHttpClient.Builder()
            .addInterceptor(JwtInterceptor(context.applicationContext))
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        api = retrofit.create(ApiService::class.java)
        initialized = true
    }
}
