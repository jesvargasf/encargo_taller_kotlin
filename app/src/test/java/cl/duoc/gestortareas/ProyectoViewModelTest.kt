package cl.duoc.gestortareas

import cl.duoc.gestortareas.data.repository.ProyectoRepository
import cl.duoc.gestortareas.model.ListaProyectosUiState
import cl.duoc.gestortareas.model.Proyecto
import cl.duoc.gestortareas.viewmodel.ProyectoViewModel
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
class ProyectoViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun configurar() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun limpiar() {
        Dispatchers.resetMain()
    }

    @Test
    fun cargarProyectos_conDatos_emiteExito() = runTest {
        val proyectos = listOf(Proyecto(id = 1, nombre = "Proyecto A"))
        val repository = mockk<ProyectoRepository>()
        coEvery { repository.obtenerProyectos() } returns Result.success(proyectos)

        val viewModel = ProyectoViewModel(repository)
        advanceUntilIdle()

        val estado = viewModel.uiState.value
        assertTrue(estado is ListaProyectosUiState.Exito)
        assertEquals(1, (estado as ListaProyectosUiState.Exito).proyectos.size)
    }

    @Test
    fun cargarProyectos_conError_emiteError() = runTest {
        val repository = mockk<ProyectoRepository>()
        coEvery { repository.obtenerProyectos() } returns Result.failure(Exception("Sin conexión"))

        val viewModel = ProyectoViewModel(repository)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value is ListaProyectosUiState.Error)
    }
}
