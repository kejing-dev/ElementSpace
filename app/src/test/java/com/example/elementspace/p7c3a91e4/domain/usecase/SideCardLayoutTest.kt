package com.example.elementspace.p7c3a91e4.domain.usecase

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The side card is as tall as the page on show, up to 920 dp (v1.74.0, QA q10-1: at a fixed height a
 * five-line page left 60–75 % of the card empty). Layout cannot be measured in a unit test, so this reads
 * the card sources for the two things that made every card full height; the measured blank of each page
 * type is in AGENTS.md.
 */
class SideCardLayoutTest {
    private val ui = File("src/main/java/com/example/elementspace/p7c3a91e4/ui")
    private val cards =
        listOf(
            "common/SideCard.kt",
            "common/CardKit.kt",
            "atom/components/AtomInfoPanel.kt",
            "molecule/components/MoleculeCard.kt",
            "molecule/components/SampleCard.kt",
            "reaction/components/ReactionCard.kt",
        ).associateWith { File(ui, it).readText() }

    @Test
    fun `the card has a tallest height, not a fixed one`() {
        val card = cards.getValue("common/SideCard.kt")
        assertTrue(card.contains("Modifier.width(SideCardWidth).heightIn(max = SideCardMaxHeight)"))
        assertFalse(card.contains("Modifier.size(SideCardWidth"))
    }

    @Test
    fun `the whole card is scaled, not only its text`() {
        // v1.117.0 (headset: the card is readable but a little small): density, so dp and sp grow together.
        val card = cards.getValue("common/SideCard.kt")
        assertTrue(card.contains("LocalDensity provides Density(window.density * SIDE_CARD_SCALE, window.fontScale)"))
        assertTrue(card.contains("SideCardMaxHeight * SIDE_CARD_SCALE * (CARD_TOP_SIGN / 2)"))
        assertTrue(com.example.elementspace.p7c3a91e4.ui.common.SIDE_CARD_SCALE in 1.15f..1.2f)
    }

    @Test
    fun `nothing on a card fills the height`() {
        cards.forEach { (name, text) ->
            assertFalse("$name fills the card", text.contains("fillMaxSize") || text.contains("fillMaxHeight"))
        }
    }

    @Test
    fun `a scrolling page takes the room it needs and no more`() {
        // In a Column, weight(1f) alone would stretch the page to the 920 dp limit again.
        val stretched = Regex("""weight\(1f\)\.verticalScroll|CardPage\([^)]*weight\(1f\)""")
        cards.forEach { (name, text) -> assertFalse("$name stretches its page", stretched.containsMatchIn(text)) }
        assertTrue(cards.getValue("common/CardKit.kt").contains("CardPage(key = key to current, modifier = Modifier.weight(1f, fill = false))"))
    }
}
