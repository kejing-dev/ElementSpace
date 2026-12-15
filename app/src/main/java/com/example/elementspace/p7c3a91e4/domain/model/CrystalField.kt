package com.example.elementspace.p7c3a91e4.domain.model

/**
 * How the d electrons of an octahedral complex sit in the split d orbitals (v1.105.0, crystal field theory).
 * [lowSpin] is null when the number of d electrons leaves no choice: only d4 to d7 can be high or low spin.
 * [ligand] is the ligand as written in [SPECTROCHEMICAL]; [colour] is the complex's own colour where the textbook
 * names it (v1.109.0).
 */
data class CrystalField(val dElectrons: Int, val lowSpin: Boolean?, val note: L10n, val source: L10n, val ligand: String, val colour: L10n? = null) {
    companion object {
        /** The short spectrochemical series of OpenStax Chemistry 2e §19.3, in order of increasing field strength. */
        val SPECTROCHEMICAL = listOf("I⁻", "Br⁻", "Cl⁻", "F⁻", "H₂O", "NH₃", "en", "NO₂⁻", "CN⁻")
    }
}
