package cl.duoc.gestortareas.data.repository

import cl.duoc.gestortareas.data.remote.ProyectoApiService
import cl.duoc.gestortareas.model.Proyecto
import cl.duoc.gestortareas.model.toProyecto

interface ProyectoRepository {
    suspend fun obtenerProyectos(): Result<List<Proyecto>>
}

class ProyectoRepositoryImpl(
    private val api: ProyectoApiService
) : ProyectoRepository {

    override suspend fun obtenerProyectos(): Result<List<Proyecto>> {
        return runCatching {
            api.obtenerProyectos().map { it.toProyecto() }
        }
    }
}
