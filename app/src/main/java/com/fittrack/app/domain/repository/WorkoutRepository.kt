package com.fittrack.app.domain.repository

import com.fittrack.app.domain.model.Workout
import com.fittrack.app.domain.model.WorkoutSummary
import kotlinx.coroutines.flow.Flow

internal interface WorkoutRepository {
    fun observeActiveWorkout(): Flow<Workout?>
    fun observeHistory(): Flow<List<WorkoutSummary>>
    fun observeWorkout(id: Long): Flow<Workout?>
    fun observeExerciseSuggestions(query: String): Flow<List<String>>
    suspend fun startWorkout(): Long
    suspend fun addExercise(workoutId: Long, name: String): Long
    suspend fun removeEmptyExercise(exerciseId: Long)
    suspend fun logSet(exerciseId: Long, reps: Int, weightGrams: Long): Long
    suspend fun finishWorkout(workoutId: Long)
}

internal enum class Problem {
    NAME, REPS, WEIGHT, EMPTY, MISSING, FINISHED, HAS_SETS, STORAGE
}

internal class WorkoutException(val problem: Problem) : IllegalStateException(problem.name)
