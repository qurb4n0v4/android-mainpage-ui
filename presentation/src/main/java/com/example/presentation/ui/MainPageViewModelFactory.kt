package com.example.presentation.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.domain.usecase.GetPageUseCase

class MainPageViewModelFactory(
    private val getPageUseCase: GetPageUseCase
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainPageViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainPageViewModel(getPageUseCase) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
