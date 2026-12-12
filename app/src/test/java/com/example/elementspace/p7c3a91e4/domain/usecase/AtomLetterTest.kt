package com.example.elementspace.p7c3a91e4.domain.usecase

import com.example.elementspace.p7c3a91e4.domain.model.Vec3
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

    @Test
    fun `of letters that lie over each other only the nearest is kept`() {
        // QA q14-3: three Al in a row behind one another read "AAAl".
        val half = AtomLetter.half("Al", 1f)
        assertEquals(0.5f * (AtomLetter.FIRST_WIDE + AtomLetter.NEXT_WIDE) / 2f, half.first, 1e-6f)
        assertEquals(0.25f, half.second, 1e-6f)
        val seen = listOf(Vec3(0f, 0f, -1f), Vec3(0.2f, 0.1f, 2f), Vec3(-0.3f, 0f, 0f), Vec3(3f, 0f, -5f), Vec3(0f, 0.6f, -2f))
        // 1 is nearest; 0 and 2 touch it; 3 is far to the side; 4 is just above, clear of 1 (0.5 apart in y, two half heights of 0.25).
        assertEquals(setOf(1, 3, 4), AtomLetter.uncovered(seen, List(seen.size) { half }))
        assertEquals(setOf(0), AtomLetter.uncovered(listOf(Vec3.ZERO), listOf(half)))
        // A ball in front hides a letter that no letter touches: the letter of 3 is clear of the letter of 5 (0.95 apart;
        // two half widths are 0.685, and 0.25 more is kept between letters on one line), but the ball of 5, radius 0.65,
        // lies over it.
        val withBall = seen + Vec3(3.95f, 0.3f, 1f)
        assertEquals(setOf(1, 3, 4, 5), AtomLetter.uncovered(withBall, List(withBall.size) { half }))
        assertEquals(setOf(1, 4, 5), AtomLetter.uncovered(withBall, List(withBall.size) { half }, List(withBall.size) { if (it == 5) 0.65f else 0.1f }))
        // QA q17-5: two letters on one line that do not touch but have no room between them read as one word ("AlC").
        assertEquals(0.5f, AtomLetter.APART, 1e-6f)
        assertEquals(setOf(0), AtomLetter.uncovered(listOf(Vec3(0f, 0f, 1f), Vec3(0.8f, 0f, 0f)), List(2) { half }))
        assertEquals(setOf(0, 1), AtomLetter.uncovered(listOf(Vec3(0f, 0f, 1f), Vec3(1.0f, 0f, 0f)), List(2) { half }))
        // One above the other they need no such room: 0.5 apart in y is clear.
        assertEquals(setOf(0, 1), AtomLetter.uncovered(listOf(Vec3(0f, 0f, 1f), Vec3(0.8f, 0.5f, 0f)), List(2) { half }))
    }

    @Test
    fun `in the unit cell of aluminium carbide no two letters that are drawn touch`() {
        val cell = com.example.elementspace.p7c3a91e4.data.repository.BundledMoleculeRepository().all().first { it.outline.isNotEmpty() && it.id.contains("al4c3") }
        val scale = com.example.elementspace.p7c3a91e4.ui.molecule.components.ModelFit.scale(listOf(cell to Vec3.ZERO))
        val turned = cell.atoms.map { GroupLabelAnchor.seen(it.position) * scale }
        val kept = AtomLetter.lettered(cell.atoms.map { it.symbol }, turned, cell.atoms.map { AtomLetter.LEAST }, cell.atoms.map { 0.4f * scale }).toList()
        assertTrue("${kept.size} of ${cell.atoms.size}", kept.size in 8 until cell.atoms.size)
        // As the viewer sees them: nearer is larger. Atoms one behind the other at the top of the cell are side by side.
        val near = turned.map { AtomLetter.VIEWER / (AtomLetter.VIEWER - it.z) }
        val half = cell.atoms.indices.map { AtomLetter.half(cell.atoms[it].symbol, AtomLetter.LEAST * near[it]) }
        // QA q15-2: from every height of the eyes in AtomLetter.EYES, not only level with the middle of the Volume.
        assertEquals(listOf(0f, 0.35f, -0.35f), AtomLetter.EYES)
        for (eye in AtomLetter.EYES) for (i in kept.indices) for (j in i + 1 until kept.size) {
            val a = kept[i]
            val b = kept[j]
            assertTrue(
                "$eye: $a and $b",
                kotlin.math.abs(turned[a].x * near[a] - turned[b].x * near[b]) >= half[a].first + half[b].first ||
                    kotlin.math.abs((eye + (turned[a].y - eye) * near[a]) - (eye + (turned[b].y - eye) * near[b])) >= half[a].second + half[b].second,
            )
        }
        println("Al4C3 letters kept: ${kept.size} of ${cell.atoms.size}")
        // QA q16-6: a bond between two other atoms that passes in front of a letter takes the letter away.
        val stick = com.example.elementspace.p7c3a91e4.ui.molecule.components.BallStick.STICK * scale
        val clear = AtomLetter.lettered(cell.atoms.map { it.symbol }, turned, cell.atoms.map { AtomLetter.LEAST }, cell.atoms.map { 0.4f * scale }, cell.bonds.map { it.a to it.b }, stick)
        println("Al4C3 letters clear of bonds: ${clear.size} of ${cell.atoms.size}")
        assertTrue(kept.containsAll(clear) && clear.size < kept.size && clear.size >= 8)
        assertEquals(setOf("Al", "C"), clear.map { cell.atoms[it].symbol }.toSet())
        // A bond in front of the letter of a third atom, and a bond behind it.
        val three = listOf(Vec3(-1f, 0f, 1f), Vec3(1f, 0f, 1f), Vec3(0f, 0.05f, 0f))
        val halves = List(3) { 0.2f to 0.1f }
        assertEquals(setOf(0, 1), AtomLetter.uncovered(three, halves, List(3) { 0.1f }, listOf(0 to 1), listOf(0.05f)))
        assertEquals(setOf(0, 1, 2), AtomLetter.uncovered(three.map { Vec3(it.x, it.y, -it.z) }, halves, List(3) { 0.1f }, listOf(0 to 1), listOf(0.05f)))
        // An atom's own bonds do not count.
        assertEquals(setOf(0, 1, 2), AtomLetter.uncovered(three, halves, List(3) { 0.1f }, listOf(0 to 2, 1 to 2), listOf(0.05f, 0.05f)))
        assertEquals(2.05f, AtomLetter.VIEWER, 0.01f)
        // Both elements are still named somewhere.
        assertEquals(setOf("Al", "C"), kept.map { cell.atoms[it].symbol }.toSet())
    }
}
