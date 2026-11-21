package cl.michel.mmconecta.repository

import cl.michel.mmconecta.data.model.RemotePost
import cl.michel.mmconecta.data.remote.PostsApiService
import java.io.IOException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test

class PostsRepositoryTest {
    @Test
    fun `entrega las publicaciones obtenidas desde el servicio`() = runTest {
        val expectedPosts = listOf(
            RemotePost(1, 1, "Panadería", "Nueva publicación"),
            RemotePost(2, 2, "Pastelería", "Otra publicación")
        )
        val repository = RemotePostsRepository(FakePostsApiService(posts = expectedPosts))

        assertEquals(expectedPosts, repository.getPosts())
    }

    @Test
    fun `propaga un error recibido desde el servicio`() = runTest {
        val repository = RemotePostsRepository(
            FakePostsApiService(error = IOException("Servicio no disponible"))
        )

        try {
            repository.getPosts()
            fail("Se esperaba un error del servicio")
        } catch (error: IOException) {
            assertEquals("Servicio no disponible", error.message)
        }
    }
}

private class FakePostsApiService(
    private val posts: List<RemotePost> = emptyList(),
    private val error: IOException? = null
) : PostsApiService {
    override suspend fun getPosts(): List<RemotePost> {
        error?.let { throw it }
        return posts
    }
}
