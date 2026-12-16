package com.fittrack.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.fittrack.app.data.local.dao.ExerciseDao
import com.fittrack.app.data.local.entity.ExerciseEntity

@Database(entities = [ExerciseEntity::class], version = 1, exportSchema = true)
internal abstract class FitTrackDatabase : RoomDatabase() {
    abstract fun exerciseDao(): ExerciseDao

    companion object {
        fun open(context: Context, name: String): FitTrackDatabase =
            Room.databaseBuilder(context.applicationContext, FitTrackDatabase::class.java, name).build()
    }
}
