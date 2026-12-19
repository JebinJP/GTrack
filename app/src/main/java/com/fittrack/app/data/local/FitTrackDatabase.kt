package com.fittrack.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.fittrack.app.data.local.dao.WorkoutDao
import com.fittrack.app.data.local.entity.ExerciseEntity
import com.fittrack.app.data.local.entity.WorkoutEntity
import com.fittrack.app.data.local.entity.WorkoutSetEntity

@Database(entities = [WorkoutEntity::class, ExerciseEntity::class, WorkoutSetEntity::class], version = 1)
internal abstract class FitTrackDatabase : RoomDatabase() {
    abstract fun workoutDao(): WorkoutDao

    companion object {
        fun open(context: Context, name: String): FitTrackDatabase =
            Room.databaseBuilder(context.applicationContext, FitTrackDatabase::class.java, name).build()
    }
}
