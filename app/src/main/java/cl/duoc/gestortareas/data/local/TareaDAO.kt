package cl.duoc.gestortareas.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import cl.duoc.gestortareas.model.Tarea
import kotlinx.coroutines.flow.Flow

@Dao
interface TareaDAO {

    @Query("SELECT * FROM tabla_tareas WHERE proyectoId = :proyectoId ORDER BY titulo ASC")
    fun obtenerTareasPorProyecto(proyectoId: Int): Flow<List<Tarea>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarTarea(tarea: Tarea)

    @Delete
    suspend fun eliminarTarea(tarea: Tarea)

    @Query("DELETE FROM tabla_tareas WHERE proyectoId = :proyectoId")
    suspend fun eliminarTareasPorProyecto(proyectoId: Int)
}
