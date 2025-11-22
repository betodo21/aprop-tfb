package com.aprop.repository

import com.aprop.network.NetworkModule
import com.aprop.network.dto.*

class DisponibilidadRepository {

    private val service = NetworkModule.disponibilidadService


    suspend fun getDisponibilidad(email: String): Result<List<NetDisponibilidadItem>> {
        return try {
            val resp = service.getDisponibilidad(email = email)
            if (resp.isSuccessful) {
                val body = resp.body()
                if (body != null && body.ok) {
                    Result.success(body.disponibilidad ?: emptyList())
                } else {
                    Result.failure(
                        Exception(body?.message ?: "Error en la respuesta del servidor")
                    )
                }
            } else {
                val errorText = resp.errorBody()?.string()
                Result.failure(
                    Exception(
                        "Error HTTP ${resp.code()}" +
                                if (!errorText.isNullOrBlank()) ": $errorText" else ""
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


    suspend fun createDisponibilidad(req: NetDisponibilidadCreateRequest): Result<String> {
        return try {
            val resp = service.createDisponibilidad(body = req)
            if (resp.isSuccessful) {
                val body = resp.body()
                if (body != null && body.ok) {
                    Result.success(body.message ?: "Disponibilidad creada")
                } else {
                    Result.failure(
                        Exception(body?.message ?: "Error al crear disponibilidad")
                    )
                }
            } else {
                val errorText = resp.errorBody()?.string()
                Result.failure(
                    Exception(
                        "Error HTTP ${resp.code()}" +
                                if (!errorText.isNullOrBlank()) ": $errorText" else ""
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // update
    suspend fun updateDisponibilidad(req: NetDisponibilidadUpdateRequest): Result<String> {
        return try {
            val resp = service.updateDisponibilidad(body = req)
            if (resp.isSuccessful) {
                val body = resp.body()
                if (body != null && body.ok) {
                    Result.success(body.message ?: "Disponibilidad actualizada")
                } else {
                    Result.failure(
                        Exception(body?.message ?: "Error al actualizar disponibilidad")
                    )
                }
            } else {
                val errorText = resp.errorBody()?.string()
                Result.failure(
                    Exception(
                        "Error HTTP ${resp.code()}" +
                                if (!errorText.isNullOrBlank()) ": $errorText" else ""
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // DELETE
    suspend fun deleteDisponibilidad(email: String, id: Int): Result<String> {
        return try {
            val req = NetDisponibilidadDeleteRequest(email = email, id = id)
            val resp = service.deleteDisponibilidad(body = req)
            if (resp.isSuccessful) {
                val body = resp.body()
                if (body != null && body.ok) {
                    Result.success(body.message ?: "Disponibilidad eliminada")
                } else {
                    Result.failure(
                        Exception(body?.message ?: "Error al eliminar disponibilidad")
                    )
                }
            } else {
                val errorText = resp.errorBody()?.string()
                Result.failure(
                    Exception(
                        "Error HTTP ${resp.code()}" +
                                if (!errorText.isNullOrBlank()) ": $errorText" else ""
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
