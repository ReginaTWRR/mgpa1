package com.regina.mgpa1.errorUIs

import androidx.compose.runtime.Composable

class E502UI(customResolution: (() -> Unit)? = null) : ErrorUIBase(customResolution) {
    @Composable
    override fun ErrorResolution() {
        ServerErrorUI(contactMessage,customResolution)
    }
}
