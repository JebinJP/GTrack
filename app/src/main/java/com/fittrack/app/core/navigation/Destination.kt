package com.fittrack.app.core.navigation

import com.fittrack.app.R

internal enum class Destination(val label: Int, val icon: Int) {
    Home(R.string.home, R.drawable.home),
    Workout(R.string.workout, R.drawable.workout),
    Schedule(R.string.schedule, R.drawable.schedule),
    Progress(R.string.progress, R.drawable.progress),
    Profile(R.string.profile, R.drawable.profile),
    ;

    companion object {
        fun selected(route: String?): Destination? =
            route?.let { name -> entries.firstOrNull { it.name == name.substringBefore('/') } ?: Home }
    }
}
