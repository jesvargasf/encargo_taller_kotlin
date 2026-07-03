package cl.duoc.gestortareas.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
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
import cl.duoc.gestortareas.model.Tarea
import cl.duoc.gestortareas.viewmodel.TareaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaPrincipal(
    viewModel: TareaViewModel,
    onIrAAgregarTarea: () -> Unit,
    onIrAEditarTarea: (Tarea) -> Unit
) {
    val tareas by viewModel.tareasState.collectAsState()
    var mostrarAlertaMasiva by remember { mutableStateOf(false) }
    var mostrarAlertaUnitaria by remember { mutableStateOf(false) }
    var tareaSeleccionada by remember { mutableStateOf<Tarea?>(null) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Mis Tareas") }) },
        floatingActionButton = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.Absolute.Right,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FloatingActionButton(onClick = { mostrarAlertaMasiva = true },
                    containerColor = MaterialTheme.colorScheme.error
                ) {
                    Icon(Icons.Default.DeleteForever, contentDescription = "Limpiar Todas las tareas")
                }

                Spacer(modifier = Modifier.width(16.dp))

                FloatingActionButton(onClick = onIrAAgregarTarea,
                    containerColor = MaterialTheme.colorScheme.primary) {
                    Icon(Icons.Default.Add, contentDescription = "Agregar Tarea")
                }
            }
        }
    ) { paddingValues ->

        if (mostrarAlertaUnitaria) {
            AlertDialog(
                onDismissRequest = {
                    mostrarAlertaUnitaria = false
                },
                title = { Text("¿Eliminar la tarea?") },
                text = { Text("Esta acción borrará permanentemente el registro. No se puede deshacer.") },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.eliminarTarea(tareaSeleccionada!!)
                            tareaSeleccionada = null
                            mostrarAlertaUnitaria = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Eliminar  " + tareaSeleccionada?.titulo)
                    }
                },
                dismissButton = {
                    OutlinedButton(
                        onClick = { mostrarAlertaUnitaria = false }
                    ) {
                        Text("Cancelar")
                    }
                }
            )
        }

        if (mostrarAlertaMasiva) {
            AlertDialog(
                onDismissRequest = {
                    mostrarAlertaMasiva = false
                },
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
                    OutlinedButton(
                        onClick = { mostrarAlertaMasiva = false }
                    ) {
                        Text("Cancelar")
                    }
                }
            )
        }

        if (tareas.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text("No hay tareas guardadas. ¡Crea una!")
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
                items(tareas, key = { it.id }) { tarea ->
                    ItemTarea(
                        tarea = tarea,
                        onAlternarCompletada = { viewModel.alternarCompletada(tarea.id) },
                        onClicItem = { onIrAEditarTarea(tarea) },
                        onEliminar = {
                            tareaSeleccionada = tarea
                            mostrarAlertaUnitaria = true
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ItemTarea(
    tarea: Tarea,
    onAlternarCompletada: () -> Unit,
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
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = tarea.esCompletada,
                onCheckedChange = { marcada ->
                    if (marcada != tarea.esCompletada) {
                        onAlternarCompletada()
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
    }
}
