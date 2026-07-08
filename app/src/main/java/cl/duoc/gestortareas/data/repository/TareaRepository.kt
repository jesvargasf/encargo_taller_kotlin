package cl.duoc.gestortareas.data.repository

import cl.duoc.gestortareas.data.local.TareaDAO
import cl.duoc.gestortareas.model.Tarea
import kotlinx.coroutines.flow.Flow

interface TareaRepository {
    fun tareasPorProyecto(proyectoId: Int): Flow<List<Tarea>>
    suspend fun insertar(tarea: Tarea)
    suspend fun eliminar(tarea: Tarea)
    suspend fun eliminarTareasPorProyecto(proyectoId: Int)
}

class TareaRepositoryImpl(private val tareaDao: TareaDAO) : TareaRepository {

    override fun tareasPorProyecto(proyectoId: Int): Flow<List<Tarea>> {
        return tareaDao.obtenerTareasPorProyecto(proyectoId)
    }

    override suspend fun insertar(tarea: Tarea) {
        tareaDao.guardarTarea(tarea)
    }

    override suspend fun eliminar(tarea: Tarea) {
        tareaDao.eliminarTarea(tarea)
    }

    override suspend fun eliminarTareasPorProyecto(proyectoId: Int) {
        tareaDao.eliminarTareasPorProyecto(proyectoId)
    }
}
