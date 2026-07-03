package cl.duoc.gestortareas.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.gestortareas.data.AppDatabase
import cl.duoc.gestortareas.data.TareaRepository
import cl.duoc.gestortareas.model.Tarea
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TareaViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: TareaRepository
    private val _tareasState = MutableStateFlow<List<Tarea>>(emptyList())
    val tareasState: StateFlow<List<Tarea>> = _tareasState.asStateFlow()

    init {
        val tareaDao = AppDatabase.getDatabase(application).tareaDao()
        repository = TareaRepository(tareaDao)

        viewModelScope.launch {
            repository.todasLasTareas.collect { listaDeTareas ->
                _tareasState.value = listaDeTareas
            }
        }
    }

    fun guardarTarea(titulo: String, descripcion: String, idExistente: String? = null) {
        viewModelScope.launch {
            val nuevaTarea = if (idExistente != null) {
                // Si viene un ID, estamos MODIFICANDO
                Tarea(id = idExistente, titulo = titulo, descripcion = descripcion)
            } else {
                Tarea(titulo = titulo, descripcion = descripcion)
            }
            repository.insertar(nuevaTarea)
        }
    }

    fun eliminarTarea(tarea: Tarea) {
        viewModelScope.launch {
            repository.eliminar(tarea)
        }
    }

    fun eliminarTodasLasTareas() {
        viewModelScope.launch {
            repository.eliminarTodasLasTareas()
        }
    }
}