package com.fittrack.app.core.navigation

import org.junit.Assert.assertEquals
import org.junit.Test

class DestinationTest {
    @Test
    fun homeIsSelectedBeforeNavigationAndForUnknownRoutes() {
        assertEquals(Destination.Home, Destination.selected(null))
        assertEquals(Destination.Home, Destination.selected("unknown"))
    }

    @Test
    fun restoredRouteSelectsItsOwnTab() {
        assertEquals(Destination.Workout, Destination.selected("Workout"))
        assertEquals(Destination.Schedule, Destination.selected("Schedule"))
        assertEquals(Destination.Progress, Destination.selected("Progress"))
        assertEquals(Destination.Profile, Destination.selected("Profile"))
    }
}
