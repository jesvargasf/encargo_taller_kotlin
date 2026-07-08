package cl.duoc.gestortareas.data.repository

import cl.duoc.gestortareas.data.local.TareaDAO
import cl.duoc.gestortareas.model.Tarea
import kotlinx.coroutines.flow.Flow

interface TareaRepository {
    val todasLasTareas: Flow<List<Tarea>>
    suspend fun insertar(tarea: Tarea)
    suspend fun eliminar(tarea: Tarea)
    suspend fun eliminarTodasLasTareas()
}

class TareaRepositoryImpl(private val tareaDao: TareaDAO) : TareaRepository {

    override val todasLasTareas: Flow<List<Tarea>> = tareaDao.obtenerTodasLasTareas()

    override suspend fun insertar(tarea: Tarea) {
        tareaDao.guardarTarea(tarea)
    }

    override suspend fun eliminar(tarea: Tarea) {
        tareaDao.eliminarTarea(tarea)
    }

    override suspend fun eliminarTodasLasTareas() {
        tareaDao.eliminarTodasLasTareas()
    }
}
