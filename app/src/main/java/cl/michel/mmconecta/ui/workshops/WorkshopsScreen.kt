package cl.michel.mmconecta.ui.workshops

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import cl.michel.mmconecta.data.model.Workshop
import cl.michel.mmconecta.viewmodel.WorkshopsUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkshopsScreen(
    state: WorkshopsUiState,
    onTitleChanged: (String) -> Unit,
    onCategoryChanged: (String) -> Unit,
    onDescriptionChanged: (String) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    onClear: () -> Unit,
    onSelect: (Workshop) -> Unit,
    onRetry: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(topBar = {
        TopAppBar(
            title = { Text("Talleres del negocio") },
            navigationIcon = { TextButton(onClick = onBack) { Text("Volver") } }
        )
    }) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("CRUD con microservicio propio", style = MaterialTheme.typography.headlineSmall)
                Text("Los talleres se crean, editan y eliminan desde Spring Boot y H2.")
            }
            item {
                OutlinedTextField(
                    value = state.title,
                    onValueChange = onTitleChanged,
                    label = { Text("Título") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.saving
                )
            }
            item {
                OutlinedTextField(
                    value = state.category,
                    onValueChange = onCategoryChanged,
                    label = { Text("Categoría") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.saving
                )
            }
            item {
                OutlinedTextField(
                    value = state.description,
                    onValueChange = onDescriptionChanged,
                    label = { Text("Descripción") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.saving
                )
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onSave, enabled = !state.saving, modifier = Modifier.fillMaxWidth()) {
                        Text(if (state.selectedId == null) "Crear taller" else "Guardar cambios")
                    }
                    if (state.selectedId != null) {
                        OutlinedButton(onClick = onDelete, enabled = !state.saving, modifier = Modifier.fillMaxWidth()) {
                            Text("Eliminar taller")
                        }
                        TextButton(onClick = onClear, enabled = !state.saving) { Text("Cancelar edición") }
                    }
                }
            }
            if (state.loading || state.saving) {
                item { CircularProgressIndicator() }
            }
            state.message?.let { message ->
                item {
                    Text(
                        message,
                        color = if (state.isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                    )
                    if (state.isError && !state.saving) {
                        TextButton(onClick = onRetry) { Text("Reintentar conexión") }
                    }
                }
            }
            item { Text("Talleres disponibles", style = MaterialTheme.typography.titleLarge) }
            items(state.workshops, key = { it.id ?: it.title }) { workshop ->
                Card(onClick = { onSelect(workshop) }, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(workshop.category, color = MaterialTheme.colorScheme.primary)
                        Text(workshop.title, style = MaterialTheme.typography.titleMedium)
                        Text(workshop.description)
                    }
                }
            }
        }
    }
}
