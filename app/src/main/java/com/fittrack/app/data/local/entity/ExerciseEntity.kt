package com.fittrack.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "exercises")
internal data class ExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long,
    val name: String,
    @ColumnInfo(name = "muscle_group") val muscleGroup: String?,
    val equipment: String?,
    @ColumnInfo(name = "exercise_type") val exerciseType: String?,
    val notes: String?,
    @ColumnInfo(name = "archived_at") val archivedAt: Long?,
)
