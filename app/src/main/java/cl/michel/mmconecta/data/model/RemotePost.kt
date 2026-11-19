package cl.michel.mmconecta.data.model

/** Publicación obtenida desde el endpoint /posts de JSONPlaceholder. */
data class RemotePost(
    val userId: Int,
    val id: Int,
    val title: String,
    val body: String
)
