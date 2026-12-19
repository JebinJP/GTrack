package com.fittrack.app.domain.model

internal data class Workout(
    val id: Long,
    val startedAt: Long,
    val finishedAt: Long?,
    val startZoneId: String,
    val exercises: List<Exercise>,
)

internal data class WorkoutSummary(
    val id: Long,
    val startedAt: Long,
    val startZoneId: String,
    val exerciseCount: Int,
    val totalSets: Int,
)
