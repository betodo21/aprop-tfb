package com.aprop.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey val email: String,
    val name: String,
    val password: String,
    val role: String,
    val phone: String? = null,
    val latitud: Double? = null,
    val longitud: Double? = null,
    val fotoPerfilUri: String? = null
)
