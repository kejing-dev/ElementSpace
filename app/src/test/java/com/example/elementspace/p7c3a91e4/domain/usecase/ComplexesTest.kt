package com.example.elementspace.p7c3a91e4.domain.usecase

import com.example.elementspace.p7c3a91e4.data.repository.BundledElementRepository
import com.example.elementspace.p7c3a91e4.data.repository.BundledMoleculeRepository
import com.example.elementspace.p7c3a91e4.data.repository.Complexes
import com.example.elementspace.p7c3a91e4.domain.model.Molecule
import com.example.elementspace.p7c3a91e4.domain.model.Skeleton
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

/** Coordination complexes (v1.26.0): the counts, shapes and distances the cards state. */
class ComplexesTest {
    private val byId = Complexes.ALL.associateBy { it.id }
    private val metals = setOf("Cu", "Ag", "Fe", "Co", "Pt", "Ni")

    private fun metal(m: Molecule) = m.atoms.indexOfFirst { it.symbol in metals }

    private fun donors(m: Molecule): List<Int> {
        val centre = metal(m)
        return m.bonds.filter { it.a == centre || it.b == centre }.map { if (it.a == centre) it.b else it.a }
    }

    @Test
    fun `ten complexes, in the library, with both languages, a source and atoms that match the formula`() {
        val library = BundledMoleculeRepository().all().map { it.id }
        val elements = BundledElementRepository().elements().map { it.symbol }.toSet()
        assertEquals(10, Complexes.ALL.size)
        assertEquals(library.size, library.toSet().size)
        Complexes.ALL.forEach { m ->
            assertTrue(m.id, m.id in library && m.skeleton == Skeleton.COMPLEX)
            listOf(m.name, m.geometry, m.property, m.source, m.group!!).forEach { assertTrue(m.id, it.zh.isNotBlank() && it.en.isNotBlank()) }
            assertEquals(m.id, ChemicalFormula.count(m.formula), m.atoms.groupingBy { it.symbol }.eachCount())
            assertTrue(m.id, m.symbols.all { it in elements })
            assertEquals(m.id, 1, m.atoms.count { it.symbol in metals })
        }
    }

    @Test
    fun `every bond is as long as the measured value and atoms that are not bonded keep apart`() {
        Complexes.ALL.forEach { m ->
            val reference = Complexes.REFERENCE.getValue(m.id)
            m.bonds.forEach { b ->
                val key = listOf(m.atoms[b.a].symbol, m.atoms[b.b].symbol).sorted().joinToString("-")
                // A pair may have a second measured length under "<pair> long" (the two distant waters of [Cu(H₂O)₆]²⁺).
                val expected = listOfNotNull(reference.lengths[key] ?: error("${m.id}: no reference length for $key"), reference.lengths["$key long"])
                val length = m.atoms[b.a].position.distanceTo(m.atoms[b.b].position)
                assertTrue("${m.id} $key $length", expected.any { abs(it - length) < 0.02f })
            }
            val bonded = m.bonds.map { setOf(it.a, it.b) }.toSet()
            for (i in m.atoms.indices) for (j in i + 1 until m.atoms.size) {
                if (setOf(i, j) in bonded) continue
                assertTrue("${m.id} $i-$j", m.atoms[i].position.distanceTo(m.atoms[j].position) > 1.5f)
            }
            m.angles.forEach { a ->
                val shown = if (a.label == "109°28′") 109.47f else a.label.removeSuffix("°").toFloat()
                assertEquals("${m.id} ${a.label}", shown, a.degrees, 0.3f)
            }
        }
    }

    @Test
    fun `coordination numbers and shapes are what the cards say`() {
        val expected = mapOf("cu_nh3_4" to 4, "ag_nh3_2" to 2, "fe_cn_6" to 6, "co_nh3_6" to 6, "cisplatin" to 4, "transplatin" to 4, "ni_co_4" to 4, "fe_co_5" to 5, "ferrocene" to 10, "cu_h2o_6" to 6)
        expected.forEach { (id, count) ->
            val m = byId.getValue(id)
            assertEquals(id, count, donors(m).size)
            // The marked atoms are the metal and what is bonded to it.
            assertEquals(id, (donors(m) + metal(m)).toSet(), m.atoms.indices.filter { m.atoms[it].group }.toSet())
        }
        // Flat squares: the metal and its four donors in one plane.
        listOf("cu_nh3_4", "cisplatin", "transplatin").forEach { id ->
            val m = byId.getValue(id)
            (donors(m) + metal(m)).forEach { assertEquals(id, 0f, m.atoms[it].position.z, 0.01f) }
        }
        // A straight line through silver.
        byId.getValue("ag_nh3_2").let { m -> donors(m).forEach { assertEquals(0f, abs(m.atoms[it].position.y) + abs(m.atoms[it].position.z), 0.01f) } }
        // Ferrocene: the centre of each ring is 1.66 Å from the iron and the two rings are parallel.
        byId.getValue("ferrocene").let { m ->
            val heights = donors(m).map { m.atoms[it].position.y }
            assertEquals(5, heights.count { abs(it - 1.66f) < 0.01f })
            assertEquals(5, heights.count { abs(it + 1.66f) < 0.01f })
        }
    }

    @Test
    fun `cisplatin and transplatin are isomers - same atoms, chlorines 90 or 180 degrees apart`() {
        val cis = byId.getValue("cisplatin")
        val trans = byId.getValue("transplatin")
        assertEquals(cis.formula, trans.formula)
        assertEquals("transplatin", cis.compareWith)
        assertEquals("cisplatin", trans.compareWith)
        fun clPtCl(m: Molecule): Float {
            val cl = m.atoms.indices.filter { m.atoms[it].symbol == "Cl" }
            return MoleculeBuilder().apply { m.atoms.forEach { atom(it.symbol, it.position) } }.degrees(metal(m), cl[0], cl[1])
        }
        assertEquals(90f, clPtCl(cis), 0.1f)
        assertEquals(180f, clPtCl(trans), 0.1f)
    }

    @Test
    fun `the carbonyls obey the 18-electron count on the card`() {
        // Valence electrons of the metal atom plus two from each CO.
        assertEquals(18, 10 + 2 * donors(byId.getValue("ni_co_4")).size)
        assertEquals(18, 8 + 2 * donors(byId.getValue("fe_co_5")).size)
    }
}
