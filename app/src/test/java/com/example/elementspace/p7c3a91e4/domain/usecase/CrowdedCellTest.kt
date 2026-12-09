package com.example.elementspace.p7c3a91e4.domain.usecase

import com.example.elementspace.p7c3a91e4.data.repository.BundledMoleculeRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CrowdedCellTest {
    private val library = BundledMoleculeRepository().all()

    private fun of(id: String) = library.first { it.id == id }

    @Test
    fun `the cells QA called crowded are drawn smaller and start enlarged, molecules are not`() {
        listOf("la2cuo4", "mgal2o4").forEach { id ->
            assertTrue(id, CrowdedCell.isCrowded(of(id)))
            assertEquals(CrowdedCell.BALL, CrowdedCell.ball(of(id)), 0f)
            assertEquals(CrowdedCell.ZOOM, CrowdedCell.startZoom(listOf(of(id))), 0f)
        }
        // A small cell, and a large molecule that is not a cell.
        listOf("nacl", "oleic").forEach { id ->
            assertFalse(id, CrowdedCell.isCrowded(of(id)))
            assertEquals(1f, CrowdedCell.ball(of(id)), 0f)
            assertEquals(1f, CrowdedCell.startZoom(listOf(of(id))), 0f)
        }
        // Two side by side keep the plain zoom: the pair is fitted as one picture.
        assertEquals(1f, CrowdedCell.startZoom(listOf(of("la2cuo4"), of("mgal2o4"))), 0f)
    }

    @Test
    fun `an enlarged crowded cell still fits the Volume`() {
        // MoleculeScene fits position + space-filling radius (at most 2.2 Å here) into 0.72 of the scene radius.
        library.filter { CrowdedCell.isCrowded(it) }.also { assertTrue(it.size >= 10) }.forEach { m ->
            val reach = m.atoms.maxOf { it.position.length() }
            val fitted = 0.72f / (reach + 1.2f) * CrowdedCell.ZOOM
            assertTrue("${m.id} ${fitted * (reach + 0.5f)}", fitted * (reach + 0.5f) <= 0.9f)
        }
    }
}
