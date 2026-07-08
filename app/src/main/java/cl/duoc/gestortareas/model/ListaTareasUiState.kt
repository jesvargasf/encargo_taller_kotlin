package cl.duoc.gestortareas.model

sealed class ListaTareasUiState {
    data object Cargando : ListaTareasUiState()
    data object Vacio : ListaTareasUiState()
    data class Exito(val tareas: List<Tarea>) : ListaTareasUiState()
    data class Error(val mensaje: String) : ListaTareasUiState()
}
