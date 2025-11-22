package com.aprop.network.services

import com.aprop.network.dto.NetProfessionalsResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface ProfessionalsService {


    @GET("professionals.php")
    suspend fun getProfessionalsByRubro(
        @Query("rubro_id") rubroId: Int
    ): Response<NetProfessionalsResponse>
}
