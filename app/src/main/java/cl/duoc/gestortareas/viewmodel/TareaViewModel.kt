package cl.duoc.gestortareas.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import cl.duoc.gestortareas.data.repository.TareaRepository
import cl.duoc.gestortareas.model.ListaTareasUiState
import cl.duoc.gestortareas.model.ResumenTareas
import cl.duoc.gestortareas.model.Tarea
import cl.duoc.gestortareas.model.estaPendiente
import cl.duoc.gestortareas.util.FotoCompletadoHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class TareaViewModel(
    private val repository: TareaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<ListaTareasUiState>(ListaTareasUiState.Cargando)
    val uiState: StateFlow<ListaTareasUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.todasLasTareas
                .catch { e ->
                    _uiState.value = ListaTareasUiState.Error(
                        e.message ?: "Error al cargar las tareas"
                    )
                }
                .collect { lista ->
                    _uiState.value = when {
                        lista.isEmpty() -> ListaTareasUiState.Vacio
                        else -> ListaTareasUiState.Exito(lista)
                    }
                }
        }
    }

    fun obtenerResumen(): ResumenTareas {
        val tareas = obtenerTareasActuales()
        return ResumenTareas(
            total = tareas.size,
            completadas = tareas.count { !it.estaPendiente() },
            pendientes = tareas.count { it.estaPendiente() }
        )
    }

    fun guardarTarea(titulo: String, descripcion: String, tareaExistente: Tarea? = null) {
        viewModelScope.launch {
            runCatching {
                val nuevaTarea = if (tareaExistente != null) {
                    tareaExistente.copy(titulo = titulo, descripcion = descripcion)
                } else {
                    Tarea(titulo = titulo, descripcion = descripcion)
                }
                repository.insertar(nuevaTarea)
            }.onFailure { e ->
                _uiState.value = ListaTareasUiState.Error(
                    e.message ?: "Error al guardar la tarea"
                )
            }
        }
    }

    fun completarTarea(tareaId: String, rutaFoto: String) {
        viewModelScope.launch {
            val tareaActual = obtenerTareasActuales().find { it.id == tareaId } ?: return@launch
            runCatching {
                FotoCompletadoHelper.eliminarFoto(tareaActual.rutaFotoCompletado)
                repository.insertar(
                    tareaActual.copy(esCompletada = true, rutaFotoCompletado = rutaFoto)
                )
            }.onFailure { e ->
                _uiState.value = ListaTareasUiState.Error(
                    e.message ?: "Error al completar la tarea"
                )
            }
        }
    }

    fun desmarcarCompletada(tareaId: String) {
        viewModelScope.launch {
            val tareaActual = obtenerTareasActuales().find { it.id == tareaId } ?: return@launch
            runCatching {
                FotoCompletadoHelper.eliminarFoto(tareaActual.rutaFotoCompletado)
                repository.insertar(
                    tareaActual.copy(esCompletada = false, rutaFotoCompletado = null)
                )
            }.onFailure { e ->
                _uiState.value = ListaTareasUiState.Error(
                    e.message ?: "Error al desmarcar la tarea"
                )
            }
        }
    }

    fun eliminarTarea(tareaId: String) {
        viewModelScope.launch {
            val tarea = obtenerTareasActuales().find { it.id == tareaId } ?: return@launch
            runCatching {
                FotoCompletadoHelper.eliminarFoto(tarea.rutaFotoCompletado)
                repository.eliminar(tarea)
            }.onFailure { e ->
                _uiState.value = ListaTareasUiState.Error(
                    e.message ?: "Error al eliminar la tarea"
                )
            }
        }
    }

    fun eliminarTodasLasTareas() {
        viewModelScope.launch {
            runCatching {
                obtenerTareasActuales().forEach { tarea ->
                    FotoCompletadoHelper.eliminarFoto(tarea.rutaFotoCompletado)
                }
                repository.eliminarTodasLasTareas()
            }.onFailure { e ->
                _uiState.value = ListaTareasUiState.Error(
                    e.message ?: "Error al eliminar las tareas"
                )
            }
        }
    }

    private fun obtenerTareasActuales(): List<Tarea> {
        return when (val estado = _uiState.value) {
            is ListaTareasUiState.Exito -> estado.tareas
            else -> emptyList()
        }
    }
}

class TareaViewModelFactory(
    private val repository: TareaRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TareaViewModel::class.java)) {
            return TareaViewModel(repository) as T
        }
        throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
    }
}
