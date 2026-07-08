package cl.duoc.gestortareas.data.remote

import cl.duoc.gestortareas.data.remote.dto.ProyectoDto
import retrofit2.http.GET

interface ProyectoApiService {

    @GET("proyectos")
    suspend fun obtenerProyectos(): List<ProyectoDto>
}
