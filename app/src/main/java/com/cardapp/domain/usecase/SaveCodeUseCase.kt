package com.cardapp.domain.usecase

import com.cardapp.domain.model.Code
import com.cardapp.domain.repository.CodeRepository
import javax.inject.Inject

class SaveCodeUseCase @Inject constructor(
    private val codeRepository: CodeRepository
) {
    suspend operator fun invoke(code: Code) {
        val existingCode = codeRepository.getCodeByValue(code.rawValue)
        if (existingCode != null) {
            codeRepository.updateCode(code.copy(id = existingCode.id).withUpdatedTimestamp())
        } else {
            codeRepository.insertCode(code)
        }
    }
}
