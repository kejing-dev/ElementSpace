package com.example.elementspace.p7c3a91e4.domain.usecase

import com.example.elementspace.p7c3a91e4.domain.model.L10n

/**
 * Molecular orbital diagrams of the homonuclear diatomics the molecule library has (v1.115.0), after OpenStax Chemistry 2e
 * §8.4 "Molecular Orbital Theory": H₂ with σ1s and σ*1s (Figure 8.35), and N₂, O₂, F₂ with their valence orbitals only
 * (Table 8.3, Figure 8.37). N₂ has s-p mixing, so its σ2p sits above π2p; O₂ and F₂ have the normal order. Electrons go
 * into the lowest level first and, within a level of two orbitals, one into each before any pairs (as the book's two
 * unpaired π* electrons of O₂). Bond order = (bonding electrons − antibonding electrons) / 2.
 */
object MolecularOrbitals {
    /** A diatomic's diagram: its levels from the bottom up, its electrons (valence electrons only when [valenceOnly]), and a note. */
    data class Diagram(val levels: List<Orbital>, val electrons: Int, val valenceOnly: Boolean, val note: L10n)

    /** One level: σ or π, starred if antibonding, its subscript (2s, 2p), and how many orbitals of the same energy. */
    data class Orbital(val name: String, val antibonding: Boolean, val sub: String, val boxes: Int)

    private fun s(sub: String, star: Boolean = false) = Orbital("σ", star, sub, 1)
    private fun p(star: Boolean = false) = Orbital("π", star, "2p", 2)

    private val H = listOf(s("1s"), s("1s", true))
    // Figure 8.37: without s-p mixing σ2p lies below π2p (O₂, F₂); with it, σ2p is raised above π2p (B₂, C₂, N₂).
    private val NORMAL = listOf(s("2s"), s("2s", true), s("2p"), p(), p(true), s("2p", true))
    private val MIXED = listOf(s("2s"), s("2s", true), p(), s("2p"), p(true), s("2p", true))

    val DIAGRAMS: Map<String, Diagram> =
        mapOf(
            "h2" to Diagram(
                H, 2, false,
                L10n(
                    "两个 H 原子的 1s 轨道组合成一个成键轨道 σ1s 和一个反键轨道 σ*1s。两个电子都进 σ1s：键级 (2 − 0) ÷ 2 = 1，就是一个单键。换成两个 He 原子，4 个电子要把 σ*1s 也填满，键级是 0，两个原子之间不成键：没有 He₂ 分子。",
                    "The 1s orbitals of the two H atoms combine into a bonding σ1s and an antibonding σ*1s. Both electrons go into σ1s: bond order (2 − 0) ÷ 2 = 1, a single bond. With two He atoms the four electrons would fill σ*1s as well, the bond order would be 0 and no bond forms: there is no He₂ molecule.",
                ),
            ),
            "n2" to Diagram(
                MIXED, 10, true,
                L10n(
                    "氮的 2s 和 2p 能量相近，它们会互相影响（s–p 混合），把 σ2p 推到 π2p 上面。10 个价电子正好填满所有成键轨道，反键的只有 σ*2s 里两个：键级 (8 − 2) ÷ 2 = 3，就是 N≡N 三键。电子全部成对，所以 N₂ 是抗磁性的。",
                    "Nitrogen's 2s and 2p are close in energy and interact (s-p mixing), which pushes σ2p above π2p. Its ten valence electrons fill every bonding orbital, with only the two in σ*2s antibonding: bond order (8 − 2) ÷ 2 = 3, the N≡N triple bond. All the electrons are paired, so N₂ is diamagnetic.",
                ),
            ),
            "o2" to Diagram(
                NORMAL, 12, true,
                L10n(
                    "这张图解释了 O₂ 为什么被磁铁吸住。12 个价电子填到最后，剩下两个要进两个能量相同的 π* 轨道，它们各占一个、不成对。有未成对电子，O₂ 就是顺磁性的：把液氧倒过强磁铁，它会停在两极之间。只写 O=O 的路易斯结构看不出这一点。键级 (8 − 4) ÷ 2 = 2，和双键一致。",
                    "This diagram explains why O₂ is drawn to a magnet. Of its twelve valence electrons, the last two go into the two π* orbitals of equal energy, one in each, unpaired. Unpaired electrons make O₂ paramagnetic: liquid oxygen poured past a strong magnet collects between the poles. The Lewis structure O=O does not show this. Bond order (8 − 4) ÷ 2 = 2, matching the double bond.",
                ),
            ),
            "f2" to Diagram(
                NORMAL, 14, true,
                L10n(
                    "比 O₂ 多两个电子，两个 π* 轨道都填满了：成键电子 8 个，反键电子 6 个，键级 (8 − 6) ÷ 2 = 1，就是 F—F 单键。电子全部成对。",
                    "Two more electrons than O₂ fill both π* orbitals: eight bonding electrons and six antibonding, bond order (8 − 6) ÷ 2 = 1, the F–F single bond. All the electrons are paired.",
                ),
            ),
        )

    /** Electrons in each orbital of each level, from the bottom up: lowest level first, one per orbital before pairing. */
    fun fill(d: Diagram): List<List<Int>> {
        var left = d.electrons
        return d.levels.map { level ->
            val box = IntArray(level.boxes)
            repeat(2) { _ -> for (i in box.indices) if (left > 0) { box[i]++; left-- } }
            box.toList()
        }.also { require(left == 0) { "${d.electrons} electrons do not fit" } }
    }

    fun bondOrder(d: Diagram): Float {
        val filled = fill(d)
        val bonding = d.levels.indices.filter { !d.levels[it].antibonding }.sumOf { filled[it].sum() }
        val anti = d.levels.indices.filter { d.levels[it].antibonding }.sumOf { filled[it].sum() }
        return (bonding - anti) / 2f
    }

    fun unpaired(d: Diagram): Int = fill(d).flatten().count { it == 1 }
}
