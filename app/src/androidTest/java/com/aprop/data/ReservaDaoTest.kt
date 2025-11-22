package com.aprop.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ReservaDaoTest {

    private lateinit var db: AppDatabase
    private lateinit var dao: ReservaDao

    @Before
    fun setup() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        )
            .allowMainThreadQueries()   // Solo para tests
            .build()

        dao = db.reservaDao()
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun insertAndRetrieveReservaUsuario() = runBlocking {
        // Creo una reserva de ejemplo con la data class real
        val reserva = Reserva(
            emailProfesional = "pro@aprop.com",
            emailUsuario = "user@test.com",
            telefonoUsuario = "123456789",
            rubroNombre = "Electricista",
            fecha = "2025-12-01",
            hora = "10:00",
            descripcion = "Instalación de luces",
            atendida = false
        )

        // Insertamos en la DB en memoria
        dao.insert(reserva)

        // Recuperamos todas las reservas del usuario
        val lista = dao.obtenerReservasPorUsuario("user@test.com")


        assertEquals(1, lista.size)

        val r = lista[0]

        // Verificamos que los datos son los esperados
        assertEquals("pro@aprop.com", r.emailProfesional)
        assertEquals("user@test.com", r.emailUsuario)
        assertEquals("123456789", r.telefonoUsuario)
        assertEquals("Electricista", r.rubroNombre)
        assertEquals("2025-12-01", r.fecha)
        assertEquals("10:00", r.hora)
        assertEquals("Instalación de luces", r.descripcion)
        assertEquals(false, r.atendida)
    }
}
