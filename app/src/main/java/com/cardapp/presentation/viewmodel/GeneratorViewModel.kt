package com.cardapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cardapp.domain.model.Code
import com.cardapp.domain.model.CodeType
import com.cardapp.domain.usecase.SaveCodeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class GeneratorUiState(
    val content: String = "",
    val displayName: String = "",
    val selectedType: CodeType = CodeType.QR_CODE,
    val isGenerating: Boolean = false,
    val generatedCodeId: String? = null,
    val error: String? = null
)

@HiltViewModel
class GeneratorViewModel @Inject constructor(
    private val saveCodeUseCase: SaveCodeUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(GeneratorUiState())
    val uiState: StateFlow<GeneratorUiState> = _uiState.asStateFlow()

    val availableTypes: List<CodeType> = CodeType.generatableTypes

    fun updateContent(content: String) {
        _uiState.update { it.copy(content = content, error = null) }
    }

    fun updateDisplayName(name: String) {
        _uiState.update { it.copy(displayName = name) }
    }

    fun selectType(type: CodeType) {
        _uiState.update { it.copy(selectedType = type, error = null) }
    }

    fun generateAndSave() {
        val state = _uiState.value
        if (state.content.isBlank()) {
            _uiState.update { it.copy(error = "Please enter content for the code") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isGenerating = true, error = null) }

            try {
                val code = Code(
                    rawValue = state.content.trim(),
                    displayName = state.displayName.ifBlank { state.content.take(30) },
                    type = state.selectedType
                )

                saveCodeUseCase(code)
                _uiState.update { it.copy(isGenerating = false, generatedCodeId = code.id) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isGenerating = false,
                        error = "Failed to generate code: ${e.message}"
                    )
                }
            }
        }
    }

    fun resetGeneratedCode() {
        _uiState.update { it.copy(generatedCodeId = null) }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
