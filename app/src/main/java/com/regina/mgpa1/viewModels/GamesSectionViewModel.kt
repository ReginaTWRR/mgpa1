package com.regina.mgpa1.viewModels

import androidx.lifecycle.ViewModel
import com.regina.mgpa1.logic.SectionPage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

//==CLASSES

// A class to store data related to the Games Section
class GamesSectionViewModel : ViewModel() {
    private val _currentPage = MutableStateFlow<SectionPage?>(value = null)
    val currentPage = _currentPage.asStateFlow()

    fun onPageChanged(newPage: SectionPage) {
        _currentPage.value = newPage
    }

    fun onPageReset() {
        // Reset the page back to the overview page
        _currentPage.value = null
    }
}

//==CLASSES

// A data class that defines a game
data class Game(
    val name: String,
    val page: SectionPage,
    val onEnter: () -> Unit = {}
)
