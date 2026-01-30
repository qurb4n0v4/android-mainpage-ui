package com.example.presentation.ui

sealed interface MainPageUiEvent {
    data class SearchChangedEvent(val query: String) : MainPageUiEvent
    data class PageChangedEvent(val index: Int) : MainPageUiEvent
    object FabClickedEvent : MainPageUiEvent
    object BottomSheetDismissedEvent : MainPageUiEvent
}
