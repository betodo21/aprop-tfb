package com.aprop.network.dto

import com.google.gson.annotations.SerializedName

// Coincide con SELECT id, dia, hora desde hasta
data class NetDisponibilidadItem(
    val id: Int?,
    val dia: String?,
    @SerializedName("hora_desde") val horaDesde: String?,
    @SerializedName("hora_hasta") val horaHasta: String?
)

//  lista
data class NetDisponibilidadListResponse(
    val ok: Boolean,
    val disponibilidad: List<NetDisponibilidadItem>?,
    val message: String?
)

//  create
data class NetDisponibilidadCreateRequest(
    val email: String,
    val dia: String,
    @SerializedName("hora_desde") val horaDesde: String,
    @SerializedName("hora_hasta") val horaHasta: String
)

//  update
data class NetDisponibilidadUpdateRequest(
    val email: String,
    val id: Int,
    val dia: String,
    @SerializedName("hora_desde") val horaDesde: String,
    @SerializedName("hora_hasta") val horaHasta: String
)

//  delete
data class NetDisponibilidadDeleteRequest(
    val email: String,
    val id: Int
)

// Respuesta simple
data class NetSimpleResponse(
    val ok: Boolean,
    val message: String?
)
