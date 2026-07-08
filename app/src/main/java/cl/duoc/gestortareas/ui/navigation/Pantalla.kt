package cl.duoc.gestortareas.ui.navigation

sealed class Pantalla {
    data object Lista : Pantalla()
    data object Formulario : Pantalla()
    data object Resumen : Pantalla()
}
