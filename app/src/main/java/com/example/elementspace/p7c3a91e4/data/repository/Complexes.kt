package com.example.elementspace.p7c3a91e4.data.repository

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
 * The metal and the atoms bonded to it are marked as the "group", so the card's highlight switch
 * shows the coordination bonds.
 */
object Complexes {
    /** Bond lengths of the model (Å) by sorted element pair. */
    data class Reference(val lengths: Map<String, Float>)

    private const val N_H = 1.01f

    private val S_PEP = L10n("人教版高中化学 选择性必修2 第三章第四节「配合物与超分子」", "PEP Structure of Matter, Ch. 3 §4 (Complexes and supramolecules)")

    private fun greenwood(chapter: Int, metal: String) = L10n("Greenwood & Earnshaw《元素化学》第 $chapter 章（$metal）", "Greenwood & Earnshaw, Chemistry of the Elements, ch. $chapter ($metal)")

    private fun paper(text: String, doi: String) = L10n("$text，doi:$doi", "$text, doi:$doi")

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

    private fun hexacyanoferrate() =
        MoleculeBuilder().apply {
            val fe = atom("Fe", Vec3.ZERO, group = true)
            val c = OCTAHEDRON.map { carbonLigand(fe, it, "N", 1.92f, 1.16f) }
            angle(fe, c[0], c[1], "90°")
        }

    private fun hexaammineCobalt() =
        MoleculeBuilder().apply {
            val co = atom("Co", Vec3.ZERO, group = true)
            val n = OCTAHEDRON.map { ammine(co, it, 1.96f) }
            angle(co, n[0], n[1], "90°")
        }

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
        Reference(lengths),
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
            ),
            entry(
                "co_nh3_6", L10n("六氨合钴(III)离子", "Hexaamminecobalt(III) ion"), "CoN6H18", "[Co(NH3)6]³⁺", hexaammineCobalt(),
                L10n("Co³⁺ 在中心，6 个氨分子的氮原子指向正八面体的 6 个顶点，Co—N 约 1.96 Å。", "Co³⁺ at the centre with the nitrogens of six ammonia molecules at the six corners of an octahedron, Co–N about 1.96 Å."),
                L10n("配位键 N→Co", "Coordinate bonds N→Co"),
                L10n("橙黄色。1893 年维尔纳研究的正是这一类钴和氨的化合物：他提出金属离子周围按固定的数目和方向结合着配体，这就是配位理论。他因此获得 1913 年诺贝尔化学奖。", "Orange-yellow. It was cobalt–ammonia compounds like this that Alfred Werner studied in 1893, proposing that a metal ion binds a fixed number of ligands in fixed directions: coordination theory. It won him the 1913 Nobel Prize in Chemistry."),
                mapOf("Co-N" to 1.96f, "H-N" to N_H),
                src(greenwood(26, "Cobalt, Rhodium and Iridium"), L10n("1913 年诺贝尔化学奖（Alfred Werner）", "Nobel Prize in Chemistry 1913 (Alfred Werner)")),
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
        )

    val ALL: List<Molecule> = ENTRIES.map { it.molecule }

    val REFERENCE: Map<String, Reference> = ENTRIES.associate { it.molecule.id to it.reference }
}
