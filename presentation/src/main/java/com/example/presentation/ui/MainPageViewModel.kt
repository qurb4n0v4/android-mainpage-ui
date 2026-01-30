package com.example.presentation.ui

import androidx.lifecycle.ViewModel
import com.example.domain.usecase.GetPageUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MainPageViewModel(
    private val getPageUseCase: GetPageUseCase = GetPageUseCase()
) : ViewModel() {

    private val _state = MutableStateFlow(MainPageUiState())
    val state = _state.asStateFlow()
    private val _effect = MutableSharedFlow<MainPageUiEffect>()
    val effect = _effect.asSharedFlow()

    init {
        val pages = getPageUseCase()
        _state.update {
            it.copy(pages = pages, filteredItems = pages.firstOrNull()?.items.orEmpty())
        }
    }

    fun handleEvent(event: MainPageUiEvent) {
        when (event) {
            is MainPageUiEvent.SearchChangedEvent -> filter(event.query)
            is MainPageUiEvent.PageChangedEvent -> changePage(event.index)
            MainPageUiEvent.FabClickedEvent -> emitBottomSheet()
            MainPageUiEvent.BottomSheetDismissedEvent -> Unit
        }
    }

    private fun changePage(index: Int) {
        val items = _state.value.pages.getOrNull(index)?.items.orEmpty()
        _state.update {
            it.copy(pageIndex = index, searchQuery = "", filteredItems = items)
        }
    }

    private fun filter(query: String) {
        val items = _state.value.pages[_state.value.pageIndex].items
        _state.update {
            it.copy(searchQuery = query, filteredItems = items.filter {
                it.contains(query, ignoreCase = true)
            })
        }
    }

    private fun emitBottomSheet() {
        _effect.tryEmit(MainPageUiEffect.ShowBottomSheetEffect)
    }
}