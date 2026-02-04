package com.example.presentation.ui

sealed interface MainPageUiEvent {
    data class SearchChangedEvent(val query: String) : MainPageUiEvent
    data class PageChangedEvent(val isNext: Boolean) : MainPageUiEvent
    object FabClickedEvent : MainPageUiEvent
    object BottomSheetDismissedEvent : MainPageUiEvent
}
