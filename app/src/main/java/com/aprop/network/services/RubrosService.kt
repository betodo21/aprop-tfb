package com.aprop.network.services

import com.aprop.network.dto.NetRubrosResponse
import retrofit2.Response
import retrofit2.http.GET

interface RubrosService {
    // rubros.php
    @GET("rubros.php")
    suspend fun getRubros(): Response<NetRubrosResponse>
}
