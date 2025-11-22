package com.aprop.utils

import kotlin.math.*

data class Profesional(
    val email: String,
    val nombre: String,
    val latitud: Double,
    val longitud: Double,
    val descripcion: String
)

/**
 * Calcula la distancia en kilómetros entre dos puntos GPS usando la fórmula Haversine.
fun calcularDistanciaKm(
    lat1: Double, lon1: Double,
    lat2: Double, lon2: Double
): Double {
    val R = 6371.0 // Radio de la Tierra en km
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(lat1)) *
            cos(Math.toRadians(lat2)) *
            sin(dLon / 2).pow(2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return R * c
}

/**
 * Filtra la lista de profesionales por distancia máxima desde la ubicación actual.
 */
fun filtrarProfesionalesPorDistancia(
    profesionales: List<Profesional>,
    latitudUsuario: Double,
    longitudUsuario: Double,
    maxDistanciaKm: Double
): List<Profesional> {
    return profesionales.filter { profesional ->
        val distancia = calcularDistanciaKm(
            latitudUsuario,
            longitudUsuario,
            profesional.latitud,
            profesional.longitud
        )
        distancia <= maxDistanciaKm
    }
}
