package com.alexandria.chalk

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@Composable
internal fun SwipeSavedGym(
    gym: Gym,
    modifier: Modifier = Modifier,
    open: Boolean,
    reveal: (Boolean) -> Unit,
    onRemove: () -> Unit,
    onClick: () -> Unit
) {
    val width = 76.dp
    val travel = with(LocalDensity.current) { width.toPx() }
    var drag by remember { mutableStateOf<Float?>(null) }
    val progress by animateFloatAsState(drag ?: if (open) 1f else 0f, label = "Reveal trash")
    val label = "Remove ${gym.name} from saved gyms"
    Box(modifier.fillMaxWidth().clipToBounds()) {
        if (open || progress > 0f) {
            FilledIconButton(
                onClick = { if (open) onRemove() },
                modifier = Modifier.align(Alignment.CenterEnd).padding(end = 8.dp).size(52.dp),
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            ) { Icon(Icons.Outlined.Delete, label) }
        }
        Box(
            Modifier.absoluteOffset { IntOffset(-(progress * travel).roundToInt(), 0) }
                .semantics {
                    customActions = listOf(CustomAccessibilityAction(
                        if (open) "Hide remove button" else "Show remove button"
                    ) { reveal(!open); true })
                }
                .draggable(
                    orientation = Orientation.Horizontal,
                    state = rememberDraggableState { delta ->
                        drag = ((drag ?: progress) - delta / travel).coerceIn(0f, 1f)
                    },
                    onDragStopped = { velocity ->
                        reveal(when {
                            velocity < -travel * 4 -> true
                            velocity > travel * 4 -> false
                            else -> (drag ?: progress) >= 0.45f
                        })
                        drag = null
                    }
                )
        ) {
            SavedGymCard(gym) { if (open) reveal(false) else onClick() }
        }
    }
}
