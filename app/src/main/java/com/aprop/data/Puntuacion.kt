package com.aprop.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "puntuaciones")
data class Puntuacion(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val emailUsuario: String,
    val emailProfesional: String,
    val estrellas: Int,  // Valor de 1 a 5
    val comentario: String? = null  // Opcional
)
