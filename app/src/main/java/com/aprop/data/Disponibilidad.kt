package com.aprop.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "disponibilidades")
data class Disponibilidad(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val emailProfesional: String,
    val diaSemana: String,
    val horaInicio: String,
    val horaFin: String
)
