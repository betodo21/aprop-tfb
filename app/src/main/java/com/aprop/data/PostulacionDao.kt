package com.aprop.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface PostulacionDao {

    @Insert
    suspend fun insertar(postulacion: Postulacion)

    @Query("SELECT * FROM postulaciones WHERE emailProfesional = :email")
    suspend fun obtenerPorEmail(email: String): List<Postulacion>

    @Query("SELECT * FROM postulaciones WHERE rubroNombre = :rubroNombre")
    suspend fun obtenerPorRubro(rubroNombre: String): List<Postulacion>

    @Query("DELETE FROM postulaciones WHERE id = :id")
    suspend fun eliminarPorId(id: Int)

    @Query("UPDATE postulaciones SET descripcion = :nuevaDescripcion WHERE id = :id")
    suspend fun actualizarDescripcion(id: Int, nuevaDescripcion: String)
}
