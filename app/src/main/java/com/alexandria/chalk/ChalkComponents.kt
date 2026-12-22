package com.alexandria.chalk

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.alexandria.chalk.ui.theme.PowderBlue

@Composable
internal fun ScreenTransition(screen: ChalkScreen, content: @Composable (ChalkScreen) -> Unit) {
    AnimatedContent(
        targetState = screen,
        modifier = Modifier.fillMaxSize(),
        label = "Chalk navigation",
        transitionSpec = {
            val direction = when {
                targetState == ChalkScreen.DETAILS -> 1
                initialState == ChalkScreen.DETAILS -> -1
                targetState == ChalkScreen.RESULTS -> 1
                initialState == ChalkScreen.RESULTS -> -1
                else -> 0
            }
            (fadeIn(tween(190, 40)) + slideInHorizontally(tween(230)) { direction * it / 12 })
                .togetherWith(fadeOut(tween(130)) + slideOutHorizontally(tween(160)) { -direction * it / 16 })
        }
    ) { target -> content(target) }
}

@Composable
internal fun RemovalMessage(host: SnackbarHostState, screen: ChalkScreen) {
    val clearance = when (screen) {
        ChalkScreen.HOME, ChalkScreen.PROFILE, ChalkScreen.SAVED, ChalkScreen.DETAILS -> 84.dp
        else -> 0.dp
    }
    SnackbarHost(host, Modifier.padding(bottom = clearance)) { data ->
        Snackbar(
            snackbarData = data,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            shape = MaterialTheme.shapes.medium,
            containerColor = MaterialTheme.colorScheme.onSurface,
            contentColor = MaterialTheme.colorScheme.surface,
            actionColor = PowderBlue
        )
    }
}

internal suspend fun removeWithUndo(dao: SavedGymDao, gym: SavedGymEntity, host: SnackbarHostState) {
    dao.deleteGym(gym)
    val result = host.showSnackbar(
        message = "Removed ${gym.name}",
        actionLabel = "Undo",
        duration = SnackbarDuration.Long
    )
    if (result == SnackbarResult.ActionPerformed) dao.saveGym(gym)
}

@Composable
internal fun BackButton(onBack: () -> Unit) {
    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Back") }
}

@Composable
internal fun BookmarkButton(saved: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(if (saved) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
            if (saved) "Remove from saved gyms" else "Save gym",
            tint = if (saved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
internal fun SavedGymCard(gym: Gym, onClick: () -> Unit) {
    val type = MaterialTheme.typography
    val colors = MaterialTheme.colorScheme
    OutlinedCard(
        onClick = onClick, modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.outlinedCardColors(containerColor = colors.surface)
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            GymPhoto(gym, Modifier.size(width = 88.dp, height = 110.dp).clip(MaterialTheme.shapes.medium))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(gym.name, style = type.titleMedium)
                Text("${gym.location} · ${gym.distanceMiles} mi", style = type.bodySmall)
                Text("★ ${gym.rating} · " + if (gym.isOpen) "Open now" else "Closed", style = type.bodySmall)
                Surface(shape = MaterialTheme.shapes.small, color = colors.primaryContainer) {
                    Text("$${gym.dayPassPrice} day pass", Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        style = type.labelLarge)
                }
            }
        }
    }
}
