package com.example.belmonte_app

import android.content.Context
import android.content.ContextWrapper
import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.example.belmonte_app.data.local.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.junit.rules.TestWatcher
import org.junit.runner.Description

@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    val dispatcher: TestDispatcher = UnconfinedTestDispatcher()
) : TestWatcher() {
    override fun starting(description: Description) {
        Dispatchers.setMain(dispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}

private class JvmStubContext : ContextWrapper(null) {
    override fun getApplicationContext(): Context = this
}

/** Construye una base Room SQLite real en memoria sobre JVM usando BundledSQLiteDriver (sqlite-bundled-jvm). */
fun crearRoomInMemoryJvm(): AppDatabase =
    Room.inMemoryDatabaseBuilder(JvmStubContext(), AppDatabase::class.java)
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .allowMainThreadQueries()
        .build()

/** Espera en tiempo real (máx. 5 s) a que un StateFlow alcance la condición tras llamadas HTTP reales a MockWebServer. */
suspend fun <T> StateFlow<T>.awaitUntil(predicate: (T) -> Boolean): T =
    withContext(Dispatchers.Default) {
        withTimeout(5_000) {
            first(predicate)
        }
    }

/** Espera una condición general en hilos de fondo (ej. limpieza asíncrona en Room tras 401). */
suspend fun awaitCondition(predicate: suspend () -> Boolean) {
    withContext(Dispatchers.Default) {
        withTimeout(5_000) {
            while (!predicate()) {
                delay(15)
            }
        }
    }
}
