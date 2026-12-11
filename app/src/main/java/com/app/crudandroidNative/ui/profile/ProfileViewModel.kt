package com.app.crudandroidNative.ui.profile

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class ThemePreference(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

data class ProfileUiState(
    val nameInput: String = "Alex Rivera",
    val savedName: String = "Alex Rivera",
    val roleInput: String = "Android Compose Developer",
    val savedRole: String = "Android Compose Developer",
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val nameError: String? = null
) {
    val initials: String
        get() = savedName.trim()
            .split(Regex("\\s+"))
            .filter { it.isNotEmpty() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifEmpty { "G" }
}

class ProfileViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) {
        _uiState.update { it.copy(nameInput = value, nameError = null) }
    }

    fun onRoleChange(value: String) {
        _uiState.update { it.copy(roleInput = value) }
    }

    fun onThemePreferenceChange(preference: ThemePreference) {
        _uiState.update { it.copy(themePreference = preference) }
    }

    fun onSaveProfile(): Boolean {
        val cleanName = _uiState.value.nameInput.trim()
        if (cleanName.isEmpty()) {
            _uiState.update { it.copy(nameError = "Display name cannot be empty.") }
            return false
        }
        val cleanRole = _uiState.value.roleInput.trim().ifEmpty { "Mobile Enthusiast" }
        _uiState.update {
            it.copy(
                nameInput = cleanName,
                savedName = cleanName,
                roleInput = cleanRole,
                savedRole = cleanRole,
                nameError = null
            )
        }
        return true
    }
}
