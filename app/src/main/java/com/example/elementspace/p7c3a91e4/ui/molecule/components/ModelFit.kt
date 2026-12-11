package com.example.elementspace.p7c3a91e4.ui.molecule.components

import com.example.elementspace.p7c3a91e4.domain.model.Molecule
import com.example.elementspace.p7c3a91e4.domain.model.Vec3
import com.example.elementspace.p7c3a91e4.domain.usecase.GroupLabelAnchor
import com.example.elementspace.p7c3a91e4.domain.usecase.MoleculeBuilder
import kotlin.math.max

/** How large the molecules of one Volume are drawn (out of MoleculeScene since v1.85.0, so that a test can ask). */
object ModelFit {
    /** The farthest atom, with its space-filling ball, reaches this far from the middle, scene units. */
    const val REACH = 0.72f

    /** Scene units per ångström. Any rotation of a molecule stays inside its own radius, so what must fit is offset + radius. */
    fun scale(placed: List<Pair<Molecule, Vec3>>): Float {
        val extent = placed.maxOf { (m, offset) -> offset.length() + m.atoms.maxOf { it.position.length() + BallStick.fill(it.symbol) } }
        return REACH / max(extent, 1f)
    }
}

/** Where the value of each bond angle of a molecule is written (out of MoleculeScene since v1.85.0: the name of a functional group has to keep clear of them). */
object AngleTags {
    const val HEIGHT = 0.3f
    private const val OUT = 1.4f
    const val ARC = 0.55f

    /** Beyond the middle of the arc. [least]: the least height of text in the scene, ångström. */
    fun of(m: Molecule, least: Float = 0f): List<Pair<BondAngleTag, GroupLabelAnchor.Tag>> = m.angles.map { angle ->
        val at = m.atoms[angle.at].position
        val beads = BallStick.arc(at, m.atoms[angle.a].position, m.atoms[angle.b].position, radius = ARC)
        val mid = beads[beads.size / 2] - at
        val dir = if (mid.length() < 1e-3f) Vec3(0f, 1f, 0f) else MoleculeBuilder.norm(mid)
        val tall = max(HEIGHT, least)
        BondAngleTag(angle.label, beads) to GroupLabelAnchor.Tag(at + dir * OUT, GroupLabelAnchor.halfWidth(angle.label, tall), tall)
    }
}

class BondAngleTag(val label: String, val beads: List<Vec3>)
