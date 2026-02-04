package com.example.presentation.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.domain.usecase.GetPageUseCase
import com.example.presentation.model.Stats

class MainPageViewModel(
    private val getPageUseCase: GetPageUseCase = GetPageUseCase()
) : ViewModel() {

    private val _state = MutableLiveData(MainPageUiState())
    val state: LiveData<MainPageUiState> = _state

    private val _event = MutableLiveData<MainPageUiEffect>()
    val event: LiveData<MainPageUiEffect> = _event

    private val _stats = MutableLiveData<Stats>()
    val stats: LiveData<Stats> = _stats

    init {
        val pages = getPageUseCase()
        _state.value = MainPageUiState(
            pages = pages,
            filteredItems = pages.firstOrNull()?.items.orEmpty()
        )
    }

    fun handleEvent(event: MainPageUiEvent) {
        when (event) {
            is MainPageUiEvent.SearchChangedEvent -> filter(event.query)
            MainPageUiEvent.FabClickedEvent -> emitBottomSheet()
            MainPageUiEvent.BottomSheetDismissedEvent -> Unit
            else -> Unit
        }
    }

    fun updatePageIndex(newIndex: Int) {
        val pagesCount = _state.value?.pages?.size ?: return
        val correctedIndex = when {
            newIndex < 0 -> pagesCount - 1
            newIndex >= pagesCount -> 0
            else -> newIndex
        }
        val items = _state.value?.pages?.getOrNull(correctedIndex)?.items.orEmpty()
        _state.value = _state.value?.copy(
            pageIndex = correctedIndex,
            searchQuery = "",
            filteredItems = items
        )
    }

    private fun filter(query: String) {
        val items = _state.value?.pages?.getOrNull(_state.value!!.pageIndex)?.items.orEmpty()
        _state.value = _state.value?.copy(
            searchQuery = query,
            filteredItems = items.filter { it.contains(query, ignoreCase = true) }
        )
    }

    private fun emitBottomSheet() {
        val visibleItems = _state.value?.filteredItems.orEmpty()
        _stats.value = calculateStats(
            items = visibleItems,
            subtitleProvider = { "Subtitle for $it" }
        )
        _event.value = MainPageUiEffect.ShowBottomSheetEffect
    }

    private fun calculateStats(
        items: List<String>,
        subtitleProvider: (String) -> String
    ): Stats {
        val charCounts = items
            .flatMap { name ->
                val titleChars = name.asSequence()
                val subtitleChars = subtitleProvider(name).asSequence()
                (titleChars + subtitleChars)
                    .filterNot { it.isWhitespace() }
                    .toList()
            }
            .groupingBy { it }
            .eachCount()

        val top3 = charCounts
            .toList()
            .sortedByDescending { it.second }
            .take(3)

        return Stats(
            itemCount = items.size,
            topChars = top3
        )
    }
}
