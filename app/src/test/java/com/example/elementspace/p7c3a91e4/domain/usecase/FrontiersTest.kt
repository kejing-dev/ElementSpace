package com.example.elementspace.p7c3a91e4.domain.usecase

import com.example.elementspace.p7c3a91e4.data.repository.Frontiers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FrontiersTest {
    @Test
    fun `eighty-eight topics with unique ids, both languages and at least one paper with a DOI`() {
        assertEquals(88, Frontiers.ALL.size)
        assertEquals(88, Frontiers.ALL.map { it.id }.toSet().size)
        val dois = Frontiers.ALL.flatMap { it.papers }.map { it.doi }
        assertEquals("a paper is cited twice", dois.size, dois.toSet().size)
        Frontiers.ALL.forEach { t ->
            (listOf(t.title, t.tagline, t.what, t.why, t.open) + listOfNotNull(t.prize)).forEach { assertTrue(t.id, it.zh.isNotBlank() && it.en.isNotBlank()) }
            assertTrue(t.id, t.papers.isNotEmpty())
            t.papers.forEach { p ->
                assertTrue("${t.id} ${p.doi}", p.doi.matches(Regex("10\\.\\d{4,9}/\\S+")))
                assertTrue("${t.id} ${p.year}", p.year in 1960..2026 && p.authors.isNotBlank() && p.title.length > 10 && p.journal.isNotBlank())
            }
            // The title names the topic before a colon: the list shows only that part.
            assertTrue(t.id, t.title.zh.contains("：") && t.title.en.contains(":"))
        }
    }

    @Test
    fun `every topic names real elements, and an element finds its topics`() {
        Frontiers.ALL.forEach { t -> assertTrue(t.id, t.elements.isNotEmpty() && t.elements.all { it in 1..118 } && t.elements.size == t.elements.toSet().size) }
        assertTrue(Frontiers.forElement(30).any { it.id == "mof" })
        assertTrue(Frontiers.forElement(6).size >= 5)
        // An element with no topic (beryllium was the example until v1.98.0 gave it one).
        assertTrue(Frontiers.forElement(87).isEmpty())
        assertEquals("perovskite", Frontiers.topic("perovskite")?.id)
        // v1.84.0: elements that had no topic before.
        listOf(90 to "nuclear_clock", 61 to "promethium", 97 to "berkelocene", 66 to "single_molecule_magnets").forEach { (z, id) -> assertTrue(id, Frontiers.forElement(z).any { it.id == id }) }
        // v1.91.0: sulphur's battery topic.
        assertTrue(Frontiers.forElement(16).any { it.id == "lithium_sulfur" })
        // v1.92.0: seven topics chosen for elements that had none.
        listOf(71 to "radioligand", 89 to "radioligand", 60 to "neodymium_magnet", 83 to "bismuth_decay", 2 to "helium_compound", 80 to "mercury_relativity", 99 to "einsteinium", 14 to "silicon_anode")
            .forEach { (z, id) -> assertTrue(id, Frontiers.forElement(z).any { it.id == id }) }
        // v1.95.0: nine more, for arsenic, zirconium, krypton, xenon, antimony and tellurium, rubidium, vanadium, niobium and potassium.
        listOf(
            33 to "arsenic_leukemia", 40 to "zirconium_mof", 36 to "krypton_dating", 54 to "xenon_mri", 51 to "phase_change_memory", 52 to "phase_change_memory",
            37 to "rubidium_perovskite", 23 to "vanadium_nitrogenase", 41 to "lithium_niobate", 19 to "potassium_channel",
        ).forEach { (z, id) -> assertTrue(id, Frontiers.forElement(z).any { it.id == id }) }
        // v1.98.0: five more, so that every element up to barium has a topic.
        listOf(4 to "diberyllocene", 21 to "scandium_ferroelectric", 35 to "bromine_essential", 43 to "technetium_cyclotron", 45 to "rhodium_alkane_borylation")
            .forEach { (z, id) -> assertTrue(id, Frontiers.forElement(z).any { it.id == id }) }
        (1..56).forEach { z -> assertTrue("element $z", Frontiers.forElement(z).isNotEmpty()) }
        // v1.100.0: eight for elements after barium that had none.
        listOf(
            58 to "lanthanide_enzyme", 59 to "lanthanide_enzyme", 64 to "gadolinium_brain", 72 to "hafnia_ferroelectric", 70 to "ytterbium_clock",
            62 to "samarium_ammonia", 73 to "tantalum_weyl", 63 to "europium_spin_coherence", 74 to "tungsten_ditelluride",
        ).forEach { (z, id) -> assertTrue(id, Frontiers.forElement(z).any { it.id == id }) }
    }
}
