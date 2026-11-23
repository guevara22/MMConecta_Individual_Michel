package cl.michel.mmconecta.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.michel.mmconecta.data.model.Workshop
import cl.michel.mmconecta.data.model.WorkshopRequest
import cl.michel.mmconecta.repository.WorkshopsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WorkshopsUiState(
    val workshops: List<Workshop> = emptyList(),
    val title: String = "",
    val category: String = "",
    val description: String = "",
    val selectedId: Long? = null,
    val loading: Boolean = false,
    val saving: Boolean = false,
    val message: String? = null,
    val isError: Boolean = false
)

class WorkshopsViewModel(private val repository: WorkshopsRepository) : ViewModel() {
    private val mutableState = MutableStateFlow(WorkshopsUiState())
    val uiState = mutableState.asStateFlow()

    init {
        loadWorkshops()
    }

    fun loadWorkshops() {
        if (uiState.value.loading) return
        mutableState.update { it.copy(loading = true, message = null, isError = false) }
        viewModelScope.launch {
            try {
                val workshops = repository.getWorkshops()
                mutableState.update { it.copy(workshops = workshops, loading = false) }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                mutableState.update {
                    it.copy(
                        loading = false,
                        message = "No pudimos conectar con el servicio de talleres.",
                        isError = true
                    )
                }
            }
        }
    }

    fun changeTitle(value: String) = updateForm { it.copy(title = value) }

    fun changeCategory(value: String) = updateForm { it.copy(category = value) }

    fun changeDescription(value: String) = updateForm { it.copy(description = value) }

    fun selectWorkshop(workshop: Workshop) {
        mutableState.update {
            it.copy(
                selectedId = workshop.id,
                title = workshop.title,
                category = workshop.category,
                description = workshop.description,
                message = "Editando ${workshop.title}",
                isError = false
            )
        }
    }

    fun clearForm() {
        mutableState.update {
            it.copy(title = "", category = "", description = "", selectedId = null, message = null, isError = false)
        }
    }

    fun saveWorkshop() {
        val state = uiState.value
        if (state.title.isBlank() || state.category.isBlank() || state.description.isBlank()) {
            mutableState.update {
                it.copy(message = "Completa título, categoría y descripción antes de guardar.", isError = true)
            }
            return
        }
        if (state.saving) return
        val request = WorkshopRequest(state.title.trim(), state.category.trim(), state.description.trim())
        mutableState.update { it.copy(saving = true, message = null, isError = false) }
        viewModelScope.launch {
            try {
                val saved = state.selectedId?.let { repository.updateWorkshop(it, request) }
                    ?: repository.createWorkshop(request)
                val workshops = repository.getWorkshops()
                mutableState.update {
                    it.copy(
                        workshops = workshops,
                        title = "",
                        category = "",
                        description = "",
                        selectedId = null,
                        saving = false,
                        message = "${saved.title} se guardó en el servicio.",
                        isError = false
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                mutableState.update {
                    it.copy(
                        saving = false,
                        message = "No pudimos guardar el taller. Revisa que el backend esté activo.",
                        isError = true
                    )
                }
            }
        }
    }

    fun deleteSelectedWorkshop() {
        val id = uiState.value.selectedId ?: return
        if (uiState.value.saving) return
        mutableState.update { it.copy(saving = true, message = null, isError = false) }
        viewModelScope.launch {
            try {
                repository.deleteWorkshop(id)
                val workshops = repository.getWorkshops()
                mutableState.update {
                    it.copy(
                        workshops = workshops,
                        title = "",
                        category = "",
                        description = "",
                        selectedId = null,
                        saving = false,
                        message = "Taller eliminado del servicio.",
                        isError = false
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                mutableState.update {
                    it.copy(
                        saving = false,
                        message = "No pudimos eliminar el taller.",
                        isError = true
                    )
                }
            }
        }
    }

    private fun updateForm(transform: (WorkshopsUiState) -> WorkshopsUiState) {
        mutableState.update { transform(it).copy(message = null, isError = false) }
    }
}
