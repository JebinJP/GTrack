package com.fittrack.app.di

import com.fittrack.app.data.local.FitTrackDatabase
import com.fittrack.app.data.repository.RoomWorkoutRepository
import com.fittrack.app.domain.repository.WorkoutRepository

internal class AppContainer(database: FitTrackDatabase) {
    val workoutRepository: WorkoutRepository = RoomWorkoutRepository(database)
}
