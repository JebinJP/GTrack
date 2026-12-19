package com.fittrack.app.core.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DestinationTest {
    @Test
    fun noTabIsSelectedWhileNavigationInitializes() {
        assertNull(Destination.selected(null))
    }

    @Test
    fun unknownRouteFallsBackToHome() {
        assertEquals(Destination.Home, Destination.selected("unknown"))
    }

    @Test
    fun restoredRouteSelectsItsOwnTab() {
        assertEquals(Destination.Home, Destination.selected("Home"))
        assertEquals(Destination.Workout, Destination.selected("Workout"))
        assertEquals(Destination.Workout, Destination.selected("Workout/detail/{id}"))
        assertEquals(Destination.Workout, Destination.selected("Workout/active"))
        assertEquals(Destination.Schedule, Destination.selected("Schedule"))
        assertEquals(Destination.Progress, Destination.selected("Progress"))
        assertEquals(Destination.Profile, Destination.selected("Profile"))
    }
}
