package com.aprop.data

import androidx.room.*

@Dao
interface PuntuacionDao {

    @Insert
    suspend fun insertar(puntuacion: Puntuacion)

    @Update
    suspend fun actualizar(puntuacion: Puntuacion)

    @Query("SELECT * FROM puntuaciones WHERE emailUsuario = :emailUsuario AND emailProfesional = :emailProfesional LIMIT 1")
    suspend fun obtenerDeUsuarioAProfesional(emailUsuario: String, emailProfesional: String): Puntuacion?

    @Query("SELECT AVG(estrellas) FROM puntuaciones WHERE emailProfesional = :emailProfesional")
    suspend fun obtenerPromedioPorProfesional(emailProfesional: String): Float?

    @Query("SELECT * FROM puntuaciones WHERE emailProfesional = :emailProfesional")
    suspend fun obtenerTodasPorProfesional(emailProfesional: String): List<Puntuacion>
}
