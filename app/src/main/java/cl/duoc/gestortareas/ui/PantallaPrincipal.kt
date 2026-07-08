package cl.duoc.gestortareas.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.duoc.gestortareas.model.ListaTareasUiState
import cl.duoc.gestortareas.model.Tarea
import cl.duoc.gestortareas.model.tieneFotoCompletado
import cl.duoc.gestortareas.viewmodel.TareaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaPrincipal(
    viewModel: TareaViewModel,
    proyectoNombre: String,
    onVolverAProyectos: () -> Unit,
    onIrAAgregarTarea: () -> Unit,
    onIrAEditarTarea: (Tarea) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var mostrarAlertaMasiva by remember { mutableStateOf(false) }
    var mostrarAlertaUnitaria by remember { mutableStateOf(false) }
    var tareaIdParaEliminar by remember { mutableStateOf<String?>(null) }
    var tituloTareaParaEliminar by remember { mutableStateOf("") }
    var tareaIdParaCompletar by remember { mutableStateOf<String?>(null) }
    var tituloTareaParaCompletar by remember { mutableStateOf("") }

    tareaIdParaCompletar?.let { tareaId ->
        DialogoFotoCompletado(
            tareaId = tareaId,
            tituloTarea = tituloTareaParaCompletar,
            onDismiss = {
                tareaIdParaCompletar = null
                tituloTareaParaCompletar = ""
            },
            onFotoGuardada = { ruta ->
                viewModel.completarTarea(tareaId, ruta)
                tareaIdParaCompletar = null
                tituloTareaParaCompletar = ""
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(proyectoNombre) },
                navigationIcon = {
                    IconButton(onClick = onVolverAProyectos) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver a proyectos"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.Absolute.Right,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FloatingActionButton(
                    onClick = { mostrarAlertaMasiva = true },
                    containerColor = MaterialTheme.colorScheme.error
                ) {
                    Icon(Icons.Default.DeleteForever, contentDescription = "Limpiar Todas las tareas")
                }

                Spacer(modifier = Modifier.width(16.dp))

                FloatingActionButton(
                    onClick = onIrAAgregarTarea,
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Agregar Tarea")
                }
            }
        }
    ) { paddingValues ->

        if (mostrarAlertaUnitaria && tareaIdParaEliminar != null) {
            AlertDialog(
                onDismissRequest = {
                    mostrarAlertaUnitaria = false
                    tareaIdParaEliminar = null
                },
                title = { Text("¿Eliminar la tarea?") },
                text = { Text("Esta acción borrará permanentemente el registro. No se puede deshacer.") },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.eliminarTarea(tareaIdParaEliminar!!)
                            tareaIdParaEliminar = null
                            mostrarAlertaUnitaria = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Eliminar  $tituloTareaParaEliminar")
                    }
                },
                dismissButton = {
                    OutlinedButton(
                        onClick = {
                            mostrarAlertaUnitaria = false
                            tareaIdParaEliminar = null
                        }
                    ) {
                        Text("Cancelar")
                    }
                }
            )
        }

        if (mostrarAlertaMasiva) {
            AlertDialog(
                onDismissRequest = { mostrarAlertaMasiva = false },
                title = { Text("¿Eliminar todas las tareas?") },
                text = { Text("Esta acción borrará permanentemente todos tus registros de la base de datos local. No se puede deshacer.") },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.eliminarTodasLasTareas()
                            mostrarAlertaMasiva = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Eliminar todo")
                    }
                },
                dismissButton = {
                    OutlinedButton(onClick = { mostrarAlertaMasiva = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (val estado = uiState) {
                is ListaTareasUiState.Cargando -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                is ListaTareasUiState.Vacio -> {
                    Text(
                        text = "No hay tareas guardadas. ¡Crea una!",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                is ListaTareasUiState.Error -> {
                    Text(
                        text = "Error: ${estado.mensaje}",
                        modifier = Modifier.align(Alignment.Center),
                        color = MaterialTheme.colorScheme.error
                    )
                }
                is ListaTareasUiState.Exito -> {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(estado.tareas, key = { it.id }) { tarea ->
                            ItemTarea(
                                tarea = tarea,
                                onAlternarCompletada = { marcada ->
                                    if (marcada) {
                                        tareaIdParaCompletar = tarea.id
                                        tituloTareaParaCompletar = tarea.titulo
                                    } else {
                                        viewModel.desmarcarCompletada(tarea.id)
                                    }
                                },
                                onClicItem = { onIrAEditarTarea(tarea) },
                                onEliminar = {
                                    tareaIdParaEliminar = tarea.id
                                    tituloTareaParaEliminar = tarea.titulo
                                    mostrarAlertaUnitaria = true
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ItemTarea(
    tarea: Tarea,
    onAlternarCompletada: (Boolean) -> Unit,
    onClicItem: () -> Unit,
    onEliminar: () -> Unit
) {
    val colorTexto = if (tarea.esCompletada) {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val decoracionTexto = if (tarea.esCompletada) TextDecoration.LineThrough else TextDecoration.None

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable { },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = tarea.esCompletada,
                    onCheckedChange = { marcada ->
                        if (marcada != tarea.esCompletada) {
                            onAlternarCompletada(marcada)
                        }
                    }
                )

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tarea.titulo,
                        style = MaterialTheme.typography.titleLarge.copy(textDecoration = decoracionTexto),
                        color = colorTexto
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = tarea.descripcion,
                        style = MaterialTheme.typography.bodyMedium.copy(textDecoration = decoracionTexto),
                        color = colorTexto
                    )
                }

                IconButton(onClick = onClicItem) {
                    Icon(Icons.Default.Edit, contentDescription = "Editar", tint = MaterialTheme.colorScheme.primary)
                }

                IconButton(onClick = onEliminar) {
                    Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
                }
            }

            if (tarea.esCompletada && tarea.tieneFotoCompletado()) {
                Spacer(modifier = Modifier.height(8.dp))
                MiniaturaFoto(ruta = tarea.rutaFotoCompletado)
            }
        }
    }
}
