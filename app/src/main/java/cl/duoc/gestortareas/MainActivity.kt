package cl.duoc.gestortareas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.gestortareas.data.local.AppDatabase
import cl.duoc.gestortareas.data.repository.TareaRepositoryImpl
import cl.duoc.gestortareas.model.Tarea
import cl.duoc.gestortareas.ui.PantallaFormularioTarea
import cl.duoc.gestortareas.ui.PantallaPrincipal
import cl.duoc.gestortareas.ui.PantallaResumenTareas
import cl.duoc.gestortareas.ui.navigation.Pantalla
import cl.duoc.gestortareas.ui.theme.GestorTareasTheme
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
                    val repository = TareaRepositoryImpl(dao)
                    val viewModel: TareaViewModel = viewModel(
                        factory = TareaViewModelFactory(repository)
                    )

                    var pantallaActual by remember { mutableStateOf<Pantalla>(Pantalla.Lista) }
                    var tareaSeleccionadaParaEditar by remember { mutableStateOf<Tarea?>(null) }

                    when (pantallaActual) {
                        Pantalla.Lista -> {
                            PantallaPrincipal(
                                viewModel = viewModel,
                                onIrAAgregarTarea = {
                                    tareaSeleccionadaParaEditar = null
                                    pantallaActual = Pantalla.Formulario
                                },
                                onIrAEditarTarea = { tarea ->
                                    tareaSeleccionadaParaEditar = tarea
                                    pantallaActual = Pantalla.Formulario
                                },
                                onIrAResumen = {
                                    pantallaActual = Pantalla.Resumen
                                }
                            )
                        }
                        Pantalla.Formulario -> {
                            PantallaFormularioTarea(
                                viewModel = viewModel,
                                tareaAEditar = tareaSeleccionadaParaEditar,
                                onVolver = { pantallaActual = Pantalla.Lista }
                            )
                        }
                        Pantalla.Resumen -> {
                            PantallaResumenTareas(
                                viewModel = viewModel,
                                onVolver = { pantallaActual = Pantalla.Lista }
                            )
                        }
                    }
                }
            }
        }
    }
}
