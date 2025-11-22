package com.aprop.network

import com.aprop.BuildConfig
import com.aprop.network.services.AuthService
import com.aprop.network.services.RubrosService
import com.aprop.network.services.ProfessionalsService
import com.aprop.network.services.ReservationsService
import com.aprop.network.services.RatingsService
import com.aprop.network.services.PostulacionesService
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitInstance {

    private val logging = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor.Level.BODY
        } else {
            HttpLoggingInterceptor.Level.NONE
        }
    }

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val authService: AuthService by lazy { retrofit.create(AuthService::class.java) }
    val rubrosService: RubrosService by lazy { retrofit.create(RubrosService::class.java) }
    val professionalsService: ProfessionalsService by lazy { retrofit.create(ProfessionalsService::class.java) }
    val reservationsService: ReservationsService by lazy { retrofit.create(ReservationsService::class.java) }
    val ratingsService: RatingsService by lazy { retrofit.create(RatingsService::class.java) }
    val postulacionesService: PostulacionesService by lazy { retrofit.create(PostulacionesService::class.java) }
}
