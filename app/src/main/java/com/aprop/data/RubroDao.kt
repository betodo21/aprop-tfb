package com.aprop.data

import androidx.room.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Dao
interface RubroDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertarTodos(rubros: List<Rubro>)

    @Query("SELECT * FROM rubros")
    suspend fun obtenerTodos(): List<Rubro>

    @Query("DELETE FROM rubros")
    suspend fun borrarTodos()

    @Transaction
    suspend fun insertarRubrosIniciales() = withContext(Dispatchers.IO) {
        borrarTodos()
        insertarTodos(
            listOf(
                Rubro(nombre = "Electricista", descripcion = "Instalaciones eléctricas"),
                Rubro(nombre = "Fontanero", descripcion = "Servicios de fontanería"),
                Rubro(nombre = "Albañil", descripcion = "Trabajos de construcción"),
                Rubro(nombre = "Pintor", descripcion = "Pintura de interiores y exteriores"),
                Rubro(nombre = "Carpintero", descripcion = "Trabajos en madera"),
                Rubro(nombre = "Cerrajero", descripcion = "Servicios de cerrajería"),
                Rubro(nombre = "Cristalero", descripcion = "Instalación y reparación de cristales"),
                Rubro(nombre = "Técnico de calderas y calefacción", descripcion = "Mantenimiento y reparación"),
                Rubro(nombre = "Técnico de aire acondicionado", descripcion = "Instalación y mantenimiento"),
                Rubro(nombre = "Empresa de neteja", descripcion = "Servicios de limpieza")
            )
        )
    }
}
