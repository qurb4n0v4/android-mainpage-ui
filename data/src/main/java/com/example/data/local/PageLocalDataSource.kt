package com.example.data.local

import com.example.data.R
import com.example.data.local.entity.PageEntity

class PageLocalDataSource {

    suspend fun getPages(): List<PageEntity> {
        return listOf(
            PageEntity(
                avatar = R.drawable.ic_avatar,
                carouselImage = R.drawable.ic_banner_1,
                items = (1..20).joinToString(",") { "Item $it" }
            ),
            PageEntity(
                avatar = R.drawable.ic_avatar,
                carouselImage = R.drawable.ic_banner_2,
                items = (1..15).joinToString(",") { "Fruit $it" }
            ),
            PageEntity(
                avatar = R.drawable.ic_avatar,
                carouselImage = R.drawable.ic_banner_1,
                items = (1..12).joinToString(",") { "Fruit $it" }
            )
        )
    }
}
