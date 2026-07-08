package cl.duoc.gestortareas.util

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

object FotoCompletadoHelper {

    private const val CARPETA = "fotos_completado"

    fun crearUriTemporalCamara(context: Context, tareaId: String): Pair<File, Uri> {
        val directorio = File(context.cacheDir, CARPETA).apply { mkdirs() }
        val archivo = File(directorio, "${tareaId}_temp.jpg")
        if (archivo.exists()) {
            archivo.delete()
        }

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            archivo
        )
        return archivo to uri
    }

    fun guardarFotoEnDispositivo(context: Context, archivoTemporal: File, tareaId: String): String {
        val directorio = File(context.filesDir, CARPETA).apply { mkdirs() }
        val destino = File(directorio, "${tareaId}_${System.currentTimeMillis()}.jpg")

        archivoTemporal.copyTo(destino, overwrite = true)
        archivoTemporal.delete()

        return destino.absolutePath
    }

    fun eliminarFoto(ruta: String?) {
        if (ruta.isNullOrBlank()) return
        File(ruta).delete()
    }
}
