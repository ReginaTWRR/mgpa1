package com.regina.mgpa1.sections

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.regina.mgpa1.errorUIs.ErrorState
import com.regina.mgpa1.errorUIs.PreloadedUI
import com.regina.mgpa1.logic.getLevelThumbnail
import com.regina.mgpa1.R
import com.regina.mgpa1.logic.getLevelDetails
import com.regina.mgpa1.logic.Level
import com.regina.mgpa1.logic.LevelDetails
import com.regina.mgpa1.logic.LevelName
import com.regina.mgpa1.logic.PageCode
import com.regina.mgpa1.logic.SectionPage
import com.regina.mgpa1.logic.StandardSearchBar
import com.regina.mgpa1.viewModels.DemonListViewModel
import com.regina.mgpa1.viewModels.DemonSectionViewModel
import com.regina.mgpa1.viewModels.GameCode
import com.regina.mgpa1.viewModels.HomeSearchViewModel
import com.regina.mgpa1.viewModels.HomeSectionViewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

//==CLASSES

// A class that implements the Home section of the App
class HomeAppSection(
    val requestSectionChange: (newSection: NavDestination) -> Unit,
    val requestGameStart: (code: GameCode) -> Unit
) : AppSection(header = "Home") {
    override fun onEnterSection() {}

    @Composable
    override fun SectionLayout() {
        // Here, access the DemonListViewModel and pass it into the DemonSearchViewModel
        // using the custom factory function that we have defined in
        // the DemonSearchViewModel. This helps the app to not crash.
        val listViewModel = viewModel<DemonListViewModel>()

        //For lack of a better fix, this ensures that the search viewmodel and hompageview modek
        //Doesnt get inititalised until the list is properly found
        val checkLevelList by listViewModel.levelList.collectAsState()
        if(checkLevelList.isEmpty())
            return
        val errorLevel = checkLevelList[0]
        if(errorLevel.id == "-1"){
            //Entire list is bad
            ErrorState().ErrorHandler(errorLevel)
            return
        }
        val searchViewModel = viewModel<HomeSearchViewModel>(
            factory = HomeSearchViewModel.factory(listViewModel)
        )

        val searchText = searchViewModel.searchText.collectAsState().value
        val isKeyboardActive = searchViewModel.isKeyboardActive.collectAsState().value
        val searchList by searchViewModel.levelList.collectAsState(initial = emptyList())

        val homeViewModel = viewModel<HomeSectionViewModel>(
            factory = HomeSectionViewModel.factory(
                listViewModel = listViewModel
            )
        )
        val currentPage = homeViewModel.currentPage.collectAsState().value

        val mainPage = remember {
            SectionPage(
                code = PageCode.HOMEMAIN,
                content = {
                    RandomDemon(homeViewModel)
                    Spacer(modifier = Modifier.height(10.dp))
                    DailyChallenge(
                        onClick = {
                            // Go to the Games section and start the Higher Lower game
                            requestGameStart(GameCode.HIGHERORLOWER)
                            requestSectionChange(NavDestination.GAMES)
                        }
                    )
                }
            )
        }

        val searchPage = remember {
            SectionPage(
                code = PageCode.HOMESEARCH,
                content = {
                    SearchBarResults(
                        homeViewModel = homeViewModel,
                        mainPage = mainPage,
                        searchList = searchList,
                        requestSectionChange = requestSectionChange
                    )
                }
            )
        }

        // BackHandler
        var backPressed by remember { mutableStateOf(value = false) }

        //Create a thread to reset the backpressed after 2s
        LaunchedEffect(backPressed) {
            if(backPressed){
                delay(2000.milliseconds)
                backPressed = false
            }
        }

        //Grab the local context
        val context = LocalContext.current
        val currActivity = LocalActivity.current

        BackHandler {
            if(backPressed){
                currActivity?.finish()
            }
            else{
                backPressed = true
                Toast.makeText(context,"Tap again to exit", Toast.LENGTH_SHORT).show()
            }
        }

        // If currentPage is null, "initialise" it to overviewPage
        if (currentPage == null) {
            homeViewModel.onPageChanged(newPage = mainPage)
        }

        // Biggest rendering body
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth(fraction = 0.9f)
                    .fillMaxHeight()
            ) {
                // Render a header on the top of the section to state the title
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = header,
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                SearchBar(searchViewModel, searchText)
                Spacer(modifier = Modifier.height(10.dp))

                LaunchedEffect(key1 = isKeyboardActive) {
                    if (isKeyboardActive) {
                        homeViewModel.onPageChanged(newPage = searchPage)
                    }
                }

                currentPage?.content()
            }
        }
    }
}

//==FUNCTIONS

// A Composable function that renders the search bar
@Composable
fun SearchBar(searchViewModel: HomeSearchViewModel, searchText: String) {
    // To unfocus the text field when the keyboard is down
    val focusManager = LocalFocusManager.current

    // Can only be called in the context of a Composable
    val isKeyboardActive = WindowInsets.ime.getBottom(density = LocalDensity.current) > 0
    var wasKeyboardActive by rememberSaveable {
        mutableStateOf(value = false)
    }

    // This block executes when isKeyboardActive changes
    LaunchedEffect(key1 = isKeyboardActive) {
        // Update the searchViewModel's boolean
        searchViewModel.onKeyboardActivityChanged(isKeyboardActive)

        // Check if the user stopped searching. If so, clear focus
        if (!isKeyboardActive && wasKeyboardActive) {
            focusManager.clearFocus()
        }

        // Update wasSearching
        wasKeyboardActive = isKeyboardActive
    }

    Row (
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.onBackground,
                shape = RoundedCornerShape(size = 10.dp)
            )
    ) {
        Icon(
            painter = painterResource(id = R.drawable.search),
            contentDescription = "Search Icon",
            modifier = Modifier.size(50.dp)
        )

        StandardSearchBar(
            value = searchText,
            onValueChange = searchViewModel::onSearchTextChanged,
            placeholder = {
                Text(text = "Search for a demon...")
            },
            modifier = Modifier.weight(1f)
        )

        IconButton(
            onClick = {
                searchViewModel.onSearchTextChanged(newText = "")
            },
            modifier = Modifier.size(50.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.close),
                contentDescription = "Clear Button"
            )
        }
    }
}

// A Composable function that renders the search bar results
@Composable
fun SearchBarResults(
    homeViewModel: HomeSectionViewModel, mainPage: SectionPage,
    searchList: List<Level>, requestSectionChange: (newSection: NavDestination) -> Unit
) {
    val demonViewModel = viewModel<DemonSectionViewModel>()
    val keyboardController = LocalSoftwareKeyboardController.current

    BackHandler {
        homeViewModel.onPageChanged(newPage = mainPage)
    }

    Column {
        IconButton(
            onClick = {
                keyboardController?.hide()
                homeViewModel.onPageChanged(newPage = mainPage)
            }
        ) {
            Icon(
                painter = painterResource(id = R.drawable.arrow_back),
                contentDescription = "Back Button"
            )
        }
        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            items(searchList) { level ->
                HomeLevelCard(
                    level = level,
                    onClick = {
                        // Hide the keyboard
                        keyboardController?.hide()

                        // On enter, the expanded level should be this one
                        demonViewModel.onExpandedChanged(newExpanded = level)

                        // Go to the Demon section
                        requestSectionChange(NavDestination.DEMON)
                    }
                )
            }
        }
    }
}

// A Composable function that renders a random demon
@Composable
fun RandomDemon(homeViewModel: HomeSectionViewModel) {
    val scope = rememberCoroutineScope()
    val uriHandler = LocalUriHandler.current

    // Access the view model and get the generated demon
    // Need to collect the level list as a state so that this recomposes when the list
    // is done loading in DemonListViewModel. Else, UI will not be updated when the list
    // actually loads.
    val generatedDemon by homeViewModel.generatedDemon.collectAsState()
    val demon = generatedDemon
    var imageLoading by remember { mutableStateOf(false) }
    var refreshKey by remember { mutableIntStateOf(0) }

    // Get level details
    val levelDetails =  produceState<LevelDetails?>(
        initialValue = null,
        refreshKey
    ) {
        //Initial value doesnt get set when keygets refreshed. so we manually do it
        value = null
        if(demon == null || demon.id == "-1"){
            //Dont allow a load if demon is null or is an error
            return@produceState
        }
        value = try {
            getLevelDetails(levelID = demon.level_id)
        } catch (e: Exception) {
            println("RandomDemon: ${e.message}")
            println(e.cause)
            null
        }
    }.value

    if (demon == null || levelDetails == null) {
        PreloadedUI()
        return
    }
    else if(levelDetails.id == "-1"){
        //Response code check for levelDetails
        ErrorState(
            customResolution = {refreshKey++}
        ).ErrorHandler(levelDetails)
        return
    }

    Column (
        horizontalAlignment = Alignment.Start,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Check out this demon!",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(10.dp))

        if(imageLoading){
            PreloadedUI()
        }

        AsyncImage(
            model = getLevelThumbnail(levelID = demon.level_id),
            contentDescription = "${demon.name} thumbnail",
            error = painterResource(android.R.drawable.ic_dialog_alert),
            onLoading = {imageLoading = true},
            onError =  {imageLoading = false},
            onSuccess =  {imageLoading = false}
        )
        Spacer(modifier = Modifier.height(10.dp))

        Column(
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            LevelName(
                level = demon,
                textColor = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(5.dp))

            Button(
                onClick = {
                    // Go to the verification (gameplay) Youtube video
                    scope.launch {
                        val videoURL = levelDetails.verifications[0].video_url
                        uriHandler.openUri(videoURL)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.onBackground,
                    contentColor = MaterialTheme.colorScheme.background
                )
            ) {
                Text(
                    text = "WATCH GAMEPLAY",
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(modifier = Modifier.width(5.dp))

                Icon(
                    painter = painterResource(id = R.drawable.play_circle),
                    contentDescription = "Play Button"
                )
            }
        }
    }
}

// A Composable function that renders the daily challenge
@Composable
fun DailyChallenge(onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.Start,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "DAILY CHALLENGE",
            style = MaterialTheme.typography.titleMedium
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.stadia_controller),
                contentDescription = "Game Icon"
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(text = "Higher or Lower")
            Spacer(modifier = Modifier.width(10.dp))

            Button(
                onClick = {
                    onClick()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.onBackground,
                    contentColor = MaterialTheme.colorScheme.background
                )
            ) {
                Text(text = "PLAY")
            }
        }

        Text(
            text = "Can you guess which demon is harder?",
            color = MaterialTheme.colorScheme.onSecondary
        )
    }
}

// A Composable function that defines how we show the level details in the Home Section
@Composable
fun HomeLevelCard(level: Level, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxSize()
    ) {
        val headerBackground = Modifier.background(Color.Transparent)
        val textColor = MaterialTheme.colorScheme.inverseSurface

        // .then chains another modifier with this one
        val spacerModifier = Modifier
            .height(16.dp)
            .fillMaxWidth().then(other = headerBackground)

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    onClick()
                }.then(other = headerBackground)
        ) {
            Spacer(modifier = spacerModifier)
            LevelName(level, textColor, modifier = Modifier)
            Spacer(modifier = spacerModifier)
        }
    }
}
