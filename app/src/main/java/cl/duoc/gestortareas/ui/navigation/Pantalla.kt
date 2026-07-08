package cl.duoc.gestortareas.ui.navigation

sealed class Pantalla {
    data object Proyectos : Pantalla()
    data class Tareas(val proyectoId: Int, val proyectoNombre: String) : Pantalla()
    data class Formulario(val proyectoId: Int, val proyectoNombre: String) : Pantalla()
}
