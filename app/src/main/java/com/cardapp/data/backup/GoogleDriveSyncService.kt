package com.cardapp.data.backup

import android.content.Context
import com.cardapp.data.local.dao.CategoryDao
import com.cardapp.data.local.dao.CodeDao
import com.cardapp.data.local.entity.CategoryEntity
import com.cardapp.data.local.entity.CodeEntity
import com.cardapp.data.preferences.UserPreferencesRepository
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential
import com.google.api.client.http.ByteArrayContent
import com.google.api.client.http.javanet.NetHttpTransport
import com.google.api.client.json.gson.GsonFactory
import com.google.api.services.drive.Drive
import com.google.api.services.drive.DriveScopes
import com.google.api.services.drive.model.File
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.ByteArrayOutputStream
import javax.inject.Inject
import javax.inject.Singleton

sealed class SyncResult {
    data object Success : SyncResult()
    data class Error(val message: String, val exception: Exception? = null) : SyncResult()
    data object NotSignedIn : SyncResult()
}

@Singleton
class GoogleDriveSyncService @Inject constructor(
    @ApplicationContext private val context: Context,
    private val codeDao: CodeDao,
    private val categoryDao: CategoryDao,
    private val userPreferencesRepository: UserPreferencesRepository
) {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    private fun getDriveService(): Drive? {
        val account = GoogleSignIn.getLastSignedInAccount(context) ?: return null

        val credential = GoogleAccountCredential.usingOAuth2(
            context,
            listOf(DriveScopes.DRIVE_APPDATA)
        ).apply {
            selectedAccount = account.account
        }

        return Drive.Builder(
            NetHttpTransport(),
            GsonFactory.getDefaultInstance(),
            credential
        )
            .setApplicationName("CardApp")
            .build()
    }

    suspend fun uploadBackup(): SyncResult = withContext(Dispatchers.IO) {
        val driveService = getDriveService()
            ?: return@withContext SyncResult.NotSignedIn

        try {
            // Collect all data
            val codes = codeDao.getAllCodes().first()
            val categories = categoryDao.getAllCategories().first()

            val backupData = BackupData(
                codes = codes.map { CodeBackup.fromDomain(it.toDomain()) },
                categories = categories.map { CategoryBackup.fromDomain(it.toDomain()) }
            )

            val jsonContent = json.encodeToString(backupData)
            val contentStream = ByteArrayContent.fromString(
                BackupData.BACKUP_MIME_TYPE,
                jsonContent
            )

            // Check if backup file already exists
            val preferences = userPreferencesRepository.userPreferences.first()
            val existingFileId = preferences.driveFileId

            val fileId = if (existingFileId != null) {
                // Update existing file
                try {
                    driveService.files().update(existingFileId, null, contentStream)
                        .execute()
                    existingFileId
                } catch (e: Exception) {
                    // File might have been deleted, create new one
                    createNewBackupFile(driveService, contentStream)
                }
            } else {
                // Find existing file by name or create new
                val existingFile = findBackupFile(driveService)
                if (existingFile != null) {
                    driveService.files().update(existingFile.id, null, contentStream)
                        .execute()
                    existingFile.id
                } else {
                    createNewBackupFile(driveService, contentStream)
                }
            }

            // Save file ID and update sync time
            userPreferencesRepository.setDriveFileId(fileId)
            userPreferencesRepository.updateLastSyncTime(System.currentTimeMillis())

            SyncResult.Success
        } catch (e: Exception) {
            SyncResult.Error("Failed to upload backup: ${e.message}", e)
        }
    }

    private fun createNewBackupFile(driveService: Drive, content: ByteArrayContent): String {
        val fileMetadata = File().apply {
            name = BackupData.BACKUP_FILE_NAME
            parents = listOf("appDataFolder")
        }

        val file = driveService.files().create(fileMetadata, content)
            .setFields("id")
            .execute()

        return file.id
    }

    private fun findBackupFile(driveService: Drive): File? {
        val result = driveService.files().list()
            .setSpaces("appDataFolder")
            .setQ("name = '${BackupData.BACKUP_FILE_NAME}'")
            .setFields("files(id, name)")
            .execute()

        return result.files?.firstOrNull()
    }

    suspend fun downloadAndRestoreBackup(): SyncResult = withContext(Dispatchers.IO) {
        val driveService = getDriveService()
            ?: return@withContext SyncResult.NotSignedIn

        try {
            // Find the backup file
            val file = findBackupFile(driveService)
                ?: return@withContext SyncResult.Error("No backup found in Google Drive")

            // Download file content
            val outputStream = ByteArrayOutputStream()
            driveService.files().get(file.id)
                .executeMediaAndDownloadTo(outputStream)

            val jsonContent = outputStream.toString("UTF-8")
            val backupData = json.decodeFromString<BackupData>(jsonContent)

            // Restore data (merge strategy: keep newer items)
            restoreData(backupData)

            // Update preferences
            userPreferencesRepository.setDriveFileId(file.id)
            userPreferencesRepository.updateLastSyncTime(System.currentTimeMillis())

            SyncResult.Success
        } catch (e: Exception) {
            SyncResult.Error("Failed to restore backup: ${e.message}", e)
        }
    }

    private suspend fun restoreData(backupData: BackupData) {
        // Restore categories first (codes may reference them)
        backupData.categories.forEach { categoryBackup ->
            val category = categoryBackup.toDomain()
            categoryDao.insertCategory(CategoryEntity.fromDomain(category))
        }

        // Restore codes (using INSERT OR REPLACE strategy)
        backupData.codes.forEach { codeBackup ->
            val code = codeBackup.toDomain()
            val existingCode = codeDao.getCodeByValue(code.rawValue)

            if (existingCode == null || code.updatedAt > existingCode.updatedAt) {
                codeDao.insertCode(CodeEntity.fromDomain(code))
            }
        }
    }

    suspend fun getBackupInfo(): BackupInfo? = withContext(Dispatchers.IO) {
        val driveService = getDriveService() ?: return@withContext null

        try {
            val file = findBackupFile(driveService) ?: return@withContext null

            val fileDetails = driveService.files().get(file.id)
                .setFields("id, name, modifiedTime, size")
                .execute()

            BackupInfo(
                fileId = fileDetails.id,
                fileName = fileDetails.name,
                lastModified = fileDetails.modifiedTime?.value ?: 0L,
                sizeBytes = fileDetails.getSize()?.toLong() ?: 0L
            )
        } catch (e: Exception) {
            null
        }
    }

    suspend fun deleteBackup(): SyncResult = withContext(Dispatchers.IO) {
        val driveService = getDriveService()
            ?: return@withContext SyncResult.NotSignedIn

        try {
            val file = findBackupFile(driveService)
            if (file != null) {
                driveService.files().delete(file.id).execute()
            }

            userPreferencesRepository.setDriveFileId(null)
            SyncResult.Success
        } catch (e: Exception) {
            SyncResult.Error("Failed to delete backup: ${e.message}", e)
        }
    }
}

data class BackupInfo(
    val fileId: String,
    val fileName: String,
    val lastModified: Long,
    val sizeBytes: Long
)
