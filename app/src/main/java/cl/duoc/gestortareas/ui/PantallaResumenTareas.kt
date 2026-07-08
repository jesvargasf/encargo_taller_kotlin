package cl.duoc.gestortareas.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.duoc.gestortareas.viewmodel.TareaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaResumenTareas(
    viewModel: TareaViewModel,
    onVolver: () -> Unit
) {
    val resumen = viewModel.obtenerResumen()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Resumen de tareas") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TarjetaResumen("Total de tareas", resumen.total.toString())
            TarjetaResumen("Completadas", resumen.completadas.toString())
            TarjetaResumen("Pendientes", resumen.pendientes.toString())
        }
    }
}

@Composable
private fun TarjetaResumen(etiqueta: String, valor: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = etiqueta, style = MaterialTheme.typography.bodyMedium)
            Text(text = valor, style = MaterialTheme.typography.headlineMedium)
        }
    }
}
