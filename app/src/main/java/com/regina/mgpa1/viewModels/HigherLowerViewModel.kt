package com.regina.mgpa1.viewModels

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.regina.mgpa1.games.higherLower.MainHigherLowerGame
import com.regina.mgpa1.games.higherLower.evaluateChoice
import com.regina.mgpa1.logic.Level
import com.regina.mgpa1.logic.PageCode
import com.regina.mgpa1.logic.Playable
import com.regina.mgpa1.logic.SectionPage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

//==CLASSES

// A class that stores data related to the Higher Lower game
class HigherLowerViewModel(
    val listViewModel: DemonListViewModel
) : ViewModel(), Playable {
    private val levelList: List<Level>
        get() = listViewModel.levelList.value

    private val _game = MutableStateFlow<Game?>(value = null)
    val game = _game.asStateFlow()

    private val _currentPage = MutableStateFlow<HigherLowerPage?>(value = null)
    val currentPage = _currentPage.asStateFlow()

    var mainPage: HigherLowerPage? = null
    var lostPage: HigherLowerPage? = null

    private val _knownLevel = MutableStateFlow<Level?>(value = null)
    val knownLevel = _knownLevel.asStateFlow()
    private val _unknownLevel = MutableStateFlow<Level?>(value = null)
    val unknownLevel = _unknownLevel.asStateFlow()
    private val _nextUnknownLevel = MutableStateFlow<Level?>(value = null)
    val nextUnknownLevel = _nextUnknownLevel.asStateFlow()

    // MainHigherLowerGame updates and resets the gameStreak
    private val _gameStreak = MutableStateFlow(value = 0)
    val gameStreak = _gameStreak.asStateFlow()
    // LostHigherLowerGame reads the uiStreak (Which saves the value of the gameStreak
    // after it is reset to 0)
    private val _uiStreak = MutableStateFlow(value = 0)
    val uiStreak = _uiStreak.asStateFlow()

    private val _shouldShowPanel = MutableStateFlow(value = false)
    val shouldShowPanel = _shouldShowPanel.asStateFlow()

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

    fun randomiseLevels() {
        // Kotlin functions to randomise the list and get 3 DIFFERENT values from it
        val randomLevels = levelList.shuffled().take(n = 3)

        _knownLevel.value = randomLevels[0]
        _unknownLevel.value = randomLevels[1]
        _nextUnknownLevel.value = randomLevels[2]
    }

    fun onChoiceMade(choice: UserChoice) {
        _shouldShowPanel.value = false

        if (choice == UserChoice.NONE) return

        val knownLevel = _knownLevel.value
        val unknownLevel = _unknownLevel.value
        val nextUnknownLevel = _nextUnknownLevel.value

        if (knownLevel == null || unknownLevel == null || nextUnknownLevel == null) return

        val unknownPos = unknownLevel.position
        val knownPos = knownLevel.position

        if (unknownPos == null || knownPos == null) return

        val isChoiceCorrect = evaluateChoice(
            choice, unknownPos, knownPos
        )

        // Respond to the evaluation
        if (isChoiceCorrect) {
            // Go next round
            _knownLevel.value = unknownLevel
            _unknownLevel.value = nextUnknownLevel

            // Get random from the list that
            // excludes knownLevel & unknownLevel
            _nextUnknownLevel.value = levelList.filter{
                it.id != knownLevel.id && it.id != unknownLevel.id
            }.randomOrNull()

            // Increase game streak
            ++_gameStreak.value
        } else {
            // Reset game streak
            _uiStreak.value = _gameStreak.value
            _gameStreak.value = 0

            // Go to the game lost page
            val newPage = lostPage
            if (newPage != null)
            {
                onPageChanged(newPage = newPage)
            }
        }
    }

    fun onPageChanged(newPage: HigherLowerPage) {
        _currentPage.value = newPage
    }

    fun onPanelShow() {
        _shouldShowPanel.value = true
    }

    // Define ViewModel factory
    companion object {
        fun factory(
            listViewModel: DemonListViewModel
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return HigherLowerViewModel(listViewModel) as T
                }
            }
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
