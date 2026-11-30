package com.example.belmonte_app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.belmonte_app.data.dao.NotificacionDao
import com.example.belmonte_app.data.dao.UsuarioDao
import com.example.belmonte_app.data.dao.ViajeDao
import com.example.belmonte_app.model.NotificacionEntity
import com.example.belmonte_app.model.RolUsuario
import com.example.belmonte_app.model.UsuarioEntity
import com.example.belmonte_app.model.ViajeEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [UsuarioEntity::class, ViajeEntity::class, NotificacionEntity::class],
    version = 3,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun usuarioDao(): UsuarioDao
    abstract fun viajeDao(): ViajeDao
    abstract fun notificacionDao(): NotificacionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "belmonte_db"
                )
                .fallbackToDestructiveMigration()
                .addCallback(DatabaseCallback())
                .build()
                INSTANCE = instance

                // Precargar las cuentas iniciales sin recursión
                CoroutineScope(Dispatchers.IO).launch {
                    precargarCuentas(instance.usuarioDao())
                }

                instance
            }
        }

        private class DatabaseCallback : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        precargarCuentas(database.usuarioDao())
                    }
                }
            }
        }

        private suspend fun precargarCuentas(dao: UsuarioDao) {
            // Asegurar que el Administrador existe
            val adminExistente = dao.buscarPorCorreo("admin@belmonte.com")
            if (adminExistente == null) {
                dao.insertarUsuario(
                    UsuarioEntity(
                        nombre = "Administrador",
                        correo = "admin@belmonte.com",
                        contrasena = "admin123",
                        rol = RolUsuario.ADMINISTRADOR
                    )
                )
            }

            // Eliminar cualquier conductor antiguo / no oficial de la BD
            dao.eliminarConductores()

            // Reinsertar estrictamente los 5 conductores oficiales
            val conductoresOficiales = listOf(
                UsuarioEntity(
                    nombre = "Sebastián Olivares",
                    correo = "sebastianolivares@belmonte.com",
                    contrasena = "seb123",
                    rol = RolUsuario.CONDUCTOR
                ),
                UsuarioEntity(
                    nombre = "Verónica Espinosa",
                    correo = "veronicaespinosa@belmonte.com",
                    contrasena = "ver123",
                    rol = RolUsuario.CONDUCTOR
                ),
                UsuarioEntity(
                    nombre = "Alexis Parra",
                    correo = "alexisparra@belmonte.com",
                    contrasena = "ale123",
                    rol = RolUsuario.CONDUCTOR
                ),
                UsuarioEntity(
                    nombre = "Tomás Olivares",
                    correo = "tomasolivares@belmonte.com",
                    contrasena = "tom123",
                    rol = RolUsuario.CONDUCTOR
                ),
                UsuarioEntity(
                    nombre = "Daniela León",
                    correo = "danielaleon@belmonte.com",
                    contrasena = "Dan123",
                    rol = RolUsuario.CONDUCTOR
                )
            )

            for (c in conductoresOficiales) {
                dao.insertarUsuario(c)
            }
        }
    }
}
