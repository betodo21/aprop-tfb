package com.aprop.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reservas")
data class Reserva(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val emailProfesional: String,
    val emailUsuario: String,
    val telefonoUsuario: String?,  // <-- Nuevo campo teléfono del usuario
    val rubroNombre: String,
    val fecha: String,
    val hora: String,
    val descripcion: String,
    val atendida: Boolean = false
)
