package com.example.elementspace.p7c3a91e4.domain.usecase

import com.example.elementspace.p7c3a91e4.data.repository.BundledMoleculeRepository
import com.example.elementspace.p7c3a91e4.data.repository.Compounds
import com.example.elementspace.p7c3a91e4.data.repository.Oxoacids
import com.example.elementspace.p7c3a91e4.domain.model.Skeleton
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Oxoacid molecules (v1.33.0). */
class OxoacidsTest {
    private val byId = Oxoacids.ALL.associateBy { it.id }

    @Test
    fun `six acids, in the library, with both languages, a source and atoms that match the formula`() {
        val library = BundledMoleculeRepository().all().map { it.id }
        assertEquals(setOf("h2so4", "h2so3", "hno3", "h3po4", "h2co3", "hclo"), byId.keys)
        assertEquals(library.size, library.toSet().size)
        Oxoacids.ALL.forEach { m ->
            assertTrue(m.id, m.id in library && m.skeleton == Skeleton.INORGANIC)
            listOf(m.name, m.geometry, m.property, m.source, m.group!!).forEach { assertTrue(m.id, it.zh.isNotBlank() && it.en.isNotBlank()) }
            assertEquals(m.id, ChemicalFormula.count(m.formula), m.atoms.groupingBy { it.symbol }.eachCount())
            assertEquals(m.id, ChemicalFormula.count(m.formula), ChemicalFormula.count(m.condensed))
            assertTrue(m.id, m.source.zh.contains("PubChem CID"))
        }
    }

    @Test
    fun `every hydrogen is on an oxygen, and the hydroxyl groups are what is marked`() {
        Oxoacids.ALL.forEach { m ->
            val hydroxyl = HashSet<Int>()
            m.atoms.forEachIndexed { i, a ->
                if (a.symbol != "H") return@forEachIndexed
                val bonds = m.bonds.filter { it.a == i || it.b == i }
                assertEquals("${m.id} H$i", 1, bonds.size)
                val other = bonds[0].let { if (it.a == i) it.b else it.a }
                assertEquals("${m.id} H$i", "O", m.atoms[other].symbol)
                hydroxyl += i
                hydroxyl += other
            }
            assertEquals(m.id, hydroxyl, m.atoms.indices.filter { m.atoms[it].group }.toSet())
        }
    }

    @Test
    fun `bond lengths are plausible and the counts behind the strength rule are right`() {
        Oxoacids.ALL.forEach { m ->
            m.bonds.forEach { b ->
                val d = m.atoms[b.a].position.distanceTo(m.atoms[b.b].position)
                assertTrue("${m.id} ${m.atoms[b.a].symbol}-${m.atoms[b.b].symbol} $d", d in 0.9f..1.75f)
            }
        }
        // Oxygens that carry no hydrogen: 2 for the strong acids, 1 for the moderate ones, 0 for hypochlorous acid.
        fun bare(id: String): Int {
            val m = byId.getValue(id)
            val withH = m.bonds.filter { m.atoms[it.a].symbol == "H" || m.atoms[it.b].symbol == "H" }.flatMap { listOf(it.a, it.b) }.toSet()
            return m.atoms.indices.count { m.atoms[it].symbol == "O" && it !in withH }
        }
        assertEquals(mapOf("h2so4" to 2, "hno3" to 2, "h2so3" to 1, "h3po4" to 1, "h2co3" to 1, "hclo" to 0), byId.keys.associateWith(::bare))
    }

    @Test
    fun `the three-element list links each acid to its model`() {
        val linked = Compounds.TERNARY.values.flatten().filter { it.moleculeId in byId.keys }.associate { it.formula to it.moleculeId }
        assertEquals(mapOf("H2SO4" to "h2so4", "H2SO3" to "h2so3", "HNO3" to "hno3", "H3PO4" to "h3po4", "H2CO3" to "h2co3", "HClO" to "hclo"), linked)
    }
}
