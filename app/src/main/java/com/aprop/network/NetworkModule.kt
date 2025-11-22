package com.aprop.network

import com.aprop.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object NetworkModule {

    val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val disponibilidadService: DisponibilidadService by lazy {
        retrofit.create(DisponibilidadService::class.java)
    }
}
