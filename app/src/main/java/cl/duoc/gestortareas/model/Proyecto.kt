package cl.duoc.gestortareas.model

import cl.duoc.gestortareas.data.remote.dto.ProyectoDto

data class Proyecto(
    val id: Int,
    val nombre: String
)

fun ProyectoDto.toProyecto(): Proyecto = Proyecto(id = id, nombre = nombre)
