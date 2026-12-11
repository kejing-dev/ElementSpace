package com.example.elementspace.p7c3a91e4.domain.usecase

import com.example.elementspace.p7c3a91e4.data.repository.BundledReactionRepository
import com.example.elementspace.p7c3a91e4.domain.model.ReactionFrame
import com.example.elementspace.p7c3a91e4.ui.molecule.components.BallStick
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

/** QA round 13, q13-1: the symbols on the atoms of a crowded reaction picture were about 0.3° high. */
class AtomLetterTest {
    private val library = BundledReactionRepository().all()

    private fun radius(frame: ReactionFrame, symbol: String) = BallStick.ball(symbol) * frame.atomScale * frame.ballScale

    @Test
    fun `a capital letter is at least half a degree high on every atom of every reaction picture`() {
        // The least size alone is 0.63° for a viewer where the system opens the Volume: a margin over the 0.5° asked for.
        assertTrue(AtomLetter.LEAST * AtomLetter.GLYPH * AtomLetter.DEGREES_PER_UNIT >= 0.6f)
        var atoms = 0
        library.forEach { r ->
            r.steps.forEachIndexed { k, step ->
                step.frame.atoms.forEach { a ->
                    atoms++
                    val degrees = AtomLetter.degrees(radius(step.frame, a.symbol))
                    assertTrue("${r.id} step ${k + 1} ${a.symbol}: $degrees°", degrees >= AtomLetter.LEAST_DEGREES)
                }
            }
        }
        assertTrue(atoms > 10000)
        // A ball that is large enough keeps the share it always had.
        assertEquals(0.1f * AtomLetter.ON_BALL, AtomLetter.height(0.1f), 1e-6f)
        // The three pictures QA measured: 36, 44 and 19 atoms.
        listOf("au_4", "fe_20", "fe_18").forEach { id ->
            val frame = library.first { it.id == id }.steps.last().frame
            assertTrue(id, frame.atoms.all { AtomLetter.degrees(radius(frame, it.symbol)) >= 0.6f })
        }
    }

    @Test
    fun `the letters of a schematic picture do not run into each other`() {
        library.filter { it.schematic }.forEach { r ->
            r.steps.forEachIndexed { k, step ->
                val f = step.frame
                for (i in f.atoms.indices) for (j in i + 1 until f.atoms.size) {
                    val a = f.atoms[i]
                    val b = f.atoms[j]
                    val (wa, ha) = AtomLetter.extent(a.symbol, radius(f, a.symbol))
                    val (wb, hb) = AtomLetter.extent(b.symbol, radius(f, b.symbol))
                    val apart = abs(a.position.x - b.position.x) >= (wa + wb) / 2f || abs(a.position.y - b.position.y) >= (ha + hb) / 2f
                    assertTrue("${r.id} step ${k + 1} ${a.symbol}/${b.symbol}", apart)
                }
            }
        }
    }

    @Test
    fun `no schematic picture has to shrink its balls much`() {
        // au_4, fe_18 and fe_19 drew theirs at 0.54 of full size: an ion outside the brackets sat on top of a ligand.
        library.filter { it.schematic }.forEach { r -> r.steps.forEach { assertTrue("${r.id} ${it.frame.ballScale}", it.frame.ballScale >= 1.2f) } }
    }

    @Test
    fun `an ion outside the brackets has no bond, cyanide holds the metal through carbon, and a counter-ion keeps its own bonds`() {
        fun pairs(id: String): List<Set<String>> {
            val frame = library.first { it.id == id }.steps.last().frame
            val symbol = frame.atoms.associate { it.id to it.symbol }
            return frame.bonds.map { setOf(symbol.getValue(it.a), symbol.getValue(it.b)) }
        }
        // 4 Na[Au(CN)2] + 4 NaOH: N≡C–Au–C≡N with Na beside it; the only bonds to sodium are those of NaOH.
        val gold = pairs("au_4")
        assertEquals(8, gold.count { it == setOf("Au", "C") })
        assertEquals(0, gold.count { it == setOf("Au", "N") })
        assertEquals(8, gold.count { it == setOf("C", "N") })
        assertEquals(4, gold.count { "Na" in it })
        assertTrue(gold.filter { "Na" in it }.all { it == setOf("Na", "O") })
        // [Cu(NH3)4]SO4: the sulfate is drawn whole, apart from the complex.
        val copper = pairs("cu_14")
        assertEquals(4, copper.count { it == setOf("S", "O") })
        assertEquals(0, copper.count { "S" in it && it != setOf("S", "O") })
        assertEquals(4, copper.count { it == setOf("Cu", "N") })
    }
}
