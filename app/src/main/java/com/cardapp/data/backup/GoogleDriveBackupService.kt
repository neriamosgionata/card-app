package com.cardapp.data.backup

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.documentfile.provider.DocumentFile
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import com.cardapp.data.local.dao.CategoryDao
import com.cardapp.data.local.dao.CodeDao
import com.cardapp.data.local.entity.CategoryEntity
import com.cardapp.data.local.entity.CodeEntity
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GoogleDriveBackupService @Inject constructor(
    @ApplicationContext private val context: Context,
    private val codeDao: CodeDao,
    private val categoryDao: CategoryDao,
    private val dataStore: DataStore<Preferences>
) {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    private val _driveState = MutableStateFlow(DriveBackupState())
    val driveState: StateFlow<DriveBackupState> = _driveState.asStateFlow()

    suspend fun loadState() {
        val prefs = dataStore.data.first()
        val folderUri = prefs[PREF_DRIVE_FOLDER_URI]
        val lastBackup = prefs[PREF_LAST_DRIVE_BACKUP]
        _driveState.value = DriveBackupState(
            folderUri = folderUri,
            lastBackupTimestamp = lastBackup,
            isLinked = folderUri != null && isFolderAccessible(folderUri)
        )
    }

    fun persistFolderAccess(uri: Uri) {
        val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        context.contentResolver.takePersistableUriPermission(uri, flags)
    }

    suspend fun saveFolderUri(uri: Uri) {
        dataStore.edit { prefs ->
            prefs[PREF_DRIVE_FOLDER_URI] = uri.toString()
        }
        _driveState.value = _driveState.value.copy(
            folderUri = uri.toString(),
            isLinked = true
        )
    }

    suspend fun unlinkFolder() {
        val uriString = dataStore.data.first()[PREF_DRIVE_FOLDER_URI]
        if (uriString != null) {
            try {
                val uri = Uri.parse(uriString)
                val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                context.contentResolver.releasePersistableUriPermission(uri, flags)
            } catch (_: Exception) { }
        }
        dataStore.edit { prefs ->
            prefs.remove(PREF_DRIVE_FOLDER_URI)
            prefs.remove(PREF_LAST_DRIVE_BACKUP)
        }
        _driveState.value = DriveBackupState()
    }

    suspend fun backupToDrive(): BackupResult = withContext(Dispatchers.IO) {
        try {
            val folderUriString = dataStore.data.first()[PREF_DRIVE_FOLDER_URI]
                ?: return@withContext BackupResult.Error("No Google Drive folder linked. Please link a folder first.")

            val folderUri = Uri.parse(folderUriString)
            val folder = DocumentFile.fromTreeUri(context, folderUri)
                ?: return@withContext BackupResult.Error("Cannot access the linked folder. Please re-link.")

            if (!folder.canWrite()) {
                return@withContext BackupResult.Error("Cannot write to the linked folder. Please re-link.")
            }

            val codes = codeDao.getAllCodes().first()
            val categories = categoryDao.getAllCategories().first()

            val backupData = BackupData(
                codes = codes.map { CodeBackup.fromDomain(it.toDomain()) },
                categories = categories.map { CategoryBackup.fromDomain(it.toDomain()) }
            )
            val jsonContent = json.encodeToString(backupData)

            // Delete existing backup file if present
            folder.findFile(BackupData.BACKUP_FILE_NAME)?.delete()

            val file = folder.createFile(BackupData.BACKUP_MIME_TYPE, BackupData.BACKUP_FILE_NAME)
                ?: return@withContext BackupResult.Error("Failed to create backup file in Drive folder.")

            context.contentResolver.openOutputStream(file.uri)?.use { outputStream ->
                outputStream.write(jsonContent.toByteArray(Charsets.UTF_8))
            } ?: return@withContext BackupResult.Error("Could not write to backup file.")

            val now = System.currentTimeMillis()
            dataStore.edit { prefs ->
                prefs[PREF_LAST_DRIVE_BACKUP] = now
            }
            _driveState.value = _driveState.value.copy(lastBackupTimestamp = now)

            BackupResult.Success
        } catch (e: SecurityException) {
            BackupResult.Error("Permission lost. Please re-link your Google Drive folder.")
        } catch (e: Exception) {
            BackupResult.Error("Drive backup failed: ${e.message}")
        }
    }

    suspend fun restoreFromDrive(): BackupResult = withContext(Dispatchers.IO) {
        try {
            val folderUriString = dataStore.data.first()[PREF_DRIVE_FOLDER_URI]
                ?: return@withContext BackupResult.Error("No Google Drive folder linked.")

            val folderUri = Uri.parse(folderUriString)
            val folder = DocumentFile.fromTreeUri(context, folderUri)
                ?: return@withContext BackupResult.Error("Cannot access the linked folder.")

            val file = folder.findFile(BackupData.BACKUP_FILE_NAME)
                ?: return@withContext BackupResult.Error("No backup file found in the linked folder.")

            val jsonContent = context.contentResolver.openInputStream(file.uri)?.use { inputStream ->
                inputStream.bufferedReader().readText()
            } ?: return@withContext BackupResult.Error("Could not read backup file.")

            val backupData = json.decodeFromString<BackupData>(jsonContent)

            backupData.categories.forEach { categoryBackup ->
                val category = categoryBackup.toDomain()
                categoryDao.insertCategory(CategoryEntity.fromDomain(category))
            }

            backupData.codes.forEach { codeBackup ->
                val code = codeBackup.toDomain()
                val existingCode = codeDao.getCodeByValue(code.rawValue)
                if (existingCode == null || code.updatedAt > existingCode.updatedAt) {
                    codeDao.insertCode(CodeEntity.fromDomain(code))
                }
            }

            BackupResult.Success
        } catch (e: SecurityException) {
            BackupResult.Error("Permission lost. Please re-link your Google Drive folder.")
        } catch (e: Exception) {
            BackupResult.Error("Drive restore failed: ${e.message}")
        }
    }

    private fun isFolderAccessible(uriString: String): Boolean {
        return try {
            val uri = Uri.parse(uriString)
            val persistedUris = context.contentResolver.persistedUriPermissions
            val hasPermission = persistedUris.any {
                it.uri == uri && it.isReadPermission && it.isWritePermission
            }
            if (!hasPermission) return false
            val folder = DocumentFile.fromTreeUri(context, uri)
            folder?.canWrite() == true
        } catch (_: Exception) {
            false
        }
    }

    companion object {
        private val PREF_DRIVE_FOLDER_URI = stringPreferencesKey("drive_folder_uri")
        private val PREF_LAST_DRIVE_BACKUP = longPreferencesKey("last_drive_backup")
    }
}

data class DriveBackupState(
    val folderUri: String? = null,
    val lastBackupTimestamp: Long? = null,
    val isLinked: Boolean = false
)
