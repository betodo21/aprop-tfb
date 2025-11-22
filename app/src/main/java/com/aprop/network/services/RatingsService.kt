package com.aprop.network.services

import com.aprop.network.dto.NetPuntuacionRequest
import com.aprop.network.dto.NetPuntuacionResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query

interface RatingsService {


    @POST("puntuaciones.php")
    suspend fun createRating(
        @Query("action") action: String = "create",
        @Body body: NetPuntuacionRequest
    ): Response<NetPuntuacionResponse>
}
