package com.fittrack.app.feature.workout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fittrack.app.domain.model.Workout
import com.fittrack.app.domain.repository.Problem
import com.fittrack.app.domain.repository.WorkoutException
import com.fittrack.app.domain.repository.WorkoutRepository
import com.fittrack.app.domain.usecase.AddExerciseUseCase
import com.fittrack.app.domain.usecase.FinishWorkoutUseCase
import com.fittrack.app.domain.usecase.LogSetUseCase
import com.fittrack.app.domain.usecase.StartWorkoutUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal data class SetInput(val reps: String = "", val kg: String = "")

internal data class WorkoutUiState(
    val loading: Boolean = true,
    val workout: Workout? = null,
    val name: String = "",
    val suggestions: List<String> = emptyList(),
    val inputs: Map<Long, SetInput> = emptyMap(),
    val saving: Boolean = false,
    val error: Problem? = null,
    val invalidExerciseId: Long? = null,
    val finishedId: Long? = null,
)

internal class WorkoutViewModel(private val repository: WorkoutRepository) : ViewModel() {
    private val startWorkout = StartWorkoutUseCase(repository)
    private val addExercise = AddExerciseUseCase(repository)
    private val logSet = LogSetUseCase(repository)
    private val finishWorkout = FinishWorkoutUseCase(repository)
    private val mutable = MutableStateFlow(WorkoutUiState())
    val state = mutable.asStateFlow()
    private var search: Job? = null

    init {
        viewModelScope.launch {
            repository.observeActiveWorkout()
                .catch { mutable.update { it.copy(loading = false, error = Problem.STORAGE) } }
                .collect { workout -> mutable.update { it.copy(loading = false, workout = workout) } }
        }
    }

    fun changeName(text: String) {
        if (state.value.saving) return
        updateName(text)
    }

    private fun updateName(text: String) {
        search?.cancel()
        mutable.update { it.copy(name = text, error = null, suggestions = emptyList()) }
        if (text.isBlank()) return
        search = viewModelScope.launch {
            repository.observeExerciseSuggestions(text)
                .catch { mutable.update { it.copy(error = Problem.STORAGE) } }
                .collect { names -> mutable.update { it.copy(suggestions = names) } }
        }
    }

    fun edit(id: Long, input: SetInput) {
        if (!state.value.saving) mutable.update { it.copy(inputs = it.inputs + (id to input), error = null) }
    }

    private fun save(exerciseId: Long? = null, action: suspend () -> Unit) {
        if (state.value.saving || state.value.loading) return
        mutable.update { it.copy(saving = true, error = null, invalidExerciseId = null) }
        viewModelScope.launch {
            try {
                action()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                val error = (failure as? WorkoutException)?.problem ?: Problem.STORAGE
                mutable.update { it.copy(error = error, invalidExerciseId = exerciseId) }
            } finally {
                mutable.update { it.copy(saving = false) }
            }
        }
    }

    fun start() = save { startWorkout() }

    fun add() = save {
        val current = state.value
        addExercise(current.workout?.id ?: return@save, current.name)
        updateName("")
    }

    fun remove(id: Long) = save {
        repository.removeEmptyExercise(id)
        clearInput(id)
    }

    fun log(id: Long) = save(id) {
        val input = state.value.inputs[id] ?: SetInput()
        logSet(id, input.reps, input.kg)
        clearInput(id)
    }

    private fun clearInput(id: Long) = mutable.update { it.copy(inputs = it.inputs - id) }

    fun finish() = save {
        val id = state.value.workout?.id ?: return@save
        finishWorkout(id)
        updateName("")
        mutable.update { it.copy(inputs = emptyMap(), finishedId = id) }
    }

    fun consumed() = mutable.update { it.copy(finishedId = null) }
}

internal data class ReadState<T>(val data: T? = null, val loading: Boolean = true, val failed: Boolean = false)

private fun <T> Flow<T>.readState(owner: ViewModel) =
    map { ReadState<T>(data = it, loading = false) }
        .catch { emit(ReadState(loading = false, failed = true)) }
        .stateIn(owner.viewModelScope, SharingStarted.WhileSubscribed(5000), ReadState())

internal class HistoryViewModel(repository: WorkoutRepository) : ViewModel() {
    val state = repository.observeHistory().readState(this)
}

internal class DetailViewModel(repository: WorkoutRepository, id: Long) : ViewModel() {
    val state = repository.observeWorkout(id).readState(this)
}
