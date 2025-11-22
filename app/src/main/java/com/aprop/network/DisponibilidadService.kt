package com.aprop.network

import com.aprop.network.dto.NetDisponibilidadCreateRequest
import com.aprop.network.dto.NetDisponibilidadDeleteRequest
import com.aprop.network.dto.NetDisponibilidadListResponse
import com.aprop.network.dto.NetDisponibilidadUpdateRequest
import com.aprop.network.dto.NetSimpleResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface DisponibilidadService {

    // disponibilidad.php
    @GET("disponibilidad.php")
    suspend fun getDisponibilidad(
        @Query("action") action: String = "list",
        @Query("email") email: String
    ): Response<NetDisponibilidadListResponse>

    // disponibilidad.php
    @POST("disponibilidad.php")
    suspend fun createDisponibilidad(
        @Query("action") action: String = "create",
        @Body body: NetDisponibilidadCreateRequest
    ): Response<NetSimpleResponse>

    // POST /disponibilidad.php
    @POST("disponibilidad.php")
    suspend fun updateDisponibilidad(
        @Query("action") action: String = "update",
        @Body body: NetDisponibilidadUpdateRequest
    ): Response<NetSimpleResponse>


    @POST("disponibilidad.php")
    suspend fun deleteDisponibilidad(
        @Query("action") action: String = "delete",
        @Body body: NetDisponibilidadDeleteRequest
    ): Response<NetSimpleResponse>
}
