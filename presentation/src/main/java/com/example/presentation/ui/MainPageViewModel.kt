package com.example.presentation.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.usecase.GetPageUseCase
import com.example.presentation.model.Stats
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MainPageViewModel(
    private val getPageUseCase: GetPageUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(MainPageUiState())
    val state = _state.asStateFlow()
    private val _effect = MutableSharedFlow<MainPageUiEffect>(
        extraBufferCapacity = 1
    )
    val effect = _effect.asSharedFlow()

    init {
        viewModelScope.launch {
            val pages = getPageUseCase()
            _state.update {
                val items = pages.firstOrNull()?.items.orEmpty()
                it.copy(
                    pages = pages,
                    filteredItems = items,
                    stats = calculateStats(items) { itemName ->
                        "Subtitle for $itemName"
                    }
                )
            }
        }
    }

    fun handleEvent(event: MainPageUiEvent) {
        when (event) {
            is MainPageUiEvent.SearchChangedEvent -> filter(event.query)
            is MainPageUiEvent.PageChangedEvent -> {
                val newIndex = if (event.isNext) {
                    nextIndex(_state.value.pageIndex, _state.value.pages.size)
                } else {
                    prevIndex(_state.value.pageIndex, _state.value.pages.size)
                }
                changePage(newIndex)
            }
            MainPageUiEvent.FabClickedEvent -> emitBottomSheet()
            MainPageUiEvent.BottomSheetDismissedEvent -> {
                _effect.tryEmit(MainPageUiEffect.HideBottomSheetEffect)
            }
        }
    }

    private fun changePage(index: Int) {
        val pageItems = _state.value.pages.getOrNull(index)?.items.orEmpty()
        _state.update {
            it.copy(
                pageIndex = index,
                searchQuery = "",
                filteredItems = pageItems,
                stats = calculateStats(pageItems) { itemName ->
                    "Subtitle for $itemName"
                }
            )
        }
    }

    private fun filter(query: String) {
        val pageItems = _state.value.pages[_state.value.pageIndex].items
        val filtered = pageItems.filter { it.contains(query, ignoreCase = true) }

        _state.update {
            it.copy(
                searchQuery = query,
                filteredItems = filtered,
                stats = calculateStats(filtered) { itemName ->
                    "Subtitle for $itemName"
                }
            )
        }
    }

    private fun emitBottomSheet() {
        _effect.tryEmit(MainPageUiEffect.ShowBottomSheetEffect)
    }

    private fun calculateStats(items: List<String>, subtitleProvider: (String) -> String): Stats {
        val map = mutableMapOf<Char, Int>()
        items.forEach { name ->
            name.forEach { c -> map[c] = (map[c] ?: 0) + 1 }
            subtitleProvider(name).forEach { c -> map[c] = (map[c] ?: 0) + 1 }
        }
        val filteredMap = map.filter { it.key != ' ' }

        val top3 = filteredMap.toList()
            .sortedByDescending { it.second }
            .take(3)
        return Stats(items.size, top3)
    }

    private fun nextIndex(current: Int, size: Int): Int {
        return if (current == size - 1) 0 else current + 1
    }

    private fun prevIndex(current: Int, size: Int): Int {
        return if (current == 0) size - 1 else current - 1
    }
}