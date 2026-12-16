package com.fittrack.app.di

import com.fittrack.app.data.local.FitTrackDatabase
import com.fittrack.app.data.repository.RoomExerciseRepository
import com.fittrack.app.domain.repository.ExerciseRepository

internal class AppContainer(database: FitTrackDatabase) {
    val exerciseRepository: ExerciseRepository = RoomExerciseRepository(database.exerciseDao())
}
