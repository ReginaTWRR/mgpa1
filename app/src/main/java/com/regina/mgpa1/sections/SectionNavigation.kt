package com.regina.mgpa1.sections

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.Image
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.regina.mgpa1.R
import com.regina.mgpa1.viewModels.GameCode
import com.regina.mgpa1.viewModels.GamesSectionViewModel
import kotlinx.coroutines.launch

//==CLASSES

//An enum class to store where each nav button needs to go to
enum class NavDestination(
    val label: String,
    @param:DrawableRes val icon : Int,
    val contentDescription: String
){
    HOME(
        label = "Home",
        icon = R.drawable.home_page_icon,
        contentDescription = "Home"
    ),
    DEMON(
        label = "Demon List",
        icon = R.drawable.demon_page_icon,
        contentDescription = "Demon List"
    ),
    GAMES(
        label = "Games",
        icon = R.drawable.games_page_icon,
        contentDescription = "Games"
    ),
    LOGIN(
        label = "Login",
        icon = R.drawable.login_page_icon,
        contentDescription = "Login"
    )
}

// A data class to group a NavDestination and AppSection together
data class NavSection(
    val destination: NavDestination,
    val section: AppSection
)

// A class to group functions related to section navigation
class SectionNavigation {
    //==FUNCTIONS

    //Renders the Navbar and the buttons within it
    //This is a test func before I actually build the proper UI
    //Regina: Edited this function to implement swipe navigation.
    @Composable
    fun NavigationBar() {
        val destinations = NavDestination.entries

        val pagerState = rememberPagerState(
            initialPage = NavDestination.HOME.ordinal,
            pageCount = { destinations.size }
        )

        val scope = rememberCoroutineScope()

        val keyboardController = LocalSoftwareKeyboardController.current
        val focusManager = LocalFocusManager.current

        LaunchedEffect(key1 = pagerState.isScrollInProgress) {
            if (pagerState.isScrollInProgress) {
                keyboardController?.hide()
                focusManager.clearFocus()
            }
        }

        // Lambda function to request for a change in the section
        val requestSectionChange: (newSection: NavDestination) -> Unit = { newSection ->
            if (pagerState.currentPage != newSection.ordinal) {
                // If we are not already in this section
                scope.launch {
                    pagerState.animateScrollToPage(newSection.ordinal)
                }
            }
        }

        val gamesViewModel = viewModel<GamesSectionViewModel>()

        // Lambda function to request for a game to start when the Games Section is opened
        val requestGameStart: (code: GameCode) -> Unit = { code ->
            gamesViewModel.requestPendingGame(code)
        }

        // List of nav sections
        val navSections = listOf(
            NavSection(
                destination = NavDestination.HOME,
                section = HomeAppSection(requestSectionChange, requestGameStart)
            ),
            NavSection(
                destination = NavDestination.DEMON,
                section = DemonAppSection()
            ),
            NavSection(
                destination = NavDestination.GAMES,
                section = GamesAppSection(gamesViewModel)
            ),
            NavSection(
                destination = NavDestination.LOGIN,
                section = LoginAppSection()
            )
        )

        //Handle Backward navigation gestures || Note: might have issues because we dont do any priority handling
        BackHandler {
            scope.launch {
                pagerState.animateScrollToPage(0)
            }
        }

        //Use this as the main UI Holder
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            bottomBar = {
                BottomAppBar{
                    //NavBar - tie the Inset logic
                    NavigationBar(windowInsets = NavigationBarDefaults.windowInsets){
                        destinations.forEachIndexed { index, destination ->
                            //Create new nav Buttons
                            NavigationBarItem(
                                selected = pagerState.currentPage == index,
                                onClick = {
                                    navSections[index].section.onEnterSection()

                                    scope.launch {
                                        pagerState.animateScrollToPage(index)
                                    }
                                },
                                icon = {
                                    //my SVG files REFUSE to cooperate so this will be empty for now
                                    Image(
                                        painter = painterResource(id = destination.icon),
                                        contentDescription = destination.contentDescription
                                    )
                                },
                                label = { Text(text = destination.label) }
                            )
                        }
                    }
                }
            } //Lambda
        ) { innerPadding ->
            //Main Content. Note: The content (the list UI and allat shouldnt exist here at ALL. They
            //should be in their own classes which gets handled by the loader
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues = innerPadding)
            ) { section ->
                navSections[section].section.SectionLayout()
            }
        }
    }
}
