package com.example.elementspace.p7c3a91e4.domain.usecase

import com.example.elementspace.p7c3a91e4.domain.model.MolAtom
import com.example.elementspace.p7c3a91e4.domain.model.Vec3
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Where the name of a molecule's functional group goes in the 3D picture (ångström, the molecule's own frame).
 *
 * It used to sit 1.35 Å out from the middle of the marked atoms, whatever was there. On imidazole, guanine, thymine
 * and cytosine that is in among the ring atoms, which covered part of the name (QA #12). Since v1.84.0 the name is a
 * rectangle that must keep clear of every atom as seen from the front:
 * - beside the group, moved out from the molecule's middle until the rectangle is clear, when that is near enough;
 * - otherwise (marked atoms spread round the middle, a long name, or [under] asked for) below the lowest atom.
 *
 * v1.85.0 (QA q13-2): the name must also end short of the side card, which stands to the right of the Volume. The
 * English name of thiosulfate's outer sulfur ran under it and read "The outer su". A place beside the group counts
 * only if the name ends before [RIGHT]; under the molecule the name is moved left as far as it has to be.
 */
object GroupLabelAnchor {
    /** Height of the name in the scene, ångström, on a molecule drawn large enough. */
    const val HEIGHT = 0.34f

    /**
     * Height of the name on a molecule drawn at [scale] scene units per ångström; MoleculeScene draws it at this size.
     * v1.85.0: no smaller than the least size of a letter in 3D ([AtomLetter.LEAST]). On capsaicin, penicillin G and
     * oleic acid, which are drawn small to fit, the name used to be about 0.3° high (QA round 13).
     */
    fun height(scale: Float): Float = kotlin.math.max(HEIGHT, AtomLetter.LEAST / scale)

    /** Marked atoms whose middle is closer than this to the molecule's middle have no "outside" direction. */
    private const val CENTRED = 0.6f
    private const val NEAREST = 1.35f
    private const val FARTHEST = 3.2f
    private const val STEP = 0.15f
    /** Below the lowest atom as it is seen when the Volume opens: the ball with its halo, half the name's height, and air. */
    const val BELOW = 1.0f
    /** A ball with its gold halo, as far as the name is concerned, when the caller does not say how large each one is drawn. */
    private const val ATOM = 0.56f
    /** Air between the lowest ball or halo and the top of a name under the molecule. */
    private const val AIR = BELOW - ATOM - HEIGHT / 2f

    /**
     * How far each atom reaches as far as the name is concerned (v1.94.0, QA q14-1). The fixed [ATOM] was smaller than
     * the gold halo of a chlorine (0.44 × 1.55 = 0.68 Å), so under [CoCl₄]²⁻ the halo of the lowest Cl lay over the top
     * half of "配位键 Cl→Co" and "Co" read as "C6". [radii], when given, are what is drawn (the halo for a marked atom,
     * the ball for the others); an atom never counts as smaller than [ATOM].
     */
    private fun reach(count: Int, radii: List<Float>?): List<Float> = List(count) { kotlin.math.max(ATOM, radii?.getOrNull(it) ?: ATOM) }

    /** How the molecule is turned when its Volume opens: about y, then about x (MoleculeSceneView starts there). */
    const val OPEN_YAW = 0.6f
    const val OPEN_PITCH = 0.35f

    /** Scene units from the middle of the Volume to where a name must end: the side card starts at 0.8, and a name is drawn nearer the viewer than the atoms, so it looks a little further out than it is. */
    const val RIGHT = 0.68f

    /**
     * [p] as it is seen when the Volume opens: x to the right, y up, z towards the viewer. Since v1.85.0 the name is
     * placed in this view, not in the molecule's own frame: with the tilt, the atom that looks lowest is often not the
     * one with the least y, and a name put under that one was partly covered on the larger ions (QA round 13).
     */
    fun seen(p: Vec3): Vec3 {
        val x = p.x * cos(OPEN_YAW) + p.z * sin(OPEN_YAW)
        val z = -p.x * sin(OPEN_YAW) + p.z * cos(OPEN_YAW)
        return Vec3(x, p.y * cos(OPEN_PITCH) - z * sin(OPEN_PITCH), p.y * sin(OPEN_PITCH) + z * cos(OPEN_PITCH))
    }

    /** The point of the molecule's own frame that is seen at [q]: [seen] undone. */
    fun unseen(q: Vec3): Vec3 {
        val y = q.y * cos(OPEN_PITCH) + q.z * sin(OPEN_PITCH)
        val z = -q.y * sin(OPEN_PITCH) + q.z * cos(OPEN_PITCH)
        return Vec3(q.x * cos(OPEN_YAW) - z * sin(OPEN_YAW), y, q.x * sin(OPEN_YAW) + z * cos(OPEN_YAW))
    }

    /** How far right of the middle of the picture [p] is seen when the Volume opens. */
    fun seenX(p: Vec3): Float = seen(p).x

    /** Scene units from the middle of the Volume to where a name may start on the left: the Volume itself ends at 1.09 and cuts off what is beyond. */
    const val LEFT = 1.0f

    /** The room a name has to the left of a molecule drawn at [scale], its middle [offsetX] ångström right of the Volume's. */
    fun roomLeft(scale: Float, offsetX: Float = 0f): Float = LEFT / scale + offsetX

    /** The room a name has to the right of a molecule drawn at [scale] scene units per ångström, its middle [offsetX] ångström right of the Volume's. */
    fun room(scale: Float, offsetX: Float = 0f): Float = RIGHT / scale - offsetX

    /** Half the width of [text] drawn [height] high: full-width characters are square, the others about half that, plus the tag's padding. */
    fun halfWidth(text: String, height: Float = HEIGHT): Float = (text.sumOf { if (it.code > 0x2E7F) 1.0 else 0.55 }.toFloat() * height + height) / 2f

    /** Whether a name centred on [at] (the molecule's own frame) is clear of every atom, as the Volume opens. */
    fun clear(at: Vec3, halfWidth: Float, atoms: List<MolAtom>, height: Float = HEIGHT, tags: List<Tag> = emptyList(), radii: List<Float>? = null): Boolean =
        clearSeen(seen(at), halfWidth, atoms.map { seen(it.position) }, height, tags.map { Tag(seen(it.at), it.halfWidth, it.height) }, reach(atoms.size, radii))

    /**
     * Another tag drawn in the same scene (the value of a bond angle), in the molecule's own frame. v1.85.0: the name
     * of a group keeps clear of these too; the Chinese name of thiosulfate's outer sulfur lay half under "108.5°".
     */
    class Tag(val at: Vec3, val halfWidth: Float, val height: Float)

    /** Room left between two tags, ångström: a tag is drawn nearer the viewer than its anchor, which moves it a little on screen. */
    private const val TAG_GAP = 0.6f

    private fun clearSeen(at: Vec3, halfWidth: Float, atoms: List<Vec3>, height: Float, tags: List<Tag>, reach: List<Float>): Boolean =
        atoms.indices.none { abs(atoms[it].x - at.x) < halfWidth + reach[it] && abs(atoms[it].y - at.y) < height / 2f + reach[it] } &&
            tags.none { abs(it.at.x - at.x) < halfWidth + it.halfWidth + TAG_GAP && abs(it.at.y - at.y) < (height + it.height) / 2f + TAG_GAP }

    /** [room] and [roomLeft]: how far right and left of the molecule's middle the name may reach in the opening view, ångström; [height]: how high the name is drawn; [tags]: what else is written in the scene. The answer is in the molecule's own frame. */
    fun of(atoms: List<MolAtom>, halfWidth: Float = 0f, under: Boolean = false, room: Float = Float.MAX_VALUE, height: Float = HEIGHT, roomLeft: Float = Float.MAX_VALUE, tags: List<Tag> = emptyList(), radii: List<Float>? = null): Vec3? {
        val marked = atoms.filter { it.group }
        if (marked.isEmpty()) return null
        // Everything below is in the opening view.
        val points = atoms.map { seen(it.position) }
        val centre = points.fold(Vec3.ZERO) { acc, a -> acc + a } * (1f / points.size)
        val edges = reach(atoms.size, radii)
        // v1.94.0 (QA q14-1): under the lowest edge of a ball or halo, not a fixed distance under the lowest centre; and no
        // further from the viewer than that atom, so that the two are seen at the same scale (the Cl that hangs lowest in
        // [CoCl₄]²⁻ is also the nearest one, and looked larger than the name's place allowed for).
        val lowest = points.indices.minByOrNull { points[it].y - edges[it] }!!
        val under0 = Vec3(centre.x, points[lowest].y - edges[lowest] - AIR - height / 2f, kotlin.math.max(centre.z, points[lowest].z))
        // Under the molecule nothing is in the way, so the name just moves sideways until it ends in time; the right-hand
        // limit (the card) wins over the left-hand one for a name too long for both.
        val x = minOf(maxOf(under0.x, halfWidth - roomLeft), room - halfWidth)
        val others = tags.map { Tag(seen(it.at), it.halfWidth, it.height) }
        // Only the value of an angle can be in the way down there: the name goes lower until it is clear of it.
        var y = under0.y
        while (y > under0.y - FARTHEST && !clearSeen(Vec3(x, y, under0.z), halfWidth, emptyList(), height, others, emptyList())) y -= STEP
        val below = unseen(Vec3(x, y, under0.z))
        val at = marked.fold(Vec3.ZERO) { acc, a -> acc + seen(a.position) } * (1f / marked.size)
        val out = Vec3(at.x - centre.x, at.y - centre.y, 0f)
        if (under || out.length() < CENTRED) return below
        // Outwards first; if the name would not end in time there (the group is at the right-hand end), straight above
        // the group, then straight below it (v1.85.0): still beside its group, which says more than under the molecule.
        listOf(MoleculeBuilder.norm(out), Vec3(0f, 1f, 0f), Vec3(0f, -1f, 0f)).forEach { dir ->
            var reach = NEAREST
            while (reach <= FARTHEST) {
                val candidate = at + dir * reach
                if (clearSeen(candidate, halfWidth, points, height, others, edges) && candidate.x + halfWidth <= room && candidate.x - halfWidth >= -roomLeft) return unseen(candidate)
                reach += STEP
            }
        }
        return below
    }
}
