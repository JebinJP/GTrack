package com.fittrack.app.domain.model

/** An id of zero denotes a new exercise. archivedAt is UTC epoch milliseconds. */
internal data class Exercise(
    val name: String,
    val id: Long = 0,
    val muscleGroup: String? = null,
    val equipment: String? = null,
    val exerciseType: String? = null,
    val notes: String? = null,
    val archivedAt: Long? = null,
)
