package com.fittrack.app

import androidx.activity.compose.setContent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.room.Room
import com.fittrack.app.core.designsystem.FitTrackTheme
import com.fittrack.app.core.navigation.FitTrackApp
import com.fittrack.app.data.local.FitTrackDatabase
import com.fittrack.app.di.AppContainer
import org.junit.Rule
import org.junit.Test

class WorkoutFlowTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private fun visible(text: String) = compose.onNodeWithText(text).also {
        compose.waitUntil(10000) { compose.onAllNodesWithText(text).fetchSemanticsNodes().size == 1 }
        it.performScrollTo().assertIsDisplayed()
    }

    private fun back() = compose.runOnIdle { compose.activity.onBackPressedDispatcher.onBackPressed() }

    @Test
    fun completeWorkoutAndReviewSavedHistory() {
        val context = compose.activity.applicationContext
        val db = Room.inMemoryDatabaseBuilder(context, FitTrackDatabase::class.java).build()
        try {
            val repository = AppContainer(db).workoutRepository
            compose.activityRule.scenario.onActivity { activity ->
                activity.setContent { FitTrackTheme { FitTrackApp { repository } } }
            }
            compose.onNodeWithText("Workout").performClick()
            visible("Start Workout").performClick()
            visible("Exercise name").performTextReplacement("Test row")
            visible("Add exercise").performClick()
            for (number in 1..2) {
                visible("Reps").performTextReplacement("10")
                visible("Weight (kg)").performTextReplacement("20.5")
                visible("Log set").performClick()
                visible("Set $number · 10 reps · 20.5 kg")
            }
            visible("Finish Workout").performClick()
            visible("Workout details")
            visible("Set 2 · 10 reps · 20.5 kg")
            back()
            visible("Workout History").performClick()
            visible("Exercises: 1 · Sets: 2").performClick()
            visible("Workout details")
            visible("Test row")
            visible("Set 1 · 10 reps · 20.5 kg")
            visible("Set 2 · 10 reps · 20.5 kg")
            back()
            compose.onNodeWithText("Home").performClick()
            compose.waitForIdle()
        } finally {
            db.close()
        }
    }
}
