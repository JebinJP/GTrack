package com.fittrack.app.domain.usecase

import com.fittrack.app.domain.repository.Problem
import com.fittrack.app.domain.repository.WorkoutException
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class WorkoutInputTest {
    private fun invalid(problem: Problem, block: () -> Unit) {
        assertEquals(problem, assertThrows(WorkoutException::class.java) { block() }.problem)
    }

    @Test
    fun trimName() {
        assertEquals("Row A", WorkoutInput.name(" Row  \tA "))
    }

    @Test
    fun blankName() {
        invalid(Problem.NAME) { WorkoutInput.name("   ") }
    }

    @Test
    fun nameLimit() {
        assertEquals(100, WorkoutInput.name("x".repeat(100)).length)
    }

    @Test
    fun longName() {
        invalid(Problem.NAME) { WorkoutInput.name("x".repeat(101)) }
    }

    @Test
    fun validReps() {
        assertEquals(listOf(1, 1000), listOf("1", "1000").map(WorkoutInput::reps))
    }

    @Test
    fun missingReps() {
        invalid(Problem.REPS) { WorkoutInput.reps("") }
    }

    @Test
    fun nonPositiveReps() {
        listOf("0", "-1").forEach { invalid(Problem.REPS) { WorkoutInput.reps(it) } }
    }

    @Test
    fun badReps() {
        listOf("1.5", "1001", "999999999999").forEach { invalid(Problem.REPS) { WorkoutInput.reps(it) } }
    }

    @Test
    fun bodyweight() {
        assertEquals(0L, WorkoutInput.grams("0"))
    }

    @Test
    fun maxWeight() {
        assertEquals(2000000L, WorkoutInput.grams("2000.000"))
    }

    @Test
    fun exactGrams() {
        assertEquals(20501L, WorkoutInput.grams("20.501", Locale.FRANCE))
    }

    @Test
    fun decimalComma() {
        assertEquals(1250L, WorkoutInput.grams("1,25", Locale.FRANCE))
    }

    @Test
    fun invalidWeight() {
        listOf("", "-1", "2000.001", "1e5").forEach { invalid(Problem.WEIGHT) { WorkoutInput.grams(it) } }
    }

    @Test
    fun invalidPrecision() {
        listOf("0.0001", "1".repeat(100)).forEach { invalid(Problem.WEIGHT) { WorkoutInput.grams(it) } }
    }
}
