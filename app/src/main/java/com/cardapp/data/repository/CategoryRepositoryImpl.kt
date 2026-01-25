package com.cardapp.data.repository

import com.cardapp.data.local.dao.CategoryDao
import com.cardapp.data.local.entity.CategoryEntity
import com.cardapp.domain.model.Category
import com.cardapp.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CategoryRepositoryImpl @Inject constructor(
    private val categoryDao: CategoryDao
) : CategoryRepository {

    override fun getAllCategories(): Flow<List<Category>> =
        categoryDao.getAllCategories().map { entities ->
            entities.map { it.toDomain() }
        }

    override fun getCategoryById(id: String): Flow<Category?> =
        categoryDao.getCategoryById(id).map { it?.toDomain() }

    override suspend fun insertCategory(category: Category) {
        categoryDao.insertCategory(CategoryEntity.fromDomain(category))
    }

    override suspend fun updateCategory(category: Category) {
        categoryDao.updateCategory(CategoryEntity.fromDomain(category))
    }

    override suspend fun deleteCategory(category: Category) {
        categoryDao.deleteCategory(CategoryEntity.fromDomain(category))
    }

    override suspend fun initializeDefaultCategories() {
        if (categoryDao.getCategoriesCount() == 0) {
            val defaultCategories = Category.defaultCategories.map { CategoryEntity.fromDomain(it) }
            categoryDao.insertCategories(defaultCategories)
        }
    }
}
