package com.example.elementspace.p7c3a91e4.domain.usecase

import com.example.elementspace.p7c3a91e4.data.repository.BundledElementRepository
import com.example.elementspace.p7c3a91e4.data.repository.BundledReactionRepository
import com.example.elementspace.p7c3a91e4.data.repository.ElementReactions
import com.example.elementspace.p7c3a91e4.ui.molecule.components.BallStick
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class ElementReactionsTest {
    private val repo = BundledReactionRepository()

    @Test
    fun `every element has a reaction or says why it has none`() {
        BundledElementRepository().elements().forEach { e ->
            val has = repo.forSymbol(e.symbol).isNotEmpty()
            val note = ElementReactions.NOTES[e.symbol]
            assertTrue("${e.symbol}: reactions or a note", has || note != null)
            assertTrue("${e.symbol}: not both", !(has && note != null))
        }
    }

    @Test
    fun `ids are unique across the library`() {
        val ids = repo.all().map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun `auto frames keep every atom and match the equation`() {
        ElementReactions.ALL.forEach { r ->
            val counts = ChemicalFormula.side(r.reactants)
            r.steps.forEach { step ->
                val drawn = step.frame.atoms.groupingBy { it.symbol }.eachCount()
                assertEquals(r.id, counts, drawn)
            }
            val ids = r.steps.map { s -> s.frame.atoms.map { it.id }.toSet() }.distinct()
            assertEquals(r.id, 1, ids.size)
        }
    }

    @Test
    fun `auto pictures fit the Volume and atoms do not overlap`() {
        ElementReactions.ALL.forEach { r ->
            r.steps.forEachIndexed { k, step ->
                val f = step.frame
                f.atoms.forEach { a ->
                    val reach = BallStick.ball(a.symbol) * f.atomScale * f.ballScale
                    assertTrue("${r.id} ${a.id}", abs(a.position.x) + reach < 0.75f && abs(a.position.y) + reach < 0.95f)
                }
                for (i in f.atoms.indices) for (j in i + 1 until f.atoms.size) {
                    val a = f.atoms[i]
                    val b = f.atoms[j]
                    val gap = a.position.distanceTo(b.position) - (BallStick.ball(a.symbol) + BallStick.ball(b.symbol)) * f.atomScale * f.ballScale
                    assertTrue("${r.id} step ${k + 1} ${a.symbol}${a.id}/${b.symbol}${b.id} gap $gap", gap > -1e-4f)
                }
            }
        }
    }

    @Test
    fun `an ion written outside the brackets ends outside the coordination shell`() {
        // QA q14-2: the two Cl of [Ni(NH3)6]Cl2 stood inside the octahedron, the outer Fe of KFe[Fe(CN)6] between two cyanides.
        fun check(id: String, metal: String, shell: Set<String>, outer: Set<String>) {
            val frame = ElementReactions.ALL.first { it.id == id }.steps.last().frame
            val bonded = HashSet<String>()
            frame.bonds.forEach { bonded += it.a; bonded += it.b }
            // The complex: the metal that has bonds, and every atom tied to it through bonds.
            val centre = frame.atoms.first { it.symbol == metal && it.id in bonded }
            val group = HashSet<String>().apply { add(centre.id) }
            var grew = true
            while (grew) {
                grew = false
                frame.bonds.forEach { b -> if ((b.a in group) != (b.b in group)) { group += b.a; group += b.b; grew = true } }
            }
            val ligands = frame.atoms.filter { it.id in group && it.id != centre.id }
            assertTrue(id, ligands.isNotEmpty() && ligands.all { it.symbol in shell })
            val reach = ligands.maxOf { (it.position - centre.position).length() }
            val nearest = frame.atoms.filter { it.id !in group && it.symbol in outer }.minOf { (it.position - centre.position).length() }
            assertTrue("$id: an outer ion at $nearest, the shell reaches $reach", nearest > reach)
        }
        check("ni_7", "Ni", setOf("N", "H"), setOf("Cl"))
        check("fe_18", "Fe", setOf("C", "N"), setOf("Fe", "K"))
        check("fe_19", "Fe", setOf("C", "N"), setOf("Fe", "K"))
    }
}
