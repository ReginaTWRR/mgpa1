package com.regina.mgpa1.games.higherLower

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.Crossfade
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Text
import androidx.compose.ui.res.painterResource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.regina.mgpa1.ErrorUIs.ErrorState
import com.regina.mgpa1.ErrorUIs.preLoadedUI
import com.regina.mgpa1.sections.AppSection
import com.regina.mgpa1.logic.GetLevelThumbnail
import com.regina.mgpa1.logic.Level
import com.regina.mgpa1.R
import com.regina.mgpa1.logic.AnimatedNumber
import com.regina.mgpa1.logic.BrushTitle
import com.regina.mgpa1.logic.OutlinedHeadline
import com.regina.mgpa1.logic.RenderMessage
import com.regina.mgpa1.logic.StandardTitle
import com.regina.mgpa1.viewModels.ChoiceResult
import com.regina.mgpa1.viewModels.DemonListViewModel
import com.regina.mgpa1.viewModels.GuessLevelData
import com.regina.mgpa1.viewModels.HigherLowerPage
import com.regina.mgpa1.viewModels.HigherLowerPageCode
import com.regina.mgpa1.viewModels.HigherLowerViewModel
import com.regina.mgpa1.viewModels.Revelation
import com.regina.mgpa1.viewModels.UserChoice
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

//==CLASSES

// A class that implements the main Higher Lower game
class MainHigherLowerGame (
    val returnOverviewPage: () -> Unit
) : AppSection(header = "Main Higher/Lower") {
    override fun onEnterSection() {}

    @Composable
    override fun SectionLayout() {
        // Access the list view model
        val listViewModel = viewModel<DemonListViewModel>()

        // Access the game view model
        val gameViewModel = viewModel<HigherLowerViewModel>(
            factory = HigherLowerViewModel.factory(listViewModel)
        )

        val currentPage = gameViewModel.currentPage.collectAsState().value

        // Define the main page
        gameViewModel.mainPage = HigherLowerPage(
            code = HigherLowerPageCode.MAINHIGHERLOWER,
            content = {
                MainContent(
                    gameViewModel, listViewModel,
                    gameViewModel.lostPage, returnOverviewPage
                )
            }
        )

        // Define the lost page
        gameViewModel.lostPage = HigherLowerPage(
            code = HigherLowerPageCode.LOSTHIGHERLOWER,
            content = {
                LostHigherLowerGame(
                    returnOverviewPage
                ).SectionLayout()
            }
        )

        // Initialise the currentPage to mainPage
        val mainPage = gameViewModel.mainPage

        if (mainPage == null) {
            preLoadedUI()
            return
        }

        if (currentPage == null)
        {
            gameViewModel.onPageChanged(newPage = mainPage)
        }

        Crossfade(
            targetState = currentPage
        ) { screen ->
            screen?.content()
        }
    }
}

//==FUNCTIONS

// A Composable function that renders the main content of the higher lower game
@Composable
fun MainContent(
    gameViewModel: HigherLowerViewModel,
    listViewModel: DemonListViewModel,
    lostPage: HigherLowerPage?,
    returnOverviewPage: () -> Unit
) {
    val knownLevel = gameViewModel.knownLevel.collectAsState().value
    val guessLevel = gameViewModel.guessLevel.collectAsState().value
    val isRevealing = gameViewModel.isRevealing.collectAsState().value
    val choiceResult = gameViewModel.choiceResult.collectAsState().value
    val streak = gameViewModel.gameStreak.collectAsState().value
    val shouldShowPanel = gameViewModel.shouldShowPanel.collectAsState().value

    // Access the list view model and get the 2 random levels
    val levelList by listViewModel.levelList.collectAsState()

    if(levelList.isEmpty()) return

    val errorLevel = levelList[0]

    if(errorLevel.id == "-1") {
        //Center both button and Error UI.
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            ErrorState().ErrorHandler(errorLevel)
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    returnOverviewPage()
                }
            ) {
                Text("return to Games Page")
            }
        }

        return
    }

    if (
        lostPage == null ||
        knownLevel == null || guessLevel == null
    ) {
        preLoadedUI()
        return
    }

    val knownPos = knownLevel.position
    val guessPos = guessLevel.position

    if (knownPos == null || guessPos == null) {
        RenderMessage(
            text = "Game failed to load.",
            modifier = Modifier.fillMaxWidth()
        )
        return
    }

    BackHandler {
        // Go back to the Games section
        returnOverviewPage()
    }

    // Used to overlay the ChoiceButtons over everything else
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.fillMaxSize()
    ) {
        //Base box
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            //Stat tracker region
            StreakTracker(
                streak = streak,
                onClick = {
                    if (!isRevealing) {
                        gameViewModel.onEnter()
                    }
                }
            )

            //Known Region
            LevelRegion(
                modifier = Modifier.weight(0.5f),
                header = "KNOWN",
                level = knownLevel,
                position = knownPos,
                transitionSpec = {
                (slideInVertically { height -> height * 2 } + fadeIn() togetherWith
                        slideOutVertically { height -> -height } + fadeOut())
                    .using(
                        SizeTransform(clip = false)
                    )
                }
            )

            //Guess Region
            LevelRegion(
                modifier = Modifier.weight(0.5f),
                header = "GUESS",
                level = guessLevel,
                position = guessPos,
                guessLevelData = GuessLevelData(
                    onRegionClick = {
                        if (!isRevealing) {
                            gameViewModel.onPanelShow()
                        }
                    },
                    Revelation(
                        isRevealing = isRevealing,
                        animateToPos = knownPos,
                        onRevelationFinished = {
                            gameViewModel.onAnimationFinished()
                        }
                    )
                ),
                choiceResult = choiceResult
            )
        }

        AnimatedVisibility(
            visible = shouldShowPanel,
            enter = slideInVertically() + expandVertically() + fadeIn(),
            exit = slideOutVertically() + shrinkVertically() + fadeOut()
        ) {
            ChoicePanel(
                guessLevel, knownLevel,
                onChoiceMade = { choice ->
                    gameViewModel.onChoiceMade(choice)
                }
            )
        }
    }
}

// A Composable function that renders the game streak
@Composable
fun StreakTracker(streak: Int, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .background(color = MaterialTheme.colorScheme.secondaryContainer)
            .fillMaxWidth()
    ) {
        // Streak display
        Text(
            text = "Streak:",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(all = 10.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))

        AnimatedNumber(
            number = streak,
            style = MaterialTheme.typography.headlineLarge
        )

        Spacer(modifier = Modifier.weight(1f))

        // Reset button
        Button(
            onClick = onClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.onSecondary,
                contentColor = MaterialTheme.colorScheme.inverseSurface
            )
        ) {
            Text(
                text = "RESET",
                style = MaterialTheme.typography.labelLarge
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
    }
}

// A Composable function that renders a level region
@Composable
fun LevelRegion(
    modifier: Modifier,
    header: String,
    level: Level,
    position: Int,
    // Since we are using a URL (imageRequest) as the targetState for the animation,
    // we pass in a String as the AnimatedContent animates between different strings.
    transitionSpec: AnimatedContentTransitionScope<String>.() -> ContentTransform = {
        fadeIn() togetherWith fadeOut()
    },
    guessLevelData: GuessLevelData? = null,
    choiceResult: ChoiceResult = ChoiceResult.NONE
) {
    var imageLoading by remember { mutableStateOf(false) } //Check if we need to load preloaded or image

    var boxBorderColor = MaterialTheme.colorScheme.secondaryContainer

    if (guessLevelData != null) {
        if (choiceResult == ChoiceResult.RIGHT) {
            boxBorderColor = Color.Green
        } else if (choiceResult == ChoiceResult.WRONG) {
            boxBorderColor = Color.Red
        }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .background(Color("#2E2E5A".toColorInt()))
            .border(
                width = 2.dp,
                color = boxBorderColor,
                shape = RoundedCornerShape(size = 10.dp)
            )
            .clickable {
                //Only allow input when images are done loading
                if(!imageLoading){
                    guessLevelData?.onRegionClick()
                }
            }
            .fillMaxSize()
    ) {
        // Loading the background image
        val imageRequest: String = GetLevelThumbnail(LevelID = level.level_id)

        AnimatedContent(
            targetState = imageRequest,
            transitionSpec = transitionSpec
        ) { targetRequest ->
            AsyncImage(
                model = targetRequest,
                contentDescription = "Thumbnail",
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
                onLoading = {imageLoading = true},
                onError =  {imageLoading = false},
                onSuccess =  {imageLoading = false}
            )
        }

        if(imageLoading){
            preLoadedUI()
            return //Dont load the text until the image has loaded as well
        }

        Column(
            modifier = Modifier.fillMaxHeight(fraction = 0.95f)
        ) {
            Box(
                contentAlignment = Alignment.TopCenter,
                modifier = Modifier
                    .weight(0.5f)
                    .fillMaxSize()
            ) {
                Text(
                    text = header,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.onBackground,
                            shape = RoundedCornerShape(size = 25.dp)
                        )
                        .background(
                            color = MaterialTheme.colorScheme.background.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(size = 25.dp)
                        )
                        .padding(all = 10.dp)
                )
            }

            Box(
                contentAlignment = Alignment.BottomStart,
                modifier = Modifier.weight(0.5f)
            ) {
                PlacementCard(
                    levelName = level.name,
                    position = position,
                    guessLevelData = guessLevelData
                )
            }
        }
    }
}

// A Composable function that renders information about a level's placement
@Composable
fun PlacementCard(levelName: String, position: Int, guessLevelData: GuessLevelData? = null) {
    val positionValue =
        if (
            guessLevelData?.revelation == null || guessLevelData.revelation.isRevealing
        ) position.toString()
        else "???"

    Row {
        Spacer(modifier = Modifier.width(5.dp))

        Column(
            modifier = Modifier
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.onBackground,
                    shape = RoundedCornerShape(size = 10.dp)
                )
                .background(
                    color = MaterialTheme.colorScheme.background.copy(alpha = 0.75f),
                    shape = RoundedCornerShape(size = 10.dp)
                )
        ) {
            Text(
                text = "PLACEMENT",
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.75f),
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(all = 5.dp)
            )

            Row {
                Text(
                    text = "#",
                    style = MaterialTheme.typography.headlineLarge,
                    modifier = Modifier.padding(all = 5.dp)
                )

                if (guessLevelData?.revelation != null) {
                    AnimatedPositionReveal(position, guessLevelData.revelation)
                } else {
                    Text(
                        text = positionValue,
                        style = MaterialTheme.typography.headlineLarge,
                        modifier = Modifier.padding(all = 5.dp)
                    )
                }
            }

            Text(
                text = levelName,
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.padding(all = 5.dp)
            )
        }
    }
}

// A Composable function that renders the position reveal animation
@Composable
fun AnimatedPositionReveal(position: Int, revelation: Revelation) {
    val animatedPosition = remember {
        Animatable(initialValue = position.toFloat())
    }

    val targetValue = revelation.animateToPos.toFloat()

    LaunchedEffect(key1 = revelation.isRevealing) {
        if (!revelation.isRevealing) {
            animatedPosition.snapTo(targetValue = targetValue)
            return@LaunchedEffect
        }

        animatedPosition.animateTo(
            targetValue = position.toFloat(),
            animationSpec = tween(
                durationMillis = 1000,
                delayMillis = 50,
                easing = LinearEasing
            )
        )

        // Have a short delay after the animation finishes
        delay(timeMillis = 500)

        revelation.onRevelationFinished()
    }

    val animatedValue = animatedPosition.value.roundToInt()
    val positionValue = if (revelation.isRevealing) animatedValue.toString() else "???"

    Text(
        text = positionValue,
        style = MaterialTheme.typography.headlineLarge,
        modifier = Modifier.padding(all = 5.dp)
    )
}

// A Composable function that presents the user with higher / lower choice buttons
@Composable
fun ChoicePanel(
    guessLevel: Level, knownLevel: Level, onChoiceMade: (UserChoice) -> Unit
) {
    BackHandler {
        onChoiceMade(UserChoice.NONE)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize(fraction = 0.75f)
            .border(
                width = 2.dp,
                color = MaterialTheme.colorScheme.onBackground,
                shape = RoundedCornerShape(size = 10.dp)
            )
            .background(color = MaterialTheme.colorScheme.background)
    ) {
        val guessGradient = listOf(
            MaterialTheme.colorScheme.onSecondary,
            MaterialTheme.colorScheme.onBackground
        )
        val knownGradient = listOf(
            Color.Gray,
            MaterialTheme.colorScheme.inverseSurface
        )

        Box(
            modifier = Modifier.weight(1f)
        ) {
            // Exit button
            IconButton(
                onClick = {
                    onChoiceMade(UserChoice.NONE)
                },
                modifier = Modifier
                    .size(50.dp)
                    .align(Alignment.TopEnd)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.close),
                    contentDescription = "Close Button"
                )
            }

            // Question text
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                FlowRow {
                    StandardTitle(text = "Is")
                    Spacer(modifier = Modifier.width(5.dp))
                    BrushTitle(text = guessLevel.name, colors = guessGradient)
                }
                Spacer(modifier = Modifier.height(5.dp))

                OutlinedHeadline(
                    text = "HIGHER or LOWER",
                    outlinedColor = MaterialTheme.colorScheme.onSecondary,
                    fillColor = MaterialTheme.colorScheme.onBackground,
                    outlineWidth = 2.dp
                )
                Spacer(modifier = Modifier.height(5.dp))

                FlowRow {
                    StandardTitle(text = "than")
                    Spacer(modifier = Modifier.width(5.dp))
                    BrushTitle(text = knownLevel.name, colors = knownGradient)
                    StandardTitle(text = "?")
                }
            }
        }

        // Choice buttons
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.weight(1f)
        ) {
            // Higher button
            ChoiceButton(
                onButtonClick = {
                    onChoiceMade(UserChoice.HIGHER)
                },
                painterID = R.drawable.keyboard_arrow_up,
                contentDescription = "Higher"
            )
            Spacer(modifier = Modifier.height(10.dp))

            // Lower button
            ChoiceButton(
                onButtonClick = {
                    onChoiceMade(UserChoice.LOWER)
                },
                painterID = R.drawable.keyboard_arrow_down,
                contentDescription = "Lower"
            )
        }
    }
}

// A Composable function that defines the appearance of a choice button
@Composable
fun ChoiceButton(
    onButtonClick: () -> Unit, @DrawableRes painterID: Int, contentDescription: String
) {
    OutlinedIconButton(
        onClick = {
            onButtonClick()
        },
        border = BorderStroke(
            width = 2.dp,
            color = MaterialTheme.colorScheme.onBackground
        ),
        colors = IconButtonDefaults.outlinedIconButtonColors(
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.onBackground
        ),
        modifier = Modifier.size(112.5.dp)
    ) {
        Icon(
            painter = painterResource(id = painterID),
            contentDescription = contentDescription,
            modifier = Modifier.fillMaxSize(fraction = 0.75f)
        )
    }
}
