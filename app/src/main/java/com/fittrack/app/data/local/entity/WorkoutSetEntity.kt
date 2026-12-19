package com.fittrack.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "workout_sets",
    foreignKeys = [ForeignKey(ExerciseEntity::class, ["id"], ["exercise_id"], onDelete = ForeignKey.RESTRICT)],
    indices = [Index("exercise_id", "set_number", unique = true)],
)
internal data class WorkoutSetEntity(
    @ColumnInfo(name = "exercise_id") val exerciseId: Long,
    @ColumnInfo(name = "set_number") val setNumber: Int,
    val reps: Int,
    @ColumnInfo(name = "weight_grams") val weightGrams: Long,
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
)
