package com.lkaesberg.mensaapp

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import kotlinx.browser.document
import org.w3c.dom.HTMLElement

/** Hides the loading screen in index.html. It stays up until this runs, so the page is never blank. */
private fun notifyAppReady(): Unit = js("window.mensaAppReady && window.mensaAppReady()")

@OptIn(ExperimentalComposeUiApi::class, ExperimentalFoundationApi::class)
fun main() {
    document.body?.style?.setProperty("touch-action", "pan-y")
    // Render into #app-container so the optional download banner can sit above the canvas.
    val container = document.getElementById("app-container") as HTMLElement
    ComposeViewport(container) {
        // The page is one canvas: without this no text can be selected or copied.
        SelectionContainer {
            App()
        }
        LaunchedEffect(Unit) {
            // Two frames: the first one composes, the second one is on the canvas.
            withFrameNanos { }
            withFrameNanos { }
            notifyAppReady()
        }
    }
}
