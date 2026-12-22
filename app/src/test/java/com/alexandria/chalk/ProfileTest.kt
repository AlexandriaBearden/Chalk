package com.alexandria.chalk

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ProfileTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun profileRoundTrip() {
        with(compose) {
            onNodeWithText("Get Started").performClick()
            onNodeWithText("Profile").performClick()
            onNodeWithText("Display name").performTextInput("Mia River")
            onNodeWithText("MR").assertExists()
            onNodeWithText("Strength").performScrollTo().performClick()
            onNodeWithText("Showers").performScrollTo().performClick()
            onNodeWithText("Maximum day pass").performScrollTo().performClick()
            onNodeWithText("$20").performClick()
            onNodeWithText("Search radius").performScrollTo().performClick()
            onNodeWithText("2 mi").performClick()
            waitForIdle()
            assertEquals("Mia River", ProfileStore(activity).load().name)
            onNodeWithText("Strength").assertIsSelected()
            activityRule.scenario.recreate()
            waitForIdle()
            val expected = TrainingProfile("Mia River", setOf("Strength", "Showers"), 20, 2)
            assertEquals(expected, ProfileStore(activity).load())
            onNodeWithText("Search").performClick()
            onNodeWithText("Strength").assertIsSelected().performClick()
            assertEquals(expected, ProfileStore(activity).load())
            onNodeWithText("Saved").performClick()
            onNodeWithText("Profile").performClick()
            onNodeWithText("Reset search preferences").performScrollTo().performClick()
            assertEquals(TrainingProfile(name = "Mia River"), ProfileStore(activity).load())
        }
    }
}
