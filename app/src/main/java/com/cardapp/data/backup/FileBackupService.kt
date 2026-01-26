package com.cardapp.data.backup

import android.content.Context
import android.net.Uri
import com.cardapp.data.local.dao.CategoryDao
import com.cardapp.data.local.dao.CodeDao
import com.cardapp.data.local.entity.CategoryEntity
import com.cardapp.data.local.entity.CodeEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

sealed class BackupResult {
    data object Success : BackupResult()
    data class Error(val message: String) : BackupResult()
}

@Singleton
class FileBackupService @Inject constructor(
    @ApplicationContext private val context: Context,
    private val codeDao: CodeDao,
    private val categoryDao: CategoryDao
) {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    suspend fun exportBackup(uri: Uri): BackupResult = withContext(Dispatchers.IO) {
        try {
            val codes = codeDao.getAllCodes().first()
            val categories = categoryDao.getAllCategories().first()

            val backupData = BackupData(
                codes = codes.map { CodeBackup.fromDomain(it.toDomain()) },
                categories = categories.map { CategoryBackup.fromDomain(it.toDomain()) }
            )

            val jsonContent = json.encodeToString(backupData)

            context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                outputStream.write(jsonContent.toByteArray(Charsets.UTF_8))
            } ?: return@withContext BackupResult.Error("Could not open file for writing")

            BackupResult.Success
        } catch (e: Exception) {
            BackupResult.Error("Failed to export backup: ${e.message}")
        }
    }

    suspend fun importBackup(uri: Uri): BackupResult = withContext(Dispatchers.IO) {
        try {
            val jsonContent = context.contentResolver.openInputStream(uri)?.use { inputStream ->
                inputStream.bufferedReader().readText()
            } ?: return@withContext BackupResult.Error("Could not open file for reading")

            val backupData = json.decodeFromString<BackupData>(jsonContent)

            // Restore categories first (codes may reference them)
            backupData.categories.forEach { categoryBackup ->
                val category = categoryBackup.toDomain()
                categoryDao.insertCategory(CategoryEntity.fromDomain(category))
            }

            // Restore codes (merge strategy: keep newer items)
            backupData.codes.forEach { codeBackup ->
                val code = codeBackup.toDomain()
                val existingCode = codeDao.getCodeByValue(code.rawValue)

                if (existingCode == null || code.updatedAt > existingCode.updatedAt) {
                    codeDao.insertCode(CodeEntity.fromDomain(code))
                }
            }

            BackupResult.Success
        } catch (e: Exception) {
            BackupResult.Error("Failed to import backup: ${e.message}")
        }
    }

    suspend fun getBackupStats(): BackupStats = withContext(Dispatchers.IO) {
        val codesCount = codeDao.getAllCodes().first().size
        val categoriesCount = categoryDao.getAllCategories().first().size
        BackupStats(codesCount, categoriesCount)
    }
}

data class BackupStats(
    val codesCount: Int,
    val categoriesCount: Int
)
