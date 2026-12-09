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
    fun `sixty-four structures, in the library, with both languages and a source`() {
        assertEquals(64, Crystals.ALL.size)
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
        // The cells drawn from atom positions have sticks of more than one length: they have a test of their own below.
        Crystals.ALL.filter { it.id !in Crystals.STICKS }.forEach { m ->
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
                "nai" to "Na I", "kcl" to "K Cl", "kbr" to "K Br", "ki" to "K I", "agcl" to "Ag Cl", "agbr" to "Ag Br", "pbs" to "Pb S", "tin" to "Ti N", "bao" to "Ba O",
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

    private fun length(m: Molecule, b: com.example.elementspace.p7c3a91e4.domain.model.MolBond) = m.atoms[b.a].position.distanceTo(m.atoms[b.b].position)

    private fun kinds(m: Molecule, b: com.example.elementspace.p7c3a91e4.domain.model.MolBond) = setOf(m.atoms[b.a].symbol, m.atoms[b.b].symbol)

    /** The sticks of atom [i] by the element at the other end. */
    private fun around(m: Molecule, i: Int) = m.bonds.filter { it.a == i || it.b == i }.groupingBy { m.atoms[if (it.a == i) it.b else it.a].symbol }.eachCount()

    private fun ofKind(m: Molecule, symbol: String) = m.atoms.indices.filter { m.atoms[it].symbol == symbol }

    @Test
    fun `a cell drawn from atom positions holds the atoms of its formula and only the sticks it names`() {
        val content =
            mapOf(
                "fes2" to mapOf("Fe" to 4, "S" to 8), "al2o3" to mapOf("Al" to 12, "O" to 18), "fe2o3" to mapOf("Fe" to 12, "O" to 18), "cr2o3" to mapOf("Cr" to 12, "O" to 18),
                "caco3" to mapOf("Ca" to 6, "C" to 6, "O" to 18), "mgco3" to mapOf("Mg" to 6, "C" to 6, "O" to 18), "nano3" to mapOf("Na" to 6, "N" to 6, "O" to 18),
                "fetio3" to mapOf("Fe" to 6, "Ti" to 6, "O" to 18), "mgal2o4" to mapOf("Mg" to 8, "Al" to 16, "O" to 32), "fe3o4" to mapOf("Fe" to 24, "O" to 32),
                "fecr2o4" to mapOf("Fe" to 8, "Cr" to 16, "O" to 32), "licoo2" to mapOf("Li" to 3, "Co" to 3, "O" to 6), "wc" to mapOf("W" to 1, "C" to 1),
                "sio2" to mapOf("Si" to 3, "O" to 6), "cufes2" to mapOf("Cu" to 4, "Fe" to 4, "S" to 8), "cuo" to mapOf("Cu" to 4, "O" to 4), "caoh2" to mapOf("Ca" to 1, "O" to 2, "H" to 2),
            )
        assertEquals(content, Crystals.CONTENT)
        assertEquals(content.keys, Crystals.STICKS.keys)
        content.forEach { (id, atoms) ->
            val m = byId.getValue(id)
            // One cell is a whole number of formula units.
            val formula = ChemicalFormula.count(m.formula)
            val units = atoms.getValue(formula.keys.first()) / formula.values.first()
            assertEquals(id, formula.mapValues { it.value * units }, atoms)
            val sticks = Crystals.STICKS.getValue(id)
            m.bonds.forEach { b -> assertTrue("$id ${b.a}-${b.b}", sticks.any { setOf(it.a, it.b) == kinds(m, b) && length(m, b) in it.min..it.max }) }
            val joined = m.bonds.map { setOf(it.a, it.b) }.toSet()
            val shortest = Crystals.NEAREST.getValue(id)
            for (i in m.atoms.indices) for (j in i + 1 until m.atoms.size) {
                val d = m.atoms[i].position.distanceTo(m.atoms[j].position)
                assertTrue("$id $i-$j $d", d > shortest - 0.01f)
                val pair = setOf(m.atoms[i].symbol, m.atoms[j].symbol)
                if (sticks.any { setOf(it.a, it.b) == pair && d in it.min..it.max }) assertTrue("$id $i-$j not joined", setOf(i, j) in joined)
            }
            // Every stick length is in the text, in both languages.
            sticks.forEach { stick ->
                val lengths = m.bonds.filter { kinds(m, it) == setOf(stick.a, stick.b) }.map { length(m, it) }.sorted()
                val groups = ArrayList<MutableList<Float>>()
                lengths.forEach { d -> if (groups.isNotEmpty() && d - groups.last().first() < 0.02f) groups.last() += d else groups += mutableListOf(d) }
                groups.map { String.format(java.util.Locale.US, "%.2f", it.average()) }.forEach { text ->
                    assertTrue("$id $text zh", m.geometry.zh.contains("$text Å") || m.geometry.zh.contains("$text–") || m.geometry.zh.contains("$text 和"))
                    assertTrue("$id $text en", m.geometry.en.contains("$text Å") || m.geometry.en.contains("$text–") || m.geometry.en.contains("$text and"))
                }
            }
            // The cell edges in the text are the ones the outline is drawn with.
            val edges = m.outline.map { it.first.distanceTo(it.second) }
            Regex("\\b([abc]) = ([0-9.]+) Å").findAll(m.geometry.zh).forEach { found ->
                val value = found.groupValues[2].toFloat()
                assertTrue("$id ${found.value}", edges.any { kotlin.math.abs(it - value) < 0.006f })
                assertTrue("$id ${found.value} en", m.geometry.en.contains(found.value))
            }
        }
    }

    @Test
    fun `the atoms of those cells have the neighbours of their structure type`() {
        fun most(id: String, symbol: String) = byId.getValue(id).let { m -> ofKind(m, symbol).maxOf { neighbours(m, it) } }
        fun all(id: String, symbol: String, expected: Map<String, Int>) = byId.getValue(id).let { m -> ofKind(m, symbol).forEach { assertEquals("$id $symbol $it", expected, around(m, it)) } }

        // Pyrite: every S has its partner; inside the cell an S has three Fe as well.
        val pyrite = byId.getValue("fes2")
        ofKind(pyrite, "S").forEach { assertEquals(1, around(pyrite, it)["S"]) }
        assertEquals(4, most("fes2", "S"))
        // Corundum: metal in an octahedron, O between four metals. Ilmenite the same with two metals.
        listOf("al2o3" to "Al", "fe2o3" to "Fe", "cr2o3" to "Cr").forEach { (id, metal) ->
            assertEquals(id, 6, most(id, metal))
            assertEquals(id, 4, most(id, "O"))
            assertEquals(id, mapOf(metal to 24, "O" to 22), counts(byId.getValue(id)))
        }
        assertEquals(6, most("fetio3", "Ti"))
        assertEquals(4, most("fetio3", "O"))
        // Calcite: every carbonate (nitrate) is whole, flat and three-fold.
        listOf("caco3" to "C", "mgco3" to "C", "nano3" to "N").forEach { (id, centre) ->
            val m = byId.getValue(id)
            ofKind(m, centre).forEach { c ->
                val o = m.bonds.filter { (it.a == c || it.b == c) && kinds(m, it) == setOf(centre, "O") }.map { m.atoms[if (it.a == c) it.b else it.a].position - m.atoms[c].position }
                assertEquals(id, 3, o.size)
                assertEquals(id, 0f, (o[0] + o[1] + o[2]).length(), 0.01f)
            }
        }
        // Spinel: octahedral metal with six O, O with four metals (three octahedral, one tetrahedral).
        listOf("mgal2o4" to "Al", "fe3o4" to "Fe", "fecr2o4" to "Cr").forEach { (id, six) ->
            assertEquals(id, 6, most(id, six))
            assertEquals(id, 4, most(id, "O"))
            assertEquals(id, 71, byId.getValue(id).atoms.size)
        }
        all("licoo2", "Co", mapOf("O" to 6))
        ofKind(byId.getValue("licoo2"), "Li").forEach { assertEquals(0, neighbours(byId.getValue("licoo2"), it)) }
        all("wc", "C", mapOf("W" to 6))
        all("cufes2", "S", mapOf("Cu" to 2, "Fe" to 2))
        all("cuo", "Cu", mapOf("O" to 4))
        all("caoh2", "O", mapOf("Ca" to 3, "H" to 1))
        // Quartz: every Si in a tetrahedron; at an O between two Si the angle is the 143.6° of the measured structure.
        all("sio2", "Si", mapOf("O" to 4))
        val quartz = byId.getValue("sio2")
        val bridges = ofKind(quartz, "O").filter { neighbours(quartz, it) == 2 }
        assertEquals(6, bridges.size)
        bridges.forEach { o ->
            val (p, q) = quartz.bonds.filter { it.a == o || it.b == o }.map { (quartz.atoms[if (it.a == o) it.b else it.a].position - quartz.atoms[o].position) }
            val cosine = (p.x * q.x + p.y * q.y + p.z * q.z) / (p.length() * q.length())
            assertEquals(143.6, Math.toDegrees(kotlin.math.acos(cosine.toDouble())), 0.3)
        }
        // Copper(II) oxide: the four O of a Cu are in one plane with it.
        val cuo = byId.getValue("cuo")
        ofKind(cuo, "Cu").forEach { cu ->
            val o = cuo.bonds.filter { it.a == cu || it.b == cu }.map { cuo.atoms[if (it.a == cu) it.b else it.a].position - cuo.atoms[cu].position }
            assertEquals(0f, o.reduce { a, b -> a + b }.length(), 0.01f)
        }
    }
}
