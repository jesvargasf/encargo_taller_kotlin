package cl.duoc.gestortareas.ui

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import java.io.File

@Composable
fun MiniaturaFoto(
    ruta: String?,
    modifier: Modifier = Modifier,
    contentDescription: String = "Foto de tarea completada"
) {
    if (ruta.isNullOrBlank()) return

    AsyncImage(
        model = ImageRequest.Builder(LocalContext.current)
            .data(File(ruta))
            .crossfade(true)
            .build(),
        contentDescription = contentDescription,
        modifier = modifier
            .size(72.dp)
            .clip(RoundedCornerShape(8.dp)),
        contentScale = ContentScale.Crop
    )
}
