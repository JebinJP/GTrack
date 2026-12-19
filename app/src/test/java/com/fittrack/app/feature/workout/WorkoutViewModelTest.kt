package com.fittrack.app.feature.workout

import com.fittrack.app.domain.model.Workout
import com.fittrack.app.domain.model.WorkoutSummary
import com.fittrack.app.domain.repository.Problem
import com.fittrack.app.domain.repository.WorkoutException
import com.fittrack.app.domain.repository.WorkoutRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WorkoutViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val repository = FakeRepository()
    private lateinit var model: WorkoutViewModel
    private val state get() = model.state.value
    private fun drain() = dispatcher.scheduler.runCurrent()

    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)
        model = WorkoutViewModel(repository)
        drain()
    }

    @After
    fun reset() = Dispatchers.resetMain()

    @Test
    fun startOnceDuringDoubleTap() {
        model.start()
        model.start()
        drain()
        assertEquals(1, repository.starts)
        assertEquals(1L, state.workout?.id)
    }

    @Test
    fun resumeFromStorage() {
        assertEquals(1L, WorkoutViewModel(repository).also { drain() }.state.value.workout?.id)
        assertEquals(0, repository.starts)
    }

    @Test
    fun addNormalizesAndClears() {
        model.changeName(" Row  A ")
        drain()
        assertEquals(listOf("Row A"), state.suggestions)
        model.add()
        drain()
        assertEquals("Row A", repository.name)
        assertEquals("", state.name)
        assertEquals(emptyList<String>(), state.suggestions)
    }

    @Test
    fun blankDoesNotWrite() {
        model.add()
        drain()
        assertEquals(Problem.NAME, state.error)
        assertNull(repository.name)
    }

    @Test
    fun logClearsOnlySubmittedFields() {
        model.edit(1, SetInput("10", "20.5"))
        model.edit(2, SetInput("3"))
        model.log(1)
        drain()
        assertEquals(10 to 20500L, repository.logged)
        assertEquals(mapOf(2L to SetInput("3")), state.inputs)
    }

    @Test
    fun invalidRetainsFields() {
        model.edit(1, SetInput("0", "20"))
        model.log(1)
        drain()
        assertEquals(Problem.REPS, state.error)
        assertEquals("20", state.inputs[1L]?.kg)
        assertNull(repository.logged)
    }

    @Test
    fun writeFailureAllowsRetry() {
        repository.fail = true
        model.changeName("Row")
        model.add()
        drain()
        assertEquals(Problem.STORAGE, state.error)
        assertEquals("Row", state.name)
        repository.fail = false
        model.add()
        drain()
        assertNull(state.error)
    }

    @Test
    fun incompleteFinishStaysActive() {
        model.finish()
        drain()
        assertEquals(Problem.EMPTY, state.error)
        assertNull(state.finishedId)
    }

    @Test
    fun successfulFinishEmitsOnce() {
        repository.logged = 1 to 0L
        model.finish()
        drain()
        assertEquals(1L, state.finishedId)
        model.consumed()
        assertNull(state.finishedId)
    }

    @Test
    fun historyAndDetailLoad() = runTest {
        val history = HistoryViewModel(repository).state.first { !it.loading }
        val id = requireNotNull(history.data).single().id
        assertEquals(2L, DetailViewModel(repository, id).state.first { !it.loading }.data?.finishedAt)
    }
}

private class FakeRepository : WorkoutRepository {
    private val workout = Workout(1, 1, null, "UTC", emptyList())
    var starts = 0
    var fail = false
    var name: String? = null
    var logged: Pair<Int, Long>? = null

    override fun observeActiveWorkout() = flowOf(workout)
    override fun observeHistory() = flowOf(listOf(WorkoutSummary(1, 1, "UTC", 1, 1)))
    override fun observeWorkout(id: Long) = flowOf(workout.copy(id = id, finishedAt = 2))
    override fun observeExerciseSuggestions(query: String) = flowOf(listOf("Row A"))
    override suspend fun startWorkout(): Long {
        starts++
        return 1
    }

    override suspend fun addExercise(workoutId: Long, name: String): Long {
        check(!fail)
        this.name = name
        return 1
    }

    override suspend fun removeEmptyExercise(exerciseId: Long) = Unit

    override suspend fun logSet(exerciseId: Long, reps: Int, weightGrams: Long): Long {
        logged = reps to weightGrams
        return 1
    }

    override suspend fun finishWorkout(workoutId: Long) {
        if (logged == null) throw WorkoutException(Problem.EMPTY)
    }
}
