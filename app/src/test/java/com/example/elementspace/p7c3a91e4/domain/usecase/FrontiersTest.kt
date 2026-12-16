package com.example.elementspace.p7c3a91e4.domain.usecase

import com.example.elementspace.p7c3a91e4.data.repository.Frontiers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FrontiersTest {
    @Test
    fun `a hundred and twenty-two topics with unique ids, both languages and at least one paper with a DOI`() {
        assertEquals(122, Frontiers.ALL.size)
        assertEquals(122, Frontiers.ALL.map { it.id }.toSet().size)
        // v1.116.0: water from air (MOF-801, zirconium), CO2 from air (COF-999), an 8_19 knot (iron) and a carbon nanobelt (nickel).
        assertTrue(Frontiers.forElement(40).any { it.id == "water_harvesting" } && Frontiers.forElement(7).any { it.id == "cof_co2_capture" })
        assertTrue(Frontiers.forElement(26).any { it.id == "molecular_knot" } && Frontiers.forElement(28).any { it.id == "carbon_nanobelt" })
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
        // No element is without a topic since v1.102.0 (beryllium was the example until v1.98.0, francium until v1.101.0, 109 until v1.102.0).
        assertTrue(Frontiers.forElement(0).isEmpty() && Frontiers.forElement(119).isEmpty())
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
        // v1.102.0: one topic for 109, 110 and 111 (two abstracts from the publisher's pages, one title).
        listOf(109, 110, 111).forEach { z -> assertTrue("element $z", Frontiers.forElement(z).any { it.id == "elements_109_to_111" }) }
        // v1.101.0, third batch: nine more; after it only 109, 110 and 111 had no topic.
        listOf(
            87 to "francium_charge_radii", 95 to "americium_covalency", 100 to "fermium_charge_radii", 101 to "heavy_actinide_ionization",
            104 to "rutherfordium_fluoride", 105 to "dubnium_oxychloride", 107 to "bohrium_oxychloride",
            113 to "nihonium_moscovium_adsorption", 115 to "nihonium_moscovium_adsorption", 116 to "livermorium_titanium_beam",
        ).forEach { (z, id) -> assertTrue(id, Frontiers.forElement(z).any { it.id == id }) }
        assertEquals(emptyList<Int>(), (1..118).filter { Frontiers.forElement(it).isEmpty() })
        // v1.106.0: hexanitrogen, made from silver azide and chlorine or bromine.
        listOf(7, 47, 17, 35).forEach { z -> assertTrue("element $z", Frontiers.forElement(z).any { it.id == "hexanitrogen" }) }
        // v1.101.0, second batch: ten more; copernicium's topic names radon and flerovium as well, hassium's names curium (its target).
        listOf(
            81 to "thallium_topological_insulator", 84 to "polonium_simple_cubic", 91 to "protactinium_peroxo_cluster", 93 to "neptunium_organometallic",
            102 to "nobelium_laser_spectroscopy", 103 to "lawrencium_ionization", 106 to "seaborgium_carbonyl", 108 to "hassium_tetroxide",
            96 to "hassium_tetroxide", 112 to "copernicium_adsorption", 86 to "copernicium_adsorption", 114 to "copernicium_adsorption", 117 to "tennessine_synthesis",
        ).forEach { (z, id) -> assertTrue(id, Frontiers.forElement(z).any { it.id == id }) }
        // v1.101.0: nine more; astatine's topic names element 117 as well.
        listOf(
            65 to "terbium_single_molecule_magnet", 67 to "holmium_single_atom_bit", 68 to "erbium_condensate", 69 to "thulium_photon_avalanche",
            75 to "rhenium_diboride", 76 to "osmium_diboride", 85 to "astatine_ionization", 117 to "astatine_ionization",
            88 to "radium_monofluoride", 94 to "plutonium_superconductor",
        ).forEach { (z, id) -> assertTrue(id, Frontiers.forElement(z).any { it.id == id }) }
        // v1.100.0: eight for elements after barium that had none.
        listOf(
            58 to "lanthanide_enzyme", 59 to "lanthanide_enzyme", 64 to "gadolinium_brain", 72 to "hafnia_ferroelectric", 70 to "ytterbium_clock",
            62 to "samarium_ammonia", 73 to "tantalum_weyl", 63 to "europium_spin_coherence", 74 to "tungsten_ditelluride",
        ).forEach { (z, id) -> assertTrue(id, Frontiers.forElement(z).any { it.id == id }) }
    }
}
