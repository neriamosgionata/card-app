package com.cardapp.domain.repository

import com.cardapp.domain.model.Code
import com.cardapp.domain.model.CodeType
import kotlinx.coroutines.flow.Flow

interface CodeRepository {
    fun getAllCodes(): Flow<List<Code>>
    fun getFavoriteCodes(): Flow<List<Code>>
    fun getCodesByCategory(categoryId: String): Flow<List<Code>>
    fun getCodeById(id: String): Flow<Code?>
    fun searchCodes(query: String): Flow<List<Code>>
    fun getCodesByType(type: CodeType): Flow<List<Code>>

    suspend fun insertCode(code: Code)
    suspend fun updateCode(code: Code)
    suspend fun deleteCode(code: Code)
    suspend fun deleteCodeById(id: String)
    suspend fun toggleFavorite(id: String)

    suspend fun getCodeByValue(rawValue: String): Code?
    suspend fun getCodesCount(): Int
    suspend fun getFavoritesCount(): Int
}
