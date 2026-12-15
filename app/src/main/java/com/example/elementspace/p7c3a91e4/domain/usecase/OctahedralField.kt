package com.example.elementspace.p7c3a91e4.domain.usecase

import com.example.elementspace.p7c3a91e4.domain.model.CrystalField

/** Filling the d orbitals of an octahedral complex: three t2g orbitals below, two eg orbitals above (v1.105.0). */
object OctahedralField {
    /** Electrons (0, 1 or 2) in each of the three t2g orbitals and each of the two eg orbitals. */
    data class Filling(val t2g: List<Int>, val eg: List<Int>) {
        val unpaired: Int
            get() = (t2g + eg).count { it == 1 }
    }

    // The orbital each next electron goes into; 0–2 are t2g, 3 and 4 are eg.
    // Low spin (Δoct > P): the t2g orbitals fill completely before eg. High spin (Δoct < P): every orbital singly first.
    private val LOW = listOf(0, 1, 2, 0, 1, 2, 3, 4, 3, 4)
    private val HIGH = listOf(0, 1, 2, 3, 4, 0, 1, 2, 3, 4)

    fun fill(dElectrons: Int, lowSpin: Boolean): Filling {
        require(dElectrons in 0..10) { "d electrons: $dElectrons" }
        val counts = IntArray(5)
        (if (lowSpin) LOW else HIGH).take(dElectrons).forEach { counts[it]++ }
        return Filling(counts.take(3), counts.drop(3))
    }

    fun fill(field: CrystalField): Filling = fill(field.dElectrons, field.lowSpin ?: false)

    /** True when high spin and low spin differ for this many d electrons. */
    fun hasChoice(dElectrons: Int): Boolean = fill(dElectrons, true) != fill(dElectrons, false)
}
