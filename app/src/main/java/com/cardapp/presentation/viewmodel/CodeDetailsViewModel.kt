package com.cardapp.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cardapp.domain.model.Code
import com.cardapp.domain.usecase.DeleteCodeUseCase
import com.cardapp.domain.usecase.GetCodeByIdUseCase
import com.cardapp.domain.usecase.ToggleFavoriteUseCase
import com.cardapp.domain.usecase.UpdateCodeUseCase
import com.cardapp.presentation.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CodeDetailsUiState(
    val code: Code? = null,
    val isLoading: Boolean = true,
    val isEditing: Boolean = false,
    val isDeleted: Boolean = false
)

@HiltViewModel
class CodeDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    getCodeByIdUseCase: GetCodeByIdUseCase,
    private val updateCodeUseCase: UpdateCodeUseCase,
    private val deleteCodeUseCase: DeleteCodeUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase
) : ViewModel() {

    private val codeId: String = checkNotNull(savedStateHandle[Screen.CODE_ID_ARG])

    private val _isEditing = MutableStateFlow(false)
    private val _isDeleted = MutableStateFlow(false)

    val codeFlow: StateFlow<Code?> = getCodeByIdUseCase(codeId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val isEditing: StateFlow<Boolean> = _isEditing.asStateFlow()
    val isDeleted: StateFlow<Boolean> = _isDeleted.asStateFlow()

    fun startEditing() {
        _isEditing.value = true
    }

    fun cancelEditing() {
        _isEditing.value = false
    }

    fun updateCode(displayName: String, notes: String?, categoryId: String?, iconUri: String? = null) {
        viewModelScope.launch {
            codeFlow.value?.let { code ->
                updateCodeUseCase(
                    code.copy(
                        displayName = displayName,
                        notes = notes,
                        categoryId = categoryId,
                        iconUri = iconUri ?: code.iconUri
                    )
                )
                _isEditing.value = false
            }
        }
    }

    fun updateIcon(iconUri: String?) {
        viewModelScope.launch {
            codeFlow.value?.let { code ->
                updateCodeUseCase(
                    code.copy(iconUri = iconUri)
                )
            }
        }
    }

    fun deleteCode() {
        viewModelScope.launch {
            deleteCodeUseCase(codeId)
            _isDeleted.value = true
        }
    }

    fun toggleFavorite() {
        viewModelScope.launch {
            toggleFavoriteUseCase(codeId)
        }
    }
}
