package cl.duoc.gestortareas.ui

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import cl.duoc.gestortareas.util.FotoCompletadoHelper
import java.io.File

@Composable
fun DialogoFotoCompletado(
    tareaId: String,
    tituloTarea: String,
    onDismiss: () -> Unit,
    onFotoGuardada: (String) -> Unit
) {
    val context = LocalContext.current
    var archivoTemporalCamara by remember(tareaId) { mutableStateOf<File?>(null) }
    var uriTemporalCamara by remember(tareaId) { mutableStateOf<Uri?>(null) }

    val camaraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { exito ->
        val archivo = archivoTemporalCamara
        if (exito && archivo != null) {
            val ruta = FotoCompletadoHelper.guardarFotoEnDispositivo(context, archivo, tareaId)
            onFotoGuardada(ruta)
        }
        archivoTemporalCamara = null
        uriTemporalCamara = null
    }

    val permisoCamaraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        val uri = uriTemporalCamara
        if (concedido && uri != null) {
            camaraLauncher.launch(uri)
        }
    }

    fun abrirCamara() {
        val (archivo, uri) = FotoCompletadoHelper.crearUriTemporalCamara(context, tareaId)
        archivoTemporalCamara = archivo
        uriTemporalCamara = uri

        val tienePermiso = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        if (tienePermiso) {
            camaraLauncher.launch(uri)
        } else {
            permisoCamaraLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Completar tarea") },
        text = {
            Text(
                "Para marcar \"$tituloTarea\" como completada, debes tomar una foto " +
                    "como evidencia de la tarea."
            )
        },
        confirmButton = {
            Button(onClick = { abrirCamara() }) {
                Text("Tomar foto")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
