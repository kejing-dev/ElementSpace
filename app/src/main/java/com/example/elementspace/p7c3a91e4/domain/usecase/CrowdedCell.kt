package com.example.elementspace.p7c3a91e4.domain.usecase

import com.example.elementspace.p7c3a91e4.domain.model.Molecule

/**
 * Unit cells with very many atoms (La₂CuO₄ 98, spinel 71: "crowded", QA #12) are drawn with smaller balls and start
 * a little enlarged, so that more of the space between the atoms shows (v1.84.0). Only the ball-and-stick picture of
 * a single cell; molecules and the space-filling picture are untouched.
 */
object CrowdedCell {
    const val ATOMS = 60
    /** Ball radius factor of a crowded cell. */
    const val BALL = 0.8f
    /** Zoom a crowded cell opens with. The scene is fitted with space-filling radii, so this stays inside the Volume. */
    const val ZOOM = 1.2f

    fun isCrowded(m: Molecule): Boolean = m.outline.isNotEmpty() && m.atoms.size >= ATOMS

    fun ball(m: Molecule): Float = if (isCrowded(m)) BALL else 1f

    fun startZoom(shown: List<Molecule>): Float = if (shown.size == 1 && isCrowded(shown[0])) ZOOM else 1f
}
