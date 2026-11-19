package cl.michel.mmconecta.repository

import cl.michel.mmconecta.data.model.RemotePost
import cl.michel.mmconecta.data.remote.PostsApiService
import cl.michel.mmconecta.data.remote.RetrofitInstance

interface PostsRepository {
    suspend fun getPosts(): List<RemotePost>
}

class RemotePostsRepository(
    private val api: PostsApiService = RetrofitInstance.postsApi
) : PostsRepository {
    override suspend fun getPosts(): List<RemotePost> = api.getPosts()
}
