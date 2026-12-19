package com.fittrack.app.data.mapper

import com.fittrack.app.data.local.relation.WorkoutWithExercises
import com.fittrack.app.domain.model.Exercise
import com.fittrack.app.domain.model.Workout
import com.fittrack.app.domain.model.WorkoutSet

internal fun WorkoutWithExercises.toDomain() = Workout(
    workout.id,
    workout.startedAt,
    workout.finishedAt,
    workout.startZoneId,
    exercises.sortedBy { it.exercise.position }.map { row ->
        val exercise = row.exercise
        Exercise(
            exercise.id,
            exercise.name,
            exercise.position,
            row.sets.sortedBy { it.setNumber }.map {
                WorkoutSet(it.id, it.setNumber, it.reps, it.weightGrams)
            },
        )
    },
)
