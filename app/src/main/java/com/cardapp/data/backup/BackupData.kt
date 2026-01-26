package com.cardapp.data.backup

import com.cardapp.domain.model.Category
import com.cardapp.domain.model.Code
import com.cardapp.domain.model.CodeType
import com.cardapp.domain.model.SyncStatus
import kotlinx.serialization.Serializable

@Serializable
data class BackupData(
    val version: Int = CURRENT_VERSION,
    val exportedAt: Long = System.currentTimeMillis(),
    val codes: List<CodeBackup>,
    val categories: List<CategoryBackup>
) {
    companion object {
        const val CURRENT_VERSION = 1
        const val BACKUP_FILE_NAME = "cardapp_backup.json"
        const val BACKUP_MIME_TYPE = "application/json"
    }
}

@Serializable
data class CodeBackup(
    val id: String,
    val rawValue: String,
    val displayName: String,
    val type: String,
    val categoryId: String?,
    val notes: String?,
    val iconUri: String? = null,
    val isFavorite: Boolean,
    val createdAt: Long,
    val updatedAt: Long
) {
    fun toDomain(): Code = Code(
        id = id,
        rawValue = rawValue,
        displayName = displayName,
        type = try { CodeType.valueOf(type) } catch (e: Exception) { CodeType.UNKNOWN },
        categoryId = categoryId,
        notes = notes,
        iconUri = iconUri,
        isFavorite = isFavorite,
        syncStatus = SyncStatus.SYNCED,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    companion object {
        fun fromDomain(code: Code): CodeBackup = CodeBackup(
            id = code.id,
            rawValue = code.rawValue,
            displayName = code.displayName,
            type = code.type.name,
            categoryId = code.categoryId,
            notes = code.notes,
            iconUri = code.iconUri,
            isFavorite = code.isFavorite,
            createdAt = code.createdAt,
            updatedAt = code.updatedAt
        )
    }
}

@Serializable
data class CategoryBackup(
    val id: String,
    val name: String,
    val color: Long,
    val icon: String?,
    val createdAt: Long
) {
    fun toDomain(): Category = Category(
        id = id,
        name = name,
        color = color,
        icon = icon,
        createdAt = createdAt
    )

    companion object {
        fun fromDomain(category: Category): CategoryBackup = CategoryBackup(
            id = category.id,
            name = category.name,
            color = category.color,
            icon = category.icon,
            createdAt = category.createdAt
        )
    }
}
