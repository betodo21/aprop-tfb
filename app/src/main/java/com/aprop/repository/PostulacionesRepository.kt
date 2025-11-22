package com.aprop.repository

import com.aprop.core.ApiResult
import com.aprop.core.SimpleLogger
import com.aprop.network.RetrofitInstance
import com.aprop.network.dto.NetPostulacionRequest
import com.aprop.network.dto.NetPostulacionResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PostulacionesRepository {

    suspend fun crearPostulacion(
        email: String,
        rubroId: Int,
        descripcion: String,
        phone: String? = null,
        lat: Double? = null,
        lng: Double? = null
    ): ApiResult<NetPostulacionResponse> = withContext(Dispatchers.IO) {

        return@withContext try {
            val req = NetPostulacionRequest(
                email = email,
                rubro_id = rubroId,
                phone = phone,
                about = descripcion,
                lat = lat,
                lng = lng
            )

            // Llamo al endpoint
            val resp = RetrofitInstance.postulacionesService.createPostulacion(body = req)

            if (resp.isSuccessful) {

                ApiResult.Success(
                    NetPostulacionResponse(
                        ok = true,
                        message = "Postulación registrada y publicado",
                        published = null
                    )
                )
            } else {
                ApiResult.Error(
                    message = "HTTP ${resp.code()}",
                    code = resp.code()
                )
            }
        } catch (t: Throwable) {
            SimpleLogger.e("PostulacionesRepository error", t)
            ApiResult.Error(
                message = t.message ?: "Error desconocido",
                throwable = t
            )
        }
    }
}
