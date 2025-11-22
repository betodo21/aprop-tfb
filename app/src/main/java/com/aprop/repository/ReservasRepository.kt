package com.aprop.repository

import com.aprop.core.ApiResult
import com.aprop.core.SimpleLogger
import com.aprop.network.RetrofitInstance
import com.aprop.network.dto.NetReserva
import com.aprop.network.dto.NetReservaRequest
import com.aprop.network.dto.NetReservaResponse
import com.aprop.network.dto.NetReservaStatusUpdateRequest
import com.aprop.network.dto.NetReservaStatusUpdateResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ReservasRepository {

    // Crear reserva
    suspend fun crearReserva(
        userEmail: String,
        professionalId: Int,
        fechaHora: String
    ): ApiResult<NetReservaResponse> = withContext(Dispatchers.IO) {

        return@withContext try {
            val req = NetReservaRequest(
                user_email = userEmail,
                professional_id = professionalId,
                fecha_hora = fechaHora
            )

            val resp = RetrofitInstance.reservationsService.createReserva(body = req)

            if (resp.isSuccessful) {
                ApiResult.Success(
                    NetReservaResponse(
                        ok = true,
                        message = "Reserva registrada en el servidor",
                        reserva = null
                    )
                )
            } else {
                ApiResult.Error(
                    message = "HTTP ${resp.code()}",
                    code = resp.code()
                )
            }
        } catch (t: Throwable) {
            SimpleLogger.e("ReservasRepository crearReserva error", t)
            ApiResult.Error(
                message = t.message ?: "Error desconocido",
                throwable = t
            )
        }
    }

    // Reservas del profesional
    suspend fun obtenerReservasProfesional(
        emailProfesional: String
    ): ApiResult<List<NetReserva>> = withContext(Dispatchers.IO) {

        return@withContext try {
            val resp = RetrofitInstance
                .reservationsService
                .listForProfessional(email = emailProfesional)

            if (resp.isSuccessful) {
                val body = resp.body()
                val lista = body?.reservas ?: emptyList()
                ApiResult.Success(lista)
            } else {
                ApiResult.Error(
                    message = "HTTP ${resp.code()}",
                    code = resp.code()
                )
            }
        } catch (t: Throwable) {
            SimpleLogger.e("ReservasRepository obtenerReservasProfesional error", t)
            ApiResult.Error(
                message = t.message ?: "Error desconocido",
                throwable = t
            )
        }
    }

    // Reservas de usuario
    suspend fun obtenerReservasUsuario(
        emailUsuario: String
    ): ApiResult<List<NetReserva>> = withContext(Dispatchers.IO) {

        return@withContext try {
            val resp = RetrofitInstance
                .reservationsService
                .listForUser(email = emailUsuario)

            if (resp.isSuccessful) {
                val body = resp.body()
                val lista = body?.reservas ?: emptyList()
                ApiResult.Success(lista)
            } else {
                ApiResult.Error(
                    message = "HTTP ${resp.code()}",
                    code = resp.code()
                )
            }
        } catch (t: Throwable) {
            SimpleLogger.e("ReservasRepository obtenerReservasUsuario error", t)
            ApiResult.Error(
                message = t.message ?: "Error desconocido",
                throwable = t
            )
        }
    }

    // Cambiar estado de una reserva
    suspend fun cambiarEstadoReserva(
        reservaId: Int,
        nuevoEstado: String
    ): ApiResult<NetReservaStatusUpdateResponse> = withContext(Dispatchers.IO) {

        return@withContext try {
            val req = NetReservaStatusUpdateRequest(
                reserva_id = reservaId,
                status = nuevoEstado
            )

            val resp = RetrofitInstance
                .reservationsService
                .updateStatus(body = req)

            if (resp.isSuccessful) {
                ApiResult.Success(resp.body() ?: NetReservaStatusUpdateResponse(ok = true))
            } else {
                ApiResult.Error(
                    message = "HTTP ${resp.code()}",
                    code = resp.code()
                )
            }
        } catch (t: Throwable) {
            SimpleLogger.e("ReservasRepository cambiarEstadoReserva error", t)
            ApiResult.Error(
                message = t.message ?: "Error desconocido",
                throwable = t
            )
        }
    }
}
