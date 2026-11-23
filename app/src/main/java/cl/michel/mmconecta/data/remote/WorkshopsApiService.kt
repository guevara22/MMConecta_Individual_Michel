package cl.michel.mmconecta.data.remote

import cl.michel.mmconecta.data.model.Workshop
import cl.michel.mmconecta.data.model.WorkshopRequest
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface WorkshopsApiService {
    @GET("api/workshops")
    suspend fun getWorkshops(): List<Workshop>

    @POST("api/workshops")
    suspend fun createWorkshop(@Body request: WorkshopRequest): Workshop

    @PUT("api/workshops/{id}")
    suspend fun updateWorkshop(@Path("id") id: Long, @Body request: WorkshopRequest): Workshop

    @DELETE("api/workshops/{id}")
    suspend fun deleteWorkshop(@Path("id") id: Long)
}
