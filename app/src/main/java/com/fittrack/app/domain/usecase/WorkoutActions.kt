package com.fittrack.app.domain.usecase

import com.fittrack.app.domain.repository.Problem
import com.fittrack.app.domain.repository.WorkoutException
import com.fittrack.app.domain.repository.WorkoutRepository
import java.text.DecimalFormatSymbols
import java.util.Locale

internal object WorkoutInput {
    private val spaces = Regex("[\\s\\p{Z}]+")
    private val weightPattern = Regex("[0-9]+(?:\\.[0-9]{1,3})?")

    fun clean(text: String) = text.trim().replace(spaces, " ")

    fun name(text: String) = clean(text).also {
        if (it.length !in 1..100) throw WorkoutException(Problem.NAME)
    }

    fun reps(text: String): Int = text.trim().takeIf { it.all { c -> c in '0'..'9' } }
        ?.toIntOrNull()?.takeIf { it in 1..1000 } ?: throw WorkoutException(Problem.REPS)

    fun grams(text: String, locale: Locale = Locale.getDefault()): Long {
        val separator = DecimalFormatSymbols.getInstance(locale).decimalSeparator
        val value = text.trim().replace(separator, '.')
        if (value.length > 32 || !weightPattern.matches(value)) throw WorkoutException(Problem.WEIGHT)
        val kg = value.toBigDecimal()
        if (kg > 2000.toBigDecimal()) throw WorkoutException(Problem.WEIGHT)
        return kg.movePointRight(3).longValueExact()
    }
}

internal class StartWorkoutUseCase(private val repository: WorkoutRepository) {
    suspend operator fun invoke() = repository.startWorkout()
}

internal class AddExerciseUseCase(private val repository: WorkoutRepository) {
    suspend operator fun invoke(id: Long, name: String) = repository.addExercise(id, WorkoutInput.name(name))
}

internal class LogSetUseCase(private val repository: WorkoutRepository) {
    suspend operator fun invoke(id: Long, reps: String, weight: String) =
        repository.logSet(id, WorkoutInput.reps(reps), WorkoutInput.grams(weight))
}

internal class FinishWorkoutUseCase(private val repository: WorkoutRepository) {
    suspend operator fun invoke(id: Long) = repository.finishWorkout(id)
}
