package cl.duoc.gestortareas.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import cl.duoc.gestortareas.data.repository.ProyectoRepository
import cl.duoc.gestortareas.model.ListaProyectosUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProyectoViewModel(
    private val repository: ProyectoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<ListaProyectosUiState>(ListaProyectosUiState.Cargando)
    val uiState: StateFlow<ListaProyectosUiState> = _uiState.asStateFlow()

    init {
        cargarProyectos()
    }

    fun cargarProyectos() {
        viewModelScope.launch {
            _uiState.value = ListaProyectosUiState.Cargando
            repository.obtenerProyectos()
                .onSuccess { proyectos ->
                    _uiState.value = when {
                        proyectos.isEmpty() -> ListaProyectosUiState.Vacio
                        else -> ListaProyectosUiState.Exito(proyectos)
                    }
                }
                .onFailure { e ->
                    _uiState.value = ListaProyectosUiState.Error(
                        e.message ?: "Error al cargar los proyectos"
                    )
                }
        }
    }
}

class ProyectoViewModelFactory(
    private val repository: ProyectoRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProyectoViewModel::class.java)) {
            return ProyectoViewModel(repository) as T
        }
        throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
    }
}
