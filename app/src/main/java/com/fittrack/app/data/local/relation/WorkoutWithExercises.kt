package com.fittrack.app.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.fittrack.app.data.local.entity.ExerciseEntity
import com.fittrack.app.data.local.entity.WorkoutEntity
import com.fittrack.app.data.local.entity.WorkoutSetEntity

internal data class WorkoutWithExercises(
    @Embedded val workout: WorkoutEntity,
    @Relation(parentColumn = "id", entityColumn = "workout_id", entity = ExerciseEntity::class)
    val exercises: List<ExerciseWithSets>,
)

internal data class ExerciseWithSets(
    @Embedded val exercise: ExerciseEntity,
    @Relation(parentColumn = "id", entityColumn = "exercise_id")
    val sets: List<WorkoutSetEntity>,
)
