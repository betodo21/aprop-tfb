package com.aprop.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "rubros")
data class Rubro(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val descripcion: String
) {
    companion object {
        fun obtenerRubrosPredeterminados(): List<Rubro> {
            return listOf(
                Rubro(nombre = "Electricista", descripcion = "Instalaciones eléctricas y mantenimiento."),
                Rubro(nombre = "Fontanero", descripcion = "Reparación y mantenimiento de cañerías."),
                Rubro(nombre = "Albañil", descripcion = "Obras y reformas de albañilería."),
                Rubro(nombre = "Pintor", descripcion = "Pintura de interiores y exteriores."),
                Rubro(nombre = "Carpintero", descripcion = "Trabajos con madera y mobiliario."),
                Rubro(nombre = "Cerrajero", descripcion = "Apertura de puertas y cerraduras."),
                Rubro(nombre = "Cristalero", descripcion = "Colocación y reparación de vidrios."),
                Rubro(nombre = "Técnico de calderas y calefacción", descripcion = "Instalación y revisión de sistemas de calefacción."),
                Rubro(nombre = "Técnico de aire acondicionado", descripcion = "Mantenimiento y reparación de climatización."),
                Rubro(nombre = "Empresa de neteja", descripcion = "Servicios de limpieza general y especializada.")
            )
        }
    }
}
