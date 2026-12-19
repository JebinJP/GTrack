package com.fittrack.app.feature.workout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.fittrack.app.R
import com.fittrack.app.domain.model.Exercise
import com.fittrack.app.domain.model.Workout
import com.fittrack.app.domain.model.WorkoutSummary
import com.fittrack.app.domain.repository.Problem
import java.math.BigDecimal
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

private fun date(time: Long, zone: String) =
    DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
        .format(Instant.ofEpochMilli(time).atZone(ZoneId.of(zone)))

@Composable
private fun Page(title: Int, content: @Composable () -> Unit) {
    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(title), style = MaterialTheme.typography.headlineSmall)
        content()
    }
}

@Composable
private fun Message(state: WorkoutUiState) {
    if (state.loading) Text(stringResource(R.string.loading))
    val message = when (state.error) {
        Problem.NAME -> R.string.invalid_name
        Problem.REPS -> R.string.invalid_reps
        Problem.WEIGHT -> R.string.invalid_weight
        Problem.EMPTY -> R.string.incomplete
        Problem.HAS_SETS -> R.string.has_sets
        Problem.STORAGE -> R.string.storage
        Problem.FINISHED, Problem.MISSING -> R.string.missing
        null -> return
    }
    Text(stringResource(message), color = MaterialTheme.colorScheme.error)
}

@Composable
internal fun LandingScreen(state: WorkoutUiState, open: () -> Unit, start: () -> Unit, history: () -> Unit) {
    var starting by remember { mutableStateOf(false) }
    LaunchedEffect(starting, state.workout?.id, state.error) {
        if (starting && state.error != null) starting = false
        if (starting && state.workout != null) {
            starting = false
            open()
        }
    }
    Page(R.string.workout_logging) {
        Message(state)
        if (!state.loading) {
            Button(
                onClick = {
                    if (state.workout == null) {
                        starting = true
                        start()
                    } else open()
                },
                enabled = !state.saving && !starting,
            ) {
                Text(stringResource(if (state.workout == null) R.string.start_workout else R.string.resume_workout))
            }
        }
        TextButton(onClick = history) { Text(stringResource(R.string.history)) }
    }
}

@Composable
private fun ExerciseCard(exercise: Exercise, editor: @Composable () -> Unit = {}) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(exercise.name, style = MaterialTheme.typography.titleMedium)
            exercise.sets.forEach { set ->
                val kg = BigDecimal.valueOf(set.weightGrams, 3).stripTrailingZeros().toPlainString()
                Text(pluralStringResource(R.plurals.set_row, set.reps, set.setNumber, set.reps, kg))
            }
            editor()
        }
    }
}

@Composable
internal fun ActiveScreen(state: WorkoutUiState, model: WorkoutViewModel) {
    Page(R.string.active_workout) {
        val workout = state.workout
        if (workout == null) {
            Message(state)
            if (!state.loading && !state.saving && state.error == null && state.finishedId == null) {
                Text(stringResource(R.string.missing))
            }
            return@Page
        }
        val enabled = !state.saving
        workout.exercises.forEach { exercise ->
            val id = exercise.id
            val input = state.inputs[id] ?: SetInput()
            ExerciseCard(exercise) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        input.reps, { model.edit(id, input.copy(reps = it)) }, Modifier.weight(1f),
                        label = { Text(stringResource(R.string.reps)) }, singleLine = true, enabled = enabled,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )
                    OutlinedTextField(
                        input.kg, { model.edit(id, input.copy(kg = it)) }, Modifier.weight(1f),
                        label = { Text(stringResource(R.string.kg)) }, singleLine = true, enabled = enabled,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    )
                }
                Button({ model.log(id) }, enabled = enabled) { Text(stringResource(R.string.log_set)) }
                if (state.invalidExerciseId == id) Message(state)
                if (exercise.sets.isEmpty()) {
                    TextButton({ model.remove(id) }, enabled = enabled) { Text(stringResource(R.string.remove_empty)) }
                }
            }
        }
        OutlinedTextField(
            state.name, model::changeName, Modifier.fillMaxWidth(), singleLine = true, enabled = enabled,
            label = { Text(stringResource(R.string.exercise_name)) },
        )
        state.suggestions.forEach { name ->
            TextButton({ model.changeName(name) }, enabled = enabled) { Text(name) }
        }
        Button(model::add, enabled = enabled) { Text(stringResource(R.string.add_exercise)) }
        if (state.invalidExerciseId == null) Message(state)
        Button(model::finish, enabled = enabled) { Text(stringResource(R.string.finish)) }
    }
}

@Composable
internal fun HistoryScreen(state: ReadState<List<WorkoutSummary>>, select: (Long) -> Unit) {
    LazyColumn(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text(stringResource(R.string.history), style = MaterialTheme.typography.headlineSmall)
            when {
                state.loading -> Text(stringResource(R.string.loading))
                state.failed -> Text(stringResource(R.string.storage))
                state.data.isNullOrEmpty() -> Text(stringResource(R.string.no_history))
            }
        }
        items(state.data.orEmpty(), key = { it.id }) { row ->
            Card(onClick = { select(row.id) }, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(date(row.startedAt, row.startZoneId), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.counts, row.exerciseCount, row.totalSets))
                }
            }
        }
    }
}

@Composable
internal fun DetailScreen(state: ReadState<Workout?>) {
    Page(R.string.detail) {
        when {
            state.loading -> Text(stringResource(R.string.loading))
            state.failed -> Text(stringResource(R.string.storage))
            state.data == null -> Text(stringResource(R.string.missing))
            else -> {
                Text(date(state.data.startedAt, state.data.startZoneId))
                state.data.exercises.forEach { ExerciseCard(it) }
            }
        }
    }
}
