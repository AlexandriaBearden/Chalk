package com.alexandria.chalk

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.unit.dp

internal val workouts = listOf(
    "Strength" to Icons.Outlined.FitnessCenter,
    "Cardio" to Icons.Outlined.DirectionsRun,
    "Pilates" to Icons.Outlined.SportsGymnastics,
    "CrossFit" to Icons.Outlined.SportsHandball,
    "Yoga" to Icons.Outlined.SelfImprovement,
    "Group Classes" to Icons.Outlined.Groups
)

@Composable
fun ChalkHomeScreen(
    destination: String,
    selected: Set<String>,
    onDestinationChange: (String) -> Unit,
    onSelectionChange: (Set<String>) -> Unit,
    onFindGyms: () -> Unit,
    onSavedGymsClick: () -> Unit,
    onProfileClick: () -> Unit,
    limits: String,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    fun toggle(name: String) {
        onSelectionChange(if (name in selected) selected - name else selected + name)
    }
    Column(modifier.fillMaxSize().imePadding()) {
        Column(Modifier.weight(1f).padding(horizontal = 20.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth().padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Text("Chalk", Modifier.weight(1f), style = type.displayLarge)

            }
            Text("Where are you training?", style = type.headlineLarge)
            OutlinedTextField(
                value = destination, onValueChange = onDestinationChange,
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                label = { Text("Destination") }, placeholder = { Text("Austin, TX") },
                leadingIcon = { Icon(Icons.Outlined.LocationOn, null) },
                trailingIcon = {
                    if (destination.isNotEmpty()) IconButton({ onDestinationChange("") }) {
                        Icon(Icons.Outlined.Close, "Clear destination")
                    }
                },
                shape = MaterialTheme.shapes.medium
            )
            Text("Workout", style = type.titleLarge)
            workouts.chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                    pair.forEach { (name, icon) ->
                        val active = name in selected
                        OutlinedCard(
                            onClick = { toggle(name) },
                            modifier = Modifier.weight(1f).fillMaxHeight()
                                .semantics { this.selected = active },
                            colors = CardDefaults.outlinedCardColors(
                                containerColor = if (active) colors.primaryContainer else colors.surface
                            )
                        ) {
                            Box(Modifier.fillMaxWidth().padding(8.dp)) {
                                Column(Modifier.align(Alignment.Center),
                                    horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(icon, null, Modifier.size(30.dp))
                                    Text(name, style = type.bodyLarge)
                                }
                                if (active) Icon(Icons.Outlined.CheckCircle, null,
                                    Modifier.align(Alignment.TopEnd).size(18.dp), tint = colors.primary)
                            }
                        }
                    }
                }
            }
            Text("Must-haves", style = type.titleLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                requiredAmenities.forEach { name ->
                    FilterChip(
                        selected = name in selected, onClick = { toggle(name) },
                        label = { Text(name) }, modifier = Modifier.weight(1f),
                        leadingIcon = {
                            if (name in selected) Icon(Icons.Outlined.Check, null)
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.primaryContainer
                        )
                    )
                }
            }
            if (limits.isNotEmpty()) {
                TextButton(onClick = onProfileClick) { Text("$limits · Edit limits") }
            }
            Text("Demo · Austin sample gyms only", style = type.bodySmall)
        }
        Button(
            onClick = onFindGyms, enabled = destination.isNotBlank() && (selected.isNotEmpty() || limits.isNotEmpty()),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp).heightIn(min = 52.dp),
            shape = MaterialTheme.shapes.medium
        ) {
            Text("Find gyms")
        }
        ChalkBottomNavigation(ChalkBottomNavItem.SEARCH, {}, onSavedGymsClick, onProfileClick)
    }
}
