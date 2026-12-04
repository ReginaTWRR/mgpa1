package com.regina.mgpa1.errorUIs

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.style.TextAlign

class E410UI(customResolution: (() -> Unit)? = null): ErrorUIBase(customResolution) {
    @Composable
    override fun ErrorResolution() {
        Text("Hello! The link to Aredl might be deleted or moved. $contactMessage", textAlign = TextAlign.Center)
    }
}
