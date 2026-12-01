package com.regina.mgpa1.viewModels

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import com.regina.mgpa1.games.higherLower.MainHigherLowerGame
import com.regina.mgpa1.logic.PageCode
import com.regina.mgpa1.logic.Playable
import com.regina.mgpa1.logic.SectionPage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

//==CLASSES

// A class that stores data related to the Higher Lower game
class HigherLowerViewModel : ViewModel(), Playable {
    private val _game = MutableStateFlow<Game?>(value = null)
    val game = _game.asStateFlow()

    private val _currentPage = MutableStateFlow<HigherLowerPage?>(value = null)
    val currentPage = _currentPage.asStateFlow()

    var mainPage: HigherLowerPage? = null
    var lostPage: HigherLowerPage? = null

    // MainHigherLowerGame updates and resets the gameStreak
    private val _gameStreak = MutableStateFlow(value = 0)
    val gameStreak = _gameStreak.asStateFlow()

    // LostHigherLowerGame reads the uiStreak (Which saves the value of the gameStreak
    // after it is reset to 0)
    private val _uiStreak = MutableStateFlow(value = 0)
    val uiStreak = _uiStreak.asStateFlow()

    override fun enterGame() {
        // Use .let so that the block only runs when mainPage is not null
        mainPage?.let {
            onPageChanged(newPage = it)
        }
    }

    fun initGame(returnOverviewPage: () -> Unit) {
        _game.value = Game(
            name = "HIGHER OR LOWER",
            page = SectionPage(
                code = PageCode.GAMESHIGHERLOWER,
                content = {
                    MainHigherLowerGame(
                        returnOverviewPage = returnOverviewPage
                    ).SectionLayout()
                }
            ),
            onEnter = {
                mainPage?.let {
                    onPageChanged(newPage = it)
                }
            }
        )
    }

    fun onPageChanged(newPage: HigherLowerPage) {
        _currentPage.value = newPage
    }

    fun onStreakIncreased() {
        ++_gameStreak.value
    }

    fun onStreakReset() {
        _uiStreak.value = _gameStreak.value
        _gameStreak.value = 0
    }
}

//==CLASSES

// A data class that defines a games page
data class HigherLowerPage(
    val code: HigherLowerPageCode,
    val content: @Composable () -> Unit
)

// An enum class that stores a code for each page, used to reliably identify a page
enum class HigherLowerPageCode {
    MAINHIGHERLOWER, LOSTHIGHERLOWER
}

// An enum class that defines the choices a user can make
enum class UserChoice {
    NONE, HIGHER, LOWER
}
