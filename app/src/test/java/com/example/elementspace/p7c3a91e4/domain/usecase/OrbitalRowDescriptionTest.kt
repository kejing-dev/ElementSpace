package com.example.elementspace.p7c3a91e4.domain.usecase

import org.junit.Assert.assertEquals
import org.junit.Test

/** QA #32 (q32-2): every box of a row is said, the same arrows twice and empty boxes too. */
class OrbitalRowDescriptionTest {
    private val words = listOf("empty", "1 electron", "2 electrons")

    private fun say(level: SplitLevels.Level) = SplitLevels.describe(level, { words[it] }, { "orbitals: $it" }, ", ")

    @Test
    fun `boxes with the same electrons are each said, and empty boxes say empty`() {
        val o2 = MolecularOrbitals.DIAGRAMS.getValue("o2")
        val filled = MolecularOrbitals.fill(o2)
        val piStar = o2.levels.indexOfFirst { it.antibonding && it.name == "π" }
        val o = o2.levels[piStar]
        assertEquals("π*2p: 1 electron, 1 electron", say(SplitLevels.Level(o.name + "*", o.sub, o.boxes, filled[piStar])))
        val sigmaStar = o2.levels.indexOfFirst { it.antibonding && it.name == "σ" && it.sub == "2p" }
        val s = o2.levels[sigmaStar]
        assertEquals("σ*2p: empty", say(SplitLevels.Level(s.name + "*", s.sub, s.boxes, filled[sigmaStar])))
    }

    @Test
    fun `a row drawn without electrons gives the number of orbitals`() {
        assertEquals("d: orbitals: 2", say(SplitLevels.Level("d", "", 2, null)))
        assertEquals("t2: 2 electrons, 1 electron, 1 electron", say(SplitLevels.Level("t", "2", 3, listOf(2, 1, 1))))
    }
}
