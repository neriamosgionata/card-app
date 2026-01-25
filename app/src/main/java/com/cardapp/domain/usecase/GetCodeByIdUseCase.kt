package com.cardapp.domain.usecase

import com.cardapp.domain.model.Code
import com.cardapp.domain.repository.CodeRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetCodeByIdUseCase @Inject constructor(
    private val codeRepository: CodeRepository
) {
    operator fun invoke(id: String): Flow<Code?> = codeRepository.getCodeById(id)
}
