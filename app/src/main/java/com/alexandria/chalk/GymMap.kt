package com.alexandria.chalk

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.*
import kotlin.math.roundToInt

@Composable
internal fun MapSwitch(map: Boolean, change: (Boolean) -> Unit) {
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp)) {
        listOf("List", "Map").forEachIndexed { i, label ->
            SegmentedButton(
                selected = map == (i == 1), onClick = { change(i == 1) },
                shape = SegmentedButtonDefaults.itemShape(i, 2)
            ) { Text(label) }
        }
    }
}

@Composable
private fun AustinMap(gyms: List<Gym>, active: Gym, modifier: Modifier, choose: ((String) -> Unit)? = null) {
    val image = ImageBitmap.imageResource(R.drawable.austin)
    val interactive = choose != null
    var zoom by remember { mutableFloatStateOf(if (interactive) 1f else 3f) }
    var center by remember {
        mutableStateOf(if (interactive) Offset(.5f,.5f) else Offset(active.area!!.x, active.area.y))
    }
    BoxWithConstraints(modifier.clip(MaterialTheme.shapes.large)) {
        val w = constraints.maxWidth.toFloat()
        val h = constraints.maxHeight.toFloat()
        val base = maxOf(w / image.width, h / image.height)
        val dw = image.width * base * zoom
        val dh = image.height * base * zoom
        val left = (w / 2 - dw * center.x).coerceIn(minOf(0f, w - dw), 0f)
        val top = (h / 2 - dh * center.y).coerceIn(minOf(0f, h - dh), 0f)
        Canvas(Modifier.matchParentSize().then(if (!interactive) Modifier else Modifier.pointerInput(w,h) {
            detectTransformGestures { focus, pan, scale, _ ->
                val old = zoom
                zoom = (old * scale).coerceIn(1f, 4f)
                fun move(c: Float, span: Float, viewport: Float, touch: Float, shift: Float): Float {
                    val half = (viewport / (2 * span * zoom)).coerceAtMost(.5f)
                    val anchor = (touch - viewport/2) / span
                    return (c + anchor / old - anchor / zoom - shift / (span * zoom))
                        .coerceIn(half, 1f-half)
                }
                center = Offset(move(center.x,image.width*base,w,focus.x,pan.x),
                    move(center.y,image.height*base,h,focus.y,pan.y))
            }
        })) {
            drawImage(image, dstOffset = IntOffset(left.roundToInt(),top.roundToInt()),
                dstSize = IntSize(dw.roundToInt(), dh.roundToInt()))
        }
        gyms.forEach { gym ->
            val area = gym.area ?: return@forEach
            val pin = Modifier.absoluteOffset {
                IntOffset((left + area.x * dw).roundToInt() - 24.dp.roundToPx(),
                    (top + area.y * dh).roundToInt() - 42.dp.roundToPx())
            }.size(48.dp)
            if (choose == null) {
                Icon(Icons.Filled.LocationOn, gym.name, pin, tint = Color(0xff315971))
            } else {
                FilledIconButton(
                    modifier = pin, onClick = { choose(gym.name) },
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = if (active == gym) Color(0xff315971) else Color.White,
                        contentColor = if (active == gym) Color.White else Color(0xff315971)
                    )
                ) { Icon(Icons.Filled.LocationOn, "Show ${gym.name}") }
            }
        }
        if (interactive) {
            FilledTonalButton(
                modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
                onClick = { zoom = 1f; center = Offset(.5f,.5f) }
            ) { Text("Reset view") }
        }
        Surface(Modifier.align(Alignment.BottomStart), color = Color.White.copy(alpha = .9f)) {
            Text("Demo pins · US Census TIGER/Line 2024", Modifier.padding(5.dp),
                style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
internal fun GymMapResults(gyms: List<Gym>, selected: String?, choose: (String) -> Unit, open: (Gym) -> Unit) {
    val gym = gyms.firstOrNull { it.name == selected } ?: gyms.first()
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AustinMap(gyms, gym, Modifier.fillMaxWidth().weight(1f), choose)
        OutlinedCard(onClick = { open(gym) }, modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                GymPhoto(gym, Modifier.size(68.dp).clip(MaterialTheme.shapes.medium))
                Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                    Text(gym.name, style = MaterialTheme.typography.titleMedium)
                    Text(gym.location, style = MaterialTheme.typography.bodySmall)
                    Text("$${gym.dayPassPrice} day pass · View details", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
        gym.area?.let { Directions(it) }
    }
}

@Composable
internal fun GymLocation(gym: Gym) {
    val area = gym.area ?: return
    Column(Modifier.padding(top = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(gym.location, style = MaterialTheme.typography.titleLarge)
        AustinMap(listOf(gym), gym, Modifier.fillMaxWidth().height(176.dp))
        Directions(area)
    }
}

@Composable
private fun Directions(area: AustinArea) {
    val context = LocalContext.current
    var confirm by remember(area) { mutableStateOf(false) }
    Button(onClick = { confirm = true }, modifier = Modifier.fillMaxWidth()) {
        Text("Directions · Demo")
    }
    if (confirm) AlertDialog(
        onDismissRequest = { confirm = false },
        title = { Text("Directions to a nearby landmark") },
        text = { Text("This gym is fictional. Google Maps will show a route to ${area.landmark}, Austin, TX. You can choose your starting point there.") },
        confirmButton = {
            TextButton(onClick = {
                confirm = false
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(area.directionsUrl)))
                } catch (_: ActivityNotFoundException) {
                    Toast.makeText(context, "No maps app or browser available", Toast.LENGTH_LONG).show()
                }
            }) { Text("Open Google Maps") }
        },
        dismissButton = { TextButton(onClick = { confirm = false }) { Text("Cancel") } }
    )
}
