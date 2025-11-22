package com.aprop.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GeoUtilsTest {

    @Test
    fun samePoint_distanceIsZero() {
        val d = calcularDistanciaKm(
            42.5, 1.5,
            42.5, 1.5
        )
        assertEquals(
            "La distancia entre el mismo punto debe ser 0",
            0.0,
            d,
            0.0001
        )
    }

    @Test
    fun distance_betweenAndorraAndBarcelona_isReasonable() {
        // Andorra la Vella
        val lat1 = 42.5078
        val lon1 = 1.5211

        // Barcelona
        val lat2 = 41.3874
        val lon2 = 2.1686

        val d = calcularDistanciaKm(lat1, lon1, lat2, lon2)


        assertTrue(
            "La distancia Andorra-Barcelona debería estar entre 120 y 150 km, fue $d",
            d in 120.0..150.0
        )
    }

    @Test
    fun filterProfesionalesByDistance_returnsOnlyNearOnes() {
        val profesionales = listOf(
            Profesional(
                email = "cerca@aprop.com",
                nombre = "Profesional Cerca",
                latitud = 42.5078,   // Andorra la Vella
                longitud = 1.5211,
                descripcion = "Cerca del usuario"
            ),
            Profesional(
                email = "lejos@aprop.com",
                nombre = "Profesional Lejos",
                latitud = 40.4168,   // Madrid
                longitud = -3.7038,
                descripcion = "Lejos del usuario"
            )
        )

        val resultado = filtrarProfesionalesPorDistancia(
            profesionales = profesionales,
            latitudUsuario = 42.5078,
            longitudUsuario = 1.5211,
            maxDistanciaKm = 200.0
        )

        assertEquals(
            "Sólo debería quedar el profesional cercano",
            1,
            resultado.size
        )
        assertEquals("Profesional Cerca", resultado[0].nombre)
    }
}
