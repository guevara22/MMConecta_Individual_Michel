package cl.michel.mmconecta.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.michel.mmconecta.data.model.RemotePost
import cl.michel.mmconecta.repository.PostsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PostsUiState(
    val posts: List<RemotePost> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
    val loaded: Boolean = false
)

class PostsViewModel(private val repository: PostsRepository) : ViewModel() {
    private val mutableState = MutableStateFlow(PostsUiState())
    val uiState = mutableState.asStateFlow()

    init {
        loadPosts()
    }

    fun loadPosts() {
        if (uiState.value.loading) return
        mutableState.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            try {
                val posts = repository.getPosts().take(MAX_VISIBLE_POSTS)
                mutableState.update { it.copy(posts = posts, loading = false, loaded = true) }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                mutableState.update {
                    it.copy(
                        loading = false,
                        error = "No pudimos cargar las novedades. Revisa tu conexión e inténtalo otra vez."
                    )
                }
            }
        }
    }

    private companion object {
        const val MAX_VISIBLE_POSTS = 20
    }
}
