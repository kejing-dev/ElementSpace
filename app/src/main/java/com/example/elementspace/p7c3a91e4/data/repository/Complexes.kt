package com.example.elementspace.p7c3a91e4.data.repository

import com.example.elementspace.p7c3a91e4.domain.model.CrystalField
import com.example.elementspace.p7c3a91e4.domain.model.FieldShape
import com.example.elementspace.p7c3a91e4.domain.model.L10n
import com.example.elementspace.p7c3a91e4.domain.model.MolBond
import com.example.elementspace.p7c3a91e4.domain.model.Molecule
import com.example.elementspace.p7c3a91e4.domain.model.Skeleton
import com.example.elementspace.p7c3a91e4.domain.model.Vec3
import com.example.elementspace.p7c3a91e4.domain.usecase.MoleculeBuilder
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Coordination complexes (v1.26.0): a metal in the middle and the ligands that give it electron pairs.
 *
 * Which complexes and what they do: 人教版 选择性必修2 第三章第四节「配合物与超分子」 ([Cu(NH₃)₄]²⁺,
 * [Ag(NH₃)₂]⁺, the cyanoferrates) and Greenwood & Earnshaw, Chemistry of the Elements (2nd ed.), the
 * chapter of each metal. Shapes are the ideal ones (square, octahedron, tetrahedron, trigonal
 * bipyramid, sandwich); metal–ligand distances are measured ones, each from the paper named in the
 * entry (DOIs checked against Crossref, 2026-12-04). [REFERENCE] keeps the numbers for the tests.
 *
 * v1.82.0 adds seventeen: the aqua ions of Co²⁺, Fe²⁺, Fe³⁺, Cr³⁺ and Al³⁺, [CoCl₄]²⁻, [CuCl₄]²⁻, [Zn(NH₃)₄]²⁺,
 * [Ni(NH₃)₆]²⁺, [Ni(CN)₄]²⁻, [PtCl₄]²⁻, [AlF₆]³⁻, [SiF₆]²⁻, [Au(CN)₂]⁻, [Ag(CN)₂]⁻, [Fe(CN)₆]³⁻ and [Fe(C₂O₄)₃]³⁻.
 * Each metal–donor length is the value two independent crystal-structure determinations agree on; both papers
 * are named on the card (DOIs checked against Crossref, 2026-12-09) and the CIF-by-CIF record is in the factory,
 * apps/element-space/polish/v1.82.0-complex-sources.md. The hydrogens of the water and ammonia ligands are drawn
 * as in the free molecules: they were measured for only a few of these ions, and the cards say so.
 *
 * The metal and the atoms bonded to it are marked as the "group", so the card's highlight switch
 * shows the coordination bonds.
 */
object Complexes {
    /**
     * [lengths]: bond lengths of the model (Å) by sorted element pair ("C-O long" is a second length of one pair).
     * [line] and [book] (v1.82.0): the one line and its source shown in 碰一碰 for a complex ion of two elements.
     */
    data class Reference(val lengths: Map<String, Float>, val line: L10n? = null, val book: L10n? = null)

    private const val N_H = 1.01f

    private val S_PEP = L10n("人教版高中化学 选择性必修2 第三章第四节「配合物与超分子」", "PEP Structure of Matter, Ch. 3 §4 (Complexes and supramolecules)")

    private fun pep(zh: String, en: String) = L10n("人教版高中化学 $zh", "PEP $en")

    private fun greenwood(chapter: Int, metal: String) = L10n("Greenwood & Earnshaw《元素化学》第 $chapter 章（$metal）", "Greenwood & Earnshaw, Chemistry of the Elements, ch. $chapter ($metal)")

    private fun paper(text: String, doi: String) = L10n("$text，doi:$doi", "${english(text)}, doi:$doi")

    /** The English of a citation written once, in Chinese punctuation, with its few Chinese words. */
    private fun english(text: String) =
        text.replace("键长：", "Bond lengths: ").replace("抗肿瘤：", "Antitumour activity: ").replace("发现：", "Discovery: ")
            .replace("冰晶石 ", "cryolite ").replace("中子", "neutron").replace("（", " (").replace("）", ")").replace("，", ", ").replace(" 等,", " et al.,")

    private fun src(vararg parts: L10n) = L10n(parts.joinToString("；") { it.zh }, parts.joinToString("; ") { it.en })

    private fun rad(degrees: Float) = degrees * PI.toFloat() / 180f

    private val SQUARE = listOf(Vec3(1f, 0f, 0f), Vec3(0f, 1f, 0f), Vec3(-1f, 0f, 0f), Vec3(0f, -1f, 0f))
    private val OCTAHEDRON = SQUARE + listOf(Vec3(0f, 0f, 1f), Vec3(0f, 0f, -1f))

    /** NH₃ bonded through N: the three H point away from the metal. */
    private fun MoleculeBuilder.ammine(metal: Int, direction: Vec3, length: Float): Int {
        val n = branch(metal, "N", direction, length, group = true)
        tetraAround(n, metal).forEach { branch(n, "H", it, N_H) }
        return n
    }

    /** CO or CN⁻ bonded through carbon, in a straight line with the metal. */
    private fun MoleculeBuilder.carbonLigand(metal: Int, direction: Vec3, other: String, toMetal: Float, inner: Float): Int {
        val c = branch(metal, "C", direction, toMetal, group = true)
        branch(c, other, direction, inner, order = 3)
        return c
    }

    /** H₂O bonded through O: its two H point away from the metal. */
    private fun MoleculeBuilder.aqua(metal: Int, direction: Vec3, length: Float): Int {
        val o = branch(metal, "O", direction, length, group = true)
        tetraAround(o, metal).take(2).forEach { branch(o, "H", it, MoleculeBuilder.O_H) }
        return o
    }

    /** Four water molecules close in the square, two further away above and below (the Jahn–Teller distortion). */
    private fun hexaaquaCopper() =
        MoleculeBuilder().apply {
            val cu = atom("Cu", Vec3.ZERO, group = true)
            val near = SQUARE.map { aqua(cu, it, CU_O_SHORT) }
            listOf(Vec3(0f, 0f, 1f), Vec3(0f, 0f, -1f)).forEach { aqua(cu, it, CU_O_LONG) }
            angle(cu, near[0], near[1], "90°")
        }

    private const val CU_O_SHORT = 1.95f
    private const val CU_O_LONG = 2.29f

    private fun tetraammineCopper() =
        MoleculeBuilder().apply {
            val cu = atom("Cu", Vec3.ZERO, group = true)
            val n = SQUARE.map { ammine(cu, it, 2.03f) }
            angle(cu, n[0], n[1], "90°")
        }

    private fun diammineSilver() =
        MoleculeBuilder().apply {
            val ag = atom("Ag", Vec3.ZERO, group = true)
            val a = ammine(ag, Vec3(1f, 0f, 0f), 2.11f)
            val b = ammine(ag, Vec3(-1f, 0f, 0f), 2.11f)
            angle(ag, a, b, "180°")
        }

    private fun hexacyanoferrate(toIron: Float = 1.92f, inner: Float = 1.16f) =
        MoleculeBuilder().apply {
            val fe = atom("Fe", Vec3.ZERO, group = true)
            val c = OCTAHEDRON.map { carbonLigand(fe, it, "N", toIron, inner) }
            angle(fe, c[0], c[1], "90°")
        }

    private fun hexaammine(metal: String, length: Float) =
        MoleculeBuilder().apply {
            val m = atom(metal, Vec3.ZERO, group = true)
            val n = OCTAHEDRON.map { ammine(m, it, length) }
            angle(m, n[0], n[1], "90°")
        }

    // ---- v1.82.0 ---------------------------------------------------------------------------------

    /** Six water molecules at the corners of a regular octahedron. The H positions are the usual ones, not measured. */
    private fun hexaaqua(metal: String, length: Float) =
        MoleculeBuilder().apply {
            val m = atom(metal, Vec3.ZERO, group = true)
            val o = OCTAHEDRON.map { aqua(m, it, length) }
            angle(m, o[0], o[1], "90°")
        }

    private fun tetraammineZinc() =
        MoleculeBuilder().apply {
            val zn = atom("Zn", Vec3.ZERO, group = true)
            val n = MoleculeBuilder.TETRAHEDRAL.map { ammine(zn, it, 2.02f) }
            angle(zn, n[0], n[1], "109°28′")
        }

    /** One kind of atom on every corner: [corners] is SQUARE, OCTAHEDRON or the tetrahedron. */
    private fun halide(metal: String, ligand: String, length: Float, corners: List<Vec3>, label: String) =
        MoleculeBuilder().apply {
            val m = atom(metal, Vec3.ZERO, group = true)
            val x = corners.map { branch(m, ligand, it, length, group = true) }
            angle(m, x[0], x[1], label)
        }

    /**
     * A tetrahedron pressed flat along one axis (D2d), as in Cs₂CuCl₄: two Cl–Cu–Cl angles open to [CU_CL_OPEN]
     * and the other four close to about 100.7°, which follows from the first.
     */
    private fun flattenedCuprate() =
        MoleculeBuilder().apply {
            val cu = atom("Cu", Vec3.ZERO, group = true)
            val half = rad(CU_CL_OPEN) / 2f
            val up = listOf(1f, -1f).map { branch(cu, "Cl", Vec3(it * sin(half), cos(half), 0f), CU_CL, group = true) }
            val down = listOf(1f, -1f).map { branch(cu, "Cl", Vec3(0f, -cos(half), it * sin(half)), CU_CL, group = true) }
            angle(cu, up[0], up[1], "129°")
            angle(cu, up[0], down[0], "100.7°")
        }

    private const val CU_CL = 2.23f
    private const val CU_CL_OPEN = 129f

    private fun squareCyanide(metal: String, toMetal: Float, inner: Float) =
        MoleculeBuilder().apply {
            val m = atom(metal, Vec3.ZERO, group = true)
            val c = SQUARE.map { carbonLigand(m, it, "N", toMetal, inner) }
            angle(m, c[0], c[1], "90°")
        }

    private fun dicyanide(metal: String, toMetal: Float, inner: Float) =
        MoleculeBuilder().apply {
            val m = atom(metal, Vec3.ZERO, group = true)
            val a = carbonLigand(m, Vec3(1f, 0f, 0f), "N", toMetal, inner)
            val b = carbonLigand(m, Vec3(-1f, 0f, 0f), "N", toMetal, inner)
            angle(m, a, b, "180°")
        }

    /**
     * Three oxalate ions, each holding the iron with two oxygens (a five-membered ring Fe–O–C–C–O), arranged like
     * the blades of a propeller (D3). The six O sit on two triangles, one in front of and one behind the iron, turned
     * [OX_TWIST] against each other; with the bite angle O–Fe–O = [OX_BITE] that puts opposite O 163.7° apart
     * (measured 163–165°). Each ring is flat: C–O 1.29 Å, C–C 1.55 Å, which gives Fe–O–C 116° (measured 114–117°).
     */
    private fun ferrioxalate() =
        MoleculeBuilder().apply {
            val fe = atom("Fe", Vec3.ZERO, group = true)
            val twist = rad(OX_TWIST)
            // cos(bite) = sin²θ (1 + cos twist) − 1, θ being the angle of every Fe–O bond from the threefold axis.
            // That axis is z, towards the viewer: seen from the front it is a propeller with the iron in the middle.
            val sinT = sqrt((1f + cos(rad(OX_BITE))) / (1f + cos(twist)))
            val cosT = sqrt(1f - sinT * sinT)
            var first: Pair<Int, Int>? = null
            for (k in 0 until 3) {
                val turn = k * rad(120f)
                val a = branch(fe, "O", Vec3(sinT * cos(turn + twist / 2f), sinT * sin(turn + twist / 2f), cosT), OX_FE_O, group = true)
                val b = branch(fe, "O", Vec3(sinT * cos(turn - twist / 2f), sinT * sin(turn - twist / 2f), -cosT), OX_FE_O, group = true)
                if (first == null) first = a to b
                val along = norm(p(b) - p(a))
                val out = norm(p(a) + p(b))
                val step = (p(a).distanceTo(p(b)) - OX_C_C) / 2f
                val rise = sqrt(OX_C_O * OX_C_O - step * step)
                val ca = atom("C", p(a) + along * step + out * rise)
                val cb = atom("C", p(b) - along * step + out * rise)
                bond(a, ca)
                bond(b, cb)
                bond(ca, cb)
                // The free oxygen of each carbon: in the plane of the ring, 125.5° from the C–O bond, away from the other carbon.
                for ((c, inner, other) in listOf(Triple(ca, a, cb), Triple(cb, b, ca))) {
                    val u = norm(p(inner) - p(c))
                    val away = p(c) - p(other)
                    val v = norm(away - u * (away.x * u.x + away.y * u.y + away.z * u.z))
                    branch(c, "O", u * cos(rad(125.5f)) + v * sin(rad(125.5f)), OX_C_O_FREE, order = 2)
                }
            }
            angle(fe, first!!.first, first!!.second, "80°")
        }

    private const val OX_FE_O = 2.01f
    private const val OX_C_O = 1.29f
    private const val OX_C_O_FREE = 1.22f
    private const val OX_C_C = 1.55f
    private const val OX_BITE = 80f
    private const val OX_TWIST = 40f

    private fun norm(v: Vec3): Vec3 = v * (1f / v.length())

    /** [cis]: the two Cl next to each other (+x, +y); otherwise opposite (±x). */
    private fun platin(cis: Boolean, ptCl: Float, ptN: Float) =
        MoleculeBuilder().apply {
            val pt = atom("Pt", Vec3.ZERO, group = true)
            val chlorine = if (cis) listOf(SQUARE[0], SQUARE[1]) else listOf(SQUARE[0], SQUARE[2])
            val cl = chlorine.map { branch(pt, "Cl", it, ptCl, group = true) }
            val n = (SQUARE - chlorine.toSet()).map { ammine(pt, it, ptN) }
            if (cis) angle(pt, cl[0], cl[1], "90°") else angle(pt, cl[0], n[0], "90°")
        }

    private fun nickelCarbonyl() =
        MoleculeBuilder().apply {
            val ni = atom("Ni", Vec3.ZERO, group = true)
            val c = MoleculeBuilder.TETRAHEDRAL.map { carbonLigand(ni, it, "O", 1.838f, 1.141f) }
            angle(ni, c[0], c[1], "109°28′")
        }

    /** Three CO round the waist (1.827 Å), one above and one below (1.807 Å). */
    private fun ironCarbonyl() =
        MoleculeBuilder().apply {
            val fe = atom("Fe", Vec3.ZERO, group = true)
            val waist = (0 until 3).map { k -> carbonLigand(fe, Vec3(cos(k * rad(120f)), 0f, sin(k * rad(120f))), "O", 1.827f, 1.152f) }
            val top = carbonLigand(fe, Vec3(0f, 1f, 0f), "O", 1.807f, 1.152f)
            carbonLigand(fe, Vec3(0f, -1f, 0f), "O", 1.807f, 1.152f)
            angle(fe, waist[0], waist[1], "120°")
            angle(fe, top, waist[0], "90°")
        }

    /** Two flat C₅H₅ rings, one above and one below the iron, the carbons of one ring over those of the other. */
    private fun ferrocene() =
        MoleculeBuilder().apply {
            val fe = atom("Fe", Vec3.ZERO, group = true)
            val radius = 1.440f / (2f * sin(rad(36f)))
            val height = sqrt(2.064f * 2.064f - radius * radius)
            for (side in listOf(1f, -1f)) {
                val ring = (0 until 5).map { k -> atom("C", Vec3(radius * cos(k * rad(72f)), side * height, radius * sin(k * rad(72f))), group = true) }
                ring.forEachIndexed { k, c ->
                    bond(c, ring[(k + 1) % 5], MolBond.AROMATIC)
                    bond(fe, c)
                    branch(c, "H", Vec3(cos(k * rad(72f)), 0f, sin(k * rad(72f))), 1.104f)
                }
            }
        }

    private class Entry(val molecule: Molecule, val reference: Reference)

    private val PEP_EQUILIBRIUM = pep("选择性必修1 第二章第二节「化学平衡」", "Principles of Chemical Reactions, Ch. 2 §2 (Chemical equilibrium)")
    private val PEP_RESOURCES = pep("必修第二册 第八章第一节「自然资源的开发利用」", "High-school Chemistry Book 2, Ch. 8 §1 (Using natural resources)")

    private fun line(zh: String, en: String, book: L10n) = L10n(zh, en) to book

    /**
     * The complex ions of two or three elements, as 碰一碰 lists them (v1.82.0): one line and the book it rests on.
     * The neutral ones (Ni(CO)₄, Fe(CO)₅, ferrocene) are compounds and already have rows of their own.
     */
    private val LINES: Map<String, Pair<L10n, L10n>> =
        mapOf(
            "co_cl_4" to line("蓝色的配离子，四面体；粉红色的钴盐溶液加浓盐酸或加热就变成它。", "A blue, tetrahedral complex ion: pink cobalt solutions turn into it with concentrated hydrochloric acid or on heating.", greenwood(26, "Cobalt, Rhodium and Iridium")),
            "cu_cl_4" to line("黄色的配离子；浓的氯化铜溶液发绿，是它的黄和水合铜离子的蓝混在一起。", "A yellow complex ion: concentrated copper chloride solution is green because its yellow mixes with the blue of the aqua ion.", PEP_EQUILIBRIUM),
            "pt_cl_4" to line("红色的氯亚铂酸钾 K₂[PtCl₄] 里的配离子，平面正方形；合成顺铂的原料。", "The flat, square complex ion of red potassium tetrachloroplatinate, K₂[PtCl₄]; the starting material for cisplatin.", greenwood(27, "Nickel, Palladium and Platinum")),
            "al_f_6" to line("冰晶石 Na₃AlF₆ 里的配离子，正八面体；电解铝时用熔融的冰晶石溶解氧化铝。", "The octahedral complex ion of cryolite, Na₃AlF₆; molten cryolite dissolves the aluminium oxide when aluminium is made by electrolysis.", PEP_RESOURCES),
            "si_f_6" to line("氢氟酸腐蚀玻璃、酸又过量时生成的配离子，正八面体。", "The octahedral complex ion formed when excess hydrofluoric acid attacks glass.", greenwood(9, "Silicon")),
            "cu_nh3_4" to line("深蓝色的配离子，平面正方形；硫酸铜溶液加过量氨水得到。", "A deep-blue, flat square complex ion, made by adding excess ammonia solution to copper sulfate.", S_PEP),
            "cu_h2o_6" to line("铜盐溶液的蓝色来自它：Cu²⁺ 周围的 6 个水分子排成拉长的八面体。", "The blue of copper salt solutions: six water molecules round Cu²⁺ in a stretched octahedron.", greenwood(28, "Copper, Silver and Gold")),
            "ag_nh3_2" to line("银氨溶液里的配离子，直线形；它氧化醛，析出银镜。", "The linear complex ion of Tollens' reagent; it oxidises aldehydes and deposits a silver mirror.", S_PEP),
            "fe_cn_6" to line("黄血盐里的配离子，正八面体；遇 Fe³⁺ 生成普鲁士蓝。", "The octahedral complex ion of potassium ferrocyanide; with Fe³⁺ it gives Prussian blue.", S_PEP),
            "fe_cn_6_3" to line("赤血盐里的配离子，正八面体；遇 Fe²⁺ 生成蓝色沉淀，用来检验 Fe²⁺。", "The octahedral complex ion of potassium ferricyanide; with Fe²⁺ it gives a blue precipitate, the test for Fe²⁺.", S_PEP),
            "co_nh3_6" to line("橙黄色的配离子，正八面体；维尔纳由这类化合物提出了配位理论。", "An orange-yellow, octahedral complex ion; compounds like it led Werner to coordination theory.", greenwood(26, "Cobalt, Rhodium and Iridium")),
            "co_h2o_6" to line("钴盐溶液的粉红色来自它，正八面体。", "The pink of cobalt salt solutions; an octahedron.", greenwood(26, "Cobalt, Rhodium and Iridium")),
            "fe_h2o_6_3" to line("铁盐溶液里的水合离子，本身是极淡的紫色；它水解以后溶液才显黄色。", "The aqua ion of iron(III) solutions, itself a very pale violet; the solution turns yellow only when it hydrolyses.", greenwood(25, "Iron, Ruthenium and Osmium")),
            "fe_h2o_6_2" to line("亚铁盐溶液的浅绿色来自它；容易被氧气氧化成 Fe³⁺。", "The pale green of iron(II) solutions; oxygen readily oxidises it to Fe³⁺.", greenwood(25, "Iron, Ruthenium and Osmium")),
            "cr_h2o_6" to line("紫色的水合离子，正八面体；铬钾矾晶体的颜色来自它。", "A violet, octahedral aqua ion: the colour of chrome alum crystals.", greenwood(23, "Chromium, Molybdenum and Tungsten")),
            "al_h2o_6" to line("铝盐溶液里的水合离子，无色；它水解，溶液显酸性。", "The colourless aqua ion of aluminium salt solutions; it hydrolyses, making the solution acidic.", greenwood(7, "Aluminium, Gallium, Indium and Thallium")),
            "zn_nh3_4" to line("无色的配离子，四面体；氢氧化锌溶于过量氨水就生成它。", "A colourless, tetrahedral complex ion, formed when zinc hydroxide dissolves in excess ammonia solution.", greenwood(29, "Zinc, Cadmium and Mercury")),
            "ni_nh3_6" to line("蓝紫色的配离子，正八面体；镍盐溶液加过量氨水得到。", "A blue-violet, octahedral complex ion, made by adding excess ammonia solution to a nickel salt.", greenwood(27, "Nickel, Palladium and Platinum")),
            "ni_cn_4" to line("黄色的配离子，平面正方形，没有未成对电子。", "A yellow, flat square complex ion with no unpaired electrons.", greenwood(27, "Nickel, Palladium and Platinum")),
            "au_cn_2" to line("氰化法提金时，金溶解生成的配离子，直线形。", "The linear complex ion in which gold dissolves when it is extracted with cyanide.", greenwood(28, "Copper, Silver and Gold")),
            "ag_cn_2" to line("传统镀银液里的配离子，直线形。", "The linear complex ion of traditional silver-plating baths.", greenwood(28, "Copper, Silver and Gold")),
            "fe_ox_3" to line("翠绿色的三草酸合铁酸钾里的配离子；见光分解，可以用来测量光的强弱。", "The complex ion of emerald-green potassium tris(oxalato)ferrate; light decomposes it, which is used to measure light.", greenwood(25, "Iron, Ruthenium and Osmium")),
        )

    private fun entry(
        id: String, name: L10n, formula: String, written: String, builder: MoleculeBuilder,
        geometry: L10n, donor: L10n, property: L10n, lengths: Map<String, Float>, source: L10n,
        compareWith: String? = null, compareNote: L10n? = null,
    ) = Entry(
        Molecule(
            id = id, name = name, formula = formula, condensed = written, structural = null, skeleton = Skeleton.COMPLEX,
            atoms = builder.atoms.toList(), bonds = builder.bonds.toList(), angles = builder.angles.toList(),
            geometry = geometry, group = donor, property = property, compareWith = compareWith, compareNote = compareNote, source = source,
        ),
        Reference(lengths, LINES[id]?.first, LINES[id]?.second),
    )

    private val PLATIN_PAPER = paper("键长：Milburn & Truter, J. Chem. Soc. A 1966, 1609", "10.1039/j19660001609")

    private val ENTRIES: List<Entry> =
        listOf(
            entry(
                "cu_nh3_4", L10n("四氨合铜(II)离子", "Tetraamminecopper(II) ion"), "CuN4H12", "[Cu(NH3)4]²⁺", tetraammineCopper(),
                L10n("Cu²⁺ 在中心，4 个氨分子的氮原子各拿出一对孤电子对给它，形成 4 个配位键。4 个 N 在同一平面上，站在正方形的四个角，Cu—N 约 2.03 Å。", "Cu²⁺ sits in the middle; the nitrogen of each of four ammonia molecules gives it a lone pair, making four coordinate bonds. The four N lie in one plane at the corners of a square, Cu–N about 2.03 Å."),
                L10n("配位键 N→Cu", "Coordinate bonds N→Cu"),
                L10n("向硫酸铜溶液里滴氨水，先出现蓝色沉淀，氨水过量后沉淀溶解，变成深蓝色的透明溶液：深蓝色就是它。再加乙醇，会析出深蓝色晶体 [Cu(NH₃)₄]SO₄·H₂O。", "Add ammonia solution to copper sulfate: first a blue precipitate, then, with excess ammonia, a clear deep-blue solution. That deep blue is this ion. Adding ethanol brings out deep-blue crystals of [Cu(NH₃)₄]SO₄·H₂O."),
                mapOf("Cu-N" to 2.03f, "H-N" to N_H),
                src(S_PEP, paper("键长：Morosin, Acta Crystallogr. B 25, 19 (1969)", "10.1107/s0567740869001725")),
                compareWith = "zn_nh3_4", compareNote = L10n("Cu²⁺（9 个 d 电子）：平面正方形 · 深蓝", "Cu²⁺ (nine d electrons): a flat square · deep blue"),
            ),
            entry(
                "cu_h2o_6", L10n("六水合铜(II)离子", "Hexaaquacopper(II) ion"), "CuO6H12", "[Cu(H2O)6]²⁺", hexaaquaCopper(),
                L10n("Cu²⁺ 周围有 6 个水分子，用氧原子对着它，但不是正八面体：同一平面上的 4 个离得近（Cu—O 约 1.95 Å），上下两个离得远（约 2.29 Å），八面体被拉长了。这叫姜–泰勒畸变。", "Six water molecules surround Cu²⁺, each turned oxygen-first, but not as a regular octahedron: the four in one plane are close (Cu–O about 1.95 Å) and the two above and below are further away (about 2.29 Å). The octahedron is stretched: the Jahn–Teller distortion."),
                L10n("配位键 O→Cu", "Coordinate bonds O→Cu"),
                L10n("硫酸铜溶液的蓝色就是它的颜色。Cu²⁺ 有 9 个 d 电子，在正八面体里这些电子的排布不对称；把八面体沿一个方向拉长，能量反而更低，所以它自己就「变形」了。往溶液里加氨水，水分子被氨换掉，变成深蓝色的四氨合铜离子。", "The blue of copper sulfate solution is the colour of this ion. Cu²⁺ has nine d electrons, which cannot be arranged evenly in a regular octahedron; stretching the octahedron along one direction lowers the energy, so the ion distorts of its own accord. Add ammonia and the water molecules are replaced: the deep blue tetraamminecopper ion."),
                mapOf("Cu-O" to CU_O_SHORT, "Cu-O long" to CU_O_LONG, "H-O" to MoleculeBuilder.O_H),
                src(greenwood(28, "Copper, Silver and Gold"), paper("键长：Persson, Persson, Sandström & Ullström, J. Chem. Soc., Dalton Trans. 2002, 1256", "10.1039/b200698g")),
                compareWith = "cu_nh3_4", compareNote = L10n("6 个水，拉长的八面体 · 浅蓝", "Six waters, a stretched octahedron · pale blue"),
            ),
            entry(
                "ag_nh3_2", L10n("二氨合银(I)离子", "Diamminesilver(I) ion"), "AgN2H6", "[Ag(NH3)2]⁺", diammineSilver(),
                L10n("Ag⁺ 在中间，两个氨分子从两头用氮原子连上来，N—Ag—N 成一条直线，Ag—N 约 2.1 Å。", "Ag⁺ in the middle with an ammonia molecule bonded through nitrogen on each side; N–Ag–N is a straight line, Ag–N about 2.1 Å."),
                L10n("配位键 N→Ag", "Coordinate bonds N→Ag"),
                L10n("银氨溶液里的离子。向硝酸银溶液里滴氨水，先出沉淀，滴到沉淀刚好溶解就得到它。它能氧化醛基，自己变成银，附在试管壁上成一面镜子（银镜反应）。氯化银能溶于氨水，也是因为生成了它。", "The ion of Tollens' reagent. Add ammonia solution to silver nitrate until the first precipitate just dissolves. It oxidises an aldehyde group and is itself reduced to silver, which coats the tube as a mirror. It is also why silver chloride dissolves in ammonia solution."),
                mapOf("Ag-N" to 2.11f, "H-N" to N_H),
                src(S_PEP, greenwood(28, "Copper, Silver and Gold")),
            ),
            entry(
                "fe_cn_6", L10n("六氰合铁(II)离子（亚铁氰根）", "Hexacyanoferrate(II) ion"), "FeC6N6", "[Fe(CN)6]⁴⁻", hexacyanoferrate(),
                L10n("Fe²⁺ 在中心，6 个氰根离子用碳原子连着它，分别指向正八面体的 6 个顶点；Fe—C≡N 在一条直线上。Fe—C 约 1.92 Å，C≡N 约 1.16 Å。", "Fe²⁺ at the centre with six cyanide ions bonded through carbon, pointing to the six corners of an octahedron; each Fe–C≡N is a straight line. Fe–C about 1.92 Å, C≡N about 1.16 Å."),
                L10n("配位键 C→Fe", "Coordinate bonds C→Fe"),
                L10n("黄血盐 K₄[Fe(CN)₆] 里的离子，遇 Fe³⁺ 生成蓝色的普鲁士蓝。氰根被铁牢牢抓住，所以黄血盐毒性很低，和剧毒的氰化钾完全不同。铁是 +3 价的 [Fe(CN)₆]³⁻（赤血盐里的离子）形状相同，用来检验 Fe²⁺，同样生成蓝色沉淀。", "The ion of potassium ferrocyanide, K₄[Fe(CN)₆]; with Fe³⁺ it gives Prussian blue. The iron holds the cyanides so tightly that the salt is of low toxicity, quite unlike deadly potassium cyanide. The iron(III) ion [Fe(CN)₆]³⁻ (in potassium ferricyanide) has the same shape and is the test for Fe²⁺, again a blue precipitate."),
                mapOf("C-Fe" to 1.92f, "C-N" to 1.16f),
                src(S_PEP, greenwood(25, "Iron, Ruthenium and Osmium")),
                compareWith = "fe_cn_6_3", compareNote = L10n("铁 +2 价：Fe—C 1.92 Å · 黄血盐（黄色）", "Iron +2: Fe–C 1.92 Å · the yellow ferrocyanide"),
            ),
            entry(
                "co_nh3_6", L10n("六氨合钴(III)离子", "Hexaamminecobalt(III) ion"), "CoN6H18", "[Co(NH3)6]³⁺", hexaammine("Co", 1.96f),
                L10n("Co³⁺ 在中心，6 个氨分子的氮原子指向正八面体的 6 个顶点，Co—N 约 1.96 Å。", "Co³⁺ at the centre with the nitrogens of six ammonia molecules at the six corners of an octahedron, Co–N about 1.96 Å."),
                L10n("配位键 N→Co", "Coordinate bonds N→Co"),
                L10n("橙黄色。1893 年维尔纳研究的正是这一类钴和氨的化合物：他提出金属离子周围按固定的数目和方向结合着配体，这就是配位理论。他因此获得 1913 年诺贝尔化学奖。", "Orange-yellow. It was cobalt–ammonia compounds like this that Alfred Werner studied in 1893, proposing that a metal ion binds a fixed number of ligands in fixed directions: coordination theory. It won him the 1913 Nobel Prize in Chemistry."),
                mapOf("Co-N" to 1.96f, "H-N" to N_H),
                src(greenwood(26, "Cobalt, Rhodium and Iridium"), L10n("1913 年诺贝尔化学奖（Alfred Werner）", "Nobel Prize in Chemistry 1913 (Alfred Werner)")),
                compareWith = "ni_nh3_6", compareNote = L10n("Co³⁺：Co—N 1.96 Å · 橙黄", "Co³⁺: Co–N 1.96 Å · orange-yellow"),
            ),
            entry(
                "cisplatin", L10n("顺铂", "Cisplatin"), "PtCl2N2H6", "cis-[PtCl2(NH3)2]", platin(cis = true, ptCl = 2.33f, ptN = 2.01f),
                L10n("Pt²⁺ 在中心，2 个 Cl⁻ 和 2 个 NH₃ 站在正方形的四个角，都在同一平面上。两个 Cl 相邻（顺式）。Pt—Cl 约 2.33 Å，Pt—N 约 2.01 Å。", "Pt²⁺ at the centre with two Cl⁻ and two NH₃ at the corners of a square, all in one plane. The two Cl are next to each other (cis). Pt–Cl about 2.33 Å, Pt–N about 2.01 Å."),
                L10n("配位键 Cl→Pt、N→Pt", "Coordinate bonds Cl→Pt and N→Pt"),
                L10n("抗癌药。1965 年罗森伯格偶然发现铂电极上生成的化合物能让细菌停止分裂，1969 年报道它能抑制肿瘤，1978 年获批用于临床。进入细胞后它丢掉两个氯，铂抓住 DNA 同一条链上相邻的两个鸟嘌呤，把 DNA 折弯，细胞就没法复制了。", "An anticancer drug. In 1965 Barnett Rosenberg found by accident that compounds formed at a platinum electrode stopped bacteria dividing; in 1969 he reported that it inhibits tumours, and it was approved for clinical use in 1978. Inside a cell it loses its two chlorides and the platinum grips two neighbouring guanines on one DNA strand, kinking the DNA so the cell cannot copy it."),
                mapOf("Cl-Pt" to 2.33f, "N-Pt" to 2.01f, "H-N" to N_H),
                src(S_PEP, PLATIN_PAPER, paper("抗肿瘤：Rosenberg et al., Nature 222, 385 (1969)", "10.1038/222385a0")),
                compareWith = "transplatin", compareNote = L10n("两个 Cl 相邻：极性分子，较易溶于水，能抗癌", "Cl atoms adjacent: polar, more soluble in water, anticancer"),
            ),
            entry(
                "transplatin", L10n("反铂", "Transplatin"), "PtCl2N2H6", "trans-[PtCl2(NH3)2]", platin(cis = false, ptCl = 2.32f, ptN = 2.05f),
                L10n("和顺铂一样是平面正方形，只是两个 Cl 站在对角（反式）。Pt—Cl 约 2.32 Å，Pt—N 约 2.05 Å。", "A flat square like cisplatin, but with the two Cl at opposite corners (trans). Pt–Cl about 2.32 Å, Pt–N about 2.05 Å."),
                L10n("配位键 Cl→Pt、N→Pt", "Coordinate bonds Cl→Pt and N→Pt"),
                L10n("原子和顺铂完全一样，连接方式也一样，只是空间排列不同：这叫顺反异构。两个 Cl 在对面，它夹不住 DNA 上相邻的两个碱基，没有抗癌活性。它是非极性分子，在水里比顺铂更难溶。", "The same atoms as cisplatin, joined in the same way, only arranged differently in space: cis–trans isomerism. With its Cl atoms opposite each other it cannot grip two neighbouring bases of DNA, and it has no anticancer activity. It is non-polar and less soluble in water than cisplatin."),
                mapOf("Cl-Pt" to 2.32f, "N-Pt" to 2.05f, "H-N" to N_H),
                src(S_PEP, PLATIN_PAPER),
                compareWith = "cisplatin", compareNote = L10n("两个 Cl 相对：非极性分子，难溶于水，不能抗癌", "Cl atoms opposite: non-polar, less soluble, no anticancer activity"),
            ),
            entry(
                "ni_co_4", L10n("四羰基镍", "Nickel tetracarbonyl"), "NiC4O4", "Ni(CO)4", nickelCarbonyl(),
                L10n("镍原子（0 价）在中心，4 个一氧化碳分子用碳原子连着它，指向正四面体的 4 个顶点；Ni—C≡O 在一条直线上。Ni—C 1.84 Å，C≡O 1.14 Å。", "A nickel atom (oxidation state 0) at the centre with four carbon monoxide molecules bonded through carbon, pointing to the corners of a tetrahedron; each Ni–C≡O is a straight line. Ni–C 1.84 Å, C≡O 1.14 Å."),
                L10n("配位键 C→Ni", "Coordinate bonds C→Ni"),
                L10n("无色液体，43 ℃ 就沸腾，剧毒。镍粉在 50 ℃ 左右和一氧化碳化合成它，加热到 200 ℃ 以上又分解出纯镍。1890 年蒙德发现了它，并用这个办法提纯镍（蒙德法）。", "A colourless liquid that boils at 43 °C; extremely toxic. Nickel powder combines with carbon monoxide at about 50 °C to form it, and above 200 °C it breaks down again into pure nickel. Ludwig Mond discovered it in 1890 and used it to purify nickel (the Mond process)."),
                mapOf("C-Ni" to 1.838f, "C-O" to 1.141f),
                src(greenwood(27, "Nickel, Palladium and Platinum"), paper("键长：Hedberg, Iijima & Hedberg, J. Chem. Phys. 70, 3224 (1979)", "10.1063/1.437911")),
                compareWith = "ni_cn_4", compareNote = L10n("镍 0 价（10 个 d 电子）+ 4 个 CO：正四面体", "Nickel(0) (ten d electrons) + four CO: a tetrahedron"),
            ),
            entry(
                "fe_co_5", L10n("五羰基铁", "Iron pentacarbonyl"), "FeC5O5", "Fe(CO)5", ironCarbonyl(),
                L10n("铁原子（0 价）在中心，3 个 CO 在腰上互成 120°，另外 2 个一上一下：三角双锥。Fe—C 腰上 1.83 Å，上下 1.81 Å；C≡O 1.15 Å。", "An iron atom (oxidation state 0) at the centre with three CO round the waist 120° apart and two more above and below: a trigonal bipyramid. Fe–C 1.83 Å round the waist and 1.81 Å above and below; C≡O 1.15 Å."),
                L10n("配位键 C→Fe", "Coordinate bonds C→Fe"),
                L10n("黄色液体，有毒。铁原子自己有 8 个价电子，5 个 CO 各给 2 个，一共 18 个。很多稳定的金属羰基化合物都正好凑满 18 个电子（18 电子规则）；四羰基镍也是：10 + 4×2 = 18。", "A yellow, toxic liquid. The iron atom has 8 valence electrons and each of the five CO gives 2, making 18. Many stable metal carbonyls reach exactly 18 electrons (the 18-electron rule); nickel tetracarbonyl does too: 10 + 4×2 = 18."),
                mapOf("C-Fe" to 1.82f, "C-O" to 1.152f),
                src(greenwood(25, "Iron, Ruthenium and Osmium"), paper("键长：Beagley & Schmidling, J. Mol. Struct. 22, 466 (1974)", "10.1016/0022-2860(74)85017-9")),
            ),
            entry(
                "ferrocene", L10n("二茂铁", "Ferrocene"), "FeC10H10", "Fe(C5H5)2", ferrocene(),
                L10n("铁在中间，上下各一个平的五元碳环（环戊二烯基），像三明治。铁到 10 个碳原子的距离都一样，约 2.06 Å；环上 C—C 约 1.44 Å，5 个键一样长。", "Iron in the middle with a flat five-membered carbon ring (cyclopentadienyl) above and another below: a sandwich. The iron is the same distance, about 2.06 Å, from all ten carbons; the ring C–C bonds are all about 1.44 Å."),
                L10n("Fe 和 10 个 C 成键", "Fe bonded to all 10 C"),
                L10n("橙色晶体，有樟脑气味，非常稳定，加热到 400 ℃ 也不分解。1951 年被偶然合成出来，第二年才认出这种「夹心」结构，金属有机化学由此兴起；威尔金森和费歇尔因为这类夹心化合物获得 1973 年诺贝尔化学奖。", "Orange crystals with a camphor-like smell, remarkably stable: unchanged even at 400 °C. Made by accident in 1951, its sandwich structure was recognised the next year and launched modern organometallic chemistry; Wilkinson and Fischer shared the 1973 Nobel Prize in Chemistry for sandwich compounds."),
                mapOf("C-Fe" to 2.064f, "C-C" to 1.440f, "C-H" to 1.104f),
                src(
                    greenwood(25, "Iron, Ruthenium and Osmium"),
                    paper("发现：Kealy & Pauson, Nature 168, 1039 (1951)", "10.1038/1681039b0"),
                    paper("键长：Haaland & Nilsson, Acta Chem. Scand. 22, 2653 (1968)", "10.3891/acta.chem.scand.22-2653"),
                ),
            ),

            // ---- v1.82.0: sixteen more, lengths from two crystal-structure determinations each (polish/v1.82.0-complex-sources.md) ----
            entry(
                "co_h2o_6", L10n("六水合钴(II)离子", "Hexaaquacobalt(II) ion"), "CoO6H12", "[Co(H2O)6]²⁺", hexaaqua("Co", 2.09f),
                L10n("Co²⁺ 在中心，6 个水分子用氧原子对着它，站在正八面体的 6 个顶点，Co—O 约 2.09 Å。图里氢原子的位置是按一般的水分子画的，不是测出来的。", "Co²⁺ at the centre with six water molecules turned oxygen-first at the six corners of an octahedron, Co–O about 2.09 Å. The hydrogen atoms are drawn as in an ordinary water molecule, not from measured positions."),
                L10n("配位键 O→Co", "Coordinate bonds O→Co"),
                L10n("粉红色：氯化钴、硫酸钴溶液的颜色就是它。加浓盐酸或加热，水被氯离子换掉，变成蓝色的 [CoCl₄]²⁻；冷却或加水又变回粉红。", "Pink: the colour of cobalt chloride and cobalt sulfate solutions. Add concentrated hydrochloric acid or heat it and chloride replaces the water, giving blue [CoCl₄]²⁻; cool it or add water and the pink returns."),
                mapOf("Co-O" to 2.09f, "H-O" to MoleculeBuilder.O_H),
                src(greenwood(26, "Cobalt, Rhodium and Iridium"), paper("键长：K₂[Co(H₂O)₆](SO₄)₂，Kirfel 等, Z. Kristallogr. 213, 456 (1998)", "10.1524/zkri.1998.213.9.456"), paper("Bosi, Belardi & Ballirano, Am. Mineral. 94, 74 (2009)", "10.2138/am.2009.2898")),
                compareWith = "co_cl_4", compareNote = L10n("6 个水：八面体 · 粉红", "Six waters: an octahedron · pink"),
            ),
            entry(
                "co_cl_4", L10n("四氯合钴(II)离子", "Tetrachlorocobaltate(II) ion"), "CoCl4", "[CoCl4]²⁻", halide("Co", "Cl", 2.27f, MoleculeBuilder.TETRAHEDRAL, "109°28′"),
                L10n("Co²⁺ 在中心，4 个 Cl⁻ 指向四面体的 4 个顶点，Co—Cl 约 2.27 Å。图里画成正四面体；在晶体里它略有变形（Cs₃CoCl₅ 里键角是 107.2° 和 110.6°）。", "Co²⁺ at the centre with four Cl⁻ at the corners of a tetrahedron, Co–Cl about 2.27 Å. It is drawn regular; in crystals it is slightly distorted (angles of 107.2° and 110.6° in Cs₃CoCl₅)."),
                L10n("配位键 Cl→Co", "Coordinate bonds Cl→Co"),
                L10n("蓝色。它和粉红色的 [Co(H₂O)₆]²⁺ 在溶液里互相转化：[Co(H₂O)₆]²⁺ + 4Cl⁻ ⇌ [CoCl₄]²⁻ + 6H₂O，正反应吸热。所以加浓盐酸或加热，溶液变蓝；加水或冷却，变回粉红。这是演示浓度、温度影响化学平衡的常用实验。", "Blue. In solution it and pink [Co(H₂O)₆]²⁺ turn into each other: [Co(H₂O)₆]²⁺ + 4Cl⁻ ⇌ [CoCl₄]²⁻ + 6H₂O, the forward reaction taking in heat. So concentrated hydrochloric acid or heating turns the solution blue, and water or cooling turns it pink again: a standard demonstration of how concentration and temperature shift an equilibrium."),
                mapOf("Cl-Co" to 2.27f),
                src(greenwood(26, "Cobalt, Rhodium and Iridium"), paper("键长：Cs₃CoCl₅（10 K），Figgis & Sobolev, Acta Crystallogr. C 57, 139 (2001)", "10.1107/S0108270100017297"), paper("K₂CoCl₄，Vermin, IJdo & Verschoor, Acta Crystallogr. B 32, 3325 (1976)", "10.1107/S0567740876010236")),
                compareWith = "co_h2o_6", compareNote = L10n("4 个 Cl⁻：四面体 · 蓝", "Four Cl⁻: a tetrahedron · blue"),
            ),
            entry(
                "fe_h2o_6_3", L10n("六水合铁(III)离子", "Hexaaquairon(III) ion"), "FeO6H12", "[Fe(H2O)6]³⁺", hexaaqua("Fe", 1.99f),
                L10n("Fe³⁺ 在中心，6 个水分子的氧原子站在正八面体的 6 个顶点，Fe—O 约 1.99 Å。氢原子的位置没有可靠的测定，图里按一般的水分子画。", "Fe³⁺ at the centre with the oxygens of six water molecules at the six corners of an octahedron, Fe–O about 1.99 Å. No reliable measurement of the hydrogen positions was found; they are drawn as in an ordinary water molecule."),
                L10n("配位键 O→Fe", "Coordinate bonds O→Fe"),
                L10n("它本身是很淡的紫色，在铁铵矾晶体里能看到。铁盐溶液常见的黄色不是它的颜色：Fe³⁺ 电荷高，把水分子的 O—H 键拉得容易断开，一部分离子丢掉 H⁺（水解），水解产物才是黄色的。所以铁盐溶液显酸性，加酸抑制水解后黄色会变浅。", "The ion itself is a very pale violet, as seen in crystals of iron alum. The familiar yellow of iron(III) solutions is not its colour: the high charge of Fe³⁺ loosens the O–H bonds of its water molecules, some ions lose an H⁺ (hydrolysis), and the products are what is yellow. That is why iron(III) solutions are acidic, and why adding acid, which holds back the hydrolysis, makes the yellow fade."),
                mapOf("Fe-O" to 1.99f, "H-O" to MoleculeBuilder.O_H),
                src(greenwood(25, "Iron, Ruthenium and Osmium"), paper("键长：CsFe(SO₄)₂·12H₂O，Beattie, Best, Skelton & White, J. Chem. Soc., Dalton Trans. 1981, 2105", "10.1039/dt9810002105"), paper("Fe(NO₃)₃·9H₂O，Hair & Beattie, Inorg. Chem. 16, 245 (1977)", "10.1021/ic50168a006")),
                compareWith = "fe_h2o_6_2", compareNote = L10n("铁 +3 价：Fe—O 1.99 Å · 极淡的紫色", "Iron +3: Fe–O 1.99 Å · very pale violet"),
            ),
            entry(
                "fe_h2o_6_2", L10n("六水合铁(II)离子", "Hexaaquairon(II) ion"), "FeO6H12", "[Fe(H2O)6]²⁺", hexaaqua("Fe", 2.13f),
                L10n("Fe²⁺ 在中心，6 个水分子的氧原子站在八面体的 6 个顶点，Fe—O 平均 2.13 Å（硫酸亚铁铵里三对分别是 2.10、2.14、2.15 Å，图里画成一样长）。O—H 按 0.96 Å 画；中子衍射在 4.3 K 测得约 0.98 Å。", "Fe²⁺ at the centre with the oxygens of six water molecules at the corners of an octahedron, Fe–O 2.13 Å on average (the three pairs are 2.10, 2.14 and 2.15 Å in ammonium iron(II) sulfate; they are drawn equal). O–H is drawn at 0.96 Å; neutron diffraction at 4.3 K gives about 0.98 Å."),
                L10n("配位键 O→Fe", "Coordinate bonds O→Fe"),
                L10n("浅绿色：硫酸亚铁（绿矾）和它的溶液的颜色。它容易被空气里的氧气氧化成 Fe³⁺，所以亚铁盐溶液要现配现用，并加一点铁粉。铁的化合价从 +3 降到 +2，对水分子的吸引变弱，Fe—O 从 1.99 Å 变长到 2.13 Å。", "Pale green: the colour of iron(II) sulfate (green vitriol) and its solution. Oxygen in the air readily oxidises it to Fe³⁺, so iron(II) solutions are made fresh and kept with a little iron powder. Going from iron +3 to +2 weakens the pull on the water molecules, and Fe–O lengthens from 1.99 Å to 2.13 Å."),
                mapOf("Fe-O" to 2.13f, "H-O" to MoleculeBuilder.O_H),
                src(greenwood(25, "Iron, Ruthenium and Osmium"), paper("键长：(ND₄)₂[Fe(D₂O)₆](SO₄)₂（中子，4.3 K），Figgis 等, Acta Crystallogr. C 45, 942 (1989)", "10.1107/S0108270188013903"), paper("FeSO₄·7H₂O（120 K），Fronczek, Collins & Chan, Acta Crystallogr. E 57, i26 (2001)", "10.1107/S1600536801004202")),
                compareWith = "fe_h2o_6_3", compareNote = L10n("铁 +2 价：Fe—O 2.13 Å · 浅绿", "Iron +2: Fe–O 2.13 Å · pale green"),
            ),
            entry(
                "cr_h2o_6", L10n("六水合铬(III)离子", "Hexaaquachromium(III) ion"), "CrO6H12", "[Cr(H2O)6]³⁺", hexaaqua("Cr", 1.96f),
                L10n("Cr³⁺ 在中心，6 个水分子的氧原子站在正八面体的 6 个顶点，Cr—O 约 1.96 Å。氢原子的位置没有可靠的测定，图里按一般的水分子画。", "Cr³⁺ at the centre with the oxygens of six water molecules at the six corners of an octahedron, Cr–O about 1.96 Å. No reliable measurement of the hydrogen positions was found; they are drawn as in an ordinary water molecule."),
                L10n("配位键 O→Cr", "Coordinate bonds O→Cr"),
                L10n("紫色：铬钾矾晶体的颜色。同样写作 CrCl₃·6H₂O 的氯化铬却有紫色和绿色几种：紫色的是 [Cr(H₂O)₆]Cl₃；绿色的里面，有氯离子挤进来直接连在铬上，换出了水分子。原子一样、谁连着金属不一样，这叫水合异构。", "Violet: the colour of chrome alum crystals. Chromium chloride written CrCl₃·6H₂O nevertheless comes in violet and green forms: the violet one is [Cr(H₂O)₆]Cl₃; in the green ones chloride ions have moved in, bonded directly to the chromium in place of water. The same atoms with different ones on the metal: hydrate isomerism."),
                mapOf("Cr-O" to 1.96f, "H-O" to MoleculeBuilder.O_H),
                src(greenwood(23, "Chromium, Molybdenum and Tungsten"), paper("键长：KCr(SO₄)₂·12H₂O（173 K），Nyburg 等, Acta Crystallogr. B 56, 204 (2000)", "10.1107/S0108768199014846"), paper("CsCr(SO₄)₂·12H₂O，Beattie, Best, Skelton & White, J. Chem. Soc., Dalton Trans. 1981, 2105", "10.1039/dt9810002105")),
            ),
            entry(
                "al_h2o_6", L10n("六水合铝离子", "Hexaaquaaluminium ion"), "AlO6H12", "[Al(H2O)6]³⁺", hexaaqua("Al", 1.88f),
                L10n("Al³⁺ 在中心，6 个水分子的氧原子站在正八面体的 6 个顶点，Al—O 约 1.88 Å。O—H 按 0.96 Å 画（一项中子衍射测得 0.96–0.99 Å）。", "Al³⁺ at the centre with the oxygens of six water molecules at the six corners of an octahedron, Al–O about 1.88 Å. O–H is drawn at 0.96 Å (one neutron study gives 0.96–0.99 Å)."),
                L10n("配位键 O→Al", "Coordinate bonds O→Al"),
                L10n("无色：明矾和铝盐溶液里的铝离子就是它。Al³⁺ 小而电荷高，把水分子的 O—H 键拉得容易断开，所以它会水解、溶液显酸性；水解生成的氢氧化铝胶体能吸附水里的悬浮物，这就是明矾净水的道理。", "Colourless: this is the aluminium ion of alum and of aluminium salt solutions. Al³⁺ is small and highly charged and loosens the O–H bonds of its water molecules, so it hydrolyses and the solution is acidic; the aluminium hydroxide colloid formed adsorbs particles suspended in water, which is how alum clears water."),
                mapOf("Al-O" to 1.88f, "H-O" to MoleculeBuilder.O_H),
                src(greenwood(7, "Aluminium, Gallium, Indium and Thallium"), paper("键长：KAl(SO₄)₂·12H₂O（173 K），Nyburg 等, Acta Crystallogr. B 56, 204 (2000)", "10.1107/S0108768199014846"), paper("AlCl₃·6H₂O（中子），Buchanan & Harris, Acta Crystallogr. B 24, 954 (1968)", "10.1107/S056774086800347X")),
            ),
            entry(
                "cu_cl_4", L10n("四氯合铜(II)离子", "Tetrachlorocuprate(II) ion"), "CuCl4", "[CuCl4]²⁻", flattenedCuprate(),
                L10n("Cu²⁺ 在中心连着 4 个 Cl⁻，Cu—Cl 约 2.23 Å，但不是正四面体，而是被压扁了：两个 Cl—Cu—Cl 角张开到约 129°（Cs₂CuCl₄ 里是 127° 和 131°，四甲基铵盐里约 134°），另外四个收到约 100°。它的形状还随周围的阳离子变：在一些有机铵盐里它是平面正方形。", "Cu²⁺ at the centre with four Cl⁻, Cu–Cl about 2.23 Å, but not a regular tetrahedron: it is pressed flat. Two Cl–Cu–Cl angles open to about 129° (127° and 131° in Cs₂CuCl₄, about 134° in the tetramethylammonium salt) and the other four close to about 100°. Its shape also depends on the cations around it: in some organic ammonium salts it is a flat square."),
                L10n("配位键 Cl→Cu", "Coordinate bonds Cl→Cu"),
                L10n("黄色。氯化铜溶液里它和蓝色的水合铜离子并存：[Cu(H₂O)₄]²⁺ + 4Cl⁻ ⇌ [CuCl₄]²⁻ + 4H₂O，正反应吸热。稀溶液是蓝色，浓溶液里它多起来，黄和蓝混成绿色；加热，溶液变得更黄绿。课本用这个实验说明温度对化学平衡的影响。", "Yellow. In copper chloride solution it exists alongside the blue aqua ion of copper: [Cu(H₂O)₄]²⁺ + 4Cl⁻ ⇌ [CuCl₄]²⁻ + 4H₂O, the forward reaction taking in heat. A dilute solution is blue; in a concentrated one there is more of this ion and yellow and blue mix to green; heating makes it more yellow-green. Textbooks use this to show how temperature shifts an equilibrium."),
                mapOf("Cl-Cu" to CU_CL),
                src(PEP_EQUILIBRIUM, paper("键长：Cs₂CuCl₄，McGinnety, J. Am. Chem. Soc. 94, 8406 (1972)", "10.1021/ja00779a020"), paper("[N(CH₃)₄]₂CuCl₄（120 K），Seck 等, Acta Crystallogr. E 73, 358 (2017)", "10.1107/S2056989017002146")),
                compareWith = "cu_h2o_6", compareNote = L10n("4 个 Cl⁻：压扁的四面体 · 黄", "Four Cl⁻: a flattened tetrahedron · yellow"),
            ),
            entry(
                "zn_nh3_4", L10n("四氨合锌离子", "Tetraamminezinc ion"), "ZnN4H12", "[Zn(NH3)4]²⁺", tetraammineZinc(),
                L10n("Zn²⁺ 在中心，4 个氨分子的氮原子指向四面体的 4 个顶点，Zn—N 约 2.02 Å（不同的盐里 2.00–2.05 Å）。氢原子的位置没有测定，按一般的氨分子画。", "Zn²⁺ at the centre with the nitrogens of four ammonia molecules at the corners of a tetrahedron, Zn–N about 2.02 Å (2.00–2.05 Å from salt to salt). The hydrogen positions have not been measured and are drawn as in ordinary ammonia."),
                L10n("配位键 N→Zn", "Coordinate bonds N→Zn"),
                L10n("无色。氢氧化锌能溶在过量的氨水里，就是因为生成了它；氢氧化铝不溶于氨水，可以用这一点区分 Zn²⁺ 和 Al³⁺。同样是 4 个氨，Zn²⁺ 的 d 轨道排满了 10 个电子，配体按互相离得最远的四面体排；Cu²⁺ 只有 9 个 d 电子，排成平面正方形。", "Colourless. Zinc hydroxide dissolves in excess ammonia solution because this ion forms; aluminium hydroxide does not, which tells Zn²⁺ from Al³⁺. With the same four ammonias, Zn²⁺, whose d orbitals are full with ten electrons, takes the tetrahedron that keeps the ligands furthest apart, while Cu²⁺ with nine d electrons takes a flat square."),
                mapOf("N-Zn" to 2.02f, "H-N" to N_H),
                src(greenwood(29, "Zinc, Cadmium and Mercury"), paper("键长：Qu, Liu, Tan & Zhu, Acta Crystallogr. E 60, m1343 (2004)", "10.1107/S1600536804021014"), paper("[Zn(NH₃)₄](BF₄)₂，Migdał-Mikuli 等, J. Solid State Chem. 174, 357 (2003)", "10.1016/S0022-4596(03)00237-8")),
                compareWith = "cu_nh3_4", compareNote = L10n("Zn²⁺（10 个 d 电子）：四面体 · 无色", "Zn²⁺ (ten d electrons): a tetrahedron · colourless"),
            ),
            entry(
                "ni_nh3_6", L10n("六氨合镍(II)离子", "Hexaamminenickel(II) ion"), "NiN6H18", "[Ni(NH3)6]²⁺", hexaammine("Ni", 2.13f),
                L10n("Ni²⁺ 在中心，6 个氨分子的氮原子站在正八面体的 6 个顶点，Ni—N 约 2.13 Å。在 [Ni(NH₃)₆]Cl₂ 晶体里每个氨分子都绕着 Ni—N 键转动，氢没有固定的位置；图里只画了其中一种摆法。", "Ni²⁺ at the centre with the nitrogens of six ammonia molecules at the six corners of an octahedron, Ni–N about 2.13 Å. In crystals of [Ni(NH₃)₆]Cl₂ every ammonia turns about its Ni–N bond and the hydrogens have no fixed place; the picture shows just one arrangement."),
                L10n("配位键 N→Ni", "Coordinate bonds N→Ni"),
                L10n("蓝紫色。镍盐溶液本来是绿色（水合镍离子），加入过量氨水，氨把水换掉，就变成蓝紫色。和六氨合钴(III)离子相比，镍只带 2 个正电荷，对氨的吸引弱一些，金属—氮的距离长了 0.17 Å。", "Blue-violet. Nickel salt solutions are green (the aqua ion); with excess ammonia solution, ammonia replaces the water and the colour turns blue-violet. Compared with the hexaamminecobalt(III) ion, nickel carries only two positive charges, pulls the ammonia less strongly, and the metal–nitrogen distance is 0.17 Å longer."),
                mapOf("N-Ni" to 2.13f, "H-N" to N_H),
                src(greenwood(27, "Nickel, Palladium and Platinum"), paper("键长：[Ni(NH₃)₆]Cl₂（173 K），Wagner, Lerner & Bolte, Acta Crystallogr. C 56, e77 (2000)", "10.1107/S0108270100002262"), paper("Ni(ND₃)₆Cl₂（中子），Schiebel 等, J. Phys.: Condens. Matter 12, 8567 (2000)", "10.1088/0953-8984/12/40/302")),
                compareWith = "co_nh3_6", compareNote = L10n("Ni²⁺：Ni—N 2.13 Å · 蓝紫", "Ni²⁺: Ni–N 2.13 Å · blue-violet"),
            ),
            entry(
                "ni_cn_4", L10n("四氰合镍(II)离子", "Tetracyanonickelate(II) ion"), "NiC4N4", "[Ni(CN)4]²⁻", squareCyanide("Ni", 1.86f, 1.17f),
                L10n("Ni²⁺ 在中心，4 个氰根用碳原子连着它，站在正方形的四个角，9 个原子都在同一平面上。Ni—C 约 1.86 Å，C≡N 约 1.17 Å；实测的 Ni—C—N 约 178°，图里画成直线。", "Ni²⁺ at the centre with four cyanide ions bonded through carbon at the corners of a square, all nine atoms in one plane. Ni–C about 1.86 Å, C≡N about 1.17 Å; the measured Ni–C–N is about 178° and is drawn straight."),
                L10n("配位键 C→Ni", "Coordinate bonds C→Ni"),
                L10n("黄色。同样是镍连着 4 个配体，四羰基镍是正四面体，它却是平面正方形：这里的镍是 +2 价，只有 8 个 d 电子，氰根又是很强的配体，8 个电子两两成对，空出一个 d 轨道参与成键，平面正方形最稳定。所以它没有未成对电子，不被磁铁吸引。", "Yellow. With four ligands on nickel in both, nickel tetracarbonyl is a tetrahedron but this ion is a flat square: here nickel is +2 with only eight d electrons and cyanide is a very strong ligand, so the eight electrons pair up, one d orbital is left free for bonding, and the square is the most stable shape. It therefore has no unpaired electrons and is not attracted by a magnet."),
                mapOf("C-Ni" to 1.86f, "C-N" to 1.17f),
                src(greenwood(27, "Nickel, Palladium and Platinum"), paper("键长：Na₂[Ni(CN)₄]·3H₂O（中子，30 K），Ptasiewicz-Bąk, Olovsson & McIntyre, Acta Crystallogr. B 54, 600 (1998)", "10.1107/S0108768198002286"), paper("Fronczek 等, Inorg. Chem. 42, 7026 (2003)", "10.1021/ic0345222")),
                compareWith = "ni_co_4", compareNote = L10n("镍 +2 价（8 个 d 电子）+ 4 个 CN⁻：平面正方形", "Nickel(II) (eight d electrons) + four CN⁻: a flat square"),
            ),
            entry(
                "pt_cl_4", L10n("四氯合铂(II)离子", "Tetrachloroplatinate(II) ion"), "PtCl4", "[PtCl4]²⁻", halide("Pt", "Cl", 2.31f, SQUARE, "90°"),
                L10n("Pt²⁺ 在中心，4 个 Cl⁻ 站在正方形的四个角，5 个原子在同一平面上，Pt—Cl 约 2.31 Å。", "Pt²⁺ at the centre with four Cl⁻ at the corners of a square, all five atoms in one plane, Pt–Cl about 2.31 Å."),
                L10n("配位键 Cl→Pt", "Coordinate bonds Cl→Pt"),
                L10n("氯亚铂酸钾 K₂[PtCl₄] 是红色晶体，是合成顺铂的原料：用氨一步步换掉其中的氯。先换哪个位置、后换哪个位置有规律可循，所以能专门做出顺式而不是反式的产物。", "Potassium tetrachloroplatinate, K₂[PtCl₄], forms red crystals and is the starting material for cisplatin: ammonia replaces its chlorides one at a time. Which position is replaced first and which next follows a rule, so the cis product can be made on purpose rather than the trans."),
                mapOf("Cl-Pt" to 2.31f),
                src(greenwood(27, "Nickel, Palladium and Platinum"), paper("键长：K₂PtCl₄，Ohba, Sato & Saito, Acta Crystallogr. B 39, 49 (1983)", "10.1107/S0108768183002013"), paper("(NH₄)₂PtCl₄，Bengtsson & Oskarsson, Acta Chem. Scand. 46, 707 (1992)", "10.3891/acta.chem.scand.46-0707")),
                compareWith = "cisplatin", compareNote = L10n("4 个 Cl⁻：合成顺铂的原料", "Four Cl⁻: the starting material for cisplatin"),
            ),
            entry(
                "al_f_6", L10n("六氟合铝离子", "Hexafluoroaluminate ion"), "AlF6", "[AlF6]³⁻", halide("Al", "F", 1.81f, OCTAHEDRON, "90°"),
                L10n("Al³⁺ 在中心，6 个 F⁻ 站在正八面体的 6 个顶点，Al—F 约 1.81 Å。", "Al³⁺ at the centre with six F⁻ at the six corners of an octahedron, Al–F about 1.81 Å."),
                L10n("配位键 F→Al", "Coordinate bonds F→Al"),
                L10n("冰晶石 Na₃AlF₆ 里的离子。氧化铝的熔点高达 2000 ℃ 以上，直接电解太费能量；把它溶在熔融的冰晶石里，950 ℃ 左右就能电解出铝。[AlF₆]³⁻、[SiF₆]²⁻、PF₆⁻、SF₆ 的电子总数相同，都是正八面体，中心原子的核电荷一个比一个高，键一个比一个短：1.81、1.685、1.59、1.56 Å。", "The ion of cryolite, Na₃AlF₆. Aluminium oxide melts above 2000 °C, too costly to electrolyse directly; dissolved in molten cryolite it can be electrolysed to aluminium at about 950 °C. [AlF₆]³⁻, [SiF₆]²⁻, PF₆⁻ and SF₆ have the same total number of electrons and are all octahedra; the nuclear charge of the central atom rises along the series and the bonds get shorter: 1.81, 1.685, 1.59, 1.56 Å."),
                mapOf("Al-F" to 1.81f),
                src(PEP_RESOURCES, paper("键长：冰晶石 Na₃AlF₆，Yang, Ghose & Hatch, Phys. Chem. Miner. 19, 528 (1993)", "10.1007/BF00203053"), L10n("Hawthorne & Ferguson, Can. Mineral. 13, 377 (1975)", "Hawthorne & Ferguson, Can. Mineral. 13, 377 (1975)")),
                compareWith = "si_f_6", compareNote = L10n("中心是 Al：Al—F 1.81 Å，带 3 个负电荷", "Al at the centre: Al–F 1.81 Å, charge 3−"),
            ),
            entry(
                "si_f_6", L10n("六氟合硅离子", "Hexafluorosilicate ion"), "SiF6", "[SiF6]²⁻", halide("Si", "F", 1.685f, OCTAHEDRON, "90°"),
                L10n("硅在中心，6 个 F 站在正八面体的 6 个顶点，Si—F 约 1.685 Å。硅在这里连了 6 个原子，而不是常见的 4 个。", "Silicon at the centre with six F at the six corners of an octahedron, Si–F about 1.685 Å. Silicon here holds six atoms rather than its usual four."),
                L10n("配位键 F→Si", "Coordinate bonds F→Si"),
                L10n("氢氟酸能腐蚀玻璃：SiO₂ + 4HF = SiF₄↑ + 2H₂O；氢氟酸过量时，SiF₄ 再结合 2 个 F⁻ 就成了它（氟硅酸 H₂SiF₆）。碳在同一族，却没有 [CF₆]²⁻：碳原子太小，周围放不下 6 个氟。", "Hydrofluoric acid attacks glass: SiO₂ + 4HF = SiF₄↑ + 2H₂O; with excess acid, SiF₄ takes up two more F⁻ and becomes this ion (fluorosilicic acid, H₂SiF₆). Carbon, in the same group, has no [CF₆]²⁻: the carbon atom is too small to fit six fluorines around it."),
                mapOf("F-Si" to 1.685f),
                src(greenwood(9, "Silicon"), paper("键长：K₂SiF₆，Göbel 等, Acta Crystallogr. B 71, 328 (2015)", "10.1107/S2052520615007507"), paper("Hester 等, Acta Crystallogr. B 49, 967 (1993)", "10.1107/S0108768193005725")),
                compareWith = "al_f_6", compareNote = L10n("中心是 Si：Si—F 1.685 Å，带 2 个负电荷", "Si at the centre: Si–F 1.685 Å, charge 2−"),
            ),
            entry(
                "au_cn_2", L10n("二氰合金(I)离子", "Dicyanoaurate(I) ion"), "AuC2N2", "[Au(CN)2]⁻", dicyanide("Au", 1.99f, 1.14f),
                L10n("Au⁺ 在中间，两个氰根从两头用碳原子连上来，5 个原子排成一条直线（实测 177°–180°）。Au—C 约 1.99 Å；C≡N 约 1.14 Å，是 X 射线测的，偏短。", "Au⁺ in the middle with a cyanide ion bonded through carbon on each side, five atoms in a straight line (measured 177°–180°). Au–C about 1.99 Å; C≡N about 1.14 Å, an X-ray value that runs short."),
                L10n("配位键 C→Au", "Coordinate bonds C→Au"),
                L10n("金很不活泼，却能在通空气的氰化钠稀溶液里慢慢溶解，就是因为生成了这个很稳定的离子：4Au + 8NaCN + O₂ + 2H₂O = 4Na[Au(CN)₂] + 4NaOH。再用锌把金置换出来。一百多年来多数金矿都这样提金；氰化物剧毒，废液必须严格处理。", "Gold is very unreactive, yet it slowly dissolves in dilute, aerated sodium cyanide solution because this very stable ion forms: 4Au + 8NaCN + O₂ + 2H₂O = 4Na[Au(CN)₂] + 4NaOH. Zinc then displaces the gold. Most gold ore has been treated this way for over a century; cyanide is extremely toxic and the waste has to be handled strictly."),
                mapOf("Au-C" to 1.99f, "C-N" to 1.14f),
                src(greenwood(28, "Copper, Silver and Gold"), paper("键长：White & Sykora, Acta Crystallogr. E 70, 519 (2014)", "10.1107/S1600536814024672"), paper("Hill, Thompson & Goodwin, J. Am. Chem. Soc. 138, 5886 (2016)", "10.1021/jacs.5b13446")),
                compareWith = "ag_cn_2", compareNote = L10n("Au—C 1.99 Å：金在银的下一周期，键反而更短", "Au–C 1.99 Å: gold is a period below silver, yet the bond is shorter"),
            ),
            entry(
                "ag_cn_2", L10n("二氰合银(I)离子", "Dicyanoargentate(I) ion"), "AgC2N2", "[Ag(CN)2]⁻", dicyanide("Ag", 2.05f, 1.13f),
                L10n("Ag⁺ 在中间，两个氰根从两头用碳原子连上来，排成一条直线（实测 177°–180°）。Ag—C 约 2.05 Å；C≡N 画成 1.13 Å，这是 X 射线的测定值，只能算下限。", "Ag⁺ in the middle with a cyanide ion bonded through carbon on each side, in a straight line (measured 177°–180°). Ag–C about 2.05 Å; C≡N is drawn at 1.13 Å, an X-ray value that is only a lower limit."),
                L10n("配位键 C→Ag", "Coordinate bonds C→Ag"),
                L10n("传统的镀银液里的离子。银离子被氰根牢牢抓住，溶液里游离的 Ag⁺ 很少，银在镀件上析出得慢而均匀，镀层才细密光亮。因为氰化物剧毒，现在在推广无氰电镀。", "The ion of traditional silver-plating baths. Cyanide holds the silver so firmly that very little free Ag⁺ is in solution, so silver deposits slowly and evenly, giving a fine, bright coat. Because cyanide is so toxic, cyanide-free plating is now being promoted."),
                mapOf("Ag-C" to 2.05f, "C-N" to 1.13f),
                src(greenwood(28, "Copper, Silver and Gold"), paper("键长：K₂Na[Ag(CN)₂]₃，Zabel, Kühnel & Range, Acta Crystallogr. C 45, 1619 (1989)", "10.1107/S0108270189006773"), paper("Černák 等, Acta Crystallogr. C 50, 1563 (1994)", "10.1107/S0108270194005500")),
                compareWith = "au_cn_2", compareNote = L10n("Ag—C 2.05 Å", "Ag–C 2.05 Å"),
            ),
            entry(
                "fe_cn_6_3", L10n("六氰合铁(III)离子（铁氰根）", "Hexacyanoferrate(III) ion"), "FeC6N6", "[Fe(CN)6]³⁻", hexacyanoferrate(1.93f, 1.15f),
                L10n("Fe³⁺ 在中心，6 个氰根用碳原子连着它，指向正八面体的 6 个顶点。Fe—C 约 1.93 Å，C≡N 约 1.15 Å。", "Fe³⁺ at the centre with six cyanide ions bonded through carbon, pointing to the six corners of an octahedron. Fe–C about 1.93 Å, C≡N about 1.15 Å."),
                L10n("配位键 C→Fe", "Coordinate bonds C→Fe"),
                L10n("赤血盐 K₃[Fe(CN)₆] 里的离子，红色晶体。它遇 Fe²⁺ 生成蓝色沉淀，用来检验 Fe²⁺。它比亚铁氰根 [Fe(CN)₆]⁴⁻ 少一个电子，可是 Fe—C 的长度几乎没变（1.93 对 1.92 Å）：铁的化合价升高，并没有像水合离子那样把配体拉近。", "The ion of potassium ferricyanide, K₃[Fe(CN)₆], red crystals. With Fe²⁺ it gives a blue precipitate, the test for Fe²⁺. It has one electron fewer than ferrocyanide, [Fe(CN)₆]⁴⁻, yet the Fe–C length hardly changes (1.93 against 1.92 Å): raising the oxidation state of the iron does not pull the ligands in as it does in the aqua ions."),
                mapOf("C-Fe" to 1.93f, "C-N" to 1.15f),
                src(S_PEP, paper("键长：K₃Fe(CN)₆，Figgis, Skelton & White, Aust. J. Chem. 31, 1195 (1978)", "10.1071/CH9781195"), paper("Cs₂KFe(CN)₆（中子），Herren, Ludi & Fischer, Acta Crystallogr. B 35, 3129 (1979)", "10.1107/S0567740879011651")),
                compareWith = "fe_cn_6", compareNote = L10n("铁 +3 价：Fe—C 1.93 Å · 赤血盐（红色）", "Iron +3: Fe–C 1.93 Å · the red ferricyanide"),
            ),
            entry(
                "fe_ox_3", L10n("三草酸合铁(III)离子", "Tris(oxalato)ferrate(III) ion"), "FeC6O12", "[Fe(C2O4)3]³⁻", ferrioxalate(),
                L10n("Fe³⁺ 在中心。3 个草酸根每个都用 2 个氧原子夹住铁，各成一个五元环（Fe—O—C—C—O），像螺旋桨的三片叶子。Fe—O 约 2.01 Å；同一个草酸根的两个 O 对铁张开的角只有 80°，所以不是正八面体。连着铁的 C—O 长 1.29 Å，不连铁的 C=O 短，1.22 Å；C—C 1.55 Å。", "Fe³⁺ at the centre. Each of three oxalate ions grips the iron with two of its oxygens, making a five-membered ring (Fe–O–C–C–O), like the three blades of a propeller. Fe–O about 2.01 Å; the two O of one oxalate span only 80° at the iron, so the octahedron is not regular. The C–O bonded to iron is 1.29 Å long, the free C=O shorter, 1.22 Å; C–C is 1.55 Å."),
                L10n("配位键 O→Fe（每个草酸根 2 个）", "Coordinate bonds O→Fe (two from each oxalate)"),
                L10n("三草酸合铁酸钾 K₃[Fe(C₂O₄)₃]·3H₂O 是翠绿色晶体，见光分解：光让 Fe³⁺ 变成 Fe²⁺，草酸根被氧化成 CO₂。化学家用这个反应测量光的强弱。一个配体用两个原子同时抓住金属，叫螯合；这样的「螺旋桨」有左旋和右旋两种，互为镜像，不能重合。", "Potassium tris(oxalato)ferrate, K₃[Fe(C₂O₄)₃]·3H₂O, forms emerald-green crystals that light decomposes: light turns Fe³⁺ into Fe²⁺ and oxidises oxalate to CO₂. Chemists use this reaction to measure how strong a light is. A ligand that grips the metal with two atoms at once is a chelate; such a propeller comes in a left-handed and a right-handed form, mirror images that cannot be superimposed."),
                mapOf("Fe-O" to OX_FE_O, "C-O" to OX_C_O_FREE, "C-O long" to OX_C_O, "C-C" to OX_C_C),
                src(greenwood(25, "Iron, Ruthenium and Osmium"), paper("键长：K₃[Fe(C₂O₄)₃]·3H₂O（100 K），Razmara & Janczak, Dalton Trans. 49, 10498 (2020)", "10.1039/D0DT01230K"), paper("Junk, J. Coord. Chem. 58, 355 (2005)", "10.1080/00958970512331334250")),
            ),
        )

    /**
     * Reactions of the library that make, use or test for the complex (v1.83.0); the card's second page offers them.
     * The aqua ions are linked to the reactions whose solution they colour.
     */
    private val REACTIONS: Map<String, List<String>> =
        mapOf(
            "cu_nh3_4" to listOf("cu_14", "cu_3"), "cu_h2o_6" to listOf("cu_10", "cu_14"), "ag_nh3_2" to listOf("ag_10"),
            "fe_cn_6" to listOf("fe_19"), "fe_cn_6_3" to listOf("fe_18"), "cisplatin" to listOf("pt_4"), "pt_cl_4" to listOf("pt_4"),
            "ni_co_4" to listOf("ni_2", "ni_6"), "co_h2o_6" to listOf("co_2"), "fe_h2o_6_3" to listOf("fe_14", "fe_17", "fe_4"),
            "fe_h2o_6_2" to listOf("fe_2", "fe_10", "fe_18"), "al_h2o_6" to listOf("al_11", "al_14"),
            "ni_nh3_6" to listOf("ni_7"), "ni_cn_4" to listOf("ni_8"), "al_f_6" to listOf("al_17", "al_12"), "si_f_6" to listOf("si_3", "si_11"),
            "au_cn_2" to listOf("au_4"), "fe_ox_3" to listOf("fe_20"),
        )

    val ALL: List<Molecule> = ENTRIES.map { e -> REACTIONS[e.molecule.id]?.let { e.molecule.copy(reactionIds = it) } ?: e.molecule }

    val REFERENCE: Map<String, Reference> = ENTRIES.associate { it.molecule.id to it.reference }

    private val OS_SHAPES =
        L10n(
            "OpenStax《Chemistry 2e》第 19.3 节「Spectroscopic and Magnetic Properties of Coordination Compounds」；第 19.2 节「Coordination Chemistry of Transition Metals」表 19.5",
            "OpenStax, Chemistry 2e, §19.3 (Spectroscopic and Magnetic Properties of Coordination Compounds); §19.2 (Coordination Chemistry of Transition Metals), Table 19.5",
        )

    private val OS_FIELD =
        L10n(
            "OpenStax《Chemistry 2e》第 19.3 节「Spectroscopic and Magnetic Properties of Coordination Compounds」",
            "OpenStax, Chemistry 2e, §19.3 (Spectroscopic and Magnetic Properties of Coordination Compounds)",
        )

    /**
     * Crystal field splitting (v1.105.0) of the octahedral complexes the textbook section speaks about: d electrons,
     * high or low spin, and what it says. The filling itself is worked out by OctahedralField.
     */
    val FIELDS: Map<String, CrystalField> =
        mapOf(
            "fe_cn_6" to
                CrystalField(
                    6, true,
                    L10n(
                        "6 个 CN⁻ 是强场配体，分裂能 Δoct 很大，比电子成对能 P 还大：电子成对比跳上 eg 轨道省能量，所以 Fe²⁺ 的 6 个 3d 电子全部成对，挤在三个 t₂g 轨道里。这样的配合物叫低自旋配合物。它没有未成对电子，是抗磁性的。",
                        "Six CN⁻ are strong-field ligands and give a large Δoct, larger than the pairing energy P: pairing costs the electrons less than going up to the eg orbitals, so the six 3d electrons of Fe²⁺ all pair in the three t₂g orbitals. Such a complex is called low spin. With no unpaired electrons it is diamagnetic.",
                    ),
                    OS_FIELD,
                    "CN⁻",
                    L10n(
                        "书上的例子：K₄[Fe(CN)₆] 显浅黄色，因为这个低自旋配合物吸收的是能量较高的紫光。",
                        "In the textbook, K₄[Fe(CN)₆] is pale yellow because this low-spin complex absorbs higher-energy violet light.",
                    ),
                ),
            "fe_h2o_6_2" to
                CrystalField(
                    6, false,
                    L10n(
                        "水是弱场配体，分裂能 Δoct 小，比电子成对能 P 小：电子占 eg 轨道比成对省能量，所以五个 3d 轨道先各进一个电子，然后才成对。Fe²⁺ 的 6 个 d 电子里有一对成对电子和 4 个未成对电子。这样的配合物叫高自旋配合物。",
                        "Water is a weak-field ligand and gives only a small Δoct, less than the pairing energy P: occupying the eg orbitals costs the electrons less than pairing, so each of the five 3d orbitals takes one electron before any pairing. The six d electrons of Fe²⁺ are one pair and four unpaired electrons. Such a complex is called high spin.",
                    ),
                    OS_FIELD,
                    "H₂O",
                    L10n(
                        "书上的例子：[Fe(H₂O)₆]SO₄ 显蓝绿色，因为这个高自旋配合物吸收红光。上面说的浅绿色和这里的蓝绿色，都是吸收红光以后看到的颜色。",
                        "In the textbook, [Fe(H₂O)₆]SO₄ is blue-green because this high-spin complex absorbs red light. The pale green mentioned above and this blue-green are both what is seen once red light is absorbed.",
                    ),
                ),
            "fe_cn_6_3" to
                CrystalField(
                    5, true,
                    L10n(
                        "和 [Fe(CN)₆]⁴⁻ 同样的道理：CN⁻ 是强场配体，这是低自旋配合物，只有 1 个未成对电子。",
                        "The same reasoning as for [Fe(CN)₆]⁴⁻: CN⁻ is a strong-field ligand, so this is a low-spin complex with only one unpaired electron.",
                    ),
                    OS_FIELD,
                    "CN⁻",
                ),
            "fe_h2o_6_3" to
                CrystalField(
                    5, false,
                    L10n(
                        "水是弱场配体，这是高自旋配合物：5 个 d 电子各占一个轨道，有 5 个未成对电子。[FeF₆]³⁻ 也是这样。",
                        "Water is a weak-field ligand, so this is a high-spin complex: its five d electrons take one orbital each, five unpaired electrons. [FeF₆]³⁻ is the same.",
                    ),
                    OS_FIELD,
                    "H₂O",
                ),
            "cr_h2o_6" to
                CrystalField(
                    3, null,
                    L10n(
                        "Cr³⁺ 是 d³：三个电子各占一个 t₂g 轨道，全部不成对。分裂能的大小，只有在电子可以选择「成对」还是「上到高能量的轨道」时才影响排布；八面体配合物里只有 d⁴ 到 d⁷ 有高自旋、低自旋之分。",
                        "Cr³⁺ is d³: its three electrons take one t₂g orbital each and are all unpaired. The size of the splitting matters only when electrons can choose between pairing and filling the higher orbitals; in octahedral complexes only d⁴ to d⁷ have distinct high-spin and low-spin arrangements.",
                    ),
                    OS_FIELD,
                    "H₂O",
                ),
            "co_cl_4" to
                CrystalField(
                    7, false,
                    L10n(
                        "四面体配合物里，四个配体都在坐标轴之间，没有哪个 d 轨道正对着配体；但沿坐标轴的那组（八面体里的 eg，这里叫 e）和配体重叠得比另一组（t₂）少，所以能量较低。分裂能 Δtet 比八面体小，通常约为 Δoct 的 4/9，所以四面体配合物都是高自旋。Co²⁺ 是 d⁷：五个轨道先各放一个电子，剩下两个和 e 轨道上的电子成对，留下 3 个未成对电子。",
                        "In a tetrahedral complex the four ligands sit between the axes, so no d orbital points straight at them; but the set along the axes (eg in an octahedron, called e here) overlaps with the ligands less than the other set (t₂) and is lower in energy. The splitting Δtet is smaller than in an octahedron, usually about 4/9 of Δoct, so all tetrahedral complexes are high spin. Co²⁺ is d⁷: one electron goes into each of the five orbitals and the remaining two pair up in the e orbitals, which leaves three unpaired electrons.",
                    ),
                    OS_FIELD,
                    "Cl⁻",
                    shape = FieldShape.TETRAHEDRAL,
                ),
            "pt_cl_4" to
                CrystalField(
                    8, null,
                    L10n(
                        "平面正方形可以看成八面体去掉了 z 轴上的一对反位配体：在 z 轴上或靠近 z 轴的轨道变得更稳定，靠近 x、y 轴的变得不稳定，八面体的 t₂g 和 eg 两组都再分开，得到四层能级。书上的表把平面正方形和 d⁸ 列在一起（例子是 [Ni(CN)₄]²⁻），Pt²⁺ 也是 d⁸。这些能级上的电子怎么填，书上这一节没有讲，所以这里只画能级。",
                        "A square planar complex can be seen as an octahedron with a pair of trans ligands removed from the z-axis: orbitals on or near the z-axis become more stable and those near the x- and y-axes less stable, so both the t₂g and the eg sets split again, into four levels. The textbook's table lists square planar geometry with d⁸ (its example is [Ni(CN)₄]²⁻), and Pt²⁺ is d⁸ too. That section of the book does not say how the electrons fill these levels, so only the levels are drawn here.",
                    ),
                    OS_SHAPES,
                    "Cl⁻",
                    shape = FieldShape.SQUARE_PLANAR,
                ),
        )
}
