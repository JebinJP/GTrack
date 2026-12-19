package com.fittrack.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workouts")
internal data class WorkoutEntity(
    @ColumnInfo(name = "started_at") val startedAt: Long,
    @ColumnInfo(name = "start_zone_id") val startZoneId: String,
    @ColumnInfo(name = "finished_at") val finishedAt: Long? = null,
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
)
