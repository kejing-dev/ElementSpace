package com.example.elementspace.p7c3a91e4.domain.usecase

import org.junit.Assert.assertEquals
import org.junit.Test

/** v1.115.0: the diagrams give the bond orders, configurations and unpaired electrons of OpenStax Chemistry 2e §8.4. */
class MolecularOrbitalsTest {
    private fun d(id: String) = MolecularOrbitals.DIAGRAMS.getValue(id)

    // Written like Table 8.3, with the star before the subscript as the card shows it.
    private fun configuration(id: String): String {
        val diagram = d(id)
        val filled = MolecularOrbitals.fill(diagram)
        return diagram.levels.indices.filter { filled[it].sum() > 0 }
            .joinToString("") { val o = diagram.levels[it]; "(" + o.name + (if (o.antibonding) "*" else "") + o.sub + ")" + filled[it].sum() }
    }

    @Test
    fun `bond orders are those of the book`() {
        assertEquals(1f, MolecularOrbitals.bondOrder(d("h2")))
        assertEquals(3f, MolecularOrbitals.bondOrder(d("n2")))
        assertEquals(2f, MolecularOrbitals.bondOrder(d("o2")))
        assertEquals(1f, MolecularOrbitals.bondOrder(d("f2")))
    }

    @Test
    fun `configurations follow Table 8_3, with s-p mixing only in N2`() {
        assertEquals("(σ1s)2", configuration("h2"))
        assertEquals("(σ2s)2(σ*2s)2(π2p)4(σ2p)2", configuration("n2"))
        assertEquals("(σ2s)2(σ*2s)2(σ2p)2(π2p)4(π*2p)2", configuration("o2"))
        assertEquals("(σ2s)2(σ*2s)2(σ2p)2(π2p)4(π*2p)4", configuration("f2"))
    }

    @Test
    fun `only O2 has unpaired electrons, two of them in the pi star orbitals`() {
        assertEquals(mapOf("h2" to 0, "n2" to 0, "o2" to 2, "f2" to 0), MolecularOrbitals.DIAGRAMS.mapValues { MolecularOrbitals.unpaired(it.value) })
        val o2 = d("o2")
        val star = o2.levels.indexOfFirst { it.name == "π" && it.antibonding }
        assertEquals(listOf(1, 1), MolecularOrbitals.fill(o2)[star])
    }

    @Test
    fun `every diagram is for a molecule in the library`() {
        val ids = com.example.elementspace.p7c3a91e4.data.repository.InorganicMolecules.ALL.map { it.id }.toSet()
        MolecularOrbitals.DIAGRAMS.keys.forEach { assertEquals(it, true, it in ids) }
    }
}
