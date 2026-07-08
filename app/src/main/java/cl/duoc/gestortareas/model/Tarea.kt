package cl.duoc.gestortareas.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "tabla_tareas")
data class Tarea(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val titulo: String,
    val descripcion: String,
    val proyectoId: Int,
    val esCompletada: Boolean = false,
    val rutaFotoCompletado: String? = null
)
