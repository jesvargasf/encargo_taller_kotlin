package cl.duoc.gestortareas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.gestortareas.data.local.AppDatabase
import cl.duoc.gestortareas.data.remote.RetrofitClient
import cl.duoc.gestortareas.data.repository.ProyectoRepositoryImpl
import cl.duoc.gestortareas.data.repository.TareaRepositoryImpl
import cl.duoc.gestortareas.model.Tarea
import cl.duoc.gestortareas.ui.PantallaFormularioTarea
import cl.duoc.gestortareas.ui.PantallaPrincipal
import cl.duoc.gestortareas.ui.PantallaProyectos
import cl.duoc.gestortareas.ui.navigation.Pantalla
import cl.duoc.gestortareas.ui.theme.GestorTareasTheme
import cl.duoc.gestortareas.viewmodel.ProyectoViewModel
import cl.duoc.gestortareas.viewmodel.ProyectoViewModelFactory
import cl.duoc.gestortareas.viewmodel.TareaViewModel
import cl.duoc.gestortareas.viewmodel.TareaViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GestorTareasTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val dao = AppDatabase.getDatabase(applicationContext).tareaDao()
                    val tareaRepository = TareaRepositoryImpl(dao)
                    val proyectoRepository = ProyectoRepositoryImpl(RetrofitClient.proyectoApi)

                    val proyectoViewModel: ProyectoViewModel = viewModel(
                        factory = ProyectoViewModelFactory(proyectoRepository)
                    )

                    var pantallaActual by remember { mutableStateOf<Pantalla>(Pantalla.Proyectos) }
                    var tareaSeleccionadaParaEditar by remember { mutableStateOf<Tarea?>(null) }

                    when (val pantalla = pantallaActual) {
                        Pantalla.Proyectos -> {
                            PantallaProyectos(
                                viewModel = proyectoViewModel,
                                onSeleccionarProyecto = { proyecto ->
                                    pantallaActual = Pantalla.Tareas(
                                        proyectoId = proyecto.id,
                                        proyectoNombre = proyecto.nombre
                                    )
                                }
                            )
                        }
                        is Pantalla.Tareas -> {
                            val tareaViewModel: TareaViewModel = viewModel(
                                key = "tareas-${pantalla.proyectoId}",
                                factory = TareaViewModelFactory(tareaRepository, pantalla.proyectoId)
                            )
                            PantallaPrincipal(
                                viewModel = tareaViewModel,
                                proyectoNombre = pantalla.proyectoNombre,
                                onVolverAProyectos = { pantallaActual = Pantalla.Proyectos },
                                onIrAAgregarTarea = {
                                    tareaSeleccionadaParaEditar = null
                                    pantallaActual = Pantalla.Formulario(
                                        proyectoId = pantalla.proyectoId,
                                        proyectoNombre = pantalla.proyectoNombre
                                    )
                                },
                                onIrAEditarTarea = { tarea ->
                                    tareaSeleccionadaParaEditar = tarea
                                    pantallaActual = Pantalla.Formulario(
                                        proyectoId = pantalla.proyectoId,
                                        proyectoNombre = pantalla.proyectoNombre
                                    )
                                }
                            )
                        }
                        is Pantalla.Formulario -> {
                            val tareaViewModel: TareaViewModel = viewModel(
                                key = "tareas-${pantalla.proyectoId}",
                                factory = TareaViewModelFactory(tareaRepository, pantalla.proyectoId)
                            )
                            PantallaFormularioTarea(
                                viewModel = tareaViewModel,
                                tareaAEditar = tareaSeleccionadaParaEditar,
                                onVolver = {
                                    pantallaActual = Pantalla.Tareas(
                                        proyectoId = pantalla.proyectoId,
                                        proyectoNombre = pantalla.proyectoNombre
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
