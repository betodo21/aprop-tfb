package com.aprop.network.services

import com.aprop.network.dto.NetPostulacionRequest
import com.aprop.network.dto.NetPostulacionResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface PostulacionesService {

    @POST("postulaciones.php?action=create")
    suspend fun createPostulacion(
        @Body body: NetPostulacionRequest
    ): Response<NetPostulacionResponse>
}
