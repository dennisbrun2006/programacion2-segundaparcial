package com.uninorte.clienteapp

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // ⚠️ tu URL de webhook.site con / al final
    private const val BASE_URL = "https://webhook.site/3362f0c3-80a2-4d79-8dea-18bd52cbc9e0/"

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(logging)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // para fotos
    val api: ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }

    // para zip (realmente es el mismo, pero lo dejo así por claridad)
    val apiSubidaZip: ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }
}
