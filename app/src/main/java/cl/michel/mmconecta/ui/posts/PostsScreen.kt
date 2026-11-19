package cl.michel.mmconecta.ui.posts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import cl.michel.mmconecta.data.model.RemotePost
import cl.michel.mmconecta.viewmodel.PostsUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostsScreen(state: PostsUiState, onRetry: () -> Unit, onBack: () -> Unit) {
    Scaffold(topBar = {
        TopAppBar(
            title = { Text("Novedades desde API") },
            navigationIcon = { TextButton(onClick = onBack) { Text("Volver") } }
        )
    }) { padding ->
        when {
            state.loading -> LoadingPosts(Modifier.padding(padding))
            state.error != null -> PostsError(state.error, onRetry, Modifier.padding(padding))
            else -> PostsList(state.posts, Modifier.padding(padding))
        }
    }
}

@Composable
private fun LoadingPosts(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            CircularProgressIndicator()
            Text("Consultando publicaciones…")
        }
    }
}

@Composable
private fun PostsError(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                message,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
            OutlinedButton(onClick = onRetry) { Text("Reintentar") }
        }
    }
}

@Composable
private fun PostsList(posts: List<RemotePost>, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Publicaciones de demostración", style = MaterialTheme.typography.headlineSmall)
            Text("Datos consultados desde JSONPlaceholder mediante Retrofit.")
        }
        items(posts, key = { it.id }) { post ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Publicación #${post.id}", color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelLarge)
                    Text(post.title, style = MaterialTheme.typography.titleLarge)
                    Text(post.body, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
        item {
            Text(
                "JSONPlaceholder entrega datos de prueba; no corresponden a contenido oficial de Master Martini.",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
