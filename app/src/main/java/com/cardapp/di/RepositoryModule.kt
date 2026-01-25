package com.cardapp.di

import com.cardapp.data.repository.CategoryRepositoryImpl
import com.cardapp.data.repository.CodeRepositoryImpl
import com.cardapp.domain.repository.CategoryRepository
import com.cardapp.domain.repository.CodeRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindCodeRepository(
        codeRepositoryImpl: CodeRepositoryImpl
    ): CodeRepository

    @Binds
    @Singleton
    abstract fun bindCategoryRepository(
        categoryRepositoryImpl: CategoryRepositoryImpl
    ): CategoryRepository
}
