package com.aprop.network.dto

// ==== AUTH ====
data class NetAuthUser(
    val id: Int? = null,
    val email: String? = null,
    val role: String? = null,
    val name: String? = null
)

data class NetAuthResponse(
    val ok: Boolean? = null,
    val message: String? = null,
    val user: NetAuthUser? = null,
    val token: String? = null
)

data class NetLoginRequest(
    val email: String,
    val password: String
)

data class NetRegisterRequest(
    val email: String,
    val password: String,
    val role: String,
    val name: String? = null,
    val phone: String? = null
)

// ==== RUBROS ====
data class NetRubro(
    val id: Int,
    val name: String
)

data class NetRubrosResponse(
    val ok: Boolean? = null,
    val rubros: List<NetRubro>? = null
)

// ==== PROFESIONALES ====
data class NetProfessional(
    val id: Int,
    val name: String? = null,
    val email: String? = null,
    val phone: String? = null,
    val rubro_id: Int? = null,
    val rating: Double? = null,
    val lat: Double? = null,
    val lng: Double? = null
)

data class NetProfessionalsResponse(
    val ok: Boolean? = null,
    val rubro_id: Int? = null,
    val rubro_name: String? = null,
    val professionals: List<NetProfessional>? = null
)

// ==== POSTULACIONES ====
data class NetPostulacionRequest(
    val email: String,
    val rubro_id: Int,
    val phone: String? = null,
    val about: String? = null,
    val lat: Double? = null,
    val lng: Double? = null
)

data class NetPostulacionPublished(
    val professional_id: Int? = null,
    val rubro_id: Int? = null,
    val user_id: Int? = null
)

data class NetPostulacionResponse(
    val ok: Boolean? = null,
    val message: String? = null,
    val published: NetPostulacionPublished? = null
)

// ==== RESERVAS ====
data class NetReservaRequest(
    val user_email: String,
    val professional_id: Int,
    val fecha_hora: String
)

data class NetReserva(
    val id: Int? = null,
    val user_id: Int? = null,
    val professional_id: Int? = null,
    val fecha_hora: String? = null,
    val status: String? = null,
    val user_email: String? = null,
    val professional_email: String? = null,
    val user_phone: String? = null
)

data class NetReservaResponse(
    val ok: Boolean? = null,
    val message: String? = null,
    val reserva: NetReserva? = null
)

data class NetReservasListResponse(
    val ok: Boolean? = null,
    val reservas: List<NetReserva>? = null
)




data class NetPuntuacionRequest(
    val reserva_id: Int,
    val stars: Int,
    val comment: String? = null
)

data class NetPuntuacionResponse(
    val ok: Boolean? = null,
    val message: String? = null,
    val rating_avg: Double? = null
)

data class NetReservaStatusUpdateRequest(
    val reserva_id: Int,
    val status: String
)

data class NetReservaStatusUpdateResponse(
    val ok: Boolean? = null,
    val message: String? = null
)

