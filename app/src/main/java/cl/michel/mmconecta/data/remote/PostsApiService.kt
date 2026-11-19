package cl.michel.mmconecta.data.remote

import cl.michel.mmconecta.data.model.RemotePost
import retrofit2.http.GET

interface PostsApiService {
    @GET("posts")
    suspend fun getPosts(): List<RemotePost>
}
