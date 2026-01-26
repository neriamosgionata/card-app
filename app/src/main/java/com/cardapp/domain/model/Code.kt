package com.cardapp.domain.model

import java.util.UUID

data class Code(
    val id: String = UUID.randomUUID().toString(),
    val rawValue: String,
    val displayName: String,
    val type: CodeType,
    val categoryId: String? = null,
    val notes: String? = null,
    val iconUri: String? = null,
    val isFavorite: Boolean = false,
    val syncStatus: SyncStatus = SyncStatus.PENDING_UPLOAD,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val displayValue: String
        get() = if (rawValue.length > 50) {
            rawValue.take(50) + "..."
        } else {
            rawValue
        }

    fun withUpdatedTimestamp(): Code = copy(updatedAt = System.currentTimeMillis())
}
