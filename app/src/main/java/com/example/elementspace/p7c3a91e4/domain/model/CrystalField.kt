package com.example.elementspace.p7c3a91e4.domain.model

/**
 * How the d electrons of an octahedral complex sit in the split d orbitals (v1.105.0, crystal field theory).
 * [lowSpin] is null when the number of d electrons leaves no choice: only d4 to d7 can be high or low spin.
 */
data class CrystalField(val dElectrons: Int, val lowSpin: Boolean?, val note: L10n, val source: L10n)
