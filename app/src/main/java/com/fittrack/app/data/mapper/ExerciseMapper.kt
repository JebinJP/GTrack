package com.fittrack.app.data.mapper

import com.fittrack.app.data.local.entity.ExerciseEntity
import com.fittrack.app.domain.model.Exercise

internal fun Exercise.toEntity() = ExerciseEntity(
    id = id,
    name = name,
    muscleGroup = muscleGroup,
    equipment = equipment,
    exerciseType = exerciseType,
    notes = notes,
    archivedAt = archivedAt,
)

internal fun ExerciseEntity.toDomain() = Exercise(
    id = id,
    name = name,
    muscleGroup = muscleGroup,
    equipment = equipment,
    exerciseType = exerciseType,
    notes = notes,
    archivedAt = archivedAt,
)
