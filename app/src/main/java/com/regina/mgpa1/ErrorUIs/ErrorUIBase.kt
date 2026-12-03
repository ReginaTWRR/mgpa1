package com.regina.mgpa1.ErrorUIs

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.Bullet
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.regina.mgpa1.viewModels.DemonListViewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.regina.mgpa1.logic.Creator
import com.regina.mgpa1.logic.Level
import com.regina.mgpa1.logic.LevelDetails

//==INTERFACES

interface ErrorUIInterface{
    //This function is called after the code and response message is defined.
    @Composable
    fun ErrorResolution(){}
}
//Error 600 is my own response header. It basically means no internet.
abstract class ErrorUIBase(val customResolution: (() -> Unit)? = null): ErrorUIInterface{
    val contactMessage = "Please contact us! @CustomerSupport"


    //This class calls the UI and auto places the appropriate UI
    @Composable
    fun ErrorLayout( responseCode:Int?, responseMessage:String){
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ){
            Text(text = "Response Code: $responseCode", textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(10.dp))
            Text(text = "Response Message: $responseMessage", textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(12.dp))
            ErrorResolution()
        }
    }
}

//Default resolution is to refresh the entire list
public class ErrorState(val customResolution: (() -> Unit)? = null){
    var resolved = false;
    //This function finds out which error code is what and calls the appropriate UI
    @Composable
    fun ErrorHandler(ErrorLevel:Level){
        val ErrorCode = ErrorLevel.position
        val ErrorMessage = ErrorLevel.publisher_id
        errorCase(ErrorCode,ErrorMessage)
    }
    //Overload to use details instead
    @Composable
    fun ErrorHandler(ErrorDetails: LevelDetails){
        errorCase(ErrorDetails.position,ErrorDetails.name)
    }

    @Composable
    fun ErrorHandler(ErrorDetails: Creator){
        errorCase(ErrorDetails.username.toInt(),ErrorDetails.global_name)
    }

    @Composable
    private fun errorCase(ErrorCode:Int?,ErrorMessage: String){
        //Switch case
        when(ErrorCode){
            400-> E400UI(customResolution).ErrorLayout(ErrorCode,ErrorMessage)
            404-> E404UI(customResolution).ErrorLayout(ErrorCode,ErrorMessage)
            408-> E408UI(customResolution).ErrorLayout(ErrorCode,ErrorMessage)
            410-> E410UI(customResolution).ErrorLayout(ErrorCode,ErrorMessage)
            423-> E423UI(customResolution).ErrorLayout(ErrorCode, ErrorMessage)
            429-> E429UI(customResolution).ErrorLayout(ErrorCode, ErrorMessage)
            500-> E500UI(customResolution).ErrorLayout(ErrorCode, ErrorMessage)
            502-> E502UI(customResolution).ErrorLayout(ErrorCode, ErrorMessage)
            504-> E504UI(customResolution).ErrorLayout(ErrorCode, ErrorMessage)
            511-> E511UI(customResolution).ErrorLayout(ErrorCode,ErrorMessage)
            600-> E600UI(customResolution).ErrorLayout(ErrorCode,ErrorMessage)
            else -> EDefaultUI(customResolution).ErrorLayout(ErrorCode,ErrorMessage)
        }
    }
}
//==FUNCTIONS

// A function to render the error message involving internal server errors
@Composable
fun ServerErrorUI(contactMessage: String,customLogic: (() -> Unit)? = null, isClientLiable: Boolean = true) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Hello! The server was unable to complete your request. Please try again later.", textAlign = TextAlign.Center)

        if (isClientLiable) {
            Spacer(modifier = Modifier.height(10.dp))
            Text("In the meantime, please check your:", textAlign = TextAlign.Center)
            Text(buildAnnotatedString {
                withBulletList(bullet = Bullet.Default) {
                    withBulletListItem { append("Network settings") }
                    withBulletListItem { append("Firewall setup") }
                    withBulletListItem { append("Proxy settings") }
                    withBulletListItem { append("DNS configuration") }
                }
            })
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text("If this problem persists, $contactMessage", textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(10.dp))
        RefreshButton(customLogic)
    }
}

// A function to define and render the standard refresh button when an error is encountered
@Composable
fun RefreshButton(customLogic: (() -> Unit)? = null) {
    //Custom logic is for data that isnt easily accesible.
    //The listviewmodel is accesible because it is in a viewmodel.
    //but leveldetails or creators are only accesible in a specific local instance.
    //that is why this custom logic aims to try allow it to grab data when we attempt to do a refresh.
    var isRefreshing by remember { mutableStateOf(false) }
    val listViewModel = viewModel<DemonListViewModel>()

    Button(
        onClick = {
            println("clicked")
            if(customLogic != null){
                println("custom")
                customLogic()
            }
            else{
                listViewModel.refreshLevelList()
                isRefreshing = true;
            }
        }
    ) {
        Text("Refresh")
    }
}

@Preview
@Composable
fun preLoadedUI(){
    //Take as much space as possible and show this
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center){
        CircularProgressIndicator()
    }

}