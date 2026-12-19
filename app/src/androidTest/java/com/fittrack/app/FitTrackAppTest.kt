package com.fittrack.app

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Rule
import org.junit.Test

class FitTrackAppTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun dashboardShowsOnlyPlaceholderSummaries() {
        compose.onNodeWithText("FitTrack").assertIsDisplayed()
        compose.onNodeWithText("Welcome to FitTrack").assertIsDisplayed()
        for (summary in listOf("Workout summary", "Activity summary", "Sleep summary")) {
            compose.onNodeWithText(summary).performScrollTo().assertIsDisplayed()
        }
        compose.onAllNodesWithText("Placeholder · No data collected").assertCountEquals(3)
    }

    @Test
    fun activityRecreationRestoresSelectedProgressTab() {
        compose.onNodeWithText("Progress").performClick()
        compose.onNodeWithText("Progress").assertIsSelected()
        compose.onNodeWithText("Progress is coming soon").assertIsDisplayed()

        compose.activityRule.scenario.recreate()

        compose.onNodeWithText("Progress").assertIsSelected()
        compose.onNodeWithText("Progress is coming soon").assertIsDisplayed()
    }

    @Test
    fun tabsOpenTheirDestinationsAndReturnHome() {
        for (tab in listOf("Workout", "Schedule", "Progress", "Profile")) {
            compose.onNodeWithText(tab).performClick()
            compose.onNodeWithText(tab).assertIsSelected()
            val content = if (tab == "Workout") "Workout History" else "$tab is coming soon"
            compose.onNodeWithText(content).assertIsDisplayed()
        }
        compose.onNodeWithText("Home").performClick()
        compose.onNodeWithText("Welcome to FitTrack").assertIsDisplayed()
    }
}
