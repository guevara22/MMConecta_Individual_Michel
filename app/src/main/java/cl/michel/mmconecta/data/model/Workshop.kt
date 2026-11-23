package cl.michel.mmconecta.data.model

data class Workshop(
    val id: Long? = null,
    val title: String,
    val category: String,
    val description: String
)

data class WorkshopRequest(
    val title: String,
    val category: String,
    val description: String
)
