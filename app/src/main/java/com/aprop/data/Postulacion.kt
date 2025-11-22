package com.aprop.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "postulaciones")
data class Postulacion(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val emailProfesional: String,
    val rubroNombre: String,
    val descripcion: String,
    val latitud: Double? = null,
    val longitud: Double? = null
)
