package com.regina.mgpa1.viewModels

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.regina.mgpa1.games.higherLower.MainHigherLowerGame
import com.regina.mgpa1.logic.Level
import com.regina.mgpa1.logic.PageCode
import com.regina.mgpa1.logic.Playable
import com.regina.mgpa1.logic.SectionPage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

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
    private val _guessLevel = MutableStateFlow<Level?>(value = null)
    val guessLevel = _guessLevel.asStateFlow()
    private val _nextGuessLevel = MutableStateFlow<Level?>(value = null)

    private var hasRandomised = false

    private var userChoice = UserChoice.NONE

    private val _choiceResult = MutableStateFlow(value = ChoiceResult.NONE)
    val choiceResult = _choiceResult.asStateFlow()

    // Boolean flag to track whether we are currently revealing the guess level's position
    private val _isRevealing = MutableStateFlow(value = false)
    val isRevealing = _isRevealing.asStateFlow()

    // MainHigherLowerGame updates and resets the gameStreak
    private val _gameStreak = MutableStateFlow(value = 0)
    val gameStreak = _gameStreak.asStateFlow()
    // LostHigherLowerGame reads the uiStreak (Which saves the value of the gameStreak
    // after it is reset to 0)
    private val _uiStreak = MutableStateFlow(value = 0)
    val uiStreak = _uiStreak.asStateFlow()

    private val _shouldShowPanel = MutableStateFlow(value = false)
    val shouldShowPanel = _shouldShowPanel.asStateFlow()

    init {
        viewModelScope.launch {
            // .first is a suspending function that collects the flow, checks each value
            // against our condition, and returns the first value that matches. In this
            // case, when our list's size is >= 3, we exit the first block and
            // randomise the levels.
            listViewModel.levelList.first{
                it.size >= 3
            }

            randomiseLevels()
            hasRandomised = true
        }
    }

    override fun onEnter() {
        // Use .let so that the block only runs when mainPage is not null
        mainPage?.let {
            onPageChanged(newPage = it)
        }

        _gameStreak.value = 0
        _uiStreak.value = 0

        hasRandomised = false
        randomiseLevels()
        hasRandomised = true
    }

    fun initGame(returnOverviewPage: () -> Unit) {
        _game.value = Game(
            code = GameCode.HIGHERORLOWER,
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
                onEnter()
            }
        )
    }

    fun onChoiceMade(choice: UserChoice) {
        recordChoice(choice)
    }

    // A function that gets the "3" random levels that we want to access for the game
    private fun randomiseLevels() {
        if (hasRandomised) return

        // When this function is called, the level list should already be loaded.
        // But do a guard just in case
        if (levelList.isEmpty()) return

        // Kotlin functions to randomise the list and get 3 DIFFERENT values from it
        val randomLevels = levelList.shuffled().take(n = 3)

        _knownLevel.value = randomLevels[0]
        _guessLevel.value = randomLevels[1]
        _nextGuessLevel.value = randomLevels[2]
    }

    // A function that records the user's choice
    private fun recordChoice(choice: UserChoice) {
        // Stop showing the choice panel
        _shouldShowPanel.value = false

        // Check if the choice is valid
        if (choice == UserChoice.NONE) return

        // Smart cast the positions
        val knownLevel = _knownLevel.value
        val guessLevel = _guessLevel.value

        if (knownLevel == null || guessLevel == null) return

        val knownPos = knownLevel.position
        val guessPos = guessLevel.position

        if (knownPos == null || guessPos == null) return

        // Update the internal choice variable and evaluate it
        userChoice = choice
        evaluateChoice(userChoice, guessPos, knownPos)

        // Update the isRevealing bool, start the revelation animation
        _isRevealing.value = true
    }

    // A function that resolves when the user makes a choice
    private fun resolveChoice() {
        if (userChoice == UserChoice.NONE) return

        val knownLevel = _knownLevel.value
        val guessLevel = _guessLevel.value
        val nextGuessLevel = _nextGuessLevel.value

        if (knownLevel == null || guessLevel == null || nextGuessLevel == null) return

        // Respond to the evaluation
        if (_choiceResult.value == ChoiceResult.RIGHT) {
            // Go next round
            _knownLevel.value = guessLevel
            _guessLevel.value = nextGuessLevel

            // Get random from the list that
            // excludes knownLevel & unknownLevel
            _nextGuessLevel.value = levelList.filter{
                it.id != _knownLevel.value?.id && it.id != _guessLevel.value?.id
            }.randomOrNull()

            // Increase game streak
            ++_gameStreak.value
        } else if (_choiceResult.value == ChoiceResult.WRONG) {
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

        hasRandomised = false
        userChoice = UserChoice.NONE
    }

    // A function that evaluates whether the user's choice is correct
    private fun evaluateChoice(choice: UserChoice, guessPos: Int, knownPos: Int) {
        // Note: We are evaluating RANKINGS. Higher pos = smaller int
        _choiceResult.value = when (choice) {
            UserChoice.HIGHER ->
                if (guessPos < knownPos) ChoiceResult.RIGHT else ChoiceResult.WRONG
            UserChoice.LOWER ->
                if (guessPos > knownPos) ChoiceResult.RIGHT else ChoiceResult.WRONG
            else -> ChoiceResult.NONE
        }
    }

    fun onAnimationFinished() {
        resolveChoice()

        _choiceResult.value = ChoiceResult.NONE
        _isRevealing.value = false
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
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            // This is to remove the warning that we are casting the return value as T
            // without checking it. We wanted to clean the project of warnings and
            // believe that this warning is inapplicable in our situation.
            @Suppress("UNCHECKED_CAST")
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

// A data class that stores data for a guess level
data class GuessLevelData(
    val onRegionClick: () -> Unit,
    val revelation: Revelation
)

// A data class that stores data for a level position revelation
data class Revelation(
    val isRevealing: Boolean,
    val animateToPos: Int,
    val onRevelationFinished: () -> Unit
)

// An enum class that stores a code for each page, used to reliably identify a page
enum class HigherLowerPageCode {
    MAINHIGHERLOWER, LOSTHIGHERLOWER
}

// An enum class that defines the choices a user can make
enum class UserChoice {
    NONE, HIGHER, LOWER
}

// An enum class that defines the possible choice results
enum class ChoiceResult {
    NONE, RIGHT, WRONG
}
