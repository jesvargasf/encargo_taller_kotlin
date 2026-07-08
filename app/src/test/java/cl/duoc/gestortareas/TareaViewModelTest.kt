package cl.duoc.gestortareas

import cl.duoc.gestortareas.data.repository.TareaRepository
import cl.duoc.gestortareas.model.ListaTareasUiState
import cl.duoc.gestortareas.model.Tarea
import cl.duoc.gestortareas.viewmodel.TareaViewModel
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TareaViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val proyectoId = 1

    @Before
    fun configurar() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun limpiar() {
        Dispatchers.resetMain()
    }

    @Test
    fun cargarTareas_conDatos_emiteExito() = runTest {
        val tareas = listOf(
            Tarea(id = "1", titulo = "Estudiar", descripcion = "Kotlin", proyectoId = proyectoId)
        )
        val repository = mockk<TareaRepository>()
        every { repository.tareasPorProyecto(proyectoId) } returns flowOf(tareas)

        val viewModel = TareaViewModel(repository, proyectoId)
        advanceUntilIdle()

        val estado = viewModel.uiState.value
        assertTrue(estado is ListaTareasUiState.Exito)
        assertEquals(1, (estado as ListaTareasUiState.Exito).tareas.size)
    }

    @Test
    fun cargarTareas_sinDatos_emiteVacio() = runTest {
        val repository = mockk<TareaRepository>()
        every { repository.tareasPorProyecto(proyectoId) } returns flowOf(emptyList())

        val viewModel = TareaViewModel(repository, proyectoId)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value is ListaTareasUiState.Vacio)
    }

    @Test
    fun guardarTarea_llamaInsertarEnRepositorio() = runTest {
        val repository = mockk<TareaRepository>(relaxed = true)
        every { repository.tareasPorProyecto(proyectoId) } returns flowOf(emptyList())

        val viewModel = TareaViewModel(repository, proyectoId)
        advanceUntilIdle()

        viewModel.guardarTarea("Nueva tarea", "Descripción")
        advanceUntilIdle()

        coVerify {
            repository.insertar(
                match {
                    it.titulo == "Nueva tarea" &&
                        it.descripcion == "Descripción" &&
                        it.proyectoId == proyectoId
                }
            )
        }
    }

    @Test
    fun completarTarea_guardaFotoYMarcaCompletada() = runTest {
        val tarea = Tarea(id = "1", titulo = "Tarea", descripcion = "Desc", proyectoId = proyectoId)
        val repository = mockk<TareaRepository>(relaxed = true)
        every { repository.tareasPorProyecto(proyectoId) } returns flowOf(listOf(tarea))

        val viewModel = TareaViewModel(repository, proyectoId)
        advanceUntilIdle()

        viewModel.completarTarea("1", "/ruta/foto.jpg")
        advanceUntilIdle()

        coVerify {
            repository.insertar(
                match {
                    it.id == "1" &&
                        it.esCompletada &&
                        it.rutaFotoCompletado == "/ruta/foto.jpg"
                }
            )
        }
    }
}
