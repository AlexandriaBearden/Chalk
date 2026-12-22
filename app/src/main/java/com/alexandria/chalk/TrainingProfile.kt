package com.alexandria.chalk

import android.content.Context

internal data class TrainingProfile(
    val name: String = "",
    val options: Set<String> = emptySet(),
    val budget: Int? = null,
    val radius: Int? = null
) {
    val initials: String get() = name.trim().split(Regex("\\s+"))
        .filter { it.isNotEmpty() }.take(2)
        .joinToString("") { it.substring(0, it.offsetByCodePoints(0, 1)) }.uppercase()

    fun accepts(gym: Gym): Boolean =
        (budget == null || gym.dayPassPrice <= budget) &&
        (radius == null || gym.distanceMiles <= radius)

    val limits: String get() = listOfNotNull(
        budget?.let { "Up to $$it" }, radius?.let { "Within $it mi" }
    ).joinToString(" · ")
}

internal class ProfileStore(context: Context) {
    private val prefs = context.getSharedPreferences("training_profile", Context.MODE_PRIVATE)

    fun load() = TrainingProfile(
        name = prefs.getString("name", "").orEmpty(),
        options = prefs.getStringSet("options", null).orEmpty().toSet(),
        budget = prefs.getInt("budget", 0).takeIf { it > 0 },
        radius = prefs.getInt("radius", 0).takeIf { it > 0 }
    )

    fun save(profile: TrainingProfile) {
        prefs.edit()
            .putString("name", profile.name)
            .putStringSet("options", profile.options)
            .putInt("budget", profile.budget ?: 0)
            .putInt("radius", profile.radius ?: 0)
            .apply()
    }
}
