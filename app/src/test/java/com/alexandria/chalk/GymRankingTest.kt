package com.alexandria.chalk

import org.junit.Assert.assertEquals
import org.junit.Test

class GymRankingTest {
    private val gym = Gym("A", "Austin", 4.5, 1.0, 20, true,
        listOf("Strength"), listOf("Day Pass", "Showers"))

    @Test fun everyRequiredAmenityMustBePresent() {
        val gyms = listOf(gym, gym.copy(amenities = listOf("Day Pass")))
        assertEquals(listOf(gym to 3), rankGyms(gyms, setOf("Strength", "Day Pass", "Showers")))
    }

    @Test fun amenitiesAloneAreEnoughForAnAmenitySearch() {
        assertEquals(listOf(gym to 1), rankGyms(listOf(gym), setOf("Showers")))
    }

    @Test fun amenitiesCannotSubstituteForAWorkout() {
        assertEquals(emptyList<Pair<Gym, Int>>(), rankGyms(listOf(gym), setOf("Pilates", "Showers")))
    }

    @Test fun moreMatchesBeatRatingThenDistanceBreaksTies() {
        val both = gym.copy(workoutTypes = listOf("Strength", "Yoga"), rating = 4.0)
        val near = gym.copy(distanceMiles = 0.5)
        val bestRating = gym.copy(rating = 4.9)
        assertEquals(listOf(both, bestRating, near, gym),
            rankGyms(listOf(gym, near, bestRating, both), setOf("Yoga", "Strength")).map { it.first })
    }
}
