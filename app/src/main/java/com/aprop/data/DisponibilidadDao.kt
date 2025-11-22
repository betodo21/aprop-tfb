package com.aprop.data

import androidx.room.*

@Dao
interface DisponibilidadDao {

    @Insert
    suspend fun insertar(disponibilidad: Disponibilidad)

    @Query("SELECT * FROM disponibilidades WHERE emailProfesional = :email")
    suspend fun obtenerPorEmailProfesional(email: String): List<Disponibilidad>  //

    @Delete
    suspend fun eliminar(disponibilidad: Disponibilidad)
}
