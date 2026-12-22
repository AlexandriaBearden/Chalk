package com.alexandria.chalk

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.*

@Composable
internal fun GymPhoto(gym: Gym, modifier: Modifier) {
    // Two columns and three rows of local demo photographs.
    val tile = when (gym.name) {
        "Iron House Fitness" -> 0
        "Form Pilates Studio" -> 1
        "District Training Club" -> 2
        "Sol Wellness" -> 3
        "Forge Strength Lab" -> 4
        else -> 5
    }
    val sheet = ImageBitmap.imageResource(R.drawable.studios)
    val w = sheet.width / 2
    val h = sheet.height / 3
    Image(
        painter = BitmapPainter(sheet, IntOffset(tile % 2 * w + 3, tile / 2 * h + 3),
            IntSize(w - 6, h - 6)),
        contentDescription = null,
        modifier = modifier,
        contentScale = ContentScale.Crop
    )
}

@Composable
fun FeaturedGymVisual(gym: Gym, matchPercentage: Int, isSaved: Boolean, onSaveClick: () -> Unit) {
    Box(Modifier.fillMaxWidth().height(174.dp)) {
        GymPhoto(gym, Modifier.matchParentSize())
        FilledIconButton(
            onClick = onSaveClick,
            modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            )
        ) {
            Icon(if (isSaved) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                if (isSaved) "Remove from saved gyms" else "Save gym")
        }
        Surface(Modifier.align(Alignment.BottomStart).padding(12.dp),
            shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.primaryContainer) {
            Text("$matchPercentage% match", Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                style = MaterialTheme.typography.labelLarge)
        }
    }
}
