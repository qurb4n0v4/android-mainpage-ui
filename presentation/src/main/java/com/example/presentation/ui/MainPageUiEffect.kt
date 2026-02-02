package com.example.presentation.ui

sealed interface MainPageUiEffect {
    object ShowBottomSheetEffect : MainPageUiEffect
    object HideBottomSheetEffect : MainPageUiEffect
}
