package cl.duoc.gestortareas.data

import cl.duoc.gestortareas.model.Tarea
import kotlinx.coroutines.flow.Flow

class TareaRepository(private val tareaDao: TareaDAO) {

    val todasLasTareas: Flow<List<Tarea>> = tareaDao.obtenerTodasLasTareas()

    suspend fun insertar(tarea: Tarea) {
        tareaDao.guardarTarea(tarea)
    }

    suspend fun eliminar(tarea: Tarea) {
        tareaDao.eliminarTarea(tarea)
    }

    suspend fun eliminarTodasLasTareas() {
        tareaDao.eliminarTodasLasTareas()
    }
}