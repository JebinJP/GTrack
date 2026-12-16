package com.fittrack.app.data.repository

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.fittrack.app.data.local.FitTrackDatabase
import com.fittrack.app.di.AppContainer
import com.fittrack.app.domain.model.Exercise
import com.fittrack.app.domain.repository.ExerciseRepository
import java.util.UUID
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RoomExerciseRepositoryTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private fun inMemoryTest(block: suspend (ExerciseRepository) -> Unit) = runTest {
        val database = Room.inMemoryDatabaseBuilder(context, FitTrackDatabase::class.java).build()
        try {
            block(AppContainer(database).exerciseRepository)
        } finally {
            database.close()
        }
    }

    @Test
    fun insertAndRetrieveExercise() = inMemoryTest { repository ->
        val exercise = Exercise(
            name = "Synthetic press",
            muscleGroup = "Chest",
            equipment = "Dumbbells",
            exerciseType = "Strength",
            notes = "Round-trip fixture",
            archivedAt = 1_700_000_000_123L,
        )
        val id = repository.insert(exercise)
        assertTrue(id > 0)
        assertEquals(exercise.copy(id = id), repository.findById(id))
    }

    @Test
    fun missingExerciseReturnsNull() = inMemoryTest { repository ->
        assertNull(repository.findById(1))
    }

    @Test
    fun insertGeneratesDistinctIds() = inMemoryTest { repository ->
        val first = repository.insert(Exercise(name = "Synthetic A"))
        val second = repository.insert(Exercise(name = "Synthetic B"))
        assertNotEquals(first, second)
        assertEquals("Synthetic A", repository.findById(first)?.name)
        assertEquals("Synthetic B", repository.findById(second)?.name)
    }

    @Test
    fun nullableFieldsSurviveRoundTrip() = inMemoryTest { repository ->
        val exercise = Exercise(name = "Synthetic row")
        val id = repository.insert(exercise)
        assertEquals(exercise.copy(id = id), repository.findById(id))
    }

    @Test
    fun exerciseSurvivesDatabaseReopen() = runTest {
        val name = "ft006-${UUID.randomUUID()}.db"
        val exercise = Exercise(name = "Synthetic squat")
        try {
            val original = FitTrackDatabase.open(context, name)
            val id = try {
                AppContainer(original).exerciseRepository.insert(exercise)
            } finally {
                original.close()
            }

            val reopened = FitTrackDatabase.open(context, name)
            try {
                val restored = AppContainer(reopened).exerciseRepository.findById(id)
                assertEquals(exercise.copy(id = id), restored)
            } finally {
                reopened.close()
            }
        } finally {
            context.deleteDatabase(name)
        }
    }
}
