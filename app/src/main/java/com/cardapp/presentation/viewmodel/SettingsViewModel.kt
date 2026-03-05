package com.cardapp.presentation.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cardapp.data.backup.BackupResult
import com.cardapp.data.backup.BackupStats
import com.cardapp.data.backup.DriveBackupState
import com.cardapp.data.backup.FileBackupService
import com.cardapp.data.backup.GoogleDriveBackupService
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
    val backupStats: BackupStats? = null,
    val driveState: DriveBackupState = DriveBackupState()
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val fileBackupService: FileBackupService,
    private val googleDriveBackupService: GoogleDriveBackupService
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        loadBackupStats()
        loadDriveState()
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

    fun linkDriveFolder(uri: Uri) {
        viewModelScope.launch {
            googleDriveBackupService.persistFolderAccess(uri)
            googleDriveBackupService.saveFolderUri(uri)
            _uiState.update { it.copy(
                driveState = googleDriveBackupService.driveState.value,
                message = "Google Drive folder linked!"
            ) }
        }
    }

    fun unlinkDriveFolder() {
        viewModelScope.launch {
            googleDriveBackupService.unlinkFolder()
            _uiState.update { it.copy(
                driveState = googleDriveBackupService.driveState.value,
                message = "Google Drive folder unlinked."
            ) }
        }
    }

    fun backupToDrive() {
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessing = true, message = "Backing up to Google Drive...") }

            when (val result = googleDriveBackupService.backupToDrive()) {
                is BackupResult.Success -> {
                    _uiState.update { it.copy(
                        message = "Backed up to Google Drive!",
                        driveState = googleDriveBackupService.driveState.value
                    ) }
                }
                is BackupResult.Error -> {
                    _uiState.update { it.copy(message = result.message) }
                }
            }

            _uiState.update { it.copy(isProcessing = false) }
        }
    }

    fun restoreFromDrive() {
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessing = true, message = "Restoring from Google Drive...") }

            when (val result = googleDriveBackupService.restoreFromDrive()) {
                is BackupResult.Success -> {
                    _uiState.update { it.copy(message = "Restored from Google Drive!") }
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

    private fun loadDriveState() {
        viewModelScope.launch {
            googleDriveBackupService.loadState()
            _uiState.update { it.copy(driveState = googleDriveBackupService.driveState.value) }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }
}
