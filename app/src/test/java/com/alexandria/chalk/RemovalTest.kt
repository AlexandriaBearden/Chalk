package com.alexandria.chalk

import androidx.compose.material3.SnackbarHostState
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.*
import org.junit.Test

class RemovalTest {
    private val first = SavedGymEntity("Iron House Fitness", "Downtown Austin")
    private val second = SavedGymEntity("Sol Wellness", "West Austin")
    private val rows = mutableSetOf(first, second)
    private val dao = object : SavedGymDao {
        override fun getAllSavedGyms() = flowOf(rows.toList())
        override suspend fun saveGym(gym: SavedGymEntity) { rows.add(gym) }
        override suspend fun deleteGym(gym: SavedGymEntity) { rows.remove(gym) }
    }

    @Test fun undoRestoresOnlyTheSelectedRemoval() = runBlocking {
        val host = SnackbarHostState()
        val job1 = launch(start = CoroutineStart.UNDISPATCHED) { removeWithUndo(dao, first, host) }
        val job2 = launch(start = CoroutineStart.UNDISPATCHED) { removeWithUndo(dao, second, host) }
        assertTrue(rows.isEmpty())
        assertEquals("Removed Iron House Fitness", host.currentSnackbarData!!.visuals.message)
        host.currentSnackbarData!!.performAction()
        job1.join()
        yield()
        assertEquals("Removed Sol Wellness", host.currentSnackbarData!!.visuals.message)
        host.currentSnackbarData!!.dismiss()
        job2.join()
        assertEquals(setOf(first), rows)
    }
}
