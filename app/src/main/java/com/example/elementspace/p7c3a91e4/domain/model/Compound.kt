package com.example.elementspace.p7c3a91e4.domain.model

/** What holds a compound of two elements together; shown as a tag beside its formula. */
enum class CompoundKind(val zh: String, val en: String) {
    IONIC("离子化合物", "Ionic"),
    MOLECULAR("共价化合物 · 分子", "Covalent · molecules"),
    NETWORK("共价晶体", "Covalent network"),
    INTERSTITIAL("金属型化合物", "Metallic compound"),
    INTERMETALLIC("金属间化合物", "Intermetallic"),
    ALLOY("合金", "Alloy"),

    /** A charged group of atoms of the two elements (v1.80.0): not a substance on its own, it is found in salts and solutions. */
    ION("离子 · 原子团", "Polyatomic ion"),

    /** A metal ion with the ligands bonded to it (v1.82.0), e.g. [Cu(NH₃)₄]²⁺: like [ION], found in salts and solutions. */
    COMPLEX("配离子", "Complex ion"),
}

/**
 * Something two elements make together (v1.19.0, 碰一碰): a compound with its formula, or an alloy
 * ([formula] is then null: an alloy has no fixed composition). [moleculeId] names its 3D model in the
 * molecule library when there is one.
 */
data class Compound(
    val formula: String?,
    val name: L10n,
    val kind: CompoundKind,
    val note: L10n,
    val source: L10n,
    val moleculeId: String? = null,
    /** Its unit cell in the crystal library (v1.22.0), when there is one. */
    val crystalId: String? = null,
    /** How the formula is written when that differs from the plain one, e.g. "CH3COOH", "NH3·H2O" (digits become subscripts). */
    val shown: String? = null,
    /** A 3D model of the substance, or of the thing it is best known in (v1.70.0), when it has no molecule or unit cell to show. */
    val sample: CompoundSample? = null,
)

/** The model assets/models/compounds/[id].glb and one line saying what it shows. */
data class CompoundSample(val id: String, val caption: L10n) {
    /** What the molecule Volume is asked to show: the session carries one id for a molecule, a unit cell or a sample. */
    val viewId: String
        get() = VIEW_PREFIX + id

    companion object {
        const val VIEW_PREFIX = "sample:"
    }
}
