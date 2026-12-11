package com.app.crudandroidNative

import com.app.crudandroidNative.ui.counter.CounterViewModel
import com.app.crudandroidNative.ui.profile.ProfileViewModel
import com.app.crudandroidNative.ui.profile.ThemePreference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CounterAndProfileViewModelTest {

    @Test
    fun counterViewModel_incrementsDecrementsStepsAndResets() {
        val viewModel = CounterViewModel()

        viewModel.onStepChange(5)
        viewModel.onIncrement()
        assertEquals(5, viewModel.uiState.value.count)
        assertEquals(1, viewModel.uiState.value.totalAdjustments)
        assertNull(viewModel.uiState.value.errorMessage)

        viewModel.onDecrement()
        assertEquals(0, viewModel.uiState.value.count)
        assertEquals(2, viewModel.uiState.value.totalAdjustments)

        // Decrementing below zero shows error
        viewModel.onDecrement()
        assertEquals(0, viewModel.uiState.value.count)
        assertNotNull(viewModel.uiState.value.errorMessage)

        viewModel.onIncrement()
        assertNull(viewModel.uiState.value.errorMessage)

        viewModel.onReset()
        assertEquals(0, viewModel.uiState.value.count)
        assertEquals(0, viewModel.uiState.value.totalAdjustments)
        assertEquals(5, viewModel.uiState.value.step)
    }

    @Test
    fun profileViewModel_validatesAndSaves() {
        val viewModel = ProfileViewModel()

        viewModel.onNameChange("   ")
        assertFalse(viewModel.onSaveProfile())
        assertNotNull(viewModel.uiState.value.nameError)

        viewModel.onNameChange("  Jane Doe ")
        viewModel.onRoleChange("  Product Designer ")
        viewModel.onThemePreferenceChange(ThemePreference.DARK)
        assertTrue(viewModel.onSaveProfile())

        val state = viewModel.uiState.value
        assertEquals("Jane Doe", state.savedName)
        assertEquals("Product Designer", state.savedRole)
        assertEquals("JD", state.initials)
        assertEquals(ThemePreference.DARK, state.themePreference)
        assertNull(state.nameError)
    }
}
