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
    fun `forty-six structures, in the library, with both languages and a source`() {
        assertEquals(46, Crystals.ALL.size)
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
    fun `the cells of v1_72 hold the atoms of their structure type with its coordination numbers`() {
        fun ofKind(m: Molecule, symbol: String) = m.atoms.indices.filter { m.atoms[it].symbol == symbol }
        fun middle(m: Molecule, symbol: String) = ofKind(m, symbol).minBy { m.atoms[it].position.length() }

        // Rock salt: the first element on the corners and face centres, the second in the middle with six neighbours.
        val rockSalt =
            listOf(
                "lih" to "Li H", "mgo" to "Mg O", "cao" to "Ca O", "feo" to "Fe O", "lif" to "Li F", "naf" to "Na F", "nabr" to "Na Br",
                "nai" to "Na I", "kcl" to "K Cl", "kbr" to "K Br", "ki" to "K I", "agcl" to "Ag Cl", "agbr" to "Ag Br", "pbs" to "Pb S", "tin" to "Ti N",
            )
        rockSalt.forEach { (id, kinds) ->
            val (corner, centre) = kinds.split(" ")
            val m = byId.getValue(id)
            assertEquals(id, mapOf(corner to 14, centre to 13), counts(m))
            assertEquals(id, 6, neighbours(m, middle(m, centre)))
            assertEquals(id, m.atoms.maxOf { it.position.x } - m.atoms.minOf { it.position.x }, 2f * Crystals.NEAREST.getValue(id), 1e-3f)
        }
        // Antifluorite M2X and fluorite UO2: fourteen on the corners and faces, eight inside with four neighbours each.
        listOf("li2o" to "O Li", "na2o" to "O Na", "k2o" to "O K", "na2s" to "S Na", "uo2" to "U O").forEach { (id, kinds) ->
            val (corner, inside) = kinds.split(" ")
            val m = byId.getValue(id)
            assertEquals(id, mapOf(corner to 14, inside to 8), counts(m))
            ofKind(m, inside).forEach { assertEquals(id, 4, neighbours(m, it)) }
        }
        // Zinc blende: four atoms inside, each with four neighbours.
        listOf("cucl" to "Cl Cu", "gaas" to "As Ga", "inp" to "P In", "sic" to "C Si", "bn" to "N B").forEach { (id, kinds) ->
            val (corner, inside) = kinds.split(" ")
            val m = byId.getValue(id)
            assertEquals(id, mapOf(corner to 14, inside to 4), counts(m))
            ofKind(m, inside).forEach { assertEquals(id, 4, neighbours(m, it)) }
        }
        // Cuprite: each Cu between two O in a straight line, the middle O with four Cu.
        val cu2o = byId.getValue("cu2o")
        assertEquals(mapOf("O" to 9, "Cu" to 4), counts(cu2o))
        assertEquals(4, neighbours(cu2o, middle(cu2o, "O")))
        ofKind(cu2o, "Cu").forEach { cu ->
            val ends = cu2o.bonds.filter { it.a == cu || it.b == cu }.map { cu2o.atoms[if (it.a == cu) it.b else it.a].position }
            assertEquals(2, ends.size)
            assertEquals(0f, ((ends[0] + ends[1]) * 0.5f).distanceTo(cu2o.atoms[cu].position), 1e-3f)
        }
        // Rutile: the middle metal in an octahedron, the two O inside joined to three metals.
        listOf("tio2" to "Ti", "sno2" to "Sn", "mno2" to "Mn", "pbo2" to "Pb").forEach { (id, metal) ->
            val m = byId.getValue(id)
            assertEquals(id, mapOf(metal to 9, "O" to 6), counts(m))
            assertEquals(id, 6, neighbours(m, middle(m, metal)))
            assertEquals(id, 2, ofKind(m, "O").count { neighbours(m, it) == 3 })
        }
        // Wurtzite: seventeen atoms where hcp has them and ten of the other kind; the four that are not on the rim are tetrahedral.
        listOf("zno" to "Zn O", "aln" to "Al N", "gan" to "Ga N", "cds" to "Cd S", "cdse" to "Cd Se", "agi" to "Ag I").forEach { (id, kinds) ->
            val (lower, upper) = kinds.split(" ")
            val m = byId.getValue(id)
            assertEquals(id, mapOf(lower to 17, upper to 10), counts(m))
            assertEquals(id, 4, ofKind(m, upper).count { neighbours(m, it) == 4 })
            assertEquals(id, 6, ofKind(m, upper).count { neighbours(m, it) == 2 })
        }
        val batio3 = byId.getValue("batio3")
        assertEquals(mapOf("Ba" to 8, "Ti" to 1, "O" to 6), counts(batio3))
        assertEquals(6, neighbours(batio3, middle(batio3, "Ti")))
    }

    @Test
    fun `the cell edge in the text of a cubic cell is the one it is drawn with`() {
        Crystals.ALL.filter { it.geometry.zh.contains("边长") }.forEach { m ->
            val edge = Regex("边长约? ?([0-9.]+) Å").find(m.geometry.zh)!!.groupValues[1].toFloat()
            // The cube outline is the cell: its width is the edge.
            val width = m.outline.maxOf { maxOf(it.first.x, it.second.x) } - m.outline.minOf { minOf(it.first.x, it.second.x) }
            assertEquals(m.id, edge, width, 0.006f)
            assertEquals(m.id, edge, Regex("edge (about )?([0-9.]+) Å").find(m.geometry.en)!!.groupValues[2].toFloat(), 1e-4f)
        }
    }

    @Test
    fun `the structures a frontier topic names exist`() {
        Frontiers.ALL.forEach { t -> t.models.forEach { assertNotNull("${t.id} -> $it", BundledMoleculeRepository().molecule(it)) } }
        assertEquals(listOf("perovskite"), Frontiers.topic("perovskite")!!.models)
    }
}
