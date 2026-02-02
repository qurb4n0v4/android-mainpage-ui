package com.example.data.repository

import com.example.data.R
import com.example.domain.model.PageData

object DataSource {
    fun getPages(): List<PageData> {
        return listOf(
            PageData(
                avatar = R.drawable.ic_avatar,
                carouselImage = R.drawable.ic_banner_1,
                items = List(20) { i -> "Item ${i + 1}" }
            ),
            PageData(
                avatar = R.drawable.ic_avatar,
                carouselImage = R.drawable.ic_banner_2,
                items = List(15) { i -> "Fruit ${i + 1}" }
            ),
            PageData(
                avatar = R.drawable.ic_avatar,
                carouselImage = R.drawable.ic_banner_1,
                items = List(12) { i -> "Product ${i + 1}" }
            )
        )
    }
}
