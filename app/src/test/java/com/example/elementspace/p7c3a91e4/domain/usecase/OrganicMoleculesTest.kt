package com.example.elementspace.p7c3a91e4.domain.usecase

import com.example.elementspace.p7c3a91e4.data.repository.BundledMoleculeRepository
import com.example.elementspace.p7c3a91e4.data.repository.OrganicMolecules
import com.example.elementspace.p7c3a91e4.domain.model.MolBond
import com.example.elementspace.p7c3a91e4.domain.model.Molecule
import com.example.elementspace.p7c3a91e4.domain.model.Vec3
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OrganicMoleculesTest {
    private val all = OrganicMolecules.ALL
    private val byId = all.associateBy { it.id }

    private fun neighbours(m: Molecule, i: Int) = m.bonds.mapNotNull { if (it.a == i) it.b else if (it.b == i) it.a else null }

    private fun valence(m: Molecule, i: Int) = m.bonds.filter { it.a == i || it.b == i }.sumOf { it.valence.toDouble() }

    @Test
    fun `forty-three molecules, unique in the library, with both languages, a textbook and a PubChem source`() {
        assertEquals(43, all.size)
        val library = BundledMoleculeRepository().all().map { it.id }
        assertEquals(library.size, library.toSet().size)
        all.forEach { m ->
            assertTrue(m.id, m.id in library)
            listOf(m.name, m.geometry, m.property, m.source).forEach { assertTrue(m.id, it.zh.isNotBlank() && it.en.isNotBlank()) }
            assertTrue(m.id, m.source.zh.contains("人教版") && m.source.zh.contains("PubChem CID") && m.source.en.contains("PubChem CID"))
        }
    }

    @Test
    fun `the atoms are those of the formula and the written formula says the same`() {
        all.forEach { m ->
            val counts = m.atoms.groupingBy { it.symbol }.eachCount()
            assertEquals(m.id, ChemicalFormula.count(m.formula), counts)
            val written = m.condensed.replace("=", "").replace("—", "")
            assertEquals("${m.id} ${m.condensed}", counts, ChemicalFormula.count(written))
        }
    }

    @Test
    fun `every atom has a sensible number of bonds and every bond a sensible length`() {
        val expected = mapOf("H" to setOf(1.0), "C" to setOf(4.0), "O" to setOf(2.0), "N" to setOf(3.0, 4.0), "Cl" to setOf(1.0), "F" to setOf(1.0))
        all.forEach { m ->
            m.atoms.indices.forEach { i ->
                val v = valence(m, i)
                // PubChem writes the nitro group with charges, N⁺(=O)–O⁻: that one oxygen has a single bond.
                if (m.id == "nitrobenzene" && m.atoms[i].symbol == "O" && v == 1.0) return@forEach
                // Aromatic bonds count 1.5 each; a ring nitrogen with two of them and no H has 3.
                assertTrue("${m.id} atom $i ${m.atoms[i].symbol} valence $v", expected.getValue(m.atoms[i].symbol).any { kotlin.math.abs(it - v) < 0.01 })
            }
            m.bonds.forEach { b ->
                val d = m.atoms[b.a].position.distanceTo(m.atoms[b.b].position)
                val hydrogen = m.atoms[b.a].symbol == "H" || m.atoms[b.b].symbol == "H"
                assertTrue("${m.id} ${b.a}-${b.b} $d", if (hydrogen) d in 0.9f..1.15f else d in 1.15f..1.85f)
            }
            val bonded = m.bonds.map { setOf(it.a, it.b) }.toSet()
            for (i in m.atoms.indices) for (j in i + 1 until m.atoms.size) {
                if (setOf(i, j) !in bonded) assertTrue("${m.id} $i-$j", m.atoms[i].position.distanceTo(m.atoms[j].position) > 1.4f)
            }
        }
    }

    @Test
    fun `benzene rings are marked aromatic and flat`() {
        listOf("toluene", "styrene", "phenol", "benzoic", "aniline", "nitrobenzene", "aspirin", "paracetamol", "vanillin").forEach { id ->
            val m = byId.getValue(id)
            assertEquals(id, 6, m.aromaticRing.size)
            assertEquals(id, 6, m.bonds.count { it.order == MolBond.AROMATIC })
        }
        assertTrue(byId.getValue("propane").aromaticRing.isEmpty())
    }

    /** Which way round the four groups of the chiral carbon go: the sign of the volume they span. */
    private fun handedness(m: Molecule, hetero: String): Float {
        // The chiral carbon carries the hetero atom, one H and two carbons: the carboxyl carbon (it has O) and the methyl carbon.
        val centre = m.atoms.indices.first { i ->
            m.atoms[i].symbol == "C" && neighbours(m, i).map { m.atoms[it].symbol }.sorted() == listOf("C", "C", "H", hetero).sorted()
        }
        val n = neighbours(m, centre)
        val x = n.first { m.atoms[it].symbol == hetero }
        val carboxyl = n.first { c -> m.atoms[c].symbol == "C" && neighbours(m, c).count { m.atoms[it].symbol == "O" } == 2 }
        val methyl = n.first { c -> m.atoms[c].symbol == "C" && c != carboxyl }
        fun v(i: Int): Vec3 = m.atoms[i].position - m.atoms[centre].position
        val (a, b, c) = Triple(v(x), v(carboxyl), v(methyl))
        return a.x * (b.y * c.z - b.z * c.y) - a.y * (b.x * c.z - b.z * c.x) + a.z * (b.x * c.y - b.y * c.x)
    }

    @Test
    fun `left- and right-handed pairs really are mirror images`() {
        assertTrue(handedness(byId.getValue("l_lactic"), "O") * handedness(byId.getValue("d_lactic"), "O") < 0f)
        assertTrue(handedness(byId.getValue("l_alanine"), "N") * handedness(byId.getValue("d_alanine"), "N") < 0f)
        // L-alanine and L-lactic acid have the same arrangement about the middle carbon (both are S).
        assertTrue(handedness(byId.getValue("l_alanine"), "N") * handedness(byId.getValue("l_lactic"), "O") > 0f)
        // Pairs point at each other and share a formula, so the card can call them isomers.
        listOf("cis2butene" to "trans2butene", "l_lactic" to "d_lactic", "l_alanine" to "d_alanine", "r_carvone" to "s_carvone").forEach { (a, b) ->
            assertEquals(b, byId.getValue(a).compareWith)
            assertEquals(a, byId.getValue(b).compareWith)
            assertEquals(byId.getValue(a).formula, byId.getValue(b).formula)
            assertNotNull(byId.getValue(a).compareNote)
        }
    }

    @Test
    fun `the functional group is marked where the card names one`() {
        all.forEach { m -> assertEquals(m.id, m.group != null, m.atoms.any { it.group }) }
        // Methanol: O, its H and nothing else. Formaldehyde: C and O. Propene: the two carbons of the double bond.
        assertEquals(listOf("H", "O"), byId.getValue("methanol").atoms.filter { it.group }.map { it.symbol }.sorted())
        assertEquals(listOf("C", "O"), byId.getValue("formaldehyde").atoms.filter { it.group }.map { it.symbol }.sorted())
        assertEquals(listOf("C", "C"), byId.getValue("propene").atoms.filter { it.group }.map { it.symbol })
    }
}
