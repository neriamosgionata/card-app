package com.cardapp.presentation.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cardapp.data.backup.BackupResult
import com.cardapp.data.backup.BackupStats
import com.cardapp.data.backup.FileBackupService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val isProcessing: Boolean = false,
    val message: String? = null,
    val backupStats: BackupStats? = null
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val fileBackupService: FileBackupService
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        loadBackupStats()
    }

    fun exportBackup(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessing = true, message = "Exporting backup...") }

            when (val result = fileBackupService.exportBackup(uri)) {
                is BackupResult.Success -> {
                    _uiState.update { it.copy(message = "Backup exported successfully!") }
                }
                is BackupResult.Error -> {
                    _uiState.update { it.copy(message = result.message) }
                }
            }

            _uiState.update { it.copy(isProcessing = false) }
        }
    }

    fun importBackup(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessing = true, message = "Importing backup...") }

            when (val result = fileBackupService.importBackup(uri)) {
                is BackupResult.Success -> {
                    _uiState.update { it.copy(message = "Backup imported successfully!") }
                    loadBackupStats()
                }
                is BackupResult.Error -> {
                    _uiState.update { it.copy(message = result.message) }
                }
            }

            _uiState.update { it.copy(isProcessing = false) }
        }
    }

    private fun loadBackupStats() {
        viewModelScope.launch {
            val stats = fileBackupService.getBackupStats()
            _uiState.update { it.copy(backupStats = stats) }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }
}
