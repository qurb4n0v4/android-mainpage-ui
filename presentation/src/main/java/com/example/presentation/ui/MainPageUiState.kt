package com.example.presentation.ui

import com.example.domain.model.PageData
import com.example.presentation.model.Stats

data class MainPageUiState (
    val pages: List<PageData> = emptyList(),
    val pageIndex: Int = 0,
    val searchQuery: String = "",
    val filteredItems: List<String> = emptyList(),
    val stats: Stats? = null
)
