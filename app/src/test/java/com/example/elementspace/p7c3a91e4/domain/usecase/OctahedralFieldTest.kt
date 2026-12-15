package com.example.elementspace.p7c3a91e4.domain.usecase

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Crystal field filling of an octahedral complex (v1.105.0). */
class OctahedralFieldTest {
    @Test
    fun `every electron has a place and no orbital holds more than two`() {
        for (d in 0..10) for (low in listOf(true, false)) {
            val f = OctahedralField.fill(d, low)
            assertEquals(3, f.t2g.size)
            assertEquals(2, f.eg.size)
            assertEquals("d$d", d, f.t2g.sum() + f.eg.sum())
            assertTrue((f.t2g + f.eg).all { it in 0..2 })
        }
    }

    @Test
    fun `high and low spin differ only from d4 to d7`() {
        assertEquals(listOf(4, 5, 6, 7), (0..10).filter(OctahedralField::hasChoice))
    }

    @Test
    fun `the textbook's iron complexes`() {
        // [Fe(CN)6]4−: six electrons paired in t2g. [Fe(H2O)6]2+: one pair and four unpaired.
        assertEquals(OctahedralField.Filling(listOf(2, 2, 2), listOf(0, 0)), OctahedralField.fill(6, lowSpin = true))
        assertEquals(0, OctahedralField.fill(6, lowSpin = true).unpaired)
        assertEquals(OctahedralField.Filling(listOf(2, 1, 1), listOf(1, 1)), OctahedralField.fill(6, lowSpin = false))
        assertEquals(4, OctahedralField.fill(6, lowSpin = false).unpaired)
        // [Fe(CN)6]3−: one unpaired. [Fe(H2O)6]3+: five unpaired.
        assertEquals(1, OctahedralField.fill(5, lowSpin = true).unpaired)
        assertEquals(5, OctahedralField.fill(5, lowSpin = false).unpaired)
        // Cr3+, d3: all unpaired; Cu2+, d9: one unpaired (Example 19.7).
        assertEquals(3, OctahedralField.fill(3, lowSpin = false).unpaired)
        assertEquals(1, OctahedralField.fill(9, lowSpin = true).unpaired)
    }
}
