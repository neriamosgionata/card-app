package com.cardapp.domain.usecase

import com.cardapp.domain.model.Code
import com.cardapp.domain.repository.CodeRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SearchCodesUseCase @Inject constructor(
    private val codeRepository: CodeRepository
) {
    operator fun invoke(query: String): Flow<List<Code>> = codeRepository.searchCodes(query)
}
