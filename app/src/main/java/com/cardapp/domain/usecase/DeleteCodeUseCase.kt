package com.cardapp.domain.usecase

import com.cardapp.domain.repository.CodeRepository
import javax.inject.Inject

class DeleteCodeUseCase @Inject constructor(
    private val codeRepository: CodeRepository
) {
    suspend operator fun invoke(id: String) {
        codeRepository.deleteCodeById(id)
    }
}
