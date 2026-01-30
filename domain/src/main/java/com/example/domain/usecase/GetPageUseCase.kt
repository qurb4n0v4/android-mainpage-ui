package com.example.domain.usecase

import com.example.data.model.PageData
import com.example.data.repository.DataSource

class GetPageUseCase {

    operator fun invoke(): List<PageData> {
        return DataSource.getPages()
    }
}