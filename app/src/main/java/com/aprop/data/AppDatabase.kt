package com.aprop.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        User::class,
        Rubro::class,
        Postulacion::class,
        Reserva::class,
        Disponibilidad::class,
        Puntuacion::class  // nueva entidad
    ],
    version = 5  // Aumentamos versión para reflejar cambio estaba en 3
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun rubroDao(): RubroDao
    abstract fun postulacionDao(): PostulacionDao
    abstract fun reservaDao(): ReservaDao
    abstract fun disponibilidadDao(): DisponibilidadDao
    abstract fun puntuacionDao(): PuntuacionDao  // ✅ Nuevo DAO

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database"
                )
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                getDatabase(context).rubroDao().insertarRubrosIniciales()
                            }
                        }
                    })
                    .fallbackToDestructiveMigration() // Borro y recreo la DB si cambia versión
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
