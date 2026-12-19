package com.fittrack.app.data.repository

import androidx.room.withTransaction
import com.fittrack.app.data.local.FitTrackDatabase
import com.fittrack.app.data.local.entity.ExerciseEntity
import com.fittrack.app.data.local.entity.WorkoutEntity
import com.fittrack.app.data.local.entity.WorkoutSetEntity
import com.fittrack.app.data.mapper.toDomain
import com.fittrack.app.domain.repository.Problem
import com.fittrack.app.domain.repository.WorkoutException
import com.fittrack.app.domain.repository.WorkoutRepository
import com.fittrack.app.domain.usecase.WorkoutInput
import java.time.Clock
import java.time.ZoneId
import java.util.Locale
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

internal class RoomWorkoutRepository(
    private val database: FitTrackDatabase,
    private val clock: Clock = Clock.systemUTC(),
) : WorkoutRepository {
    private val dao = database.workoutDao()

    override fun observeActiveWorkout() = dao.active().map { it?.toDomain() }
    override fun observeWorkout(id: Long) = dao.completed(id).map { it?.toDomain() }
    override fun observeHistory() = dao.history()

    override fun observeExerciseSuggestions(query: String) =
        if (query.isBlank()) flowOf(emptyList())
        else dao.suggestions(WorkoutInput.clean(query).lowercase(Locale.ROOT))

    private suspend fun requireActive(id: Long) {
        val workout = dao.workout(id) ?: throw WorkoutException(Problem.MISSING)
        if (workout.finishedAt != null) throw WorkoutException(Problem.FINISHED)
    }

    private suspend fun requireActiveParent(id: Long) {
        requireActive(dao.parentId(id) ?: throw WorkoutException(Problem.MISSING))
    }

    override suspend fun startWorkout() = database.withTransaction {
        dao.activeId() ?: dao.insert(WorkoutEntity(clock.millis(), ZoneId.systemDefault().id))
    }

    override suspend fun addExercise(workoutId: Long, name: String) = database.withTransaction {
        requireActive(workoutId)
        val display = WorkoutInput.name(name)
        dao.insert(ExerciseEntity(workoutId, display, display.lowercase(Locale.ROOT), dao.nextPosition(workoutId)))
    }

    override suspend fun removeEmptyExercise(exerciseId: Long) = database.withTransaction {
        requireActiveParent(exerciseId)
        if (dao.removeEmpty(exerciseId) != 1) throw WorkoutException(Problem.HAS_SETS)
    }

    override suspend fun logSet(exerciseId: Long, reps: Int, weightGrams: Long) = database.withTransaction {
        requireActiveParent(exerciseId)
        if (reps !in 1..1000) throw WorkoutException(Problem.REPS)
        if (weightGrams !in 0L..2_000_000L) throw WorkoutException(Problem.WEIGHT)
        dao.insert(WorkoutSetEntity(exerciseId, dao.nextSet(exerciseId), reps, weightGrams))
    }

    override suspend fun finishWorkout(workoutId: Long) = database.withTransaction {
        requireActive(workoutId)
        if (!dao.canFinish(workoutId)) throw WorkoutException(Problem.EMPTY)
        if (dao.finish(workoutId, clock.millis()) != 1) throw WorkoutException(Problem.FINISHED)
    }
}
