package com.example.elementspace.p7c3a91e4.domain.usecase

import com.example.elementspace.p7c3a91e4.domain.model.Vec3
import kotlin.math.abs
import kotlin.math.max

/**
 * How large the symbol on an atom of a reaction picture is drawn (v1.85.0, QA q13-1).
 *
 * The symbol used to be a fixed share of its ball, so a picture that had to shrink to fit 36 or 44 atoms
 * shrank its letters with it, to about 0.3° of the viewer's sight. The letter now has a least size of its
 * own: on a small ball it is drawn larger than the ball's share, up to covering the ball and a little more.
 *
 * Heights are those of the label plane, in scene units (scene radius 1 = 0.46 of the Volume's side).
 */
object AtomLetter {
    /** The label plane on a ball that is large enough: this many ball radii high. */
    const val ON_BALL = 1.25f

    /** The least height of the label plane. With [GLYPH] and [DEGREES_PER_UNIT] a capital letter is then 0.63° high. */
    const val LEAST = 0.045f

    /** A capital letter's share of the plane's height: the bitmap is 1.45 text sizes high, a bold capital about 0.72. */
    const val GLYPH = 0.5f

    /** A capital letter is about this wide for its height (bold sans-serif), a second, lower-case letter a little less. */
    const val FIRST_WIDE = 0.75f
    const val NEXT_WIDE = 0.62f

    /**
     * Degrees of the viewer's sight one scene unit takes where the system opens the Volume, at zoom 1. Measured,
     * not computed (the app is not told how far away the system puts a Volume): on the emulator's 2560 px
     * screenshots a scene unit is about 700 px, and the factory's QA counts 0.04° to the pixel.
     */
    const val DEGREES_PER_UNIT = 28f

    /** The clear space kept between two letters on one line, as a share of a capital's height: see [uncovered]. */
    const val APART = 0.5f

    /** What QA asks of text in 3D (profile D13). */
    const val LEAST_DEGREES = 0.5f

    /** Height of the label plane on a ball of [radius]. */
    fun height(radius: Float): Float = max(radius * ON_BALL, LEAST)

    /** Height of a capital letter on a ball of [radius], in degrees of the viewer's sight. */
    fun degrees(radius: Float): Float = height(radius) * GLYPH * DEGREES_PER_UNIT

    /** Half the width and half the height of the letters of [text] on a label plane [plane] high (any unit). */
    fun half(text: String, plane: Float): Pair<Float, Float> {
        val tall = plane * GLYPH
        return tall * (FIRST_WIDE + NEXT_WIDE * (text.length - 1).coerceAtLeast(0)) / 2f to tall / 2f
    }

    /**
     * Which atoms keep their letter where letters are larger than their balls (v1.94.0, QA q14-3). In the unit cell of
     * Al₄C₃ the least size made the letters larger than the balls, and those of atoms standing behind one another ran
     * together ("AAAl"). [seen]: each atom as the picture opens (x right, y up, z towards the viewer); [half]: half the
     * width and height of its letters. The nearest atom keeps its letter; one further back keeps it only where it does
     * not touch a letter already kept, nor lies behind the ball of a nearer atom ([balls]: the radius each ball is seen
     * with; a ball in front cuts a letter in half, which reads worse than no letter).
     */
    fun uncovered(
        seen: List<Vec3>,
        half: List<Pair<Float, Float>>,
        balls: List<Float>? = null,
        bonds: List<Pair<Int, Int>> = emptyList(),
        sticks: List<Float> = emptyList(),
    ): Set<Int> {
        // QA q16-6: a bond between two other atoms that passes in front of a letter cuts a corner off it. The bond is
        // taken where it comes nearest to the middle of the letter; [sticks]: the radius each bond is seen with.
        fun behindBond(i: Int): Boolean {
            val reach = balls?.get(i) ?: 0f
            return bonds.withIndex().any { (n, bond) ->
                val (j, k) = bond
                if (j == i || k == i) return@any false
                val a = seen[j]
                val b = seen[k]
                val dx = b.x - a.x
                val dy = b.y - a.y
                val length = dx * dx + dy * dy
                val t = if (length < 1e-9f) 0f else (((seen[i].x - a.x) * dx + (seen[i].y - a.y) * dy) / length).coerceIn(0f, 1f)
                val stick = sticks.getOrElse(n) { 0f }
                a.z + (b.z - a.z) * t > seen[i].z + reach &&
                    abs(a.x + dx * t - seen[i].x) < half[i].first + stick &&
                    abs(a.y + dy * t - seen[i].y) < half[i].second + stick
            }
        }
        val kept = ArrayList<Int>()
        seen.indices.sortedByDescending { seen[it].z }.forEach { i ->
            // QA q17-5: two letters side by side with no room between them read as one word ("AlC"), so on one line
            // they are kept [APART] of a capital's height apart.
            val behindLetter = kept.any { k ->
                abs(seen[k].x - seen[i].x) < half[k].first + half[i].first + APART * 2f * max(half[k].second, half[i].second) &&
                    abs(seen[k].y - seen[i].y) < half[k].second + half[i].second
            }
            val behindBall = balls != null && seen.indices.any { j ->
                j != i && seen[j].z > seen[i].z + balls[i] && abs(seen[j].x - seen[i].x) < balls[j] + half[i].first && abs(seen[j].y - seen[i].y) < balls[j] + half[i].second
            }
            if (!behindLetter && !behindBall && !behindBond(i)) kept += i
        }
        return kept.toSet()
    }

    /**
     * Scene units from the viewer to the middle of the Volume, from [DEGREES_PER_UNIT]. The viewer is close: the top of a
     * tall cell is looked at from below although the model is tilted towards the viewer, so atoms that stand behind one
     * another there are seen side by side, not one above the other as a view from far away would have it.
     */
    val VIEWER: Float = (180.0 / Math.PI / DEGREES_PER_UNIT).toFloat()

    /** See [lettered]. */
    const val ROOM = 1.2f

    /** See [lettered]: heights of the viewer's eyes above the middle of the Volume, scene units (the viewer is [VIEWER] away, so 0.35 is about ten degrees). */
    val EYES = listOf(0f, 0.35f, -0.35f)

    /**
     * [uncovered] as the viewer sees it. [seen]: each atom in scene units, turned as the picture opens, the middle of the
     * Volume at the origin; [planes]: the height of each label plane and [balls]: the radius of each ball, scene units.
     * What is nearer is drawn larger and further from the middle. Letters are counted [ROOM] times their size: where the
     * viewer's eyes are is an estimate, and two letters that just touch read as one word.
     */
    fun lettered(
        texts: List<String>,
        seen: List<Vec3>,
        planes: List<Float>,
        balls: List<Float>,
        /** Pairs of atoms joined by a bond, and the radius of a bond (scene units): see [uncovered]. */
        bonds: List<Pair<Int, Int>> = emptyList(),
        stick: Float = 0f,
    ): Set<Int> {
        val near = seen.map { VIEWER / (VIEWER - it.z).coerceAtLeast(0.2f) }
        val half = texts.indices.map { half(texts[it], planes[it] * near[it] * ROOM) }
        val wide = balls.indices.map { balls[it] * near[it] }
        // QA q15-2: with the eyes taken to be level with the middle of the Volume, two letters at the foot of the Al₄C₃
        // cell still touched ("AlC"). Where the eyes are is not known, so a letter is kept only when it is clear from
        // every height in [EYES]: seen from higher up, what is nearer moves down the picture, and the other way round.
        val sticks = bonds.map { (j, k) -> stick * (near[j] + near[k]) / 2f }
        return EYES.map { eye -> uncovered(seen.mapIndexed { i, p -> Vec3(p.x * near[i], eye + (p.y - eye) * near[i], p.z) }, half, wide, bonds, sticks) }.reduce { all, one -> all intersect one }
    }

    /** Width and height of the letters of [text] on a ball of [radius], scene units. */
    fun extent(text: String, radius: Float): Pair<Float, Float> {
        val tall = height(radius) * GLYPH
        return tall * (FIRST_WIDE + NEXT_WIDE * (text.length - 1).coerceAtLeast(0)) to tall
    }
}
