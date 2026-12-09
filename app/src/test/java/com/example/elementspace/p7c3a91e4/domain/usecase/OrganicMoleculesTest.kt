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
    fun `seventy-seven molecules, unique in the library, with both languages, a book or paper and a PubChem source`() {
        assertEquals(77, all.size)
        val library = BundledMoleculeRepository().all().map { it.id }
        assertEquals(library.size, library.toSet().size)
        all.forEach { m ->
            assertTrue(m.id, m.id in library)
            listOf(m.name, m.geometry, m.property, m.source).forEach { assertTrue(m.id, it.zh.isNotBlank() && it.en.isNotBlank()) }
            assertTrue(m.id, listOf("人教版", "Clayden", "Science 325", "doi:10.").any { m.source.zh.contains(it) } && m.source.zh.contains("PubChem CID") && m.source.en.contains("PubChem CID"))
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
        val expected = mapOf("H" to setOf(1.0), "C" to setOf(4.0), "O" to setOf(2.0), "N" to setOf(3.0, 4.0), "Cl" to setOf(1.0), "F" to setOf(1.0), "S" to setOf(2.0))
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
                val pair = setOf(m.atoms[b.a].symbol, m.atoms[b.b].symbol)
                // Sulfur is a bigger atom than C, N or O: S–H (cysteine) is 1.34 Å, and the C–S bonds of penicillin's
                // five-membered ring reach 1.86 Å.
                val range = if (pair == setOf("S", "H")) 1.3f..1.4f else if ("H" in pair) 0.9f..1.15f else if ("S" in pair) 1.6f..1.9f else 1.15f..1.85f
                assertTrue("${m.id} ${b.a}-${b.b} $d", d in range)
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
        // v1.78.0. One six-membered ring: marked, pyridine's nitrogen included. Fused six-membered rings: left as written, not half marked.
        listOf("pyridine", "indole").forEach { id ->
            assertEquals(id, 6, byId.getValue(id).aromaticRing.size)
            assertEquals(id, 6, byId.getValue(id).bonds.count { it.order == MolBond.AROMATIC })
        }
        listOf("naphthalene", "anthracene", "pentacene", "quinoline").forEach { id ->
            assertTrue(id, byId.getValue(id).aromaticRing.isEmpty())
            assertEquals(id, 0, byId.getValue(id).bonds.count { it.order == MolBond.AROMATIC })
        }
        // All the new rings are flat (a methyl group's hydrogens apart).
        listOf("pyridine", "pyrrole", "furan", "thiophene", "imidazole", "indole", "quinoline", "naphthalene", "anthracene", "pentacene", "uracil").forEach { id ->
            assertTrue(id, byId.getValue(id).atoms.all { kotlin.math.abs(it.position.z) < 0.05f })
        }
    }

    /** How many hydrogens atom [i] carries. */
    private fun hydrogens(m: Molecule, i: Int) = neighbours(m, i).count { m.atoms[it].symbol == "H" }

    @Test
    fun `the bases have their hydrogens where DNA has them and the triazole its methyl where a click product has a substituent`() {
        fun ringNitrogens(m: Molecule) = m.atoms.indices.filter { m.atoms[it].symbol == "N" && hydrogens(m, it) < 2 }
        fun methyl(m: Molecule) = m.atoms.indices.single { m.atoms[it].symbol == "C" && hydrogens(m, it) == 3 && neighbours(m, it).any { n -> m.atoms[n].symbol == "N" } }
        // 1-Methylcytosine: the amino group apart, no nitrogen carries hydrogen; the methyl is on a ring N next to the C=O carbon and a CH.
        val c = byId.getValue("methylcytosine")
        assertEquals(listOf(0, 0), ringNitrogens(c).map { hydrogens(c, it) })
        val n1 = neighbours(c, methyl(c)).single { c.atoms[it].symbol == "N" }
        assertEquals(listOf(0, 1), neighbours(c, n1).filter { it != methyl(c) }.map { hydrogens(c, it) }.sorted())
        // 9-Methylguanine: exactly one ring N–H, between the C=O carbon and the carbon that carries NH2; the methyl on the five-membered ring.
        val g = byId.getValue("methylguanine")
        val nh = ringNitrogens(g).single { hydrogens(g, it) == 1 }
        val beside = neighbours(g, nh).filter { g.atoms[it].symbol == "C" }
        assertTrue(beside.any { cAtom -> neighbours(g, cAtom).any { g.atoms[it].symbol == "O" } })
        assertTrue(beside.any { cAtom -> neighbours(g, cAtom).any { g.atoms[it].symbol == "N" && hydrogens(g, it) == 2 } })
        val n9 = neighbours(g, methyl(g)).single { g.atoms[it].symbol == "N" }
        assertTrue(neighbours(g, n9).any { g.atoms[it].symbol == "C" && hydrogens(g, it) == 1 })
        // Thymine and uracil: both ring nitrogens carry H (the diketo form).
        listOf("thymine", "uracil").forEach { id -> assertEquals(id, listOf(1, 1), ringNitrogens(byId.getValue(id)).map { hydrogens(byId.getValue(id), it) }) }
        // 1-Methyl-1,2,3-triazole: three nitrogens in a row, the methyl on an end one.
        val t = byId.getValue("methyltriazole")
        val n = neighbours(t, methyl(t)).single { t.atoms[it].symbol == "N" }
        assertEquals(1, neighbours(t, n).count { t.atoms[it].symbol == "N" })
        assertEquals(3, t.atoms.count { it.symbol == "N" })
        // Pyrrole's and imidazole's N–H, and no hydrogen on the nitrogen of pyridine or quinoline.
        assertEquals(1, hydrogens(byId.getValue("pyrrole"), byId.getValue("pyrrole").atoms.indexOfFirst { it.symbol == "N" }))
        assertEquals(listOf(0, 1), ringNitrogens(byId.getValue("imidazole")).map { hydrogens(byId.getValue("imidazole"), it) }.sorted())
        listOf("pyridine", "quinoline").forEach { id -> assertEquals(id, 0, hydrogens(byId.getValue(id), byId.getValue(id).atoms.indexOfFirst { it.symbol == "N" })) }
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
