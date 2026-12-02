package com.regina.mgpa1.viewModels

import androidx.lifecycle.ViewModel
import com.regina.mgpa1.logic.Level
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

//==CLASSES

// A class that stores data related to the Demon Section
class DemonSectionViewModel : ViewModel() {
    private val _expandedOnEnter = MutableStateFlow<Level?>(value = null)
    val expandedOnEnter = _expandedOnEnter.asStateFlow()

    fun onExpandedChanged(newExpanded: Level) {
        _expandedOnEnter.value = newExpanded
        newExpanded.expanded = true
    }
    fun removeExpand(){
        _expandedOnEnter.value = null
    }
}
