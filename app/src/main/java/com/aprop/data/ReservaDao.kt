package com.aprop.data

import androidx.room.*

@Dao
interface ReservaDao {

    @Insert
    suspend fun insert(reserva: Reserva)

    @Query("SELECT * FROM reservas WHERE emailProfesional = :email")
    suspend fun obtenerReservasPorProfesional(email: String): List<Reserva>

    @Query("SELECT * FROM reservas WHERE emailUsuario = :email")
    suspend fun obtenerReservasPorUsuario(email: String): List<Reserva>

    @Query("UPDATE reservas SET atendida = :atendida WHERE id = :reservaId")
    suspend fun actualizarEstado(reservaId: Int, atendida: Boolean)

    @Update
    suspend fun actualizar(reserva: Reserva)  // Usado para actualizar con .copy()

    @Query("DELETE FROM reservas WHERE id = :reservaId")
    suspend fun eliminarPorId(reservaId: Int)  // Usado para eliminar desde Gestión
}
