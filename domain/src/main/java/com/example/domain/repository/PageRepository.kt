package com.example.domain.repository

import com.example.domain.model.PageData

interface PageRepository {
    suspend fun getPages(): List<PageData>
}
