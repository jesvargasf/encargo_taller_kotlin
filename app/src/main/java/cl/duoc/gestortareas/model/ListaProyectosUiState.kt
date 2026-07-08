package cl.duoc.gestortareas.model

sealed class ListaProyectosUiState {
    data object Cargando : ListaProyectosUiState()
    data object Vacio : ListaProyectosUiState()
    data class Exito(val proyectos: List<Proyecto>) : ListaProyectosUiState()
    data class Error(val mensaje: String) : ListaProyectosUiState()
}
