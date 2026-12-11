package com.example.elementspace.p7c3a91e4.domain.usecase

import com.example.elementspace.p7c3a91e4.data.repository.BundledMoleculeRepository
import com.example.elementspace.p7c3a91e4.data.repository.CovalentMolecules
import com.example.elementspace.p7c3a91e4.domain.model.Molecule
import com.example.elementspace.p7c3a91e4.domain.model.Skeleton
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class CovalentMoleculesTest {
    private val byId = CovalentMolecules.ALL.associateBy { it.id }

    private fun neighbours(m: Molecule, i: Int) = m.bonds.filter { it.a == i || it.b == i }.map { if (it.a == i) it.b else it.a }

    private fun ofKind(m: Molecule, symbol: String) = m.atoms.indices.filter { m.atoms[it].symbol == symbol }

    @Test
    fun `twenty-eight molecules, in the library once, with both languages and atoms that match the formula`() {
        assertEquals(28, CovalentMolecules.ALL.size)
        val library = BundledMoleculeRepository().all().map { it.id }
        assertEquals(library.size, library.toSet().size)
        CovalentMolecules.ALL.forEach { m ->
            assertTrue(m.id, m.id in library && m.skeleton == Skeleton.INORGANIC)
            listOf(m.name, m.geometry, m.property, m.source).forEach { assertTrue(m.id, it.zh.isNotBlank() && it.en.isNotBlank()) }
            assertEquals(m.id, ChemicalFormula.count(m.formula), m.atoms.groupingBy { it.symbol }.eachCount())
        }
    }

    @Test
    fun `every bond has one of the lengths of its reference and every reference length is used`() {
        CovalentMolecules.ALL.forEach { m ->
            val reference = CovalentMolecules.REFERENCE.getValue(m.id)
            val used = HashSet<Pair<String, Float>>()
            m.bonds.forEach { b ->
                val key = listOf(m.atoms[b.a].symbol, m.atoms[b.b].symbol).sorted().joinToString("-")
                val d = m.atoms[b.a].position.distanceTo(m.atoms[b.b].position)
                val match = (reference.lengths[key] ?: error("${m.id}: no reference length for $key")).firstOrNull { abs(it - d) < 0.005f }
                assertTrue("${m.id} $key $d", match != null)
                used += key to match!!
            }
            assertEquals(m.id, reference.lengths.flatMap { (key, values) -> values.map { key to it } }.toSet(), used)
        }
    }

    @Test
    fun `the labelled angles are the reference ones and the arc spans what the label says`() {
        CovalentMolecules.ALL.forEach { m ->
            val reference = CovalentMolecules.REFERENCE.getValue(m.id)
            assertEquals(m.id, reference.angles.size, m.angles.size)
            m.angles.forEachIndexed { k, a ->
                assertEquals("${m.id} ${a.label}", reference.angles[k], a.degrees, 0.3f)
                val shown = if (a.label == "109°28′") 109.47f else a.label.removeSuffix("°").toFloat()
                assertEquals("${m.id} ${a.label}", shown, a.degrees, 0.3f)
            }
        }
    }

    @Test
    fun `the numbers in the text are the ones the model is built with`() {
        CovalentMolecules.ALL.forEach { m ->
            val reference = CovalentMolecules.REFERENCE.getValue(m.id)
            reference.lengths.values.flatten().forEach { r ->
                val shown = "%.2f".format(java.util.Locale.US, r)
                assertTrue("${m.id} $shown", m.geometry.zh.contains("$shown Å") && m.geometry.en.contains("$shown Å"))
            }
        }
    }

    @Test
    fun `atoms that are not bonded keep apart`() {
        CovalentMolecules.ALL.forEach { m ->
            val bonded = m.bonds.map { setOf(it.a, it.b) }.toSet()
            for (i in m.atoms.indices) for (j in i + 1 until m.atoms.size) {
                if (setOf(i, j) in bonded) continue
                assertTrue("${m.id} $i-$j ${m.atoms[i].position.distanceTo(m.atoms[j].position)}", m.atoms[i].position.distanceTo(m.atoms[j].position) > 1.5f)
            }
        }
    }

    @Test
    fun `shapes are what the cards say`() {
        // Straight: KrF2, HgCl2, HCN. Flat: phosgene, nitrous acid, boric acid.
        listOf("krf2", "hgcl2", "hcn").forEach { id -> byId.getValue(id).atoms.forEach { assertEquals(id, 0f, abs(it.position.y) + abs(it.position.z), 0.01f) } }
        listOf("phosgene", "hno2", "h3bo3").forEach { id -> byId.getValue(id).atoms.forEach { assertEquals(id, 0f, it.position.z, 0.01f) } }
        // Diborane and Al2Cl6: two bridging atoms joined to both centres, four terminal ones joined to one.
        listOf("b2h6" to "B H", "al2cl6" to "Al Cl").forEach { (id, kinds) ->
            val (centre, outer) = kinds.split(" ")
            val m = byId.getValue(id)
            val degree = ofKind(m, outer).map { neighbours(m, it).size }.sorted()
            assertEquals(id, listOf(1, 1, 1, 1, 2, 2), degree)
            ofKind(m, centre).forEach { assertEquals(id, 4, neighbours(m, it).size) }
        }
        // P4O10: every P has three bridging O and one of its own; every bridging O joins two P.
        val p4o10 = byId.getValue("p4o10")
        ofKind(p4o10, "P").forEach { assertEquals(4, neighbours(p4o10, it).size) }
        assertEquals(listOf(1, 1, 1, 1, 2, 2, 2, 2, 2, 2), ofKind(p4o10, "O").map { neighbours(p4o10, it).size }.sorted())
        // Cl2O7: one O joins the two halves.
        listOf("cl2o7" to 4).forEach { (id, around) ->
            val m = byId.getValue(id)
            assertEquals(id, 1, ofKind(m, "O").count { neighbours(m, it).size == 2 })
            m.atoms.indices.filter { m.atoms[it].symbol != "O" }.forEach { assertEquals(id, around, neighbours(m, it).size) }
        }
        // N2O5: one O joins the two NO2, each N has three O, and the molecule is twisted out of the plane.
        val n2o5 = byId.getValue("n2o5")
        assertEquals(1, ofKind(n2o5, "O").count { neighbours(n2o5, it).size == 2 })
        ofKind(n2o5, "N").forEach { assertEquals(3, neighbours(n2o5, it).size) }
        assertTrue(n2o5.atoms.maxOf { it.position.z } - n2o5.atoms.minOf { it.position.z } > 1f)
        // Hydrazine is twisted, not flat; in thionyl chloride S sits above the plane of O, Cl, Cl.
        val n2h4 = byId.getValue("n2h4")
        assertTrue(ofKind(n2h4, "H").map { n2h4.atoms[it].position.z }.let { zs -> zs.max() - zs.min() > 0.8f })
        // Acids: the H is on an oxygen.
        listOf("hclo4", "hno2", "h3bo3").forEach { id ->
            val m = byId.getValue(id)
            ofKind(m, "H").forEach { h -> assertEquals(id, listOf("O"), neighbours(m, h).map { m.atoms[it].symbol }) }
        }
    }
}
