package cl.michel.mmconecta.ui.home

import cl.michel.mmconecta.viewmodel.HomeUiState
import cl.michel.mmconecta.viewmodel.NotificationsUiState
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.material3.windowsizeclass.*

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
fun HomeScreen(state: HomeUiState, onCategorySelected: (String) -> Unit, onContentSelected: (String) -> Unit, onProfileSelected: () -> Unit,
    onFavoriteSelected: (String) -> Unit,
    onFavoritesFilterChanged: (Boolean) -> Unit,
    onRetryFavorites: () -> Unit,
    notificationsState: NotificationsUiState,
    onSendNotification: () -> Unit,
    onApiSelected: () -> Unit = {},
    onWorkshopsSelected: () -> Unit = {}
) {
    Scaffold { padding ->
        BoxWithConstraints(Modifier.fillMaxSize().padding(padding)) {
            val widthClass = WindowSizeClass.calculateFromSize(DpSize(maxWidth, maxHeight)).widthSizeClass
            val columns = when {
                LocalDensity.current.fontScale >= 1.5f -> 1
                widthClass == WindowWidthSizeClass.Expanded -> 3
                widthClass == WindowWidthSizeClass.Medium -> 2
                else -> 1
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text("MMConecta", style = MaterialTheme.typography.headlineLarge)
                    Text("Aprende, crea y conecta", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onProfileSelected) { Text("Mi perfil") }
                        OutlinedButton(onClick = onApiSelected) { Text("Novedades desde API") }
                    }
                    OutlinedButton(onClick = onWorkshopsSelected) { Text("Gestionar talleres") }
                }
                item {
                    Text("Conocimiento para tu negocio", style = MaterialTheme.typography.headlineSmall)
                    Text("Explora contenidos de panadería, pastelería y chocolatería.")
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(state.categories) { category ->
                            FilterChip(
                                selected = category == state.selectedCategory,
                                onClick = { onCategorySelected(category) },
                                label = { Text(category) }
                            )
                        }
                    }
                }
                item {
                    FilterChip(selected = state.onlyFavorites,
                        onClick = { onFavoritesFilterChanged(!state.onlyFavorites) },
                        label = { Text("Mis favoritos") })
                    if (state.favoritesBusy) LinearProgressIndicator(Modifier.fillMaxWidth())
                    AnimatedContent(
                        targetState = buildCatalogStatus(state),
                        transitionSpec = {
                            (fadeIn(tween(180)) + expandVertically(tween(180))) togetherWith
                                (fadeOut(tween(100)) + shrinkVertically(tween(100)))
                        },
                        label = "Estado del catálogo"
                    ) { status ->
                        if (status != null) {
                            Text(
                                status.text,
                                color = if (status.isError) MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                            )
                        }
                    }
                    if (!state.favoritesLoaded && !state.favoritesBusy) {
                        TextButton(onClick = onRetryFavorites) { Text("Reintentar carga") }
                    }
                }
                items(state.contents.chunked(columns), key = { row -> row.joinToString { it.id } }) { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        row.forEach { content ->
                            Card(onClick = { onContentSelected(content.id) }, modifier = Modifier.weight(1f)) {
                                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(content.category, color = MaterialTheme.colorScheme.primary,
                                        style = MaterialTheme.typography.labelLarge)
                                    Text(content.title, style = MaterialTheme.typography.titleLarge)
                                    Text(content.description, style = MaterialTheme.typography.bodyLarge)
                                    val isFavorite = content.id in state.favoriteIds
                                    val favoriteColor by animateColorAsState(
                                        targetValue = if (isFavorite) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.outline,
                                        label = "favorite-color"
                                    )
                                    OutlinedButton(
                                        enabled = state.favoritesLoaded && !state.favoritesBusy,
                                        onClick = { onFavoriteSelected(content.id) },
                                        border = BorderStroke(1.dp, favoriteColor)
                                    ) {
                                        AnimatedContent(
                                            targetState = isFavorite,
                                            transitionSpec = {
                                                fadeIn(tween(160)) togetherWith fadeOut(tween(90))
                                            },
                                            label = "Acción de favorito"
                                        ) { favorite ->
                                            Text(
                                                if (favorite) "Quitar de favoritos" else "Guardar en favoritos",
                                                color = favoriteColor
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
                item {
                    HorizontalDivider()
                    Text("Notificaciones", style = MaterialTheme.typography.titleMedium)
                    Text("Recibe un aviso de prueba cuando haya contenido nuevo.")
                    OutlinedButton(enabled = !notificationsState.busy, onClick = onSendNotification) {
                        Text("Probar notificación de contenido nuevo")
                    }
                    if (notificationsState.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
                    AnimatedVisibility(
                        visible = notificationsState.message != null,
                        enter = fadeIn(tween(180)) + expandVertically(tween(180)),
                        exit = fadeOut(tween(100)) + shrinkVertically(tween(100))
                    ) {
                        notificationsState.message?.let {
                            Text(
                                it,
                                color = if (notificationsState.isError) MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                            )
                        }
                    }
                }
                item {
                    Text("Prototipo académico individual\nContenidos de demostración",
                        style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

private data class CatalogStatus(val text: String, val isError: Boolean = false)

private fun buildCatalogStatus(state: HomeUiState): CatalogStatus? = when {
    state.error != null -> CatalogStatus(state.error, isError = true)
    state.contents.isEmpty() && state.favoritesLoaded && state.onlyFavorites ->
        CatalogStatus("No tienes favoritos en esta categoría. Puedes agregarlos desde el catálogo.")
    state.contents.isEmpty() && state.favoritesLoaded -> CatalogStatus("No hay contenidos en esta categoría.")
    else -> null
}
