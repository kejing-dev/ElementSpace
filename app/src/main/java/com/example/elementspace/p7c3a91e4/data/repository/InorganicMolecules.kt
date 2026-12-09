package com.example.elementspace.p7c3a91e4.data.repository

import com.example.elementspace.p7c3a91e4.domain.model.L10n
import com.example.elementspace.p7c3a91e4.domain.model.Molecule
import com.example.elementspace.p7c3a91e4.domain.model.Skeleton
import com.example.elementspace.p7c3a91e4.domain.model.Vec3
import com.example.elementspace.p7c3a91e4.domain.usecase.MoleculeBuilder
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Small inorganic molecules (v1.19.0): the binary compounds that 碰一碰 can name, drawn with the shape
 * VSEPR predicts and the bond lengths and angles measured for the free (gas-phase) molecule.
 *
 * Shapes: 人教版 选择性必修2 第二章第二节「分子的空间结构」 (CO₂, H₂O, NH₃, CH₄, SO₂, SO₃, BF₃ are its own
 * examples); the rest follow the same rule and are in any university inorganic text.
 * Numbers: CRC Handbook of Chemistry and Physics, "Bond Lengths and Angles in Gas-Phase Molecules".
 * [REFERENCE] keeps each number next to its molecule so the tests can check the model against it.
 */
object InorganicMolecules {
    /** One bond length of the model (Å) and, when the molecule has one, the labelled angle (degrees). */
    data class Reference(val lengths: Map<String, Float>, val angle: Float? = null)

    private val S_SHAPE = L10n("人教版高中化学 选择性必修2 第二章第二节「分子的空间结构」", "PEP Structure of Matter, Ch. 2 §2 (Molecular shapes)")
    private val S_BOND = L10n("人教版高中化学 选择性必修2 第二章第一节「共价键」", "PEP Structure of Matter, Ch. 2 §1 (Covalent bonds)")
    private val S_CRC = L10n("键长、键角：CRC Handbook of Chemistry and Physics「气相分子的键长和键角」", "Bond lengths and angles: CRC Handbook of Chemistry and Physics, \"Bond Lengths and Angles in Gas-Phase Molecules\"")
    private val S_VSEPR = L10n("价层电子对互斥模型：Gillespie & Hargittai, The VSEPR Model of Molecular Geometry (1991)", "VSEPR: Gillespie & Hargittai, The VSEPR Model of Molecular Geometry (1991)")

    private val S_NIST = L10n("键长、键角：NIST 计算化学比较与基准数据库（CCCBDB）「实验几何结构」", "Bond lengths and angles: NIST Computational Chemistry Comparison and Benchmark Database (CCCBDB), experimental geometries")

    private fun src(vararg parts: L10n) = L10n(parts.joinToString("；") { it.zh }, parts.joinToString("; ") { it.en })

    private fun rad(degrees: Float) = degrees * PI.toFloat() / 180f

    private fun label(degrees: Float): String = if (degrees % 1f == 0f) "${degrees.toInt()}°" else "$degrees°"

    private fun diatomic(a: String, b: String, length: Float, order: Int = 1) =
        MoleculeBuilder().apply {
            val i = atom(a, Vec3.ZERO)
            branch(i, b, Vec3(1f, 0f, 0f), length, order)
        }.centred()

    /** X–A–X with the given angle; 180° gives a linear molecule along x. */
    private fun bent(centre: String, ligand: String, length: Float, degrees: Float, order: Int = 1) =
        MoleculeBuilder().apply {
            val c = atom(centre, Vec3.ZERO)
            val half = rad(degrees) / 2f
            val a = branch(c, ligand, Vec3(-sin(half), -cos(half), 0f), length, order)
            val b = branch(c, ligand, Vec3(sin(half), -cos(half), 0f), length, order)
            angle(c, a, b, label(degrees))
        }.centred()

    private fun trigonalPlanar(centre: String, ligand: String, length: Float, order: Int = 1) =
        MoleculeBuilder().apply {
            val c = atom(centre, Vec3.ZERO)
            val l = (0 until 3).map { k -> branch(c, ligand, Vec3(sin(k * rad(120f)), cos(k * rad(120f)), 0f), length, order) }
            angle(c, l[0], l[1], "120°")
        }

    /** Three ligands below the central atom, [degrees] apart: the lone pair sits on top. */
    private fun pyramidal(centre: String, ligand: String, length: Float, degrees: Float) =
        MoleculeBuilder().apply {
            val c = atom(centre, Vec3.ZERO)
            // Three bonds at polar angle t from the axis are a apart when cos a = (3 cos² t − 1) / 2.
            val cosT = sqrt((2f * cos(rad(degrees)) + 1f) / 3f)
            val sinT = sqrt(1f - cosT * cosT)
            val l = (0 until 3).map { k -> branch(c, ligand, Vec3(sinT * cos(k * rad(120f)), -cosT, sinT * sin(k * rad(120f))), length) }
            angle(c, l[0], l[1], label(degrees))
        }.centred()

    private fun tetrahedral(centre: String, ligand: String, length: Float) =
        MoleculeBuilder().apply {
            val c = atom(centre, Vec3.ZERO)
            val l = MoleculeBuilder.TETRAHEDRAL.map { branch(c, ligand, it, length) }
            angle(c, l[0], l[1], "109°28′")
        }

    private fun bipyramid(centre: String, ligand: String, equatorial: Float, axial: Float) =
        MoleculeBuilder().apply {
            val c = atom(centre, Vec3.ZERO)
            val e = (0 until 3).map { k -> branch(c, ligand, Vec3(cos(k * rad(120f)), 0f, sin(k * rad(120f))), equatorial) }
            val up = branch(c, ligand, Vec3(0f, 1f, 0f), axial)
            branch(c, ligand, Vec3(0f, -1f, 0f), axial)
            angle(c, e[0], e[1], "120°")
            angle(c, up, e[0], "90°")
        }

    private fun octahedral(centre: String, ligand: String, length: Float) =
        MoleculeBuilder().apply {
            val c = atom(centre, Vec3.ZERO)
            val l = listOf(Vec3(1f, 0f, 0f), Vec3(0f, 1f, 0f), Vec3(-1f, 0f, 0f), Vec3(0f, -1f, 0f), Vec3(0f, 0f, 1f), Vec3(0f, 0f, -1f)).map { branch(c, ligand, it, length) }
            angle(c, l[0], l[1], "90°")
        }

    private fun squarePlanar(centre: String, ligand: String, length: Float) =
        MoleculeBuilder().apply {
            val c = atom(centre, Vec3.ZERO)
            val l = listOf(Vec3(1f, 0f, 0f), Vec3(0f, 1f, 0f), Vec3(-1f, 0f, 0f), Vec3(0f, -1f, 0f)).map { branch(c, ligand, it, length) }
            angle(c, l[0], l[1], "90°")
        }

    /** Chlorine trifluoride: two long bonds bent 87.5° towards the short one. */
    private fun tShape(centre: String, ligand: String, stem: Float, arms: Float, degrees: Float) =
        MoleculeBuilder().apply {
            val c = atom(centre, Vec3.ZERO)
            val s = branch(c, ligand, Vec3(0f, -1f, 0f), stem)
            val a = branch(c, ligand, Vec3(sin(rad(degrees)), -cos(rad(degrees)), 0f), arms)
            branch(c, ligand, Vec3(-sin(rad(degrees)), -cos(rad(degrees)), 0f), arms)
            angle(c, s, a, label(degrees))
        }.centred()

    /** H–O–O–H: each H is 94.8° from the O–O bond, and the two O–H bonds are twisted 111.5° apart. */
    private fun peroxide() =
        MoleculeBuilder().apply {
            val o1 = atom("O", Vec3.ZERO)
            val o2 = branch(o1, "O", Vec3(1f, 0f, 0f), 1.475f)
            val a = rad(94.8f)
            val twist = rad(111.5f) / 2f
            val h1 = branch(o1, "H", Vec3(cos(a), sin(a) * cos(twist), sin(a) * sin(twist)), 0.95f)
            branch(o2, "H", Vec3(-cos(a), sin(a) * cos(twist), -sin(a) * sin(twist)), 0.95f)
            angle(o1, o2, h1, "94.8°")
        }.centred()

    /** N–N–O in a line: the two bonds are 1.128 and 1.184 Å. */
    private fun nitrousOxide() =
        MoleculeBuilder().apply {
            val n = atom("N", Vec3.ZERO)
            val end = branch(n, "N", Vec3(-1f, 0f, 0f), 1.128f, order = 2)
            val o = branch(n, "O", Vec3(1f, 0f, 0f), 1.184f, order = 2)
            angle(n, end, o, "180°")
        }.centred()

    private class Entry(val molecule: Molecule, val reference: Reference)

    private fun entry(
        id: String, name: L10n, formula: String, structural: String, builder: MoleculeBuilder,
        geometry: L10n, property: L10n, lengths: Map<String, Float>, angle: Float? = null,
        source: L10n = src(S_SHAPE, S_CRC), condensed: String = formula, compareWith: String? = null, compareNote: L10n? = null,
    ) = Entry(
        Molecule(
            id = id, name = name, formula = formula, condensed = condensed, structural = structural, skeleton = Skeleton.INORGANIC,
            atoms = builder.atoms.toList(), bonds = builder.bonds.toList(), angles = builder.angles.toList(),
            geometry = geometry, group = null, property = property, compareWith = compareWith, compareNote = compareNote, source = source,
        ),
        Reference(lengths, angle),
    )

    private val ENTRIES: List<Entry> =
        listOf(
            // ---- diatomic ----------------------------------------------------------------------
            entry(
                "h2", L10n("氢气", "Hydrogen"), "H2", "H — H", diatomic("H", "H", 0.741f),
                L10n("两个 H 原子共用一对电子，H—H 键长 0.74 Å，是最短的共价键。", "Two H atoms share one electron pair; the H–H bond is 0.74 Å, the shortest covalent bond."),
                L10n("最轻的气体，难溶于水；能燃烧，产物只有水，是清洁燃料。", "The lightest gas, barely soluble in water; burns to water only, a clean fuel."),
                mapOf("H-H" to 0.741f), source = src(S_BOND, S_CRC),
            ),
            entry(
                "n2", L10n("氮气", "Nitrogen"), "N2", "N ≡ N", diatomic("N", "N", 1.098f, order = 3),
                L10n("两个 N 原子共用三对电子（N≡N 三键），键长 1.10 Å。", "Two N atoms share three electron pairs (an N≡N triple bond), 1.10 Å long."),
                L10n("占空气体积约 78%。三键很牢（键能 946 kJ/mol），所以氮气很不活泼，常用作保护气。", "About 78% of air by volume. The triple bond is very strong (946 kJ/mol), so nitrogen is unreactive and is used as a protective gas."),
                mapOf("N-N" to 1.098f), source = src(S_BOND, S_CRC),
            ),
            entry(
                "o2", L10n("氧气", "Oxygen"), "O2", "O = O", diatomic("O", "O", 1.208f, order = 2),
                L10n("两个 O 原子之间键长 1.21 Å，通常写成 O=O 双键。", "The two O atoms are 1.21 Å apart, usually written as an O=O double bond."),
                L10n("占空气体积约 21%，支持燃烧、供给呼吸。分子里有两个未成对电子，所以液氧能被磁铁吸住（顺磁性）。", "About 21% of air; supports burning and breathing. The molecule has two unpaired electrons, so liquid oxygen is attracted by a magnet (paramagnetic)."),
                mapOf("O-O" to 1.208f), source = src(S_BOND, S_CRC),
            ),
            entry(
                "f2", L10n("氟气", "Fluorine"), "F2", "F — F", diatomic("F", "F", 1.412f),
                L10n("F—F 单键，键长 1.41 Å。", "An F–F single bond, 1.41 Å."),
                L10n("淡黄色气体，最活泼的非金属单质，几乎能和所有元素化合。F—F 键很弱（键能 157 kJ/mol），这是它活泼的原因之一。", "A pale yellow gas, the most reactive non-metal: it combines with almost every element. The F–F bond is weak (157 kJ/mol), one reason it is so reactive."),
                mapOf("F-F" to 1.412f), source = src(S_BOND, S_CRC),
            ),
            entry(
                "cl2", L10n("氯气", "Chlorine"), "Cl2", "Cl — Cl", diatomic("Cl", "Cl", 1.988f),
                L10n("Cl—Cl 单键，键长 1.99 Å。", "A Cl–Cl single bond, 1.99 Å."),
                L10n("黄绿色、有刺激性气味的有毒气体，密度比空气大；溶于水得到氯水，用于自来水消毒。", "A yellow-green, pungent, toxic gas, denser than air; dissolves in water to give chlorine water, used to disinfect tap water."),
                mapOf("Cl-Cl" to 1.988f), source = src(L10n("人教版高中化学 必修第一册 第二章第二节「氯及其化合物」", "PEP High-school Chemistry Book 1, Ch. 2 §2 (Chlorine and its compounds)"), S_CRC),
            ),
            entry(
                "hf", L10n("氟化氢", "Hydrogen fluoride"), "HF", "H — F", diatomic("H", "F", 0.917f),
                L10n("H—F 键长 0.92 Å，是极性最强的氢卤键。", "The H–F bond is 0.92 Å, the most polar of the hydrogen halides."),
                L10n("分子间有氢键，沸点（19.5 ℃）比 HCl 高得多。水溶液叫氢氟酸，是弱酸，但能腐蚀玻璃。", "Hydrogen bonds between molecules make its boiling point (19.5 °C) far higher than HCl's. Its solution, hydrofluoric acid, is a weak acid yet etches glass."),
                mapOf("F-H" to 0.917f), source = src(S_BOND, S_CRC),
            ),
            entry(
                "hcl", L10n("氯化氢", "Hydrogen chloride"), "HCl", "H — Cl", diatomic("H", "Cl", 1.275f),
                L10n("H—Cl 极性共价键，键长 1.27 Å；共用电子对偏向 Cl。", "A polar covalent H–Cl bond, 1.27 Å; the shared pair lies closer to Cl."),
                L10n("无色、有刺激性气味的气体，极易溶于水，水溶液是盐酸。", "A colourless, pungent gas, extremely soluble in water; the solution is hydrochloric acid."),
                mapOf("Cl-H" to 1.275f), source = src(S_BOND, S_CRC),
            ),
            entry(
                "hbr", L10n("溴化氢", "Hydrogen bromide"), "HBr", "H — Br", diatomic("H", "Br", 1.414f),
                L10n("H—Br 键长 1.41 Å。", "The H–Br bond is 1.41 Å."),
                L10n("无色气体，水溶液是氢溴酸，酸性比盐酸强。从 HF 到 HI，键越来越长、越来越容易断。", "A colourless gas; its solution, hydrobromic acid, is stronger than hydrochloric acid. From HF to HI the bond grows longer and breaks more easily."),
                mapOf("Br-H" to 1.414f), source = src(S_BOND, S_CRC),
            ),
            entry(
                "hi", L10n("碘化氢", "Hydrogen iodide"), "HI", "H — I", diatomic("H", "I", 1.609f),
                L10n("H—I 键长 1.61 Å，是氢卤键里最长、最弱的。", "The H–I bond is 1.61 Å, the longest and weakest of the hydrogen halides."),
                L10n("无色气体，受热容易分解成 H₂ 和 I₂；水溶液氢碘酸是很强的酸。", "A colourless gas that decomposes to H₂ and I₂ on heating; its solution, hydroiodic acid, is a very strong acid."),
                mapOf("H-I" to 1.609f), source = src(S_BOND, S_CRC),
            ),
            entry(
                "co", L10n("一氧化碳", "Carbon monoxide"), "CO", "C ≡ O", diatomic("C", "O", 1.128f, order = 3),
                L10n("C 和 O 之间是三键（其中一对电子全由 O 提供），键长 1.13 Å，和 N₂ 是等电子体。", "C and O are joined by a triple bond (one pair comes entirely from O), 1.13 Å; it is isoelectronic with N₂."),
                L10n("无色无味的有毒气体，和血红蛋白结合的能力比氧气强得多；可燃，能还原氧化铁（炼铁）。", "A colourless, odourless, toxic gas that binds to haemoglobin far more strongly than oxygen; burns, and reduces iron oxide in the blast furnace."),
                mapOf("C-O" to 1.128f), source = src(L10n("人教版九年级上册（2012）第六单元「碳和碳的氧化物」", "PEP Chemistry Grade 9 (2012) Vol. 1, Unit 6 (Carbon and its oxides)"), S_CRC),
            ),
            entry(
                "no", L10n("一氧化氮", "Nitric oxide"), "NO", "N = O", diatomic("N", "O", 1.151f, order = 2),
                L10n("键长 1.15 Å，介于双键和三键之间；分子里有一个未成对电子。", "The bond is 1.15 Å, between a double and a triple bond; the molecule has one unpaired electron."),
                L10n("无色气体，遇氧气立刻变成红棕色的 NO₂。在人体内是传递信号的分子（1998 年诺贝尔生理学或医学奖）。", "A colourless gas that turns into red-brown NO₂ at once in air. In the body it is a signalling molecule (Nobel Prize in Physiology or Medicine, 1998)."),
                mapOf("N-O" to 1.151f), source = src(L10n("人教版高中化学 必修第二册 第五章第二节「氮及其化合物」", "PEP High-school Chemistry Book 2, Ch. 5 §2 (Nitrogen and its compounds)"), S_CRC),
            ),
            // ---- bent and linear -----------------------------------------------------------------
            entry(
                "h2s", L10n("硫化氢", "Hydrogen sulfide"), "H2S", "H — S — H", bent("S", "H", 1.336f, 92.1f),
                L10n("V 形，键角 92.1°，比水（104.5°）小得多。", "Bent, bond angle 92.1°, much smaller than water's 104.5°."),
                L10n("有臭鸡蛋气味的剧毒气体；可燃；水溶液是弱酸（氢硫酸）。", "A highly toxic gas that smells of rotten eggs; burns; its solution is a weak acid."),
                mapOf("H-S" to 1.336f), 92.1f,
            ),
            entry(
                "so2", L10n("二氧化硫", "Sulfur dioxide"), "SO2", "O = S = O", bent("S", "O", 1.431f, 119.3f, order = 2),
                L10n("V 形，键角 119.3°；S 上还有一对孤电子对。两个 S—O 键一样长（1.43 Å）。", "Bent, bond angle 119.3°, with one lone pair on S. The two S–O bonds are equal (1.43 Å)."),
                L10n("无色、有刺激性气味的有毒气体，易溶于水；能使品红溶液褪色（加热后恢复）；是形成酸雨的主要物质。", "A colourless, pungent, toxic gas, soluble in water; bleaches magenta dye (the colour returns on heating); the main cause of acid rain."),
                mapOf("O-S" to 1.431f), 119.3f,
                source = src(S_SHAPE, L10n("人教版高中化学 必修第二册 第五章第一节「硫及其化合物」", "PEP High-school Chemistry Book 2, Ch. 5 §1 (Sulfur and its compounds)"), S_CRC),
            ),
            entry(
                "no2", L10n("二氧化氮", "Nitrogen dioxide"), "NO2", "O = N = O", bent("N", "O", 1.197f, 134.1f, order = 2),
                L10n("V 形，键角 134.1°；N 上有一个未成对电子，所以两个 NO₂ 容易结合成 N₂O₄。", "Bent, bond angle 134.1°; N carries one unpaired electron, so two NO₂ readily join into N₂O₄."),
                L10n("红棕色、有刺激性气味的有毒气体；溶于水生成硝酸和 NO。", "A red-brown, pungent, toxic gas; with water it gives nitric acid and NO."),
                mapOf("N-O" to 1.197f), 134.1f,
                source = src(L10n("人教版高中化学 必修第二册 第五章第二节「氮及其化合物」", "PEP High-school Chemistry Book 2, Ch. 5 §2 (Nitrogen and its compounds)"), S_CRC),
            ),
            entry(
                "of2", L10n("二氟化氧", "Oxygen difluoride"), "OF2", "F — O — F", bent("O", "F", 1.405f, 103.1f),
                L10n("V 形，键角 103.1°。", "Bent, bond angle 103.1°."),
                L10n("这里氧显 +2 价：氟得电子的能力比氧还强，是氧显正价的少数化合物之一。", "Oxygen is +2 here: fluorine attracts electrons even more strongly than oxygen, one of the few compounds where oxygen is positive."),
                mapOf("F-O" to 1.405f), 103.1f, source = src(S_VSEPR, S_CRC),
            ),
            entry(
                "cs2", L10n("二硫化碳", "Carbon disulfide"), "CS2", "S = C = S", bent("C", "S", 1.553f, 180f, order = 2),
                L10n("直线形，键角 180°，和 CO₂ 结构相同。", "Linear, bond angle 180°, the same structure as CO₂."),
                L10n("无色、易挥发、易燃的液体；能溶解硫和白磷，是常用的非极性溶剂。", "A colourless, volatile, flammable liquid; dissolves sulfur and white phosphorus, a common non-polar solvent."),
                mapOf("C-S" to 1.553f), 180f,
            ),
            entry(
                "becl2", L10n("氯化铍", "Beryllium chloride"), "BeCl2", "Cl — Be — Cl", bent("Be", "Cl", 1.80f, 180f),
                L10n("气态单个分子是直线形，键角 180°；Be 周围只有 2 对电子。", "As a single gas-phase molecule it is linear, bond angle 180°; Be has only two electron pairs around it."),
                L10n("VSEPR 模型里「2 对电子 → 直线形」的典型例子。固态时是链状结构。铍的化合物有毒。", "The standard example of \"two electron pairs → linear\" in VSEPR. The solid is a chain. Beryllium compounds are toxic."),
                mapOf("Be-Cl" to 1.80f), 180f,
            ),
            entry(
                "xef2", L10n("二氟化氙", "Xenon difluoride"), "XeF2", "F — Xe — F", bent("Xe", "F", 1.977f, 180f),
                L10n("直线形；Xe 周围有 5 对电子，3 对孤电子对占了三角双锥的赤道位置。", "Linear; Xe has five electron pairs and the three lone pairs take the equatorial places of a trigonal bipyramid."),
                L10n("无色晶体。1962 年以前人们认为稀有气体不会形成化合物；氙的氟化物证明这是错的。", "Colourless crystals. Before 1962 the noble gases were thought to form no compounds; xenon's fluorides proved that wrong."),
                mapOf("F-Xe" to 1.977f), 180f, source = src(S_VSEPR, S_CRC),
            ),
            entry("n2o", L10n("一氧化二氮", "Nitrous oxide"), "N2O", "N = N = O", nitrousOxide(),
                L10n("直线形，原子顺序是 N—N—O（不是 N—O—N）；和 CO₂ 是等电子体。", "Linear, with the atoms in the order N–N–O (not N–O–N); isoelectronic with CO₂."),
                L10n("俗称笑气，无色、略带甜味，曾用作麻醉剂。也是一种温室气体。", "\"Laughing gas\": colourless and slightly sweet, once used as an anaesthetic. Also a greenhouse gas."),
                mapOf("N-N" to 1.128f, "N-O" to 1.184f), 180f, source = src(S_VSEPR, S_CRC),
            ),
            entry(
                "h2o2", L10n("过氧化氢", "Hydrogen peroxide"), "H2O2", "H — O — O — H", peroxide(),
                L10n("两个 O 之间是单键（过氧键，1.48 Å）；两个 O—H 不在同一平面，像一本半开的书，夹角约 111.5°。", "The two O atoms are joined by a single bond (the peroxide bond, 1.48 Å); the two O–H bonds are not in one plane but lie like a half-open book, about 111.5° apart."),
                L10n("水溶液俗称双氧水，用于消毒和漂白；在 MnO₂ 催化下分解成水和氧气。", "Its solution is used to disinfect and bleach; MnO₂ catalyses its decomposition into water and oxygen."),
                mapOf("O-O" to 1.475f, "H-O" to 0.95f), 94.8f,
                source = src(L10n("人教版九年级上册（2012）第二单元 课题3「制取氧气」", "PEP Chemistry Grade 9 (2012) Vol. 1, Unit 2 Topic 3 (Making oxygen)"), S_CRC),
            ),
            // ---- three ligands -----------------------------------------------------------------
            entry(
                "nh3", L10n("氨", "Ammonia"), "NH3", "    H\n    |\nH — N — H", pyramidal("N", "H", 1.012f, 106.7f),
                L10n("三角锥形，键角约 107°；N 上有一对孤电子对，把三个 N—H 键往下压。", "Trigonal pyramidal, bond angle about 107°; the lone pair on N pushes the three N–H bonds down."),
                L10n("无色、有刺激性气味的气体，极易溶于水，水溶液显碱性；易液化，用作制冷剂；是氮肥工业的原料。", "A colourless, pungent gas, extremely soluble in water, giving an alkaline solution; easily liquefied and used as a refrigerant; the feedstock for nitrogen fertilisers."),
                mapOf("H-N" to 1.012f), 106.7f,
                source = src(S_SHAPE, L10n("人教版高中化学 必修第二册 第五章第二节「氮及其化合物」", "PEP High-school Chemistry Book 2, Ch. 5 §2 (Nitrogen and its compounds)"), S_CRC),
            ),
            entry(
                "ph3", L10n("磷化氢", "Phosphine"), "PH3", "    H\n    |\nH — P — H", pyramidal("P", "H", 1.42f, 93.3f),
                L10n("三角锥形，键角 93.3°，比氨（约 107°）小得多。", "Trigonal pyramidal, bond angle 93.3°, far smaller than ammonia's 107°."),
                L10n("无色、剧毒气体，用作粮仓熏蒸剂。2020 年有人报告在金星大气里观测到它，引起争论。", "A colourless, very toxic gas used to fumigate grain stores. A 2020 report of it in the atmosphere of Venus set off a long debate."),
                mapOf("H-P" to 1.42f), 93.3f, source = src(S_VSEPR, S_CRC),
            ),
            entry(
                "nf3", L10n("三氟化氮", "Nitrogen trifluoride"), "NF3", "    F\n    |\nF — N — F", pyramidal("N", "F", 1.365f, 102.4f),
                L10n("三角锥形，键角 102.4°。", "Trigonal pyramidal, bond angle 102.4°."),
                L10n("无色气体，很稳定；芯片和面板工厂用它清洗设备。它是很强的温室气体。", "A colourless, stable gas; chip and display plants use it to clean their equipment. It is a very strong greenhouse gas."),
                mapOf("F-N" to 1.365f), 102.4f, source = src(S_VSEPR, S_CRC),
            ),
            entry(
                "pcl3", L10n("三氯化磷", "Phosphorus trichloride"), "PCl3", "     Cl\n     |\nCl — P — Cl", pyramidal("P", "Cl", 2.04f, 100.3f),
                L10n("三角锥形，键角 100.3°；P 上有一对孤电子对。", "Trigonal pyramidal, bond angle 100.3°, with a lone pair on P."),
                L10n("无色发烟液体，遇水剧烈反应生成亚磷酸和氯化氢；氯气不足时磷燃烧的产物。", "A colourless fuming liquid that reacts violently with water to give phosphorous acid and hydrogen chloride; formed when phosphorus burns in a limited supply of chlorine."),
                mapOf("Cl-P" to 2.04f), 100.3f, source = src(S_VSEPR, S_CRC),
            ),
            entry(
                "pf3", L10n("三氟化磷", "Phosphorus trifluoride"), "PF3", "    F\n    |\nF — P — F", pyramidal("P", "F", 1.561f, 97.7f),
                L10n("三角锥形，P—F 1.561 Å，键角 97.7°；P 上有一对孤电子对。", "Trigonal pyramidal, P–F 1.561 Å, bond angle 97.7°, with a lone pair on P."),
                L10n("无色无味的有毒气体：像一氧化碳一样能和血红蛋白里的铁结合。它也像一氧化碳一样能做配体，和镍形成 Ni(PF₃)₄。", "A colourless, odourless, toxic gas: like carbon monoxide it binds to the iron of haemoglobin. Like carbon monoxide it is also a ligand, forming Ni(PF₃)₄ with nickel."),
                mapOf("F-P" to 1.561f), 97.7f, source = src(S_VSEPR, S_NIST),
            ),
            entry(
                "bf3", L10n("三氟化硼", "Boron trifluoride"), "BF3", "    F\n    |\nF — B — F", trigonalPlanar("B", "F", 1.307f),
                L10n("平面三角形，键角 120°；B 周围只有 6 个电子，不满 8 个。", "Trigonal planar, bond angle 120°; B has only six electrons around it, short of an octet."),
                L10n("无色气体。因为缺电子，很容易接受别的分子给出的一对电子（路易斯酸），是常用的催化剂。", "A colourless gas. Being electron-deficient it readily accepts a pair of electrons from another molecule (a Lewis acid) and is a common catalyst."),
                mapOf("B-F" to 1.307f), 120f,
                compareWith = "tetrafluoroborate", compareNote = L10n("3 个 F：平面三角形，B—F 1.307 Å", "Three F: a flat triangle, B–F 1.307 Å"),
            ),
            entry(
                "so3", L10n("三氧化硫", "Sulfur trioxide"), "SO3", "    O\n    ‖\nO = S = O", trigonalPlanar("S", "O", 1.42f, order = 2),
                L10n("气态分子是平面三角形，键角 120°，三个 S—O 键一样长（1.42 Å）。", "The gas-phase molecule is trigonal planar, bond angle 120°, with three equal S–O bonds (1.42 Å)."),
                L10n("和水剧烈反应生成硫酸；工业上由 SO₂ 在催化剂（V₂O₅）作用下和氧气反应制得。", "Reacts violently with water to give sulfuric acid; made in industry from SO₂ and oxygen over a V₂O₅ catalyst."),
                mapOf("O-S" to 1.42f), 120f,
                source = src(S_SHAPE, L10n("人教版高中化学 必修第二册 第五章第一节「硫及其化合物」", "PEP High-school Chemistry Book 2, Ch. 5 §1 (Sulfur and its compounds)"), S_CRC),
            ),
            entry(
                "clf3", L10n("三氟化氯", "Chlorine trifluoride"), "ClF3", "F — Cl — F\n    |\n    F", tShape("Cl", "F", 1.598f, 1.698f, 87.5f),
                L10n("T 形；Cl 周围 5 对电子，两对孤电子对占赤道位置，把两个长键往回推到 87.5°。", "T-shaped; Cl has five electron pairs, and the two lone pairs in equatorial places push the two long bonds back to 87.5°."),
                L10n("卤素互化物，氧化性极强，能点燃沙子、石棉和混凝土。", "An interhalogen and an extremely strong oxidiser: it sets fire to sand, asbestos and concrete."),
                mapOf("Cl-F" to 1.65f), 87.5f, source = src(S_VSEPR, S_CRC),
            ),
            // ---- four and more -----------------------------------------------------------------
            entry(
                "sih4", L10n("甲硅烷", "Silane"), "SiH4", "    H\n    |\nH — Si — H\n    |\n    H", tetrahedral("Si", "H", 1.48f),
                L10n("正四面体，键角 109°28′，和甲烷结构相同，键更长。", "Tetrahedral, bond angle 109°28′, like methane with longer bonds."),
                L10n("无色气体，在空气中能自燃。受热分解出高纯硅，用来做芯片和太阳能电池的硅薄膜。", "A colourless gas that ignites spontaneously in air. On heating it deposits very pure silicon, used for chips and thin-film solar cells."),
                mapOf("H-Si" to 1.48f), 109.47f,
            ),
            entry(
                "ccl4", L10n("四氯化碳", "Carbon tetrachloride"), "CCl4", "     Cl\n     |\nCl — C — Cl\n     |\n     Cl", tetrahedral("C", "Cl", 1.767f),
                L10n("正四面体，键角 109°28′；四个 C—Cl 键的极性互相抵消，整个分子是非极性的。", "Tetrahedral, bond angle 109°28′; the four polar C–Cl bonds cancel, so the molecule is non-polar."),
                L10n("无色液体，不溶于水，密度比水大；能溶解碘和溴，用于萃取。有毒，会破坏臭氧层，已限制使用。", "A colourless liquid, insoluble in and denser than water; dissolves iodine and bromine and is used to extract them. Toxic and ozone-depleting, so its use is now restricted."),
                mapOf("C-Cl" to 1.767f), 109.47f,
            ),
            entry(
                "cf4", L10n("四氟化碳", "Carbon tetrafluoride"), "CF4", "    F\n    |\nF — C — F\n    |\n    F", tetrahedral("C", "F", 1.323f),
                L10n("正四面体，键角 109°28′。", "Tetrahedral, bond angle 109°28′."),
                L10n("C—F 键是有机化学里最牢的单键之一，所以它极不活泼。芯片工厂用它的等离子体刻蚀硅。它也是寿命很长的温室气体。", "The C–F bond is among the strongest single bonds in organic chemistry, so the gas is extremely inert. Chip plants etch silicon with its plasma. It is also a very long-lived greenhouse gas."),
                mapOf("C-F" to 1.323f), 109.47f,
            ),
            entry(
                "sicl4", L10n("四氯化硅", "Silicon tetrachloride"), "SiCl4", "     Cl\n     |\nCl — Si — Cl\n     |\n     Cl", tetrahedral("Si", "Cl", 2.019f),
                L10n("正四面体，键角 109°28′。", "Tetrahedral, bond angle 109°28′."),
                L10n("无色发烟液体，遇水生成硅酸和氯化氢。制高纯硅的一条路线：粗硅和氯气生成 SiCl₄，提纯后用氢气还原（现在工业上更多用 SiHCl₃）。", "A colourless fuming liquid; with water it gives silicic acid and hydrogen chloride. One route to pure silicon: crude silicon and chlorine give SiCl₄, which is purified and reduced with hydrogen (industry now mostly uses SiHCl₃)."),
                mapOf("Cl-Si" to 2.019f), 109.47f, source = src(S_VSEPR, S_CRC),
            ),
            entry(
                "sif4", L10n("四氟化硅", "Silicon tetrafluoride"), "SiF4", "    F\n    |\nF — Si — F\n    |\n    F", tetrahedral("Si", "F", 1.554f),
                L10n("正四面体，键角 109°28′。", "Tetrahedral, bond angle 109°28′."),
                L10n("无色气体。氢氟酸腐蚀玻璃时生成的就是它：SiO₂ + 4HF = SiF₄↑ + 2H₂O。", "A colourless gas. It is what forms when hydrofluoric acid etches glass: SiO₂ + 4HF = SiF₄↑ + 2H₂O."),
                mapOf("F-Si" to 1.554f), 109.47f, source = src(S_VSEPR, S_CRC),
            ),
            entry(
                "xef4", L10n("四氟化氙", "Xenon tetrafluoride"), "XeF4", "    F\n    |\nF — Xe — F\n    |\n    F", squarePlanar("Xe", "F", 1.95f),
                L10n("平面正方形，键角 90°；Xe 周围 6 对电子，两对孤电子对分别在平面上下。", "Square planar, bond angle 90°; Xe has six electron pairs, with the two lone pairs above and below the plane."),
                L10n("无色晶体，1962 年由氙和氟直接加热合成，是最早得到的稀有气体化合物之一。", "Colourless crystals, made in 1962 by heating xenon with fluorine: one of the first noble-gas compounds."),
                mapOf("F-Xe" to 1.95f), 90f, source = src(S_VSEPR, S_CRC),
            ),
            entry(
                "pcl5", L10n("五氯化磷", "Phosphorus pentachloride"), "PCl5", "PCl5", bipyramid("P", "Cl", 2.02f, 2.14f),
                L10n("气态分子是三角双锥形：赤道上 3 个 Cl 互成 120°，上下 2 个 Cl 和赤道成 90°，而且键更长。", "The gas-phase molecule is a trigonal bipyramid: three equatorial Cl at 120° to each other, two axial Cl at 90° to them and with longer bonds."),
                L10n("淡黄色固体；P 周围有 10 个电子，超过了 8 个。氯气充足时磷燃烧的产物。", "A pale yellow solid; P has ten electrons around it, more than an octet. Formed when phosphorus burns in plenty of chlorine."),
                mapOf("Cl-P" to 2.08f), 120f, source = src(S_VSEPR, S_CRC),
            ),
            entry(
                "pf5", L10n("五氟化磷", "Phosphorus pentafluoride"), "PF5", "PF5", bipyramid("P", "F", 1.534f, 1.577f),
                L10n("三角双锥形：赤道上 3 个 F 互成 120°（P—F 1.534 Å），上下 2 个 F 和赤道成 90°，键更长（1.577 Å）。", "A trigonal bipyramid: three equatorial F at 120° to each other (P–F 1.534 Å), two axial F at 90° to them with longer bonds (1.577 Å)."),
                L10n("无色气体，遇水剧烈水解。它再接受一个 F⁻ 就成了正八面体的 PF₆⁻：和氟化锂反应生成锂离子电池电解液里的 LiPF₆。", "A colourless gas that is hydrolysed violently by water. Accepting one more F⁻ turns it into the octahedral PF₆⁻: with lithium fluoride it gives LiPF₆, the salt in lithium-ion battery electrolyte."),
                mapOf("F-P" to 1.555f), 120f, source = src(S_VSEPR, S_NIST),
                compareWith = "hexafluorophosphate", compareNote = L10n("5 个 F：三角双锥，键长有两种（1.534 和 1.577 Å）", "Five F: a trigonal bipyramid, two bond lengths (1.534 and 1.577 Å)"),
            ),
            entry(
                "sf6", L10n("六氟化硫", "Sulfur hexafluoride"), "SF6", "SF6", octahedral("S", "F", 1.561f),
                L10n("正八面体，键角 90°；6 个 F 把 S 围得严严实实。", "Octahedral, bond angle 90°; six F atoms completely surround the S."),
                L10n("无色无味、极不活泼的气体，密度约是空气的 5 倍；用作高压开关的绝缘气体。它是已知最强的温室气体之一。", "A colourless, odourless, extremely inert gas about five times denser than air; used as the insulating gas in high-voltage switchgear. One of the strongest greenhouse gases known."),
                mapOf("F-S" to 1.561f), 90f, source = src(S_VSEPR, S_CRC),
            ),
        )

    val ALL: List<Molecule> = ENTRIES.map { it.molecule }

    /** The measured numbers each model was built from, by molecule id (for the tests). */
    val REFERENCE: Map<String, Reference> = ENTRIES.associate { it.molecule.id to it.reference }
}
