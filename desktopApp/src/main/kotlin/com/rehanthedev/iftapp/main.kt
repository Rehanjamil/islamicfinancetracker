package com.rehanthedev.iftapp

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "IslamicFinanceTracker",
    ) {
        App()
    }
}