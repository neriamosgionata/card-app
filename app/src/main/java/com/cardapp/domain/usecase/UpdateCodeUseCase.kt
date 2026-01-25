package com.cardapp.domain.usecase

import com.cardapp.domain.model.Code
import com.cardapp.domain.repository.CodeRepository
import javax.inject.Inject

class UpdateCodeUseCase @Inject constructor(
    private val codeRepository: CodeRepository
) {
    suspend operator fun invoke(code: Code) {
        codeRepository.updateCode(code.withUpdatedTimestamp())
    }
}
