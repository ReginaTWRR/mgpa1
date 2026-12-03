package com.regina.mgpa1.ErrorUIs

import androidx.compose.runtime.Composable

class E500UI(customResolution: (() -> Unit)? = null) : ErrorUIBase(customResolution) {
    @Composable
    override fun ErrorResolution() {
        ServerErrorUI(contactMessage,customResolution, isClientLiable = false)
    }
}
