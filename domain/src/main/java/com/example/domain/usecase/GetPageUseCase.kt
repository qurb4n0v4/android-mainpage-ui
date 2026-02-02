package com.example.domain.usecase

import com.example.domain.model.PageData
import com.example.domain.repository.PageRepository

class GetPageUseCase(
    private val repository: PageRepository
) {
    suspend operator fun invoke(): List<PageData> {
        return repository.getPages()
    }
}
