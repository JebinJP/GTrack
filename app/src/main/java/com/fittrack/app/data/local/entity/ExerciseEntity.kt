package com.fittrack.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "exercises",
    foreignKeys = [ForeignKey(WorkoutEntity::class, ["id"], ["workout_id"], onDelete = ForeignKey.RESTRICT)],
    indices = [Index("workout_id", "position", unique = true), Index("normalized_name")],
)
internal data class ExerciseEntity(
    @ColumnInfo(name = "workout_id") val workoutId: Long,
    val name: String,
    @ColumnInfo(name = "normalized_name") val normalizedName: String,
    val position: Int,
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
)
