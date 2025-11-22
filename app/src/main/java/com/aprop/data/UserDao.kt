package com.aprop.data

import androidx.room.*

@Dao
interface UserDao {
    @Insert
    suspend fun insert(user: User)

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): User?

    @Query("SELECT * FROM users WHERE role = 'professional'")
    suspend fun getAllProfessionals(): List<User>

    @Update
    suspend fun update(user: User)


    @Query("UPDATE users SET fotoPerfilUri = :uri WHERE email = :email")
    suspend fun actualizarFotoPerfil(email: String, uri: String)
}
