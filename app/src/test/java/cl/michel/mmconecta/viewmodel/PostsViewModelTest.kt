package cl.michel.mmconecta.viewmodel

import cl.michel.mmconecta.data.model.RemotePost
import cl.michel.mmconecta.repository.PostsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PostsViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `carga hasta veinte publicaciones y actualiza el estado`() {
        val sourcePosts = (1..25).map { number ->
            RemotePost(
                userId = 1,
                id = number,
                title = "Título $number",
                body = "Descripción $number"
            )
        }
        val repository = FakePostsRepository(posts = sourcePosts)

        val viewModel = PostsViewModel(repository)

        assertEquals(sourcePosts.take(20), viewModel.uiState.value.posts)
        assertTrue(viewModel.uiState.value.loaded)
        assertFalse(viewModel.uiState.value.loading)
        assertNull(viewModel.uiState.value.error)
    }

    @Test
    fun `muestra error y permite volver a cargar las publicaciones`() {
        val repository = FakePostsRepository(shouldFail = true)
        val viewModel = PostsViewModel(repository)

        assertTrue(viewModel.uiState.value.posts.isEmpty())
        assertFalse(viewModel.uiState.value.loading)
        assertFalse(viewModel.uiState.value.loaded)
        assertTrue(viewModel.uiState.value.error != null)

        repository.shouldFail = false
        repository.posts = listOf(RemotePost(1, 1, "Novedad", "Contenido recuperado"))
        viewModel.loadPosts()

        assertEquals(1, viewModel.uiState.value.posts.size)
        assertTrue(viewModel.uiState.value.loaded)
        assertFalse(viewModel.uiState.value.loading)
        assertNull(viewModel.uiState.value.error)
    }
}

private class FakePostsRepository(
    var posts: List<RemotePost> = emptyList(),
    var shouldFail: Boolean = false
) : PostsRepository {
    override suspend fun getPosts(): List<RemotePost> {
        if (shouldFail) error("Sin conexión")
        return posts
    }
}
