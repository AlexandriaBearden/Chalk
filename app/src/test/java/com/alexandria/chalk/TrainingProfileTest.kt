package com.alexandria.chalk

import org.junit.Assert.*
import org.junit.Test

class TrainingProfileTest {
    private val gym = Gym("Gym", "Austin", 4.8, 2.0, 20, true, listOf("Strength"), listOf("Showers"))

    @Test fun limitsAreInclusiveAndIndependent() {
        assertTrue(TrainingProfile().accepts(gym))
        val profile = TrainingProfile(budget = 20, radius = 2)
        assertTrue(profile.accepts(gym))
        assertFalse(profile.accepts(gym.copy(dayPassPrice = 21)))
        assertFalse(profile.accepts(gym.copy(distanceMiles = 2.1)))
    }

    @Test fun initialsHandleSpacesAndEmptyNames() {
        assertEquals("MR", TrainingProfile(name = " mia   river ").initials)
        assertEquals("", TrainingProfile().initials)
    }
}
