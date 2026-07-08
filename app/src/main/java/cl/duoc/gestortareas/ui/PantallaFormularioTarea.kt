package cl.duoc.gestortareas.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import cl.duoc.gestortareas.model.Tarea
import cl.duoc.gestortareas.viewmodel.TareaViewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.OutlinedTextField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaFormularioTarea(
    viewModel: TareaViewModel,
    tareaAEditar: Tarea? = null,
    onVolver: () -> Unit
) {
    var titulo by remember { mutableStateOf(tareaAEditar?.titulo ?: "") }
    var descripcion by remember { mutableStateOf(tareaAEditar?.descripcion ?: "") }

    Scaffold(
        topBar = { TopAppBar(title = { Text(if (tareaAEditar == null) "Nueva Tarea" else "Editar Tarea") }) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = titulo,
                onValueChange = { titulo = it },
                label = { Text("Título de la tarea") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = descripcion,
                onValueChange = { descripcion = it },
                label = { Text("Descripción") },
                modifier = Modifier.fillMaxWidth()
            )

            if (tareaAEditar?.esCompletada == true) {
                Text(
                    text = "Esta tarea está completada. La foto se gestiona desde la lista.",
                    style = MaterialTheme.typography.bodyMedium
                )
                MiniaturaFoto(ruta = tareaAEditar.rutaFotoCompletado)
            }

            Button(
                onClick = {
                    if (titulo.isNotBlank()) {
                        viewModel.guardarTarea(titulo, descripcion, tareaAEditar)
                        onVolver()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar Tarea")
            }

            OutlinedButton(onClick = onVolver, modifier = Modifier.fillMaxWidth()) {
                Text("Cancelar")
            }
        }
    }
}
