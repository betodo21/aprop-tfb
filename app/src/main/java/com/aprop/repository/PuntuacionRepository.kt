package com.aprop.repository

import com.aprop.core.ApiResult
import com.aprop.core.SimpleLogger
import com.aprop.network.RetrofitInstance
import com.aprop.network.dto.NetPuntuacionRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PuntuacionRepository {

    private val service = RetrofitInstance.ratingsService

    /**
     * Envía una puntuación al servidor para una reserva dada.
     *
     * @return ApiResult con el rating promedio del profesional (Double?) si todo va bien.
     */
    suspend fun enviarPuntuacion(
        reservaId: Int,
        stars: Int,
        comment: String?
    ): ApiResult<Double?> = withContext(Dispatchers.IO) {
        try {
            val req = NetPuntuacionRequest(
                reserva_id = reservaId,
                stars = stars,
                comment = comment
            )

            val resp = service.createRating(body = req)

            if (resp.isSuccessful) {
                val body = resp.body()
                if (body != null && body.ok == true) {
                    val avg = body.rating_avg
                    SimpleLogger.d("Puntuación enviada. Promedio actual: $avg")
                    ApiResult.Success(avg)
                } else {
                    val msg = body?.message ?: "Error al enviar la puntuación"
                    SimpleLogger.e("Error lógico en puntuación: $msg")
                    ApiResult.Error(msg)
                }
            } else {
                val code = resp.code()
                val errorText = resp.errorBody()?.string()
                val msg = buildString {
                    append("Error HTTP $code")
                    if (!errorText.isNullOrBlank()) {
                        append(": ")
                        append(errorText)
                    }
                }
                SimpleLogger.e("Respuesta HTTP no exitosa al enviar puntuación: $msg")
                ApiResult.Error(msg, code)
            }
        } catch (t: Throwable) {
            SimpleLogger.e("Error enviando puntuación", t)
            ApiResult.Error(
                t.message ?: "Error de red al enviar la puntuación",
                throwable = t
            )
        }
    }
}
