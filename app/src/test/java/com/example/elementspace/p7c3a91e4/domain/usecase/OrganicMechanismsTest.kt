package com.example.elementspace.p7c3a91e4.domain.usecase

import com.example.elementspace.p7c3a91e4.data.repository.BundledMoleculeRepository
import com.example.elementspace.p7c3a91e4.data.repository.BundledReactionRepository
import com.example.elementspace.p7c3a91e4.data.repository.OrganicMechanisms
import com.example.elementspace.p7c3a91e4.data.repository.OrganicReactions
import com.example.elementspace.p7c3a91e4.domain.model.BondMark
import com.example.elementspace.p7c3a91e4.domain.model.ChargeTint
import com.example.elementspace.p7c3a91e4.domain.model.ReactionFrame
import com.example.elementspace.p7c3a91e4.domain.model.ReactionKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Organic reaction mechanisms (v1.28.0): atoms, charges and valences are kept in every step. */
class OrganicMechanismsTest {
    private val mechanisms = OrganicMechanisms.ALL

    /** Mechanisms the school textbook does not have: they cite the university textbook only. */
    private val universityOnly = setOf("mech_e1", "mech_imine", "mech_grignard", "mech_conjugate")

    private fun charge(frame: ReactionFrame, id: String): Int =
        frame.atoms.first { it.id == id }.let { a -> if (a.label?.endsWith("⁺") == true) 1 else if (a.label?.endsWith("⁻") == true) -1 else 0 }

    /** A picture with a bond half made: a transition state, or the approach just before one. */
    private fun halfWay(frame: ReactionFrame) = frame.bonds.any { it.mark == BondMark.FORMING }

    /** Bonds an atom has with this charge: C 4 (3 when charged), N 3, O 2 (1 when −, 3 when +), H 1 (0 as H⁺), halogen 1 (0 as X⁻), Mg 2 (1 as ⁺MgX). */
    private fun expected(symbol: String, charge: Int): Int =
        when (symbol) {
            "C" -> if (charge == 0) 4 else 3
            "N" -> 3 + charge
            "O" -> 2 + charge
            "H" -> if (charge == 1) 0 else 1
            "Br", "Cl" -> if (charge == -1) 0 else 1
            "Mg" -> 2 - charge
            else -> error("no valence for $symbol")
        }

    @Test
    fun `nineteen mechanisms, in the library, at university level, with both languages and their sources`() {
        val library = BundledReactionRepository()
        assertEquals(listOf("mech_sn2", "mech_sn1", "mech_e2", "mech_e1", "mech_markovnikov", "mech_bromobenzene", "mech_cyanohydrin", "mech_imine", "mech_grignard", "mech_conjugate", "mech_radical", "mech_diels_alder", "mech_polyethylene", "mech_peptide", "mech_saponification", "mech_esterification", "mech_aldol", "mech_aldol_dehydration", "mech_nitrobenzene"), mechanisms.map { it.id })
        mechanisms.forEach { r ->
            assertNotNull(r.id, library.reaction(r.id))
            assertEquals(r.id, ReactionKind.BONDS, r.kind)
            assertTrue(r.id, r.stages.isEmpty() && !r.schematic)
            assertTrue(r.id, ChemicalFormula.balanced(r))
            assertTrue(r.id, r.steps.size in 3..6)
            (listOf(r.property, r.phenomenon, r.source) + r.steps.flatMap { listOf(it.title, it.why) }).forEach { assertTrue(r.id, it.zh.isNotBlank() && it.en.isNotBlank()) }
            // The mechanisms of the school course cite the school textbook and Clayden (chapter titles checked against the
            // book's contents list). The ones the school textbook does not have cite the section of the OpenStax
            // textbook whose text was read (v1.88.0), and nothing else.
            val school = r.source.zh.contains("人教版") && r.source.en.contains("Clayden") && r.source.zh.contains("Clayden")
            val read = Regex("OpenStax, 2023\\), §\\d+\\.\\d+ ").containsMatchIn(r.source.en) && r.source.zh.contains("OpenStax") && !r.source.en.contains("Clayden")
            assertTrue(r.id, if (r.id in universityOnly) read && !school else school && !read)
            r.conditionSteps.forEach { assertTrue(r.id, it in r.steps.indices) }
        }
        assertEquals(mechanisms.size, (OrganicReactions.ALL + mechanisms).map { it.id }.toSet().size - OrganicReactions.ALL.size)
    }

    @Test
    fun `every step has the same atoms as the equation`() {
        mechanisms.forEach { r ->
            val ids = r.steps.first().frame.atoms.map { it.id }
            assertEquals(r.id, ids.size, ids.toSet().size)
            r.steps.forEach { step ->
                assertEquals(r.id, ids, step.frame.atoms.map { it.id })
                assertEquals(r.id, ChemicalFormula.side(r.reactants), step.frame.atoms.groupingBy { it.symbol }.eachCount())
                step.frame.bonds.forEach { b -> assertTrue("${r.id} ${b.a}-${b.b}", b.a in ids && b.b in ids && b.a != b.b) }
                assertEquals(r.id, step.frame.bonds.size, step.frame.bonds.map { setOf(it.a, it.b) }.toSet().size)
            }
        }
    }

    @Test
    fun `the total charge never changes and every atom has the bonds its charge allows`() {
        mechanisms.forEach { r ->
            val total = r.steps.first().frame.atoms.sumOf { charge(r.steps.first().frame, it.id) }
            r.steps.forEachIndexed { s, step ->
                val frame = step.frame
                // A transition state shares its charge out as partial charges; it is checked by eye, not here.
                if (halfWay(frame) && frame.atoms.none { it.label != null }) return@forEachIndexed
                assertEquals("${r.id} step ${s + 1} charge", total, frame.atoms.sumOf { charge(frame, it.id) })
                if (halfWay(frame)) return@forEachIndexed
                frame.atoms.forEach { a ->
                    val bonds = frame.bonds.filter { it.a == a.id || it.b == a.id }.sumOf { it.order }
                    // A radical (printed with a dot) has one bond fewer than usual and no charge.
                    val radical = a.label?.endsWith("·") == true
                    assertEquals("${r.id} step ${s + 1} ${a.id}", expected(a.symbol, charge(frame, a.id)) - if (radical) 1 else 0, bonds)
                    // A full charge is shown both ways: the sign on the ball and the glow round it.
                    assertEquals("${r.id} step ${s + 1} ${a.id}", charge(frame, a.id) > 0, a.tint == ChargeTint.POSITIVE)
                    assertEquals("${r.id} step ${s + 1} ${a.id}", charge(frame, a.id) < 0, a.tint == ChargeTint.NEGATIVE)
                }
            }
        }
    }

    @Test
    fun `reactants have nothing marked, products show what is new, and a dashed gold bond is a new bond later`() {
        mechanisms.forEach { r ->
            val first = r.steps.first().frame
            val last = r.steps.last().frame
            assertTrue(r.id, first.bonds.all { it.mark == BondMark.NONE })
            assertTrue(r.id, last.bonds.any { it.mark == BondMark.NEW } && last.bonds.all { it.mark == BondMark.NONE || it.mark == BondMark.NEW })
            r.steps.forEachIndexed { s, step ->
                step.frame.bonds.filter { it.mark == BondMark.FORMING }.forEach { forming ->
                    val pair = setOf(forming.a, forming.b)
                    assertTrue("${r.id} step ${s + 1} $pair", r.steps.drop(s + 1).any { later -> later.frame.bonds.any { setOf(it.a, it.b) == pair && it.mark == BondMark.NEW } })
                }
                step.frame.bonds.filter { it.mark == BondMark.BREAK }.forEach { breaking ->
                    val pair = setOf(breaking.a, breaking.b)
                    assertTrue("${r.id} step ${s + 1} $pair", last.bonds.none { setOf(it.a, it.b) == pair })
                }
            }
        }
    }

    @Test
    fun `bonds have sensible lengths, atoms that are not bonded keep apart, and everything stays inside the Volume`() {
        mechanisms.forEach { r ->
            r.steps.forEachIndexed { s, step ->
                val atoms = step.frame.atoms
                val at = atoms.associateBy { it.id }
                val bonded = step.frame.bonds.map { setOf(it.a, it.b) }.toSet()
                step.frame.bonds.forEach { b ->
                    val d = at.getValue(b.a).position.distanceTo(at.getValue(b.b).position) / OrganicReactions.SCALE
                    val range = if (b.mark == BondMark.FORMING || b.mark == BondMark.BREAK) 0.9f..2.9f else 0.9f..2.35f
                    assertTrue("${r.id} step ${s + 1} ${b.a}-${b.b} ${"%.2f".format(d)} Å", d in range)
                }
                for (i in atoms.indices) for (j in i + 1 until atoms.size) {
                    if (setOf(atoms[i].id, atoms[j].id) in bonded) continue
                    val d = atoms[i].position.distanceTo(atoms[j].position) / OrganicReactions.SCALE
                    assertTrue("${r.id} step ${s + 1} ${atoms[i].id}-${atoms[j].id} ${"%.2f".format(d)} Å", d > 1.4f)
                }
                atoms.forEach { a -> assertTrue("${r.id} step ${s + 1} ${a.id} ${a.position.length()}", a.position.length() < 0.85f) }
            }
        }
    }

    @Test
    fun `what the cards say about shape is what the frames show`() {
        val byId = mechanisms.associateBy { it.id }
        fun y(frame: ReactionFrame, id: String) = frame.atoms.first { it.id == id }.position
        // SN2: the three H are on the hydroxide's side before, in one plane at the top, on bromine's side after.
        byId.getValue("mech_sn2").steps.let { steps ->
            listOf("h1", "h2", "h3").forEach { h ->
                assertTrue(y(steps.first().frame, h).x < -0.03f)
                assertEquals(0f, y(steps[2].frame, h).x, 0.001f)
                assertTrue(y(steps.last().frame, h).x > 0.03f)
            }
        }
        // SN1: the carbocation is flat.
        byId.getValue("mech_sn1").steps[2].frame.let { f -> listOf("m1", "m2", "m3").forEach { assertEquals(0f, y(f, it).x, 0.001f) } }
        // E1: the carbocation is flat, the H that is taken has its C–H bond along the empty p orbital (x), and the alkene is flat.
        byId.getValue("mech_e1").steps.let { steps ->
            listOf("m1", "m2", "m3").forEach { assertEquals(0f, y(steps[2].frame, it).x, 0.001f) }
            val bond = y(steps[2].frame, "m1a") - y(steps[2].frame, "m1")
            assertTrue(-bond.x / bond.length() > 0.9f)
            listOf("c", "m1", "m2", "m3", "m1b", "m1c").forEach { assertEquals(it, 0f, y(steps.last().frame, it).x, 0.001f) }
            assertTrue(steps.last().frame.bonds.any { setOf(it.a, it.b) == setOf("c", "m1") && it.order == 2 })
        }
        // Imine: carbon is tetrahedral in the hemiaminal (N, O, C and H on it), and C=N with the three atoms on it ends in one plane,
        // the two methyl groups on opposite sides of the double bond.
        byId.getValue("mech_imine").steps.let { steps ->
            val f = steps.last().frame
            val c = y(f, "c1"); val n = y(f, "n")
            val normal = MoleculeBuilder.norm(MoleculeBuilder.cross(n - c, y(f, "c2") - c))
            listOf("hc", "cm").forEach { assertEquals(it, 0f, MoleculeBuilder.dot(y(f, it) - c, normal), 0.001f) }
            val axis = MoleculeBuilder.norm(n - c)
            fun side(id: String, from: String) = (y(f, id) - y(f, from)).let { it - axis * MoleculeBuilder.dot(it, axis) }
            assertTrue(MoleculeBuilder.dot(side("c2", "c1"), side("cm", "n")) < 0f)
            assertTrue(f.bonds.any { setOf(it.a, it.b) == setOf("c1", "n") && it.order == 2 } && f.bonds.none { setOf(it.a, it.b) == setOf("c1", "o") })
            assertEquals(4, steps[2].frame.bonds.count { it.a == "c1" || it.b == "c1" })
            // The catalyst: a bare H⁺ at the start, on the water that leaves at the end.
            assertEquals("H⁺", steps.first().frame.atoms.first { it.id == "hx" }.label)
            assertEquals(3, f.bonds.count { it.a == "o" || it.b == "o" })
        }
        // Grignard: drawn as R:⁻ and ⁺MgX; oxygen is positive once magnesium is on it; the carbon is tetrahedral in the
        // magnesium alkoxide; the water is bonded to nothing else and stays away from magnesium until the addition is over,
        // and then its hydrogen ends on the alcohol's oxygen while magnesium keeps the OH.
        byId.getValue("mech_grignard").steps.let { steps ->
            fun label(s: Int, id: String) = steps[s].frame.atoms.first { it.id == id }.label
            fun joined(s: Int, a: String, b: String) = steps[s].frame.bonds.any { setOf(it.a, it.b) == setOf(a, b) }
            assertEquals("C⁻", label(0, "cm"))
            assertEquals("Mg⁺", label(0, "mg"))
            assertEquals("O⁺", label(2, "o"))
            assertEquals(4, steps[3].frame.bonds.count { it.a == "c1" || it.b == "c1" })
            assertTrue(joined(3, "o", "mg") && steps[3].frame.atoms.all { it.label == null })
            (0..3).forEach { s ->
                assertEquals(setOf("hw1", "hw2"), steps[s].frame.bonds.filter { it.a == "ow" || it.b == "ow" }.map { if (it.a == "ow") it.b else it.a }.toSet())
                assertTrue((y(steps[s].frame, "ow") - y(steps[s].frame, "mg")).length() / OrganicReactions.SCALE > 3.5f)
            }
            assertTrue(joined(5, "o", "hw1") && joined(5, "ow", "mg") && joined(5, "c1", "cm") && !joined(5, "o", "mg") && !joined(5, "ow", "hw1"))
        }
        // Conjugate addition: the enone starts flat; nitrogen ends on the β carbon and one of its H on the α carbon; the
        // enolate in between has C=C where C–C was, a negative oxygen and a positive nitrogen; C=O is back at the end.
        byId.getValue("mech_conjugate").steps.let { steps ->
            fun bond(s: Int, a: String, b: String) = steps[s].frame.bonds.firstOrNull { setOf(it.a, it.b) == setOf(a, b) }
            val first = steps.first().frame
            val normal = MoleculeBuilder.norm(MoleculeBuilder.cross(y(first, "o") - y(first, "c1"), y(first, "ca") - y(first, "c1")))
            listOf("c2", "cb", "ha", "hb1", "hb2").forEach { assertEquals(it, 0f, MoleculeBuilder.dot(y(first, it) - y(first, "c1"), normal), 0.001f) }
            assertEquals(2, bond(0, "c1", "o")?.order)
            assertEquals(2, bond(0, "ca", "cb")?.order)
            assertEquals(2, bond(2, "c1", "ca")?.order)
            assertEquals(1, bond(2, "c1", "o")?.order)
            assertEquals("O⁻", steps[2].frame.atoms.first { it.id == "o" }.label)
            assertEquals("N⁺", steps[2].frame.atoms.first { it.id == "n" }.label)
            assertEquals(2, bond(4, "c1", "o")?.order)
            assertEquals(1, bond(4, "ca", "cb")?.order)
            assertTrue(bond(4, "n", "cb") != null && bond(4, "ca", "hn1") != null && bond(4, "n", "hn1") == null && bond(4, "n", "c1") == null)
        }
        // E2: the H that leaves and Br are on opposite sides of the C–C bond, and ethylene ends up flat.
        byId.getValue("mech_e2").steps.let { steps ->
            assertTrue(y(steps.first().frame, "br").y > 0.1f && y(steps.first().frame, "hb1").y < -0.1f)
            // The six atoms of ethylene are in one plane (the picture is tilted, so compare with the plane of three of them).
            val a = y(steps.last().frame, "ca"); val b = y(steps.last().frame, "cb"); val c = y(steps.last().frame, "ha1")
            val normal = MoleculeBuilder.norm(MoleculeBuilder.cross(b - a, c - a))
            listOf("ha2", "hb2", "hb3").forEach { assertEquals(0f, MoleculeBuilder.dot(y(steps.last().frame, it) - a, normal), 0.001f) }
        }
        // Markovnikov: bromine ends on the middle carbon, the new hydrogen on the end one.
        byId.getValue("mech_markovnikov").steps.last().frame.bonds.let { bonds ->
            assertTrue(bonds.any { setOf(it.a, it.b) == setOf("c2", "br") } && bonds.any { setOf(it.a, it.b) == setOf("c1", "hx") })
        }
    }

    @Test
    fun `molecule cards that link a mechanism name one that exists`() {
        val ids = BundledReactionRepository().all().map { it.id }.toSet()
        val linked = BundledMoleculeRepository().all().flatMap { it.reactionIds }.filter { it.startsWith("mech_") }.toSet()
        assertTrue(linked.all { it in ids })
        assertTrue(linked.containsAll(listOf("mech_sn2", "mech_e2", "mech_markovnikov", "mech_bromobenzene", "mech_cyanohydrin", "mech_radical", "mech_diels_alder")))
    }

    @Test
    fun `the radical chain keeps one unpaired electron going and the ring closes into six carbons`() {
        val byId = mechanisms.associateBy { it.id }
        // Homolysis gives two radicals; each propagation step uses one and makes one; termination pairs the last two.
        val dots = byId.getValue("mech_radical").steps.map { step -> step.frame.atoms.count { it.label?.endsWith("·") == true } }
        assertEquals(listOf(0, 0, 2, 2, 2, 0), dots)
        // Diels–Alder: in the product the six carbons form one ring with exactly one double bond.
        val product = byId.getValue("mech_diels_alder").steps.last().frame
        val carbons = product.atoms.filter { it.symbol == "C" }.map { it.id }.toSet()
        val ring = product.bonds.filter { it.a in carbons && it.b in carbons }
        assertEquals(6, ring.size)
        carbons.forEach { c -> assertEquals(c, 2, ring.count { it.a == c || it.b == c }) }
        assertEquals(1, ring.count { it.order == 2 })
        // Polyethylene: three C=C at the start, none at the end; six carbons in one chain with an open (radical) end each side.
        val poly = byId.getValue("mech_polyethylene").steps
        assertEquals(3, poly.first().frame.bonds.count { it.order == 2 })
        assertEquals(0, poly.last().frame.bonds.count { it.order == 2 })
        val chain = poly.last().frame.bonds.filter { b -> listOf(b.a, b.b).all { it.startsWith("c") } }
        assertEquals(5, chain.size)
        assertEquals(setOf("c1a", "c3b"), poly.last().frame.atoms.filter { it.label == "C·" }.map { it.id }.toSet())
        // Peptide bond: the new C–N bond sits next to C=O, and the water is made of the acid's O–H and the amine's H.
        val joined = byId.getValue("mech_peptide").steps.last().frame.bonds
        assertTrue(joined.any { setOf(it.a, it.b) == setOf("c1", "nb") } && joined.any { setOf(it.a, it.b) == setOf("c1", "o1") && it.order == 2 })
        assertEquals(setOf("ho", "nb2"), joined.filter { it.a == "oh" || it.b == "oh" }.map { if (it.a == "oh") it.b else it.a }.toSet())
    }
}
