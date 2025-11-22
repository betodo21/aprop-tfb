package com.aprop.network.services

import com.aprop.network.dto.NetReservaRequest
import com.aprop.network.dto.NetReservaResponse
import com.aprop.network.dto.NetReservasListResponse
import com.aprop.network.dto.NetReservaStatusUpdateRequest
import com.aprop.network.dto.NetReservaStatusUpdateResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ReservationsService {

    // Crear reserva
    @POST("reservas.php")
    suspend fun createReserva(
        @Query("action") action: String = "create",
        @Body body: NetReservaRequest
    ): Response<NetReservaResponse>

    // Listar reservas de un profesional
    @GET("reservas.php")
    suspend fun listForProfessional(
        @Query("action") action: String = "list_for_professional",
        @Query("email") email: String
    ): Response<NetReservasListResponse>

    // Listar reservas de un usuario
    @GET("reservas.php")
    suspend fun listForUser(
        @Query("action") action: String = "list_for_user",
        @Query("email") email: String
    ): Response<NetReservasListResponse>

    // Cambiar estado de una reserva
    @POST("reservas.php")
    suspend fun updateStatus(
        @Query("action") action: String = "update_status",
        @Body body: NetReservaStatusUpdateRequest
    ): Response<NetReservaStatusUpdateResponse>
}
