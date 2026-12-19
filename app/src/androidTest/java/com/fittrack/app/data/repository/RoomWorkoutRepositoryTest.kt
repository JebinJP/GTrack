package com.fittrack.app.data.repository

import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.fittrack.app.data.local.FitTrackDatabase
import com.fittrack.app.data.local.entity.WorkoutSetEntity
import com.fittrack.app.di.AppContainer
import com.fittrack.app.domain.repository.Problem
import com.fittrack.app.domain.repository.WorkoutException
import java.util.UUID
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class RoomWorkoutRepositoryTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val database = Room.inMemoryDatabaseBuilder(context, FitTrackDatabase::class.java).build()
    private val repo = AppContainer(database).workoutRepository

    @After
    fun close() = database.close()

    private suspend fun active() = repo.observeActiveWorkout().first()

    private suspend fun filled(): Long {
        val id = repo.startWorkout()
        repo.logSet(repo.addExercise(id, "Row"), 10, 20500)
        return id
    }

    private suspend fun reject(problem: Problem, action: suspend () -> Unit) {
        try {
            action()
            fail("Expected $problem")
        } catch (error: WorkoutException) {
            assertEquals(problem, error.problem)
        }
    }

    private suspend fun reopen(completed: Boolean) {
        val file = "test-${UUID.randomUUID()}.db"
        try {
            val first = FitTrackDatabase.open(context, file)
            val original = try {
                val writer = RoomWorkoutRepository(first)
                val id = writer.startWorkout()
                writer.logSet(writer.addExercise(id, "Row"), 3, 2001)
                if (completed) writer.finishWorkout(id)
                requireNotNull(if (completed) writer.observeWorkout(id).first() else writer.observeActiveWorkout().first())
            } finally {
                first.close()
            }
            val second = FitTrackDatabase.open(context, file)
            try {
                val reader = RoomWorkoutRepository(second)
                val restored = if (completed) reader.observeWorkout(original.id) else reader.observeActiveWorkout()
                assertEquals(original, restored.first())
            } finally {
                second.close()
            }
        } finally {
            context.deleteDatabase(file)
        }
    }

    @Test
    fun emptyDatabase() = runTest {
        assertNull(active())
        assertNull(repo.observeWorkout(100).first())
        assertTrue(repo.observeHistory().first().isEmpty())
    }

    @Test
    fun startAndResume() = runTest {
        val id = repo.startWorkout()
        assertEquals(id, repo.startWorkout())
        assertEquals(id, active()?.id)
    }

    @Test
    fun concurrentStart() = runTest {
        val ids = coroutineScope { List(4) { async { repo.startWorkout() } }.awaitAll() }
        assertEquals(1, ids.distinct().size)
    }

    @Test
    fun activeExcluded() = runTest {
        val id = filled()
        assertNull(repo.observeWorkout(id).first())
        assertTrue(repo.observeHistory().first().isEmpty())
    }

    @Test
    fun orphanRejected() = runTest {
        try {
            database.workoutDao().insert(WorkoutSetEntity(999, 1, 1, 0))
            fail("Foreign key missing")
        } catch (_: SQLiteConstraintException) {
            assertNull(active())
        }
    }

    @Test
    fun repeatedExerciseOrdered() = runTest {
        val id = repo.startWorkout()
        val ids = List(2) { repo.addExercise(id, "Row") }
        assertNotEquals(ids.first(), ids.last())
        assertEquals(ids, active()?.exercises?.map { it.id })
    }

    @Test
    fun setOrderingAndGrams() = runTest {
        val exercise = repo.addExercise(repo.startWorkout(), "Row")
        repo.logSet(exercise, 2, 20501)
        repo.logSet(exercise, 1, 0)
        val sets = requireNotNull(active()).exercises.single().sets
        assertEquals(listOf(1, 2), sets.map { it.setNumber })
        assertEquals(listOf(20501L, 0L), sets.map { it.weightGrams })
    }

    @Test
    fun suggestionsNormalized() = runTest {
        val id = repo.startWorkout()
        listOf("Row A", "Row B", " ROW   a ").forEach { repo.addExercise(id, it) }
        assertEquals(listOf("ROW a", "Row B"), repo.observeExerciseSuggestions("oW").first())
        assertTrue(repo.observeExerciseSuggestions("%").first().isEmpty())
    }

    @Test
    fun suggestionLimit() = runTest {
        val id = repo.startWorkout()
        repeat(7) { repo.addExercise(id, "Row $it") }
        assertEquals((6 downTo 2).map { "Row $it" }, repo.observeExerciseSuggestions("Row").first())
    }

    @Test
    fun removeEmptyOnly() = runTest {
        val id = filled()
        repo.removeEmptyExercise(repo.addExercise(id, "Empty"))
        val exercise = requireNotNull(active()).exercises.single()
        reject(Problem.HAS_SETS) { repo.removeEmptyExercise(exercise.id) }
    }

    @Test
    fun invalidInputs() = runTest {
        val id = repo.startWorkout()
        reject(Problem.NAME) { repo.addExercise(id, " ") }
        val exercise = repo.addExercise(id, "Row")
        reject(Problem.REPS) { repo.logSet(exercise, 0, 0) }
        reject(Problem.WEIGHT) { repo.logSet(exercise, 1, -1) }
        assertTrue(requireNotNull(active()).exercises.single().sets.isEmpty())
    }

    @Test
    fun incompleteRemainsActive() = runTest {
        val id = repo.startWorkout()
        reject(Problem.EMPTY) { repo.finishWorkout(id) }
        filled()
        repo.addExercise(id, "Empty")
        reject(Problem.EMPTY) { repo.finishWorkout(id) }
        assertEquals(id, active()?.id)
        assertTrue(repo.observeHistory().first().isEmpty())
    }

    @Test
    fun historyOrderAndTotals() = runTest {
        val first = filled()
        val secondExercise = repo.addExercise(first, "Press")
        repeat(2) { repo.logSet(secondExercise, 4, 5000) }
        repo.finishWorkout(first)
        val next = filled()
        repo.finishWorkout(next)
        val rows = repo.observeHistory().first()
        assertEquals(listOf(next, first), rows.map { it.id })
        assertEquals(2, rows.last().exerciseCount)
        assertEquals(3, rows.last().totalSets)
    }

    @Test
    fun finishedImmutable() = runTest {
        val id = filled()
        val exercise = requireNotNull(active()).exercises.single().id
        repo.finishWorkout(id)
        reject(Problem.FINISHED) { repo.finishWorkout(id) }
        reject(Problem.FINISHED) { repo.logSet(exercise, 1, 0) }
        reject(Problem.FINISHED) { repo.removeEmptyExercise(exercise) }
        reject(Problem.FINISHED) { repo.addExercise(id, "New") }
        assertNull(active())
    }

    @Test
    fun missingParents() = runTest {
        reject(Problem.MISSING) { repo.addExercise(999, "Row") }
        reject(Problem.MISSING) { repo.logSet(999, 1, 0) }
    }

    @Test
    fun activeReopens() = runTest {
        reopen(false)
    }

    @Test
    fun completedReopens() = runTest {
        reopen(true)
    }
}
