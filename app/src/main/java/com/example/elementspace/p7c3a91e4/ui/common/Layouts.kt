package com.example.elementspace.p7c3a91e4.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout

/**
 * Measured always, placed only when [placed]: the space it takes stays the same, and what is not placed is
 * neither drawn nor hit. For rows that swap one content for another without the rest of the window moving.
 */
fun Modifier.placedIf(placed: Boolean): Modifier =
    layout { measurable, constraints ->
        val item = measurable.measure(constraints)
        layout(item.width, item.height) { if (placed) item.place(0, 0) }
    }

/** Takes the height its content would have, no width, and shows nothing: holds a row at the height of its tallest possible item. */
fun Modifier.heightOnly(): Modifier =
    layout { measurable, constraints ->
        val item = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
        layout(0, item.height) { }
    }

/**
 * Counts 0, 1, 2 … [last], one more each frame: for a window that puts its parts on screen a piece per frame
 * instead of all in its first one (v1.18.7: the first frame of a cold start was one message of 0.5–2.5 s).
 */
@Composable
fun frameCount(last: Int): Int {
    val count by produceState(initialValue = 0, last) {
        while (value < last) {
            withFrameNanos { }
            value++
        }
    }
    return count
}
