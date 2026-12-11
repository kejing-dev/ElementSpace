package com.example.elementspace.p7c3a91e4.domain.usecase

import com.example.elementspace.p7c3a91e4.data.repository.Frontiers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FrontiersTest {
    @Test
    fun `fifty-nine topics with unique ids, both languages and at least one paper with a DOI`() {
        assertEquals(59, Frontiers.ALL.size)
        assertEquals(59, Frontiers.ALL.map { it.id }.toSet().size)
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
        assertTrue(Frontiers.forElement(2).isEmpty())
        assertEquals("perovskite", Frontiers.topic("perovskite")?.id)
        // v1.84.0: elements that had no topic before.
        listOf(90 to "nuclear_clock", 61 to "promethium", 97 to "berkelocene", 66 to "single_molecule_magnets").forEach { (z, id) -> assertTrue(id, Frontiers.forElement(z).any { it.id == id }) }
        // v1.91.0: sulphur's battery topic.
        assertTrue(Frontiers.forElement(16).any { it.id == "lithium_sulfur" })
    }
}
