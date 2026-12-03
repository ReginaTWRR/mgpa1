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

    // If _pendingGame != null, going to the Games Section will launch a game immediately
    private val _pendingGame = MutableStateFlow<GameCode?>(value = null)
    val pendingGame = _pendingGame.asStateFlow()

    fun enterGame(game: Game) {
        onPageChanged(newPage = game.page)
        game.onEnter()
    }

    fun requestPendingGame(code: GameCode) {
        _pendingGame.value = code
    }

    fun clearPendingGame() {
        _pendingGame.value = null
    }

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
    val code: GameCode,
    val name: String,
    val page: SectionPage,
    val onEnter: () -> Unit = {}
)

// An enum class that stores a code for each game, used to reliably identify a game
enum class GameCode {
    HIGHERORLOWER
}
