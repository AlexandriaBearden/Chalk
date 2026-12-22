package com.alexandria.chalk

data class Gym(
    val name: String,
    val location: String,

    val rating: Double,
    val distanceMiles: Double,

    val dayPassPrice: Int,
    val isOpen: Boolean,

    val workoutTypes: List<String>,
    val amenities: List<String>,
    internal val area: AustinArea? = null
)

internal val requiredAmenities = listOf("Day Pass", "Showers")

internal fun rankGyms(gyms: List<Gym>, selected: Set<String>): List<Pair<Gym, Int>> {
    val required = selected.intersect(requiredAmenities.toSet())
    val workouts = selected - required
    return gyms.mapNotNull { gym ->
        if (!gym.amenities.containsAll(required)) return@mapNotNull null
        val matches = workouts.count { it in gym.workoutTypes }
        if (workouts.isNotEmpty() && matches == 0) return@mapNotNull null
        gym to (matches + required.size)
    }.sortedWith(
        compareByDescending<Pair<Gym, Int>> { it.second }
            .thenByDescending { it.first.rating }
            .thenBy { it.first.distanceMiles }
    )
}
