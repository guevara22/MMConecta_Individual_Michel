package cl.michel.mmconecta.viewmodel

import cl.michel.mmconecta.data.model.Workshop
import cl.michel.mmconecta.data.model.WorkshopRequest
import cl.michel.mmconecta.repository.WorkshopsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WorkshopsViewModelTest {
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
    fun `no guarda un taller incompleto`() {
        val repository = FakeWorkshopsRepository()
        val viewModel = WorkshopsViewModel(repository)

        viewModel.changeTitle("Taller de masas")
        viewModel.saveWorkshop()

        assertTrue(viewModel.uiState.value.isError)
        assertEquals(0, repository.createdRequests.size)
    }

    @Test
    fun `crea un taller y actualiza la lista`() {
        val repository = FakeWorkshopsRepository()
        val viewModel = WorkshopsViewModel(repository)

        viewModel.changeTitle("Taller de masas")
        viewModel.changeCategory("Panadería")
        viewModel.changeDescription("Amasado inicial")
        viewModel.saveWorkshop()

        assertEquals(1, repository.createdRequests.size)
        assertEquals("Taller de masas", viewModel.uiState.value.workshops.single().title)
        assertEquals("", viewModel.uiState.value.title)
        assertFalse(viewModel.uiState.value.isError)
    }

    @Test
    fun `edita y elimina el taller seleccionado`() {
        val repository = FakeWorkshopsRepository(
            initial = listOf(Workshop(1, "Taller inicial", "Panadería", "Descripción inicial"))
        )
        val viewModel = WorkshopsViewModel(repository)

        viewModel.selectWorkshop(viewModel.uiState.value.workshops.single())
        viewModel.changeTitle("Taller actualizado")
        viewModel.saveWorkshop()

        assertEquals("Taller actualizado", viewModel.uiState.value.workshops.single().title)

        viewModel.selectWorkshop(viewModel.uiState.value.workshops.single())
        viewModel.deleteSelectedWorkshop()

        assertTrue(viewModel.uiState.value.workshops.isEmpty())
        assertEquals(listOf(1L), repository.deletedIds)
    }
}

private class FakeWorkshopsRepository(initial: List<Workshop> = emptyList()) : WorkshopsRepository {
    private val workshops = initial.toMutableList()
    val createdRequests = mutableListOf<WorkshopRequest>()
    val deletedIds = mutableListOf<Long>()
    private var nextId = (workshops.maxOfOrNull { it.id ?: 0 } ?: 0) + 1

    override suspend fun getWorkshops(): List<Workshop> = workshops.toList()

    override suspend fun createWorkshop(request: WorkshopRequest): Workshop {
        createdRequests += request
        return Workshop(nextId++, request.title, request.category, request.description).also { workshops += it }
    }

    override suspend fun updateWorkshop(id: Long, request: WorkshopRequest): Workshop {
        val index = workshops.indexOfFirst { it.id == id }
        val updated = Workshop(id, request.title, request.category, request.description)
        workshops[index] = updated
        return updated
    }

    override suspend fun deleteWorkshop(id: Long) {
        deletedIds += id
        workshops.removeAll { it.id == id }
    }
}
