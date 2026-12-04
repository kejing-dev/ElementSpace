package com.example.elementspace.p7c3a91e4.data.repository

import com.example.elementspace.p7c3a91e4.domain.model.BondMark
import com.example.elementspace.p7c3a91e4.domain.model.ChargeTint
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
import com.example.elementspace.p7c3a91e4.domain.model.Term
import com.example.elementspace.p7c3a91e4.domain.model.Vec3
import com.example.elementspace.p7c3a91e4.domain.usecase.MoleculeBuilder
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Organic reaction mechanisms (v1.28.0, university level): the same reaction step by step, with the
 * intermediate that a school equation leaves out (a carbocation, an alkoxide) or the transition state
 * of a one-step reaction. Ball-and-stick frames like [OrganicReactions]; every frame holds the same
 * atoms. Gold dashes are a bond being made, red dashes a bond being broken; a charged atom carries
 * its sign and a faint red (+) or blue (−) glow.
 *
 * What happens in each mechanism: Clayden, Greeves & Warren, Organic Chemistry (2nd ed., OUP 2012),
 * chapter given in each entry; the reactions themselves are in 人教版 选择性必修3「有机化学基础」.
 * Positions are built from textbook bond lengths and ideal angles (tetrahedral 109.5°, trigonal 120°):
 * good enough to read the shape, not computed structures. Transition states are drawn half-way.
 */
object OrganicMechanisms {
    private const val SCALE = OrganicReactions.SCALE
    private const val AXIAL = 0.3333f
    private const val RADIAL = 0.9428f
    private const val C_H = 1.09f
    private const val O_H = 0.96f

    /** Degrees the pictures with a flat molecule in the xz plane are turned towards the viewer. */
    private const val VIEW_TILT = 35f
    private val NONE = L10n("", "")

    private fun clayden(chapter: Int, zh: String, en: String) =
        L10n("Clayden, Greeves & Warren《Organic Chemistry》第 2 版 第 $chapter 章「$zh」", "Clayden, Greeves & Warren, Organic Chemistry, 2nd ed., ch. $chapter ($en)")

    private fun pep(zh: String, en: String) = L10n("人教版高中化学 选择性必修3 $zh", "PEP Organic Chemistry (Selective Compulsory 3), $en")

    private fun both(a: L10n, b: L10n) = L10n("${a.zh}；${b.zh}", "${a.en}; ${b.en}")

    private fun rad(degrees: Float) = degrees * PI.toFloat() / 180f

    private val X = Vec3(1f, 0f, 0f)

    /** Two unit vectors at right angles to [axis] and to each other; the first is as close to +y as it can be. */
    private fun across(axis: Vec3): Pair<Vec3, Vec3> {
        val a = MoleculeBuilder.norm(axis)
        val helper = if (kotlin.math.abs(a.y) < 0.9f) Vec3(0f, 1f, 0f) else X
        val u = MoleculeBuilder.norm(helper - a * MoleculeBuilder.dot(helper, a))
        return u to MoleculeBuilder.cross(a, u)
    }

    /** The three other bond directions of a tetrahedral atom whose fourth bond points along −[axis]. */
    private fun tripod(axis: Vec3, phase: Float = 0f): List<Vec3> {
        val a = MoleculeBuilder.norm(axis)
        val (u, v) = across(a)
        return (0 until 3).map { k ->
            val t = rad(phase + 120f * k)
            a * AXIAL + (u * cos(t) + v * sin(t)) * RADIAL
        }
    }

    /** Three directions 120° apart in the plane at right angles to [axis]. */
    private fun flat(axis: Vec3, phase: Float = 0f): List<Vec3> {
        val (u, v) = across(axis)
        return (0 until 3).map { k ->
            val t = rad(phase + 120f * k)
            u * cos(t) + v * sin(t)
        }
    }

    /** Positions of the three H of a methyl carbon at [carbon] bonded to an atom at [parent]. */
    private fun methyl(ids: List<String>, carbon: Vec3, parent: Vec3, phase: Float = 60f): Map<String, Vec3> =
        tripod(carbon - parent, phase).mapIndexed { i, d -> ids[i] to carbon + d * C_H }.toMap()

    /** The atoms of one mechanism, in drawing order, and what turns positions into a frame. */
    private class Cast(vararg atoms: Pair<String, String>, private val tilt: Float = 0f) {
        val symbols = linkedMapOf(*atoms)

        /** Turns the picture about the x axis: a molecule lying flat in the xz plane is then seen from above, not edge-on. */
        private fun tilted(p: Vec3): Vec3 {
            val t = tilt * PI.toFloat() / 180f
            return Vec3(p.x, p.y * cos(t) - p.z * sin(t), p.y * sin(t) + p.z * cos(t))
        }

        fun frame(positions: Map<String, Vec3>, bonds: List<FrameBond>, charges: Map<String, Int> = emptyMap(), partial: Map<String, Int> = emptyMap()): ReactionFrame {
            require(positions.keys == symbols.keys) { "frame must place every atom: ${symbols.keys - positions.keys} / ${positions.keys - symbols.keys}" }
            return ReactionFrame(
                atoms =
                    symbols.map { (id, symbol) ->
                        val charge = charges[id] ?: 0
                        val tint =
                            when {
                                charge > 0 -> ChargeTint.POSITIVE
                                charge < 0 -> ChargeTint.NEGATIVE
                                (partial[id] ?: 0) > 0 -> ChargeTint.PARTIAL_POSITIVE
                                (partial[id] ?: 0) < 0 -> ChargeTint.PARTIAL_NEGATIVE
                                else -> ChargeTint.NONE
                            }
                        val label = if (charge > 0) "$symbol⁺" else if (charge < 0) "$symbol⁻" else null
                        FrameAtom(id, symbol, tilted(positions.getValue(id)) * SCALE, label = label, tint = tint)
                    },
                bonds = bonds,
            )
        }
    }

    private fun bond(a: String, b: String, order: Int = 1, mark: BondMark = BondMark.NONE) = FrameBond(a, b, order, mark)

    private fun List<FrameBond>.mark(a: String, b: String, mark: BondMark, order: Int? = null): List<FrameBond> =
        map { if ((it.a == a && it.b == b) || (it.a == b && it.b == a)) it.copy(mark = mark, order = order ?: it.order) else it }

    private fun List<FrameBond>.without(a: String, b: String): List<FrameBond> = filterNot { (it.a == a && it.b == b) || (it.a == b && it.b == a) }

    private fun step(zh: String, en: String, whyZh: String, whyEn: String, frame: ReactionFrame) = ReactionStep(L10n(zh, en), L10n(whyZh, whyEn), frame, moved = 0)

    private fun reaction(
        id: String, reactants: List<Term>, products: List<Term>, condition: L10n?, visual: ConditionKind?, types: List<ReactionType>,
        steps: List<ReactionStep>, property: L10n, phenomenon: L10n, source: L10n, conditionSteps: Set<Int> = setOf(1, 2),
    ) = Reaction(
        id = id, reactants = reactants, products = products, condition = condition,
        visuals = if (condition != null && visual != null) listOf(ConditionVisual(visual, condition)) else emptyList(),
        types = types,
        // No school stage: the mechanisms are university material and are listed at that level only.
        stages = emptySet(),
        redox = emptyList(), loseLabel = NONE, gainLabel = NONE, steps = steps,
        property = property, phenomenon = phenomenon, source = source, kind = ReactionKind.BONDS, conditionSteps = conditionSteps,
    )

    // ---- SN2: CH3Br + OH⁻ → CH3OH + Br⁻ ---------------------------------------------------------

    private fun sn2(): Reaction {
        val cast = Cast("o" to "O", "ho" to "H", "c" to "C", "h1" to "H", "h2" to "H", "h3" to "H", "br" to "Br")
        val c = Vec3.ZERO
        val hs = listOf("h1", "h2", "h3")
        // Br on +x; the three H lean to −x, the side the hydroxide comes from.
        fun hydrogens(directions: List<Vec3>) = hs.mapIndexed { i, id -> id to c + directions[i] * C_H }.toMap()
        fun hydroxide(o: Vec3) = mapOf("o" to o, "ho" to o + Vec3(-0.317f, 0.948f, 0f) * O_H)
        val base = listOf(bond("o", "ho"), bond("c", "h1"), bond("c", "h2"), bond("c", "h3"))
        val start = hydroxide(Vec3(-3.4f, 0f, 0f)) + hydrogens(tripod(X * -1f)) + mapOf("c" to c, "br" to Vec3(1.94f, 0f, 0f))
        val near = hydroxide(Vec3(-2.6f, 0f, 0f)) + hydrogens(tripod(X * -1f)) + mapOf("c" to c, "br" to Vec3(1.94f, 0f, 0f))
        val top = hydroxide(Vec3(-2.0f, 0f, 0f)) + hydrogens(flat(X)) + mapOf("c" to c, "br" to Vec3(2.35f, 0f, 0f))
        val done = hydroxide(Vec3(-1.43f, 0f, 0f)) + hydrogens(tripod(X)) + mapOf("c" to c, "br" to Vec3(3.6f, 0f, 0f))
        val attack = base + bond("c", "br", mark = BondMark.BREAK) + bond("o", "c", mark = BondMark.FORMING)
        return reaction(
            "mech_sn2",
            listOf(Term(1, "CH3Br"), Term(1, "OH", "OH⁻")), listOf(Term(1, "CH4O", "CH3OH"), Term(1, "Br", "Br⁻")),
            L10n("NaOH 水溶液", "aqueous NaOH"), ConditionKind.NOTE, listOf(ReactionType.SUBSTITUTION),
            listOf(
                step("氢氧根靠近溴甲烷", "Hydroxide approaches bromomethane",
                    "溴比碳更吸引电子，C—Br 键里的电子偏向溴，碳带一点正电。带负电的 OH⁻ 是亲核试剂：它带着孤电子对，会去找这个缺电子的碳。",
                    "Bromine pulls electrons harder than carbon, so the electrons of the C–Br bond lean towards bromine and the carbon is slightly positive. Negatively charged OH⁻ is a nucleophile: it brings a lone pair and looks for that electron-poor carbon.",
                    cast.frame(start, base + bond("c", "br"), charges = mapOf("o" to -1))),
                step("从溴的正背面进攻", "Attack from the side opposite bromine",
                    "OH⁻ 只从 C—Br 键的正背面靠近碳：正面有溴挡着。金色虚线是正在形成的 C—O 键，红色虚线是就要断开的 C—Br 键。",
                    "OH⁻ comes at the carbon only from directly behind the C–Br bond: the front is blocked by bromine. Gold dashes are the C–O bond being made, red dashes the C–Br bond about to break.",
                    cast.frame(near, attack, charges = mapOf("o" to -1))),
                step("过渡态：五个基团围着碳", "Transition state: five groups round carbon",
                    "新键形成和旧键断开同时进行，中间没有停下来的产物。这一刻 3 个 H 被推到同一个平面，O 和 Br 一前一后各连着半个键，负电荷分摊在两头。能量在这里最高。",
                    "The new bond forms as the old one breaks, with no intermediate in between. At this instant the three H are pushed into one plane, O and Br hold half a bond each on either side, and the negative charge is shared between them. This is the top of the energy hill.",
                    cast.frame(top, attack, partial = mapOf("o" to -1, "br" to -1))),
                step("构型翻转，溴离子离开", "Inversion; bromide leaves",
                    "C—O 键形成，Br⁻ 带着原来成键的那对电子离开。3 个 H 像被风吹翻的伞一样翻到另一边，这叫瓦尔登翻转。",
                    "The C–O bond is made and Br⁻ leaves with the pair of electrons that was the bond. The three H flip to the other side like an umbrella in the wind: Walden inversion.",
                    cast.frame(done, base + bond("o", "c", mark = BondMark.NEW), charges = mapOf("br" to -1))),
            ),
            L10n(
                "SN2（双分子亲核取代）：亲核试剂从离去基团的背面进攻，一步完成，没有中间体。速率 = k[卤代烃][亲核试剂]，两种粒子的浓度都有影响。碳上如果连着 4 个不同的基团，产物的构型和原料相反。甲基和伯卤代烃背面空，最容易走这条路。",
                "SN2 (bimolecular nucleophilic substitution): the nucleophile attacks from behind the leaving group in a single step, with no intermediate. Rate = k[haloalkane][nucleophile]: both concentrations count. If the carbon carries four different groups, the product has the opposite configuration. Methyl and primary haloalkanes, open at the back, react this way most easily.",
            ),
            L10n(
                "教材里用溴乙烷做：和 NaOH 水溶液共热后，取上层清液，用稀硝酸酸化，再滴加硝酸银溶液，出现淡黄色的溴化银沉淀，说明有 Br⁻ 生成。",
                "The school experiment uses bromoethane: after warming with aqueous NaOH, the upper layer is acidified with dilute nitric acid and silver nitrate is added. Pale-yellow silver bromide shows that Br⁻ has formed.",
            ),
            both(pep("第三章第一节「卤代烃」", "Ch. 3 §1 (Haloalkanes)"), clayden(15, "饱和碳上的亲核取代", "Nucleophilic substitution at saturated carbon")),
        )
    }

    // ---- SN1: (CH3)3CBr + H2O → (CH3)3COH + HBr -------------------------------------------------

    private fun sn1(): Reaction {
        val methyls = listOf("m1", "m2", "m3")
        val cast =
            Cast(
                "c" to "C", "m1" to "C", "m2" to "C", "m3" to "C",
                "m1a" to "H", "m1b" to "H", "m1c" to "H", "m2a" to "H", "m2b" to "H", "m2c" to "H", "m3a" to "H", "m3b" to "H", "m3c" to "H",
                "br" to "Br", "o" to "O", "w1" to "H", "w2" to "H",
            )
        val c = Vec3.ZERO
        fun group(directions: List<Vec3>, length: Float): Map<String, Vec3> =
            methyls.flatMapIndexed { i, id ->
                val carbon = c + directions[i] * length
                listOf(id to carbon) + methyl(listOf("${id}a", "${id}b", "${id}c"), carbon, c).toList()
            }.toMap()
        fun water(o: Vec3, lean: Float) = mapOf("o" to o, "w1" to o + Vec3(-lean, 0.86f, 0f), "w2" to o + Vec3(-lean, -0.86f, 0f))
        val skeleton = methyls.flatMap { m -> listOf(bond("c", m), bond(m, "${m}a"), bond(m, "${m}b"), bond(m, "${m}c")) }
        val wet = listOf(bond("o", "w1"), bond("o", "w2"))
        val start = group(tripod(X * -1f), 1.54f) + water(Vec3(-3.6f, 0f, 0f), 0.43f) + mapOf("c" to c, "br" to Vec3(1.94f, 0f, 0f))
        val cation = group(flat(X), 1.50f) + water(Vec3(-3.6f, 0f, 0f), 0.43f) + mapOf("c" to c, "br" to Vec3(2.4f, -2.6f, 0f))
        val oxonium = group(tripod(X), 1.54f) + water(Vec3(-1.5f, 0f, 0f), 0.43f) + mapOf("c" to c, "br" to Vec3(2.4f, -2.6f, 0f))
        val done = group(tripod(X), 1.54f) + mapOf("c" to c, "o" to Vec3(-1.43f, 0f, 0f), "w1" to Vec3(-1.73f, 0.91f, 0f), "w2" to Vec3(-2.25f, -1.66f, 0f), "br" to Vec3(-3.2f, -2.7f, 0f))
        return reaction(
            "mech_sn1",
            listOf(Term(1, "C4H9Br", "(CH3)3CBr"), Term(1, "H2O")), listOf(Term(1, "C4H10O", "(CH3)3COH"), Term(1, "HBr")),
            null, null, listOf(ReactionType.SUBSTITUTION),
            listOf(
                step("叔丁基溴和水", "tert-Butyl bromide and water",
                    "中心碳上连着 3 个甲基和 1 个溴。背面被 3 个甲基挡得严严实实，水分子挤不进去，SN2 那条路走不通。",
                    "The central carbon carries three methyl groups and one bromine. The back is walled off by the methyl groups, so a water molecule cannot squeeze in: the SN2 route is closed.",
                    cast.frame(start, skeleton + wet + bond("c", "br"))),
                step("C—Br 键自己先断", "The C–Br bond breaks on its own",
                    "不等水来，C—Br 键先慢慢断开（红色虚线），成键的那对电子都归溴。这一步最慢，决定了整个反应有多快。",
                    "Without waiting for water, the C–Br bond slowly breaks (red dashes), both of its electrons going to bromine. This is the slowest step, and it sets the speed of the whole reaction.",
                    cast.frame(start, skeleton + wet + bond("c", "br", mark = BondMark.BREAK))),
                step("碳正离子：平面三角形", "A carbocation: flat and three-cornered",
                    "溴带着电子离开，成为 Br⁻；中心碳只剩 3 个键，带一个正电荷，3 个甲基摊成一个平面。3 个甲基都把电子往中心推，所以这种叔碳正离子比较稳定，能存在一小会儿。",
                    "Bromine leaves with the electrons as Br⁻. The central carbon has only three bonds left and a positive charge, and the three methyl groups spread out flat. All three push electrons towards the centre, which is why a tertiary carbocation is stable enough to exist for a moment.",
                    cast.frame(cation, skeleton + wet, charges = mapOf("c" to 1, "br" to -1))),
                step("水从任意一面接上来", "Water bonds from either face",
                    "平面的碳正离子两面都空着，水分子的氧用孤电子对接上去（金色）。从哪一面接的机会一样大。现在氧连着 3 个原子，带正电。",
                    "Both faces of the flat carbocation are open, and the oxygen of a water molecule bonds through a lone pair (gold). Either face is equally likely. The oxygen now holds three atoms and is positively charged.",
                    cast.frame(oxonium, skeleton + wet + bond("c", "o", mark = BondMark.NEW), charges = mapOf("o" to 1, "br" to -1))),
                step("丢掉一个 H⁺，得到叔丁醇", "A proton is lost: tert-butanol",
                    "氧上多出来的一个 H⁺ 被周围的水分子带走，剩下的就是醇。为了数清原子，这里把 H⁺ 和 Br⁻ 画在一起，写成 HBr。",
                    "The extra H⁺ on oxygen is carried off by the surrounding water, leaving the alcohol. To keep count of the atoms, the H⁺ is drawn here with the Br⁻ as HBr.",
                    cast.frame(done, skeleton + bond("o", "w1") + bond("c", "o", mark = BondMark.NEW) + bond("w2", "br", mark = BondMark.NEW))),
            ),
            L10n(
                "SN1（单分子亲核取代）：分两步，先断键生成碳正离子，再和亲核试剂结合。速率 = k[卤代烃]，和亲核试剂的浓度无关，因为它不参加最慢的那一步。碳正离子是平面的，手性碳会得到两种构型的混合物。叔卤代烃的碳正离子稳定，最容易走这条路。",
                "SN1 (unimolecular nucleophilic substitution): two stages, first the bond breaks to give a carbocation, then the nucleophile adds. Rate = k[haloalkane], independent of the nucleophile, which takes no part in the slow step. The carbocation is flat, so a chiral carbon gives a mixture of both configurations. Tertiary haloalkanes, whose carbocations are stable, react this way most easily.",
            ),
            L10n(
                "叔丁基溴在水里几分钟就水解完，溶液变成酸性（生成了氢溴酸）；滴加硝酸银溶液立刻出现淡黄色沉淀。伯卤代烃在同样条件下要慢得多。",
                "tert-Butyl bromide hydrolyses in water within minutes and the solution turns acidic (hydrobromic acid has formed); silver nitrate gives a pale-yellow precipitate at once. A primary haloalkane is far slower under the same conditions.",
            ),
            both(pep("第三章第一节「卤代烃」", "Ch. 3 §1 (Haloalkanes)"), clayden(15, "饱和碳上的亲核取代", "Nucleophilic substitution at saturated carbon")),
            conditionSteps = emptySet(),
        )
    }

    // ---- E2: CH3CH2Br + OH⁻ → CH2=CH2 + H2O + Br⁻ -----------------------------------------------

    private fun e2(): Reaction {
        val cast = Cast("ca" to "C", "cb" to "C", "ha1" to "H", "ha2" to "H", "hb1" to "H", "hb2" to "H", "hb3" to "H", "br" to "Br", "o" to "O", "ho" to "H", tilt = VIEW_TILT)
        // C–C along x. Br points up from the right-hand carbon, the H that will go points down from the left-hand one.
        val ca = Vec3(0.77f, 0f, 0f)
        val cb = Vec3(-0.77f, 0f, 0f)
        val right = tripod(X)
        val left = tripod(X * -1f, 180f)
        val hb1 = cb + left[0] * C_H
        val away = left[0]
        val bromoethane =
            mapOf(
                "ca" to ca, "cb" to cb, "br" to ca + right[0] * 1.94f, "ha1" to ca + right[1] * C_H, "ha2" to ca + right[2] * C_H,
                "hb1" to hb1, "hb2" to cb + left[1] * C_H, "hb3" to cb + left[2] * C_H,
            )
        fun hydroxide(o: Vec3) = mapOf("o" to o, "ho" to o + Vec3(-0.91f, 0.29f, 0f))
        val start = bromoethane + hydroxide(hb1 + away * 2.7f)
        val near = bromoethane + hydroxide(hb1 + away * 1.7f)
        val water = Vec3(-2.0f, -2.7f, 0f)
        val done =
            mapOf(
                "ca" to Vec3(0.67f, 0f, 0f), "cb" to Vec3(-0.67f, 0f, 0f),
                "ha1" to Vec3(1.215f, 0f, 0.944f), "ha2" to Vec3(1.215f, 0f, -0.944f), "hb2" to Vec3(-1.215f, 0f, 0.944f), "hb3" to Vec3(-1.215f, 0f, -0.944f),
                "o" to water, "hb1" to water + Vec3(0.70f, 0.65f, 0f), "ho" to water + Vec3(-0.81f, 0.52f, 0f), "br" to Vec3(2.3f, 3.0f, 0f),
            )
        val base = listOf(bond("ca", "ha1"), bond("ca", "ha2"), bond("cb", "hb2"), bond("cb", "hb3"), bond("o", "ho"))
        val whole = base + bond("ca", "cb") + bond("cb", "hb1") + bond("ca", "br")
        val going = base + bond("ca", "cb") + bond("cb", "hb1", mark = BondMark.BREAK) + bond("ca", "br", mark = BondMark.BREAK) + bond("o", "hb1", mark = BondMark.FORMING)
        return reaction(
            "mech_e2",
            listOf(Term(1, "C2H5Br", "CH3CH2Br"), Term(1, "OH", "OH⁻")), listOf(Term(1, "C2H4", "CH2=CH2"), Term(1, "H2O"), Term(1, "Br", "Br⁻")),
            L10n("NaOH 的乙醇溶液，加热", "NaOH in ethanol, heat"), ConditionKind.HEAT, listOf(ReactionType.ELIMINATION),
            listOf(
                step("溴乙烷和氢氧根", "Bromoethane and hydroxide",
                    "在乙醇里，OH⁻ 更像一个碱：它不去进攻连溴的碳，而是去夺旁边那个碳（β-碳）上的氢。",
                    "In ethanol, OH⁻ acts more as a base: instead of attacking the carbon that holds bromine, it goes for a hydrogen on the carbon next to it (the β-carbon).",
                    cast.frame(start, whole, charges = mapOf("o" to -1))),
                step("夺氢、成双键、溴离开同时发生", "Taking H, making C=C and losing Br, all at once",
                    "被夺走的 H 和要离开的 Br 一上一下，正好在 C—C 键的两侧（反式共平面）。OH⁻ 拉走 H 的同时，C—H 键的那对电子转去形成第二个 C—C 键，把溴连同它的电子对从另一头挤出去。",
                    "The H that is taken and the Br that leaves sit on opposite sides of the C–C bond, one down and one up (anti-periplanar). As OH⁻ pulls the H away, the electrons of that C–H bond swing in to make a second C–C bond, pushing bromine and its electron pair out at the other end.",
                    cast.frame(near, going, partial = mapOf("o" to -1, "br" to -1))),
                step("乙烯、水和溴离子", "Ethylene, water and bromide",
                    "两个碳之间成了双键（金色），剩下的 4 个 H 和两个 C 落在同一个平面上。从分子里去掉了 H 和 Br，生成不饱和键，这就是消去反应。",
                    "The two carbons are now joined by a double bond (gold), and the four remaining H lie in one plane with them. H and Br have been removed from the molecule and an unsaturated bond made: an elimination.",
                    cast.frame(done, base + bond("ca", "cb", order = 2, mark = BondMark.NEW) + bond("o", "hb1", mark = BondMark.NEW), charges = mapOf("br" to -1))),
            ),
            L10n(
                "E2（双分子消去）：碱夺 β-氢、形成 C=C、卤素离开三件事一步完成，速率 = k[卤代烃][碱]。同一种卤代烃，在水里以取代为主，在醇里加热则以消去为主。",
                "E2 (bimolecular elimination): the base takes a β-hydrogen, C=C forms and the halide leaves, all in one step; rate = k[haloalkane][base]. The same haloalkane mostly substitutes in water but mostly eliminates when heated in alcohol.",
            ),
            L10n(
                "把生成的气体先通过水（除去乙醇蒸气），再通入酸性高锰酸钾溶液，溶液褪色，说明生成了乙烯。",
                "The gas produced is passed through water (to remove ethanol vapour) and then into acidified potassium permanganate, which is decolourised: ethylene has formed.",
            ),
            both(pep("第三章第一节「卤代烃」", "Ch. 3 §1 (Haloalkanes)"), clayden(17, "消去反应", "Elimination reactions")),
            conditionSteps = setOf(1),
        )
    }

    // ---- Markovnikov addition: CH3CH=CH2 + HBr → CH3CHBrCH3 --------------------------------------

    private fun markovnikov(): Reaction {
        val cast =
            Cast("c1" to "C", "c2" to "C", "c3" to "C", "h1a" to "H", "h1b" to "H", "h2" to "H", "h3a" to "H", "h3b" to "H", "h3c" to "H", "hx" to "H", "br" to "Br", tilt = VIEW_TILT)
        val methylIds = listOf("h3a", "h3b", "h3c")
        // Propene lies in the xz plane; HBr comes down from +y onto the CH2 end.
        val c2 = Vec3(0.14f, 0f, 0f)
        val flatC1 = Vec3(-1.2f, 0f, 0f)
        val flatC3 = c2 + Vec3(0.5f, 0f, 0.866f) * 1.50f
        val propene =
            mapOf(
                "c1" to flatC1, "c2" to c2, "c3" to flatC3,
                "h1a" to flatC1 + Vec3(-0.5f, 0f, 0.866f) * C_H, "h1b" to flatC1 + Vec3(-0.5f, 0f, -0.866f) * C_H,
                "h2" to c2 + Vec3(0.5f, 0f, -0.866f) * 1.09f,
            ) + methyl(methylIds, flatC3, c2)
        val start = propene + mapOf("hx" to Vec3(-1.2f, 2.3f, 0f), "br" to Vec3(-1.2f, 3.71f, 0f))
        val near = propene + mapOf("hx" to Vec3(-1.2f, 1.7f, 0f), "br" to Vec3(-1.2f, 3.11f, 0f))
        // The CH2 end has become CH3 (tetrahedral); the middle carbon is a flat cation.
        val c1 = Vec3(-1.36f, 0f, 0f)
        val newMethyl = tripod(X * -1f, 60f)
        val end = mapOf("c1" to c1, "hx" to c1 + newMethyl[0] * C_H, "h1a" to c1 + newMethyl[1] * C_H, "h1b" to c1 + newMethyl[2] * C_H)
        val cation =
            end + mapOf("c2" to c2, "c3" to flatC3, "h2" to c2 + Vec3(0.5f, 0f, -0.866f) * 1.09f, "br" to Vec3(0.8f, 3.4f, 0f)) + methyl(methylIds, flatC3, c2)
        val middle = tripod(X)
        val c3 = c2 + middle[1] * 1.54f
        val done = end + mapOf("c2" to c2, "br" to c2 + middle[0] * 1.94f, "c3" to c3, "h2" to c2 + middle[2] * C_H) + methyl(methylIds, c3, c2)
        val hydrogens = listOf(bond("c1", "h1a"), bond("c1", "h1b"), bond("c2", "h2"), bond("c2", "c3"), bond("c3", "h3a"), bond("c3", "h3b"), bond("c3", "h3c"))
        return reaction(
            "mech_markovnikov",
            listOf(Term(1, "C3H6", "CH3CH=CH2"), Term(1, "HBr")), listOf(Term(1, "C3H7Br", "CH3CHBrCH3")),
            null, null, listOf(ReactionType.ADDITION),
            listOf(
                step("丙烯和溴化氢", "Propene and hydrogen bromide",
                    "双键里有一对电子比较松，容易被缺电子的粒子拉走。H—Br 键的电子偏向溴，氢带一点正电，正是这样的粒子（亲电试剂）。",
                    "One pair of electrons in the double bond is loosely held and easily drawn towards an electron-poor particle. In H–Br the electrons lean towards bromine, leaving hydrogen slightly positive: exactly such a particle (an electrophile).",
                    cast.frame(start, hydrogens + bond("c1", "c2", order = 2) + bond("hx", "br"))),
                step("双键的电子去接氢", "The double bond reaches for hydrogen",
                    "双键的一对电子去和 H 成键（金色虚线），双键打开一个（红色虚线），H—Br 键同时断开。H 接在哪个碳上？接在已经有 2 个 H 的那个末端碳上。",
                    "A pair of electrons from the double bond bonds to H (gold dashes), one bond of the double bond opens (red dashes) and the H–Br bond breaks. Which carbon gets the H? The end carbon that already has two.",
                    cast.frame(near, hydrogens + bond("c1", "c2", order = 2, mark = BondMark.BREAK_ONE) + bond("hx", "br", mark = BondMark.BREAK) + bond("hx", "c1", mark = BondMark.FORMING))),
                step("碳正离子落在中间的碳上", "The positive charge is on the middle carbon",
                    "H 接到末端后，中间的碳少了一对电子，带正电。它两边各有一个甲基帮忙分担正电荷，比正电荷落在末端（只有一边有碳）稳定得多，所以反应几乎都走这条路。",
                    "With H on the end carbon, the middle carbon has lost a pair of electrons and is positive. A methyl group on each side helps to spread that charge, far better than if the charge were on the end carbon with a neighbour on one side only, so nearly all the reaction goes this way.",
                    cast.frame(cation, hydrogens + bond("c1", "c2") + bond("hx", "c1", mark = BondMark.NEW), charges = mapOf("c2" to 1, "br" to -1))),
                step("溴离子接上去：2-溴丙烷", "Bromide adds: 2-bromopropane",
                    "Br⁻ 用一对电子和带正电的碳成键。结果是氢加到含氢多的碳上，溴加到含氢少的碳上：马氏规则。",
                    "Br⁻ bonds to the positive carbon with a pair of its electrons. The outcome: hydrogen goes to the carbon with more hydrogens, bromine to the one with fewer. That is Markovnikov's rule.",
                    cast.frame(done, hydrogens + bond("c1", "c2") + bond("hx", "c1", mark = BondMark.NEW) + bond("c2", "br", mark = BondMark.NEW))),
            ),
            L10n(
                "亲电加成：烯烃的双键先和 H⁺ 结合生成碳正离子，再和负离子结合。碳正离子越稳定（叔 > 仲 > 伯），越容易生成，这就是马氏规则的原因。丙烯和 HBr 的主要产物是 2-溴丙烷，不是 1-溴丙烷。",
                "Electrophilic addition: the double bond of an alkene first takes H⁺ to give a carbocation, which then takes the anion. The more stable the carbocation (tertiary > secondary > primary), the more readily it forms: the reason behind Markovnikov's rule. Propene and HBr give mainly 2-bromopropane, not 1-bromopropane.",
            ),
            L10n(
                "没有明显的颜色变化；气体被吸收，生成无色液体 2-溴丙烷（沸点 59 ℃）。",
                "No obvious colour change; the gases are consumed and colourless liquid 2-bromopropane (b.p. 59 °C) forms.",
            ),
            both(pep("第二章第二节「烯烃 炔烃」", "Ch. 2 §2 (Alkenes and alkynes)"), clayden(19, "烯烃的亲电加成", "Electrophilic addition to alkenes")),
            conditionSteps = emptySet(),
        )
    }

    // ---- Electrophilic aromatic substitution: C6H6 + Br2 → C6H5Br + HBr --------------------------

    private fun bromobenzene(): Reaction {
        val cast =
            Cast(
                "r0" to "C", "r1" to "C", "r2" to "C", "r3" to "C", "r4" to "C", "r5" to "C",
                "q0" to "H", "q1" to "H", "q2" to "H", "q3" to "H", "q4" to "H", "q5" to "H", "b1" to "Br", "b2" to "Br",
            )
        // The ring is tilted back so that both its face and what comes down onto it can be seen.
        val n = Vec3(0f, 0.766f, 0.643f)
        val u = X
        val v = MoleculeBuilder.cross(n, u)
        fun spoke(k: Int) = u * cos(rad(60f * k)) + v * sin(rad(60f * k))
        val shiftDown = n * -1.3f
        val ring = (0 until 6).associate { k -> "r$k" to spoke(k) * 1.39f + shiftDown }
        val hydrogens = (0 until 6).associate { k -> "q$k" to spoke(k) * 2.48f + shiftDown }
        val r0 = ring.getValue("r0")
        val out = spoke(0)
        val benzene = ring + hydrogens
        val start = benzene + mapOf("b1" to r0 + n * 2.9f, "b2" to r0 + n * 5.18f)
        val near = benzene + mapOf("b1" to r0 + n * 2.3f, "b2" to r0 + n * 4.58f)
        val up = out * 0.578f + n * 0.816f
        val down = out * 0.578f - n * 0.816f
        val sigma = benzene + mapOf("b1" to r0 + up * 1.94f, "q0" to r0 + down * 1.10f, "b2" to r0 + out * 3.4f + n * 2.2f)
        val done = benzene + mapOf("b1" to r0 + out * 1.90f, "q0" to r0 + down * 2.5f, "b2" to r0 + down * 3.91f)
        val ch = (1 until 6).map { bond("r$it", "q$it") }
        fun kekule(first: Boolean) = (0 until 6).map { k -> bond("r$k", "r${(k + 1) % 6}", order = if ((k % 2 == 0) == first) 2 else 1) }
        val aromatic = kekule(true)
        // In the σ complex r0 is tetrahedral: r0–r1 and r5–r0 are single, r2=r3 and r4=r5 stay double, r1 carries the charge.
        val open = aromatic.mark("r0", "r1", BondMark.NONE, order = 1)
        return reaction(
            "mech_bromobenzene",
            listOf(Term(1, "C6H6"), Term(1, "Br2")), listOf(Term(1, "C6H5Br"), Term(1, "HBr")),
            L10n("FeBr₃ 催化", "FeBr₃ catalyst"), ConditionKind.CATALYST, listOf(ReactionType.SUBSTITUTION),
            listOf(
                step("苯和溴", "Benzene and bromine",
                    "苯环上下各有一层电子云，但 6 个碳共用这些电子，非常稳定：溴水和苯混在一起并不反应。要有 FeBr₃ 帮忙。",
                    "A benzene ring has a cloud of electrons above and below it, but the six carbons share them and the ring is very stable: bromine water and benzene do not react. FeBr₃ is needed.",
                    cast.frame(start, aromatic + ch + bond("r0", "q0") + bond("b1", "b2"))),
                step("FeBr₃ 把 Br—Br 拉偏", "FeBr₃ polarises Br–Br",
                    "FeBr₃ 缺电子，抓住远端的那个溴，Br—Br 键的电子被拉过去，靠近苯环的溴带上正电，成了很强的亲电试剂。苯环的一对电子去接它（金色虚线）。",
                    "Electron-poor FeBr₃ grips the far bromine and pulls the electrons of the Br–Br bond towards it, leaving the bromine near the ring positive: a strong electrophile. A pair of the ring's electrons reaches for it (gold dashes).",
                    cast.frame(near, aromatic.mark("r0", "r1", BondMark.BREAK_ONE) + ch + bond("r0", "q0") + bond("b1", "b2", mark = BondMark.BREAK) + bond("r0", "b1", mark = BondMark.FORMING), partial = mapOf("b1" to 1, "b2" to -1))),
                step("中间体：环上少了一对电子", "The intermediate: a ring one pair short",
                    "溴接到一个碳上，这个碳同时连着 H 和 Br，变成四面体，不再属于共轭的环。环上剩 4 个电子、带一个正电荷，正电荷其实分散在邻位和对位 3 个碳上（图里只标了一个）。另一个溴成了 Br⁻（和 FeBr₃ 结合成 FeBr₄⁻）。",
                    "Bromine has bonded to one carbon, which now holds both H and Br, is tetrahedral and no longer part of the conjugated ring. Four electrons and one positive charge remain in the ring; the charge is really spread over the two ortho and the para carbons (only one is marked). The other bromine has become Br⁻ (held by FeBr₃ as FeBr₄⁻).",
                    cast.frame(sigma, open + ch + bond("r0", "q0") + bond("r0", "b1", mark = BondMark.NEW), charges = mapOf("r1" to 1, "b2" to -1))),
                step("丢掉 H⁺，苯环恢复", "H⁺ is lost and the ring is restored",
                    "Br⁻ 把那个碳上的 H⁺ 带走，C—H 键的电子回到环里，6 个电子的稳定结构又回来了。所以苯和溴发生的是取代，不是加成：加成会永久破坏这个稳定的环。",
                    "Br⁻ takes the H⁺ from that carbon, the electrons of the C–H bond return to the ring and the stable six-electron system is back. That is why benzene substitutes with bromine instead of adding it: addition would destroy the stable ring for good.",
                    cast.frame(done, aromatic + ch + bond("r0", "b1", mark = BondMark.NEW) + bond("q0", "b2", mark = BondMark.NEW))),
            ),
            L10n(
                "芳香亲电取代：亲电试剂先加到苯环上，生成带正电的中间体，再丢掉 H⁺ 恢复苯环。硝化（—NO₂）、磺化（—SO₃H）和傅–克反应都是这个模式，只是亲电试剂不同。",
                "Electrophilic aromatic substitution: the electrophile first adds to the ring, giving a positively charged intermediate, and then H⁺ is lost to restore the ring. Nitration (–NO₂), sulfonation (–SO₃H) and the Friedel–Crafts reactions follow the same pattern with different electrophiles.",
            ),
            L10n(
                "苯和液溴在 FeBr₃ 催化下反应，放热，混合物微沸；导管口有白雾（HBr 遇水蒸气）。生成的溴苯是无色油状液体，密度比水大。",
                "Benzene and liquid bromine react with FeBr₃ as catalyst, giving out heat so that the mixture simmers; white fumes appear at the outlet (HBr meeting moist air). Bromobenzene is a colourless oily liquid denser than water.",
            ),
            both(pep("第二章第三节「芳香烃」", "Ch. 2 §3 (Aromatic hydrocarbons)"), clayden(21, "芳香亲电取代", "Electrophilic aromatic substitution")),
            conditionSteps = setOf(1, 2),
        )
    }

    // ---- Nucleophilic addition to C=O: CH3CHO + HCN → CH3CH(OH)CN --------------------------------

    private fun cyanohydrin(): Reaction {
        val cast = Cast("c1" to "C", "o" to "O", "hc" to "H", "c2" to "C", "m1" to "H", "m2" to "H", "m3" to "H", "cn" to "C", "n" to "N", "hn" to "H", tilt = VIEW_TILT)
        val methylIds = listOf("m1", "m2", "m3")
        // The C=O group lies in the xz plane with O to the right; cyanide comes down from +y.
        val c1 = Vec3.ZERO
        val flatC2 = Vec3(-0.5f, 0f, 0.866f) * 1.50f
        val aldehyde = mapOf("c1" to c1, "o" to Vec3(1.21f, 0f, 0f), "c2" to flatC2, "hc" to Vec3(-0.5f, 0f, -0.866f) * 1.10f) + methyl(methylIds, flatC2, c1)
        val lean = Vec3(-0.5f, 0.866f, 0f)
        val cnStart = Vec3(-0.4f, 3.0f, 0f)
        val start = aldehyde + mapOf("cn" to cnStart, "n" to cnStart + lean * 1.16f, "hn" to cnStart - lean * 1.07f)
        val cnNear = Vec3(-0.5f, 2.5f, 0f)
        val tilt = Vec3(-0.3f, 0.954f, 0f)
        val near = aldehyde + mapOf("cn" to cnNear, "n" to cnNear + tilt * 1.16f, "hn" to Vec3(2.9f, 1.6f, 0f))
        val around = tripod(X * -1f)
        // around[2] is on the +z side, where the methyl group already was.
        val c2 = around[2] * 1.54f
        val cn = around[0] * 1.47f
        val tetra = mapOf("c1" to c1, "cn" to cn, "n" to cn + around[0] * 1.16f, "c2" to c2, "hc" to around[1] * 1.10f) + methyl(methylIds, c2, c1)
        val alkoxide = tetra + mapOf("o" to Vec3(1.40f, 0f, 0f), "hn" to Vec3(2.9f, 1.4f, 0f))
        val done = tetra + mapOf("o" to Vec3(1.43f, 0f, 0f), "hn" to Vec3(1.73f, 0.91f, 0f))
        val base = listOf(bond("c1", "c2"), bond("c1", "hc"), bond("c2", "m1"), bond("c2", "m2"), bond("c2", "m3"), bond("cn", "n", order = 3))
        return reaction(
            "mech_cyanohydrin",
            listOf(Term(1, "C2H4O", "CH3CHO"), Term(1, "HCN")), listOf(Term(1, "C3H5NO", "CH3CH(OH)CN")),
            null, null, listOf(ReactionType.ADDITION),
            listOf(
                step("乙醛和氰化氢", "Acetaldehyde and hydrogen cyanide",
                    "C=O 双键的电子偏向氧，所以羰基的碳带一点正电，氧带一点负电。带负电或有孤电子对的粒子（亲核试剂）会来进攻这个碳。",
                    "The electrons of the C=O double bond lean towards oxygen, so the carbonyl carbon is slightly positive and the oxygen slightly negative. A particle with a negative charge or a lone pair (a nucleophile) will attack that carbon.",
                    cast.frame(start, base + bond("c1", "o", order = 2) + bond("hn", "cn"), partial = mapOf("c1" to 1, "o" to -1))),
                step("氰根从羰基平面的上方进攻", "Cyanide attacks from above the carbonyl plane",
                    "HCN 先电离出一点 CN⁻（加少量碱会快得多）。CN⁻ 用碳上的孤电子对从平面的上方或下方接近羰基碳（金色虚线），C=O 的一对电子同时退到氧上（红色虚线）。",
                    "HCN first gives a little CN⁻ (a trace of base makes this much faster). CN⁻ approaches the carbonyl carbon from above or below the plane with the lone pair on its carbon (gold dashes), while one pair of the C=O electrons moves back onto oxygen (red dashes).",
                    cast.frame(near, base + bond("c1", "o", order = 2, mark = BondMark.BREAK_ONE) + bond("cn", "c1", mark = BondMark.FORMING), charges = mapOf("cn" to -1, "hn" to 1))),
                step("中间体：氧带负电", "The intermediate: a negative oxygen",
                    "新的 C—C 键形成，羰基碳从平面三角形变成四面体，氧只剩一个键、带一个负电荷。",
                    "The new C–C bond is made, the carbonyl carbon goes from flat to tetrahedral, and the oxygen is left with one bond and a negative charge.",
                    cast.frame(alkoxide, base + bond("c1", "o") + bond("cn", "c1", mark = BondMark.NEW), charges = mapOf("o" to -1, "hn" to 1))),
                step("氧接上 H⁺：2-羟基丙腈", "Oxygen takes H⁺: 2-hydroxypropanenitrile",
                    "带负电的氧接上一个 H⁺，成为羟基。分子多了一个碳。CN⁻ 从上面和从下面进攻的机会一样大，所以得到的是两种互为镜像的分子各一半。",
                    "The negative oxygen takes an H⁺ and becomes a hydroxyl group. The molecule has gained one carbon. Attack from above and from below are equally likely, so the product is an equal mixture of two mirror-image molecules.",
                    cast.frame(done, base + bond("c1", "o") + bond("cn", "c1", mark = BondMark.NEW) + bond("o", "hn", mark = BondMark.NEW))),
            ),
            L10n(
                "亲核加成：醛和酮的羰基碳带部分正电，亲核试剂加到碳上，H 加到氧上。这是让碳链增长一个碳的常用办法；产物里的 —CN 水解成 —COOH，2-羟基丙腈就变成乳酸。",
                "Nucleophilic addition: the carbonyl carbon of an aldehyde or ketone is partly positive; the nucleophile adds to carbon and H to oxygen. It is a standard way to lengthen a carbon chain by one; hydrolysing the –CN of the product to –COOH turns 2-hydroxypropanenitrile into lactic acid.",
            ),
            L10n(
                "没有明显的现象。氰化氢剧毒，这个反应只在专业实验室的通风橱里做。",
                "Nothing obvious to see. Hydrogen cyanide is extremely toxic: this reaction is done only in the fume cupboard of a professional laboratory.",
            ),
            both(pep("第三章第三节「醛 酮」", "Ch. 3 §3 (Aldehydes and ketones)"), clayden(6, "羰基的亲核加成", "Nucleophilic addition to the carbonyl group")),
            conditionSteps = emptySet(),
        )
    }

    val ALL: List<Reaction> by lazy { listOf(sn2(), sn1(), e2(), markovnikov(), bromobenzene(), cyanohydrin()) }
}
