package com.example.elementspace.p7c3a91e4.domain.usecase

import com.example.elementspace.p7c3a91e4.data.repository.BundledElementRepository
import com.example.elementspace.p7c3a91e4.data.repository.BundledMoleculeRepository
import com.example.elementspace.p7c3a91e4.data.repository.Compounds
import com.example.elementspace.p7c3a91e4.data.repository.ElementReactions
import com.example.elementspace.p7c3a91e4.data.repository.InorganicMolecules
import com.example.elementspace.p7c3a91e4.domain.model.CompoundKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class CompoundsTest {
    private val symbols = BundledElementRepository().elements().map { it.symbol }.toSet()
    private val molecules = BundledMoleculeRepository().all().associateBy { it.id }

    @Test
    fun `every entry is keyed by two real elements and has both languages and a source`() {
        assertTrue("only ${Compounds.ALL.values.sumOf { it.size }} entries", Compounds.ALL.values.sumOf { it.size } >= 160)
        Compounds.ALL.forEach { (pair, list) ->
            assertEquals(pair.toString(), 2, pair.size)
            assertTrue(pair.toString(), symbols.containsAll(pair))
            list.forEach { c ->
                val what = "$pair ${c.formula ?: c.name.en}"
                listOf(c.name, c.note, c.source).forEach { assertTrue(what, it.zh.isNotBlank() && it.en.isNotBlank()) }
            }
        }
    }

    @Test
    fun `a compound's formula holds exactly its two elements and an alloy has no formula`() {
        Compounds.ALL.forEach { (pair, list) ->
            list.forEach { c ->
                if (c.kind == CompoundKind.ALLOY) assertNull("$pair ${c.name.en}", c.formula)
                else assertEquals("$pair ${c.formula}", pair, ChemicalFormula.count(c.formula!!).keys)
            }
            // As written on the row: the charge tells the nitrite ion NO2⁻ from NO2 (v1.80.0).
            assertEquals("duplicate in $pair", list.size, list.map { it.shown ?: it.formula ?: it.name.en }.toSet().size)
        }
    }

    @Test
    fun `a linked molecule exists and has the same formula`() {
        Compounds.ALL.values.flatten().forEach { c ->
            listOfNotNull(c.moleculeId, c.crystalId).forEach { id ->
                val m = molecules[id]
                assertNotNull("${c.formula} -> $id", m)
                // The same formula, or a whole multiple of it: the card says P2O5 and AlCl3, the molecules are P4O10 and Al2Cl6.
                val card = ChemicalFormula.count(c.formula!!)
                val model = ChemicalFormula.count(m!!.formula)
                val times = model.values.first() / card.getValue(model.keys.first())
                assertEquals(id, card.mapValues { it.value * times }, model)
                assertTrue(id, times == 1 || id in setOf("p4o10", "al2cl6"))
            }
            c.crystalId?.let { assertEquals(it, com.example.elementspace.p7c3a91e4.domain.model.Skeleton.CRYSTAL, molecules.getValue(it).skeleton) }
        }
    }

    @Test
    fun `every two-element molecule of the library can be reached from its pair`() {
        val linked = Compounds.ALL.values.flatten().flatMap { listOfNotNull(it.moleculeId, it.crystalId) }.toSet()
        val organic = com.example.elementspace.p7c3a91e4.data.repository.OrganicMolecules.ALL.map { it.id }.toSet()
        molecules.values.filter { it.symbols.size == 2 && it.id !in setOf("butane", "isobutane", "cyclohexane") && it.id !in organic }.forEach { m ->
            assertTrue("${m.id} is not linked from Compounds", m.id in linked)
        }
    }

    @Test
    fun `lookup works in either order and is empty for a pair with nothing`() {
        assertEquals(listOf("NaCl"), Compounds.between("Cl", "Na").map { it.formula })
        assertEquals(listOf("CO", "CO2", "CO3²⁻"), Compounds.between("C", "O").map { it.shown ?: it.formula })
        assertTrue(Compounds.between("He", "O").isEmpty())
        assertEquals(CompoundKind.ALLOY, Compounds.between("Zn", "Cu").single().kind)
    }

    // ---- three elements ----------------------------------------------------------------------------

    @Test
    fun `a three-element compound holds exactly three real elements, with both languages and a source`() {
        val all = Compounds.TERNARY.values.flatten()
        assertTrue("only ${all.size}", all.size >= 95)
        Compounds.TERNARY.forEach { (key, list) ->
            assertEquals(key.toString(), 3, key.size)
            assertTrue(key.toString(), symbols.containsAll(key))
            list.forEach { c ->
                assertEquals("$key ${c.formula}", key, ChemicalFormula.count(c.formula!!).keys)
                listOf(c.name, c.note, c.source).forEach { assertTrue(c.formula, it.zh.isNotBlank() && it.en.isNotBlank()) }
                // A formula written another way still has the same atoms (an ion's charge, v1.81.0, is not an atom).
                c.shown?.takeIf { "·" !in it && "=" !in it && ")n" !in it }?.let { assertEquals(c.formula, ChemicalFormula.count(c.formula), ChemicalFormula.count(it.trimEnd('²', '³', '⁴', '⁺', '⁻').removePrefix("[").removeSuffix("]"))) }
                c.moleculeId?.let { assertEquals(it, ChemicalFormula.count(c.formula), ChemicalFormula.count(molecules.getValue(it).formula)) }
            }
        }
        // [Fe(CN)6]³⁻ and [Fe(CN)6]⁴⁻ (v1.82.0) have the same atoms: what is written tells them apart.
        assertEquals(all.size, all.map { it.shown ?: it.formula }.toSet().size)
    }

    @Test
    fun `a pair offers its third elements with their compounds`() {
        val hs = Compounds.withThird("H", "S").toMap()
        assertEquals(listOf("H2SO4", "H2SO3"), hs.getValue("O").map { it.formula })
        val naCl = Compounds.withThird("Cl", "Na").toMap()
        assertEquals(listOf("NaClO"), naCl.getValue("O").map { it.formula })
        assertTrue(Compounds.withThird("C", "H").toMap().getValue("O").size >= 10)
        assertTrue(Compounds.withThird("He", "Ne").isEmpty())
        // Order does not matter and the third is never one of the pair.
        assertEquals(Compounds.withThird("O", "H").map { it.first }.toSet(), Compounds.withThird("H", "O").map { it.first }.toSet())
        assertTrue(Compounds.withThird("H", "O").none { it.first == "H" || it.first == "O" })
    }

    @Test
    fun `a four-element compound holds exactly four real elements and is reached from any two of them`() {
        val all = Compounds.QUATERNARY.values.flatten()
        assertTrue("only ${all.size}", all.size >= 11)
        Compounds.QUATERNARY.forEach { (key, list) ->
            assertEquals(key.toString(), 4, key.size)
            assertTrue(key.toString(), symbols.containsAll(key))
            list.forEach { c ->
                assertEquals("$key ${c.formula}", key, ChemicalFormula.count(c.formula!!).keys)
                listOf(c.name, c.note, c.source).forEach { assertTrue(c.formula, it.zh.isNotBlank() && it.en.isNotBlank()) }
            }
            // The card's path: two elements, then a third it offers (so the three must have a compound), then the fourth.
            key.forEach { a ->
                (key - a).forEach { b ->
                    val thirds = Compounds.withThird(a, b).map { it.first }.filter { it in key }
                    assertTrue("$key from $a + $b", thirds.any { c -> Compounds.withFourth(a, b, c).any { (d, found) -> d in key && found == list } })
                }
            }
        }
        assertEquals(all.size, all.map { it.shown ?: it.formula }.toSet().size)
        // Batch 2: eighteen in all; soap and sodium acetate sit beside baking soda, tooth enamel beside calcium dihydrogen phosphate.
        assertTrue("only ${all.size}", all.size >= 18)
        assertEquals(listOf("NaHCO3", "Na2CO3·10H2O", "CH3COONa", "C17H35COONa"), Compounds.withFourth("Na", "O", "H").toMap().getValue("C").map { it.shown ?: it.formula })
        // Batch 3 (v1.116.0): glycine, with its model.
        assertTrue("only ${all.size}", all.size >= 19)
        assertEquals("glycine", Compounds.QUATERNARY.getValue(setOf("C", "H", "N", "O")).single { it.formula == "C2H5NO2" }.moleculeId)
        assertEquals(listOf("Ca(H2PO4)2", "Ca5(PO4)3OH"), Compounds.withFourth("Ca", "O", "H").toMap().getValue("P").map { it.shown ?: it.formula })
        assertEquals(listOf("Na[Al(OH)4]"), Compounds.withFourth("Al", "O", "H").toMap().getValue("Na").map { it.shown ?: it.formula })
        assertEquals(setOf("Cl", "C"), Compounds.withFourth("N", "H", "O").map { it.first }.toSet())
        assertEquals(listOf("NaHSO4", "NaHSO3", "Na2SO4·10H2O"), Compounds.withFourth("H", "Na", "O").toMap().getValue("S").map { it.shown ?: it.formula })
        assertTrue(Compounds.withFourth("H", "H", "O").isEmpty())
        assertTrue(Compounds.withFourth("He", "Ne", "Ar").isEmpty())
        // Not in all(): that list promises a 3D model (or a pending entry) for every compound.
        assertTrue(Compounds.all().none { it in all })
    }

    // ---- the small inorganic molecules -----------------------------------------------------------

    @Test
    fun `inorganic molecules have unique ids, both languages and atoms that match the formula`() {
        val school = BundledMoleculeRepository.LIBRARY.map { it.id }.toSet()
        assertEquals(InorganicMolecules.ALL.size, InorganicMolecules.ALL.map { it.id }.toSet().size)
        InorganicMolecules.ALL.forEach { m ->
            assertTrue(m.id, m.id !in school)
            listOf(m.name, m.geometry, m.property, m.source).forEach { assertTrue(m.id, it.zh.isNotBlank() && it.en.isNotBlank()) }
            assertEquals(m.id, ChemicalFormula.count(m.formula), m.atoms.groupingBy { it.symbol }.eachCount())
        }
    }

    @Test
    fun `bond lengths and the labelled angle are the measured ones`() {
        InorganicMolecules.ALL.forEach { m ->
            val reference = InorganicMolecules.REFERENCE.getValue(m.id)
            m.bonds.forEach { b ->
                val key = listOf(m.atoms[b.a].symbol, m.atoms[b.b].symbol).sorted().joinToString("-")
                val expected = reference.lengths[key] ?: error("${m.id}: no reference length for $key")
                assertEquals("${m.id} $key", expected, m.atoms[b.a].position.distanceTo(m.atoms[b.b].position), 0.07f)
            }
            if (reference.angle == null) assertTrue(m.id, m.angles.isEmpty())
            else assertEquals(m.id, reference.angle, m.angles.first().degrees, 0.3f)
            // What the label says is what the arc spans.
            m.angles.forEach { a ->
                val shown = if (a.label == "109°28′") 109.47f else a.label.removeSuffix("°").toFloat()
                assertEquals("${m.id} ${a.label}", shown, a.degrees, 0.3f)
            }
        }
    }

    @Test
    fun `atoms that are not bonded keep apart and shapes are what the card says`() {
        InorganicMolecules.ALL.forEach { m ->
            val bonded = m.bonds.map { setOf(it.a, it.b) }.toSet()
            for (i in m.atoms.indices) for (j in i + 1 until m.atoms.size) {
                if (setOf(i, j) in bonded) continue
                assertTrue("${m.id} $i-$j", m.atoms[i].position.distanceTo(m.atoms[j].position) > 1.5f)
            }
        }
        val byId = InorganicMolecules.ALL.associateBy { it.id }
        // Flat: BF3, SO3, XeF4, ClF3. Linear: CS2, BeCl2, XeF2, N2O.
        listOf("bf3", "so3", "xef4", "clf3").forEach { id -> byId.getValue(id).atoms.forEach { assertEquals(id, 0f, it.position.z, 0.01f) } }
        listOf("cs2", "becl2", "xef2", "n2o").forEach { id -> byId.getValue(id).atoms.forEach { assertEquals(id, 0f, abs(it.position.y) + abs(it.position.z), 0.01f) } }
        // Ammonia is a pyramid, not flat; hydrogen peroxide is twisted.
        assertTrue(byId.getValue("nh3").atoms.map { it.position.y }.let { ys -> ys.max() - ys.min() > 0.3f })
        assertTrue(byId.getValue("h2o2").atoms.any { abs(it.position.z) > 0.3f })
    }

    @Test
    fun `the interhalogens and sulfur dichloride of v1_93_0 are listed with their models and their reactions`() {
        val library = BundledMoleculeRepository().all().map { it.id }.toSet()
        listOf(Triple("Br", "F", "BrF3"), Triple("Br", "Cl", "BrCl"), Triple("I", "Br", "IBr"), Triple("S", "Cl", "SCl2")).forEach { (a, b, formula) ->
            val compound = Compounds.between(a, b).single { it.formula == formula }
            assertTrue(formula, compound.moleculeId in library)
            assertTrue(formula, compound.source.en.startsWith("OpenStax, Chemistry 2e, §18.11 "))
            // The two simple substances react, and the reaction makes this compound.
            assertTrue(formula, ElementReactions.ALL.any { r -> r.products.any { it.formula == formula } && r.source.en.startsWith("OpenStax, Chemistry 2e, §18.11 ") })
        }
    }

    @Test
    fun `the four halides of v1_96_0 are listed with their models and their reactions`() {
        val library = BundledMoleculeRepository().all().map { it.id }.toSet()
        listOf(Triple("B", "Br", "BBr3"), Triple("Si", "Br", "SiBr4"), Triple("Si", "I", "SiI4"), Triple("As", "Br", "AsBr3")).forEach { (a, b, formula) ->
            val compound = Compounds.between(a, b).single { it.formula == formula }
            assertTrue(formula, compound.moleculeId in library)
            assertTrue(formula, compound.source.en.startsWith("OpenStax, Chemistry 2e, §18."))
            assertTrue(formula, ElementReactions.ALL.any { r -> r.products.any { it.formula == formula } && r.source.en.startsWith("OpenStax, Chemistry 2e, §18.") })
        }
    }
}
