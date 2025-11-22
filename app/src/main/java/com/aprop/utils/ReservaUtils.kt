package com.aprop.utils

object ReservaUtils {

    /**
     * Convierte el status que viene del backend
     * ('pending', 'accepted', 'rejected') al texto
     * que mostramos en la app.
     */
    fun formatEstado(status: String?): String = when (status) {
        "accepted" -> "Aceptada"
        "rejected" -> "Rechazada"
        "pending"  -> "Pendiente"
        else       -> "Desconocido"
    }
}
