package com.alexandria.chalk

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
internal fun ProfileScreen(
    profile: TrainingProfile,
    update: ((TrainingProfile) -> TrainingProfile) -> Unit,
    search: () -> Unit,
    saved: () -> Unit,
    modifier: Modifier = Modifier
) {
    val type = MaterialTheme.typography
    fun toggle(option: String) {
        update { current ->
            val old = current.options
            current.copy(options = if (option in old) old - option else old + option)
        }
    }
    Column(modifier.fillMaxSize().imePadding()) {
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Your profile", style = type.displayMedium)
            Text("Changes save automatically on this device.", style = type.bodyMedium)
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                    Box(Modifier.size(62.dp), contentAlignment = Alignment.Center) {
                        if (profile.initials.isEmpty()) Icon(Icons.Outlined.Person, null)
                        else Text(profile.initials, style = type.headlineSmall)
                    }
                }
                OutlinedTextField(
                    value = profile.name, onValueChange = { if (it.length <= 40) update { current -> current.copy(name = it) } },
                    label = { Text("Display name") }, singleLine = true, modifier = Modifier.weight(1f),
                    shape = MaterialTheme.shapes.medium
                )
            }
            HorizontalDivider()
            Text("Preferred workouts", style = type.titleLarge)
            Text("Choose any you enjoy. You can change them for a single search.", style = type.bodySmall)
            OptionChips(workouts.map { it.first }, profile.options, ::toggle)
            Text("Must-haves", style = type.titleLarge)
            OptionChips(requiredAmenities, profile.options, ::toggle)
            HorizontalDivider()
            Text("Search limits", style = type.titleLarge)
            LimitMenu("Maximum day pass", profile.budget, listOf(10,15,20,25,30,40,50),
                { "$$it" }) { update { current -> current.copy(budget = it) } }
            LimitMenu("Search radius", profile.radius, listOf(1,2,3,5,10,20),
                { "$it mi" }) { update { current -> current.copy(radius = it) } }
            Text("Distances use the Austin demo data.", style = type.bodySmall)
            OutlinedButton(onClick = { update { TrainingProfile(name = it.name) } },
                modifier = Modifier.fillMaxWidth()) { Text("Reset search preferences") }
        }
        ChalkBottomNavigation(ChalkBottomNavItem.PROFILE, search, saved, {})
    }
}

@Composable
private fun OptionChips(options: List<String>, selected: Set<String>, toggle: (String) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { option ->
            FilterChip(
                selected = option in selected, onClick = { toggle(option) },
                label = { Text(option) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.secondary
                )
            )
        }
    }
}

@Composable
private fun LimitMenu(label: String, value: Int?, values: List<Int>,
                      format: (Int) -> String, change: (Int?) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium) {
            Text(label, Modifier.weight(1f))
            Text(value?.let(format) ?: "Any", style = MaterialTheme.typography.titleMedium)
        }
        DropdownMenu(expanded, { expanded = false }) {
            (listOf<Int?>(null) + values).forEach { option ->
                DropdownMenuItem(text = { Text(option?.let(format) ?: "Any") },
                    onClick = { change(option); expanded = false })
            }
        }
    }
}
