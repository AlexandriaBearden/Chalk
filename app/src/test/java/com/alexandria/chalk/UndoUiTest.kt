package com.alexandria.chalk

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class UndoUiTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun swipeRemoveAndRestore() {
        with(compose) {
            val dao = (activity.application as ChalkApplication).database.savedGymDao()
            val gym = SavedGymEntity("Iron House Fitness", "Downtown Austin")
            runBlocking { dao.saveGym(gym) }
            onNodeWithText("Get Started").performClick()
            onNodeWithText("Saved").performClick()
            waitUntil(10000) { onAllNodesWithText(gym.name).fetchSemanticsNodes().isNotEmpty() }
            onNodeWithText(gym.name).performTouchInput { swipeLeft() }
            onNodeWithContentDescription("Remove ${gym.name} from saved gyms").performClick()
            waitUntil(10000) { onAllNodesWithText("Undo").fetchSemanticsNodes().isNotEmpty() }
            onNodeWithText("Undo").performClick()
            waitUntil(10000) { onAllNodesWithText(gym.name).fetchSemanticsNodes().isNotEmpty() }
            runBlocking { check(gym in dao.getAllSavedGyms().first()) }
        }
    }
}
