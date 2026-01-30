package com.example.presentation.ui

import com.example.data.model.PageData

data class MainPageUiState (
    val pages: List<PageData> = emptyList(),
    val pageIndex: Int = 0,
    val searchQuery: String = "",
    val filteredItems: List<String> = emptyList()
)
