package com.example.elementspace.p7c3a91e4.data.repository

import com.example.elementspace.p7c3a91e4.domain.model.BondMark
import com.example.elementspace.p7c3a91e4.domain.model.ConditionKind
import com.example.elementspace.p7c3a91e4.domain.model.ConditionVisual
import com.example.elementspace.p7c3a91e4.domain.model.FrameAtom
import com.example.elementspace.p7c3a91e4.domain.model.FrameBond
import com.example.elementspace.p7c3a91e4.domain.model.L10n
import com.example.elementspace.p7c3a91e4.domain.model.Reaction
import com.example.elementspace.p7c3a91e4.domain.model.ReactionFrame
import com.example.elementspace.p7c3a91e4.domain.model.ReactionKind
import com.example.elementspace.p7c3a91e4.domain.model.ReactionStep
import com.example.elementspace.p7c3a91e4.domain.model.ReactionType
import com.example.elementspace.p7c3a91e4.domain.model.SchoolStage
import com.example.elementspace.p7c3a91e4.domain.model.Term
import com.example.elementspace.p7c3a91e4.domain.model.Vec3
import com.example.elementspace.p7c3a91e4.domain.usecase.MoleculeBuilder

/**
 * Organic reactions shown as bonds breaking and forming in ball-and-stick molecules
 * ([ReactionKind.BONDS]). Every step uses the same atom ids, so atoms glide from the reactants to
 * the products. Positions are built in ångström and scaled by [SCALE] into scene units.
 */
object OrganicReactions {
    /** Scene units per ångström; also used by the renderer for atom and stick sizes. */
    const val SCALE = 0.13f

    private val S_ORG_1 = L10n("人教版高中化学 必修第二册 第七章第一节「认识有机化合物」", "PEP High-school Chemistry Book 2, Ch. 7 §1 (Organic compounds)")
    private val S_ORG_2 = L10n("人教版高中化学 必修第二册 第七章第二节「乙烯与有机高分子材料」", "PEP High-school Chemistry Book 2, Ch. 7 §2 (Ethylene and polymers)")
    private val S_ORG_3 = L10n("人教版高中化学 必修第二册 第七章第三节「乙醇与乙酸」", "PEP High-school Chemistry Book 2, Ch. 7 §3 (Ethanol and acetic acid)")
    private val S_ALKYNE = L10n("人教版高中化学 选择性必修3 第二章第二节「烯烃 炔烃」", "PEP Organic Chemistry, Ch. 2 §2 (Alkenes and alkynes)")
    private val S_ALCOHOL = L10n("人教版高中化学 选择性必修3 第三章第二节「醇 酚」", "PEP Organic Chemistry, Ch. 3 §2 (Alcohols and phenols)")
    private val NONE = L10n("", "")

    /** Atom symbols by id plus helpers to write frames as id -> position maps. */
    private class Cast {
        val symbols = LinkedHashMap<String, String>()
        val bonds = ArrayList<FrameBond>()

        /** Registers [b]'s atoms as "$prefix$index" and returns their positions (Å) moved by [offset]. */
        fun add(prefix: String, b: MoleculeBuilder, offset: Vec3, transform: (Vec3) -> Vec3 = { it }): Map<String, Vec3> {
            b.atoms.forEachIndexed { i, a -> symbols["$prefix$i"] = a.symbol }
            b.bonds.forEach { bonds += FrameBond("$prefix${it.a}", "$prefix${it.b}", it.order) }
            return b.atoms.mapIndexed { i, a -> "$prefix$i" to transform(a.position) + offset }.toMap()
        }

        fun frame(positions: Map<String, Vec3>, bonds: List<FrameBond>, faded: Set<String> = emptySet()): ReactionFrame {
            require(positions.keys == symbols.keys) { "frame must place every atom: ${symbols.keys - positions.keys}" }
            return ReactionFrame(
                atoms = symbols.map { (id, symbol) -> FrameAtom(id, symbol, positions.getValue(id) * SCALE, id in faded) },
                bonds = bonds,
            )
        }
    }

    private fun List<FrameBond>.mark(a: String, b: String, mark: BondMark, order: Int? = null): List<FrameBond> =
        map { if ((it.a == a && it.b == b) || (it.a == b && it.b == a)) it.copy(mark = mark, order = order ?: it.order) else it }

    private fun List<FrameBond>.without(a: String, b: String): List<FrameBond> =
        filterNot { (it.a == a && it.b == b) || (it.a == b && it.b == a) }

    private fun Map<String, Vec3>.shift(ids: Collection<String>, by: Vec3): Map<String, Vec3> = mapValues { (id, p) -> if (id in ids) p + by else p }

    private fun step(zh: String, en: String, whyZh: String, whyEn: String, frame: ReactionFrame) =
        ReactionStep(L10n(zh, en), L10n(whyZh, whyEn), frame, moved = 0)

    // ---- CH4 + Cl2 -> CH3Cl + HCl --------------------------------------------------------------

    private fun chlorination(): Reaction {
        val cast = Cast()
        val m = cast.add("m", BundledMoleculeRepository.build("methane"), Vec3(-1.8f, 0f, 0f)) // m1 is the H pointing at the Cl2
        val cl = mapOf("x0" to Vec3(1.0f, 0f, 0f), "x1" to Vec3(1.0f + MoleculeBuilder.CL_CL, 0f, 0f))
        cast.symbols["x0"] = "Cl"
        cast.symbols["x1"] = "Cl"
        val start = m + cl
        val bonds = cast.bonds + FrameBond("x0", "x1")
        val marked = bonds.mark("m0", "m1", BondMark.BREAK).mark("x0", "x1", BondMark.BREAK)
        val open = bonds.without("m0", "m1").without("x0", "x1")
        val apart = start + mapOf("m1" to Vec3(0.2f, -1.3f, 0.3f), "x0" to Vec3(0.5f, 0.7f, 0f), "x1" to Vec3(3.4f, -0.4f, 0f))
        val c = start.getValue("m0")
        val done =
            start +
                mapOf(
                    "x0" to c + Vec3(MoleculeBuilder.C_CL, 0f, 0f),
                    "m1" to Vec3(1.6f, -1.8f, 0f),
                    "x1" to Vec3(1.6f + MoleculeBuilder.H_CL, -1.8f, 0f),
                )
        val formed = open + FrameBond("m0", "x0", mark = BondMark.NEW) + FrameBond("m1", "x1", mark = BondMark.NEW)
        return Reaction(
            id = "ch4_cl2",
            reactants = listOf(Term(1, "CH4"), Term(1, "Cl2")),
            products = listOf(Term(1, "CH3Cl"), Term(1, "HCl")),
            condition = L10n("光照", "light"),
            visuals = listOf(ConditionVisual(ConditionKind.LIGHT, L10n("光照", "light"))),
            types = listOf(ReactionType.SUBSTITUTION),
            stages = setOf(SchoolStage.SENIOR),
            redox = emptyList(),
            loseLabel = NONE,
            gainLabel = NONE,
            steps =
                listOf(
                    step("甲烷和氯气混合", "Methane meets chlorine",
                        "甲烷是正四面体，C 在中心连 4 个 H；氯气是两个 Cl 共用一对电子。暗处它们不反应，要光照。",
                        "Methane is a tetrahedron with C bonded to four H; chlorine is two Cl sharing one electron pair. In the dark nothing happens: it needs light.",
                        cast.frame(start, bonds)),
                    step("光照：标出要断的键", "Light: the bonds that will break",
                        "光照下 Cl—Cl 键断开；甲烷的一个 C—H 键也会断开（红虚线）。",
                        "Light breaks the Cl–Cl bond; one C–H bond of methane breaks too (red dashes).",
                        cast.frame(start, marked)),
                    step("断键：H 和 Cl 离开", "Bonds break",
                        "断开后，一个 Cl 去接 C 空出来的位置，被替下来的 H 和另一个 Cl 走到一起。",
                        "One Cl moves into the place the H left on carbon; the freed H meets the other Cl.",
                        cast.frame(apart, open)),
                    step("成键：一氯甲烷和氯化氢", "New bonds: chloromethane and HCl",
                        "Cl 替代了一个 H，这就是取代反应。左边 C 1、H 4、Cl 2，右边也是 C 1、H 4、Cl 2。",
                        "Cl has taken the place of one H: a substitution. Left: C 1, H 4, Cl 2; right: the same.",
                        cast.frame(done, formed)),
                ),
            property = L10n(
                "取代反应：有机物分子里的某些原子或原子团被其他原子或原子团所替代。生成的 CH₃Cl 还会继续被取代，依次生成 CH₂Cl₂、CHCl₃、CCl₄。",
                "Substitution: an atom or group in an organic molecule is replaced by another. CH₃Cl reacts further to CH₂Cl₂, CHCl₃ and CCl₄.",
            ),
            phenomenon = L10n(
                "试管内气体颜色逐渐变浅，内壁出现油状液滴，试管内液面上升。",
                "The gas colour fades, oily drops form on the tube wall and the liquid level in the tube rises.",
            ),
            source = S_ORG_1,
            kind = ReactionKind.BONDS,
        )
    }

    // ---- CH2=CH2 + Br2 -> CH2BrCH2Br ---------------------------------------------------------

    private fun bromination(): Reaction {
        val cast = Cast()
        // Ethylene faces the viewer (C=C along x, H up and down); Br2 comes from above.
        val e = cast.add("c", BundledMoleculeRepository.build("ethylene"), Vec3(0f, -0.9f, 0f))
        cast.symbols["b0"] = "Br"
        cast.symbols["b1"] = "Br"
        val half = MoleculeBuilder.BR_BR / 2f
        val start = e + mapOf("b0" to Vec3(-half, 2.4f, 0f), "b1" to Vec3(half, 2.4f, 0f))
        val bonds = cast.bonds + FrameBond("b0", "b1")
        val marked = bonds.mark("c0", "c1", BondMark.BREAK_ONE).mark("b0", "b1", BondMark.BREAK)
        val open = bonds.without("b0", "b1").mark("c0", "c1", BondMark.NONE, order = 1)
        val apart = start + mapOf("b0" to Vec3(-1.1f, 2.0f, 0f), "b1" to Vec3(1.1f, 2.0f, 0f))
        // Product: each carbon tetrahedral again (outward x), Br up, its two H swing down to the front and back.
        val y0 = -0.9f
        fun around(sign: Float, t: Double) = Vec3(sign * 0.3333f, 0.9428f * kotlin.math.cos(t).toFloat(), 0.9428f * kotlin.math.sin(t).toFloat())
        val c0 = Vec3(-0.77f, y0, 0f)
        val c1 = Vec3(0.77f, y0, 0f)
        val t1 = 2 * Math.PI / 3
        val t2 = 4 * Math.PI / 3
        val h = MoleculeBuilder.C_H
        // ethylene H order: c2 = c0 upper, c3 = c0 lower, c4 = c1 upper, c5 = c1 lower
        val done =
            mapOf(
                "c0" to c0, "c1" to c1,
                "c2" to c0 + around(-1f, t1) * h,
                "c3" to c0 + around(-1f, t2) * h,
                "c4" to c1 + around(1f, t1) * h,
                "c5" to c1 + around(1f, t2) * h,
                "b0" to c0 + around(-1f, 0.0) * MoleculeBuilder.C_BR,
                "b1" to c1 + around(1f, 0.0) * MoleculeBuilder.C_BR,
            )
        val formed = open + FrameBond("c0", "b0", mark = BondMark.NEW) + FrameBond("c1", "b1", mark = BondMark.NEW)
        return Reaction(
            id = "c2h4_br2",
            reactants = listOf(Term(1, "C2H4", "CH2=CH2"), Term(1, "Br2")),
            products = listOf(Term(1, "CH2BrCH2Br")),
            condition = null,
            types = listOf(ReactionType.ADDITION),
            stages = setOf(SchoolStage.SENIOR),
            redox = emptyList(),
            loseLabel = NONE,
            gainLabel = NONE,
            steps =
                listOf(
                    step("乙烯遇到溴", "Ethylene meets bromine",
                        "乙烯的两个 C 之间是双键（两根棍），6 个原子在同一平面。溴分子 Br₂ 从上方靠近。",
                        "The two carbons of ethylene share a double bond (two sticks); all six atoms lie in one plane. A Br₂ molecule approaches from above.",
                        cast.frame(start, bonds)),
                    step("标出要断的键", "The bonds that will break",
                        "双键里有一个键比较容易断开（红虚线）；Br—Br 键也断开。",
                        "One of the two bonds in C=C opens easily (red dashes); the Br–Br bond breaks too.",
                        cast.frame(start, marked)),
                    step("双键变单键", "The double bond opens",
                        "C=C 变成 C—C，两个 C 各空出一个价键；两个 Br 分开。",
                        "C=C becomes C–C and each carbon has one free bond; the two Br separate.",
                        cast.frame(apart, open)),
                    step("成键：1,2-二溴乙烷", "New bonds: 1,2-dibromoethane",
                        "两个 Br 分别连到双键两端的 C 上，没有原子被替下来，这就是加成反应。每个 C 又变回四面体。",
                        "Each Br joins one carbon of the former double bond and nothing is replaced: an addition. Each carbon is tetrahedral again.",
                        cast.frame(done, formed)),
                ),
            property = L10n(
                "加成反应：有机物分子中双键（或三键）两端的碳原子与其他原子或原子团直接结合生成新的化合物。可用来鉴别乙烯和甲烷。",
                "Addition: the carbons at a double (or triple) bond join directly to other atoms or groups. It tells ethylene apart from methane.",
            ),
            phenomenon = L10n("溴的四氯化碳溶液（红棕色）褪色。", "The red-brown bromine solution turns colourless."),
            source = S_ORG_2,
            kind = ReactionKind.BONDS,
        )
    }

    // ---- CH2=CH2 + H2 -> CH3CH3 and CH2=CH2 + H2O -> CH3CH2OH (v1.53.0) -------------------------

    /** Where ethylene's atoms end up when each carbon is tetrahedral again: the new atom up, its two H to the front and back. */
    private class Opened(y0: Float) {
        val c0 = Vec3(-0.77f, y0, 0f)
        val c1 = Vec3(0.77f, y0, 0f)

        fun around(sign: Float, t: Double) = Vec3(sign * 0.3333f, 0.9428f * kotlin.math.cos(t).toFloat(), 0.9428f * kotlin.math.sin(t).toFloat())

        /** ethylene H order: c2 = c0 upper, c3 = c0 lower, c4 = c1 upper, c5 = c1 lower */
        val carbonsAndTheirH: Map<String, Vec3>
            get() {
                val t1 = 2 * Math.PI / 3
                val t2 = 4 * Math.PI / 3
                val h = MoleculeBuilder.C_H
                return mapOf(
                    "c0" to c0, "c1" to c1,
                    "c2" to c0 + around(-1f, t1) * h, "c3" to c0 + around(-1f, t2) * h,
                    "c4" to c1 + around(1f, t1) * h, "c5" to c1 + around(1f, t2) * h,
                )
            }
    }

    private fun hydrogenation(): Reaction {
        val cast = Cast()
        val e = cast.add("c", BundledMoleculeRepository.build("ethylene"), Vec3(0f, -0.9f, 0f))
        cast.symbols["h0"] = "H"
        cast.symbols["h1"] = "H"
        val start = e + mapOf("h0" to Vec3(-0.37f, 2.2f, 0f), "h1" to Vec3(0.37f, 2.2f, 0f))
        val bonds = cast.bonds + FrameBond("h0", "h1")
        val marked = bonds.mark("c0", "c1", BondMark.BREAK_ONE).mark("h0", "h1", BondMark.BREAK)
        val open = bonds.without("h0", "h1").mark("c0", "c1", BondMark.NONE, order = 1)
        val apart = start + mapOf("h0" to Vec3(-1.0f, 1.4f, 0f), "h1" to Vec3(1.0f, 1.4f, 0f))
        val o = Opened(-0.9f)
        val done = o.carbonsAndTheirH + mapOf("h0" to o.c0 + o.around(-1f, 0.0) * MoleculeBuilder.C_H, "h1" to o.c1 + o.around(1f, 0.0) * MoleculeBuilder.C_H)
        val formed = open + FrameBond("c0", "h0", mark = BondMark.NEW) + FrameBond("c1", "h1", mark = BondMark.NEW)
        return Reaction(
            id = "c2h4_h2",
            reactants = listOf(Term(1, "C2H4", "CH2=CH2"), Term(1, "H2")),
            products = listOf(Term(1, "CH3CH3")),
            condition = L10n("催化剂、△", "catalyst, heat"),
            visuals =
                listOf(
                    ConditionVisual(ConditionKind.HEAT, L10n("加热", "heat")),
                    ConditionVisual(ConditionKind.CATALYST, L10n("催化剂", "catalyst")),
                ),
            types = listOf(ReactionType.ADDITION),
            stages = setOf(SchoolStage.SENIOR),
            redox = emptyList(),
            loseLabel = NONE,
            gainLabel = NONE,
            steps =
                listOf(
                    step("乙烯遇到氢气", "Ethylene meets hydrogen",
                        "乙烯的两个 C 之间是双键，每个 C 只连着 2 个 H，还「不饱和」。氢分子 H₂ 从上方靠近。",
                        "The two carbons of ethylene share a double bond and each holds only two H: the molecule is unsaturated. An H₂ molecule approaches from above.",
                        cast.frame(start, bonds)),
                    step("标出要断的键", "The bonds that will break",
                        "在催化剂表面，双键里的一个键打开（红虚线），H—H 键也断开。",
                        "On the catalyst one of the two bonds in C=C opens (red dashes) and the H–H bond breaks.",
                        cast.frame(start, marked)),
                    step("双键变单键", "The double bond opens",
                        "C=C 变成 C—C，两个 C 各空出一个价键；两个 H 原子分开。",
                        "C=C becomes C–C and each carbon has one free bond; the two H atoms separate.",
                        cast.frame(apart, open)),
                    step("成键：乙烷", "New bonds: ethane",
                        "两个 H 分别连到两个 C 上，每个 C 都连满 4 个原子，变回四面体：乙烯变成了饱和的乙烷。",
                        "One H joins each carbon. Every carbon now holds four atoms and is tetrahedral again: unsaturated ethylene has become saturated ethane.",
                        cast.frame(done, formed)),
                ),
            property = L10n(
                "乙烯和氢气的加成：双键两端的碳原子各接上一个氢原子，不饱和烃变成饱和烃。",
                "Ethylene adds hydrogen: each carbon of the double bond takes one hydrogen atom, and the unsaturated hydrocarbon becomes a saturated one.",
            ),
            phenomenon = L10n("反应物和生成物都是无色气体，看不到明显现象。", "Reactants and product are all colourless gases: nothing is seen."),
            source = S_ORG_2,
            kind = ReactionKind.BONDS,
        )
    }

    private fun hydration(): Reaction {
        val cast = Cast()
        val e = cast.add("c", BundledMoleculeRepository.build("ethylene"), Vec3(0f, -0.9f, 0f))
        // Water above: w0 = O, w1 = the H that stays on it, w2 = the H that goes to the other carbon (H–O–H 104.5°).
        cast.symbols["w0"] = "O"
        cast.symbols["w1"] = "H"
        cast.symbols["w2"] = "H"
        val oxygen = Vec3(0.55f, 2.4f, 0f)
        val start = e + mapOf("w0" to oxygen, "w1" to oxygen + Vec3(0f, MoleculeBuilder.O_H, 0f), "w2" to oxygen + Vec3(-0.968f, -0.25f, 0f) * MoleculeBuilder.O_H)
        val bonds = cast.bonds + FrameBond("w0", "w1") + FrameBond("w0", "w2")
        val marked = bonds.mark("c0", "c1", BondMark.BREAK_ONE).mark("w0", "w2", BondMark.BREAK)
        val open = bonds.without("w0", "w2").mark("c0", "c1", BondMark.NONE, order = 1)
        val apart = start + mapOf("w2" to Vec3(-1.0f, 1.4f, 0f), "w0" to Vec3(0.95f, 1.7f, 0f), "w1" to Vec3(0.95f, 1.7f + MoleculeBuilder.O_H, 0f))
        val o = Opened(-0.9f)
        val hydroxyl = o.c1 + o.around(1f, 0.0) * MoleculeBuilder.C_O
        val done =
            o.carbonsAndTheirH +
                mapOf(
                    "w2" to o.c0 + o.around(-1f, 0.0) * MoleculeBuilder.C_H,
                    "w0" to hydroxyl,
                    // C–O–H about 109°: the H points out along x.
                    "w1" to hydroxyl + Vec3(MoleculeBuilder.O_H, 0f, 0f),
                )
        val formed = open + FrameBond("c0", "w2", mark = BondMark.NEW) + FrameBond("c1", "w0", mark = BondMark.NEW)
        return Reaction(
            id = "c2h4_h2o",
            reactants = listOf(Term(1, "C2H4", "CH2=CH2"), Term(1, "H2O")),
            products = listOf(Term(1, "CH3CH2OH")),
            condition = L10n("催化剂、加热、加压", "catalyst, heat, pressure"),
            visuals =
                listOf(
                    ConditionVisual(ConditionKind.HEAT, L10n("加热", "heat")),
                    ConditionVisual(ConditionKind.CATALYST, L10n("催化剂", "catalyst")),
                    ConditionVisual(ConditionKind.NOTE, L10n("加压", "pressure")),
                ),
            types = listOf(ReactionType.ADDITION),
            stages = setOf(SchoolStage.SENIOR),
            redox = emptyList(),
            loseLabel = NONE,
            gainLabel = NONE,
            steps =
                listOf(
                    step("乙烯遇到水", "Ethylene meets water",
                        "乙烯的 C=C 双键朝着上方的水分子 H—O—H。常温下两者不反应，要有催化剂、加热、加压。",
                        "Ethylene's C=C double bond faces a water molecule, H–O–H, above it. At room temperature nothing happens: a catalyst, heat and pressure are needed.",
                        cast.frame(start, bonds)),
                    step("标出要断的键", "The bonds that will break",
                        "双键里的一个键打开（红虚线）；水分子的一个 O—H 键也断开。",
                        "One of the two bonds in C=C opens (red dashes); one O–H bond of the water breaks too.",
                        cast.frame(start, marked)),
                    step("水分成 H 和 OH", "Water comes apart into H and OH",
                        "C=C 变成 C—C，两个 C 各空出一个价键；水分成一个 H 和一个 —OH。",
                        "C=C becomes C–C and each carbon has one free bond; the water has split into an H and an –OH.",
                        cast.frame(apart, open)),
                    step("成键：乙醇", "New bonds: ethanol",
                        "H 连到一个 C 上，—OH 连到另一个 C 上，得到乙醇 CH₃CH₂OH。没有原子被替下来，这也是加成反应。",
                        "The H joins one carbon and the –OH the other, giving ethanol, CH₃CH₂OH. Nothing is replaced: this is an addition too.",
                        cast.frame(done, formed)),
                ),
            property = L10n(
                "乙烯和水的加成：工业上用这个反应由乙烯制乙醇（乙烯水化法）。",
                "Ethylene adds water: industry makes ethanol from ethylene this way (the hydration of ethylene).",
            ),
            phenomenon = L10n("在工厂的反应器里进行，气态的乙烯和水蒸气变成乙醇，没有可见的现象。", "It is run in an industrial reactor: gaseous ethylene and steam become ethanol, with nothing to see."),
            source = S_ORG_2,
            kind = ReactionKind.BONDS,
        )
    }

    // ---- ethanol with sodium, and ethanol oxidised to acetaldehyde (v1.54.0) ---------------------

    /** Two ethanol molecules, one above the other, mirror images in y, their OH to the right: ids a0..a8 and b0..b8 (0, 1 = C; 2 = O; 3 = H on O; 7, 8 = H of CH₂). */
    private fun twoEthanols(cast: Cast): Map<String, Vec3> =
        cast.add("a", BundledMoleculeRepository.build("ethanol"), Vec3(-1.6f, 2.2f, 0f)) +
            cast.add("b", BundledMoleculeRepository.build("ethanol"), Vec3(-1.6f, -2.2f, 0f)) { Vec3(it.x, -it.y, it.z) }

    private fun ethanolSodium(): Reaction {
        val cast = Cast()
        val alcohols = twoEthanols(cast)
        cast.symbols["n0"] = "Na"
        cast.symbols["n1"] = "Na"
        val start = alcohols + mapOf("n0" to Vec3(2.8f, 1.5f, 0f), "n1" to Vec3(2.8f, -1.5f, 0f))
        val bonds = cast.bonds.toList()
        val marked = bonds.mark("a2", "a3", BondMark.BREAK).mark("b2", "b3", BondMark.BREAK)
        val open = bonds.without("a2", "a3").without("b2", "b3")
        val apart = start + mapOf("a3" to Vec3(1.6f, 0.6f, 0f), "b3" to Vec3(1.6f, -0.6f, 0f), "n0" to Vec3(1.9f, 2.4f, 0f), "n1" to Vec3(1.9f, -2.4f, 0f))
        // Each sodium takes the place the hydrogen had on its oxygen, 2.1 Å out; the two hydrogens pair up.
        fun beside(o: String, h: String) = start.getValue(o) + MoleculeBuilder.norm(start.getValue(h) - start.getValue(o)) * 2.1f
        val done = start + mapOf("n0" to beside("a2", "a3"), "n1" to beside("b2", "b3"), "a3" to Vec3(3.0f, 0.37f, 0f), "b3" to Vec3(3.0f, -0.37f, 0f))
        val formed = open + FrameBond("a2", "n0", mark = BondMark.NEW) + FrameBond("b2", "n1", mark = BondMark.NEW) + FrameBond("a3", "b3", mark = BondMark.NEW)
        return Reaction(
            id = "ethanol_na",
            reactants = listOf(Term(2, "CH3CH2OH"), Term(2, "Na")),
            products = listOf(Term(2, "CH3CH2ONa"), Term(1, "H2")),
            condition = null,
            types = listOf(ReactionType.DISPLACEMENT),
            stages = setOf(SchoolStage.SENIOR),
            redox = emptyList(),
            loseLabel = NONE,
            gainLabel = NONE,
            steps =
                listOf(
                    step("乙醇遇到钠", "Ethanol meets sodium",
                        "两个乙醇分子，各有一个羟基 —OH；右边是两个钠原子。",
                        "Two ethanol molecules, each with a hydroxyl group, –OH; on the right, two sodium atoms.",
                        cast.frame(start, bonds)),
                    step("标出要断的键", "The bonds that will break",
                        "断开的是羟基里的 O—H 键（红虚线）。乙基上的 C—H 键不断，所以每个乙醇分子只有一个 H 能被钠置换。",
                        "It is the O–H bond of the hydroxyl group that breaks (red dashes). The C–H bonds of the ethyl group do not, so only one H of each ethanol molecule can be displaced by sodium.",
                        cast.frame(start, marked)),
                    step("H 离开，钠靠近", "The H leaves, sodium moves in",
                        "两个 H 原子离开氧，钠原子靠近氧。",
                        "The two H atoms leave their oxygens, and the sodium atoms move towards the oxygens.",
                        cast.frame(apart, open)),
                    step("生成乙醇钠和氢气", "Sodium ethoxide and hydrogen",
                        "钠接在氧上，得到乙醇钠 CH₃CH₂ONa；两个 H 原子结合成一个氢分子 H₂。",
                        "Sodium now sits on the oxygen: sodium ethoxide, CH₃CH₂ONa. The two H atoms have joined into one hydrogen molecule, H₂.",
                        cast.frame(done, formed)),
                ),
            property = L10n(
                "乙醇羟基上的氢能被钠置换，但不如水里的氢活泼，所以反应比钠和水平缓得多。",
                "The hydrogen of ethanol's hydroxyl group can be displaced by sodium, but it is less reactive than the hydrogen of water, so the reaction is far gentler than sodium with water.",
            ),
            phenomenon = L10n(
                "钠沉在乙醇底部，表面缓慢地冒出气泡，不熔成小球；放出的气体点燃后火焰呈淡蓝色。",
                "The sodium sinks to the bottom of the ethanol and bubbles rise slowly from its surface; it does not melt into a ball. The gas burns with a pale blue flame.",
            ),
            source = S_ORG_3,
            kind = ReactionKind.BONDS,
        )
    }

    private fun ethanolOxidation(): Reaction {
        val cast = Cast()
        val alcohols = twoEthanols(cast)
        cast.symbols["x0"] = "O"
        cast.symbols["x1"] = "O"
        val start = alcohols + mapOf("x0" to Vec3(2.6f, 0.605f, 0f), "x1" to Vec3(2.6f, -0.605f, 0f))
        val bonds = cast.bonds + FrameBond("x0", "x1", 2)
        val marked =
            bonds.mark("a2", "a3", BondMark.BREAK).mark("b2", "b3", BondMark.BREAK)
                .mark("a1", "a7", BondMark.BREAK).mark("b1", "b7", BondMark.BREAK).mark("x0", "x1", BondMark.BREAK)
        val open = bonds.without("a2", "a3").without("b2", "b3").without("a1", "a7").without("b1", "b7").without("x0", "x1")
        val apart =
            start +
                mapOf(
                    "x0" to Vec3(2.6f, 1.3f, 0f), "x1" to Vec3(2.6f, -1.3f, 0f),
                    "a3" to Vec3(1.5f, 2.1f, 0f), "a7" to Vec3(0.9f, 3.3f, 0.4f),
                    "b3" to Vec3(1.5f, -2.1f, 0f), "b7" to Vec3(0.9f, -3.3f, 0.4f),
                )
        // Each oxygen atom takes two hydrogens: a water molecule (H–O–H 104.5°), the upper one above the lower.
        val water0 = Vec3(2.6f, 1.5f, 0f)
        val water1 = Vec3(2.6f, -1.5f, 0f)
        // The carbon that lost an H is flat now: C, O and H at 120° round it, C=O 1.21 Å.
        fun aldehyde(p: String): Map<String, Vec3> {
            val c = start.getValue("${p}1")
            val u = MoleculeBuilder.norm(start.getValue("${p}0") - c)
            val toO = start.getValue("${p}2") - c
            val v = MoleculeBuilder.norm(toO - u * MoleculeBuilder.dot(toO, u))
            return mapOf(
                "${p}2" to c + (u * -0.5f + v * 0.866f) * MoleculeBuilder.C_DOUBLE_O,
                "${p}8" to c + (u * -0.5f - v * 0.866f) * MoleculeBuilder.C_H,
            )
        }
        val done =
            start + aldehyde("a") + aldehyde("b") +
                mapOf(
                    "x0" to water0, "a3" to water0 + Vec3(-0.759f, -0.588f, 0f), "a7" to water0 + Vec3(0.759f, -0.588f, 0f),
                    "x1" to water1, "b3" to water1 + Vec3(-0.759f, 0.588f, 0f), "b7" to water1 + Vec3(0.759f, 0.588f, 0f),
                )
        val formed =
            open.mark("a1", "a2", BondMark.NEW, order = 2).mark("b1", "b2", BondMark.NEW, order = 2) +
                FrameBond("x0", "a3", mark = BondMark.NEW) + FrameBond("x0", "a7", mark = BondMark.NEW) +
                FrameBond("x1", "b3", mark = BondMark.NEW) + FrameBond("x1", "b7", mark = BondMark.NEW)
        return Reaction(
            id = "ethanol_o2",
            reactants = listOf(Term(2, "CH3CH2OH"), Term(1, "O2")),
            products = listOf(Term(2, "CH3CHO"), Term(2, "H2O")),
            condition = L10n("Cu、△", "Cu, heat"),
            visuals =
                listOf(
                    ConditionVisual(ConditionKind.HEAT, L10n("加热", "heat")),
                    ConditionVisual(ConditionKind.CATALYST, L10n("Cu · 催化剂", "Cu · catalyst")),
                ),
            types = listOf(ReactionType.REDOX),
            stages = setOf(SchoolStage.SENIOR),
            redox = emptyList(),
            loseLabel = NONE,
            gainLabel = NONE,
            steps =
                listOf(
                    step("乙醇遇到氧气", "Ethanol meets oxygen",
                        "两个乙醇分子和一个氧分子 O₂（O=O 双键）。要有铜作催化剂并加热。",
                        "Two ethanol molecules and one oxygen molecule, O₂ (an O=O double bond). Copper as catalyst and heat are needed.",
                        cast.frame(start, bonds)),
                    step("标出要断的键", "The bonds that will break",
                        "每个乙醇断两个键：羟基的 O—H 键，和连着羟基的那个碳上的一个 C—H 键。氧分子的 O=O 也断开。",
                        "Each ethanol breaks two bonds: the O–H of the hydroxyl group and one C–H on the carbon that carries it. The O=O of the oxygen molecule breaks too.",
                        cast.frame(start, marked)),
                    step("脱去两个 H", "Two H come off",
                        "每个乙醇分子脱下两个 H 原子；氧分子分成两个氧原子，各去接两个 H。",
                        "Each ethanol molecule gives up two H atoms; the oxygen molecule has split into two atoms, each on its way to two H.",
                        cast.frame(apart, open)),
                    step("生成乙醛和水", "Acetaldehyde and water",
                        "脱了氢的碳和氧之间变成 C=O 双键，这个碳连的三个原子落在同一平面上：乙醇变成了乙醛 CH₃CHO。脱下来的 H 和氧结合成水。",
                        "The carbon that lost hydrogen now shares a C=O double bond with oxygen, and its three neighbours lie in one plane: ethanol has become acetaldehyde, CH₃CHO. The hydrogens that came off have joined oxygen as water.",
                        cast.frame(done, formed)),
                ),
            property = L10n(
                "乙醇的催化氧化：在铜或银催化、加热的条件下，乙醇被氧气氧化成乙醛。有机物「去氢」就是被氧化。",
                "The catalytic oxidation of ethanol: with copper or silver as catalyst and heat, oxygen oxidises ethanol to acetaldehyde. For an organic molecule, losing hydrogen is being oxidised.",
            ),
            phenomenon = L10n(
                "烧红的铜丝在空气里变黑，趁热插进乙醇又变回红色；反复几次，能闻到刺激性气味（乙醛）。",
                "A red-hot copper wire turns black in air and red again when plunged, still hot, into ethanol; after a few rounds there is a sharp smell (acetaldehyde).",
            ),
            source = S_ORG_3,
            kind = ReactionKind.BONDS,
        )
    }

    // ---- ethanol and concentrated sulfuric acid: ethylene at 170 °C, diethyl ether at 140 °C (v1.64.0) ----

    /** CH3CH2OH -> CH2=CH2 + H2O: [hydration] run backwards, with the same atom ids. */
    private fun ethanolDehydration(): Reaction {
        val cast = Cast()
        val flat = cast.add("c", BundledMoleculeRepository.build("ethylene"), Vec3(0f, -0.9f, 0f))
        // w0 = O, w1 = its H, w2 = the H on the other carbon.
        cast.symbols["w0"] = "O"
        cast.symbols["w1"] = "H"
        cast.symbols["w2"] = "H"
        val o = Opened(-0.9f)
        val hydroxyl = o.c1 + o.around(1f, 0.0) * MoleculeBuilder.C_O
        val start =
            o.carbonsAndTheirH +
                mapOf("w2" to o.c0 + o.around(-1f, 0.0) * MoleculeBuilder.C_H, "w0" to hydroxyl, "w1" to hydroxyl + Vec3(MoleculeBuilder.O_H, 0f, 0f))
        val bonds = cast.bonds.mark("c0", "c1", BondMark.NONE, order = 1) + FrameBond("c0", "w2") + FrameBond("c1", "w0") + FrameBond("w0", "w1")
        val marked = bonds.mark("c0", "w2", BondMark.BREAK).mark("c1", "w0", BondMark.BREAK)
        val open = bonds.without("c0", "w2").without("c1", "w0")
        val apart = start + mapOf("w2" to Vec3(-1.0f, 1.4f, 0f), "w0" to Vec3(0.95f, 1.7f, 0f), "w1" to Vec3(0.95f, 1.7f + MoleculeBuilder.O_H, 0f))
        // Water above the flat ethylene (H–O–H 104.5°).
        val oxygen = Vec3(0.55f, 2.4f, 0f)
        val done = flat + mapOf("w0" to oxygen, "w1" to oxygen + Vec3(0f, MoleculeBuilder.O_H, 0f), "w2" to oxygen + Vec3(-0.968f, -0.25f, 0f) * MoleculeBuilder.O_H)
        val formed = open.mark("c0", "c1", BondMark.NEW, order = 2) + FrameBond("w0", "w2", mark = BondMark.NEW)
        return Reaction(
            id = "ethanol_dehydration",
            reactants = listOf(Term(1, "CH3CH2OH")),
            products = listOf(Term(1, "C2H4", "CH2=CH2"), Term(1, "H2O")),
            condition = L10n("浓硫酸、170 ℃", "conc. H₂SO₄, 170 °C"),
            visuals =
                listOf(
                    ConditionVisual(ConditionKind.HEAT, L10n("170 ℃", "170 °C")),
                    ConditionVisual(ConditionKind.CATALYST, L10n("浓硫酸 · 催化剂", "conc. H₂SO₄ · catalyst")),
                ),
            types = listOf(ReactionType.ELIMINATION),
            stages = setOf(SchoolStage.SENIOR),
            redox = emptyList(),
            loseLabel = NONE,
            gainLabel = NONE,
            steps =
                listOf(
                    step("乙醇和浓硫酸", "Ethanol with concentrated sulfuric acid",
                        "一个乙醇分子：羟基 —OH 连在一个碳上，相邻的碳上有 H。把它和浓硫酸混合，迅速加热到 170 ℃。",
                        "One ethanol molecule: the hydroxyl group, –OH, sits on one carbon, and the carbon next to it carries H. It is mixed with concentrated sulfuric acid and heated quickly to 170 °C.",
                        cast.frame(start, bonds)),
                    step("标出要断的键", "The bonds that will break",
                        "断两个键（红虚线）：连着羟基的 C—O 键，和相邻那个碳上的一个 C—H 键。",
                        "Two bonds break (red dashes): the C–O bond to the hydroxyl group and one C–H bond on the neighbouring carbon.",
                        cast.frame(start, marked)),
                    step("脱下 H 和 —OH", "H and –OH come off",
                        "—OH 和 H 分别离开两个碳，两个碳各空出一个价键。",
                        "The –OH leaves one carbon and the H the other; each carbon now has one free bond.",
                        cast.frame(apart, open)),
                    step("生成乙烯和水", "Ethylene and water",
                        "两个碳用空出的价键再连一次，C—C 变成 C=C，六个原子落到同一平面上：乙烯。脱下的 H 和 —OH 结合成水。从一个分子里脱去小分子、生成不饱和键，这叫消去反应。",
                        "The two carbons use their free bonds to join once more: C–C becomes C=C and all six atoms settle into one plane. This is ethylene. The H and the –OH have joined as water. Losing a small molecule from one molecule to leave an unsaturated bond is called elimination.",
                        cast.frame(done, formed)),
                ),
            property = L10n(
                "乙醇的消去反应：实验室用它制乙烯，浓硫酸作催化剂和脱水剂。和羟基相邻的碳上要有氢，醇才能这样脱水。",
                "The elimination of ethanol: the laboratory way to make ethylene, with concentrated sulfuric acid as catalyst and dehydrating agent. An alcohol can lose water this way only if the carbon next to the hydroxyl carbon carries a hydrogen.",
            ),
            phenomenon = L10n(
                "有无色气体生成，混合液慢慢变黑；气体先通过氢氧化钠溶液，再通入溴的四氯化碳溶液或酸性高锰酸钾溶液，溶液褪色。",
                "A colourless gas comes off and the mixture slowly darkens. Passed first through sodium hydroxide solution, the gas then decolourises bromine in tetrachloromethane and acidic potassium permanganate.",
            ),
            source = S_ALCOHOL,
            kind = ReactionKind.BONDS,
        )
    }

    /** 2 CH3CH2OH -> CH3CH2OCH2CH3 + H2O: ids a0..a8 (left) and b0..b8 (right, mirrored in x); 0, 1 = C; 2 = O; 3 = H on O. */
    private fun etherFromEthanol(): Reaction {
        val cast = Cast()
        val ethanol = BundledMoleculeRepository.build("ethanol")
        val site = ethanol.p(2)
        // The two oxygens start 3.4 Å apart, either side of x = 0, the hydroxyl groups facing each other.
        val half = 1.7f
        val a = cast.add("a", ethanol, Vec3(-site.x - half, 0.7f, 0f))
        val b = cast.add("b", BundledMoleculeRepository.build("ethanol"), Vec3(site.x + half, 0.7f, 0f)) { Vec3(-it.x, it.y, it.z) }
        val start = a + b
        val bonds = cast.bonds.toList()
        val marked = bonds.mark("a2", "a3", BondMark.BREAK).mark("b1", "b2", BondMark.BREAK)
        val open = bonds.without("a2", "a3").without("b1", "b2")
        val y = start.getValue("a2").y
        val hydroxylH = start.getValue("b3") - start.getValue("b2")
        val apart = start + mapOf("a3" to Vec3(-1.3f, y - 1.4f, 0f), "b2" to Vec3(0.7f, y - 1.5f, 0f), "b3" to Vec3(0.7f, y - 1.5f, 0f) + hydroxylH)
        // The right-hand ethyl group arrives where its own oxygen used to hold it, now on the left-hand oxygen:
        // C–O–C is the zig-zag angle and the five heavy atoms lie in one plane. Water forms below (H–O–H 104.5°).
        val water = Vec3(0f, y - 2.4f, 0f)
        val left = a.keys - "a3"
        val right = b.keys - setOf("b2", "b3")
        val done =
            start.shift(left, Vec3(half, 0f, 0f)).shift(right, Vec3(-half, 0f, 0f)) +
                mapOf("b2" to water, "b3" to water + Vec3(0.759f, -0.588f, 0f), "a3" to water + Vec3(-0.759f, -0.588f, 0f))
        val formed = open + FrameBond("a2", "b1", mark = BondMark.NEW) + FrameBond("a3", "b2", mark = BondMark.NEW)
        return Reaction(
            id = "ethanol_ether",
            reactants = listOf(Term(2, "CH3CH2OH")),
            products = listOf(Term(1, "CH3CH2OCH2CH3"), Term(1, "H2O")),
            condition = L10n("浓硫酸、140 ℃", "conc. H₂SO₄, 140 °C"),
            visuals =
                listOf(
                    ConditionVisual(ConditionKind.HEAT, L10n("140 ℃", "140 °C")),
                    ConditionVisual(ConditionKind.CATALYST, L10n("浓硫酸 · 催化剂", "conc. H₂SO₄ · catalyst")),
                ),
            types = listOf(ReactionType.SUBSTITUTION),
            stages = setOf(SchoolStage.SENIOR),
            redox = emptyList(),
            loseLabel = NONE,
            gainLabel = NONE,
            steps =
                listOf(
                    step("两个乙醇分子", "Two ethanol molecules",
                        "两个乙醇分子，羟基朝着对方。浓硫酸作催化剂，温度控制在 140 ℃ 左右。",
                        "Two ethanol molecules with their hydroxyl groups facing each other. Concentrated sulfuric acid is the catalyst and the temperature is held near 140 °C.",
                        cast.frame(start, bonds)),
                    step("标出要断的键", "The bonds that will break",
                        "两个分子断的键不一样（红虚线）：左边的断羟基里的 O—H 键，右边的断 C—O 键。",
                        "The two molecules break different bonds (red dashes): the left one its O–H bond, the right one its C–O bond.",
                        cast.frame(start, marked)),
                    step("脱下 H 和 —OH", "H and –OH come off",
                        "左边的乙醇脱下羟基上的 H，右边的乙醇脱下整个 —OH。",
                        "The left ethanol gives up the H of its hydroxyl group; the right one gives up its whole –OH.",
                        cast.frame(apart, open)),
                    step("生成乙醚和水", "Diethyl ether and water",
                        "左边的氧连到右边的碳上，两个乙基通过一个氧原子连在一起：乙醚 CH₃CH₂—O—CH₂CH₃。脱下的 H 和 —OH 结合成水。",
                        "The oxygen on the left bonds to the carbon on the right, and one oxygen atom now joins two ethyl groups: diethyl ether, CH₃CH₂–O–CH₂CH₃. The H and the –OH have joined as water.",
                        cast.frame(done, formed)),
                ),
            property = L10n(
                "乙醇的分子间脱水：两个乙醇分子之间脱去一个水分子生成乙醚，属于取代反应。同样是乙醇和浓硫酸，140 ℃ 左右主要生成乙醚，170 ℃ 主要生成乙烯：温度不同，产物不同。",
                "Dehydration between molecules: two ethanol molecules lose one water molecule between them and give diethyl ether, a substitution. The same ethanol and sulfuric acid give mainly ether near 140 °C and mainly ethylene at 170 °C: a different temperature, a different product.",
            ),
            phenomenon = L10n(
                "乙醚是无色、容易挥发的液体，有特殊的气味，沸点约 35 ℃，蒸气很容易着火。",
                "Diethyl ether is a colourless, volatile liquid with a characteristic smell; it boils at about 35 °C and its vapour catches fire very easily.",
            ),
            source = S_ALCOHOL,
            kind = ReactionKind.BONDS,
        )
    }

    // ---- CH≡CH + Br2 -> CHBr=CHBr and CH≡CH + HCl -> CH2=CHCl (v1.62.0) --------------------------

    /**
     * Acetylene along x (c0, c1 the carbons; c2 the H on c0, c3 the H on c1) with a molecule X–Y above it, X over c0.
     * In the product both carbons are flat, 120° apart: [trans] puts Y below c1 and c1's H above (the two new atoms
     * on opposite sides of the double bond), otherwise both new atoms are above.
     */
    private fun alkyneAddition(
        id: String, x: String, y: String, xy: Float, cx: Float, cy: Float, trans: Boolean,
        reactants: List<Term>, products: List<Term>, condition: L10n?, visuals: List<ConditionVisual>,
        steps: List<Pair<L10n, L10n>>, property: L10n, phenomenon: L10n,
    ): Reaction {
        val cast = Cast()
        val y0 = -0.9f
        val e = cast.add("c", BundledMoleculeRepository.build("acetylene"), Vec3(0f, y0, 0f))
        cast.symbols["x0"] = x
        cast.symbols["y0"] = y
        val start = e + mapOf("x0" to Vec3(-xy / 2f, 2.1f, 0f), "y0" to Vec3(xy / 2f, 2.1f, 0f))
        val bonds = cast.bonds + FrameBond("x0", "y0")
        val marked = bonds.mark("c0", "c1", BondMark.BREAK_ONE).mark("x0", "y0", BondMark.BREAK)
        val open = bonds.without("x0", "y0").mark("c0", "c1", BondMark.NONE, order = 2)
        val apart = start + mapOf("x0" to Vec3(-1.6f, 1.2f, 0f), "y0" to if (trans) Vec3(2.4f, 0.6f, 0f) else Vec3(1.6f, 1.2f, 0f))
        val c0 = Vec3(-MoleculeBuilder.C_DOUBLE / 2f, y0, 0f)
        val c1 = Vec3(MoleculeBuilder.C_DOUBLE / 2f, y0, 0f)
        fun out(sign: Float, up: Boolean) = Vec3(sign * 0.5f, if (up) 0.866f else -0.866f, 0f)
        val done =
            mapOf(
                "c0" to c0, "c1" to c1,
                "x0" to c0 + out(-1f, true) * cx,
                "c2" to c0 + out(-1f, false) * MoleculeBuilder.C_H,
                "y0" to c1 + out(1f, !trans) * cy,
                "c3" to c1 + out(1f, trans) * MoleculeBuilder.C_H,
            )
        val formed = open + FrameBond("c0", "x0", mark = BondMark.NEW) + FrameBond("c1", "y0", mark = BondMark.NEW)
        val frames = listOf(cast.frame(start, bonds), cast.frame(start, marked), cast.frame(apart, open), cast.frame(done, formed))
        return Reaction(
            id = id, reactants = reactants, products = products, condition = condition, visuals = visuals,
            types = listOf(ReactionType.ADDITION), stages = setOf(SchoolStage.SENIOR), redox = emptyList(), loseLabel = NONE, gainLabel = NONE,
            steps = steps.mapIndexed { i, (title, why) -> ReactionStep(title, why, frames[i], moved = 0) },
            property = property, phenomenon = phenomenon, source = S_ALKYNE, kind = ReactionKind.BONDS,
        )
    }

    private fun acetyleneBromine() =
        alkyneAddition(
            id = "c2h2_br2", x = "Br", y = "Br", xy = MoleculeBuilder.BR_BR, cx = MoleculeBuilder.C_BR, cy = MoleculeBuilder.C_BR, trans = true,
            reactants = listOf(Term(1, "C2H2", "CH≡CH"), Term(1, "Br2")),
            products = listOf(Term(1, "C2H2Br2", "CHBr=CHBr")),
            condition = null, visuals = emptyList(),
            steps =
                listOf(
                    L10n("乙炔遇到溴", "Acetylene meets bromine") to
                        L10n("乙炔的两个 C 之间是三键（三根棍），4 个原子在一条直线上。溴分子 Br₂ 从上方靠近。", "The two carbons of acetylene share a triple bond (three sticks) and all four atoms lie on one line. A Br₂ molecule approaches from above."),
                    L10n("标出要断的键", "The bonds that will break") to
                        L10n("三键里有一个键比较容易断开（红虚线）；Br—Br 键也断开。", "One of the three bonds in C≡C opens easily (red dashes); the Br–Br bond breaks too."),
                    L10n("三键变双键", "The triple bond becomes a double bond") to
                        L10n("C≡C 变成 C=C，两个 C 各空出一个价键；两个 Br 分开。", "C≡C becomes C=C and each carbon has one free bond; the two Br separate."),
                    L10n("成键：1,2-二溴乙烯", "New bonds: 1,2-dibromoethene") to
                        L10n("两个 Br 分别连到两个 C 上，分子从直线形变成平面形。它还有一个双键，可以再加一分子溴，变成 CHBr₂CHBr₂。", "One Br joins each carbon and the molecule goes from a straight line to a flat shape. It still has a double bond and can add a second Br₂, giving CHBr₂CHBr₂."),
                ),
            property = L10n(
                "乙炔的加成反应：三键里的键可以一个一个打开，先加一分子溴，再加一分子溴。",
                "Addition to acetylene: the bonds of the triple bond open one at a time, taking up first one molecule of bromine and then another.",
            ),
            phenomenon = L10n("乙炔通入溴的四氯化碳溶液，红棕色褪去。", "Acetylene passed into bromine in carbon tetrachloride takes away the red-brown colour."),
        )

    private fun acetyleneHydrogenChloride() =
        alkyneAddition(
            id = "c2h2_hcl", x = "H", y = "Cl", xy = MoleculeBuilder.H_CL, cx = MoleculeBuilder.C_H, cy = MoleculeBuilder.C_CL, trans = false,
            reactants = listOf(Term(1, "C2H2", "CH≡CH"), Term(1, "HCl")),
            products = listOf(Term(1, "C2H3Cl", "CH2=CHCl")),
            condition = L10n("催化剂、△", "catalyst, heat"),
            visuals = listOf(ConditionVisual(ConditionKind.HEAT, L10n("加热", "heat")), ConditionVisual(ConditionKind.CATALYST, L10n("催化剂", "catalyst"))),
            steps =
                listOf(
                    L10n("乙炔遇到氯化氢", "Acetylene meets hydrogen chloride") to
                        L10n("直线形的乙炔 H—C≡C—H，上方是一个氯化氢分子 H—Cl。", "Linear acetylene, H–C≡C–H, with a molecule of hydrogen chloride, H–Cl, above it."),
                    L10n("标出要断的键", "The bonds that will break") to
                        L10n("三键里的一个键打开（红虚线）；H—Cl 键也断开。", "One of the three bonds in C≡C opens (red dashes); the H–Cl bond breaks too."),
                    L10n("三键变双键", "The triple bond becomes a double bond") to
                        L10n("C≡C 变成 C=C，两个 C 各空出一个价键；H 和 Cl 分开。", "C≡C becomes C=C and each carbon has one free bond; H and Cl separate."),
                    L10n("成键：氯乙烯", "New bonds: vinyl chloride") to
                        L10n("H 连到一个 C 上，Cl 连到另一个 C 上，得到氯乙烯 CH₂=CHCl，6 个原子在同一平面上。", "The H joins one carbon and the Cl the other: vinyl chloride, CH₂=CHCl, with all six atoms in one plane."),
                ),
            property = L10n(
                "氯乙烯还留着一个双键，许多氯乙烯分子可以再加聚成聚氯乙烯（PVC），做水管、电线皮和门窗型材。",
                "Vinyl chloride keeps a double bond, and many of its molecules can add to one another to make poly(vinyl chloride), PVC, used for pipes, cable sheathing and window frames.",
            ),
            phenomenon = L10n("在工厂的反应器里进行，气体变成气体，没有可见的现象。", "It is run in an industrial reactor: gases give a gas, with nothing to see."),
        )

    // ---- CH3COOH + CH3CH2OH <=> CH3COOCH2CH3 + H2O ---------------------------------------------

    private fun esterification(): Reaction {
        val cast = Cast()
        // acetic acid: a0 CH3 C, a1 carboxyl C, a2 O(H), a3 =O, a4 H on O, a5..a7 H
        val acid = cast.add("a", BundledMoleculeRepository.build("acetic"), Vec3(-3.1f, 0f, 0f))
        // ethanol mirrored so its OH faces the acid: e0 CH3 C, e1 CH2 C, e2 O, e3 H on O, e4..e6, e7..e8 H
        val alcohol = cast.add("e", BundledMoleculeRepository.build("ethanol"), Vec3(3.4f, 0f, 0f)) { Vec3(-it.x, it.y, it.z) }
        val start = acid + alcohol
        val bonds = cast.bonds.toList()
        val marked = bonds.mark("a1", "a2", BondMark.BREAK).mark("e2", "e3", BondMark.BREAK)
        // Water from the acid's OH and the alcohol's H.
        val w = BundledMoleculeRepository.build("water")
        val waterAt = Vec3(0f, -2.3f, 0f)
        val water = mapOf("a2" to w.p(0) + waterAt, "a4" to w.p(1) + waterAt, "e3" to w.p(2) + waterAt)
        val acyl = listOf("a0", "a1", "a3", "a5", "a6", "a7")
        val ethoxy = listOf("e0", "e1", "e2", "e4", "e5", "e6", "e7", "e8")
        val apart = start.shift(acyl, Vec3(0.5f, 0.4f, 0f)).shift(ethoxy, Vec3(-0.5f, 0.4f, 0f)) + water
        val open = bonds.without("a1", "a2").without("e2", "e3") + FrameBond("a2", "e3", mark = BondMark.NEW)
        // Ester atoms in builder order -> the ids they came from.
        val es = BundledMoleculeRepository.build("ester")
        val map = listOf("a0", "a1", "e2", "a3", "e1", "e0", "a5", "a6", "a7", "e7", "e8", "e4", "e5", "e6")
        val esterAt = Vec3(0f, 0.7f, 0f)
        val done = map.mapIndexed { i, id -> id to es.p(i) + esterAt }.toMap() + water
        val formed = open + FrameBond("a1", "e2", mark = BondMark.NEW)
        return Reaction(
            id = "esterification",
            reactants = listOf(Term(1, "CH3COOH"), Term(1, "CH3CH2OH")),
            products = listOf(Term(1, "CH3COOCH2CH3"), Term(1, "H2O")),
            condition = L10n("浓硫酸、△", "conc. H₂SO₄, heat"),
            visuals =
                listOf(
                    ConditionVisual(ConditionKind.HEAT, L10n("加热", "heat")),
                    ConditionVisual(ConditionKind.CATALYST, L10n("浓硫酸 · 催化剂", "conc. H₂SO₄ · catalyst")),
                ),
            types = listOf(ReactionType.ESTERIFICATION, ReactionType.SUBSTITUTION),
            stages = setOf(SchoolStage.SENIOR),
            redox = emptyList(),
            loseLabel = NONE,
            gainLabel = NONE,
            steps =
                listOf(
                    step("乙酸和乙醇", "Acetic acid and ethanol",
                        "乙酸的官能团是羧基 —COOH，乙醇的官能团是羟基 —OH。浓硫酸作催化剂，加热。",
                        "Acetic acid carries a carboxyl group –COOH, ethanol a hydroxyl group –OH. Concentrated sulfuric acid catalyses; the mixture is heated.",
                        cast.frame(start, bonds)),
                    step("酸脱羟基、醇脱氢", "The acid loses OH, the alcohol loses H",
                        "断开的是乙酸羧基里的 C—O 键和乙醇羟基里的 O—H 键（红虚线）。这是用同位素示踪法证明的。",
                        "The bonds that break are the C–O bond in the acid's carboxyl group and the O–H bond in the alcohol (red dashes), as isotope labelling shows.",
                        cast.frame(start, marked)),
                    step("—OH 和 H 结合成水", "OH and H become water",
                        "乙酸脱下的 —OH 和乙醇脱下的 H 结合成 H₂O（金色是新形成的 O—H 键）。",
                        "The OH from the acid and the H from the alcohol join into H₂O (gold: the new O–H bond).",
                        cast.frame(apart, open)),
                    step("成键：乙酸乙酯", "New bond: ethyl acetate",
                        "乙酸剩下的部分和乙醇剩下的部分通过 C—O 键连起来，生成乙酸乙酯。左边 C 4、H 10、O 3，右边也一样。反应可逆。",
                        "What is left of each joins through a new C–O bond: ethyl acetate. Left: C 4, H 10, O 3; right: the same. The reaction is reversible.",
                        cast.frame(done, formed)),
                ),
            property = L10n(
                "酯化反应：酸和醇反应生成酯和水，属于取代反应。反应可逆；浓硫酸作催化剂和吸水剂。",
                "Esterification: an acid and an alcohol give an ester and water, a kind of substitution. It is reversible; concentrated sulfuric acid is catalyst and drying agent.",
            ),
            phenomenon = L10n(
                "饱和碳酸钠溶液的液面上有透明的油状液体生成，能闻到香味。",
                "A clear oily layer forms on the saturated sodium carbonate solution, with a fruity smell.",
            ),
            source = S_ORG_3,
            kind = ReactionKind.BONDS,
            reversible = true,
        )
    }

    val ALL: List<Reaction> by lazy { listOf(chlorination(), bromination(), hydrogenation(), hydration(), acetyleneBromine(), acetyleneHydrogenChloride(), ethanolSodium(), ethanolOxidation(), ethanolDehydration(), etherFromEthanol(), esterification()) }
}
