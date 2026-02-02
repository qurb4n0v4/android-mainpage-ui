package com.example.data.repository

import com.example.domain.model.PageData
import com.example.domain.repository.PageRepository
import com.example.data.local.PageLocalDataSource

class PageRepositoryImpl(
    private val localDataSource: PageLocalDataSource
) : PageRepository {

    override suspend fun getPages(): List<PageData> {
        return localDataSource.getPages().map { entity ->
            PageData(
                avatar = entity.avatar,
                carouselImage = entity.carouselImage,
                items = entity.items.split(",")
            )
        }
    }
}
