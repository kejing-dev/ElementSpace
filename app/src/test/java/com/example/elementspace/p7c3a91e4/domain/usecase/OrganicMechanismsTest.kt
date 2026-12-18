package com.example.elementspace.p7c3a91e4.domain.usecase

import com.example.elementspace.p7c3a91e4.data.repository.BundledMoleculeRepository
import com.example.elementspace.p7c3a91e4.data.repository.BundledReactionRepository
import com.example.elementspace.p7c3a91e4.data.repository.OrganicMechanisms
import com.example.elementspace.p7c3a91e4.data.repository.OrganicReactions
import com.example.elementspace.p7c3a91e4.domain.model.BondMark
import com.example.elementspace.p7c3a91e4.domain.model.ChargeTint
import com.example.elementspace.p7c3a91e4.domain.model.ReactionFrame
import com.example.elementspace.p7c3a91e4.domain.model.ReactionKind
import com.example.elementspace.p7c3a91e4.ui.molecule.components.BallStick
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Organic reaction mechanisms (v1.28.0): atoms, charges and valences are kept in every step. */
class OrganicMechanismsTest {
    private val mechanisms = OrganicMechanisms.ALL

    /** Mechanisms the school textbook does not have: they cite the university textbook only. */
    private val universityOnly = setOf("mech_e1", "mech_imine", "mech_grignard", "mech_conjugate", "mech_friedel_crafts", "mech_bromonium", "mech_hydride_reduction", "mech_enol", "mech_snar", "mech_hydroboration", "mech_diene_addition", "mech_benzyne", "mech_decarboxylation", "mech_epoxide_opening", "mech_claisen", "mech_acetal", "mech_wittig", "mech_aminolysis", "mech_hydration", "mech_halohydrin")

    private fun charge(frame: ReactionFrame, id: String): Int =
        frame.atoms.first { it.id == id }.let { a -> if (a.label?.endsWith("⁺") == true) 1 else if (a.label?.endsWith("⁻") == true) -1 else 0 }

    /** What a frame stands for: a ball marked Ph (v1.111.0) is a whole phenyl group, C6H5. */
    private fun drawn(frame: ReactionFrame): Map<String, Int> {
        val counts = frame.atoms.groupingBy { it.symbol }.eachCount().toMutableMap()
        val phenyls = frame.atoms.count { it.label == "Ph" }
        if (phenyls > 0) {
            counts["C"] = counts.getValue("C") + 5 * phenyls
            counts["H"] = (counts["H"] ?: 0) + 5 * phenyls
        }
        return counts
    }

    /** A picture with a bond half made: a transition state, or the approach just before one. */
    private fun halfWay(frame: ReactionFrame) = frame.bonds.any { it.mark == BondMark.FORMING }

    /** Bonds an atom has with this charge: C 4 (3 when charged), N 3, O 2 (1 when −, 3 when +), H 1 (0 as H⁺ or H⁻), halogen 1 (0 as X⁻, 2 as the Br⁺ of a bromonium ion), Mg 2 (1 as ⁺MgX), Al 3 (4 as Al⁻ in AlCl₄⁻), B 3 (borane and an alkylborane; no charged boron is drawn). */
    private fun expected(symbol: String, charge: Int): Int =
        when (symbol) {
            "C" -> if (charge == 0) 4 else 3
            "N" -> 3 + charge
            "O" -> 2 + charge
            "H" -> if (charge == 0) 1 else 0
            "Br", "Cl" -> 1 + charge
            "Mg" -> 2 - charge
            "Al" -> 3 - charge
            "B" -> 3
            "P" -> 5
            else -> error("no valence for $symbol")
        }

    @Test
    fun `thirty-five mechanisms, in the library, at university level, with both languages and their sources`() {
        val library = BundledReactionRepository()
        assertEquals(listOf("mech_sn2", "mech_sn1", "mech_e2", "mech_e1", "mech_markovnikov", "mech_bromobenzene", "mech_cyanohydrin", "mech_imine", "mech_grignard", "mech_conjugate", "mech_radical", "mech_diels_alder", "mech_polyethylene", "mech_peptide", "mech_saponification", "mech_esterification", "mech_aldol", "mech_aldol_dehydration", "mech_nitrobenzene", "mech_friedel_crafts", "mech_bromonium", "mech_hydride_reduction", "mech_enol", "mech_snar", "mech_hydroboration", "mech_diene_addition", "mech_benzyne", "mech_decarboxylation", "mech_epoxide_opening", "mech_claisen", "mech_acetal", "mech_wittig", "mech_aminolysis", "mech_hydration", "mech_halohydrin"), mechanisms.map { it.id })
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

    /** Friedel–Crafts alkylation (v1.103.0): AlCl3 is drawn; it takes the chloride and gives it back with the proton. */
    @Test
    fun `in the Friedel-Crafts alkylation aluminium chloride takes the chloride and gives it back`() {
        val steps = mechanisms.first { it.id == "mech_friedel_crafts" }.steps
        fun label(s: Int, id: String) = steps[s].frame.atoms.first { it.id == id }.label
        fun joined(s: Int, a: String, b: String) = steps[s].frame.bonds.any { setOf(it.a, it.b) == setOf(a, b) }
        fun bondsOf(s: Int, id: String) = steps[s].frame.bonds.count { it.a == id || it.b == id }
        assertEquals(6, steps.size)
        assertTrue(joined(0, "c2", "cl") && !joined(0, "al", "cl") && bondsOf(0, "al") == 3)
        assertEquals("C⁺", label(2, "c2"))
        assertEquals("Al⁻", label(2, "al"))
        assertTrue(!joined(2, "c2", "cl") && bondsOf(2, "al") == 4 && bondsOf(2, "c2") == 3)
        assertEquals("C⁺", label(4, "r1"))
        assertEquals(null, label(4, "c2"))
        assertEquals("Al⁻", label(4, "al"))
        assertTrue(joined(5, "r0", "c2") && joined(5, "q0", "cl") && !joined(5, "r0", "q0") && !joined(5, "al", "cl") && bondsOf(5, "al") == 3)
        assertTrue(steps[5].frame.atoms.all { it.label == null })
    }

    /** Bromonium ion (v1.103.0): bromine holds both carbons and is positive; the two bromines end on opposite faces. */
    @Test
    fun `bromine adds through a bromonium ion and the two bromines end on opposite faces of the ring`() {
        val steps = mechanisms.first { it.id == "mech_bromonium" }.steps
        fun atom(s: Int, id: String) = steps[s].frame.atoms.first { it.id == id }
        fun joined(s: Int, a: String, b: String) = steps[s].frame.bonds.any { setOf(it.a, it.b) == setOf(a, b) }
        assertEquals(5, steps.size)
        assertEquals(2, steps[0].frame.bonds.first { setOf(it.a, it.b) == setOf("c1", "c2") }.order)
        assertEquals("Br⁺", atom(2, "b1").label)
        assertEquals("Br⁻", atom(2, "b2").label)
        assertTrue(joined(2, "c1", "b1") && joined(2, "c2", "b1") && !joined(2, "b1", "b2"))
        assertEquals(1, steps[2].frame.bonds.first { setOf(it.a, it.b) == setOf("c1", "c2") }.order)
        assertTrue(joined(4, "c1", "b1") && joined(4, "c2", "b2") && !joined(4, "c2", "b1"))
        // trans: one bromine is below the ring's plane and the other above it. The picture is tilted 35° about x, so
        // the height above the plane is measured along the tilted normal (0, cos 35°, sin 35°), from C4.
        val c4 = atom(4, "c4").position
        fun height(id: String) = (atom(4, id).position.y - c4.y) * 0.819f + (atom(4, id).position.z - c4.z) * 0.574f
        assertTrue(height("b1") < -0.1f && height("b2") > 0.1f)
        assertTrue(steps[4].frame.atoms.all { it.label == null })
    }

    /** Hydride reduction (v1.103.0): H⁻ adds to the carbonyl carbon; H3O⁺ keeps away until the alkoxide has formed. */
    @Test
    fun `a hydride ion adds to the carbonyl carbon and the alkoxide is protonated in a second step`() {
        val steps = mechanisms.first { it.id == "mech_hydride_reduction" }.steps
        fun atom(s: Int, id: String) = steps[s].frame.atoms.first { it.id == id }
        fun joined(s: Int, a: String, b: String) = steps[s].frame.bonds.any { setOf(it.a, it.b) == setOf(a, b) }
        assertEquals(5, steps.size)
        assertEquals("H⁻", atom(0, "hy").label)
        assertEquals("O⁺", atom(0, "ow").label)
        assertTrue(!joined(0, "c1", "hy"))
        assertEquals("O⁻", atom(2, "o").label)
        assertEquals(null, atom(2, "hy").label)
        assertEquals(4, steps[2].frame.bonds.count { it.a == "c1" || it.b == "c1" })
        (0..2).forEach { s ->
            assertTrue(joined(s, "ow", "w1") && !joined(s, "o", "w1"))
            assertTrue(atom(s, "o").position.distanceTo(atom(s, "ow").position) / OrganicReactions.SCALE > 3f)
        }
        assertTrue(joined(4, "c1", "hy") && joined(4, "o", "w1") && !joined(4, "ow", "w1"))
        assertTrue(steps[4].frame.atoms.all { it.label == null })
    }

    /** Keto–enol tautomerism (v1.103.0): the base takes the α H, the enolate is protonated on oxygen, OH⁻ comes back. */
    @Test
    fun `the base takes an alpha hydrogen and the enolate is protonated on oxygen`() {
        val r = mechanisms.first { it.id == "mech_enol" }
        val steps = r.steps
        fun atom(s: Int, id: String) = steps[s].frame.atoms.first { it.id == id }
        fun order(s: Int, a: String, b: String) = steps[s].frame.bonds.firstOrNull { setOf(it.a, it.b) == setOf(a, b) }?.order
        assertEquals(5, steps.size)
        assertTrue(r.types.isEmpty())
        assertEquals("O⁻", atom(0, "ow").label)
        assertEquals(2, order(0, "c1", "o"))
        assertEquals(1, order(0, "c1", "ca"))
        assertEquals(1, order(0, "ca", "ha"))
        assertEquals("O⁻", atom(2, "o").label)
        assertEquals(null, atom(2, "ow").label)
        assertEquals(1, order(2, "c1", "o"))
        assertEquals(2, order(2, "c1", "ca"))
        assertEquals(null, order(2, "ca", "ha"))
        // The enol: O–H on the carbonyl oxygen, C=C to the α carbon; the hydroxide that comes back holds the α hydrogen.
        assertEquals(1, order(4, "o", "hw"))
        assertEquals(2, order(4, "c1", "ca"))
        assertEquals(1, order(4, "ow", "ha"))
        assertEquals(null, order(4, "ow", "hw"))
        assertEquals("O⁻", atom(4, "ow").label)
    }

    /** Nucleophilic aromatic substitution (v1.103.0): OH⁻ adds first, the carbanion then loses Cl⁻. */
    @Test
    fun `hydroxide adds to the carbon that holds chlorine and the carbanion then loses chloride`() {
        val r = mechanisms.first { it.id == "mech_snar" }
        val steps = r.steps
        fun atom(s: Int, id: String) = steps[s].frame.atoms.first { it.id == id }
        fun bondOf(s: Int, a: String, b: String) = steps[s].frame.bonds.firstOrNull { setOf(it.a, it.b) == setOf(a, b) }
        assertEquals(4, steps.size)
        assertEquals(listOf("SUBSTITUTION"), r.types.map { it.name })
        assertEquals("O⁻", atom(0, "oh").label)
        assertEquals(2, bondOf(0, "r5", "r0")?.order)
        assertEquals(null, bondOf(0, "r0", "oh"))
        // The complex: the carbon holds both OH and Cl, the ring bond to the nitro carbon is single, that carbon is C⁻.
        assertEquals(BondMark.NEW, bondOf(2, "r0", "oh")?.mark)
        assertEquals(BondMark.BREAK, bondOf(2, "r0", "cl")?.mark)
        assertEquals(1, bondOf(2, "r5", "r0")?.order)
        assertEquals("C⁻", atom(2, "r5").label)
        assertEquals(null, atom(2, "oh").label)
        // The product: the ring is whole again, chloride has left; the nitro group is N⁺/O⁻ throughout.
        assertEquals(2, bondOf(3, "r5", "r0")?.order)
        assertEquals(null, bondOf(3, "r0", "cl"))
        assertEquals("Cl⁻", atom(3, "cl").label)
        assertEquals(null, atom(3, "r5").label)
        steps.indices.forEach { s ->
            assertEquals("N⁺", atom(s, "n").label)
            assertEquals("O⁻", atom(s, "o2").label)
        }
    }

    /** Hydroboration (v1.104.0): one step, boron to the carbon without the methyl group, boron and hydrogen to one face. */
    @Test
    fun `borane adds in one step, boron to the less crowded carbon, boron and hydrogen on the same face`() {
        val r = mechanisms.first { it.id == "mech_hydroboration" }
        val steps = r.steps
        fun bondOf(s: Int, a: String, b: String) = steps[s].frame.bonds.firstOrNull { setOf(it.a, it.b) == setOf(a, b) }
        assertEquals(3, steps.size)
        assertEquals(listOf("ADDITION"), r.types.map { it.name })
        assertEquals(2, bondOf(0, "c1", "c2")?.order)
        assertEquals(1, bondOf(0, "b", "hb")?.order)
        // One picture between the reactants and the product, and no ion anywhere.
        assertEquals(BondMark.FORMING, bondOf(1, "c2", "b")?.mark)
        assertEquals(BondMark.FORMING, bondOf(1, "c1", "hb")?.mark)
        assertEquals(BondMark.BREAK, bondOf(1, "b", "hb")?.mark)
        assertTrue(steps.all { s -> s.frame.atoms.all { it.label == null } })
        // Boron is on the ring carbon without the methyl group; the carbon with the methyl group gets the hydrogen.
        assertEquals(1, bondOf(2, "c1", "c2")?.order)
        assertNotNull(bondOf(2, "c2", "b"))
        assertNotNull(bondOf(2, "c1", "hb"))
        assertNotNull(bondOf(2, "c1", "cm"))
        assertEquals(null, bondOf(2, "b", "hb"))
        // Syn: boron and the new hydrogen are on one side of the ring, the methyl group on the other (so the alcohol is trans).
        fun p(id: String) = steps[2].frame.atoms.first { it.id == id }.position
        val (a, b, c) = listOf(p("c3"), p("c4"), p("c5"))
        val normal = listOf((b.y - a.y) * (c.z - a.z) - (b.z - a.z) * (c.y - a.y), (b.z - a.z) * (c.x - a.x) - (b.x - a.x) * (c.z - a.z), (b.x - a.x) * (c.y - a.y) - (b.y - a.y) * (c.x - a.x))
        fun above(id: String) = p(id).let { (it.x - b.x) * normal[0] + (it.y - b.y) * normal[1] + (it.z - b.z) * normal[2] } > 0f
        assertEquals(above("b"), above("hb"))
        assertEquals(above("cm"), above("h2"))
        assertTrue(above("b") != above("cm"))
        // QA q21-1: seen from the front, the H that moves is not on C2's own H in the transition state.
        fun q(id: String) = steps[1].frame.atoms.first { it.id == id }.position
        assertTrue(kotlin.math.hypot(q("hb").x - q("h2").x, q("hb").y - q("h2").y) > 0.09f)
    }

    /** Addition to a conjugated diene (v1.104.0): the allylic cation is shown in both resonance forms without moving an atom. */
    @Test
    fun `the allylic cation is drawn in two resonance forms with the atoms in place and bromide adds next to the methyl group`() {
        val r = mechanisms.first { it.id == "mech_diene_addition" }
        val steps = r.steps
        fun atom(s: Int, id: String) = steps[s].frame.atoms.first { it.id == id }
        fun order(s: Int, a: String, b: String) = steps[s].frame.bonds.firstOrNull { setOf(it.a, it.b) == setOf(a, b) }?.order
        assertEquals(6, steps.size)
        assertEquals(listOf("ADDITION"), r.types.map { it.name })
        assertEquals(listOf(2, 1, 2), listOf(order(0, "c1", "c2"), order(0, "c2", "c3"), order(0, "c3", "c4")))
        // The two resonance forms: C⁺ next to the methyl group with C3=C4, then C⁺ at the far end with C2=C3.
        assertEquals("C⁺", atom(2, "c2").label)
        assertEquals(null, atom(2, "c4").label)
        assertEquals(listOf(1, 1, 2), listOf(order(2, "c1", "c2"), order(2, "c2", "c3"), order(2, "c3", "c4")))
        assertEquals("C⁺", atom(3, "c4").label)
        assertEquals(null, atom(3, "c2").label)
        assertEquals(listOf(1, 2, 1), listOf(order(3, "c1", "c2"), order(3, "c2", "c3"), order(3, "c3", "c4")))
        steps[2].frame.atoms.forEach { a -> assertEquals(a.id, a.position, atom(3, a.id).position) }
        assertEquals("Br⁻", atom(2, "br").label)
        assertEquals("Br⁻", atom(3, "br").label)
        // The product drawn is the 1,2-adduct: Br on C2, the new H on C1, the double bond left between C3 and C4.
        assertEquals(1, order(5, "c2", "br"))
        assertEquals(1, order(5, "c1", "hx"))
        assertEquals(listOf(1, 1, 2), listOf(order(5, "c1", "c2"), order(5, "c2", "c3"), order(5, "c3", "c4")))
        assertTrue(steps[5].frame.atoms.all { it.label == null })
        assertTrue(steps[5].why.en.contains("1,4-addition") && steps[5].why.zh.contains("1,4-加成"))
        // QA q21-2: seen from the front, C2's own H is neither on the Br⁻…C2 line (step 5) nor behind C2 (step 6).
        fun gap(s: Int, a: String, b: String) = atom(s, a).position.let { p -> atom(s, b).position.let { q -> kotlin.math.hypot(p.x - q.x, p.y - q.y) } }
        fun offLine(s: Int): Float {
            val (p, q, r) = listOf("h2", "c2", "br").map { atom(s, it).position }
            val dx = r.x - q.x
            val dy = r.y - q.y
            val t = (((p.x - q.x) * dx + (p.y - q.y) * dy) / (dx * dx + dy * dy)).coerceIn(0f, 1f)
            return kotlin.math.hypot(p.x - q.x - dx * t, p.y - q.y - dy * t)
        }
        // Positions are in scene units, about 0.13 per Å: 0.06 is about half an ångström.
        assertTrue("step 5: ${offLine(4)}", offLine(4) > 0.06f)
        assertTrue("step 6: ${gap(5, "h2", "c2")}", gap(5, "h2", "c2") > 0.07f)
    }

    /** Benzyne (v1.104.0): the base takes the H next to C–Cl, chloride leaves, and the water made adds to the triple bond. */
    @Test
    fun `hydroxide takes the neighbouring hydrogen, chloride leaves, and water adds to benzyne`() {
        val r = mechanisms.first { it.id == "mech_benzyne" }
        val steps = r.steps
        fun atom(s: Int, id: String) = steps[s].frame.atoms.first { it.id == id }
        fun bondOf(s: Int, a: String, b: String) = steps[s].frame.bonds.firstOrNull { setOf(it.a, it.b) == setOf(a, b) }
        assertEquals(4, steps.size)
        assertEquals(listOf("SUBSTITUTION"), r.types.map { it.name })
        assertEquals("O⁻", atom(0, "oh").label)
        assertEquals(2, bondOf(0, "r5", "r0")?.order)
        assertEquals(BondMark.BREAK, bondOf(1, "r0", "cl")?.mark)
        assertEquals(BondMark.BREAK, bondOf(1, "r5", "q5")?.mark)
        assertEquals(BondMark.FORMING, bondOf(1, "oh", "q5")?.mark)
        // Benzyne: a triple bond between the two carbons, neither holds Cl or H; water and chloride are beside it.
        assertEquals(3, bondOf(2, "r5", "r0")?.order)
        assertEquals(null, bondOf(2, "r0", "cl"))
        assertEquals(null, bondOf(2, "r5", "q5"))
        assertEquals("Cl⁻", atom(2, "cl").label)
        assertEquals(null, atom(2, "oh").label)
        assertEquals(listOf("hh", "q5"), steps[2].frame.bonds.filter { it.a == "oh" || it.b == "oh" }.map { if (it.a == "oh") it.b else it.a }.sorted())
        // Phenol: O on the carbon that held Cl, the other H of that water on the neighbouring carbon; the ring is aromatic again.
        assertEquals(2, bondOf(3, "r5", "r0")?.order)
        assertEquals(BondMark.NEW, bondOf(3, "r0", "oh")?.mark)
        assertEquals(BondMark.NEW, bondOf(3, "r5", "hh")?.mark)
        assertNotNull(bondOf(3, "oh", "q5"))
        assertEquals("Cl⁻", atom(3, "cl").label)
    }

    /** Decarboxylation (v1.104.0): the H goes round the ring to the ketone oxygen, CO2 leaves, and the enol comes before the ketone. */
    @Test
    fun `a keto acid loses carbon dioxide through a ring, giving the enol first and then acetone`() {
        val r = mechanisms.first { it.id == "mech_decarboxylation" }
        val steps = r.steps
        fun bondOf(s: Int, a: String, b: String) = steps[s].frame.bonds.firstOrNull { setOf(it.a, it.b) == setOf(a, b) }
        assertEquals(4, steps.size)
        assertTrue(r.types.isEmpty())
        assertTrue(steps.all { step -> step.frame.atoms.all { it.label == null } })
        // The ring of six: ck, ok, ho, oh, cc, ca. Half way, the H is between the two oxygens and the C–C bond is going.
        assertEquals(2, bondOf(0, "ck", "ok")?.order)
        assertNotNull(bondOf(0, "oh", "ho"))
        assertEquals(BondMark.BREAK_ONE, bondOf(1, "ck", "ok")?.mark)
        assertEquals(BondMark.BREAK, bondOf(1, "oh", "ho")?.mark)
        assertEquals(BondMark.BREAK, bondOf(1, "ca", "cc")?.mark)
        assertEquals(BondMark.FORMING, bondOf(1, "ok", "ho")?.mark)
        // The enol and carbon dioxide: C=C, C–O–H, O=C=O.
        assertEquals(2, bondOf(2, "ck", "ca")?.order)
        assertEquals(1, bondOf(2, "ck", "ok")?.order)
        assertEquals(BondMark.NEW, bondOf(2, "ok", "ho")?.mark)
        assertEquals(listOf(2, 2), listOf(bondOf(2, "cc", "oh")?.order, bondOf(2, "cc", "o2")?.order))
        assertEquals(null, bondOf(2, "ca", "cc"))
        // Acetone: C=O again, and the H that was on oxygen is on the carbon.
        assertEquals(2, bondOf(3, "ck", "ok")?.order)
        assertEquals(1, bondOf(3, "ck", "ca")?.order)
        assertEquals(BondMark.NEW, bondOf(3, "ca", "ho")?.mark)
        assertEquals(null, bondOf(3, "ok", "ho"))
        assertEquals(listOf(2, 2), listOf(bondOf(3, "cc", "oh")?.order, bondOf(3, "cc", "o2")?.order))
    }

    /** Epoxide opening (v1.105.0): the oxygen is protonated, water comes in on the far side, and the two O–H end on opposite faces. */
    @Test
    fun `a protonated epoxide is opened from the back by water and gives the trans diol with the acid back`() {
        val steps = mechanisms.first { it.id == "mech_epoxide_opening" }.steps
        fun atom(s: Int, id: String) = steps[s].frame.atoms.first { it.id == id }
        fun bondOf(s: Int, a: String, b: String) = steps[s].frame.bonds.firstOrNull { setOf(it.a, it.b) == setOf(a, b) }
        assertEquals(6, steps.size)
        // The three-membered ring and H3O⁺; then the proton changes oxygen.
        assertNotNull(bondOf(0, "c1", "oe"))
        assertNotNull(bondOf(0, "c2", "oe"))
        assertEquals("O⁺", atom(0, "oa").label)
        assertEquals(BondMark.FORMING, bondOf(1, "oe", "hp")?.mark)
        assertEquals(BondMark.BREAK, bondOf(1, "oa", "hp")?.mark)
        assertEquals("O⁺", atom(2, "oe").label)
        assertEquals(null, atom(2, "oa").label)
        // Water on C1 while the oxygen lets go of C1 and keeps C2.
        assertEquals(BondMark.FORMING, bondOf(3, "c1", "ow")?.mark)
        assertEquals(BondMark.BREAK, bondOf(3, "c1", "oe")?.mark)
        assertNotNull(bondOf(3, "c2", "oe"))
        // The oxonium ion loses its second H to water: H3O⁺ again.
        assertEquals("O⁺", atom(4, "ow").label)
        assertEquals(BondMark.BREAK, bondOf(4, "ow", "hw2")?.mark)
        assertEquals(BondMark.FORMING, bondOf(4, "oa", "hw2")?.mark)
        assertEquals("O⁺", atom(5, "oa").label)
        assertEquals(null, bondOf(5, "c1", "oe"))
        assertEquals(null, bondOf(5, "ow", "hw2"))
        assertEquals(listOf(BondMark.NEW, BondMark.NEW, BondMark.NEW), listOf(bondOf(5, "c1", "ow")?.mark, bondOf(5, "oe", "hp")?.mark, bondOf(5, "oa", "hw2")?.mark))
        // trans: one oxygen above the ring's plane and one below. The picture is turned about the vertical and then
        // tilted 35° about x, so the plane's normal is (0, cos 35°, sin 35°); heights are measured from C4, in scene
        // units (about 0.13 per Å).
        fun height(s: Int, id: String) = (atom(s, id).position.y - atom(s, "c4").position.y) * 0.819f + (atom(s, id).position.z - atom(s, "c4").position.z) * 0.574f
        assertTrue(height(5, "ow") > 0.1f && height(5, "oe") < -0.1f)
        // Back side: in the attack the water is above the plane and the epoxide oxygen below it.
        assertTrue(height(3, "ow") > 0.15f && height(3, "oe") < -0.1f)
    }

    /** Claisen condensation (v1.106.0): ethoxide takes an α-H, the enolate adds to the other ester, ethoxide leaves. */
    @Test
    fun `an ester enolate adds to a second ester and the tetrahedral intermediate expels ethoxide`() {
        val steps = mechanisms.first { it.id == "mech_claisen" }.steps
        fun atom(s: Int, id: String) = steps[s].frame.atoms.first { it.id == id }
        fun bondOf(s: Int, a: String, b: String) = steps[s].frame.bonds.firstOrNull { setOf(it.a, it.b) == setOf(a, b) }
        assertEquals(5, steps.size)
        assertEquals("O⁻", atom(0, "qx").label)
        assertEquals(BondMark.BREAK, bondOf(1, "ma", "ma1")?.mark)
        assertEquals(BondMark.FORMING, bondOf(1, "qx", "ma1")?.mark)
        // The enolate carbon carries the charge and attacks; that C=O loses one bond.
        assertEquals("C⁻", atom(2, "ma").label)
        assertEquals(BondMark.FORMING, bondOf(2, "ma", "cb")?.mark)
        assertEquals(BondMark.BREAK_ONE, bondOf(2, "cb", "ob")?.mark)
        // Tetrahedral: four bonds on cb, O⁻, and the C–OEt bond about to break.
        assertEquals(4, steps[3].frame.bonds.count { it.a == "cb" || it.b == "cb" })
        assertEquals("O⁻", atom(3, "ob").label)
        assertEquals(BondMark.BREAK, bondOf(3, "cb", "qb")?.mark)
        // Ethyl acetoacetate: C=O back, the old ester oxygen of b is ethoxide, the taken H is on ethanol.
        assertEquals(2, bondOf(4, "cb", "ob")?.order)
        assertEquals(null, bondOf(4, "cb", "qb"))
        assertEquals("O⁻", atom(4, "qb").label)
        assertNotNull(bondOf(4, "qx", "ma1"))
        assertEquals(setOf("ca", "cb", "ma2", "ma3"), steps[4].frame.bonds.filter { it.a == "ma" || it.b == "ma" }.map { if (it.a == "ma") it.b else it.a }.toSet())
        // Nothing stands in front of the side card (x > 3 Å, y > 0, in scene units about 0.13 per Å) in any step.
        steps.forEachIndexed { s, step -> step.frame.atoms.forEach { a -> assertTrue("step ${s + 1} ${a.id}", a.position.x < 0.39f || a.position.y < 0f) } }
    }

    /** Acetal formation (v1.106.0): hemiacetal, loss of water to an oxonium ion, a second alcohol adds. */
    @Test
    fun `a ketone takes two methanols through a hemiacetal and an oxonium ion to an acetal`() {
        val steps = mechanisms.first { it.id == "mech_acetal" }.steps
        fun atom(s: Int, id: String) = steps[s].frame.atoms.first { it.id == id }
        fun bondOf(s: Int, a: String, b: String) = steps[s].frame.bonds.firstOrNull { setOf(it.a, it.b) == setOf(a, b) }
        fun neighbours(s: Int, id: String) = steps[s].frame.bonds.filter { it.a == id || it.b == id }.map { if (it.a == id) it.b else it.a }.toSet()
        assertEquals(6, steps.size)
        assertEquals("H⁺", atom(0, "hp").label)
        assertEquals(BondMark.FORMING, bondOf(1, "c", "p")?.mark)
        // The hemiacetal (step 3): OH and OCH3 on one carbon, both single bonds; the H⁺ goes from the OCH3 to the OH.
        assertEquals(setOf("m1", "m2", "o", "p"), neighbours(2, "c"))
        assertEquals(BondMark.BREAK, bondOf(2, "p", "hq")?.mark)
        assertEquals(BondMark.FORMING, bondOf(2, "o", "hq")?.mark)
        assertEquals(BondMark.BREAK, bondOf(3, "c", "o")?.mark)
        // The oxonium ion: C=O⁺ to the first methoxy oxygen.
        assertEquals(2, bondOf(4, "c", "p")?.order)
        assertEquals("O⁺", atom(4, "p").label)
        // The acetal: two OCH3 on the old carbonyl carbon, the old carbonyl oxygen in water, H⁺ given back.
        assertEquals(setOf("m1", "m2", "p", "r"), neighbours(5, "c"))
        assertEquals(setOf("hp", "hq"), neighbours(5, "o"))
        assertEquals(emptySet<String>(), neighbours(5, "hr"))
        steps.forEachIndexed { s, step -> step.frame.atoms.forEach { a -> assertTrue("step ${s + 1} ${a.id}", a.position.x < 0.39f || a.position.y < 0f) } }
    }

    /** Wittig reaction (v1.111.0): the ylide and the ketone close a four-membered ring, which splits into the alkene and Ph3P=O. */
    @Test
    fun `the ylide and the ketone make an oxaphosphetane, which splits into the alkene and triphenylphosphine oxide`() {
        val steps = mechanisms.first { it.id == "mech_wittig" }.steps
        fun order(s: Int, a: String, b: String) = steps[s].frame.bonds.firstOrNull { setOf(it.a, it.b) == setOf(a, b) }?.order ?: 0
        assertEquals(listOf(2, 2, 0, 0), listOf(order(0, "c1", "o"), order(0, "cy", "p"), order(0, "c1", "cy"), order(0, "o", "p")))
        listOf("c1" to "o", "o" to "p", "p" to "cy", "cy" to "c1").forEach { (a, b) -> assertEquals("$a-$b", 1, order(2, a, b)) }
        assertEquals(listOf(0, 0), listOf(order(2, "c1", "p"), order(2, "o", "cy")))
        assertEquals(listOf(2, 2, 0, 0), listOf(order(4, "c1", "cy"), order(4, "o", "p"), order(4, "c1", "o"), order(4, "cy", "p")))
        val first = steps.first().frame.atoms.associateBy { it.id }
        steps.forEach { step ->
            val phenyls = step.frame.atoms.filter { it.label == "Ph" }
            assertEquals(listOf("ph1", "ph2", "ph3"), phenyls.map { it.id })
            assertTrue(phenyls.all { it.symbol == "C" })
            // The ring of cyclohexanone does not move.
            step.frame.atoms.filter { it.id == "c1" || it.id.startsWith("r") }.forEach { assertEquals(it.id, 0f, it.position.distanceTo(first.getValue(it.id).position), 0.0001f) }
        }
        // QA #28: seen from the front (the viewer looks along −z), no Ph hides behind P or another Ph, no two H sit on top of
        // each other (q28-2), and Ph3P=O at the end reaches no further right than the reactants at the start (q28-3).
        fun screen(a: com.example.elementspace.p7c3a91e4.domain.model.FrameAtom, b: com.example.elementspace.p7c3a91e4.domain.model.FrameAtom) =
            Math.hypot((a.position.x - b.position.x).toDouble(), (a.position.y - b.position.y).toDouble()).toFloat() / OrganicReactions.SCALE
        steps.forEachIndexed { s, step ->
            val heavy = step.frame.atoms.filter { it.symbol != "H" }
            val hydrogens = step.frame.atoms.filter { it.symbol == "H" }
            heavy.filter { it.label == "Ph" || it.id == "p" }.forEach { a ->
                heavy.filter { it.id != a.id }.forEach { b -> assertTrue("step ${s + 1} ${a.id}/${b.id}", screen(a, b) > 1.05f) }
            }
            hydrogens.forEach { a -> hydrogens.filter { it.id > a.id }.forEach { b -> assertTrue("step ${s + 1} ${a.id}/${b.id}", screen(a, b) > 0.8f) } }
        }
        // QA #29 (q29-2): at steps 1–2 the ylide's H are well clear of the ring's H.
        (0..1).forEach { s ->
            val atoms = steps[s].frame.atoms
            atoms.filter { it.id == "hy1" || it.id == "hy2" }.forEach { y ->
                atoms.filter { it.symbol == "H" && !it.id.startsWith("hy") }.forEach { h -> assertTrue("step ${s + 1} ${y.id}/${h.id}", screen(y, h) > 1.2f) }
            }
        }
        val right = steps.map { step -> step.frame.atoms.maxOf { it.position.x } }
        assertTrue(right.toString(), right.last() <= right.first())
    }

    /** Aminolysis of an acid chloride (v1.114.0): NH3 adds, Cl⁻ leaves, a second NH3 takes the H⁺ and ends as NH4⁺. */
    @Test
    fun `ammonia adds to acetyl chloride, chloride leaves and a second ammonia takes the proton`() {
        val steps = mechanisms.first { it.id == "mech_aminolysis" }.steps
        fun label(s: Int, id: String) = steps[s].frame.atoms.first { it.id == id }.label
        fun joined(s: Int, a: String, b: String) = steps[s].frame.bonds.any { setOf(it.a, it.b) == setOf(a, b) }
        fun bondsOf(s: Int, id: String) = steps[s].frame.bonds.count { it.a == id || it.b == id }
        assertEquals(5, steps.size)
        assertTrue(joined(0, "c1", "cl") && !joined(0, "c1", "n"))
        assertEquals("O⁻", label(2, "o"))
        assertEquals("N⁺", label(2, "n"))
        assertEquals(4, bondsOf(2, "c1"))
        assertTrue(!joined(3, "c1", "cl") && joined(3, "n", "hn1"))
        assertEquals("Cl⁻", label(3, "cl"))
        assertTrue(joined(4, "nb", "hn1") && !joined(4, "n", "hn1") && bondsOf(4, "n") == 3)
        assertEquals("N⁺", label(4, "nb"))
        assertEquals(null, label(4, "n"))
        (0..3).forEach { s -> assertEquals(3, bondsOf(s, "nb")) }
        // On screen (x, y), atoms that are not bonded and do not share a neighbour keep 0.85 Å apart.
        steps.forEachIndexed { s, step ->
            val atoms = step.frame.atoms
            val pairs = step.frame.bonds.map { setOf(it.a, it.b) }.toSet()
            fun neighbours(id: String) = step.frame.bonds.filter { it.a == id || it.b == id }.map { if (it.a == id) it.b else it.a }.toSet()
            for (i in atoms.indices) for (j in i + 1 until atoms.size) {
                val a = atoms[i]; val b = atoms[j]
                if (setOf(a.id, b.id) in pairs || (neighbours(a.id) intersect neighbours(b.id)).isNotEmpty()) continue
                val d = kotlin.math.hypot(a.position.x - b.position.x, a.position.y - b.position.y) / OrganicReactions.SCALE
                assertTrue("step ${s + 1} ${a.id}/${b.id} ${"%.2f".format(d)}", d > 0.85f)
            }
        }
    }

    @Test
    fun `the alkene takes H+ on its CH2 end, water adds to the cation, and the protonated alcohol gives H+ back to water`() {
        val steps = mechanisms.first { it.id == "mech_hydration" }.steps
        fun atom(s: Int, id: String) = steps[s].frame.atoms.first { it.id == id }
        fun joined(s: Int, a: String, b: String) = steps[s].frame.bonds.any { setOf(it.a, it.b) == setOf(a, b) }
        assertEquals(6, steps.size)
        assertEquals("O⁺", atom(0, "oa").label)
        assertTrue(joined(0, "hx", "oa") && !joined(0, "hx", "c1"))
        assertEquals("C⁺", atom(2, "c2").label)
        assertTrue(joined(2, "hx", "c1") && !joined(2, "hx", "oa") && !joined(2, "c2", "ow"))
        assertEquals("O⁺", atom(4, "ow").label)
        assertTrue(joined(4, "c2", "ow") && joined(4, "ow", "hw1"))
        assertEquals("O⁺", atom(5, "oa").label)
        assertTrue(joined(5, "oa", "hw1") && !joined(5, "ow", "hw1") && joined(5, "c2", "ow"))
    }

    @Test
    fun `water, not bromide, opens the bromonium ion from the far side, and a second water takes the H+`() {
        val steps = mechanisms.first { it.id == "mech_halohydrin" }.steps
        fun atom(s: Int, id: String) = steps[s].frame.atoms.first { it.id == id }
        fun joined(s: Int, a: String, b: String) = steps[s].frame.bonds.any { setOf(it.a, it.b) == setOf(a, b) }
        assertEquals(6, steps.size)
        assertEquals("Br⁺", atom(2, "b1").label)
        assertEquals("Br⁻", atom(2, "b2").label)
        assertTrue(joined(2, "c1", "b1") && joined(2, "c2", "b1") && !joined(2, "c2", "ow"))
        assertEquals("O⁺", atom(4, "ow").label)
        assertTrue(joined(4, "c2", "ow") && !joined(4, "c2", "b1") && joined(4, "c1", "b1"))
        assertEquals("O⁺", atom(5, "oa").label)
        assertTrue(joined(5, "oa", "hw1") && !joined(5, "ow", "hw1"))
        // Br⁻ stays a spectator: it never bonds to anything.
        steps.drop(2).forEachIndexed { i, s -> assertTrue("step ${i + 3}", s.frame.bonds.none { "b2" in setOf(it.a, it.b) }) }
        // Anti: the bromine ends below the two carbons, the oxygen above them.
        assertTrue(atom(5, "b1").position.y < atom(5, "c1").position.y && atom(5, "ow").position.y > atom(5, "c2").position.y)
    }

    /**
     * QA #37 (q37-2) and QA #38 (q38-1, q38-2): the halohydrin card, seen from the front and with the camera
     * turned up to 20° to either side, hides no ball behind another and no forming or breaking bond behind a
     * ball. A pair scores its on-screen distance over the sum of the two ball radii; a ball in front of a dash
     * scores its distance to the dash over (its radius + 0.1 Å). From the front everything scores above 0.8;
     * from the side C, O and Br above 0.6 and the rest above 0.25 (v1.121.0 was down to 0.24).
     */
    @Test
    fun `seen from the front or up to 20 degrees aside, nothing on the halohydrin card hides behind a ball`() {
        val heavy = setOf("C", "O", "Br")
        mechanisms.first { it.id == "mech_halohydrin" }.steps.forEachIndexed { s, step ->
            val symbol = step.frame.atoms.associate { it.id to it.symbol }
            fun radius(id: String) = BallStick.ball(symbol.getValue(id))
            for (view in -20..20 step 5) {
                val t = Math.toRadians(view.toDouble())
                val p = step.frame.atoms.associate { a ->
                    val x = a.position.x * kotlin.math.cos(t) + a.position.z * kotlin.math.sin(t)
                    val z = -a.position.x * kotlin.math.sin(t) + a.position.z * kotlin.math.cos(t)
                    a.id to doubleArrayOf(x / OrganicReactions.SCALE, a.position.y.toDouble() / OrganicReactions.SCALE, z / OrganicReactions.SCALE)
                }
                fun need(vararg ids: String) = if (view == 0) 0.8 else if (ids.all { symbol[it] in heavy }) 0.6 else 0.25
                val ids = p.keys.toList()
                for (i in ids.indices) for (j in i + 1 until ids.size) {
                    val a = p.getValue(ids[i])
                    val b = p.getValue(ids[j])
                    val score = kotlin.math.hypot(a[0] - b[0], a[1] - b[1]) / (radius(ids[i]) + radius(ids[j]))
                    assertTrue("view $view step ${s + 1} ${ids[i]}/${ids[j]} ${"%.2f".format(score)}", score > need(ids[i], ids[j]))
                }
                step.frame.bonds.filter { it.mark == BondMark.FORMING || it.mark == BondMark.BREAK || it.mark == BondMark.BREAK_ONE }.forEach { bond ->
                    val a = p.getValue(bond.a)
                    val b = p.getValue(bond.b)
                    for (c in ids) {
                        if (c == bond.a || c == bond.b) continue
                        val q = p.getValue(c)
                        val dx = b[0] - a[0]
                        val dy = b[1] - a[1]
                        val k = (((q[0] - a[0]) * dx + (q[1] - a[1]) * dy) / (dx * dx + dy * dy)).coerceIn(0.0, 1.0)
                        if (q[2] <= a[2] + k * (b[2] - a[2])) continue
                        val score = kotlin.math.hypot(q[0] - a[0] - k * dx, q[1] - a[1] - k * dy) / (radius(c) + 0.1)
                        assertTrue("view $view step ${s + 1} $c over ${bond.a}-${bond.b} ${"%.2f".format(score)}", score > need(c))
                    }
                }
            }
        }
    }

    /**
     * QA #39 (q39-1): in step 4 of the halohydrin card the gold dashes of the forming O–C2 bond are not drawn over
     * any ball, in front of it or behind it, so they cannot be read as O joining C4. The water's own H atoms are
     * left out. Score as above: distance from the ball to the dash over (its radius + 0.1 Å). Above 1.3 from the
     * front, with room for the camera's perspective, and above 0.6 at 20° either way, where QA's side cameras look
     * from (v1.122.0: 0.37 front, 0.24 at 20°).
     */
    @Test
    fun `the forming O-C2 bond of the halohydrin card runs clear of every ball`() {
        val step = mechanisms.first { it.id == "mech_halohydrin" }.steps[3]
        assertTrue(step.frame.bonds.any { setOf(it.a, it.b) == setOf("c2", "ow") && it.mark == BondMark.FORMING })
        val symbol = step.frame.atoms.associate { it.id to it.symbol }
        for ((view, need) in listOf(0 to 1.3, -20 to 0.6, 20 to 0.6)) {
            val t = Math.toRadians(view.toDouble())
            val p = step.frame.atoms.associate { a ->
                val x = a.position.x * kotlin.math.cos(t) + a.position.z * kotlin.math.sin(t)
                a.id to doubleArrayOf(x / OrganicReactions.SCALE, a.position.y.toDouble() / OrganicReactions.SCALE)
            }
            val a = p.getValue("c2")
            val b = p.getValue("ow")
            val dx = b[0] - a[0]
            val dy = b[1] - a[1]
            for ((c, q) in p) {
                if (c in setOf("c2", "ow", "hw1", "hw2")) continue
                val k = (((q[0] - a[0]) * dx + (q[1] - a[1]) * dy) / (dx * dx + dy * dy)).coerceIn(0.0, 1.0)
                val score = kotlin.math.hypot(q[0] - a[0] - k * dx, q[1] - a[1] - k * dy) / (BallStick.ball(symbol.getValue(c)) + 0.1)
                assertTrue("view $view $c over the O-C2 dash ${"%.2f".format(score)}", score > need)
            }
        }
    }

    @Test
    fun `every step has the same atoms as the equation`() {
        mechanisms.forEach { r ->
            val ids = r.steps.first().frame.atoms.map { it.id }
            assertEquals(r.id, ids.size, ids.toSet().size)
            r.steps.forEach { step ->
                assertEquals(r.id, ids, step.frame.atoms.map { it.id })
                assertEquals(r.id, ChemicalFormula.side(r.reactants), drawn(step.frame))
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
                    // A ball marked Ph is a phenyl group: one bond, to the rest of the molecule.
                    val usual = if (a.label == "Ph") 1 else expected(a.symbol, charge(frame, a.id))
                    assertEquals("${r.id} step ${s + 1} ${a.id}", usual - if (radical) 1 else 0, bonds)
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
