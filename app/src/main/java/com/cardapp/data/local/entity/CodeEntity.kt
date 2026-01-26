package com.cardapp.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.cardapp.domain.model.Code
import com.cardapp.domain.model.CodeType
import com.cardapp.domain.model.SyncStatus

@Entity(
    tableName = "codes",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["categoryId"]),
        Index(value = ["rawValue"]),
        Index(value = ["isFavorite"]),
        Index(value = ["createdAt"])
    ]
)
data class CodeEntity(
    @PrimaryKey
    val id: String,
    val rawValue: String,
    val displayName: String,
    val type: String,
    val categoryId: String?,
    val notes: String?,
    val iconUri: String?,
    val isFavorite: Boolean,
    val syncStatus: String,
    val createdAt: Long,
    val updatedAt: Long
) {
    fun toDomain(): Code = Code(
        id = id,
        rawValue = rawValue,
        displayName = displayName,
        type = CodeType.valueOf(type),
        categoryId = categoryId,
        notes = notes,
        iconUri = iconUri,
        isFavorite = isFavorite,
        syncStatus = SyncStatus.valueOf(syncStatus),
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    companion object {
        fun fromDomain(code: Code): CodeEntity = CodeEntity(
            id = code.id,
            rawValue = code.rawValue,
            displayName = code.displayName,
            type = code.type.name,
            categoryId = code.categoryId,
            notes = code.notes,
            iconUri = code.iconUri,
            isFavorite = code.isFavorite,
            syncStatus = code.syncStatus.name,
            createdAt = code.createdAt,
            updatedAt = code.updatedAt
        )
    }
}
