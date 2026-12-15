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
 * Polyatomic ions (v1.80.0): the groups of atoms that go through reactions as one piece and carry a charge
 * (ammonium, nitrate, carbonate, sulfate, permanganate ...).
 *
 * Each is drawn with its ideal symmetry and the bond lengths and angles measured in crystals of its salts. A
 * number is used only when two structure determinations from different papers give the same mean within about
 * 0.02 Å; the determinations, the values computed from their coordinates and what was left out are in the
 * factory file apps/element-space/polish/v1.80.0-ion-sources.md. Every DOI below was checked against Crossref
 * (2026-12-08). [REFERENCE] keeps the numbers for the tests.
 *
 * Bonds that are measured equal are drawn alike, as single sticks: the picture does not choose one of the
 * resonance forms a textbook writes (one N=O and two N–O for nitrate, and so on); the card says so.
 */
object Ions {
    /**
     * [lengths]: bond lengths of the model (Å) by sorted element pair ("Cr-O long" is a second length of one pair).
     * [book] and [line]: the textbook chapter and the one line shown for the ion in 碰一碰, where it is listed
     * under the two or three elements it is made of ([line] is null for an ion of one element).
     */
    data class Reference(val lengths: Map<String, Float>, val book: L10n, val line: L10n?)

    private class Sourced(val book: L10n, val full: L10n)

    private fun pep(zh: String, en: String) = L10n("人教版$zh", "PEP $en")

    private val S_SHAPE = pep("高中化学 选择性必修2 第二章第二节「分子的空间结构」", "Structure of Matter, Ch. 2 §2 (Molecular shapes)")
    private val S_ION = pep("高中化学 必修第一册 第一章第二节「离子反应」", "High-school Chemistry Book 1, Ch. 1 §2 (Ionic reactions)")
    private val S_NA = pep("高中化学 必修第一册 第二章第一节「钠及其化合物」", "High-school Chemistry Book 1, Ch. 2 §1 (Sodium and its compounds)")
    private val S_FE = pep("高中化学 必修第一册 第三章第一节「铁及其化合物」", "High-school Chemistry Book 1, Ch. 3 §1 (Iron and its compounds)")
    private val S_S = pep("高中化学 必修第二册 第五章第一节「硫及其化合物」", "High-school Chemistry Book 2, Ch. 5 §1 (Sulfur and its compounds)")
    private val S_N = pep("高中化学 必修第二册 第五章第二节「氮及其化合物」", "High-school Chemistry Book 2, Ch. 5 §2 (Nitrogen and its compounds)")
    private val S_FOOD = pep("高中化学 必修第二册 第八章第二节「化学品的合理使用」", "High-school Chemistry Book 2, Ch. 8 §2 (Using chemicals sensibly)")
    private val S_RATE = pep("高中化学 选择性必修1 第二章「化学反应速率与化学平衡」", "Principles of Chemical Reactions, Ch. 2 (Rates and equilibrium)")
    private val S_O2 = pep("九年级上册（2012）第二单元「我们周围的空气」", "Chemistry Grade 9 (2012) Vol. 1, Unit 2 (The air around us)")
    private val S_COMPLEX = pep("高中化学 选择性必修2 第三章第四节「配合物与超分子」", "Structure of Matter, Ch. 3 §4 (Complexes and supramolecules)")
    private val S_VSEPR = L10n("价层电子对互斥模型：Gillespie & Hargittai, The VSEPR Model of Molecular Geometry (1991)", "VSEPR: Gillespie & Hargittai, The VSEPR Model of Molecular Geometry (1991)")
    private val S_PERCHLORATE = L10n(
        "${S_SHAPE.zh}；高氯酸铵作推进剂里的氧化剂：OpenStax《Chemistry 2e》第 4.2 节「Classifying Chemical Reactions」",
        "${S_SHAPE.en}; ammonium perchlorate as a propellant oxidiser: OpenStax, Chemistry 2e, §4.2 (Classifying Chemical Reactions)",
    )

    /** One structure determination: the salt, the paper and its DOI (null where the journal has none registered). */
    private fun paper(salt: String, text: String, doi: String?): Pair<String, String> {
        val saltEn = salt.replace("方解石 ", "calcite ").replace("硬石膏 ", "anhydrite ").replace("（", " (").replace("）", ")").replace("、", ", ")
        val textEn = text.replace(" 等,", " et al.,")
        return (if (doi == null) "$salt：$text" else "$salt：$text，doi:$doi") to (if (doi == null) "$saltEn: $textEn" else "$saltEn: $textEn, doi:$doi")
    }

    private fun src(book: L10n, vararg papers: Pair<String, String>) =
        Sourced(book, L10n("${book.zh}；键长、键角（晶体结构测定）：${papers.joinToString("；") { it.first }}", "${book.en}; bond lengths and angles (crystal structures): ${papers.joinToString("; ") { it.second }}"))

    private fun rad(degrees: Float) = degrees * PI.toFloat() / 180f

    private fun label(degrees: Float): String = if (degrees % 1f == 0f) "${degrees.toInt()}°" else "$degrees°"

    private fun diatomic(a: String, b: String, length: Float) =
        MoleculeBuilder().apply {
            val i = atom(a, Vec3.ZERO)
            branch(i, b, Vec3(1f, 0f, 0f), length)
        }.centred()

    private fun linear(left: String, middle: String, right: String, toLeft: Float, toRight: Float, leftOrder: Int = 1, rightOrder: Int = 1) =
        MoleculeBuilder().apply {
            val m = atom(middle, Vec3.ZERO)
            val l = branch(m, left, Vec3(-1f, 0f, 0f), toLeft, leftOrder)
            val r = branch(m, right, Vec3(1f, 0f, 0f), toRight, rightOrder)
            angle(m, l, r, "180°")
        }.centred()

    private fun bent(centre: String, ligand: String, length: Float, degrees: Float) =
        MoleculeBuilder().apply {
            val c = atom(centre, Vec3.ZERO)
            val half = rad(degrees) / 2f
            val a = branch(c, ligand, Vec3(sin(half), -cos(half), 0f), length)
            val b = branch(c, ligand, Vec3(-sin(half), -cos(half), 0f), length)
            angle(c, a, b, label(degrees))
        }.centred()

    private fun trigonalPlanar(centre: String, ligand: String, length: Float) =
        MoleculeBuilder().apply {
            val c = atom(centre, Vec3.ZERO)
            val l = (0 until 3).map { k -> branch(c, ligand, Vec3(sin(k * rad(120f)), cos(k * rad(120f)), 0f), length) }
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

    private fun octahedral(centre: String, ligand: String, length: Float) =
        MoleculeBuilder().apply {
            val c = atom(centre, Vec3.ZERO)
            val l = listOf(Vec3(1f, 0f, 0f), Vec3(0f, 1f, 0f), Vec3(-1f, 0f, 0f), Vec3(0f, -1f, 0f), Vec3(0f, 0f, 1f), Vec3(0f, 0f, -1f)).map { branch(c, ligand, it, length) }
            angle(c, l[0], l[1], "90°")
        }

    /** Flat: the two oxygens without hydrogen 124.5° apart, the C–OH bond on the other side. The H is not measured. */
    private fun hydrogencarbonate() =
        MoleculeBuilder().apply {
            val c = atom("C", Vec3.ZERO)
            val half = rad(HCO3_ANGLE) / 2f
            val a = branch(c, "O", Vec3(sin(half), cos(half), 0f), HCO3_C_O)
            val b = branch(c, "O", Vec3(-sin(half), cos(half), 0f), HCO3_C_O)
            val oh = branch(c, "O", Vec3(0f, -1f, 0f), HCO3_C_OH, group = true)
            val t = rad(109f)
            branch(oh, "H", Vec3(sin(t), cos(t), 0f), MoleculeBuilder.O_H, group = true)
            angle(c, a, b, label(HCO3_ANGLE))
        }.centred()

    /** A sulfur with three oxygens and, in the fourth corner, a second sulfur: each O is 108.5° from the S–S bond. */
    private fun thiosulfate() =
        MoleculeBuilder().apply {
            val s = atom("S", Vec3.ZERO)
            val outer = branch(s, "S", Vec3(1f, 0f, 0f), S2O3_S_S, group = true)
            val t = rad(S2O3_S_S_O)
            val o = (0 until 3).map { k -> branch(s, "O", Vec3(cos(t), sin(t) * cos(k * rad(120f)), sin(t) * sin(k * rad(120f))), S2O3_S_O) }
            angle(s, outer, o[0], label(S2O3_S_S_O))
            angle(s, o[1], o[2], label(S2O3_O_S_O))
        }.centred()

    /** Two CrO₄ tetrahedra sharing one oxygen; the bridge is bent at that oxygen. */
    private fun dichromate() =
        MoleculeBuilder().apply {
            val bridge = atom("O", Vec3.ZERO, group = true)
            val half = rad(CR2O7_BRIDGE) / 2f
            val left = branch(bridge, "Cr", Vec3(-sin(half), -cos(half), 0f), CR2O7_BRIDGING)
            val right = branch(bridge, "Cr", Vec3(sin(half), -cos(half), 0f), CR2O7_BRIDGING)
            tetraAround(left, bridge, phase = rad(60f)).forEach { branch(left, "O", it, CR2O7_TERMINAL) }
            tetraAround(right, bridge, phase = rad(0f)).forEach { branch(right, "O", it, CR2O7_TERMINAL) }
            angle(bridge, left, right, label(CR2O7_BRIDGE))
        }.centred()

    private const val HCO3_C_O = 1.26f
    private const val HCO3_C_OH = 1.34f
    private const val HCO3_ANGLE = 124.5f
    private const val S2O3_S_S = 2.01f
    private const val S2O3_S_O = 1.467f
    private const val S2O3_S_S_O = 108.5f
    private const val S2O3_O_S_O = 110.4f
    private const val CR2O7_TERMINAL = 1.61f
    private const val CR2O7_BRIDGING = 1.78f
    private const val CR2O7_BRIDGE = 126f

    private val EQUAL = L10n("图里把一样长的键都画成一根棍：它们确实一样，分不出哪个是「双键」。", "Bonds of equal length are all drawn as one stick: they really are alike, and none of them is “the double bond”.")

    private class Entry(val molecule: Molecule, val reference: Reference)

    private fun entry(
        id: String, name: L10n, formula: String, written: String, builder: MoleculeBuilder, geometry: L10n, property: L10n,
        lengths: Map<String, Float>, source: Sourced, line: L10n? = null, group: L10n? = null, compareWith: String? = null, compareNote: L10n? = null,
    ) = Entry(
        Molecule(
            id = id, name = name, formula = formula, condensed = written, structural = null, skeleton = Skeleton.ION,
            atoms = builder.atoms.toList(), bonds = builder.bonds.toList(), angles = builder.angles.toList(),
            geometry = geometry, group = group, property = property, compareWith = compareWith, compareNote = compareNote, source = source.full,
        ),
        Reference(lengths, source.book, line),
    )

    private val ENTRIES: List<Entry> =
        listOf(
            // ---- with hydrogen ------------------------------------------------------------------
            entry(
                "ammonium", L10n("铵根离子", "Ammonium ion"), "NH4", "NH4⁺", tetrahedral("N", "H", 1.02f),
                L10n("正四面体：N 在中心，4 个 N—H 键一样长（中子衍射测得约 1.02 Å），键角 109°28′。", "A regular tetrahedron: N in the middle, four N–H bonds of the same length (about 1.02 Å by neutron diffraction), bond angle 109°28′."),
                L10n("氨分子用孤电子对接上一个 H⁺ 就成了铵根。接上以后 4 个 N—H 键完全一样，分不出哪个是后来的。氯化铵、硝酸铵、碳酸氢铵这些铵盐是常用的氮肥；铵盐和碱共热放出氨气，用这个反应检验铵根。", "An ammonia molecule takes up an H⁺ with its lone pair and becomes ammonium. Afterwards the four N–H bonds are exactly alike: there is no telling which came last. Ammonium salts (the chloride, nitrate, hydrogencarbonate) are common nitrogen fertilisers; heated with a base they give off ammonia, which is the test for ammonium."),
                mapOf("H-N" to 1.02f),
                src(S_N, paper("ND₄Br", "Levy & Peterson, J. Am. Chem. Soc. 75, 1536 (1953)", "10.1021/ja01103a006"), paper("(NH₄)₂SO₄", "Schlemper & Hamilton, J. Chem. Phys. 44, 4498 (1966)", "10.1063/1.1726666")),
                line = L10n("氨接上一个 H⁺ 形成的阳离子；铵盐是常用的氮肥。", "The cation ammonia forms by taking up an H⁺; ammonium salts are common nitrogen fertilisers."),
            ),
            entry(
                "hydroxide", L10n("氢氧根离子", "Hydroxide ion"), "OH", "OH⁻", diatomic("O", "H", 0.95f),
                L10n("一个氧和一个氢，O—H 键长约 0.95 Å（中子衍射，Ca(OH)₂ 和 Mg(OH)₂）。", "One oxygen and one hydrogen; the O–H bond is about 0.95 Å (neutron diffraction on Ca(OH)₂ and Mg(OH)₂)."),
                L10n("碱溶液里使酚酞变红、石蕊变蓝的离子。它和 H⁺ 结合成水：H⁺ + OH⁻ = H₂O，这就是酸碱中和反应的实质。", "The ion that turns phenolphthalein red and litmus blue in alkaline solutions. It joins H⁺ to make water, H⁺ + OH⁻ = H₂O, which is what every acid–base neutralisation comes down to."),
                mapOf("H-O" to 0.95f),
                src(S_ION, paper("Ca(OH)₂", "Desgranges 等, Acta Crystallogr. B 49, 812 (1993)", "10.1107/S0108768193003556"), paper("Mg(OH)₂", "Desgranges, Calvarin & Chevrier, Acta Crystallogr. B 52, 82 (1996)", "10.1107/S0108768195008275")),
                line = L10n("碱溶液里的阴离子；和 H⁺ 结合成水。", "The anion of alkaline solutions; with H⁺ it makes water."),
            ),
            entry(
                "hydrogencarbonate", L10n("碳酸氢根离子", "Hydrogencarbonate ion"), "HCO3", "HCO3⁻", hydrogencarbonate(),
                L10n("平面形。带氢的那个 C—O 键较长（1.34 Å），另两个较短、差不多一样长（约 1.26 Å），它们之间的夹角张到约 124.5°。氢的位置 X 射线定不准：图里按一般的 O—H 键长 0.96 Å、C—O—H 约 109° 画，不是测出来的。", "Flat. The C–O bond that carries the hydrogen is the long one (1.34 Å); the other two are shorter and nearly equal (about 1.26 Å), and the angle between them opens to about 124.5°. X-rays do not fix the hydrogen well: it is drawn with the usual O–H length of 0.96 Å and a C–O–H angle of about 109°, not with measured values."),
                L10n("小苏打 NaHCO₃ 里的离子。它既能和酸反应放出 CO₂，又能和碱反应变成碳酸根。受热分解：2NaHCO₃ = Na₂CO₃ + H₂O + CO₂↑，发酵粉让面团发起来靠的就是这些 CO₂。", "The ion of baking soda, NaHCO₃. It reacts with acids to give off CO₂ and with bases to become carbonate. Heating decomposes it, 2NaHCO₃ = Na₂CO₃ + H₂O + CO₂↑: this CO₂ is what makes dough rise with baking powder."),
                mapOf("C-O" to HCO3_C_O, "C-O long" to HCO3_C_OH, "H-O" to MoleculeBuilder.O_H),
                src(S_NA, paper("NaHCO₃", "Sass & Scheuerman, Acta Crystallogr. 15, 77 (1962)", "10.1107/S0365110X62000158"), paper("KHCO₃", "Thomas, Tellgren & Olovsson, Acta Crystallogr. B 30, 1155 (1974)", "10.1107/S0567740874004481")),
                line = L10n("小苏打里的阴离子；遇酸放出二氧化碳，受热也分解出二氧化碳。", "The anion of baking soda; it gives off carbon dioxide with acid and on heating."),
                group = L10n("带氢的氧 —OH", "The oxygen with the hydrogen, –OH"),
                compareWith = "carbonate", compareNote = L10n("多一个 H：三个 C—O 键不再一样长", "One H more: the three C–O bonds are no longer equal"),
            ),
            // ---- flat: three equal bonds ----------------------------------------------------------
            entry(
                "carbonate", L10n("碳酸根离子", "Carbonate ion"), "CO3", "CO3²⁻", trigonalPlanar("C", "O", 1.283f),
                L10n("平面三角形：3 个 C—O 键完全一样长（1.28 Å），键角 120°。${EQUAL.zh}", "Trigonal planar: three C–O bonds of exactly the same length (1.28 Å), bond angle 120°. ${EQUAL.en}"),
                L10n("石灰石、大理石、贝壳的主要成分碳酸钙里的离子。遇酸放出二氧化碳：CO₃²⁻ + 2H⁺ = CO₂↑ + H₂O，用来检验碳酸盐。它和硝酸根的电子总数相同（等电子体），形状也一样。", "The ion of calcium carbonate, the main component of limestone, marble and shells. With acid it gives off carbon dioxide, CO₃²⁻ + 2H⁺ = CO₂↑ + H₂O, the test for a carbonate. It has the same total number of electrons as nitrate (the two are isoelectronic) and the same shape."),
                mapOf("C-O" to 1.283f),
                src(S_SHAPE, paper("方解石 CaCO₃", "Maslen, Streltsov & Streltsova, Acta Crystallogr. B 49, 636 (1993)", "10.1107/S0108768193002575"), paper("方解石 CaCO₃", "Markgraf & Reeder, Am. Mineral. 70, 590 (1985)", null)),
                line = L10n("石灰石、大理石里的阴离子；遇酸放出二氧化碳。", "The anion of limestone and marble; with acid it gives off carbon dioxide."),
                compareWith = "nitrate", compareNote = L10n("3 个 C—O 键一样长（1.28 Å），带 2 个负电荷", "Three equal C–O bonds (1.28 Å), charge 2−"),
            ),
            entry(
                "nitrate", L10n("硝酸根离子", "Nitrate ion"), "NO3", "NO3⁻", trigonalPlanar("N", "O", 1.245f),
                L10n("平面三角形：3 个 N—O 键完全一样长（约 1.245 Å），键角 120°。${EQUAL.zh}", "Trigonal planar: three N–O bonds of exactly the same length (about 1.245 Å), bond angle 120°. ${EQUAL.en}"),
                L10n("硝酸和硝酸盐里的离子。硝酸盐都易溶于水，所以溶解性表里硝酸盐那一行全是「溶」。硝酸钾是黑火药的成分之一，硝酸铵是氮肥。", "The ion of nitric acid and the nitrates. Every nitrate dissolves readily in water, which is why the nitrate row of a solubility table says “soluble” throughout. Potassium nitrate is one ingredient of gunpowder, ammonium nitrate a nitrogen fertiliser."),
                mapOf("N-O" to 1.245f),
                src(S_N, paper("NaNO₃", "Paul & Pryor, Acta Crystallogr. B 28, 2700 (1972)", "10.1107/S0567740872006806"), paper("Pb(NO₃)₂", "Nowotny & Heger, Acta Crystallogr. C 42, 133 (1986)", "10.1107/S0108270186097032")),
                line = L10n("硝酸和硝酸盐里的阴离子；硝酸盐都易溶于水。", "The anion of nitric acid and the nitrates; every nitrate dissolves in water."),
                compareWith = "carbonate", compareNote = L10n("3 个 N—O 键一样长（1.245 Å），带 1 个负电荷", "Three equal N–O bonds (1.245 Å), charge 1−"),
            ),
            entry(
                "nitrite", L10n("亚硝酸根离子", "Nitrite ion"), "NO2", "NO2⁻", bent("N", "O", 1.25f, 115f),
                L10n("V 形：两个 N—O 键一样长（1.25 Å），夹角约 115°。N 上还有一对孤电子对，把两个键挤得比 120° 小。", "Bent: two equal N–O bonds (1.25 Å) about 115° apart. The lone pair on N pushes the two bonds closer together than 120°."),
                L10n("亚硝酸钠 NaNO₂ 外观像食盐，也有咸味，但有毒，误当食盐使用会中毒。它是允许限量使用的肉制品防腐剂和护色剂。", "Sodium nitrite, NaNO₂, looks like table salt and tastes salty, but is toxic: mistaking it for salt causes poisoning. In limited amounts it is a permitted preservative and colour fixative for cured meat."),
                mapOf("N-O" to 1.25f),
                src(S_FOOD, paper("NaNO₂", "Gohda 等, Acta Crystallogr. B 56, 11 (2000)", "10.1107/S010876819901054X"), paper("AgNO₂", "Ohba & Saito, Acta Crystallogr. B 37, 1911 (1981)", "10.1107/S0567740881007565")),
                line = L10n("亚硝酸钠里的阴离子；有毒，限量用作肉制品的防腐剂。", "The anion of sodium nitrite; toxic, and in limited amounts a preservative for cured meat."),
            ),
            // ---- pyramids: a lone pair on the central atom ----------------------------------------------
            entry(
                "sulfite", L10n("亚硫酸根离子", "Sulfite ion"), "SO3", "SO3²⁻", pyramidal("S", "O", 1.53f, 104f),
                L10n("三角锥形：S 在锥顶，3 个 S—O 键一样长（1.53 Å），键角约 104°。S 上有一对孤电子对，所以它不像碳酸根那样是平的。", "A trigonal pyramid: S at the apex, three equal S–O bonds (1.53 Å), bond angle about 104°. The lone pair on S is why it is not flat like carbonate."),
                L10n("有还原性，容易被氧气等氧化成硫酸根，所以亚硫酸盐放久了会变质。遇强酸放出二氧化硫：SO₃²⁻ + 2H⁺ = SO₂↑ + H₂O。", "A reducing agent, readily oxidised to sulfate by oxygen and other oxidants, so sulfites spoil on keeping. With a strong acid it gives off sulfur dioxide: SO₃²⁻ + 2H⁺ = SO₂↑ + H₂O."),
                mapOf("O-S" to 1.53f),
                src(S_S, paper("MgSO₃·6H₂O", "Andersen & Lindqvist, Acta Crystallogr. C 40, 584 (1984)", "10.1107/S0108270184004972"), paper("MgSO₃·6H₂O", "Bats, Fuess & Elerman, Acta Crystallogr. B 42, 552 (1986)", "10.1107/S0108768186097719")),
                line = L10n("亚硫酸盐里的阴离子；容易被氧化成硫酸根。", "The anion of the sulfites; readily oxidised to sulfate."),
                compareWith = "sulfate", compareNote = L10n("3 个氧：三角锥，S—O 1.53 Å", "Three oxygens: a pyramid, S–O 1.53 Å"),
            ),
            entry(
                "chlorate", L10n("氯酸根离子", "Chlorate ion"), "ClO3", "ClO3⁻", pyramidal("Cl", "O", 1.485f, 106.4f),
                L10n("三角锥形：Cl 在锥顶，3 个 Cl—O 键一样长（约 1.485 Å），键角 106.4°。", "A trigonal pyramid: Cl at the apex, three equal Cl–O bonds (about 1.485 Å), bond angle 106.4°."),
                L10n("氯酸钾 KClO₃ 和二氧化锰混合加热放出氧气：2KClO₃ = 2KCl + 3O₂↑，是实验室制氧气的方法之一。氯酸盐是强氧化剂，和可燃物混在一起受撞击会爆炸。", "Potassium chlorate, KClO₃, heated with manganese dioxide gives off oxygen, 2KClO₃ = 2KCl + 3O₂↑, one laboratory way of making oxygen. Chlorates are strong oxidisers: mixed with something combustible they explode on impact."),
                mapOf("Cl-O" to 1.485f),
                src(S_O2, paper("KClO₃", "Danielsen, Hazell & Larsen, Acta Crystallogr. B 37, 913 (1981)", "10.1107/S0567740881004573"), paper("RbClO₃", "Brunton, Mater. Res. Bull. 8, 791 (1973)", "10.1016/0025-5408(73)90185-2")),
                line = L10n("氯酸钾里的阴离子；加热氯酸钾可以制氧气。", "The anion of potassium chlorate, which gives oxygen when heated."),
                compareWith = "perchlorate", compareNote = L10n("3 个氧：三角锥，Cl—O 1.485 Å", "Three oxygens: a pyramid, Cl–O 1.485 Å"),
            ),
            // ---- tetrahedra ------------------------------------------------------------------------
            entry(
                "sulfate", L10n("硫酸根离子", "Sulfate ion"), "SO4", "SO4²⁻", tetrahedral("S", "O", 1.473f),
                L10n("正四面体：S 在中心，4 个 S—O 键一样长（1.47 Å），键角 109°28′。${EQUAL.zh}", "A regular tetrahedron: S in the middle, four equal S–O bonds (1.47 Å), bond angle 109°28′. ${EQUAL.en}"),
                L10n("硫酸和硫酸盐里的离子。检验它：先加稀盐酸，再加氯化钡溶液，出现不溶于酸的白色沉淀：Ba²⁺ + SO₄²⁻ = BaSO₄↓。石膏、重晶石、明矾、胆矾里都有它。", "The ion of sulfuric acid and the sulfates. To test for it, add dilute hydrochloric acid and then barium chloride solution: a white precipitate that acid does not dissolve, Ba²⁺ + SO₄²⁻ = BaSO₄↓. Gypsum, barite, alum and blue vitriol all contain it."),
                mapOf("O-S" to 1.473f),
                src(S_S, paper("K₂SO₄", "McGinnety, Acta Crystallogr. B 28, 2845 (1972)", "10.1107/S0567740872007022"), paper("硬石膏 CaSO₄", "Hawthorne & Ferguson, Can. Mineral. 13, 289 (1975)", null)),
                line = L10n("硫酸和硫酸盐里的阴离子；用氯化钡溶液检验。", "The anion of sulfuric acid and the sulfates; tested for with barium chloride solution."),
                compareWith = "sulfite", compareNote = L10n("4 个氧：正四面体，S—O 1.47 Å", "Four oxygens: a tetrahedron, S–O 1.47 Å"),
            ),
            entry(
                "phosphate", L10n("磷酸根离子", "Phosphate ion"), "PO4", "PO4³⁻", tetrahedral("P", "O", 1.54f),
                L10n("正四面体：P 在中心，4 个 P—O 键一样长（1.54 Å），键角 109°28′。${EQUAL.zh}", "A regular tetrahedron: P in the middle, four equal P–O bonds (1.54 Å), bond angle 109°28′. ${EQUAL.en}"),
                L10n("磷酸 H₃PO₄ 失去 3 个 H⁺ 后的离子。骨骼和牙齿的主要成分是含磷酸根的羟基磷灰石；磷肥、DNA 和 RNA 的骨架里也都有磷酸根（或它形成的酯）。", "What is left of phosphoric acid, H₃PO₄, after losing three H⁺. Bones and teeth are mainly hydroxyapatite, which contains phosphate; phosphate fertilisers and the backbones of DNA and RNA contain it too (there as its esters)."),
                mapOf("O-P" to 1.54f),
                src(S_SHAPE, paper("Ag₃PO₄", "Ng, Calvo & Faggiani, Acta Crystallogr. B 34, 898 (1978)", "10.1107/S0567740878014570"), paper("γ-Li₃PO₄", "Wang 等, J. Solid State Chem. 115, 313 (1995)", "10.1006/jssc.1995.1140")),
                line = L10n("磷酸盐里的阴离子；骨骼、磷肥和 DNA 里都有它。", "The anion of the phosphates; found in bones, fertilisers and DNA."),
            ),
            entry(
                "perchlorate", L10n("高氯酸根离子", "Perchlorate ion"), "ClO4", "ClO4⁻", tetrahedral("Cl", "O", 1.44f),
                L10n("正四面体：Cl 在中心，4 个 Cl—O 键一样长（1.44 Å），键角 109°28′。", "A regular tetrahedron: Cl in the middle, four equal Cl–O bonds (1.44 Å), bond angle 109°28′."),
                L10n("高氯酸 HClO₄ 是最强的含氧酸之一。和氯酸根相比，氧多了一个，Cl—O 键反而更短（1.44 Å 对 1.485 Å）。高氯酸铵是固体火箭推进剂里常用的氧化剂。", "Perchloric acid, HClO₄, is one of the strongest oxoacids. Compared with chlorate there is one oxygen more, yet the Cl–O bonds are shorter (1.44 Å against 1.485 Å). Ammonium perchlorate is an oxidiser commonly used in solid rocket propellants."),
                mapOf("Cl-O" to 1.44f),
                src(S_PERCHLORATE, paper("KClO₄（120 K）", "Marabello 等, Acta Crystallogr. A 60, 494 (2004)", "10.1107/S0108767304015260"), paper("LiClO₄（173 K）", "Henderson & Brooks, Inorg. Chem. 42, 4522 (2003)", "10.1021/ic034518q")),
                line = L10n("高氯酸盐里的阴离子；高氯酸铵是固体火箭里常用的氧化剂。", "The anion of the perchlorates; ammonium perchlorate is an oxidiser commonly used in solid rockets."),
                compareWith = "chlorate", compareNote = L10n("4 个氧：正四面体，Cl—O 1.44 Å", "Four oxygens: a tetrahedron, Cl–O 1.44 Å"),
            ),
            entry(
                "permanganate", L10n("高锰酸根离子", "Permanganate ion"), "MnO4", "MnO4⁻", tetrahedral("Mn", "O", 1.61f),
                L10n("正四面体：Mn 在中心，4 个 Mn—O 键一样长（约 1.61 Å），键角 109°28′。", "A regular tetrahedron: Mn in the middle, four equal Mn–O bonds (about 1.61 Å), bond angle 109°28′."),
                L10n("高锰酸钾溶液的紫红色就是它的颜色。在酸性溶液里它是强氧化剂，自己被还原成几乎无色的 Mn²⁺，所以能使它褪色的物质（SO₂、Fe²⁺、乙烯、草酸）都有还原性。加热高锰酸钾可以制氧气。", "The purple of potassium permanganate solution is the colour of this ion. In acid it is a strong oxidising agent and is reduced to the almost colourless Mn²⁺, so whatever decolourises it (SO₂, Fe²⁺, ethene, oxalic acid) is a reducing agent. Heating potassium permanganate gives oxygen."),
                mapOf("Mn-O" to 1.61f),
                src(S_O2, paper("KMnO₄（120 K）", "Marabello 等, Acta Crystallogr. A 60, 494 (2004)", "10.1107/S0108767304015260"), paper("AgMnO₄", "Chang & Jansen, Z. Kristallogr. 169, 295 (1984)", "10.1524/zkri.1984.169.1-4.295")),
                line = L10n("高锰酸钾溶液的紫红色就是它；酸性溶液里的强氧化剂。", "The purple of potassium permanganate solution; a strong oxidising agent in acid."),
            ),
            entry(
                "chromate", L10n("铬酸根离子", "Chromate ion"), "CrO4", "CrO4²⁻", tetrahedral("Cr", "O", 1.645f),
                L10n("正四面体：Cr 在中心，4 个 Cr—O 键一样长（约 1.645 Å），键角 109°28′。", "A regular tetrahedron: Cr in the middle, four equal Cr–O bonds (about 1.645 Å), bond angle 109°28′."),
                L10n("黄色。加酸，两个铬酸根脱去一个氧，连成橙色的重铬酸根：2CrO₄²⁻ + 2H⁺ ⇌ Cr₂O₇²⁻ + H₂O；加碱又变回黄色。课本用这个颜色变化讲浓度对化学平衡的影响。", "Yellow. With acid, two chromate ions lose one oxygen between them and join into the orange dichromate ion, 2CrO₄²⁻ + 2H⁺ ⇌ Cr₂O₇²⁻ + H₂O; with base the yellow returns. Textbooks use this colour change to show how concentration shifts an equilibrium."),
                mapOf("Cr-O" to 1.645f),
                src(S_RATE, paper("K₂CrO₄", "McGinnety, Acta Crystallogr. B 28, 2845 (1972)", "10.1107/S0567740872007022"), paper("Na₂CrO₄", "Nimmo, Acta Crystallogr. B 37, 431 (1981)", "10.1107/S056774088100318X")),
                line = L10n("黄色；加酸变成橙色的重铬酸根。", "Yellow; acid turns it into the orange dichromate ion."),
                compareWith = "dichromate", compareNote = L10n("一个四面体 · 黄色", "One tetrahedron · yellow"),
            ),
            entry(
                "dichromate", L10n("重铬酸根离子", "Dichromate ion"), "Cr2O7", "Cr2O7²⁻", dichromate(),
                L10n("两个 CrO₄ 四面体共用一个氧原子。外侧的 6 个 Cr—O 键短（1.61 Å），连到中间那个氧的两个键长得多（1.78 Å）。桥是弯的：Cr—O—Cr 在重铬酸钾里约 126°，在别的盐里从 123° 到 135° 不等。", "Two CrO₄ tetrahedra sharing one oxygen atom. The six outer Cr–O bonds are short (1.61 Å); the two bonds to the shared oxygen are much longer (1.78 Å). The bridge is bent: Cr–O–Cr is about 126° in potassium dichromate and anywhere from 123° to 135° in other salts."),
                L10n("橙色。酸性溶液里的强氧化剂，自己被还原成绿色的 Cr³⁺；早期检查酒后驾车的仪器利用的就是乙醇使它变色。六价铬的化合物有毒、致癌，用完要专门回收处理。", "Orange. A strong oxidising agent in acid, itself reduced to green Cr³⁺; early breath tests for drink-driving relied on ethanol changing its colour. Chromium(VI) compounds are toxic and carcinogenic and must be collected for proper disposal."),
                mapOf("Cr-O" to CR2O7_TERMINAL, "Cr-O long" to CR2O7_BRIDGING),
                src(S_RATE, paper("K₂Cr₂O₇", "Weakley 等, Acta Crystallogr. B 60, 705 (2004)", "10.1107/S010876810402333X"), paper("K₂Cr₂O₇", "Brunton, Mater. Res. Bull. 8, 271 (1973)", "10.1016/0025-5408(73)90004-4")),
                line = L10n("橙色；酸性溶液里的强氧化剂，加碱变回黄色的铬酸根。", "Orange; a strong oxidising agent in acid, turned back into yellow chromate by base."),
                group = L10n("两个四面体共用的氧（桥氧）", "The bridging oxygen, shared by both tetrahedra"),
                compareWith = "chromate", compareNote = L10n("两个四面体共用一个氧 · 橙色", "Two tetrahedra sharing an oxygen · orange"),
            ),
            entry(
                "thiosulfate", L10n("硫代硫酸根离子", "Thiosulfate ion"), "S2O3", "S2O3²⁻", thiosulfate(),
                L10n("硫酸根的一个氧换成了硫：中心的 S 连着 3 个 O（S—O 1.47 Å）和 1 个 S（S—S 2.01 Å）。两个硫原子不一样，外面那个硫只连着中心的硫。", "A sulfate with one oxygen replaced by sulfur: the central S carries three O (S–O 1.47 Å) and one S (S–S 2.01 Å). The two sulfur atoms are different, and the outer one is bonded to the central sulfur only."),
                L10n("遇酸分解，溶液变浑浊并放出 SO₂：S₂O₃²⁻ + 2H⁺ = S↓ + SO₂↑ + H₂O，课本用变浑浊的快慢研究浓度、温度对反应速率的影响。它能把碘还原成 I⁻，用于滴定；从前冲洗胶卷用的「大苏打」定影液也是它的钠盐。", "Acid decomposes it: the solution turns cloudy and gives off SO₂, S₂O₃²⁻ + 2H⁺ = S↓ + SO₂↑ + H₂O; textbooks time the clouding to study how concentration and temperature change a reaction rate. It reduces iodine to I⁻, which is used in titrations, and its sodium salt was the “hypo” that fixed photographic film."),
                mapOf("O-S" to S2O3_S_O, "S-S" to S2O3_S_S),
                src(S_RATE, paper("Na₂S₂O₃·5H₂O", "Lisensky & Levy, Acta Crystallogr. B 34, 1975 (1978)", "10.1107/S0567740878007116"), paper("MgS₂O₃·6H₂O", "Elerman, Fuess & Joswig, Acta Crystallogr. B 38, 1799 (1982)", "10.1107/S0567740882007225")),
                line = L10n("硫代硫酸钠（大苏打）里的阴离子；遇酸析出硫并放出二氧化硫。", "The anion of sodium thiosulfate (“hypo”); acid makes it deposit sulfur and give off sulfur dioxide."),
                group = L10n("外面的硫原子", "The outer sulfur atom"),
            ),
            entry(
                "tetrafluoroborate", L10n("四氟硼酸根离子", "Tetrafluoroborate ion"), "BF4", "BF4⁻", tetrahedral("B", "F", 1.39f),
                L10n("正四面体：B 在中心，4 个 B—F 键一样长（1.39 Å），键角 109°28′。", "A regular tetrahedron: B in the middle, four equal B–F bonds (1.39 Å), bond angle 109°28′."),
                L10n("BF₃ 的硼只有 6 个价电子，再接受 F⁻ 的一对电子就成了 BF₄⁻，新形成的是配位键；形成以后 4 个 B—F 键完全一样。平面三角形的 BF₃ 就这样变成了正四面体。", "The boron of BF₃ has only six valence electrons; accepting an electron pair from F⁻ turns it into BF₄⁻. The new bond is a coordinate bond, yet afterwards the four B–F bonds are exactly alike. This is how flat, triangular BF₃ becomes a tetrahedron."),
                mapOf("B-F" to 1.39f),
                src(S_COMPLEX, paper("NaBF₄", "Brunton, Acta Crystallogr. B 24, 1703 (1968)", "10.1107/S0567740868004905"), paper("LiBF₄（200 K）", "Matsumoto 等, J. Phys. Chem. B 110, 2138 (2006)", "10.1021/jp0564795")),
                line = L10n("BF₃ 再接受一个 F⁻ 形成的阴离子，正四面体。", "The anion BF₃ forms by accepting one more F⁻; a tetrahedron."),
                compareWith = "bf3", compareNote = L10n("多一个 F⁻：正四面体，B—F 1.39 Å", "One F⁻ more: a tetrahedron, B–F 1.39 Å"),
            ),
            // ---- octahedron, lines, pairs -------------------------------------------------------------
            entry(
                "hexafluorophosphate", L10n("六氟磷酸根离子", "Hexafluorophosphate ion"), "PF6", "PF6⁻", octahedral("P", "F", 1.59f),
                L10n("正八面体：P 在中心，6 个 P—F 键一样长（低温下测得 1.59 Å），相邻的键互成 90°。", "A regular octahedron: P in the middle, six equal P–F bonds (1.59 Å, measured at low temperature), neighbouring bonds at 90°."),
                L10n("锂离子电池电解液里最常用的锂盐 LiPF₆ 的阴离子。6 个氟把磷包在正中，负电荷分散在整个离子上，所以它和 Li⁺ 结合得松，Li⁺ 容易在电解液里移动。它怕水：遇水会分解出有腐蚀性的 HF，所以电池必须在干燥的环境里生产。", "The anion of LiPF₆, the lithium salt most used in the electrolyte of lithium-ion batteries. Six fluorines enclose the phosphorus and the negative charge is spread over the whole ion, so it holds Li⁺ only loosely and Li⁺ moves easily through the electrolyte. It cannot stand water: with water it breaks down and releases corrosive HF, which is why cells have to be made in dry rooms."),
                mapOf("F-P" to 1.59f),
                src(S_VSEPR, paper("[N(C₄H₉)₄]PF₆（110 K）", "Stein & Goldberg, Acta Crystallogr. E 61, o272 (2005)", "10.1107/S1600536805000462"), paper("[N(C₂H₅)₄]PF₆（100 K）", "Cook 等, Chem. Sci. 15, 4478 (2024)", "10.1039/D3SC02611F")),
                line = L10n("锂离子电池电解液里 LiPF₆ 的阴离子，正八面体。", "The anion of LiPF₆ in lithium-ion battery electrolyte; an octahedron."),
                compareWith = "pf5", compareNote = L10n("6 个 F：正八面体，6 个键一样长（1.59 Å）", "Six F: an octahedron, six equal bonds (1.59 Å)"),
            ),
            entry(
                "thiocyanate", L10n("硫氰酸根离子", "Thiocyanate ion"), "SCN", "SCN⁻", linear("S", "C", "N", 1.645f, 1.173f, rightOrder = 3),
                L10n("直线形：碳在中间，硫和氮在两头。S—C 1.645 Å，C—N 1.173 Å，两个键不一样长。图里画成 S—C≡N，这只是一种写法：实测的 S—C 比一般的单键短，C—N 比一般的三键稍长。", "Linear: carbon in the middle, sulfur and nitrogen at the ends. S–C is 1.645 Å and C–N 1.173 Å, two different bonds. The picture shows S–C≡N, which is only one way of writing it: the measured S–C is shorter than an ordinary single bond and C–N a little longer than an ordinary triple bond."),
                L10n("遇 Fe³⁺ 溶液立刻变成血红色：Fe³⁺ + 3SCN⁻ ⇌ Fe(SCN)₃，这是检验 Fe³⁺ 最常用的方法；Fe²⁺ 没有这个反应。", "It turns a solution of Fe³⁺ blood-red at once, Fe³⁺ + 3SCN⁻ ⇌ Fe(SCN)₃: the usual test for Fe³⁺. Fe²⁺ does not react this way."),
                mapOf("C-S" to 1.645f, "C-N" to 1.173f),
                src(S_FE, paper("NaSCN", "Bats, Coppens & Kvick, Acta Crystallogr. B 33, 1534 (1977)", "10.1107/S0567740877006451"), paper("NH₄SCN（81 K）", "Bats & Coppens, Acta Crystallogr. B 33, 1542 (1977)", "10.1107/S0567740877006463")),
                line = L10n("遇 Fe³⁺ 变血红色，用来检验 Fe³⁺。", "Turns blood-red with Fe³⁺: the test for Fe³⁺."),
                compareWith = "azide", compareNote = L10n("两头不同：两个键不一样长", "Different ends: two unequal bonds"),
            ),
            entry(
                "azide", L10n("叠氮根离子", "Azide ion"), "N3", "N3⁻", linear("N", "N", "N", 1.165f, 1.165f, leftOrder = 2, rightOrder = 2),
                L10n("直线形：3 个氮原子排成一条线，两个 N—N 键完全一样长（约 1.165 Å）。", "Linear: three nitrogen atoms in a row, the two N–N bonds exactly equal (about 1.165 Å)."),
                L10n("和 CO₂ 的电子总数相同（等电子体），形状也一样。叠氮化钠 NaN₃ 受热或受撞击迅速分解，放出大量氮气：2NaN₃ = 2Na + 3N₂↑，早期的汽车安全气囊靠它充气。叠氮化物有剧毒。", "It has the same total number of electrons as CO₂ (they are isoelectronic) and the same shape. Sodium azide, NaN₃, decomposes rapidly when heated or struck and releases a large volume of nitrogen, 2NaN₃ = 2Na + 3N₂↑, which inflated early car airbags. Azides are highly toxic."),
                mapOf("N-N" to 1.165f),
                src(S_VSEPR, paper("NaN₃", "Stevens & Hope, Acta Crystallogr. A 33, 723 (1977)", "10.1107/S0567739477001855"), paper("RbN₃、CsN₃", "Müller, Z. Anorg. Allg. Chem. 392, 159 (1972)", null)),
                compareWith = "thiocyanate", compareNote = L10n("两头相同：两个键一样长", "Identical ends: two equal bonds"),
            ),
            entry(
                "triiodide", L10n("三碘离子", "Triiodide ion"), "I3", "I3⁻", linear("I", "I", "I", 2.93f, 2.93f),
                L10n("直线形：3 个碘原子排成一条线，I—I 约 2.93 Å。中间的碘周围有 5 对电子，3 对孤电子对占据赤道上的三个位置，所以两个键只能一上一下排成直线。这个离子很软：在 CsI₃ 里它被周围的离子拉成一长一短（2.84 和 3.04 Å）。", "Linear: three iodine atoms in a row, I–I about 2.93 Å. The middle iodine has five electron pairs around it; three lone pairs take the equatorial positions, which leaves the two bonds pointing opposite ways in a straight line. The ion is soft: in CsI₃ its surroundings pull it into one long and one short bond (2.84 and 3.04 Å)."),
                L10n("碘几乎不溶于水，却易溶于碘化钾溶液，因为 I₂ + I⁻ ⇌ I₃⁻。医用碘酒和实验室常用的碘—碘化钾溶液里，碘主要以这种离子存在。", "Iodine hardly dissolves in water yet dissolves readily in potassium iodide solution, because I₂ + I⁻ ⇌ I₃⁻. In medical tincture of iodine and in the iodine–potassium iodide solution used in laboratories, most of the iodine is present as this ion."),
                mapOf("I-I" to 2.93f),
                src(S_VSEPR, paper("KI₃·H₂O", "Thomas & Moore, Acta Crystallogr. B 36, 2869 (1980)", "10.1107/S0567740880010448"), paper("CsI₃", "Runsink, Swen-Walstra & Migchelsen, Acta Crystallogr. B 28, 1331 (1972)", "10.1107/S0567740872004248")),
            ),
            entry(
                "peroxide_ion", L10n("过氧根离子", "Peroxide ion"), "O2", "O2²⁻", diatomic("O", "O", 1.49f),
                L10n("两个氧原子连在一起，O—O 键长 1.49 Å，比氧气分子里的（1.21 Å）长得多：是单键。", "Two oxygen atoms joined to each other; the O–O bond is 1.49 Å, far longer than in the oxygen molecule (1.21 Å): a single bond."),
                L10n("过氧化钠 Na₂O₂ 里的阴离子。两个氧是一个整体，带 2 个负电荷，所以 Na₂O₂ 里阳离子和阴离子的个数比是 2∶1。Na₂O₂ 和水、和 CO₂ 反应都放出氧气，用在呼吸面具和潜水艇里供氧。", "The anion of sodium peroxide, Na₂O₂. The two oxygens are one unit with a charge of 2−, so Na₂O₂ has two cations for every anion. Na₂O₂ gives off oxygen with both water and CO₂, and supplies oxygen in breathing masks and submarines."),
                mapOf("O-O" to 1.49f),
                src(S_NA, paper("BaO₂", "VerNooy, Acta Crystallogr. C 49, 433 (1993)", "10.1107/S0108270192008692"), paper("Na₂O₂", "Tallman, Margrave & Bailey, J. Am. Chem. Soc. 79, 2979 (1957)", "10.1021/ja01568a087")),
            ),
        )

    /** Reactions of the library that make, use up or test for the ion (v1.81.0); the card offers them as buttons. */
    private val REACTIONS: Map<String, List<String>> =
        mapOf(
            "ammonium" to listOf("n_6", "n_8", "n_12"),
            "hydroxide" to listOf("na_19", "cu_3"),
            "hydrogencarbonate" to listOf("na_5", "na_13", "na_14"),
            "carbonate" to listOf("ca_1", "na_12", "na_21"),
            "nitrate" to listOf("n_4", "n_14"),
            "nitrite" to listOf("n_15"),
            "sulfite" to listOf("s_12"),
            "chlorate" to listOf("o_3", "cl_11"),
            "sulfate" to listOf("ba_1", "s_11"),
            "permanganate" to listOf("o_2", "mn_6"),
            "dichromate" to listOf("cr_3", "cr_6"), "chromate" to listOf("cr_6"),
        "phosphate" to listOf("p_8"), "thiosulfate" to listOf("s_16", "s_17"), "thiocyanate" to listOf("fe_17"), "triiodide" to listOf("i_6"),
        "azide" to listOf("n_16"), "tetrafluoroborate" to listOf("b_6"),
            "peroxide_ion" to listOf("na_2", "na_4", "na_11"),
        )

    val ALL: List<Molecule> = ENTRIES.map { e -> REACTIONS[e.molecule.id]?.let { e.molecule.copy(reactionIds = it) } ?: e.molecule }

    val REFERENCE: Map<String, Reference> = ENTRIES.associate { it.molecule.id to it.reference }
}
