package com.example.elementspace.p7c3a91e4.domain.usecase

import com.example.elementspace.p7c3a91e4.domain.model.CrystalField
import com.example.elementspace.p7c3a91e4.domain.model.FieldShape

/**
 * The d-orbital levels a complex's card draws, highest first (v1.112.0), after OpenStax Chemistry 2e §19.3.
 * Octahedral: eg over t2g, filled by [OctahedralField]. Tetrahedral: t2 over e, the other way round, and always high spin
 * ("all tetrahedral complexes are high spin"). Square planar: the four levels of the book's figure, from the top
 * dx²−y², dxy, dz² and dxz/dyz together; the book does not say how electrons fill them, so they are left empty.
 */
object SplitLevels {
    /** One level: its label as a letter and a subscript, its boxes, and the electrons in each box (null: drawn empty). */
    data class Level(val name: String, val sub: String, val boxes: Int, val electrons: List<Int>?)

    /**
     * What a screen reader says for one row of boxes (QA #32, q32-2): the label, then each box in turn, so that boxes
     * with the same arrows are all counted and empty boxes are not silent. A row drawn without electrons (square
     * planar) gives only the number of orbitals.
     */
    fun describe(level: Level, box: (Int) -> String, orbitals: (Int) -> String, separator: String, colon: String = ": "): String =
        level.name + level.sub + colon + (level.electrons?.joinToString(separator) { box(it) } ?: orbitals(level.boxes))

    // Tetrahedral, high spin: one electron in each orbital, e (0, 1) first, then pairing in the same order.
    private val TETRAHEDRAL = listOf(0, 1, 2, 3, 4, 0, 1, 2, 3, 4)

    fun levels(field: CrystalField): List<Level> =
        when (field.shape) {
            FieldShape.OCTAHEDRAL -> OctahedralField.fill(field).let { listOf(Level("e", "g", 2, it.eg), Level("t", "2g", 3, it.t2g)) }
            FieldShape.TETRAHEDRAL -> {
                require(field.dElectrons in 0..10) { "d electrons: ${field.dElectrons}" }
                val counts = IntArray(5)
                TETRAHEDRAL.take(field.dElectrons).forEach { counts[it]++ }
                listOf(Level("t", "2", 3, counts.drop(2)), Level("e", "", 2, counts.take(2)))
            }
            FieldShape.SQUARE_PLANAR -> listOf(Level("d", "x²−y²", 1, null), Level("d", "xy", 1, null), Level("d", "z²", 1, null), Level("d", "xz, yz", 2, null))
        }

    /** Unpaired electrons, or null when the card leaves the boxes empty. */
    fun unpaired(field: CrystalField): Int? = levels(field).map { it.electrons ?: return null }.flatten().count { it == 1 }
}
