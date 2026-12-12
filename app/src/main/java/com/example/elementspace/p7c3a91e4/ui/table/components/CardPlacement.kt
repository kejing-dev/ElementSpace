package com.example.elementspace.p7c3a91e4.ui.table.components

/**
 * Where a card of [card] px begins in a window of [window] px whose title bar takes [bar] px (see `Scrim`).
 *
 * A card that fits under the bar with [foot] px to spare is centred in that part of the window. A taller one keeps
 * [foot] px under it and grows upward over the bar, first over the room under the bar's buttons; one nearly as tall
 * as the window is centred in it.
 */
internal fun cardTop(window: Int, bar: Int, card: Int, foot: Int): Int {
    val below = window - bar
    return if (card + foot <= below) bar + (below - card) / 2 else maxOf(window - foot - card, (window - card) / 2, 0)
}
