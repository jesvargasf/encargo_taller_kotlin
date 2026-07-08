package cl.duoc.gestortareas.model

fun Tarea.estaPendiente(): Boolean = !esCompletada

fun Tarea.tieneFotoCompletado(): Boolean = !rutaFotoCompletado.isNullOrBlank()
