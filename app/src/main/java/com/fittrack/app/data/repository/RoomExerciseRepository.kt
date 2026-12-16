package com.fittrack.app.data.repository

import com.fittrack.app.data.local.dao.ExerciseDao
import com.fittrack.app.data.mapper.toDomain
import com.fittrack.app.data.mapper.toEntity
import com.fittrack.app.domain.model.Exercise
import com.fittrack.app.domain.repository.ExerciseRepository

internal class RoomExerciseRepository(private val dao: ExerciseDao) : ExerciseRepository {
    override suspend fun insert(exercise: Exercise): Long = dao.insert(exercise.toEntity())

    override suspend fun findById(id: Long): Exercise? = dao.findById(id)?.toDomain()
}
