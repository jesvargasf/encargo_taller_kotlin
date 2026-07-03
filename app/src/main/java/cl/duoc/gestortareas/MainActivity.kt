package cl.duoc.gestortareas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import cl.duoc.gestortareas.ui.theme.GestorTareasTheme
import androidx.compose.material3.*
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import cl.duoc.gestortareas.viewmodel.TareaViewModel
import cl.duoc.gestortareas.ui.theme.PantallaPrincipal
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.gestortareas.model.Tarea
import cl.duoc.gestortareas.ui.theme.PantallaFormularioTarea
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GestorTareasTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val myViewModel: TareaViewModel = viewModel()

                    var pantallaActual by remember { mutableStateOf("lista") }

                    var tareaSeleccionadaParaEditar by remember { mutableStateOf<Tarea?>(null) }

                    when (pantallaActual) {
                        "lista" -> {
                            PantallaPrincipal(
                                viewModel = myViewModel,
                                onIrAAgregarTarea = {
                                    tareaSeleccionadaParaEditar = null
                                    pantallaActual = "formulario"
                                },
                                onIrAEditarTarea = { tarea ->
                                    tareaSeleccionadaParaEditar = tarea
                                    pantallaActual = "formulario"
                                }
                            )
                        }
                        "formulario" -> {
                            PantallaFormularioTarea (
                                viewModel = myViewModel,
                                tareaAEditar = tareaSeleccionadaParaEditar,
                                onVolver = {
                                    pantallaActual = "lista"
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}