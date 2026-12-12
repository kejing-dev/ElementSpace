package com.example.elementspace.p7c3a91e4.ui.table.components

import org.junit.Assert.assertEquals
import org.junit.Test

class CardPlacementTest {
    @Test
    fun `a card that fits under the title bar keeps clear of it and a taller one grows upward from the foot`() {
        // Window 760, bar 70: 690 under the bar.
        assertEquals(70 + (690 - 300) / 2, cardTop(window = 760, bar = 70, card = 300, foot = 16))
        // Just fits with the room at its foot: begins 8 under the bar.
        assertEquals(78, cardTop(window = 760, bar = 70, card = 674, foot = 16))
        // One pixel more: 16 stay under it and it begins 1 over the bar's lower edge.
        assertEquals(69, cardTop(window = 760, bar = 70, card = 675, foot = 16))
        assertEquals(44, cardTop(window = 760, bar = 70, card = 700, foot = 16))
        // Nearly as tall as the window: centred in it.
        assertEquals(10, cardTop(window = 760, bar = 70, card = 740, foot = 16))
        // As tall as the window, or taller: from the top.
        assertEquals(0, cardTop(window = 760, bar = 70, card = 760, foot = 16))
        assertEquals(0, cardTop(window = 760, bar = 70, card = 800, foot = 16))
        // The bar not measured yet: centred as before.
        assertEquals(230, cardTop(window = 760, bar = 0, card = 300, foot = 16))
    }
}
