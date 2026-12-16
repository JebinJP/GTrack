package com.fittrack.app.domain.repository

import com.fittrack.app.domain.model.Exercise

internal interface ExerciseRepository {
    suspend fun insert(exercise: Exercise): Long
    suspend fun findById(id: Long): Exercise?
}
