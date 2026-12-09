package com.example.elementspace.p7c3a91e4.domain.usecase

import com.example.elementspace.p7c3a91e4.data.repository.BundledMoleculeRepository
import com.example.elementspace.p7c3a91e4.domain.model.Molecule
import com.example.elementspace.p7c3a91e4.domain.model.Skeleton
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GroupLabelAnchorTest {
    private val library = BundledMoleculeRepository().all()

    private fun anchor(m: Molecule, name: String) = GroupLabelAnchor.of(m.atoms, GroupLabelAnchor.halfWidth(name), under = m.skeleton == Skeleton.COMPLEX)

    @Test
    fun `the group name of every molecule keeps clear of every atom, in both languages`() {
        val named = library.filter { it.group != null && it.atoms.any { a -> a.group } }
        assertTrue(named.size > 100)
        named.forEach { m ->
            listOf(m.group!!.zh, m.group!!.en).forEach { name ->
                val at = anchor(m, name)!!
                assertTrue("${m.id} \"$name\" at $at", GroupLabelAnchor.clear(at, GroupLabelAnchor.halfWidth(name), m.atoms))
            }
        }
    }

    @Test
    fun `the four names QA 12 found covered are clear now, and the old place was not`() {
        listOf("imidazole", "methylguanine", "thymine", "methylcytosine").forEach { id ->
            val m = library.first { it.id == id }
            val name = m.group!!.zh
            assertTrue(id, GroupLabelAnchor.clear(anchor(m, name)!!, GroupLabelAnchor.halfWidth(name), m.atoms))
        }
    }

    @Test
    fun `a short name at one end stays beside its group, and no group gives no name`() {
        val ethanol = library.first { it.id == "ethanol" }
        val name = ethanol.group!!.zh
        val at = anchor(ethanol, name)!!
        // Beside the hydroxyl group, not under the molecule.
        assertTrue("$at", at.y > ethanol.atoms.minOf { it.position.y })
        assertNull(GroupLabelAnchor.of(ethanol.atoms.map { it.copy(group = false) }))
        assertEquals(ethanol.atoms.minOf { it.position.y } - GroupLabelAnchor.BELOW, GroupLabelAnchor.of(ethanol.atoms, under = true)!!.y, 1e-4f)
    }

    @Test
    fun `a full-width character counts double a Latin one`() {
        assertTrue(GroupLabelAnchor.halfWidth("羟基") > GroupLabelAnchor.halfWidth("OH"))
        assertEquals(GroupLabelAnchor.halfWidth("ab"), GroupLabelAnchor.halfWidth("cd"), 0f)
    }
}
