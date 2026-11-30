package com.example.belmonte_app.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.belmonte_app.viewmodel.ListaUi

/**
 * Lista con los 4 estados que pide el diseño: skeleton (primera carga), contenido con
 * pull-to-refresh, vacío ilustrado y error con reintento.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> ListaRefrescable(
    estado: ListaUi<T>,
    onRefresh: () -> Unit,
    vacioIcono: ImageVector,
    vacioTitulo: String,
    vacioSubtitulo: String,
    modifier: Modifier = Modifier,
    cabecera: LazyListScope.() -> Unit = {},
    contenido: LazyListScope.(List<T>) -> Unit
) {
    val primeraCarga = !estado.cargado && estado.error == null
    PullToRefreshBox(
        isRefreshing = estado.cargando && estado.cargado,
        onRefresh = onRefresh,
        modifier = modifier
    ) {
        if (estado.cargado && estado.error != null && estado.items.isEmpty()) {
            ErrorState(estado.error, onRefresh)
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                cabecera()
                if (primeraCarga) {
                    item { SkeletonList() }
                } else {
                    if (estado.error != null) item { ErrorBanner(estado.error) }
                    if (estado.items.isEmpty()) {
                        item { EmptyState(vacioIcono, vacioTitulo, vacioSubtitulo) }
                    } else {
                        contenido(estado.items)
                    }
                }
            }
        }
    }
}
