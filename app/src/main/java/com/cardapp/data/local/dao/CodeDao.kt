package com.cardapp.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.cardapp.data.local.entity.CodeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CodeDao {
    @Query("SELECT * FROM codes ORDER BY createdAt DESC")
    fun getAllCodes(): Flow<List<CodeEntity>>

    @Query("SELECT * FROM codes WHERE isFavorite = 1 ORDER BY createdAt DESC")
    fun getFavoriteCodes(): Flow<List<CodeEntity>>

    @Query("SELECT * FROM codes WHERE categoryId = :categoryId ORDER BY createdAt DESC")
    fun getCodesByCategory(categoryId: String): Flow<List<CodeEntity>>

    @Query("SELECT * FROM codes WHERE id = :id")
    fun getCodeById(id: String): Flow<CodeEntity?>

    @Query("SELECT * FROM codes WHERE rawValue = :rawValue LIMIT 1")
    suspend fun getCodeByValue(rawValue: String): CodeEntity?

    @Query("""
        SELECT * FROM codes
        WHERE displayName LIKE '%' || :query || '%'
        OR rawValue LIKE '%' || :query || '%'
        OR notes LIKE '%' || :query || '%'
        ORDER BY createdAt DESC
    """)
    fun searchCodes(query: String): Flow<List<CodeEntity>>

    @Query("SELECT * FROM codes WHERE type = :type ORDER BY createdAt DESC")
    fun getCodesByType(type: String): Flow<List<CodeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCode(code: CodeEntity)

    @Update
    suspend fun updateCode(code: CodeEntity)

    @Delete
    suspend fun deleteCode(code: CodeEntity)

    @Query("DELETE FROM codes WHERE id = :id")
    suspend fun deleteCodeById(id: String)

    @Query("UPDATE codes SET isFavorite = NOT isFavorite, updatedAt = :timestamp WHERE id = :id")
    suspend fun toggleFavorite(id: String, timestamp: Long = System.currentTimeMillis())

    @Query("SELECT COUNT(*) FROM codes")
    suspend fun getCodesCount(): Int

    @Query("SELECT COUNT(*) FROM codes WHERE isFavorite = 1")
    suspend fun getFavoritesCount(): Int

    @Query("SELECT * FROM codes WHERE syncStatus != 'SYNCED'")
    suspend fun getUnsyncedCodes(): List<CodeEntity>

    @Query("UPDATE codes SET syncStatus = :status WHERE id = :id")
    suspend fun updateSyncStatus(id: String, status: String)
}
