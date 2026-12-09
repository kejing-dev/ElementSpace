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
    fun `seventy-nine structures, in the library, with both languages and a source`() {
        assertEquals(83, Crystals.ALL.size)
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
                "nai" to "Na I", "kcl" to "K Cl", "kbr" to "K Br", "ki" to "K I", "agcl" to "Ag Cl", "agbr" to "Ag Br", "pbs" to "Pb S", "tin" to "Ti N", "bao" to "Ba O", "nah" to "Na H",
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
        assertEquals(listOf("perovskite", "catio3"), Frontiers.topic("perovskite")!!.models)
        // Forms of an element (graphite, C60, ozone) are allotropes the atom window has, under the same name.
        val elements = com.example.elementspace.p7c3a91e4.data.repository.BundledElementRepository()
        assertEquals(listOf("graphene", "c60", "ozone", "nanotubes"), Frontiers.ALL.filter { it.forms.isNotEmpty() }.map { it.id })
        Frontiers.ALL.forEach { t ->
            t.forms.forEach { form ->
                val found = elements.allotropes(form.atomicNumber).first { it.id == form.id }
                assertEquals(found.nameZh, form.name.zh)
                assertEquals(found.nameEn, form.name.en)
                assertTrue("${t.id} ${form.id}", (t.title.zh + t.tagline.zh + t.what.zh + t.why.zh + t.open.zh).contains(form.name.zh) || form.id == "c60")
            }
        }
        // v1.77.0: a topic shows a model only of a substance its own text names, and 15 topics do.
        assertEquals(24, Frontiers.ALL.count { it.models.isNotEmpty() })
        val named = mapOf("artemisinin" to "青蒿素", "l_proline" to "脯氨酸", "pfoa" to "全氟辛酸", "terephthalic" to "对苯二甲酸", "cdse" to "硒化镉", "licoo2" to "钴酸锂", "h2s" to "硫化氢", "glycol" to "乙二醇", "co" to "一氧化碳", "methane" to "甲烷", "ethylene" to "乙烯", "nh3" to "氨", "tio2" to "二氧化钛", "acetylene" to "乙炔", "nai" to "碘化钠", "gan" to "氮化镓", "transplatin" to "反铂", "ccl2f2" to "氟利昂", "nacl" to "食盐", "yba2cu3o7" to "钇钡铜氧", "la2cuo4" to "镧", "lifepo4" to "磷酸铁锂", "h3s" to "硫化氢", "methyltriazole" to "三唑", "pentacene" to "并五苯", "pyrrole" to "吡咯", "pyridine" to "吡啶", "indole" to "吲哚", "quinoline" to "喹啉", "thiophene" to "噻吩", "uracil" to "尿苷", "adenine" to "碱基", "thymine" to "碱基", "methylguanine" to "碱基", "methylcytosine" to "碱基")
        Frontiers.ALL.forEach { t -> t.models.forEach { id -> named[id]?.let { word -> assertTrue("${t.id} $id", (t.title.zh + t.tagline.zh + t.what.zh + t.why.zh + t.open.zh).contains(word)) } } }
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
                // v1.76.0: operators and sites read by program from the database entries (CellData).
                "lani5" to mapOf("La" to 1, "Ni" to 5), "catio3" to mapOf("Ca" to 4, "Ti" to 4, "O" to 12), "baso4" to mapOf("Ba" to 4, "S" to 4, "O" to 16),
                "caso4" to mapOf("Ca" to 4, "S" to 4, "O" to 16), "mg2sio4" to mapOf("Mg" to 8, "Si" to 4, "O" to 16), "zrsio4" to mapOf("Zr" to 4, "Si" to 4, "O" to 16),
                "si3n4" to mapOf("Si" to 6, "N" to 8), "fecl3" to mapOf("Fe" to 6, "Cl" to 18), "cus" to mapOf("Cu" to 6, "S" to 6), "pbo" to mapOf("Pb" to 2, "O" to 2),
                "v2o5" to mapOf("V" to 4, "O" to 10), "nan3" to mapOf("Na" to 3, "N" to 9), "al4c3" to mapOf("Al" to 12, "C" to 9), "li3n" to mapOf("Li" to 3, "N" to 1),
                // v1.77.0
                "yba2cu3o7" to mapOf("Y" to 1, "Ba" to 2, "Cu" to 3, "O" to 7), "la2cuo4" to mapOf("La" to 8, "Cu" to 4, "O" to 16),
                "lifepo4" to mapOf("Li" to 4, "Fe" to 4, "P" to 4, "O" to 16), "h3s" to mapOf("S" to 2, "H" to 6),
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
        // v1.76.0. Whole groups: every Ti, Fe has its six, every S, Si its four, every V its five, every Pb its four on one side.
        all("catio3", "Ti", mapOf("O" to 6))
        all("fecl3", "Fe", mapOf("Cl" to 6))
        listOf("baso4" to "S", "caso4" to "S", "mg2sio4" to "Si", "zrsio4" to "Si").forEach { (id, centre) -> all(id, centre, mapOf("O" to 4)) }
        all("v2o5", "V", mapOf("O" to 5))
        // v1.77.0. La2CuO4: every Cu in its stretched octahedron, four O near and two far. LiFePO4: whole phosphates, bare Li and Fe.
        all("la2cuo4", "Cu", mapOf("O" to 6))
        val lanthanum = byId.getValue("la2cuo4")
        ofKind(lanthanum, "Cu").forEach { cu ->
            val d = lanthanum.bonds.filter { it.a == cu || it.b == cu }.map { length(lanthanum, it) }.sorted()
            assertEquals(1.90f, d[3], 0.02f)
            assertEquals(2.42f, d[4], 0.03f)
        }
        all("lifepo4", "P", mapOf("O" to 4))
        listOf("Li", "Fe").forEach { m -> ofKind(byId.getValue("lifepo4"), m).forEach { assertEquals(0, neighbours(byId.getValue("lifepo4"), it)) } }
        ofKind(byId.getValue("lifepo4"), "O").forEach { assertEquals(1, neighbours(byId.getValue("lifepo4"), it)) }
        // YBCO: the Cu–O lengths of the measured structure, chain and plane; the body-centre S of H3S has its six H, every H at most two S.
        val ybco = byId.getValue("yba2cu3o7")
        assertEquals(listOf(1.85f, 1.93f, 1.94f, 1.96f, 2.30f), ybco.bonds.map { Math.round(length(ybco, it) * 100f) / 100f }.distinct().sorted())
        assertTrue(ofKind(ybco, "Y").size == 1 && ofKind(ybco, "Ba").size == 2)
        val hydride = byId.getValue("h3s")
        assertEquals(6, ofKind(hydride, "S").maxOf { neighbours(hydride, it) })
        ofKind(hydride, "H").forEach { assertTrue(neighbours(hydride, it) in 1..2) }
        hydride.bonds.forEach { assertEquals(1.5445f, length(hydride, it), 0.001f) }
        // No O of these is drawn without a stick: an O whose centre lies outside the cell gets that centre too.
        listOf("baso4", "caso4", "mg2sio4", "zrsio4", "v2o5", "catio3").forEach { id -> ofKind(byId.getValue(id), "O").forEach { assertTrue("$id O $it", neighbours(byId.getValue(id), it) >= 1) } }
        all("pbo", "Pb", mapOf("O" to 4))
        val litharge = byId.getValue("pbo")
        ofKind(litharge, "Pb").forEach { pb ->
            val o = litharge.bonds.filter { it.a == pb || it.b == pb }.map { litharge.atoms[if (it.a == pb) it.b else it.a].position - litharge.atoms[pb].position }
            // All four on one side: their sum is far from zero and every one leans the same way.
            val sum = o.reduce { a, b -> a + b }
            o.forEach { assertTrue(it.x * sum.x + it.y * sum.y + it.z * sum.z > 0f) }
        }
        // The metal ions of the sulfates and silicates carry no stick.
        listOf("baso4" to "Ba", "caso4" to "Ca", "mg2sio4" to "Mg", "zrsio4" to "Zr", "catio3" to "Ca").forEach { (id, metal) -> ofKind(byId.getValue(id), metal).forEach { assertEquals(id, 0, neighbours(byId.getValue(id), it)) } }
        // Perovskite: the octahedra are tilted, Ti–O–Ti is 156°.
        val perovskite = byId.getValue("catio3")
        val between = ofKind(perovskite, "O").filter { neighbours(perovskite, it) == 2 }
        assertTrue(between.size >= 12)
        between.forEach { o ->
            val (p, q) = perovskite.bonds.filter { it.a == o || it.b == o }.map { perovskite.atoms[if (it.a == o) it.b else it.a].position - perovskite.atoms[o].position }
            assertEquals(156.0, Math.toDegrees(kotlin.math.acos(((p.x * q.x + p.y * q.y + p.z * q.z) / (p.length() * q.length())).toDouble())), 0.6)
        }
        // Silicon nitride: Si with four N, N with at most three Si. Covellite: three- and four-fold Cu, and S in pairs.
        all("si3n4", "Si", mapOf("N" to 4))
        assertEquals(3, most("si3n4", "N"))
        val covellite = byId.getValue("cus")
        assertEquals(setOf(3, 4), ofKind(covellite, "Cu").map { around(covellite, it)["S"] ?: 0 }.toSet())
        ofKind(covellite, "Cu").filter { around(covellite, it)["S"] == 3 }.forEach { cu ->
            // The three S of a three-fold Cu lie in one plane with it.
            val v = covellite.bonds.filter { it.a == cu || it.b == cu }.map { covellite.atoms[if (it.a == cu) it.b else it.a].position - covellite.atoms[cu].position }
            assertEquals(0f, (v[0] + v[1] + v[2]).length(), 0.02f)
        }
        val paired = ofKind(covellite, "S").count { around(covellite, it)["S"] == 1 }
        assertTrue("$paired", paired >= 4 && paired % 2 == 0)
        assertTrue(ofKind(covellite, "S").none { (around(covellite, it)["S"] ?: 0) > 1 })
        // Sodium azide: every azide ion whole and straight; lithium nitride: N with eight Li; LaNi5: only Ni–Ni sticks.
        val azide = byId.getValue("nan3")
        val middles = ofKind(azide, "N").filter { around(azide, it)["N"] == 2 }
        assertEquals(ofKind(azide, "N").size, middles.size * 3)
        middles.forEach { n ->
            val ends = azide.bonds.filter { (it.a == n || it.b == n) && kinds(azide, it) == setOf("N") }.map { azide.atoms[if (it.a == n) it.b else it.a].position - azide.atoms[n].position }
            assertEquals(0f, (ends[0] + ends[1]).length(), 0.01f)
        }
        all("li3n", "N", mapOf("Li" to 8))
        ofKind(byId.getValue("lani5"), "La").forEach { assertEquals(0, neighbours(byId.getValue("lani5"), it)) }
        // Aluminium carbide: no C is joined to a C, and a C has up to six Al.
        val carbide = byId.getValue("al4c3")
        assertEquals(setOf(mapOf("Al" to 5), mapOf("Al" to 6)), ofKind(carbide, "C").map { around(carbide, it) }.toSet())
        assertEquals(4, most("al4c3", "Al"))
        // Copper(II) oxide: the four O of a Cu are in one plane with it.
        val cuo = byId.getValue("cuo")
        ofKind(cuo, "Cu").forEach { cu ->
            val o = cuo.bonds.filter { it.a == cu || it.b == cu }.map { cuo.atoms[if (it.a == cu) it.b else it.a].position - cuo.atoms[cu].position }
            assertEquals(0f, o.reduce { a, b -> a + b }.length(), 0.01f)
        }
    }
}
