package com.example.elementspace.p7c3a91e4.domain.usecase

import com.example.elementspace.p7c3a91e4.data.repository.BundledElementRepository
import com.example.elementspace.p7c3a91e4.data.repository.BundledMoleculeRepository
import com.example.elementspace.p7c3a91e4.data.repository.Complexes
import com.example.elementspace.p7c3a91e4.data.repository.Compounds
import com.example.elementspace.p7c3a91e4.domain.model.CompoundKind
import com.example.elementspace.p7c3a91e4.domain.model.CrystalField
import com.example.elementspace.p7c3a91e4.domain.model.FieldShape
import com.example.elementspace.p7c3a91e4.domain.model.Molecule
import com.example.elementspace.p7c3a91e4.domain.model.Skeleton
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

/** Coordination complexes (v1.26.0): the counts, shapes and distances the cards state. */
class ComplexesTest {
    private val byId = Complexes.ALL.associateBy { it.id }
    // The atom in the middle: a metal, or silicon in [SiF6]²⁻.
    private val metals = setOf("Cu", "Ag", "Fe", "Co", "Pt", "Ni", "Zn", "Cr", "Al", "Au", "Si")

    private fun metal(m: Molecule) = m.atoms.indexOfFirst { it.symbol in metals }

    private fun donors(m: Molecule): List<Int> {
        val centre = metal(m)
        return m.bonds.filter { it.a == centre || it.b == centre }.map { if (it.a == centre) it.b else it.a }
    }

    @Test
    fun `twenty-seven complexes, in the library, with both languages, a source and atoms that match the formula`() {
        val library = BundledMoleculeRepository().all().map { it.id }
        val elements = BundledElementRepository().elements().map { it.symbol }.toSet()
        assertEquals(27, Complexes.ALL.size)
        assertEquals(27, Complexes.ALL.map { it.id }.toSet().size)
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
        val expected = mapOf("cu_nh3_4" to 4, "ag_nh3_2" to 2, "fe_cn_6" to 6, "co_nh3_6" to 6, "cisplatin" to 4, "transplatin" to 4, "ni_co_4" to 4, "fe_co_5" to 5, "ferrocene" to 10, "cu_h2o_6" to 6) +
            mapOf("co_h2o_6" to 6, "co_cl_4" to 4, "fe_h2o_6_3" to 6, "fe_h2o_6_2" to 6, "cr_h2o_6" to 6, "al_h2o_6" to 6, "cu_cl_4" to 4, "zn_nh3_4" to 4, "ni_nh3_6" to 6) +
            mapOf("ni_cn_4" to 4, "pt_cl_4" to 4, "al_f_6" to 6, "si_f_6" to 6, "au_cn_2" to 2, "ag_cn_2" to 2, "fe_cn_6_3" to 6, "fe_ox_3" to 6)
        assertEquals(Complexes.ALL.map { it.id }.toSet(), expected.keys)
        expected.forEach { (id, count) ->
            val m = byId.getValue(id)
            assertEquals(id, count, donors(m).size)
            // The marked atoms are the metal and what is bonded to it.
            assertEquals(id, (donors(m) + metal(m)).toSet(), m.atoms.indices.filter { m.atoms[it].group }.toSet())
        }
        // Flat squares: the metal and its four donors in one plane.
        listOf("cu_nh3_4", "cisplatin", "transplatin", "ni_cn_4", "pt_cl_4").forEach { id ->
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

    // ---- v1.82.0 ----------------------------------------------------------------------------------

    private fun angle(m: Molecule, a: Int, b: Int) = MoleculeBuilder().apply { m.atoms.forEach { atom(it.symbol, it.position) } }.degrees(metal(m), a, b)

    /** Every angle donor–centre–donor, smallest first. */
    private fun angles(m: Molecule): List<Float> {
        val d = donors(m)
        return d.indices.flatMap { i -> (i + 1 until d.size).map { j -> angle(m, d[i], d[j]) } }.sorted()
    }

    @Test
    fun `the new complexes have the shapes their cards say`() {
        // Regular octahedra: twelve angles of 90° and three of 180°.
        listOf("co_h2o_6", "fe_h2o_6_3", "fe_h2o_6_2", "cr_h2o_6", "al_h2o_6", "ni_nh3_6", "al_f_6", "si_f_6", "fe_cn_6_3").forEach { id ->
            val a = angles(byId.getValue(id))
            assertEquals(id, 12, a.count { abs(it - 90f) < 0.1f })
            assertEquals(id, 3, a.count { abs(it - 180f) < 0.1f })
        }
        // Regular tetrahedra.
        listOf("co_cl_4", "zn_nh3_4").forEach { id -> angles(byId.getValue(id)).forEach { assertEquals(id, 109.47f, it, 0.1f) } }
        // Flat squares: four of 90° and two of 180°.
        listOf("ni_cn_4", "pt_cl_4").forEach { id ->
            val a = angles(byId.getValue(id))
            assertEquals(id, 4, a.count { abs(it - 90f) < 0.1f })
            assertEquals(id, 2, a.count { abs(it - 180f) < 0.1f })
        }
        // Straight lines, and M–C≡N straight too.
        listOf("au_cn_2", "ag_cn_2").forEach { id ->
            val m = byId.getValue(id)
            assertEquals(id, 180f, angles(m).single(), 0.1f)
            m.atoms.forEach { assertEquals(id, 0f, abs(it.position.y) + abs(it.position.z), 0.01f) }
        }
        // [CuCl4]²⁻ is a flattened tetrahedron: two angles opened to 129°, four closed to about 100.7° (Cs2CuCl4: 127°, 131°; 100-102°).
        angles(byId.getValue("cu_cl_4")).let { a ->
            a.take(4).forEach { assertEquals(100.7f, it, 0.2f) }
            a.drop(4).forEach { assertEquals(129f, it, 0.1f) }
        }
    }

    @Test
    fun `ferrioxalate - three flat five-membered rings, an 80 degree bite and the measured angles`() {
        val m = byId.getValue("fe_ox_3")
        val fe = metal(m)
        val a = angles(m)
        // Three bites of 80°, three opposite pairs at 163.7° (measured 163-165°), nothing at 90° or 180°.
        assertEquals(3, a.count { abs(it - 80f) < 0.2f })
        assertEquals(3, a.count { abs(it - 163.7f) < 0.3f })
        assertTrue(a.none { abs(it - 180f) < 5f })
        fun bondedTo(i: Int) = m.bonds.filter { it.a == i || it.b == i }.map { if (it.a == i) it.b else it.a }
        val builder = MoleculeBuilder().apply { m.atoms.forEach { atom(it.symbol, it.position) } }
        val carbons = m.atoms.indices.filter { m.atoms[it].symbol == "C" }
        assertEquals(6, carbons.size)
        carbons.forEach { c ->
            val n = bondedTo(c)
            // Each carbon: the other carbon, the oxygen on the iron and a free, doubly bonded oxygen.
            assertEquals(listOf("C", "O", "O"), n.map { m.atoms[it].symbol }.sorted())
            val inner = n.single { it in donors(m) }
            val free = n.single { m.atoms[it].symbol == "O" && it != inner }
            assertEquals(2, m.bonds.single { setOf(it.a, it.b) == setOf(c, free) }.order)
            assertEquals(1.29f, m.atoms[c].position.distanceTo(m.atoms[inner].position), 0.005f)
            assertEquals(1.22f, m.atoms[c].position.distanceTo(m.atoms[free].position), 0.005f)
            assertEquals(125.5f, builder.degrees(c, inner, free), 0.2f)
            // Fe–O–C as measured (114-117°), and the three angles at the carbon add up to 360°: the ring is flat.
            assertTrue(builder.degrees(inner, fe, c) in 114f..117f)
            val other = n.single { m.atoms[it].symbol == "C" }
            assertEquals(360f, builder.degrees(c, inner, free) + builder.degrees(c, inner, other) + builder.degrees(c, free, other), 0.2f)
        }
        assertEquals(3, m.bonds.count { m.atoms[it.a].symbol == "C" && m.atoms[it.b].symbol == "C" })
    }

    @Test
    fun `the lengths compared on the cards are the ones drawn`() {
        fun toMetal(id: String) = byId.getValue(id).let { m -> donors(m).map { m.atoms[it].position.distanceTo(m.atoms[metal(m)].position) }.average().toFloat() }
        // Iron(III) pulls water in closer than iron(II); the cyanides hardly notice the charge.
        assertEquals(0.14f, toMetal("fe_h2o_6_2") - toMetal("fe_h2o_6_3"), 0.005f)
        assertEquals(0.01f, toMetal("fe_cn_6_3") - toMetal("fe_cn_6"), 0.005f)
        assertEquals(0.17f, toMetal("ni_nh3_6") - toMetal("co_nh3_6"), 0.005f)
        // Gold is a period below silver and still binds carbon more closely.
        assertTrue(toMetal("au_cn_2") < toMetal("ag_cn_2"))
        // The isoelectronic octahedra AlF6 3-, SiF6 2-, PF6 -, SF6 get tighter along the row; the card quotes these four numbers.
        val molecules = BundledMoleculeRepository().all().associateBy { it.id }
        fun first(id: String) = molecules.getValue(id).let { m -> m.bonds.first().let { m.atoms[it.a].position.distanceTo(m.atoms[it.b].position) } }
        assertEquals(listOf(1.81f, 1.685f, 1.59f, 1.56f), listOf("al_f_6", "si_f_6", "hexafluorophosphate", "sf6").map { first(it) }.map { Math.round(it * 1000f) / 1000f }.let { listOf(it[0], it[1], it[2], Math.round(it[3] * 100f) / 100f) })
    }

    @Test
    fun `compare cards point at a complex with a note, and sources name two dated papers without Chinese in English`() {
        Complexes.ALL.forEach { m ->
            m.compareWith?.let { other -> assertTrue("${m.id} -> $other", byId.getValue(other).compareNote != null && m.compareNote != null) }
            assertTrue(m.id, Regex("[\\u4e00-\\u9fff，。；：（）、]").find(m.source.en) == null)
        }
        val new = Complexes.ALL.drop(10)
        assertEquals(17, new.size)
        new.forEach { m ->
            assertTrue(m.id, Regex("\\((19|20)\\d\\d\\)|\\b(19|20)\\d\\d, \\d").findAll(m.source.en).count() >= 2)
            assertTrue(m.id, "doi:" in m.source.en)
        }
    }

    @Test
    fun `complex ions of two and three elements are listed in collide, after the compounds`() {
        val listed = Complexes.ALL.filter { Complexes.REFERENCE.getValue(it.id).line != null }
        assertEquals(22, listed.size)
        // The neutral complexes of three elements are compounds with rows of their own; the platins have four elements.
        assertEquals(setOf("ni_co_4", "fe_co_5", "ferrocene", "cisplatin", "transplatin"), (Complexes.ALL - listed.toSet()).map { it.id }.toSet())
        listed.forEach { m ->
            assertTrue(m.id, m.condensed.last() in "⁺⁻")
            val rows = if (m.symbols.size == 2) Compounds.between(m.symbols.first(), m.symbols.last()) else Compounds.TERNARY.getValue(m.symbols)
            val row = rows.single { it.moleculeId == m.id }
            assertEquals(m.id, CompoundKind.COMPLEX, row.kind)
            assertEquals(m.id, m.condensed, row.shown)
            assertTrue(m.id, row.note.zh.isNotBlank() && row.note.en.isNotBlank() && row.source.zh.isNotBlank() && row.source.en.isNotBlank())
            // Compounds first, then complex ions, then polyatomic ions.
            val kinds = rows.map { it.kind }
            assertTrue(m.id, kinds.dropWhile { it != CompoundKind.COMPLEX && it != CompoundKind.ION }.all { it == CompoundKind.COMPLEX || it == CompoundKind.ION })
            assertTrue(m.id, kinds.dropWhile { it != CompoundKind.ION }.all { it == CompoundKind.ION })
        }
        assertEquals(listOf("[Fe(CN)6]⁴⁻", "[Fe(CN)6]³⁻"), Compounds.TERNARY.getValue(setOf("Fe", "C", "N")).filter { it.kind == CompoundKind.COMPLEX }.map { it.shown })
        assertEquals(5, Compounds.ALL.values.flatten().count { it.kind == CompoundKind.COMPLEX })
    }

    @Test
    fun `linked reactions exist and their equations hold the metal of the complex`() {
        val reactions = com.example.elementspace.p7c3a91e4.data.repository.BundledReactionRepository()
        assertEquals(18, Complexes.ALL.count { it.reactionIds.isNotEmpty() })
        Complexes.ALL.forEach { m ->
            assertEquals(m.id, m.reactionIds.size, m.reactionIds.toSet().size)
            m.reactionIds.forEach { id ->
                val reaction = reactions.reaction(id)
                assertTrue("${m.id} -> $id", reaction != null)
                val inEquation = (reaction!!.reactants + reaction.products).flatMap { ChemicalFormula.count(it.formula).keys }.toSet()
                assertTrue("${m.id} -> $id", m.atoms[metal(m)].symbol in inEquation)
            }
        }
        // The reactions written for a complex show its formula in the equation.
        mapOf("cu_14" to "[Cu(NH3)4]SO4", "ag_10" to "[Ag(NH3)2]Cl", "fe_18" to "K3[Fe(CN)6]", "au_4" to "Na[Au(CN)2]", "pt_4" to "K2[PtCl4]", "fe_20" to "K3[Fe(C2O4)3]").forEach { (id, formula) ->
            val r = reactions.reaction(id)!!
            assertTrue(id, (r.reactants + r.products).any { it.formula == formula })
        }
    }

    /** Crystal field splitting (v1.105.0): what the cards say about spin and unpaired electrons is what the filling gives. */
    @Test
    fun `the crystal field cards give the textbook's unpaired electrons for each shape`() {
        assertEquals(mapOf("fe_cn_6" to 0, "fe_h2o_6_2" to 4, "fe_cn_6_3" to 1, "fe_h2o_6_3" to 5, "cr_h2o_6" to 3, "co_cl_4" to 3, "pt_cl_4" to null), Complexes.FIELDS.mapValues { SplitLevels.unpaired(it.value) })
        Complexes.FIELDS.forEach { (id, field) ->
            val m = byId.getValue(id)
            assertEquals(id, if (field.shape == FieldShape.OCTAHEDRAL) 6 else 4, donors(m).size)
            assertTrue(id, field.note.zh.isNotBlank() && field.note.en.isNotBlank() && field.source.zh.isNotBlank() && field.source.en.isNotBlank())
            // High or low spin is stated exactly when the number of d electrons leaves a choice (octahedral); a tetrahedral
            // complex is always high spin; nothing is said for square planar (v1.112.0).
            when (field.shape) {
                FieldShape.OCTAHEDRAL -> assertEquals(id, OctahedralField.hasChoice(field.dElectrons), field.lowSpin != null)
                FieldShape.TETRAHEDRAL -> assertEquals(id, false, field.lowSpin)
                FieldShape.SQUARE_PLANAR -> assertEquals(id, null, field.lowSpin)
            }
            // Every electron is drawn once; the levels go t2 over e for a tetrahedron.
            SplitLevels.levels(field).let { levels ->
                assertEquals(id, 5, levels.sumOf { it.boxes })
                levels.forEach { l -> l.electrons?.let { assertEquals(id, l.boxes, it.size) } }
                if (field.shape != FieldShape.SQUARE_PLANAR) assertEquals(id, field.dElectrons, levels.sumOf { it.electrons!!.sum() })
            }
            // v1.109.0: the ligand is one of the series; a low-spin complex has a ligand stronger than water.
            assertTrue(id, field.ligand in CrystalField.SPECTROCHEMICAL)
            if (field.lowSpin == true) assertTrue(id, CrystalField.SPECTROCHEMICAL.indexOf(field.ligand) > CrystalField.SPECTROCHEMICAL.indexOf("H₂O"))
            field.colour?.let { assertTrue(id, it.zh.isNotBlank() && it.en.isNotBlank()) }
        }
        // Only the two iron(II) complexes whose colour §19.3 states carry a colour line.
        assertEquals(setOf("fe_cn_6", "fe_h2o_6_2"), Complexes.FIELDS.filterValues { it.colour != null }.keys)
        assertEquals(listOf("I⁻", "Br⁻", "Cl⁻", "F⁻", "H₂O", "NH₃", "en", "NO₂⁻", "CN⁻"), CrystalField.SPECTROCHEMICAL)
        // v1.112.0: the shape on the field is the shape of the complex, and the tetrahedron is e⁴ t2³ for Co²⁺ (d⁷).
        assertEquals(FieldShape.TETRAHEDRAL, Complexes.FIELDS.getValue("co_cl_4").shape)
        assertEquals(FieldShape.SQUARE_PLANAR, Complexes.FIELDS.getValue("pt_cl_4").shape)
        assertEquals(listOf(listOf(1, 1, 1), listOf(2, 2)), SplitLevels.levels(Complexes.FIELDS.getValue("co_cl_4")).map { it.electrons })
        assertEquals(listOf("x²−y²", "xy", "z²", "xz, yz"), SplitLevels.levels(Complexes.FIELDS.getValue("pt_cl_4")).map { it.sub })
        // Iron(II) has six d electrons and iron(III) five: the charge written on the card says which it is.
        assertTrue(byId.getValue("fe_cn_6").condensed.endsWith("⁴⁻") && byId.getValue("fe_cn_6_3").condensed.endsWith("³⁻"))
        assertTrue(byId.getValue("fe_h2o_6_2").condensed.endsWith("²⁺") && byId.getValue("fe_h2o_6_3").condensed.endsWith("³⁺") && byId.getValue("cr_h2o_6").condensed.endsWith("³⁺"))
    }
}
