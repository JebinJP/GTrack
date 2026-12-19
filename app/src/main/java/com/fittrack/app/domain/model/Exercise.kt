package com.fittrack.app.domain.model

internal data class Exercise(
    val id: Long,
    val name: String,
    val position: Int,
    val sets: List<WorkoutSet>,
)

internal data class WorkoutSet(val id: Long, val setNumber: Int, val reps: Int, val weightGrams: Long)
