package com.regina.mgpa1.sections

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.regina.mgpa1.errorUIs.ErrorState
import com.regina.mgpa1.errorUIs.PreloadedUI
import com.regina.mgpa1.logic.buildYTWebImage
import com.regina.mgpa1.logic.getLevelCreators
import com.regina.mgpa1.logic.getLevelDetails
import com.regina.mgpa1.logic.Level
import com.regina.mgpa1.logic.LevelDetails
import com.regina.mgpa1.logic.LevelName
import com.regina.mgpa1.logic.VerticalScrollBar
import com.regina.mgpa1.viewModels.DemonListViewModel
import com.regina.mgpa1.viewModels.DemonSectionViewModel
import kotlinx.coroutines.launch

//==CLASSES

//A class that implements the Demon section of the App
class DemonAppSection : AppSection(header = "Demon List") {
    override fun onEnterSection() {}

    @Preview
    @Composable
    override fun SectionLayout() {
        // Access the list view model and get the level list
        val listViewModel = viewModel<DemonListViewModel>()
        val levelList by listViewModel.levelList.collectAsState()

        if (levelList.isEmpty()) {
            PreloadedUI()
            return
        }

        val demonViewModel = viewModel<DemonSectionViewModel>()
        val expandedOnEnter = demonViewModel.expandedOnEnter.collectAsState().value

        val errorLevel = levelList[0]
        if (errorLevel.id == "-1") {
            ErrorState().ErrorHandler(errorLevel)
            return
        }

        // Biggest rendering body
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(color = MaterialTheme.colorScheme.background)
        ) {
            // Render a header on the top of the section to state the title
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = header,
                    color = MaterialTheme.colorScheme.onBackground,
                    style = MaterialTheme.typography.titleLarge
                )
            }
            Spacer(modifier = Modifier.height(10.dp))

            // Render the list
            if (levelList.isNotEmpty()) {
                RenderLevelList(
                    levels = levelList,
                    expandedOnEnter = expandedOnEnter,
                    demonSectionViewModel = demonViewModel
                )
            }
            else {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    PreloadedUI()
                }
            }
        }
    }
}
//==FUNCTIONS

//A Composable function that renders all levels in the passed list
@Composable
fun RenderLevelList(levels: List<Level>, expandedOnEnter: Level?,demonSectionViewModel:DemonSectionViewModel) {
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    if(expandedOnEnter != null){
        LaunchedEffect(key1 = expandedOnEnter) {
            scope.launch {
                listState.scrollToItem(index = levels.indexOf(expandedOnEnter))
                demonSectionViewModel.removeExpand()
            }
        }
    }
    Box(modifier = Modifier.fillMaxSize()){
        LazyColumn(
            state = listState,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .border(width = 1.dp, color = MaterialTheme.colorScheme.onBackground)
        ) {
            items(
                items = levels,
                key = { level -> level.id }
            ) { level ->
                DemonLevelCard(level, onClick = {
                    expanded->
                    level.expanded = expanded
                })
            }
        }
        VerticalScrollBar(listState, modifier = Modifier.align(alignment = Alignment.CenterEnd))
    }
}

//A Composable function that defines how we show the level details
@Composable
fun DemonLevelCard(level: Level, onClick:(expanded:Boolean)->Unit) {
    //Card Variables
    //This forcefully triggers recomposition. when the card is loaded, it gets updated to the accurate state.
    var expanded by remember{ mutableStateOf(level.expanded) }

    //==MODIFIERS
    val headerBackground = Modifier.background(Color.Transparent)
    val textColor = MaterialTheme.colorScheme.inverseSurface

    val fakePaddingModifiers = Modifier
        .height(16.dp)
        .fillMaxWidth()
        .then(headerBackground)

    Card(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    onClick(!level.expanded); expanded = !expanded
                }
                .then(other = headerBackground),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = fakePaddingModifiers)

            //Render Level Name
            LevelName(level, textColor, modifier = Modifier)

            AnimatedVisibility(
                visible = expanded,
                Modifier
                    .fillMaxWidth()
                    .then(
                        if (expanded) {
                            Modifier.animateContentSize()
                        } else {
                            Modifier
                        }
                    )
                    .then(headerBackground)
            ){
                //This column is here to organise the spacer and the card contents.
                //BackGround styling should be done in this Column
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxSize()
                ) {
                    //So that it looks like the bottom padding(when closed) is here
                    Spacer(modifier = fakePaddingModifiers)
                    CardContent(expandedLevel = level, textColor = textColor)
                }
            }
            //get rid of ugly spacing if its expanded
            //(Put in animatedVis to have it smoothly grow/Shrink along side card details)
            AnimatedVisibility(
                visible = !expanded,
                Modifier.fillMaxWidth()
            ){
                Spacer(modifier = fakePaddingModifiers)
            }
        }
    }
}

@Composable
fun CardContent(expandedLevel: Level, textColor: Color) {
    //API LOADING
    val scope = rememberCoroutineScope()
    val uriHandler = LocalUriHandler.current
    var refreshKey by remember { mutableIntStateOf(0) }
    // Get level details
    val levelDetails =  produceState<LevelDetails?>(
        initialValue = null,
        refreshKey
    ) {
        //Initial value doesnt get set when keygets refreshed. so we manually do it
        value = null
        value = try {
            getLevelDetails(levelID = expandedLevel.level_id)
        } catch (e: Exception) {
            println("CardContent: ${e.message}")
            null
        }
    }.value
    // Get level creators
    val levelCreators = produceState(
        initialValue = emptyList(),
        refreshKey
    ) {
        value = null
        value = try {
            getLevelCreators(levelID = expandedLevel.level_id)
        } catch (e: Exception) {
            println("CardContent: ${e.message}")
            null
        }
    }.value

    // Verify level details
    if(levelDetails == null || levelCreators == null){
        PreloadedUI()
        return
    }
    //Response code if id == -1.
    else if(levelDetails.id == "-1"){
        ErrorState(customResolution = {
            refreshKey++
        }).ErrorHandler(levelDetails)
        return
    }
    // Verify level creators
    //Response code if id == -1.
    for ((id) in levelCreators) {
        if(id == "-1"){
            ErrorState(customResolution = {
                refreshKey++
            }).ErrorHandler( levelCreators[0])
            return
        }
    }

    //Card info
    var description = levelDetails.description
    if (description == null) {
        description = "This level does not have a description yet."
    }

    val levelID = expandedLevel.level_id
    val points = expandedLevel.points
    val edelEnjoyment = expandedLevel.edel_enjoyment
    val song = expandedLevel.song
    val nlwTier = expandedLevel.nlw_tier
    val gddlTier = expandedLevel.gddl_tier

    val tags = levelDetails.tags
    val verification = levelDetails.verifications[0]
    val videoURL = verification.video_url
    val publisher = levelDetails.publisher.global_name
    val verifier = verification.submitted_by.global_name
    var imageLoading by remember { mutableStateOf(false) } //Check if we need to load preloaded or image

    HorizontalDivider(color = textColor)
    Spacer(modifier = Modifier.height(10.dp))

    // Description
    Text(text = description, color = textColor, textAlign = TextAlign.Center)
    Spacer(modifier = Modifier.height(10.dp))

    if(imageLoading){
        PreloadedUI()
    }
    // Thumbnail of gameplay video
    //This might break if theres no verification. Be carefull.
    // Apparently, one level can be verified multiple times. For the purpose of
    // this UI, we will just use the first one.
    AsyncImage(
        model = buildYTWebImage(ytLink = videoURL),
        contentDescription = "Youtube thumbnail video of ${levelDetails.name}",
        contentScale = ContentScale.FillWidth,
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                // Go to the verification (gameplay) Youtube video
                scope.launch {
                    uriHandler.openUri(videoURL)
                }
            },
        onLoading = {imageLoading = true},
        onError =  {imageLoading = false},
        onSuccess =  {imageLoading = false}
    )
    Spacer(modifier = Modifier.height(10.dp))

    // Tags
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        tags.forEach { tag ->
            if (tag == null) return@forEach

            Row(
                modifier = Modifier.border(
                    width = 1.dp,
                    color = textColor,
                    shape = RoundedCornerShape(size = 10.dp)
                )
            ) {
                Text(
                    text = tag.name,
                    color = textColor,
                    modifier = Modifier.padding(all = 5.dp)
                )
            }
        }
    }
    Spacer(modifier = Modifier.height(10.dp))

    Row {
        // Level ID
        DescriptionLevelInfo(
            infoLabel = "LEVEL ID",
            infoValue = "$levelID",
            valueColor = textColor
        )

        // List points
        DescriptionLevelInfo(
            infoLabel = "LIST POINTS",
            infoValue = "$points",
            valueColor = textColor
        )

        // Edel enjoyment
        DescriptionLevelInfo(
            infoLabel = "EDEL ENJOYMENT",
            infoValue = "$edelEnjoyment",
            valueColor = textColor
        )
    }
    Spacer(modifier = Modifier.width(10.dp))

    Row {
        // Song
        DescriptionLevelInfo(
            infoLabel = "SONG",
            infoValue = "$song",
            valueColor = textColor
        )

        // NLW tier
        DescriptionLevelInfo(
            infoLabel = "NLW TIER",
            infoValue = "$nlwTier",
            valueColor = textColor
        )

        // GDDL tier
        DescriptionLevelInfo(
            infoLabel = "GDDL TIER",
            infoValue = "$gddlTier",
            valueColor = textColor
        )
    }
    Spacer(modifier = Modifier.width(10.dp))

    Column(
        modifier = Modifier.padding(start = 5.dp)
    ) {
        // Publisher
        Row {
            DescriptionLabel(text = "PUBLISHER")
            Spacer(modifier = Modifier.width(5.dp))
            DescriptionValue(text = publisher, textColor = textColor)
        }
        Spacer(modifier = Modifier.height(5.dp))

        // Verifier
        Row {
            DescriptionLabel(text = "VERIFIER")
            Spacer(modifier = Modifier.width(5.dp))
            DescriptionValue(text = verifier, textColor = textColor)
        }
        Spacer(modifier = Modifier.height(5.dp))

        // Creators
        Row {
            DescriptionLabel(text = "CREATORS")
            Spacer(modifier = Modifier.width(5.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                levelCreators.forEach { creator ->
                    DescriptionValue(text = creator.global_name, textColor = textColor)
                }
            }
        }
    }
    Spacer(modifier = Modifier.height(10.dp))

    HorizontalDivider(color = textColor)
}

// A function to render a level info (e.g. Level ID, song, etc.)
@Composable
fun RowScope.DescriptionLevelInfo(
    infoLabel: String, infoValue: String, valueColor: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.weight(1f)
    ) {
        DescriptionLabel(text = infoLabel)
        Spacer(modifier = Modifier.height(5.dp))
        DescriptionValue(text = infoValue, textColor = valueColor)
    }
}

// A function to render a description label
@Composable
fun DescriptionLabel(text: String) {
    Text(
        text = text,
        color = MaterialTheme.colorScheme.onBackground,
        style = MaterialTheme.typography.labelSmall
    )
}

// A function to render a description value
@Composable
fun DescriptionValue(text: String, textColor: Color) {
    Text(
        text = text,
        color = textColor,
        style = MaterialTheme.typography.labelSmall
    )
}
