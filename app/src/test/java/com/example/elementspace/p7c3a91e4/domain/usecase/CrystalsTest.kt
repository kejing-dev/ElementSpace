package com.example.elementspace.p7c3a91e4.domain.usecase

import com.example.elementspace.p7c3a91e4.data.repository.BundledMoleculeRepository
import com.example.elementspace.p7c3a91e4.data.repository.Crystals
import com.example.elementspace.p7c3a91e4.data.repository.Frontiers
import com.example.elementspace.p7c3a91e4.domain.model.Molecule
import com.example.elementspace.p7c3a91e4.domain.model.Skeleton
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CrystalsTest {
    private val byId = Crystals.ALL.associateBy { it.id }

    private fun counts(m: Molecule) = m.atoms.groupingBy { it.symbol }.eachCount()

    private fun neighbours(m: Molecule, i: Int) = m.bonds.count { it.a == i || it.b == i }

    @Test
    fun `nine structures, in the library, with both languages and a source`() {
        assertEquals(9, Crystals.ALL.size)
        val library = BundledMoleculeRepository().all().map { it.id }
        assertEquals(library.size, library.toSet().size)
        Crystals.ALL.forEach { m ->
            assertTrue(m.id, m.id in library && m.skeleton == Skeleton.CRYSTAL)
            listOf(m.name, m.geometry, m.property, m.source).forEach { assertTrue(m.id, it.zh.isNotBlank() && it.en.isNotBlank()) }
            // The cell holds only the elements of the formula.
            assertEquals(m.id, ChemicalFormula.count(m.formula).keys, counts(m).keys)
        }
    }

    @Test
    fun `every stick is one nearest-neighbour distance long and nothing sits closer than that`() {
        Crystals.ALL.forEach { m ->
            val nearest = Crystals.NEAREST.getValue(m.id)
            m.bonds.forEach { b -> assertEquals("${m.id} ${b.a}-${b.b}", nearest, m.atoms[b.a].position.distanceTo(m.atoms[b.b].position), 0.07f) }
            val bonded = m.bonds.map { setOf(it.a, it.b) }.toSet()
            for (i in m.atoms.indices) for (j in i + 1 until m.atoms.size) {
                val d = m.atoms[i].position.distanceTo(m.atoms[j].position)
                assertTrue("${m.id} $i-$j $d", d > nearest - 0.07f)
                // In an ionic or metallic cell every nearest pair of the bonded kinds is joined.
                if (m.id != "dryice" && d < nearest + 0.07f && m.atoms[i].symbol != m.atoms[j].symbol) assertTrue("${m.id} $i-$j not joined", setOf(i, j) in bonded)
            }
        }
    }

    @Test
    fun `cells hold the atoms of their structure type and the centre atom has the textbook coordination number`() {
        assertEquals(mapOf("Na" to 14, "Cl" to 13), counts(byId.getValue("nacl")))
        assertEquals(mapOf("Cl" to 8, "Cs" to 1), counts(byId.getValue("cscl")))
        assertEquals(mapOf("S" to 14, "Zn" to 4), counts(byId.getValue("zns")))
        assertEquals(mapOf("Ca" to 14, "F" to 8), counts(byId.getValue("caf2")))
        assertEquals(mapOf("Cs" to 8, "Pb" to 1, "I" to 6), counts(byId.getValue("perovskite")))
        assertEquals(mapOf("C" to 14, "O" to 28), counts(byId.getValue("dryice")))
        assertEquals(14, byId.getValue("cu_fcc").atoms.size)
        assertEquals(9, byId.getValue("fe_bcc").atoms.size)
        assertEquals(17, byId.getValue("mg_hcp").atoms.size)

        fun centre(id: String, symbol: String): Int {
            val m = byId.getValue(id)
            val i = m.atoms.indices.filter { m.atoms[it].symbol == symbol }.minBy { m.atoms[it].position.length() }
            return neighbours(m, i)
        }
        assertEquals(6, centre("nacl", "Cl"))
        assertEquals(8, centre("cscl", "Cs"))
        assertEquals(4, centre("zns", "Zn"))
        assertEquals(4, centre("caf2", "F"))
        assertEquals(6, centre("perovskite", "Pb"))
        assertEquals(8, centre("fe_bcc", "Fe"))
        // Sticks inside one face-centred cell: 24 corner–face and 12 face–face.
        assertEquals(36, byId.getValue("cu_fcc").bonds.size)
        // Each atom of the middle layer touches three above, three below and the other two of its own layer.
        val mg = byId.getValue("mg_hcp")
        mg.atoms.indices.filter { kotlin.math.abs(mg.atoms[it].position.y) < 0.01f }.forEach { assertEquals(8, neighbours(mg, it)) }
        // Dry ice: every CO2 is a straight O=C=O.
        val ice = byId.getValue("dryice")
        assertEquals(28, ice.bonds.size)
        assertTrue(ice.bonds.all { it.order == 2 })
    }

    @Test
    fun `the structures a frontier topic names exist`() {
        Frontiers.ALL.forEach { t -> t.models.forEach { assertNotNull("${t.id} -> $it", BundledMoleculeRepository().molecule(it)) } }
        assertEquals(listOf("perovskite"), Frontiers.topic("perovskite")!!.models)
    }
}
