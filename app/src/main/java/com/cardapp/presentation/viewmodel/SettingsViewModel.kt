package com.cardapp.presentation.viewmodel

import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cardapp.data.backup.BackupInfo
import com.cardapp.data.backup.GoogleAuthManager
import com.cardapp.data.backup.GoogleDriveSyncService
import com.cardapp.data.backup.SyncResult
import com.cardapp.data.preferences.UserPreferencesData
import com.cardapp.data.preferences.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val isSyncing: Boolean = false,
    val syncMessage: String? = null,
    val backupInfo: BackupInfo? = null,
    val showSignOutDialog: Boolean = false
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val googleAuthManager: GoogleAuthManager,
    private val googleDriveSyncService: GoogleDriveSyncService,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    val userPreferences: StateFlow<UserPreferencesData> = userPreferencesRepository.userPreferences
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserPreferencesData()
        )

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        loadBackupInfo()
    }

    fun getSignInIntent(): Intent = googleAuthManager.getSignInIntent()

    fun handleSignInResult(data: Intent?) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true, syncMessage = "Signing in...") }

            val result = googleAuthManager.handleSignInResult(data)
            result.onSuccess {
                _uiState.update { it.copy(syncMessage = "Signed in successfully!") }
                loadBackupInfo()
            }.onFailure { error ->
                _uiState.update { it.copy(syncMessage = "Sign in failed: ${error.message}") }
            }

            _uiState.update { it.copy(isSyncing = false) }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            googleAuthManager.signOut()
            _uiState.update {
                it.copy(
                    showSignOutDialog = false,
                    backupInfo = null,
                    syncMessage = "Signed out"
                )
            }
        }
    }

    fun showSignOutDialog() {
        _uiState.update { it.copy(showSignOutDialog = true) }
    }

    fun hideSignOutDialog() {
        _uiState.update { it.copy(showSignOutDialog = false) }
    }

    fun uploadBackup() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true, syncMessage = "Uploading backup...") }

            when (val result = googleDriveSyncService.uploadBackup()) {
                is SyncResult.Success -> {
                    _uiState.update { it.copy(syncMessage = "Backup uploaded successfully!") }
                    loadBackupInfo()
                }
                is SyncResult.Error -> {
                    _uiState.update { it.copy(syncMessage = result.message) }
                }
                is SyncResult.NotSignedIn -> {
                    _uiState.update { it.copy(syncMessage = "Please sign in first") }
                }
            }

            _uiState.update { it.copy(isSyncing = false) }
        }
    }

    fun downloadBackup() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true, syncMessage = "Restoring backup...") }

            when (val result = googleDriveSyncService.downloadAndRestoreBackup()) {
                is SyncResult.Success -> {
                    _uiState.update { it.copy(syncMessage = "Backup restored successfully!") }
                }
                is SyncResult.Error -> {
                    _uiState.update { it.copy(syncMessage = result.message) }
                }
                is SyncResult.NotSignedIn -> {
                    _uiState.update { it.copy(syncMessage = "Please sign in first") }
                }
            }

            _uiState.update { it.copy(isSyncing = false) }
        }
    }

    fun deleteBackup() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true, syncMessage = "Deleting backup...") }

            when (val result = googleDriveSyncService.deleteBackup()) {
                is SyncResult.Success -> {
                    _uiState.update { it.copy(syncMessage = "Backup deleted", backupInfo = null) }
                }
                is SyncResult.Error -> {
                    _uiState.update { it.copy(syncMessage = result.message) }
                }
                is SyncResult.NotSignedIn -> {
                    _uiState.update { it.copy(syncMessage = "Please sign in first") }
                }
            }

            _uiState.update { it.copy(isSyncing = false) }
        }
    }

    private fun loadBackupInfo() {
        viewModelScope.launch {
            val info = googleDriveSyncService.getBackupInfo()
            _uiState.update { it.copy(backupInfo = info) }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(syncMessage = null) }
    }

    fun setAutoSyncEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.setAutoSyncEnabled(enabled)
        }
    }
}
