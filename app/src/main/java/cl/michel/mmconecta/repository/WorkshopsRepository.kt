package cl.michel.mmconecta.repository

import cl.michel.mmconecta.data.model.Workshop
import cl.michel.mmconecta.data.model.WorkshopRequest
import cl.michel.mmconecta.data.remote.BackendRetrofitInstance
import cl.michel.mmconecta.data.remote.WorkshopsApiService

interface WorkshopsRepository {
    suspend fun getWorkshops(): List<Workshop>
    suspend fun createWorkshop(request: WorkshopRequest): Workshop
    suspend fun updateWorkshop(id: Long, request: WorkshopRequest): Workshop
    suspend fun deleteWorkshop(id: Long)
}

class RemoteWorkshopsRepository(
    private val api: WorkshopsApiService = BackendRetrofitInstance.workshopsApi
) : WorkshopsRepository {
    override suspend fun getWorkshops(): List<Workshop> = api.getWorkshops()

    override suspend fun createWorkshop(request: WorkshopRequest): Workshop = api.createWorkshop(request)

    override suspend fun updateWorkshop(id: Long, request: WorkshopRequest): Workshop =
        api.updateWorkshop(id, request)

    override suspend fun deleteWorkshop(id: Long) {
        api.deleteWorkshop(id)
    }
}
