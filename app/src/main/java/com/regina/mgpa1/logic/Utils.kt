package com.regina.mgpa1.logic

import androidx.annotation.ColorRes
import androidx.collection.emptyLongSet
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.layout.getDefaultLazyLayoutKey
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.math.min

//==INTERFACES
interface Searchable {
    fun doesMatchSearchQuery(query: String) : Boolean
}

interface Playable {
    fun onEnter()
}

//==CLASSES

// A data class that defines a section page
data class SectionPage(
    val code: PageCode,
    val content: @Composable () -> Unit
)

// An enum class that stores a code for each page, used to reliably identify a page
enum class PageCode {
    HOMEMAIN, HOMESEARCH,
    GAMESOVERVIEW, GAMESHIGHERLOWER
}

//==FUNCTIONS

// A Composable function to render a level's name and position
@Composable
fun LevelName(
    level: Level, textColor: Color,
    modifier: Modifier = Modifier
) {
    var position : String
    if(level.status == STATUS.Legacy){
        position = "Legacy "
    }
    else if(level.status == STATUS.Pending){
        position = "Pending "
        println("Poi");
    }
    else{
        position = "#${level.position.toString()}"

    }
    Text(
        text = "${position} - ${level.name}",
        color = textColor,
        modifier = modifier
    )
}

// A Composable function to show the user a message
@Composable
fun RenderMessage(text: String, modifier: Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleLarge
        )
    }
}

// A Composable function to render a standard title text
@Composable
fun StandardTitle(text: String) {
    Text(
        text = text,
        color = MaterialTheme.colorScheme.inverseSurface,   // Off-white
        style = MaterialTheme.typography.titleLarge
    )
}

// A Composable function to render a title with a brush (gradient)
@Composable
fun BrushTitle(text: String, colors: List<Color>) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge.copy(
            brush = Brush.linearGradient(colors = colors)
        )
    )
}

// A Composable function to render an outlined headline text
@Composable
fun OutlinedHeadline(
    text: String, outlinedColor: Color, fillColor: Color, outlineWidth: Dp
) {
    // Convert dp to px
    val width = with(receiver = LocalDensity.current) {
        outlineWidth.toPx()
    }

    Box {
        Text(
            text = text,
            style = MaterialTheme.typography.headlineLarge.copy(
                color = outlinedColor,
                drawStyle = Stroke(
                    width = width
                )
            )
        )
        Text(
            text = text,
            style = MaterialTheme.typography.headlineLarge.copy(
                color = fillColor
            )
        )
    }
}

// A Composable function to render an animated number, does a vertical rolling animation
// depending on whether the number is increased or decreased.
@Composable
fun AnimatedNumber(number: Int, style: TextStyle) {
    AnimatedContent(
        targetState = number,
        transitionSpec = {
           if (targetState > initialState) {
               slideInVertically { height -> height } + fadeIn() togetherWith
                       slideOutVertically { height -> -height } + fadeOut()
           } else {
               slideInVertically { height -> -height } + fadeIn() togetherWith
                       slideOutVertically { height -> height } + fadeOut()
           }.using(
               SizeTransform(clip = false)
           )
        }
    ) { targetNumber ->
        Text(
            text = "$targetNumber",
            style = style
        )
    }
}

// A Composable function to render a standard search bar
@Composable
fun StandardSearchBar(
    value: String, onValueChange: (String) -> Unit, placeholder: @Composable (() -> Unit),
    modifier: Modifier = Modifier
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = placeholder,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.background,
            unfocusedContainerColor = MaterialTheme.colorScheme.background,
            cursorColor = MaterialTheme.colorScheme.onBackground,
            focusedIndicatorColor = MaterialTheme.colorScheme.background,
            unfocusedIndicatorColor = MaterialTheme.colorScheme.background,
            focusedPlaceholderColor = MaterialTheme.colorScheme.onSecondary,
            unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSecondary
        ),
        modifier = modifier
    )
}

fun Modifier.VertscrollBarDrag(
    lliststate: LazyListState,
    scrollableTrackPx: Float,
    maxScrollPx: Float,
    onDraggingChange: (Boolean) -> Unit
): Modifier = composed{
    val latestTrackPx by rememberUpdatedState(scrollableTrackPx)
    val latestMaxScrollPx by rememberUpdatedState(maxScrollPx)
    val latestOnDraggingChange by rememberUpdatedState(onDraggingChange)
    //Stick this inside a modifer to save coroutines.
    this.pointerInput(lliststate){
        coroutineScope {
            detectVerticalDragGestures(
                onDragStart = { latestOnDraggingChange(true) },
                onDragEnd = { latestOnDraggingChange(false) },
                onDragCancel = { latestOnDraggingChange(false) },
                onVerticalDrag = {change, dragAmount ->
                    change.consume()
                    val track = latestTrackPx
                    if(track > 0f){
                        val scrollDelta = ((dragAmount/track)* latestMaxScrollPx)
                        //launch this in one drag scope instead of per event
                        this@coroutineScope.launch {
                            lliststate.scrollBy(scrollDelta)
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun VerticalScrollBar(
    lliststate: LazyListState,
    BackGroundwidth:Dp = 20.dp,
    minBarHeight:Dp = 40.dp,
    Barcolor: Color = Color.Gray,
    BackgroundColor: Color = Color.LightGray,
    modifier: Modifier
){
    //Alpha of the scroll bar. if user is scrolling, it activates
    var isDragging by remember { mutableStateOf(false) }
    val targetAlpha = if(lliststate.isScrollInProgress || isDragging)1f else 0.5f
    //How long it takes to show the alpha value
    val duration = if (lliststate.isScrollInProgress|| isDragging) 150 else 500
    val screenDensity = LocalDensity.current

    val alpha by animateFloatAsState(
        targetValue = targetAlpha,
        animationSpec = tween(durationMillis = duration),
        label = "ScrollbarAlpha"
    )
    BoxWithConstraints(
        modifier = modifier
            .fillMaxHeight()
            .width(BackGroundwidth)
            .alpha(alpha * 0.9f)
            .background(BackgroundColor)
    ) {
        //Calculate how big items are on screen
        val screenHeight = with(screenDensity){maxHeight.toPx()}
        val minBarHeightpx = with(screenDensity){minBarHeight.toPx()}

        val metrics by remember(lliststate,screenHeight,minBarHeightpx) {
            derivedStateOf {
                //Calc everything
                val layoutInfo = lliststate.layoutInfo
                val totalItems = layoutInfo.totalItemsCount
                val visibleItems = layoutInfo.visibleItemsInfo

                if(totalItems <= 0 || visibleItems.isEmpty() || screenHeight <= 0f)
                    //Return null if there are no items to render
                    null
                else{
                    val avgPerItemHeight = visibleItems.sumOf { it.size }.toFloat() /visibleItems.size
                    val estimatedTotalHeight = avgPerItemHeight * totalItems
                    if(estimatedTotalHeight < screenHeight){
                        //Return null if there are too little items
                        null
                    }
                    else{
                        val barHeightPx = (screenHeight * (screenHeight/estimatedTotalHeight)).coerceIn(minBarHeightpx,screenHeight * 0.5f)
                        val currentScrollpx = (lliststate.firstVisibleItemIndex * avgPerItemHeight) + lliststate.firstVisibleItemScrollOffset
                        val maxScrollpx = (estimatedTotalHeight - screenHeight).coerceAtLeast(1f)
                        val scrollFraction = (currentScrollpx / maxScrollpx).coerceIn(0f, 1f)

                        //The max distance the scrollbar is allowed to move
                        val scrollableTrackPx = (screenHeight - barHeightPx).coerceAtLeast(1f)
                        val barOffsetPx = scrollFraction * scrollableTrackPx

                        ScrollBarMetrics(
                            barHeightPx = barHeightPx,
                            barOffsetPx = barOffsetPx,
                            scrollableTrackPx = scrollableTrackPx,
                            maxScrollPx = maxScrollpx
                        )
                    }
                }


            }
        }

        val currentmetrics = metrics
        if(currentmetrics != null){
            val latestTrackPx by rememberUpdatedState(currentmetrics.scrollableTrackPx)
            val latestMaxScrollPx by rememberUpdatedState(currentmetrics.maxScrollPx)

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .VertscrollBarDrag(
                        lliststate = lliststate,
                        scrollableTrackPx = currentmetrics.scrollableTrackPx,
                        maxScrollPx = currentmetrics.maxScrollPx,
                        onDraggingChange = {isDragging = it})
            ){
                val barWidthPx = size.width * 0.9f;

                drawRoundRect(
                    alpha = alpha,
                    color = Barcolor,
                    topLeft = Offset((size.width - barWidthPx)/2, y = currentmetrics.barOffsetPx),
                    size = Size(width = barWidthPx, height = currentmetrics.barHeightPx),
                    cornerRadius = CornerRadius(x = barWidthPx/2f,y = barWidthPx/2f)
                )
            }
        }
    }
}

//==DATA CLASS==\\
//data class to store impt info for better performance
private data class ScrollBarMetrics(
    val barHeightPx: Float,
    val barOffsetPx: Float,
    val scrollableTrackPx: Float,
    val maxScrollPx: Float
)