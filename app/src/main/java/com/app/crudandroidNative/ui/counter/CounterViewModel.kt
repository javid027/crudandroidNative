package com.app.crudandroidNative.ui.counter

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class CounterUiState(
    val count: Int = 0,
    val step: Int = 1,
    val totalAdjustments: Int = 0,
    val peakCount: Int = 0,
    val errorMessage: String? = null
)

class CounterViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CounterUiState())
    val uiState: StateFlow<CounterUiState> = _uiState.asStateFlow()

    fun onIncrement() {
        _uiState.update { state ->
            val nextCount = state.count + state.step
            state.copy(
                count = nextCount,
                totalAdjustments = state.totalAdjustments + 1,
                peakCount = maxOf(state.peakCount, nextCount),
                errorMessage = null
            )
        }
    }

    fun onDecrement() {
        _uiState.update { state ->
            if (state.count - state.step >= 0) {
                state.copy(
                    count = state.count - state.step,
                    totalAdjustments = state.totalAdjustments + 1,
                    errorMessage = null
                )
            } else {
                state.copy(
                    errorMessage = "Cannot go below zero (current: ${state.count}, step: ${state.step})."
                )
            }
        }
    }

    fun onStepChange(newStep: Int) {
        if (newStep <= 0) return
        _uiState.update { it.copy(step = newStep, errorMessage = null) }
    }

    fun onReset() {
        _uiState.update { state ->
            CounterUiState(step = state.step)
        }
    }

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
