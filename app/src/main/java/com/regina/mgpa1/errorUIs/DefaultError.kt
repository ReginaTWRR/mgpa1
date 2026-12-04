package com.regina.mgpa1.errorUIs

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.style.TextAlign

class EDefaultUI(customResolution: (() -> Unit)? = null): ErrorUIBase(customResolution) {
    @Composable
    override fun ErrorResolution() {
        Text("Hello! Something went wrong. please try refreshing or restarting the app. $contactMessage", textAlign = TextAlign.Center)
    }
}
