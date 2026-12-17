package com.example.elementspace.p7c3a91e4.domain.usecase

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** QA #33: an open frontier topic on the atom card can be closed from its top, not only from its end. */
class FrontierFoldTest {
    private val panel = File("src/main/java/com/example/elementspace/p7c3a91e4/ui/atom/components/AtomInfoPanel.kt").readText()

    @Test
    fun `an open topic has a fold button under its title as well as at its end`() {
        val page = panel.substringAfter("private fun FrontierPage(").substringBefore("\n}\n")
        val top = page.indexOf("Button(onClick = { open = null }")
        val text = page.indexOf("R.string.frontier_what")
        assertTrue("fold button before the topic text", top in 0 until text)
        assertEquals(2, Regex("R.string.frontier_fold").findAll(page).count())
    }
}
