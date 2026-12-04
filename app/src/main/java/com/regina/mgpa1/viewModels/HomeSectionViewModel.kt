package com.regina.mgpa1.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.regina.mgpa1.logic.Level
import com.regina.mgpa1.logic.SectionPage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

//==CLASSES

// A class that stores states related to the Home Section
class HomeSectionViewModel(
    val listViewModel: DemonListViewModel
) : ViewModel() {
    private val _currentPage = MutableStateFlow<SectionPage?>(value = null)
    val currentPage = _currentPage.asStateFlow()

    // Store the random demon generated so that it does not refresh when exiting home section
    private val _generatedDemon = MutableStateFlow<Level?>(value = null)
    val generatedDemon = _generatedDemon.asStateFlow()

    init {
        getRandomDemon()
    }

    fun onPageChanged(newPage: SectionPage) {
        _currentPage.value = newPage
    }

    // Function to refresh the Generated Demon
    fun getRandomDemon(){
        // Watch the level list and get the random level once it has loaded
        viewModelScope.launch {
            listViewModel.levelList.collect { levelList ->
                if (_generatedDemon.value == null && levelList.isNotEmpty()) {
                    _generatedDemon.value = levelList.random()
                }
            }
        }
    }

    // Define ViewModel factory
    companion object {
        fun factory(
            listViewModel: DemonListViewModel
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            // This is to remove the warning that we are casting the return value as T
            // without checking it. We wanted to clean the project of warnings and
            // believe that this warning is inapplicable in our situation.
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HomeSectionViewModel(
                    listViewModel = listViewModel
                ) as T
            }
        }
    }
}
