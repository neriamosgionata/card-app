package com.cardapp.data.repository

import com.cardapp.data.local.dao.CodeDao
import com.cardapp.data.local.entity.CodeEntity
import com.cardapp.domain.model.Code
import com.cardapp.domain.model.CodeType
import com.cardapp.domain.repository.CodeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CodeRepositoryImpl @Inject constructor(
    private val codeDao: CodeDao
) : CodeRepository {

    override fun getAllCodes(): Flow<List<Code>> =
        codeDao.getAllCodes().map { entities ->
            entities.map { it.toDomain() }
        }

    override fun getFavoriteCodes(): Flow<List<Code>> =
        codeDao.getFavoriteCodes().map { entities ->
            entities.map { it.toDomain() }
        }

    override fun getCodesByCategory(categoryId: String): Flow<List<Code>> =
        codeDao.getCodesByCategory(categoryId).map { entities ->
            entities.map { it.toDomain() }
        }

    override fun getCodeById(id: String): Flow<Code?> =
        codeDao.getCodeById(id).map { it?.toDomain() }

    override fun searchCodes(query: String): Flow<List<Code>> =
        codeDao.searchCodes(query).map { entities ->
            entities.map { it.toDomain() }
        }

    override fun getCodesByType(type: CodeType): Flow<List<Code>> =
        codeDao.getCodesByType(type.name).map { entities ->
            entities.map { it.toDomain() }
        }

    override suspend fun insertCode(code: Code) {
        codeDao.insertCode(CodeEntity.fromDomain(code))
    }

    override suspend fun updateCode(code: Code) {
        codeDao.updateCode(CodeEntity.fromDomain(code))
    }

    override suspend fun deleteCode(code: Code) {
        codeDao.deleteCode(CodeEntity.fromDomain(code))
    }

    override suspend fun deleteCodeById(id: String) {
        codeDao.deleteCodeById(id)
    }

    override suspend fun toggleFavorite(id: String) {
        codeDao.toggleFavorite(id)
    }

    override suspend fun getCodeByValue(rawValue: String): Code? =
        codeDao.getCodeByValue(rawValue)?.toDomain()

    override suspend fun getCodesCount(): Int = codeDao.getCodesCount()

    override suspend fun getFavoritesCount(): Int = codeDao.getFavoritesCount()
}
