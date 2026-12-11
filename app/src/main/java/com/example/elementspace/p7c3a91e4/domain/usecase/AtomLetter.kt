package com.example.elementspace.p7c3a91e4.domain.usecase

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

    /** What QA asks of text in 3D (profile D13). */
    const val LEAST_DEGREES = 0.5f

    /** Height of the label plane on a ball of [radius]. */
    fun height(radius: Float): Float = max(radius * ON_BALL, LEAST)

    /** Height of a capital letter on a ball of [radius], in degrees of the viewer's sight. */
    fun degrees(radius: Float): Float = height(radius) * GLYPH * DEGREES_PER_UNIT

    /** Width and height of the letters of [text] on a ball of [radius], scene units. */
    fun extent(text: String, radius: Float): Pair<Float, Float> {
        val tall = height(radius) * GLYPH
        return tall * (FIRST_WIDE + NEXT_WIDE * (text.length - 1).coerceAtLeast(0)) to tall
    }
}
