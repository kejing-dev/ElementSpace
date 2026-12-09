package com.example.elementspace.p7c3a91e4.domain.usecase

import com.example.elementspace.p7c3a91e4.domain.model.MolAtom
import com.example.elementspace.p7c3a91e4.domain.model.Vec3
import kotlin.math.abs

/**
 * Where the name of a molecule's functional group goes in the 3D picture (ångström, the molecule's own frame).
 *
 * It used to sit 1.35 Å out from the middle of the marked atoms, whatever was there. On imidazole, guanine, thymine
 * and cytosine that is in among the ring atoms, which covered part of the name (QA #12). Since v1.84.0 the name is a
 * rectangle that must keep clear of every atom as seen from the front:
 * - beside the group, moved out from the molecule's middle until the rectangle is clear, when that is near enough;
 * - otherwise (marked atoms spread round the middle, a long name, or [under] asked for) below the lowest atom.
 */
object GroupLabelAnchor {
    /** Height of the name in the scene; MoleculeScene draws it at this size. */
    const val HEIGHT = 0.34f

    /** Marked atoms whose middle is closer than this to the molecule's middle have no "outside" direction. */
    private const val CENTRED = 0.6f
    private const val NEAREST = 1.35f
    private const val FARTHEST = 3.2f
    private const val STEP = 0.15f
    /** Below the lowest atom centre. The picture opens tilted and the name is lifted towards the viewer, which raises it on screen: 0.95 still touched the lowest H of guanine. */
    const val BELOW = 1.4f
    /** A ball with its gold halo, as far as the name is concerned. */
    private const val ATOM = 0.56f

    /** Half the width of [text] drawn [HEIGHT] high: full-width characters are square, the others about half that, plus the tag's padding. */
    fun halfWidth(text: String): Float = (text.sumOf { if (it.code > 0x2E7F) 1.0 else 0.55 }.toFloat() * HEIGHT + HEIGHT) / 2f

    /** Whether a name centred on [at] is clear of every atom, looking along z. */
    fun clear(at: Vec3, halfWidth: Float, atoms: List<MolAtom>): Boolean =
        atoms.none { abs(it.position.x - at.x) < halfWidth + ATOM && abs(it.position.y - at.y) < HEIGHT / 2f + ATOM }

    fun of(atoms: List<MolAtom>, halfWidth: Float = 0f, under: Boolean = false): Vec3? {
        val marked = atoms.filter { it.group }
        if (marked.isEmpty()) return null
        val centre = atoms.fold(Vec3.ZERO) { acc, a -> acc + a.position } * (1f / atoms.size)
        val below = Vec3(centre.x, atoms.minOf { it.position.y } - BELOW, centre.z)
        val at = marked.fold(Vec3.ZERO) { acc, a -> acc + a.position } * (1f / marked.size)
        val out = at - centre
        if (under || out.length() < CENTRED) return below
        val dir = MoleculeBuilder.norm(out)
        var reach = NEAREST
        while (reach <= FARTHEST) {
            val candidate = at + dir * reach
            if (clear(candidate, halfWidth, atoms)) return candidate
            reach += STEP
        }
        return below
    }
}
