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

    /**
     * McMurry's Organic Chemistry as published by OpenStax (2023), free to read online. v1.88.0: the mechanisms the
     * school textbook does not have cite the section of this book whose text was read, and say only what it says.
     */
    private fun openstax(section: String, title: String) =
        L10n("McMurry《Organic Chemistry》（OpenStax，2023）第 $section 节「$title」", "McMurry, Organic Chemistry (OpenStax, 2023), §$section ($title)")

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
    private class Cast(
        vararg atoms: Pair<String, String>, private val tilt: Float = 0f,
        /** Mirrors the picture front to back (v1.35.0): what was laid out pointing away from the viewer comes towards them. */
        private val flip: Boolean = false,
        /** Printed on a ball instead of its symbol (v1.111.0): "Ph" on the one ball that stands for a whole phenyl group. */
        private val names: Map<String, String> = emptyMap(),
    ) {
        val symbols = linkedMapOf(*atoms)

        /** Turns the picture about the x axis: a molecule lying flat in the xz plane is then seen from above, not edge-on. */
        private fun tilted(p: Vec3): Vec3 {
            val t = tilt * PI.toFloat() / 180f
            val z = if (flip) -p.z else p.z
            return Vec3(p.x, p.y * cos(t) - z * sin(t), p.y * sin(t) + z * cos(t))
        }

        fun frame(
            positions: Map<String, Vec3>, bonds: List<FrameBond>, charges: Map<String, Int> = emptyMap(), partial: Map<String, Int> = emptyMap(),
            /** Atoms with an unpaired electron (v1.30.0): printed with a dot, e.g. "Cl·". */
            radicals: Set<String> = emptySet(),
        ): ReactionFrame {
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
                        val label = if (charge > 0) "$symbol⁺" else if (charge < 0) "$symbol⁻" else if (id in radicals) "$symbol·" else names[id]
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
        uses: Boolean = false,
    ) = Reaction(
        id = id, reactants = reactants, products = products, condition = condition,
        visuals = if (condition != null && visual != null) listOf(ConditionVisual(visual, condition)) else emptyList(),
        types = types,
        // No school stage: the mechanisms are university material and are listed at that level only.
        stages = emptySet(),
        redox = emptyList(), loseLabel = NONE, gainLabel = NONE, steps = steps,
        property = property, phenomenon = phenomenon, source = source, kind = ReactionKind.BONDS, conditionSteps = conditionSteps,
        phenomenonIsUse = uses,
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

    // ---- E1: (CH3)3CBr + H2O → (CH3)2C=CH2 + H3O⁺ + Br⁻ (v1.86.0) ---------------------------------

    private fun e1(): Reaction {
        val methyls = listOf("m1", "m2", "m3")
        val cast =
            Cast(
                "c" to "C", "m1" to "C", "m2" to "C", "m3" to "C",
                "m1a" to "H", "m1b" to "H", "m1c" to "H", "m2a" to "H", "m2b" to "H", "m2c" to "H", "m3a" to "H", "m3b" to "H", "m3c" to "H",
                "br" to "Br", "o" to "O", "w1" to "H", "w2" to "H",
                // Turned a little, so that the two methyl groups that stay are not one behind the other.
                tilt = 25f,
            )
        val c = Vec3.ZERO
        // The first methyl is turned so that one of its H (m1a) points to −x, where the water is. In the carbocation that
        // C–H bond is then parallel to the empty p orbital (along x), and that is the hydrogen that can be lost.
        fun group(directions: List<Vec3>, length: Float): Map<String, Vec3> =
            methyls.flatMapIndexed { i, id ->
                val carbon = c + directions[i] * length
                listOf(id to carbon) + methyl(listOf("${id}a", "${id}b", "${id}c"), carbon, c, phase = if (i == 0) 180f else 60f).toList()
            }.toMap()
        fun water(o: Vec3) = mapOf("o" to o, "w1" to o + Vec3(-0.196f, 0.981f, 0f) * O_H, "w2" to o + Vec3(-0.894f, -0.447f, 0f) * O_H)
        val skeleton = methyls.flatMap { m -> listOf(bond("c", m), bond(m, "${m}a"), bond(m, "${m}b"), bond(m, "${m}c")) }
        val wet = listOf(bond("o", "w1"), bond("o", "w2"))
        val far = Vec3(-3.6f, 2.2f, 0f)
        val gone = Vec3(2.4f, -2.6f, 0f)
        val start = group(tripod(X * -1f), 1.54f) + water(far) + mapOf("c" to c, "br" to Vec3(1.94f, 0f, 0f))
        val cation = group(flat(X), 1.50f) + water(far) + mapOf("c" to c, "br" to gone)
        // The C–H bond that points at the water, in the carbocation.
        val m1 = cation.getValue("m1")
        val out = MoleculeBuilder.norm(cation.getValue("m1a") - m1)
        val taking = cation + water(m1 + out * 2.65f) + mapOf("m1a" to m1 + out * 1.30f)
        // 2-Methylpropene: the two carbons of C=C, the two methyl carbons and the two H left on the end carbon in one plane.
        val end = Vec3(0f, 1.34f, 0f)
        val hydronium = Vec3(-3.0f, 2.6f, 0f)
        val done =
            cation + water(hydronium) +
                mapOf(
                    "m1" to end, "m1b" to end + Vec3(0f, 0.5f, 0.866f) * C_H, "m1c" to end + Vec3(0f, 0.5f, -0.866f) * C_H,
                    "m1a" to hydronium + Vec3(0.9428f, -0.3333f, 0f) * 0.98f,
                )
        val ions = mapOf("c" to 1, "br" to -1)
        return reaction(
            "mech_e1",
            listOf(Term(1, "C4H9Br", "(CH3)3CBr"), Term(1, "H2O")), listOf(Term(1, "C4H8", "(CH3)2C=CH2"), Term(1, "H3O", "H₃O⁺"), Term(1, "Br", "Br⁻")),
            L10n("乙醇和水的混合溶剂，加热", "aqueous ethanol, heat"), ConditionKind.HEAT, listOf(ReactionType.ELIMINATION),
            listOf(
                step("叔丁基溴和水", "tert-Butyl bromide and water",
                    "和 SN1 的开头一模一样：中心碳连着 3 个甲基和 1 个溴，周围是溶剂分子，没有加碱。",
                    "The same start as SN1: the central carbon carries three methyl groups and one bromine, with solvent molecules around and no base added.",
                    cast.frame(start, skeleton + wet + bond("c", "br"))),
                step("C—Br 键自己先断", "The C–Br bond breaks on its own",
                    "C—Br 键慢慢断开（红色虚线），成键的那对电子都归溴。这是最慢的一步，只有卤代烃一种粒子参加，所以叫「单分子」消去。",
                    "The C–Br bond slowly breaks (red dashes), both of its electrons going to bromine. This is the slowest step and only the haloalkane takes part in it, hence unimolecular elimination.",
                    cast.frame(start, skeleton + wet + bond("c", "br", mark = BondMark.BREAK))),
                step("碳正离子：和 SN1 是同一个", "The carbocation: the same one as in SN1",
                    "溴带着电子离开，中心碳带正电，3 个甲基摊成一个平面。到这里为止和 SN1 完全相同，接下来才分两条路。",
                    "Bromine has left with the electrons, the central carbon is positive and the three methyl groups lie in one plane. Up to here everything is as in SN1; only now do the two routes part.",
                    cast.frame(cation, skeleton + wet, charges = ions)),
                step("水夺走旁边碳上的一个 H⁺", "Water takes an H⁺ from the next carbon",
                    "水没有去接带正电的碳，而是用孤电子对去拉相邻碳上的一个氢（金色虚线）。和 E2 不同，这里卤素和氢是分两步离开的，所以对它们原来的相对位置没有要求。",
                    "Instead of bonding to the positive carbon, water uses a lone pair to pull at a hydrogen on the carbon next to it (gold dashes). Unlike E2, the halide and the hydrogen leave in separate steps here, so there is no requirement on how the two were placed.",
                    cast.frame(taking, skeleton.mark("m1", "m1a", BondMark.BREAK) + wet + bond("o", "m1a", mark = BondMark.FORMING), charges = ions)),
                step("2-甲基丙烯、H₃O⁺ 和溴离子", "2-Methylpropene, H₃O⁺ and bromide",
                    "原来 C—H 键的那对电子变成了第二个 C—C 键（金色双键），正电荷消失；氢以 H⁺ 的形式到了水分子上。双键两端的碳和它们连着的 4 个原子在同一个平面上。",
                    "The pair of electrons that was the C–H bond is now the second C–C bond (the gold double bond), and the positive charge is gone; the hydrogen has moved to the water molecule as H⁺. The two carbons of the double bond and the four atoms on them lie in one plane.",
                    cast.frame(done, skeleton.without("m1", "m1a").mark("c", "m1", BondMark.NEW, order = 2) + wet + bond("o", "m1a", mark = BondMark.NEW), charges = mapOf("o" to 1, "br" to -1))),
            ),
            L10n(
                "E1（单分子消去）：和 SN1 共用第一步，卤代烃自己先解离成碳正离子，这一步最慢；然后相邻碳上丢掉一个 H⁺，形成 C=C。反应是一级的，速率只看最慢的那一步。卤代烃在质子性溶剂里遇到没有碱性的亲核试剂时，E1 和 SN1 通常一起发生，得到取代产物和烯烃的混合物。叔卤代烃在纯乙醇或水这样的中性条件下是 SN1 和 E1 一起走；加了碱，就改走 E2。",
                "E1 (unimolecular elimination) shares its first step with SN1: the haloalkane dissociates on its own to a carbocation, and this step is the slowest; then an H⁺ is lost from the next carbon and C=C forms. The reaction is first order: the rate is that of the slowest step. E1 and SN1 normally occur together whenever a haloalkane meets a non-basic nucleophile in a protic solvent, and give a mixture of the substitution product and the alkene. A tertiary haloalkane takes both routes under neutral conditions such as pure ethanol or water; with a base added it goes by E2 instead.",
            ),
            L10n(
                "教材给的例子用的是氯代物：2-氯-2-甲基丙烷在 80% 的乙醇水溶液里加热到 65 ℃，得到 64 : 36 的 2-甲基-2-丙醇（SN1 的产物）和 2-甲基丙烯（E1 的产物）。这里画的是溴代物，和 SN1 那一条用的是同一种分子。",
                "The textbook's example uses the chloride: 2-chloro-2-methylpropane warmed to 65 °C in 80% aqueous ethanol gives a 64 : 36 mixture of 2-methyl-2-propanol (from SN1) and 2-methylpropene (from E1). The bromide is drawn here, the same molecule as in the SN1 mechanism.",
            ),
            both(openstax("11.10", "The E1 and E1cB Reactions"), openstax("11.12", "A Summary of Reactivity: SN1, SN2, E1, E1cB, and E2")),
            conditionSteps = setOf(1, 2, 3),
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

    // ---- Imine formation: CH3CHO + CH3NH2 + H⁺ → CH3CH=NCH3 + H3O⁺ (v1.87.0) -----------------------

    private fun imine(): Reaction {
        val cast =
            Cast(
                "c1" to "C", "o" to "O", "hc" to "H", "c2" to "C", "m1" to "H", "m2" to "H", "m3" to "H",
                "n" to "N", "hn1" to "H", "hn2" to "H", "cm" to "C", "k1" to "H", "k2" to "H", "k3" to "H", "hx" to "H",
                tilt = VIEW_TILT,
            )
        val methylIds = listOf("m1", "m2", "m3")
        val aminoIds = listOf("k1", "k2", "k3")
        // Laid out like the cyanohydrin: C=O in the xz plane, O to the right, the amine coming down from +y. The imine
        // ends in the yz plane (at right angles to the C–O bond that is lost), which would be edge-on from the front, so
        // every frame is turned about the vertical axis.
        val turn = rad(-40f)
        fun turned(positions: Map<String, Vec3>) = positions.mapValues { (_, p) -> Vec3(p.x * cos(turn) + p.z * sin(turn), p.y, -p.x * sin(turn) + p.z * cos(turn)) }
        val c1 = Vec3.ZERO
        val up = Vec3(0f, 1f, 0f)
        val flatC2 = Vec3(-0.5f, 0f, 0.866f) * 1.50f
        val aldehyde = mapOf("c1" to c1, "o" to Vec3(1.21f, 0f, 0f), "c2" to flatC2, "hc" to Vec3(-0.5f, 0f, -0.866f) * 1.10f) + methyl(methylIds, flatC2, c1)
        // Nitrogen's lone pair points down at the carbonyl carbon; of its three bonds, the H that will move to oxygen is on oxygen's side.
        fun amine(n: Vec3): Map<String, Vec3> {
            val (first, second, third) = tripod(up)
            val cm = n + second * 1.47f
            return mapOf("n" to n, "hn1" to n + first * 1.01f, "cm" to cm, "hn2" to n + third * 1.01f) + methyl(aminoIds, cm, n)
        }
        val proton = Vec3(3.2f, -1.3f, 0f)
        val start = aldehyde + amine(Vec3(-0.3f, 3.2f, 0f)) + mapOf("hx" to proton)
        val near = aldehyde + amine(Vec3(-0.4f, 2.3f, 0f)) + mapOf("hx" to proton)
        // Tetrahedral carbon: O stays on +x, N is on top, the methyl group stays on the +z side.
        val around = tripod(X * -1f)
        val c2 = around[2] * 1.54f
        val n = around[0] * 1.47f
        val onN = tripod(around[0])
        val cm = n + onN[1] * 1.47f
        val skeleton = mapOf("c1" to c1, "c2" to c2, "hc" to around[1] * 1.10f, "n" to n, "cm" to cm, "hn2" to n + onN[2] * 1.01f) + methyl(methylIds, c2, c1) + methyl(aminoIds, cm, n)
        val carbinolamine = skeleton + mapOf("o" to Vec3(1.43f, 0f, 0f), "hn1" to Vec3(1.73f, 0.91f, 0f), "hx" to proton)
        val leaving = Vec3(1.60f, 0f, 0f)
        val oxonium = skeleton + mapOf("o" to leaving, "hn1" to leaving + Vec3(0.31f, 0.95f, 0f) * 0.98f, "hx" to leaving + Vec3(0.45f, -0.89f, 0f) * 0.98f)
        // C=N: both atoms and everything on them in the yz plane; the two methyl groups on opposite sides of the double bond (E).
        val n2 = up * 1.28f
        val flat2 = Vec3(0f, -0.5f, 0.866f) * 1.50f
        val cm2 = n2 + Vec3(0f, 0.5f, -0.866f) * 1.47f
        val flatImine =
            mapOf("c1" to c1, "n" to n2, "c2" to flat2, "hc" to Vec3(0f, -0.5f, -0.866f) * 1.10f, "cm" to cm2) + methyl(methylIds, flat2, c1) + methyl(aminoIds, cm2, n2)
        val water = Vec3(2.8f, 0.6f, 0f)
        val first = Vec3(0.39f, 0.92f, 0f)
        val second = Vec3(0.39f, -0.46f, 0.80f)
        val onNitrogen = n2 + Vec3(0f, 0.5f, 0.866f) * 1.02f
        val iminium = flatImine + mapOf("hn2" to onNitrogen, "o" to water, "hn1" to water + first * 0.96f, "hx" to water + second * 0.96f)
        val hydronium = Vec3(3.0f, 2.0f, 1.0f)
        val done = flatImine + mapOf("o" to hydronium, "hn2" to hydronium + MoleculeBuilder.norm(onNitrogen - hydronium) * 0.98f, "hn1" to hydronium + first * 0.98f, "hx" to hydronium + second * 0.98f)
        val carbonyl = listOf(bond("c1", "c2"), bond("c1", "hc"), bond("c2", "m1"), bond("c2", "m2"), bond("c2", "m3"))
        val amino = listOf(bond("n", "cm"), bond("cm", "k1"), bond("cm", "k2"), bond("cm", "k3"))
        val acid = mapOf("hx" to 1)
        return reaction(
            "mech_imine",
            listOf(Term(1, "C2H4O", "CH3CHO"), Term(1, "CH5N", "CH3NH2"), Term(1, "H", "H⁺")), listOf(Term(1, "C3H7N", "CH3CH=NCH3"), Term(1, "H3O", "H₃O⁺")),
            L10n("弱酸催化", "weak acid catalyst"), ConditionKind.CATALYST, listOf(ReactionType.CONDENSATION),
            listOf(
                step("乙醛、甲胺和一点酸", "Acetaldehyde, methylamine and a little acid",
                    "羰基的碳带一点正电。胺的氮上有一对孤电子对，是亲核试剂。旁边的 H⁺ 来自少量的酸，它只是催化剂，最后会原样还回去。",
                    "The carbonyl carbon is slightly positive. The nitrogen of the amine has a lone pair and is a nucleophile. The H⁺ beside them comes from a little acid: it is only a catalyst and is given back at the end.",
                    cast.frame(turned(start), carbonyl + amino + bond("n", "hn1") + bond("n", "hn2") + bond("c1", "o", order = 2), charges = acid, partial = mapOf("c1" to 1, "o" to -1))),
                step("氮进攻羰基碳", "Nitrogen attacks the carbonyl carbon",
                    "氮用孤电子对从羰基平面的上方接近碳（金色虚线），C=O 的一对电子同时退到氧上（红色虚线）。和氰根加到乙醛上是同一种开头。",
                    "Nitrogen approaches the carbon from above the carbonyl plane with its lone pair (gold dashes), while one pair of the C=O electrons moves back onto oxygen (red dashes). It starts just as cyanide adding to acetaldehyde does.",
                    cast.frame(turned(near), carbonyl + amino + bond("n", "hn1") + bond("n", "hn2") + bond("c1", "o", order = 2, mark = BondMark.BREAK_ONE) + bond("n", "c1", mark = BondMark.FORMING), charges = acid)),
                step("加成产物：同一个碳上连着羟基和氨基", "The addition product: a hydroxyl and an amino group on one carbon",
                    "C—N 键形成后，氮上的一个 H⁺ 转到氧上，得到一个中性的氨基醇（英文叫 carbinolamine），碳是四面体的。",
                    "Once the C–N bond is made, an H⁺ moves from nitrogen to oxygen and gives a neutral amino alcohol, a carbinolamine, whose carbon is tetrahedral.",
                    cast.frame(turned(carbinolamine), carbonyl + amino + bond("n", "hn2") + bond("c1", "o") + bond("n", "c1", mark = BondMark.NEW) + bond("o", "hn1", mark = BondMark.NEW), charges = acid)),
                step("酸让 —OH 变成容易离开的水", "Acid turns –OH into water, which leaves easily",
                    "氨基醇的氧接上酸给的 H⁺ 之后，羟基就变成了一个更容易离开的基团：要走的是一个水分子，C—O 键开始断开（红色虚线）。这就是需要酸的原因。",
                    "The oxygen of the carbinolamine takes the H⁺ from the acid, which turns –OH into a better leaving group: what goes is a water molecule, and the C–O bond starts to break (red dashes). This is why acid is needed.",
                    cast.frame(turned(oxonium), carbonyl + amino + bond("n", "hn2") + bond("c1", "o", mark = BondMark.BREAK) + bond("n", "c1") + bond("o", "hn1") + bond("o", "hx", mark = BondMark.NEW), charges = mapOf("o" to 1))),
                step("水离开：亚胺正离子", "Water leaves: an iminium ion",
                    "水离开，碳和氮之间成了双键（金色）。现在氮连着 4 个键，带正电，这叫亚胺正离子；碳、氮和它们连着的原子摊成一个平面。",
                    "Water leaves and the carbon and the nitrogen are joined by a double bond (gold). Nitrogen now has four bonds and a positive charge: an iminium ion. The carbon, the nitrogen and the atoms on them lie in one plane.",
                    cast.frame(turned(iminium), carbonyl + amino + bond("n", "hn2") + bond("n", "c1", order = 2, mark = BondMark.NEW) + bond("o", "hn1") + bond("o", "hx"), charges = mapOf("n" to 1))),
                step("丢掉 H⁺：亚胺", "H⁺ is lost: the imine",
                    "氮上丢掉一个 H⁺，得到亚胺（含 C=N 双键），酸催化剂也还了回来；这里把这个 H⁺ 画在水分子上，写成 H₃O⁺。总的结果：C=O 换成了 C=N，脱去一分子水。",
                    "Nitrogen loses an H⁺, which gives the imine with its C=N double bond and regenerates the acid catalyst; the H⁺ is drawn here on the water molecule, as H₃O⁺. Overall, C=O has been exchanged for C=N and one molecule of water has been lost.",
                    cast.frame(turned(done), carbonyl + amino + bond("n", "c1", order = 2, mark = BondMark.NEW) + bond("o", "hn1") + bond("o", "hx") + bond("o", "hn2", mark = BondMark.NEW), charges = mapOf("o" to 1))),
            ),
            L10n(
                "醛、酮和伯胺生成亚胺：先亲核加成，再失去一分子水。整个过程可逆，要酸催化，在 pH 4～5 的弱酸性条件下最快。酸不够（pH 高），氨基醇的 —OH 得不到 H⁺，变不成容易离开的基团，反应就慢；酸太多（pH 低），有碱性的胺全被质子化，第一步的亲核加成就没法发生。",
                "An aldehyde or ketone and a primary amine give an imine: nucleophilic addition first, then loss of a molecule of water. The process is reversible and acid-catalysed, and is fastest at a weakly acidic pH of about 4 to 5. With too little acid (high pH) the –OH of the carbinolamine is not protonated into a better leaving group and the reaction is slow; with too much (low pH) the basic amine is completely protonated and the first step, the nucleophilic addition, cannot happen.",
            ),
            L10n(
                "教材给的数据：丙酮和羟胺 NH₂OH 的反应在 pH 4.5 时最快。亚胺在生物体内的反应途径里很常见，在那里常被叫作席夫碱；教材举的例子是丙氨酸，它在代谢时先和磷酸吡哆醛生成一个席夫碱。",
                "The textbook's figure: the reaction of acetone with hydroxylamine, NH₂OH, is fastest at pH 4.5. Imines are common as intermediates in biological pathways, where they are often called Schiff bases; the textbook's example is alanine, which is metabolised by first forming a Schiff base with pyridoxal phosphate.",
            ),
            openstax("19.8", "Nucleophilic Addition of Amines: Imine and Enamine Formation"),
            conditionSteps = setOf(1, 2, 3, 4),
        )
    }

    // ---- Grignard addition: CH3CHO + CH3MgBr, then H2O → (CH3)2CHOH + HOMgBr (v1.89.0) -----------------

    private fun grignard(): Reaction {
        val cast =
            Cast(
                "c1" to "C", "o" to "O", "hc" to "H", "c2" to "C", "m1" to "H", "m2" to "H", "m3" to "H",
                "cm" to "C", "k1" to "H", "k2" to "H", "k3" to "H", "mg" to "Mg", "br" to "Br", "ow" to "O", "hw1" to "H", "hw2" to "H",
                tilt = VIEW_TILT,
            )
        val methylIds = listOf("m1", "m2", "m3")
        val anionIds = listOf("k1", "k2", "k3")
        // Laid out like the cyanohydrin: C=O in the xz plane, O to the right, the carbanion coming down from +y. The reagent
        // is drawn the way the textbook's figure draws it, as a carbanion and MgX with a positive charge. Magnesium sits in the carbonyl plane on the
        // side of the aldehyde H; the water waits below, bonded to nothing, and comes in only after the addition.
        val shift = Vec3(-1.4f, 0f, 0.9f)
        fun placed(positions: Map<String, Vec3>) = positions.mapValues { (_, p) -> p + shift }
        val c1 = Vec3.ZERO
        val up = Vec3(0f, 1f, 0f)
        val carbonylO = Vec3(1.21f, 0f, 0f)
        val flatC2 = Vec3(-0.5f, 0f, 0.866f) * 1.50f
        val aldehyde = mapOf("c1" to c1, "o" to carbonylO, "c2" to flatC2, "hc" to Vec3(-0.5f, 0f, -0.866f) * 1.10f) + methyl(methylIds, flatC2, c1)
        // From oxygen to magnesium, and on to bromine.
        val out = Vec3(0.643f, 0f, -0.766f)
        fun halide(oxygen: Vec3, gap: Float) = (oxygen + out * gap).let { mg -> mapOf("mg" to mg, "br" to mg + out * 2.33f) }
        fun anion(carbon: Vec3) = mapOf("cm" to carbon) + methyl(anionIds, carbon, c1)
        fun water(oxygen: Vec3, first: Vec3, second: Vec3) = mapOf("ow" to oxygen, "hw1" to oxygen + first * 0.96f, "hw2" to oxygen + second * 0.96f)
        val aside = water(Vec3(2.6f, -3.2f, 1.2f), Vec3(-0.79f, 0.61f, 0f), Vec3(0.79f, 0.61f, 0f))
        val far = Vec3(-0.4f, 3.3f, 0f)
        val start = aldehyde + anion(far) + halide(carbonylO, 2.9f) + aside
        val meeting = aldehyde + anion(far) + halide(carbonylO, 2.45f) + aside
        val attack = aldehyde + anion(Vec3(-0.5f, 2.5f, 0f)) + halide(carbonylO, 1.95f) + aside
        // Tetrahedral carbon: O stays on +x, the new methyl group is on top, the old one stays on the +z side.
        val around = tripod(X * -1f)
        val c2 = around[2] * 1.54f
        val tetra = mapOf("c1" to c1, "c2" to c2, "hc" to around[1] * 1.10f) + methyl(methylIds, c2, c1) + anion(around[0] * 1.54f)
        val oxygen = Vec3(1.43f, 0f, 0f)
        val alkoxide = tetra + mapOf("o" to oxygen) + halide(oxygen, 1.95f) + aside
        // Hydrolysis: water comes up from below; its oxygen goes to magnesium and one hydrogen to the alkoxide oxygen.
        val side = MoleculeBuilder.cross(out, up)
        val arriving = oxygen + out * 1.355f - up * 2.22f
        val handed = oxygen + out * 0.834f - up * 1.366f
        val hydrolysis = tetra + mapOf("o" to oxygen) + halide(oxygen, 1.95f) + mapOf("ow" to arriving, "hw1" to handed, "hw2" to arriving + (out * 0.45f + up * 0.1f + side * 0.89f) * 0.96f)
        val mg = Vec3(4.5f, -1.8f, -1.9f)
        val axis = Vec3(0.55f, 0.35f, -0.76f)
        val hydroxide = mg - axis * 1.9f
        val done =
            tetra + mapOf("o" to oxygen, "hw1" to oxygen + Vec3(0.309f, -0.951f, 0f) * 0.96f, "mg" to mg, "br" to mg + axis * 2.33f, "ow" to hydroxide, "hw2" to hydroxide + MoleculeBuilder.norm(Vec3(-0.2f, -0.9f, 0.4f)) * 0.96f)
        val base =
            listOf(
                bond("c1", "c2"), bond("c1", "hc"), bond("c2", "m1"), bond("c2", "m2"), bond("c2", "m3"),
                bond("cm", "k1"), bond("cm", "k2"), bond("cm", "k3"), bond("mg", "br"), bond("ow", "hw2"),
            )
        val wet = bond("ow", "hw1")
        return reaction(
            "mech_grignard",
            listOf(Term(1, "C2H4O", "CH3CHO"), Term(1, "CH3MgBr"), Term(1, "H2O")), listOf(Term(1, "C3H8O", "(CH3)2CHOH"), Term(1, "HOMgBr")),
            L10n("乙醚溶液；加成之后才加水", "ether solution; water only after the addition"), ConditionKind.NOTE, listOf(ReactionType.ADDITION),
            listOf(
                step("乙醛和甲基溴化镁", "Acetaldehyde and methylmagnesium bromide",
                    "格氏试剂里 C—Mg 键是极化的，碳既有亲核性又有碱性。教材把它写成带负电的 R 和带正电的 MgX，这里照这样画：一个带负电的甲基，一个带正电的 MgBr。下面那个水分子现在还不在瓶里，要等加成结束才加：格氏试剂必须隔绝水分，否则会被质子化而破坏。",
                    "In a Grignard reagent the C–Mg bond is polarised, which makes the carbon both nucleophilic and basic. The textbook writes the reagent as a negative R group and a positive MgX, and it is drawn that way here: a negative methyl group and a positive MgBr. The water molecule below is not in the flask yet; it is added only after the addition is over, because a Grignard reagent has to be protected from moisture or it is protonated and destroyed.",
                    cast.frame(placed(start), base + wet + bond("c1", "o", order = 2), charges = mapOf("cm" to -1, "mg" to 1), partial = mapOf("c1" to 1, "o" to -1))),
                step("镁先配位到羰基氧上", "Magnesium first complexes with the carbonyl oxygen",
                    "镁是路易斯酸，先和醛的带碱性的氧形成酸碱配合物（金色虚线）。这样羰基就成了更好的亲电体。",
                    "Magnesium is a Lewis acid: it first forms an acid–base complex with the basic oxygen of the aldehyde (gold dashes). This makes the carbonyl group a better electrophile.",
                    cast.frame(placed(meeting), base + wet + bond("c1", "o", order = 2) + bond("o", "mg", mark = BondMark.FORMING), charges = mapOf("cm" to -1, "mg" to 1))),
                step("甲基进攻羰基碳", "The methyl group attacks the carbonyl carbon",
                    "氧连上镁之后带正电。带负电的烷基对羰基碳做亲核加成（金色虚线），C=O 的一对电子同时退到氧上（红色虚线）。",
                    "With magnesium on it the oxygen is positive. The negative alkyl group adds to the carbonyl carbon as a nucleophile (gold dashes), while one pair of the C=O electrons moves onto oxygen (red dashes).",
                    cast.frame(
                        placed(attack),
                        base + wet + bond("c1", "o", order = 2, mark = BondMark.BREAK_ONE) + bond("o", "mg", mark = BondMark.NEW) + bond("cm", "c1", mark = BondMark.FORMING),
                        charges = mapOf("cm" to -1, "o" to 1),
                    )),
                step("四面体中间体：镁的醇盐", "The tetrahedral intermediate: a magnesium alkoxide",
                    "得到一个四面体的镁醇盐中间体：碳上多了一个甲基，氧连着镁。格氏加成实际上不可逆，因为碳负离子是很差的离去基团，不会在逆反应里被赶出来。",
                    "The result is a tetrahedral magnesium alkoxide intermediate: the carbon has gained a methyl group and the oxygen is bonded to magnesium. Grignard additions are effectively irreversible, because a carbanion is too poor a leaving group to be expelled in a reverse step.",
                    cast.frame(placed(alkoxide), base + wet + bond("c1", "o") + bond("o", "mg", mark = BondMark.NEW) + bond("cm", "c1", mark = BondMark.NEW))),
                step("另外一步：加水", "A separate step: water is added",
                    "加成完成之后，才在单独的一步里加水（或稀的酸水溶液），中间体发生水解：氧接上水的一个氢（金色虚线），镁换到 OH 上。",
                    "Only when the addition is over is water (or dilute aqueous acid) added, in a separate step, and the intermediate is hydrolysed: the oxygen takes a hydrogen from water (gold dashes) and magnesium goes over to the OH.",
                    cast.frame(
                        placed(hydrolysis),
                        base + bond("c1", "o") + bond("cm", "c1") + bond("o", "mg", mark = BondMark.BREAK) + bond("ow", "hw1", mark = BondMark.BREAK) +
                            bond("o", "hw1", mark = BondMark.FORMING) + bond("ow", "mg", mark = BondMark.FORMING),
                    )),
                step("2-丙醇和 HOMgBr", "2-Propanol and HOMgBr",
                    "最后得到中性的醇和 HOMgBr。乙醛多了一个甲基，成了 2-丙醇：醛和格氏试剂反应得到仲醇，酮得到叔醇，甲醛得到伯醇。",
                    "The final products are a neutral alcohol and HOMgBr. Acetaldehyde has gained a methyl group and become 2-propanol: aldehydes give secondary alcohols with Grignard reagents, ketones give tertiary alcohols and formaldehyde gives primary alcohols.",
                    cast.frame(placed(done), base + bond("c1", "o") + bond("cm", "c1", mark = BondMark.NEW) + bond("o", "hw1", mark = BondMark.NEW) + bond("ow", "mg", mark = BondMark.NEW))),
            ),
            L10n(
                "格氏试剂 RMgX 由卤代烃和金属镁在乙醚或四氢呋喃（THF）里反应得到，以发现者 Victor Grignard 命名，他获得了 1912 年诺贝尔化学奖。R 可以是伯、仲、叔烷基，也可以是烯基或芳基；卤素可以是 Cl、Br、I，氯代物不如溴代物和碘代物活泼，氟代物很少和镁反应。它对醛、酮的羰基做亲核加成，生成醇。",
                "A Grignard reagent, RMgX, is made from an organohalide and magnesium metal in ether or tetrahydrofuran (THF), and is named after its discoverer, Victor Grignard, who received the 1912 Nobel Prize in Chemistry. R can be a primary, secondary or tertiary alkyl group, or an alkenyl or aryl group; the halogen can be Cl, Br or I, chlorides being less reactive than bromides and iodides, and fluorides rarely react with magnesium. It adds to the carbonyl group of aldehydes and ketones as a nucleophile and gives alcohols.",
            ),
            L10n(
                "有机镁化合物碱性太强，不能存在于水里：遇水就被质子化，R–Mg–X + H₂O → R–H + HO–Mg–X。所以分子里同时带有 —COOH、—OH、—NH₂ 这类酸性氢的卤代物做不成格氏试剂；同时带酮羰基的也不行，它会自己和自己反应。酯和格氏试剂反应得到叔醇，连着羟基的碳上有两个基团来自格氏试剂。",
                "Organomagnesium compounds are too strongly basic to exist in water: water protonates them, R–Mg–X + H₂O → R–H + HO–Mg–X. So a Grignard reagent cannot be made from a halide that also carries an acidic hydrogen, as in –COOH, –OH or –NH₂, nor from one that also has a ketone group, which would react with itself. Esters react with Grignard reagents to give tertiary alcohols in which two of the groups on the hydroxyl-bearing carbon come from the Grignard reagent.",
            ),
            both(
                both(openstax("19.7", "Nucleophilic Addition of Hydride and Grignard Reagents: Alcohol Formation"), openstax("10.6", "Reactions of Alkyl Halides: Grignard Reagents")),
                openstax("17.5", "Alcohols from Carbonyl Compounds: Grignard Reaction"),
            ),
            conditionSteps = setOf(1, 2, 3, 4),
        )
    }

    // ---- Conjugate addition: CH2=CHCOCH3 + CH3NH2 → CH3NHCH2CH2COCH3 (v1.90.0) -------------------------

    private fun conjugate(): Reaction {
        val cast =
            Cast(
                "c1" to "C", "o" to "O", "c2" to "C", "m1" to "H", "m2" to "H", "m3" to "H", "ca" to "C", "ha" to "H", "cb" to "C", "hb1" to "H", "hb2" to "H",
                "n" to "N", "hn1" to "H", "hn2" to "H", "cm" to "C", "k1" to "H", "k2" to "H", "k3" to "H",
                tilt = VIEW_TILT,
            )
        val methylIds = listOf("m1", "m2", "m3")
        val aminoIds = listOf("k1", "k2", "k3")
        // The enone lies flat in the xz plane, C=C and C=O on opposite sides of the bond between them; the amine comes down
        // on the β carbon from +y.
        val shift = Vec3(0.9f, -0.6f, 0.3f)
        fun placed(positions: Map<String, Vec3>) = positions.mapValues { (_, p) -> p + shift }
        fun inPlane(degrees: Float) = Vec3(cos(rad(degrees)), 0f, sin(rad(degrees)))
        val up = Vec3(0f, 1f, 0f)
        val c1 = Vec3.ZERO
        val c2 = inPlane(-60f) * 1.51f
        val ca = inPlane(180f) * 1.47f
        val cb = ca + inPlane(-120f) * 1.34f
        val ketone = mapOf("c1" to c1, "c2" to c2) + methyl(methylIds, c2, c1)
        val flat =
            ketone + mapOf("o" to inPlane(60f) * 1.22f, "ca" to ca, "ha" to ca + inPlane(120f) * 1.09f, "cb" to cb, "hb1" to cb + inPlane(180f) * 1.09f, "hb2" to cb + inPlane(-60f) * 1.09f)
        // Nitrogen's lone pair points down at the β carbon.
        fun amine(n: Vec3): Map<String, Vec3> {
            val (first, second, third) = tripod(up)
            val cm = n + second * 1.47f
            return mapOf("n" to n, "hn1" to n + first * 1.01f, "cm" to cm, "hn2" to n + third * 1.01f) + methyl(aminoIds, cm, n)
        }
        val start = flat + amine(cb + Vec3(-0.2f, 3.1f, -0.2f))
        val near = flat + amine(cb + Vec3(-0.1f, 2.3f, -0.1f))
        // The enolate: the β carbon is tetrahedral with nitrogen on top; the α carbon, the old carbonyl carbon and oxygen stay flat.
        val onBeta = tripod(cb - ca)
        val n = cb + onBeta[0] * 1.50f
        // Of nitrogen's three other bonds, the H that will go to the α carbon is the one nearest to it; the methyl group is the farthest.
        val onN = tripod(n - cb).sortedBy { (n + it - ca).length() }
        val cm = n + onN[2] * 1.49f
        val ammonium = mapOf("n" to n, "hn2" to n + onN[1] * 1.02f, "cm" to cm) + methyl(aminoIds, cm, n)
        val enolate =
            ketone + mapOf("o" to inPlane(60f) * 1.29f, "ca" to ca, "ha" to ca + inPlane(120f) * 1.09f, "cb" to cb, "hb1" to cb + onBeta[1] * 1.09f, "hb2" to cb + onBeta[2] * 1.09f) + ammonium
        // Half way from nitrogen to the α carbon, pushed away from the β carbon.
        val middle = (n + ca) * 0.5f
        val moving = middle + MoleculeBuilder.norm(middle - cb) * 0.6f
        // The product: the α carbon is tetrahedral too. Its three other bonds are turned so that, in the tilted view, the β
        // carbon goes up and to the left instead of straight back behind the α carbon; the new H points at the viewer.
        val onAlpha = tripod(ca - c1, 65f)
        val cb2 = ca + onAlpha[0] * 1.53f
        val onBeta2 = tripod(cb2 - ca, 60f).sortedByDescending { it.y }
        val n2 = cb2 + onBeta2[0] * 1.47f
        val onN2 = tripod(n2 - cb2).sortedByDescending { (n2 + it - ca).length() }
        val cm2 = n2 + onN2[0] * 1.47f
        val done =
            ketone +
                mapOf(
                    "o" to inPlane(60f) * 1.22f, "ca" to ca, "hn1" to ca + onAlpha[2] * 1.09f, "ha" to ca + onAlpha[1] * 1.09f,
                    "cb" to cb2, "hb1" to cb2 + onBeta2[1] * 1.09f, "hb2" to cb2 + onBeta2[2] * 1.09f, "n" to n2, "hn2" to n2 + onN2[1] * 1.01f, "cm" to cm2,
                ) + methyl(aminoIds, cm2, n2)
        val base =
            listOf(
                bond("c1", "c2"), bond("c2", "m1"), bond("c2", "m2"), bond("c2", "m3"), bond("ca", "ha"), bond("cb", "hb1"), bond("cb", "hb2"),
                bond("n", "hn2"), bond("n", "cm"), bond("cm", "k1"), bond("cm", "k2"), bond("cm", "k3"),
            )
        return reaction(
            "mech_conjugate",
            listOf(Term(1, "C4H6O", "CH2=CHCOCH3"), Term(1, "CH5N", "CH3NH2")), listOf(Term(1, "C5H11NO", "CH3NHCH2CH2COCH3")),
            null, null, listOf(ReactionType.ADDITION),
            listOf(
                step("丁烯酮和甲胺", "Butenone and methylamine",
                    "紧挨着羰基的碳叫 α 碳，再下一个叫 β 碳；丁烯酮的 C=C 双键和羰基共轭。电负性大的氧把 β 碳上的电子拉走，β 碳缺电子，比普通烯烃的碳更亲电。",
                    "The carbon next to a carbonyl group is called the α carbon and the one after it the β carbon; in butenone the C=C double bond is conjugated with the carbonyl group. The electronegative oxygen withdraws electrons from the β carbon, which makes it electron-poor and more electrophilic than an ordinary alkene carbon.",
                    cast.frame(placed(start), base + bond("c1", "o", order = 2) + bond("c1", "ca") + bond("ca", "cb", order = 2) + bond("n", "hn1"), partial = mapOf("cb" to 1, "c1" to 1, "o" to -1))),
                step("氮进攻 β 碳", "Nitrogen attacks the β carbon",
                    "亲核试剂没有直接加到羰基上（那是直接加成，也叫 1,2-加成），而是加到 β 碳上（金色虚线）：这是共轭加成，也叫 1,4-加成。C=C 的一对电子移到 α 碳和羰基碳之间，C=O 的一对电子退到氧上（红色虚线）。",
                    "The nucleophile does not add directly to the carbonyl group (that is direct addition, or 1,2-addition) but to the β carbon (gold dashes): this is conjugate addition, or 1,4-addition. One pair of the C=C electrons moves in between the α carbon and the carbonyl carbon, and one pair of the C=O electrons moves onto oxygen (red dashes).",
                    cast.frame(
                        placed(near),
                        base + bond("c1", "o", order = 2, mark = BondMark.BREAK_ONE) + bond("c1", "ca") + bond("ca", "cb", order = 2, mark = BondMark.BREAK_ONE) + bond("n", "hn1") +
                            bond("n", "cb", mark = BondMark.FORMING),
                    )),
                step("中间体：烯醇负离子", "The intermediate: an enolate ion",
                    "共轭加成最初得到的是一个被共振稳定的烯醇负离子：α 碳和原来的羰基碳之间成了双键，负电荷画在氧上（也可以画在 α 碳上）。氮多连了一个键，带正电。",
                    "The first product of conjugate addition is a resonance-stabilised enolate ion: the α carbon and the old carbonyl carbon are now joined by a double bond and the negative charge is drawn on oxygen (it can also be drawn on the α carbon). Nitrogen has one bond more and is positive.",
                    cast.frame(
                        placed(enolate + mapOf("hn1" to n + onN[0] * 1.02f)),
                        base + bond("c1", "o") + bond("c1", "ca", order = 2, mark = BondMark.NEW) + bond("ca", "cb") + bond("n", "hn1") + bond("n", "cb", mark = BondMark.NEW),
                        charges = mapOf("n" to 1, "o" to -1),
                    )),
                step("α 碳接上 H⁺", "The α carbon is protonated",
                    "烯醇负离子通常在 α 碳上被质子化（金色虚线），羰基重新形成。这里到 α 碳上的是氮上多出来的那个 H⁺；图里把它直接画了过去，教材只画了转移前后的两个结构。",
                    "An enolate ion is typically protonated on the α carbon (gold dashes), and the carbonyl group forms again. Here the H⁺ that arrives is the extra one on nitrogen; it is drawn going straight across, where the textbook shows only the structures before and after.",
                    cast.frame(
                        placed(enolate + mapOf("hn1" to moving)),
                        base + bond("c1", "o") + bond("c1", "ca", order = 2, mark = BondMark.BREAK_ONE) + bond("ca", "cb") + bond("n", "cb", mark = BondMark.NEW) +
                            bond("n", "hn1", mark = BondMark.BREAK) + bond("ca", "hn1", mark = BondMark.FORMING),
                        charges = mapOf("n" to 1, "o" to -1),
                    )),
                step("β-氨基酮", "A β-amino ketone",
                    "得到饱和的酮，氨基在 β 碳上。净结果是亲核试剂加到了 C=C 双键上，羰基本身没有变。但羰基必不可少：没有它，C=C 双键不会被活化，反应不会发生。",
                    "The product is a saturated ketone with the amino group on the β carbon. The net effect is addition of the nucleophile to the C=C bond, with the carbonyl group itself unchanged. But the carbonyl group is essential: without it the C=C bond would not be activated and no reaction would occur.",
                    cast.frame(placed(done), base + bond("c1", "o", order = 2) + bond("c1", "ca") + bond("ca", "cb") + bond("n", "cb", mark = BondMark.NEW) + bond("ca", "hn1", mark = BondMark.NEW))),
            ),
            L10n(
                "伯胺和仲胺都能加到 α,β-不饱和醛、酮上，得到 β-氨基醛、酮，而不是亚胺。通常条件下两种加成都很快，但反应是可逆的，所以一般受热力学控制而不是动力学控制：往往只得到更稳定的共轭加成产物，完全没有不那么稳定的直接加成产物。教材的例子是 2-环己烯酮和甲胺，β-氨基酮是唯一的产物；这里换成了原子更少的丁烯酮。",
                "Both primary and secondary amines add to α,β-unsaturated aldehydes and ketones to give β-amino aldehydes and ketones rather than imines. Under typical conditions both kinds of addition are fast, but because the reactions are reversible they generally go under thermodynamic rather than kinetic control: the more stable conjugate addition product is often obtained with none of the less stable direct addition product. The textbook's example is 2-cyclohexenone with methylamine, where the β-amino ketone is the sole product; butenone, with fewer atoms, is used here instead.",
            ),
            L10n(
                "水也能可逆地加到 α,β-不饱和醛、酮上，得到 β-羟基醛、酮，不过平衡一般偏向不饱和的反应物一边。生物体内有很多类似的加成，比如柠檬酸循环里顺乌头酸变成异柠檬酸，就是水对双键的共轭加成。要把烷基加到 β 碳上，用二烃基铜锂 R₂CuLi（Gilman 试剂）和 α,β-不饱和酮反应；格氏试剂和有机锂通常是直接加到羰基上。",
                "Water can also add reversibly to α,β-unsaturated aldehydes and ketones to give β-hydroxy aldehydes and ketones, although the equilibrium generally favours the unsaturated reactant. Related additions occur in many biological pathways: in the citric acid cycle, cis-aconitate is converted into isocitrate by conjugate addition of water to a double bond. To put an alkyl group on the β carbon, an α,β-unsaturated ketone is treated with a lithium diorganocopper (Gilman) reagent, R₂CuLi; Grignard reagents and organolithiums normally add directly to the carbonyl group.",
            ),
            openstax("19.13", "Conjugate Nucleophilic Addition to α,β-Unsaturated Aldehydes and Ketones"),
            conditionSteps = emptySet(),
        )
    }

    // ---- Radical chain: CH4 + Cl2 → CH3Cl + HCl (drawn with a second Cl2 so that the chain can be seen) ----

    private fun radicalChain(): Reaction {
        val cast = Cast("c" to "C", "m1" to "H", "m2" to "H", "m3" to "H", "m4" to "H", "a" to "Cl", "b" to "Cl", "x" to "Cl", "y" to "Cl")
        val c = Vec3.ZERO
        val others = listOf("m2", "m3", "m4")
        fun hydrogens(directions: List<Vec3>) = others.mapIndexed { i, id -> id to c + directions[i] * C_H }.toMap()
        val methane = mapOf("c" to c, "m1" to Vec3(C_H, 0f, 0f)) + hydrogens(tripod(X * -1f))
        val second = mapOf("x" to Vec3(-3.2f, 0f, 0f), "y" to Vec3(-5.19f, 0f, 0f))
        val start = methane + second + mapOf("a" to Vec3(3.1f, 0f, 0f), "b" to Vec3(5.09f, 0f, 0f))
        val split = methane + second + mapOf("a" to Vec3(2.55f, 0f, 0f), "b" to Vec3(4.6f, -1.8f, 0f))
        val hcl = mapOf("m1" to Vec3(2.0f, 1.6f, 0f), "a" to Vec3(3.27f, 1.6f, 0f), "b" to Vec3(4.6f, -1.8f, 0f))
        val methyl = mapOf("c" to c) + hydrogens(flat(X)) + hcl + mapOf("x" to Vec3(-2.4f, 0f, 0f), "y" to Vec3(-4.39f, 0f, 0f))
        val chloromethane = mapOf("c" to c, "x" to Vec3(-1.77f, 0f, 0f)) + hydrogens(tripod(X))
        val made = chloromethane + hcl + mapOf("y" to Vec3(-4.3f, 0.6f, 0f))
        val done = chloromethane + mapOf("m1" to Vec3(2.0f, 1.6f, 0f), "a" to Vec3(3.27f, 1.6f, 0f), "b" to Vec3(1.0f, -3.4f, 0f), "y" to Vec3(-0.99f, -3.4f, 0f))
        val ch3 = listOf(bond("c", "m2"), bond("c", "m3"), bond("c", "m4"))
        val light = L10n("光照", "light")
        return reaction(
            "mech_radical",
            listOf(Term(1, "CH4"), Term(2, "Cl2")), listOf(Term(1, "CH3Cl"), Term(1, "HCl"), Term(1, "Cl2")),
            light, ConditionKind.LIGHT, listOf(ReactionType.SUBSTITUTION),
            listOf(
                step("甲烷和氯气", "Methane and chlorine",
                    "这里画了两个氯分子：一个用来开头，一个用来看「链」是怎么传下去的。暗处什么也不发生。",
                    "Two chlorine molecules are drawn here: one to start things off, one to show how the chain is passed on. In the dark nothing happens.",
                    cast.frame(start, ch3 + bond("c", "m1") + bond("a", "b") + bond("x", "y"))),
                step("链引发：光把 Cl—Cl 劈开", "Initiation: light splits Cl–Cl",
                    "Cl—Cl 键比较弱。吸收一份光的能量后，成键的两个电子一边一个分开（均裂），得到两个各带一个未成对电子的氯原子。",
                    "The Cl–Cl bond is fairly weak. On absorbing light, its two electrons part, one to each side (homolysis), giving two chlorine atoms with one unpaired electron each.",
                    cast.frame(start, ch3 + bond("c", "m1") + bond("a", "b", mark = BondMark.BREAK) + bond("x", "y"))),
                step("链传递 1：氯原子夺走一个氢", "Propagation 1: a chlorine atom takes a hydrogen",
                    "带未成对电子的氯原子（Cl·，自由基）非常活泼。它从甲烷上连同一个电子夺走一个 H，成 H—Cl 键（金色虚线），C—H 键断开（红色虚线）。",
                    "A chlorine atom with an unpaired electron (Cl·, a radical) is very reactive. It pulls an H, with one electron, off methane to make an H–Cl bond (gold dashes) as the C–H bond breaks (red dashes).",
                    cast.frame(split, ch3 + bond("c", "m1", mark = BondMark.BREAK) + bond("a", "m1", mark = BondMark.FORMING) + bond("x", "y"), radicals = setOf("a", "b"))),
                step("链传递 2：甲基自由基去夺氯", "Propagation 2: the methyl radical takes a chlorine",
                    "氯化氢生成了，碳上剩下一个未成对电子：甲基自由基（平面形）。它去进攻第二个氯分子，夺一个 Cl（金色虚线），Cl—Cl 键断开（红色虚线）。",
                    "Hydrogen chloride has formed and the carbon is left with an unpaired electron: a methyl radical (flat). It attacks the second chlorine molecule and takes one Cl (gold dashes), breaking the Cl–Cl bond (red dashes).",
                    cast.frame(methyl, ch3 + bond("a", "m1", mark = BondMark.NEW) + bond("c", "x", mark = BondMark.FORMING) + bond("x", "y", mark = BondMark.BREAK), radicals = setOf("c", "b"))),
                step("一氯甲烷生成，又放出一个氯原子", "Chloromethane forms and a chlorine atom is released",
                    "得到一氯甲烷，同时又放出一个 Cl·。它可以再去夺下一个甲烷分子的氢：一个氯原子能让这个循环转上成千上万次，所以叫链反应。",
                    "Chloromethane is made, and another Cl· is set free. It can go on to take a hydrogen from the next methane molecule: one chlorine atom can drive this cycle thousands of times, hence a chain reaction.",
                    cast.frame(made, ch3 + bond("a", "m1", mark = BondMark.NEW) + bond("c", "x", mark = BondMark.NEW), radicals = setOf("b", "y"))),
                step("链终止：两个自由基相遇", "Termination: two radicals meet",
                    "两个自由基碰到一起，未成对电子配成一对，生成稳定的分子，这条链就断了。这里是两个 Cl· 结合成 Cl₂；两个甲基相遇则生成乙烷。",
                    "When two radicals meet, their unpaired electrons pair up into a bond, a stable molecule forms and that chain ends. Here two Cl· combine to Cl₂; two methyl radicals would give ethane.",
                    cast.frame(done, ch3 + bond("a", "m1", mark = BondMark.NEW) + bond("c", "x", mark = BondMark.NEW) + bond("b", "y", mark = BondMark.NEW))),
            ),
            L10n(
                "自由基链反应三个阶段：链引发（光或热把一个键均裂，产生自由基）、链传递（自由基和分子反应，生成产物和新的自由基，循环往复）、链终止（两个自由基结合）。甲烷的氯代、汽油的燃烧、聚乙烯的生成都是这一类。方程式里两边都有 Cl₂，是因为这里多画了一个氯分子来展示链传递。",
                "A radical chain reaction has three stages: initiation (light or heat splits a bond evenly into radicals), propagation (a radical reacts with a molecule, giving product and a new radical, round and round) and termination (two radicals combine). The chlorination of methane, the burning of petrol and the making of polyethylene are all of this kind. Cl₂ appears on both sides of the equation because one extra chlorine molecule is drawn to show propagation.",
            ),
            L10n(
                "试管内气体的黄绿色逐渐变浅，内壁出现油状液滴，试管内液面上升。强光直射会爆炸，要用漫射光。",
                "The yellow-green of the gas in the tube fades, oily drops appear on the wall and the liquid rises in the tube. Direct strong light makes the mixture explode: diffuse light is used.",
            ),
            both(L10n("人教版高中化学 必修第二册 第七章第一节「认识有机化合物」", "PEP High-school Chemistry Book 2, Ch. 7 §1 (Organic compounds)"), clayden(37, "自由基反应", "Radical reactions")),
            conditionSteps = setOf(1, 2, 3, 4),
        )
    }

    // ---- Diels–Alder: CH2=CH–CH=CH2 + CH2=CH2 → cyclohexene --------------------------------------

    private fun dielsAlder(): Reaction {
        val cast =
            Cast(
                "c1" to "C", "c2" to "C", "c3" to "C", "c4" to "C", "c5" to "C", "c6" to "C",
                "h1a" to "H", "h1b" to "H", "h2" to "H", "h3" to "H", "h4a" to "H", "h4b" to "H", "h5a" to "H", "h5b" to "H", "h6a" to "H", "h6b" to "H",
                tilt = VIEW_TILT,
            )
        // The diene lies in the xz plane, its two ends towards +z; ethylene comes down onto those ends from +y.
        val centre = Vec3(0f, -1.1f, -1.2f)
        fun at(x: Float, y: Float, z: Float) = Vec3(x, y, z) + centre
        fun diene(): Map<String, Vec3> {
            val c2 = at(-0.73f, 0f, 0f); val c3 = at(0.73f, 0f, 0f)
            val c1 = c2 + Vec3(-0.5f, 0f, 0.866f) * 1.34f; val c4 = c3 + Vec3(0.5f, 0f, 0.866f) * 1.34f
            return mapOf(
                "c1" to c1, "c2" to c2, "c3" to c3, "c4" to c4,
                "h2" to c2 + Vec3(-0.5f, 0f, -0.866f) * C_H, "h3" to c3 + Vec3(0.5f, 0f, -0.866f) * C_H,
                "h1a" to c1 + Vec3(0.5f, 0f, 0.866f) * C_H, "h1b" to c1 + Vec3(-1f, 0f, 0f) * C_H,
                "h4a" to c4 + Vec3(-0.5f, 0f, 0.866f) * C_H, "h4b" to c4 + Vec3(1f, 0f, 0f) * C_H,
            )
        }
        fun ethylene(height: Float): Map<String, Vec3> {
            val c5 = at(-0.67f, height, 1.75f); val c6 = at(0.67f, height, 1.75f)
            return mapOf(
                "c5" to c5, "c6" to c6,
                "h5a" to c5 + Vec3(-0.5f, 0f, 0.866f) * C_H, "h5b" to c5 + Vec3(-0.5f, 0f, -0.866f) * C_H,
                "h6a" to c6 + Vec3(0.5f, 0f, 0.866f) * C_H, "h6b" to c6 + Vec3(0.5f, 0f, -0.866f) * C_H,
            )
        }
        /** The two H of a CH2 whose other bonds go to [n1] and [n2]. */
        fun pair(carbon: Vec3, n1: Vec3, n2: Vec3): List<Vec3> {
            val a = MoleculeBuilder.norm(n1 - carbon); val b = MoleculeBuilder.norm(n2 - carbon)
            val away = MoleculeBuilder.norm(a + b) * -1f
            val up = MoleculeBuilder.norm(MoleculeBuilder.cross(a, b))
            return listOf(carbon + (away * 0.577f + up * 0.816f) * C_H, carbon + (away * 0.577f - up * 0.816f) * C_H)
        }
        fun ring(): Map<String, Vec3> {
            // Cyclohexene as it is first formed: a boat, the new CH2–CH2 edge lifted towards where ethylene came from.
            val c2 = at(-0.67f, 0f, 0f); val c3 = at(0.67f, 0f, 0f)
            val c1 = c2 + Vec3(-0.5f, 0f, 0.866f) * 1.50f; val c4 = c3 + Vec3(0.5f, 0f, 0.866f) * 1.50f
            val c5 = at(-0.765f, 0.5f, 2.55f); val c6 = at(0.765f, 0.5f, 2.55f)
            val h1 = pair(c1, c2, c5); val h4 = pair(c4, c3, c6); val h5 = pair(c5, c1, c6); val h6 = pair(c6, c4, c5)
            return mapOf(
                "c1" to c1, "c2" to c2, "c3" to c3, "c4" to c4, "c5" to c5, "c6" to c6,
                "h2" to c2 + Vec3(-0.5f, 0f, -0.866f) * C_H, "h3" to c3 + Vec3(0.5f, 0f, -0.866f) * C_H,
                "h1a" to h1[0], "h1b" to h1[1], "h4a" to h4[0], "h4b" to h4[1], "h5a" to h5[0], "h5b" to h5[1], "h6a" to h6[0], "h6b" to h6[1],
            )
        }
        val hydrogens =
            listOf(bond("c1", "h1a"), bond("c1", "h1b"), bond("c2", "h2"), bond("c3", "h3"), bond("c4", "h4a"), bond("c4", "h4b"), bond("c5", "h5a"), bond("c5", "h5b"), bond("c6", "h6a"), bond("c6", "h6b"))
        val before = hydrogens + bond("c1", "c2", order = 2) + bond("c2", "c3") + bond("c3", "c4", order = 2) + bond("c5", "c6", order = 2)
        val moving =
            hydrogens + bond("c1", "c2", order = 2, mark = BondMark.BREAK_ONE) + bond("c2", "c3") + bond("c3", "c4", order = 2, mark = BondMark.BREAK_ONE) +
                bond("c5", "c6", order = 2, mark = BondMark.BREAK_ONE) + bond("c1", "c5", mark = BondMark.FORMING) + bond("c4", "c6", mark = BondMark.FORMING)
        val after = hydrogens + bond("c1", "c2") + bond("c2", "c3", order = 2, mark = BondMark.NEW) + bond("c3", "c4") + bond("c5", "c6") + bond("c1", "c5", mark = BondMark.NEW) + bond("c4", "c6", mark = BondMark.NEW)
        val heat = L10n("加热、加压", "heat and pressure")
        return reaction(
            "mech_diels_alder",
            listOf(Term(1, "C4H6", "CH2=CH–CH=CH2"), Term(1, "C2H4", "CH2=CH2")), listOf(Term(1, "C6H10")),
            heat, ConditionKind.HEAT, listOf(ReactionType.ADDITION),
            listOf(
                step("1,3-丁二烯和乙烯", "Buta-1,3-diene and ethylene",
                    "丁二烯有两个隔着一个单键的双键（共轭二烯），4 个碳在同一平面，两头朝同一边弯。乙烯平行地靠到它两头的上方。",
                    "Butadiene has two double bonds separated by one single bond (a conjugated diene); its four carbons lie in one plane with both ends bent the same way. Ethylene comes in parallel, above those two ends.",
                    cast.frame(diene() + ethylene(3.3f), before)),
                step("两头同时对上", "Both ends line up at once",
                    "丁二烯两头的碳和乙烯的两个碳一上一下正好对齐。3 个双键各准备打开一个键（红色虚线），两头各准备成一个新的 C—C 键（金色虚线）。",
                    "The end carbons of butadiene line up, one below one, with the two carbons of ethylene. Each of the three double bonds is about to open one bond (red dashes) and a new C–C bond is about to form at each end (gold dashes).",
                    cast.frame(diene() + ethylene(2.6f), moving)),
                step("过渡态：六个电子转一圈", "Transition state: six electrons go round",
                    "6 个电子（3 个双键各出 2 个）绕着 6 个碳组成的环同时移动：没有离子，也没有自由基，中间不停留。这叫协同反应。",
                    "Six electrons (two from each of the three double bonds) move at the same time round the ring of six carbons: no ions, no radicals, no stop on the way. This is a concerted reaction.",
                    cast.frame(diene() + ethylene(2.2f), moving)),
                step("环己烯：一步成一个六元环", "Cyclohexene: a six-membered ring in one step",
                    "3 个双键变成了 2 个新的 C—C 单键和 1 个位置换了的新双键（金色）。一步就搭出一个六元环，还能预先安排好环上各个基团朝哪边，这是它在合成里特别有用的原因。",
                    "Three double bonds have become two new C–C single bonds and one new double bond in a new place (gold). A six-membered ring is built in one step, with control over which way the groups on it point: that is what makes the reaction so useful in synthesis.",
                    cast.frame(ring(), after)),
            ),
            L10n(
                "第尔斯–阿尔德反应（[4+2] 环加成）：一个共轭二烯（出 4 个电子）和一个烯（出 2 个电子）一步生成六元环。1928 年发现，1950 年获诺贝尔化学奖。乙烯本身反应很慢；烯上连着吸电子基团（比如马来酸酐）时，室温就能很快反应。",
                "The Diels–Alder reaction ([4+2] cycloaddition): a conjugated diene (four electrons) and an alkene (two electrons) form a six-membered ring in one step. Discovered in 1928; Nobel Prize in Chemistry 1950. Ethylene itself reacts slowly; an alkene carrying electron-withdrawing groups (maleic anhydride, say) reacts fast even at room temperature.",
            ),
            L10n(
                "气体被消耗，生成无色液体环己烯（沸点 83 ℃）；它能使溴的四氯化碳溶液褪色。",
                "The gases are used up and colourless liquid cyclohexene (b.p. 83 °C) forms; it decolourises bromine in tetrachloromethane.",
            ),
            both(pep("第二章第二节「烯烃 炔烃」", "Ch. 2 §2 (Alkenes and alkynes)"), clayden(34, "周环反应 1：环加成", "Pericyclic reactions 1: cycloadditions")),
        )
    }

    // ---- Addition polymerisation: 3 CH2=CH2 → –(CH2–CH2)3– ---------------------------------------

    private fun polyethylene(): Reaction {
        val units = listOf(1, 2, 3)
        val cast =
            Cast(*units.flatMap { k -> listOf("c${k}a" to "C", "c${k}b" to "C", "h${k}a1" to "H", "h${k}a2" to "H", "h${k}b1" to "H", "h${k}b2" to "H") }.toTypedArray())
        // Three ethylene molecules in a row, flat towards the viewer.
        val monomers =
            units.flatMap { k ->
                val x = (k - 2) * 4.0f
                listOf(
                    "c${k}a" to Vec3(x - 0.67f, 0f, 0f), "c${k}b" to Vec3(x + 0.67f, 0f, 0f),
                    "h${k}a1" to Vec3(x - 1.215f, 0.944f, 0f), "h${k}a2" to Vec3(x - 1.215f, -0.944f, 0f),
                    "h${k}b1" to Vec3(x + 1.215f, 0.944f, 0f), "h${k}b2" to Vec3(x + 1.215f, -0.944f, 0f),
                )
            }.toMap()
        // The chain: six carbons in a zig-zag, every one tetrahedral; the two H of each stand in front of and behind it.
        val order = units.flatMap { k -> listOf("c${k}a", "c${k}b") }
        val zig = MoleculeBuilder.zigzag(8).map { it + Vec3(-4.4f, -0.44f, 0f) }
        val chain =
            order.mapIndexed { i, id -> id to zig[i + 1] }.toMap() +
                order.flatMapIndexed { i, id ->
                    val carbon = zig[i + 1]
                    val a = MoleculeBuilder.norm(zig[i] - carbon); val b = MoleculeBuilder.norm(zig[i + 2] - carbon)
                    val away = MoleculeBuilder.norm(a + b) * -1f
                    val out = MoleculeBuilder.norm(MoleculeBuilder.cross(a, b))
                    val h = "h" + id.drop(1)
                    listOf("${h}1" to carbon + (away * 0.577f + out * 0.816f) * C_H, "${h}2" to carbon + (away * 0.577f - out * 0.816f) * C_H)
                }
        val hydrogens = units.flatMap { k -> listOf(bond("c${k}a", "h${k}a1"), bond("c${k}a", "h${k}a2"), bond("c${k}b", "h${k}b1"), bond("c${k}b", "h${k}b2")) }
        val doubles = units.map { k -> bond("c${k}a", "c${k}b", order = 2) }
        val links = listOf("c1b" to "c2a", "c2b" to "c3a")
        val initiator = L10n("引发剂，高温高压", "initiator, heat and pressure")
        return reaction(
            "mech_polyethylene",
            listOf(Term(3, "C2H4", "CH2=CH2")), listOf(Term(1, "C6H12", "–(CH2–CH2)3–")),
            initiator, ConditionKind.CATALYST, listOf(ReactionType.POLYMERIZATION),
            listOf(
                step("三个乙烯分子", "Three ethylene molecules",
                    "每个乙烯分子有一个 C=C 双键。真实的反应里是成千上万个乙烯分子，这里只画 3 个。",
                    "Each ethylene molecule has one C=C double bond. The real reaction involves thousands upon thousands of ethylene molecules; three are drawn here.",
                    cast.frame(monomers, hydrogens + doubles)),
                step("双键各打开一个键，首尾相接", "Each double bond opens and the molecules join end to end",
                    "引发剂先让第一个乙烯的双键打开一个键（红色虚线）；它空出来的电子去和下一个乙烯成键（金色虚线），下一个的双键也跟着打开，再去接再下一个。",
                    "An initiator makes the first ethylene open one bond of its double bond (red dashes); the electron set free bonds to the next ethylene (gold dashes), whose double bond opens in turn and reaches for the one after.",
                    cast.frame(monomers, hydrogens + doubles.map { it.copy(mark = BondMark.BREAK_ONE) } + links.map { (a, b) -> bond(a, b, mark = BondMark.FORMING) })),
                step("一条碳链：聚乙烯的一小段", "One carbon chain: a short piece of polyethylene",
                    "双键都变成了单键，分子之间成了新的 C—C 键（金色），6 个碳连成锯齿形的链。两头的碳各带一个未成对电子（C·），还会继续接下一个乙烯：链就这样长到几千上万节。",
                    "The double bonds have become single bonds and new C–C bonds (gold) join the molecules: six carbons in a zig-zag chain. The carbon at each end has an unpaired electron (C·) and will go on to add the next ethylene: that is how the chain grows to thousands of units.",
                    cast.frame(chain, hydrogens + units.map { k -> bond("c${k}a", "c${k}b") } + links.map { (a, b) -> bond(a, b, mark = BondMark.NEW) }, radicals = setOf("c1a", "c3b"))),
            ),
            L10n(
                "加聚反应：含双键的小分子（单体）打开双键，一个接一个连成高分子，没有别的产物。乙烯是单体，—CH₂—CH₂— 是链节，链节的数目 n 叫聚合度。聚氯乙烯、聚丙烯、聚苯乙烯、聚四氟乙烯都是这样来的，只是单体不同。",
                "Addition polymerisation: small molecules with a double bond (monomers) open it and join one after another into a polymer, with no other product. Ethylene is the monomer, –CH₂–CH₂– the repeat unit, and the number of units n the degree of polymerisation. PVC, polypropylene, polystyrene and PTFE are made the same way from other monomers.",
            ),
            L10n(
                "乙烯气体变成白色蜡状的固体。聚乙烯无毒，做食品袋、保鲜膜和水管；它不容易降解，是「白色污染」的主要来源之一。",
                "Ethylene gas turns into a white, waxy solid. Polyethylene is non-toxic and is made into food bags, cling film and water pipes; it does not break down easily and is a major part of plastic pollution.",
            ),
            both(L10n("人教版高中化学 必修第二册 第七章第二节「乙烯与有机高分子材料」", "PEP High-school Chemistry Book 2, Ch. 7 §2 (Ethylene and polymers)"), clayden(37, "自由基反应", "Radical reactions")),
            conditionSteps = setOf(1),
        )
    }

    // ---- Condensation: 2 H2NCH2COOH → H2NCH2CO–NHCH2COOH + H2O (a peptide bond) -------------------

    /** The two H of an atom whose other two bonds go to [n1] and [n2]: one in front of their plane, one behind. */
    private fun twoH(centre: Vec3, n1: Vec3, n2: Vec3, length: Float): List<Vec3> {
        val a = MoleculeBuilder.norm(n1 - centre)
        val b = MoleculeBuilder.norm(n2 - centre)
        val away = MoleculeBuilder.norm(a + b) * -1f
        val out = MoleculeBuilder.norm(MoleculeBuilder.cross(a, b))
        return listOf(centre + (away * 0.577f + out * 0.816f) * length, centre + (away * 0.577f - out * 0.816f) * length)
    }

    private fun peptide(): Reaction {
        val cast =
            Cast(
                "na" to "N", "ca" to "C", "c1" to "C", "o1" to "O", "oh" to "O", "ho" to "H", "na1" to "H", "na2" to "H", "ha1" to "H", "ha2" to "H",
                "nb" to "N", "cb" to "C", "c2" to "C", "o2" to "O", "ob" to "O", "hb" to "H", "nb1" to "H", "nb2" to "H", "hb1" to "H", "hb2" to "H",
            )
        // The backbone of the dipeptide, N–C–C–N–C–C, as a zig-zag facing the viewer.
        val z = MoleculeBuilder.zigzag(8, 1.47f).map { it + Vec3(-4.2f, -0.42f, 0f) }
        val p = z.subList(1, 7)
        fun away(i: Int) = MoleculeBuilder.norm(MoleculeBuilder.norm(z[i] - z[i + 1]) + MoleculeBuilder.norm(z[i + 2] - z[i + 1])) * -1f
        val na = twoH(p[0], z[0], p[1], 1.01f)
        val ha = twoH(p[1], p[0], p[2], C_H)
        val hb = twoH(p[4], p[3], p[5], C_H)
        val outward = MoleculeBuilder.norm(p[5] - p[4])
        fun turned(v: Vec3, degrees: Float) = Vec3(v.x * cos(rad(degrees)) - v.y * sin(rad(degrees)), v.x * sin(rad(degrees)) + v.y * cos(rad(degrees)), 0f)
        val ob = p[5] + turned(outward, -60f) * 1.34f
        val firstHalf =
            mapOf("na" to p[0], "ca" to p[1], "c1" to p[2], "o1" to p[2] + away(2) * 1.23f, "na1" to na[0], "na2" to na[1], "ha1" to ha[0], "ha2" to ha[1])
        val secondHalf =
            mapOf("nb" to p[3], "cb" to p[4], "c2" to p[5], "o2" to p[5] + turned(outward, 60f) * 1.21f, "ob" to ob, "hb" to ob + outward * O_H, "hb1" to hb[0], "hb2" to hb[1])
        // Before: the second glycine stands a little way off, and the first still has its –OH where the N will go.
        val off = Vec3(1.6f, 0.9f, 0f)
        val hydroxyl = p[2] + MoleculeBuilder.norm(p[3] - p[2]) * 1.34f
        val amine = twoH(p[3] + off, p[2], p[4] + off, 1.01f)
        val start =
            firstHalf + secondHalf.mapValues { it.value + off } +
                mapOf("oh" to hydroxyl, "ho" to hydroxyl + Vec3(0.576f, -0.768f, 0f), "nb1" to amine[0], "nb2" to amine[1])
        // The water leaves downwards, clear of the new bond.
        val water = p[2] + Vec3(0.2f, -2.9f, 0f)
        val done =
            firstHalf + secondHalf +
                mapOf("nb1" to p[3] + away(3) * 1.01f, "oh" to water, "ho" to water + Vec3(-0.76f, -0.59f, 0f), "nb2" to water + Vec3(0.76f, -0.59f, 0f))
        val fixed =
            listOf(
                bond("na", "ca"), bond("na", "na1"), bond("na", "na2"), bond("ca", "ha1"), bond("ca", "ha2"), bond("ca", "c1"), bond("c1", "o1", order = 2), bond("oh", "ho"),
                bond("nb", "cb"), bond("nb", "nb1"), bond("cb", "hb1"), bond("cb", "hb2"), bond("cb", "c2"), bond("c2", "o2", order = 2), bond("c2", "ob"), bond("ob", "hb"),
            )
        return reaction(
            "mech_peptide",
            listOf(Term(2, "C2H5NO2", "H2NCH2COOH")), listOf(Term(1, "C4H8N2O3", "H2NCH2CONHCH2COOH"), Term(1, "H2O")),
            null, null, listOf(ReactionType.CONDENSATION),
            listOf(
                step("两个甘氨酸分子", "Two glycine molecules",
                    "甘氨酸是最简单的氨基酸：一头是氨基（—NH₂），一头是羧基（—COOH）。左边这个出羧基，右边这个出氨基。",
                    "Glycine is the simplest amino acid: an amino group (–NH₂) at one end and a carboxyl group (–COOH) at the other. The left one offers its carboxyl group, the right one its amino group.",
                    cast.frame(start, fixed + bond("c1", "oh") + bond("nb", "nb2"))),
                step("氨基的氮去接羧基的碳", "The amino nitrogen reaches for the carboxyl carbon",
                    "氮上的孤电子对去和羧基的碳成键（金色虚线）；羧基上的 —OH 和氨基上的一个 H 准备离开（红色虚线）。",
                    "The lone pair on nitrogen bonds to the carboxyl carbon (gold dashes); the –OH of the carboxyl group and one H of the amino group get ready to leave (red dashes).",
                    cast.frame(start, fixed + bond("c1", "oh", mark = BondMark.BREAK) + bond("nb", "nb2", mark = BondMark.BREAK) + bond("c1", "nb", mark = BondMark.FORMING))),
                step("肽键和一分子水", "A peptide bond and a molecule of water",
                    "生成了 C—N 键（金色）：连着 C=O 的这个 C—N 键就是肽键。脱下来的 —OH 和 H 结合成一分子水。产物一头还有氨基、一头还有羧基，可以继续这样接下去：几十到几千个氨基酸连起来，就是蛋白质。",
                    "A C–N bond has formed (gold): this C–N bond next to C=O is the peptide bond. The –OH and the H that came off make a molecule of water. The product still has an amino group at one end and a carboxyl group at the other, so it can go on joining: tens to thousands of amino acids in a row are a protein.",
                    cast.frame(done, fixed + bond("c1", "nb", mark = BondMark.NEW) + bond("oh", "nb2", mark = BondMark.NEW))),
            ),
            L10n(
                "缩合反应：两个分子连在一起，同时脱去一个小分子（这里是水）。氨基酸之间这样反应叫成肽；二元酸和二元醇反复这样反应得到聚酯（涤纶），二元酸和二元胺得到聚酰胺（尼龙），这叫缩聚反应。和加聚不同，缩聚除了高分子还有小分子生成。",
                "Condensation: two molecules join and a small molecule (here water) is lost. Between amino acids this makes a peptide; a diacid and a diol doing it over and over give a polyester, a diacid and a diamine a polyamide (nylon): condensation polymerisation. Unlike addition polymerisation, it gives a small molecule as well as the polymer.",
            ),
            L10n(
                "没有可见的现象。这个反应自己进行得很慢：细胞里由核糖体按基因的顺序一个个接上去，实验室里要先把羧基活化。",
                "Nothing to see. Left to itself the reaction is very slow: in a cell the ribosome joins the amino acids one by one in the order the gene gives, and in the laboratory the carboxyl group has to be activated first.",
            ),
            both(pep("第四章第二节「蛋白质」", "Ch. 4 §2 (Proteins)"), clayden(10, "羰基上的亲核取代", "Nucleophilic substitution at the carbonyl group")),
            conditionSteps = emptySet(),
        )
    }

    // ---- Substitution at C=O: CH3COOC2H5 + OH⁻ → CH3COO⁻ + C2H5OH (ester hydrolysis in base, v1.35.0) ----

    private fun saponification(): Reaction {
        val cast =
            Cast(
                "c1" to "C", "o" to "O", "c2" to "C", "m1" to "H", "m2" to "H", "m3" to "H", "oe" to "O", "c3" to "C", "e1" to "H", "e2" to "H",
                "c4" to "C", "f1" to "H", "f2" to "H", "f3" to "H", "oh" to "O", "hh" to "H", tilt = VIEW_TILT, flip = true,
            )
        val acyl = listOf("m1", "m2", "m3")
        val c1 = Vec3.ZERO

        /** A direction [degrees] away from [from], in the plane of [from] and [towards]. */
        fun bent(from: Vec3, towards: Vec3, degrees: Float): Vec3 {
            val a = MoleculeBuilder.norm(from)
            val h = MoleculeBuilder.norm(towards - a * MoleculeBuilder.dot(towards, a))
            return a * cos(rad(degrees)) + h * sin(rad(degrees))
        }

        /** The –CH2–CH3 on the ester oxygen at [oe]: C–O–C bent 116° on the carbonyl-oxygen side, the chain zigzagging away. */
        fun ethyl(oe: Vec3): Map<String, Vec3> {
            val c3 = oe + bent(c1 - oe, X, 116f) * 1.45f
            val c4 = c3 + bent(oe - c3, c3 - c1, 109.5f) * 1.52f
            val hs = twoH(c3, oe, c4, C_H)
            return mapOf("oe" to oe, "c3" to c3, "c4" to c4, "e1" to hs[0], "e2" to hs[1]) + methyl(listOf("f1", "f2", "f3"), c4, c3)
        }
        // The ester group lies flat in the xz plane with C=O to the right; hydroxide comes down from +y.
        val flatC2 = Vec3(-0.5f, 0f, 0.866f) * 1.50f
        val ester = mapOf("c1" to c1, "o" to Vec3(1.21f, 0f, 0f), "c2" to flatC2) + methyl(acyl, flatC2, c1) + ethyl(Vec3(-0.5f, 0f, -0.866f) * 1.34f)
        fun hydroxide(o: Vec3) = mapOf("oh" to o, "hh" to o + Vec3(-0.317f, 0.948f, 0f) * O_H)
        val start = ester + hydroxide(Vec3(-0.4f, 3.1f, 0f))
        val near = ester + hydroxide(Vec3(-0.45f, 2.3f, 0f))
        // Tetrahedral carbon: O⁻ stays on +x, OH is the one on top, the ester oxygen and the methyl group go below.
        val around = tripod(X * -1f)
        val tetraC2 = around[2] * 1.54f
        val tetraOh = around[0] * 1.43f
        val tetra =
            mapOf("c1" to c1, "o" to Vec3(1.38f, 0f, 0f), "c2" to tetraC2, "oh" to tetraOh, "hh" to tetraOh + MoleculeBuilder.norm(around[0] + Vec3(-0.6f, 0.3f, 0f)) * O_H) +
                methyl(acyl, tetraC2, c1) + ethyl(around[1] * 1.43f)
        // What is left when the ethoxy group has gone is flat again.
        // The flat molecule faces the viewer (the picture is mirrored and tilted by VIEW_TILT); what leaves goes down, to the
        // right and towards the viewer, clear of the methyl group.
        val inPlane = MoleculeBuilder.norm(Vec3(0f, 0.819f, 0.574f))
        val away = MoleculeBuilder.norm(Vec3(0.50f, -0.36f, -0.80f))
        fun acid(carbonyl: Float, hydroxyl: Float, carbon: Float): Map<String, Vec3> {
            val c2 = Vec3(-0.5f, 0f, 0f) * carbon - inPlane * (0.866f * carbon)
            return mapOf("c1" to c1, "o" to Vec3(carbonyl, 0f, 0f), "oh" to Vec3(-0.5f, 0f, 0f) * hydroxyl + inPlane * (0.866f * hydroxyl), "c2" to c2) + methyl(acyl, c2, c1)
        }
        val goneOe = away * 2.9f
        val aceticAcid = acid(1.21f, 1.34f, 1.50f)
        val acidOh = aceticAcid.getValue("oh")
        val left = aceticAcid + ethyl(goneOe) + mapOf("hh" to acidOh + bent(c1 - acidOh, goneOe - acidOh, 110f) * 0.97f)
        val acetate = acid(1.26f, 1.26f, 1.52f)
        val farOe = away * 3.1f
        val done = acetate + ethyl(farOe) + mapOf("hh" to farOe + MoleculeBuilder.norm(acetate.getValue("oh") - farOe) * O_H)
        val base =
            listOf(
                bond("c1", "c2"), bond("c2", "m1"), bond("c2", "m2"), bond("c2", "m3"), bond("oe", "c3"), bond("c3", "c4"),
                bond("c3", "e1"), bond("c3", "e2"), bond("c4", "f1"), bond("c4", "f2"), bond("c4", "f3"),
            )
        return reaction(
            "mech_saponification",
            listOf(Term(1, "C4H8O2", "CH3COOC2H5"), Term(1, "OH", "OH⁻")), listOf(Term(1, "C2H3O2", "CH3COO⁻"), Term(1, "C2H6O", "C2H5OH")),
            L10n("NaOH 水溶液，加热", "aqueous NaOH, heat"), ConditionKind.HEAT, listOf(ReactionType.SUBSTITUTION),
            listOf(
                step("乙酸乙酯和氢氧根", "Ethyl acetate and hydroxide",
                    "酯基 —COO— 里，C=O 的电子偏向氧，羰基碳带一点正电。带负电的 OH⁻ 是亲核试剂，会来进攻这个碳。",
                    "In the ester group –COO– the electrons of C=O lean towards oxygen, so the carbonyl carbon is slightly positive. Negatively charged OH⁻ is a nucleophile and will attack that carbon.",
                    cast.frame(start, base + bond("c1", "o", order = 2) + bond("c1", "oe") + bond("oh", "hh"), charges = mapOf("oh" to -1), partial = mapOf("c1" to 1, "o" to -1))),
                step("OH⁻ 从酯基平面的上方进攻", "Hydroxide attacks from above the plane of the ester group",
                    "OH⁻ 用氧上的孤电子对接近羰基碳（金色虚线），C=O 的一对电子同时退到氧上（红色虚线）。它不是从背面把乙氧基顶走：平面的羰基碳上下两面都是敞开的，先加上去更容易。",
                    "Hydroxide brings a lone pair on its oxygen towards the carbonyl carbon (gold dashes) while one pair of the C=O electrons moves back onto oxygen (red dashes). It does not push the ethoxy group out from behind: a flat carbonyl carbon is open above and below, and adding to it first is easier.",
                    cast.frame(near, base + bond("c1", "o", order = 2, mark = BondMark.BREAK_ONE) + bond("c1", "oe") + bond("oh", "hh") + bond("oh", "c1", mark = BondMark.FORMING), charges = mapOf("oh" to -1))),
                step("四面体中间体", "The tetrahedral intermediate",
                    "新的 C—O 键形成。原来平面的羰基碳现在连着四个基团：CH₃、O⁻、OH 和 OC₂H₅，成了四面体；负电荷到了原来羰基的氧上。",
                    "The new C–O bond is made. The carbon that was flat now holds four groups, CH₃, O⁻, OH and OC₂H₅, and is tetrahedral; the negative charge is on what was the carbonyl oxygen.",
                    cast.frame(tetra, base + bond("c1", "o") + bond("c1", "oe") + bond("oh", "hh") + bond("oh", "c1", mark = BondMark.NEW), charges = mapOf("o" to -1))),
                step("C=O 重新形成，乙氧基离开", "C=O forms again and the ethoxy group leaves",
                    "氧上的一对电子回来重新形成 C=O，碳就得放开一个基团：C—OC₂H₅ 键断开，乙氧基带着这对电子离开，成为 C₂H₅O⁻。断的是羰基碳和氧之间的键，不是氧和乙基之间的键。这时得到的是乙酸。",
                    "A pair of electrons on oxygen comes back to re-form C=O, so the carbon must let one group go: the C–OC₂H₅ bond breaks and the ethoxy group leaves with that pair as C₂H₅O⁻. The bond that breaks is the one between the carbonyl carbon and oxygen, not the one between oxygen and the ethyl group. What is left is acetic acid.",
                    cast.frame(left, base + bond("c1", "o", order = 2) + bond("oh", "hh") + bond("oh", "c1", mark = BondMark.NEW), charges = mapOf("oe" to -1))),
                step("乙酸把 H⁺ 交给乙氧负离子", "Acetic acid hands H⁺ to ethoxide",
                    "乙酸的酸性比乙醇强得多，C₂H₅O⁻ 马上夺走乙酸的 H⁺：得到乙酸根和乙醇。乙酸根的负电荷由两个氧平均分担（两个 C—O 键一样长），它不再受亲核试剂进攻，所以酯在碱里的水解能进行到底。",
                    "Acetic acid is a far stronger acid than ethanol, so C₂H₅O⁻ takes its H⁺ at once: acetate and ethanol. The negative charge of acetate is shared equally by its two oxygens (the two C–O bonds are the same length) and it is no longer attacked by nucleophiles, which is why hydrolysis of an ester in base goes to completion.",
                    cast.frame(done, base + bond("c1", "o", order = 2) + bond("oh", "c1", mark = BondMark.NEW) + bond("oe", "hh", mark = BondMark.NEW), charges = mapOf("oh" to -1))),
            ),
            L10n(
                "酯的水解是羰基上的亲核取代，分两步走：先加成得到四面体中间体，再消去一个基团。在酸里它是可逆的（酯化反应的逆反应）；在碱里生成的羧酸变成羧酸根，反应不可逆。油脂在碱里的水解就是这个反应，产物是甘油和高级脂肪酸钠（肥皂），所以叫皂化反应。",
                "Hydrolysis of an ester is a nucleophilic substitution at the carbonyl group in two stages: addition to give a tetrahedral intermediate, then loss of one group. In acid it is reversible (esterification run backwards); in base the acid formed becomes a carboxylate and the reaction cannot go back. Hydrolysis of fats in base is this reaction: it gives glycerol and the sodium salts of fatty acids (soap), hence the name saponification.",
            ),
            L10n(
                "乙酸乙酯难溶于水，浮在 NaOH 溶液上面；水浴加热并振荡，油层逐渐变薄、消失，酯的香味也消失。",
                "Ethyl acetate barely dissolves in water and floats on the NaOH solution; warmed in a water bath and shaken, the oily layer thins and disappears, and so does the fruity smell.",
            ),
            both(pep("第三章第四节「羧酸 羧酸衍生物」", "Ch. 3 §4 (Carboxylic acids and their derivatives)"), clayden(10, "羰基上的亲核取代", "Nucleophilic substitution at the carbonyl group")),
            conditionSteps = setOf(1, 2, 3),
        )
    }

    // ---- Acid-catalysed esterification: CH3COOH + C2H5OH + H⁺ → CH3COOC2H5 + H3O⁺ (v1.35.0) ----------

    private fun esterificationMechanism(): Reaction {
        val cast =
            Cast(
                "c1" to "C", "o" to "O", "hp" to "H", "c2" to "C", "m1" to "H", "m2" to "H", "m3" to "H", "oh" to "O", "hh" to "H",
                "oe" to "O", "he" to "H", "c3" to "C", "e1" to "H", "e2" to "H", "c4" to "C", "f1" to "H", "f2" to "H", "f3" to "H", tilt = VIEW_TILT, flip = true,
            )
        val acyl = listOf("m1", "m2", "m3")
        val c1 = Vec3.ZERO
        val up = Vec3(0f, 1f, 0f)
        val left = X * -1f

        /** A direction [degrees] away from [from], in the plane of [from] and [towards]. */
        fun bent(from: Vec3, towards: Vec3, degrees: Float): Vec3 {
            val a = MoleculeBuilder.norm(from)
            val h = MoleculeBuilder.norm(towards - a * MoleculeBuilder.dot(towards, a))
            return a * cos(rad(degrees)) + h * sin(rad(degrees))
        }

        /** The –CH2–CH3 on the oxygen at [oe]: C–O–C bent 116° on the carbonyl-oxygen side, the chain zigzagging away. */
        fun ethyl(oe: Vec3): Map<String, Vec3> {
            val c3 = oe + bent(c1 - oe, X, 116f) * 1.45f
            val c4 = c3 + bent(oe - c3, c3 - c1, 109.5f) * 1.52f
            val hs = twoH(c3, oe, c4, C_H)
            return mapOf("oe" to oe, "c3" to c3, "c4" to c4, "e1" to hs[0], "e2" to hs[1]) + methyl(listOf("f1", "f2", "f3"), c4, c3)
        }

        /** The third bond of a pyramidal atom at [centre] that is already bonded to [n1] and [n2]. */
        fun third(centre: Vec3, n1: Vec3, n2: Vec3, length: Float): Vec3 {
            val a = MoleculeBuilder.norm(n1 - centre)
            val b = MoleculeBuilder.norm(n2 - centre)
            return centre + MoleculeBuilder.norm((a + b) * -0.55f + MoleculeBuilder.norm(MoleculeBuilder.cross(a, b)) * 0.83f) * length
        }
        fun onCarbonyl(o: Vec3, degrees: Float = 115f, length: Float = 0.98f) = o + bent(c1 - o, up, degrees) * length
        fun ethanol(oe: Vec3) = ethyl(oe) + mapOf("he" to oe + bent(c1 - oe, left, 108f) * O_H)
        // Acetic acid lies flat in the xz plane with C=O to the right; ethanol comes down from +y.
        val flatC2 = Vec3(-0.5f, 0f, 0.866f) * 1.50f
        val flatOh = Vec3(-0.5f, 0f, -0.866f) * 1.34f
        val acid = mapOf("c1" to c1, "c2" to flatC2, "oh" to flatOh, "hh" to flatOh + bent(c1 - flatOh, left, 110f) * 0.97f) + methyl(acyl, flatC2, c1)
        val start = acid + mapOf("o" to Vec3(1.21f, 0f, 0f), "hp" to Vec3(2.6f, 1.5f, 0f)) + ethanol(Vec3(-0.5f, 3.3f, 0f))
        val protonatedO = Vec3(1.27f, 0f, 0f)
        val near = acid + mapOf("o" to protonatedO, "hp" to onCarbonyl(protonatedO)) + ethanol(Vec3(-0.5f, 2.35f, 0f))
        // Tetrahedral carbon: the old carbonyl oxygen stays on +x, ethanol's oxygen is the one on top, the acid's own
        // OH and the methyl group go below.
        val around = tripod(left)
        val tetraC2 = around[2] * 1.54f
        val tetraO = Vec3(1.40f, 0f, 0f)
        val skeleton = mapOf("c1" to c1, "c2" to tetraC2, "o" to tetraO, "hp" to onCarbonyl(tetraO, 110f, 0.97f)) + methyl(acyl, tetraC2, c1)
        val oxoniumOe = around[0] * 1.50f
        val oxoniumEthyl = ethyl(oxoniumOe)
        val tetraOh = around[1] * 1.43f
        val tetra =
            skeleton + oxoniumEthyl +
                mapOf("oh" to tetraOh, "hh" to tetraOh + bent(c1 - tetraOh, left, 109f) * 0.97f, "he" to third(oxoniumOe, c1, oxoniumEthyl.getValue("c3"), 0.98f))
        val waterToBe = around[1] * 1.50f
        val onWater = tripod(waterToBe - c1)
        val moved = skeleton + ethyl(around[0] * 1.43f) + mapOf("oh" to waterToBe, "hh" to waterToBe + onWater[0] * 0.98f, "he" to waterToBe + onWater[1] * 0.98f)
        // What is left when water has gone is flat again.
        // The flat molecule faces the viewer (the picture is mirrored and tilted by VIEW_TILT); what leaves goes down, to the
        // right and towards the viewer, clear of the methyl group.
        val inPlane = MoleculeBuilder.norm(Vec3(0f, 0.819f, 0.574f))
        val away = MoleculeBuilder.norm(Vec3(0.50f, -0.36f, -0.80f))
        fun ester(carbonyl: Float, alkoxy: Float): Map<String, Vec3> {
            val c2 = Vec3(-0.5f, 0f, 0f) * 1.50f - inPlane * (0.866f * 1.50f)
            return mapOf("c1" to c1, "o" to Vec3(carbonyl, 0f, 0f), "c2" to c2) + methyl(acyl, c2, c1) + ethyl(Vec3(-0.5f, 0f, 0f) * alkoxy + inPlane * (0.866f * alkoxy))
        }
        val goneWater = away * 3.0f
        val goneH = tripod(goneWater - c1)
        val protonatedEster = ester(1.27f, 1.30f)
        val gone = protonatedEster + mapOf("hp" to onCarbonyl(protonatedEster.getValue("o")), "oh" to goneWater, "hh" to goneWater + goneH[0] * O_H, "he" to goneWater + goneH[1] * O_H)
        val hydronium = away * 3.2f
        val hydroniumH = tripod(hydronium - c1)
        val done = ester(1.21f, 1.34f) + mapOf("oh" to hydronium, "hh" to hydronium + hydroniumH[0] * O_H, "he" to hydronium + hydroniumH[1] * O_H, "hp" to hydronium + hydroniumH[2] * 0.98f)
        val base =
            listOf(
                bond("c1", "c2"), bond("c2", "m1"), bond("c2", "m2"), bond("c2", "m3"), bond("oe", "c3"), bond("c3", "c4"),
                bond("c3", "e1"), bond("c3", "e2"), bond("c4", "f1"), bond("c4", "f2"), bond("c4", "f3"), bond("oh", "hh"),
            )
        return reaction(
            "mech_esterification",
            listOf(Term(1, "C2H4O2", "CH3COOH"), Term(1, "C2H6O", "C2H5OH"), Term(1, "H", "H⁺")), listOf(Term(1, "C4H8O2", "CH3COOC2H5"), Term(1, "H3O", "H₃O⁺")),
            L10n("浓硫酸，加热", "conc. H₂SO₄, heat"), ConditionKind.HEAT, listOf(ReactionType.ESTERIFICATION, ReactionType.SUBSTITUTION),
            listOf(
                step("乙酸、乙醇和 H⁺", "Acetic acid, ethanol and H⁺",
                    "浓硫酸给出 H⁺，它是催化剂。乙醇的氧有孤电子对，但乙醇是很弱的亲核试剂，直接进攻羧基的碳太慢；羰基的氧也有孤电子对，会先接上 H⁺。",
                    "Concentrated sulfuric acid supplies H⁺, the catalyst. The oxygen of ethanol has lone pairs, but ethanol is a very weak nucleophile and attacks the carboxyl carbon too slowly on its own; the carbonyl oxygen has lone pairs too and takes the H⁺ first.",
                    cast.frame(start, base + bond("c1", "o", order = 2) + bond("c1", "oh") + bond("oe", "he"), charges = mapOf("hp" to 1), partial = mapOf("c1" to 1, "o" to -1))),
                step("羰基氧接上 H⁺，乙醇来进攻", "The carbonyl oxygen takes H⁺ and ethanol attacks",
                    "接上 H⁺ 以后，羰基的碳更缺电子。乙醇用氧上的孤电子对从羧基平面的上方接近它（金色虚线），C=O 的一对电子同时退到氧上（红色虚线）。",
                    "With H⁺ on its oxygen, the carbonyl carbon is still poorer in electrons. Ethanol brings a lone pair on its oxygen towards it from above the plane of the carboxyl group (gold dashes) while one pair of the C=O electrons moves back onto oxygen (red dashes).",
                    cast.frame(near, base + bond("c1", "o", order = 2, mark = BondMark.BREAK_ONE) + bond("c1", "oh") + bond("oe", "he") + bond("o", "hp", mark = BondMark.NEW) + bond("oe", "c1", mark = BondMark.FORMING), charges = mapOf("o" to 1))),
                step("四面体中间体", "The tetrahedral intermediate",
                    "新的 C—O 键形成，碳连着四个基团：CH₃、两个 OH 和乙醇来的氧。这个氧现在有三个键，带正电，它上面的 H 很容易离开（红色虚线）。",
                    "The new C–O bond is made and the carbon holds four groups: CH₃, two OH and the oxygen that came with ethanol. That oxygen now has three bonds and a positive charge, and its H leaves easily (red dashes).",
                    cast.frame(tetra, base + bond("c1", "o") + bond("c1", "oh") + bond("oe", "he", mark = BondMark.BREAK) + bond("o", "hp") + bond("oe", "c1", mark = BondMark.NEW), charges = mapOf("oe" to 1))),
                step("H⁺ 换到乙酸原来的羟基上", "H⁺ moves to the acid's own hydroxyl group",
                    "H⁺ 从乙醇来的氧转到乙酸原来的 —OH 上，这个氧变成 —OH₂⁺。水分子是很好的离去基团，C—OH₂ 键就要断开（红色虚线）。",
                    "H⁺ passes from ethanol's oxygen to the –OH the acid had from the start, which becomes –OH₂⁺. A water molecule leaves easily, and the C–OH₂ bond is about to break (red dashes).",
                    cast.frame(moved, base + bond("c1", "o") + bond("c1", "oh", mark = BondMark.BREAK) + bond("oh", "he", mark = BondMark.NEW) + bond("o", "hp") + bond("oe", "c1", mark = BondMark.NEW), charges = mapOf("oh" to 1))),
                step("水离开，C=O 重新形成", "Water leaves and C=O forms again",
                    "氧上的一对电子回来重新形成 C=O，水带着成键电子离开。离开的水里，氧来自乙酸的羟基，一个 H 来自乙醇的羟基：这就是「酸脱羟基，醇脱氢」。",
                    "A pair of electrons on oxygen comes back to re-form C=O and water leaves with the bonding pair. In that water the oxygen comes from the acid's hydroxyl group and one H from the alcohol's: the acid loses OH, the alcohol loses H.",
                    cast.frame(gone, base + bond("c1", "o", order = 2) + bond("oh", "he", mark = BondMark.NEW) + bond("o", "hp", mark = BondMark.BREAK) + bond("oe", "c1", mark = BondMark.NEW), charges = mapOf("o" to 1))),
                step("交出 H⁺：乙酸乙酯", "H⁺ is handed back: ethyl acetate",
                    "羰基氧上的 H⁺ 交给水，得到乙酸乙酯和 H₃O⁺。H⁺ 开头用掉一个、最后还回一个，所以它是催化剂。每一步都可逆，整个反应也可逆。",
                    "The H⁺ on the carbonyl oxygen passes to water: ethyl acetate and H₃O⁺. One H⁺ is used at the start and one is given back at the end, which is what makes it a catalyst. Every step can run backwards, and so can the whole reaction.",
                    cast.frame(done, base + bond("c1", "o", order = 2) + bond("oh", "he", mark = BondMark.NEW) + bond("oh", "hp", mark = BondMark.NEW) + bond("oe", "c1", mark = BondMark.NEW), charges = mapOf("oh" to 1))),
            ),
            L10n(
                "酯化反应是羰基上的亲核取代：先加成得到四面体中间体，再消去水。用含 ¹⁸O 的乙醇做实验，¹⁸O 全部留在酯里、不在水里，证明断的是羧酸的 C—OH 键和醇的 O—H 键。反应可逆；浓硫酸既是催化剂又吸水，吸走水使平衡向生成酯的方向移动。",
                "Esterification is a nucleophilic substitution at the carbonyl group: addition to give a tetrahedral intermediate, then loss of water. With ethanol labelled with ¹⁸O, all the ¹⁸O ends up in the ester and none in the water, which shows that the bonds broken are the acid's C–OH and the alcohol's O–H. The reaction is reversible; concentrated sulfuric acid is the catalyst and also takes up water, which shifts the equilibrium towards the ester.",
            ),
            L10n(
                "把蒸气导到饱和碳酸钠溶液的液面上，液面上得到一层无色、有香味的油状液体，这就是乙酸乙酯。",
                "The vapour is led onto the surface of saturated sodium carbonate solution, where a colourless, fragrant, oily layer collects: ethyl acetate.",
            ),
            both(pep("第三章第四节「羧酸 羧酸衍生物」", "Ch. 3 §4 (Carboxylic acids and their derivatives)"), clayden(10, "羰基上的亲核取代", "Nucleophilic substitution at the carbonyl group")),
            conditionSteps = setOf(1, 2, 3, 4),
        )
    }

    // ---- Aldol addition: 2 CH3CHO → CH3CH(OH)CH2CHO, with OH⁻ as the catalyst (v1.36.0) ---------------

    private fun aldol(): Reaction {
        val cast =
            Cast(
                "ca1" to "C", "oa" to "O", "ha" to "H", "ca2" to "C", "a1" to "H", "a2" to "H", "a3" to "H",
                "cb1" to "C", "ob" to "O", "hb" to "H", "cb2" to "C", "b1" to "H", "b2" to "H", "b3" to "H", "ox" to "O", "hx" to "H", tilt = VIEW_TILT,
            )
        val cb1 = Vec3.ZERO
        val up = Vec3(0f, 1f, 0f)

        /** [v] turned by [degrees] in the xy plane. */
        fun turned(v: Vec3, degrees: Float) = Vec3(v.x * cos(rad(degrees)) - v.y * sin(rad(degrees)), v.x * sin(rad(degrees)) + v.y * cos(rad(degrees)), 0f)

        // The aldehyde that is attacked lies flat in the xz plane with C=O to the right, like the one in the cyanohydrin picture.
        val flatMethyl = Vec3(-0.5f, 0f, 0.866f) * 1.50f
        val attacked = mapOf("cb1" to cb1, "ob" to Vec3(1.21f, 0f, 0f), "cb2" to flatMethyl, "hb" to Vec3(-0.5f, 0f, -0.866f) * 1.10f) + methyl(listOf("b1", "b2", "b3"), flatMethyl, cb1)

        /** The other aldehyde without the α-hydrogen that goes: its α-carbon at [alpha], its carbonyl carbon along [towards]. Second: where that hydrogen points. */
        fun donor(alpha: Vec3, towards: Vec3 = Vec3(-0.866f, 0.5f, 0f)): Pair<Map<String, Vec3>, Vec3> {
            val carbonyl = alpha + towards * 1.50f
            val hs = tripod(alpha - carbonyl, 180f)
            return mapOf(
                "ca2" to alpha, "ca1" to carbonyl, "oa" to carbonyl + turned(towards * -1f, 120f) * 1.21f, "ha" to carbonyl + turned(towards * -1f, -120f) * 1.10f,
                "a2" to alpha + hs[1] * C_H, "a3" to alpha + hs[2] * C_H,
            ) to hs[0]
        }
        fun hydroxide(o: Vec3, lean: Vec3 = Vec3(-0.8f, -0.6f, 0f)) = mapOf("ox" to o, "hx" to o + MoleculeBuilder.norm(lean) * O_H)
        fun water(o: Vec3, first: Vec3, second: Vec3) = mapOf("ox" to o, "hx" to o + MoleculeBuilder.norm(first) * O_H, "a1" to o + MoleculeBuilder.norm(second) * O_H)

        val far = Vec3(-2.3f, 2.7f, 0f)
        val (apart, down) = donor(far)
        val start = attacked + apart + mapOf("a1" to far + down * C_H) + hydroxide(far + down * 3.1f)
        val taking = attacked + apart + mapOf("a1" to far + down * 1.28f) + hydroxide(far + down * 2.55f)
        val over = Vec3(-0.45f, 2.45f, 0f)
        val attack = attacked + donor(over).first + water(Vec3(-3.0f, -2.3f, 1.7f), Vec3(-0.8f, -0.6f, 0f), Vec3(0.3f, 0.9f, 0.3f))
        // Tetrahedral carbon: O stays on +x, the new C–C bond is the one on top, the methyl group comes forward, H goes back.
        val around = tripod(X * -1f)
        val tetraMethyl = around[2] * 1.54f
        val joined = mapOf("cb1" to cb1, "cb2" to tetraMethyl, "hb" to around[1] * 1.10f) + methyl(listOf("b1", "b2", "b3"), tetraMethyl, cb1) + donor(around[0] * 1.54f, X * -1f).first
        val beside = MoleculeBuilder.norm(Vec3(0.34f, -0.9f, 0.27f))
        val alkoxideO = Vec3(1.40f, 0f, 0f)
        val waterO = alkoxideO + beside * 2.7f
        val alkoxide = joined + mapOf("ob" to alkoxideO) + water(waterO, Vec3(0.8f, -0.6f, 0f), alkoxideO - waterO)
        val hydroxylO = Vec3(1.43f, 0f, 0f)
        val leftO = hydroxylO + beside * 2.75f
        val done = joined + mapOf("ob" to hydroxylO, "a1" to hydroxylO + beside * 0.97f) + hydroxide(leftO, Vec3(0.8f, -0.6f, 0f))
        val base =
            listOf(
                bond("cb1", "cb2"), bond("cb1", "hb"), bond("cb2", "b1"), bond("cb2", "b2"), bond("cb2", "b3"),
                bond("ca1", "ca2"), bond("ca1", "oa", order = 2), bond("ca1", "ha"), bond("ca2", "a2"), bond("ca2", "a3"), bond("ox", "hx"),
            )
        return reaction(
            "mech_aldol",
            listOf(Term(2, "C2H4O", "CH3CHO"), Term(1, "OH", "OH⁻")), listOf(Term(1, "C4H8O2", "CH3CH(OH)CH2CHO"), Term(1, "OH", "OH⁻")),
            L10n("稀 NaOH 溶液", "dilute NaOH"), ConditionKind.NOTE, listOf(ReactionType.ADDITION),
            listOf(
                step("两个乙醛分子和 OH⁻", "Two acetaldehyde molecules and OH⁻",
                    "醛基旁边那个碳叫 α-碳。羰基把电子拉向自己，所以 α-碳上的氢（α-H）比一般 C—H 键上的氢活泼，能被碱夺走。",
                    "The carbon next to the aldehyde group is the α-carbon. The carbonyl group pulls electrons towards itself, so the hydrogens on the α-carbon (α-H) are more reactive than those of an ordinary C–H bond and a base can take one.",
                    cast.frame(start, base + bond("cb1", "ob", order = 2) + bond("ca2", "a1"), charges = mapOf("ox" to -1))),
                step("OH⁻ 夺走一个 α-H", "Hydroxide takes one α-H",
                    "OH⁻ 的氧去接 α-H（金色虚线），C—H 键就要断开（红色虚线），成键的一对电子留在碳上。",
                    "The oxygen of OH⁻ reaches for an α-H (gold dashes); the C–H bond is about to break (red dashes) and its pair of electrons stays on the carbon.",
                    cast.frame(taking, base + bond("cb1", "ob", order = 2) + bond("ca2", "a1", mark = BondMark.BREAK) + bond("ox", "a1", mark = BondMark.FORMING), charges = mapOf("ox" to -1))),
                step("带负电的碳进攻另一个乙醛", "The negative carbon attacks the other acetaldehyde",
                    "得到一分子水和一个带负电的粒子（烯醇负离子）。它的负电荷由 α-碳和羰基的氧分担，这里画成落在碳上的那种写法。这个碳用孤电子对从上方进攻另一个乙醛的羰基碳（金色虚线），那里 C=O 的一对电子退到氧上（红色虚线）。",
                    "This gives a water molecule and a negatively charged particle, the enolate. Its charge is shared by the α-carbon and the carbonyl oxygen; it is drawn here in the form with the charge on carbon. That carbon attacks the carbonyl carbon of the other acetaldehyde from above with its lone pair (gold dashes), while a pair of that C=O moves back onto oxygen (red dashes).",
                    cast.frame(attack, base + bond("cb1", "ob", order = 2, mark = BondMark.BREAK_ONE) + bond("ox", "a1", mark = BondMark.NEW) + bond("ca2", "cb1", mark = BondMark.FORMING), charges = mapOf("ca2" to -1))),
                step("新的 C—C 键形成", "The new C–C bond is made",
                    "两个分子连成了四个碳的链。被进攻的羰基碳从平面三角形变成四面体，它的氧只剩一个键、带负电，会从水里取回一个 H⁺（红色虚线是水里就要断开的 O—H 键）。",
                    "The two molecules are now one chain of four carbons. The carbonyl carbon that was attacked has gone from flat to tetrahedral; its oxygen is left with one bond and a negative charge and will take an H⁺ back from water (the red dashes are the O–H bond of water about to break).",
                    cast.frame(alkoxide, base + bond("cb1", "ob") + bond("ox", "a1", mark = BondMark.BREAK) + bond("ca2", "cb1", mark = BondMark.NEW), charges = mapOf("ob" to -1))),
                step("氧接上 H⁺：3-羟基丁醛", "Oxygen takes H⁺: 3-hydroxybutanal",
                    "带负电的氧从水里接上 H⁺，成为羟基；OH⁻ 又回来了，所以它只是催化剂。产物一头是羟基、一头是醛基，叫 β-羟基醛。",
                    "The negative oxygen takes H⁺ from water and becomes a hydroxyl group; OH⁻ is back, so it was only the catalyst. The product has a hydroxyl group at one end and an aldehyde group at the other: a β-hydroxy aldehyde.",
                    cast.frame(done, base + bond("cb1", "ob") + bond("ob", "a1", mark = BondMark.NEW) + bond("ca2", "cb1", mark = BondMark.NEW), charges = mapOf("ox" to -1))),
            ),
            L10n(
                "羟醛缩合的第一步（加成）：有 α-H 的醛在稀碱作用下，一个分子的 α-碳加到另一个分子的羰基碳上，生成 β-羟基醛，碳链增长一倍。加热时 β-羟基醛容易脱去一分子水，生成碳碳双键和醛基相连的 2-丁烯醛。这是有机合成里增长碳链的重要方法。",
                "The first stage of the aldol condensation, the addition: with dilute base, the α-carbon of one aldehyde molecule that has an α-H adds to the carbonyl carbon of another, giving a β-hydroxy aldehyde and doubling the chain. On heating the β-hydroxy aldehyde readily loses water to give but-2-enal, with a C=C bond next to the aldehyde group. It is one of the main ways of building carbon chains in synthesis.",
            ),
            L10n(
                "没有明显的现象。3-羟基丁醛是无色黏稠的液体；加热脱水后得到的 2-丁烯醛有刺激性气味。",
                "Nothing obvious to see. 3-Hydroxybutanal is a colourless, viscous liquid; the but-2-enal formed when it is heated and loses water has a pungent smell.",
            ),
            both(pep("第三章第五节「有机合成」", "Ch. 3 §5 (Organic synthesis)"), clayden(26, "烯醇负离子和羰基化合物的反应：羟醛反应和克莱森反应", "Reactions of enolates with carbonyl compounds: the aldol and Claisen reactions")),
            conditionSteps = setOf(1, 2, 3),
        )
    }

    // ---- Electrophilic aromatic substitution: C6H6 + NO2⁺ → C6H5NO2 + H⁺ (nitration, v1.37.0) --------

    private fun nitrobenzene(): Reaction {
        val cast =
            Cast(
                "r0" to "C", "r1" to "C", "r2" to "C", "r3" to "C", "r4" to "C", "r5" to "C",
                "q0" to "H", "q1" to "H", "q2" to "H", "q3" to "H", "q4" to "H", "q5" to "H", "n" to "N", "o1" to "O", "o2" to "O",
            )
        // The ring is tilted back so that both its face and what comes down onto it can be seen (as in the bromination).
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
        // NO2⁺ is linear, O=N=O, and comes down flat over the carbon.
        fun nitronium(nitrogen: Vec3) = mapOf("n" to nitrogen, "o1" to nitrogen + u * 1.15f, "o2" to nitrogen - u * 1.15f)
        val start = benzene + nitronium(r0 + n * 3.0f)
        val near = benzene + nitronium(r0 + n * 2.35f)
        val up = out * 0.578f + n * 0.816f
        val down = out * 0.578f - n * 0.816f
        val side = MoleculeBuilder.norm(MoleculeBuilder.cross(up, v))
        val onRing = r0 + up * 1.48f
        val sigma =
            benzene + mapOf(
                "n" to onRing, "o1" to onRing + MoleculeBuilder.norm(up * 0.5f - side * 0.866f) * 1.22f, "o2" to onRing + MoleculeBuilder.norm(up * 0.5f + side * 0.866f) * 1.22f,
                "q0" to r0 + down * 1.10f,
            )
        // In nitrobenzene the nitro group lies in the plane of the ring.
        val inRing = r0 + out * 1.47f
        val done =
            benzene + mapOf(
                "n" to inRing, "o1" to inRing + MoleculeBuilder.norm(out * 0.5f + v * 0.866f) * 1.22f, "o2" to inRing + MoleculeBuilder.norm(out * 0.5f - v * 0.866f) * 1.22f,
                // H⁺ leaves downwards, far enough to stand clear of the nitro group and of the ring's own hydrogens on screen.
                "q0" to r0 + down * 3.6f,
            )
        val ch = (1 until 6).map { bond("r$it", "q$it") }
        val aromatic = (0 until 6).map { k -> bond("r$k", "r${(k + 1) % 6}", order = if (k % 2 == 0) 2 else 1) }
        // In the σ complex r0 is tetrahedral: r0–r1 and r5–r0 are single, r2=r3 and r4=r5 stay double, r1 carries the charge.
        val open = aromatic.mark("r0", "r1", BondMark.NONE, order = 1)
        // The nitro group is drawn the usual way: N⁺ with one N=O and one N–O⁻.
        val nitro = listOf(bond("n", "o1", order = 2), bond("n", "o2"))
        return reaction(
            "mech_nitrobenzene",
            listOf(Term(1, "C6H6"), Term(1, "NO2", "NO₂⁺")), listOf(Term(1, "C6H5NO2"), Term(1, "H", "H⁺")),
            L10n("浓硫酸，50～60 ℃ 水浴", "conc. H₂SO₄, water bath at 50–60 °C"), ConditionKind.HEAT, listOf(ReactionType.SUBSTITUTION),
            listOf(
                step("苯和 NO₂⁺", "Benzene and NO₂⁺",
                    "浓硝酸本身进攻不了稳定的苯环。浓硫酸比硝酸酸性更强，逼着硝酸脱去一分子水，剩下 NO₂⁺：直线形，氮上带正电，是很强的亲电试剂。",
                    "Concentrated nitric acid alone cannot attack the stable benzene ring. Sulfuric acid is the stronger acid and forces nitric acid to lose a molecule of water, which leaves NO₂⁺: linear, with a positive nitrogen, a very strong electrophile.",
                    cast.frame(start, aromatic + ch + bond("r0", "q0") + bond("n", "o1", order = 2) + bond("n", "o2", order = 2), charges = mapOf("n" to 1))),
                step("苯环的一对电子去接氮", "A pair of the ring's electrons reaches for nitrogen",
                    "苯环用一对 π 电子进攻带正电的氮（金色虚线）；氮接受这对电子的同时，一个 N=O 的一对电子退到氧上（红色虚线）。",
                    "The ring attacks the positive nitrogen with a pair of its π electrons (gold dashes); as nitrogen accepts them, a pair of one N=O moves back onto oxygen (red dashes).",
                    cast.frame(near, aromatic.mark("r0", "r1", BondMark.BREAK_ONE) + ch + bond("r0", "q0") + bond("n", "o1", order = 2) + bond("n", "o2", order = 2, mark = BondMark.BREAK_ONE) + bond("r0", "n", mark = BondMark.FORMING), charges = mapOf("n" to 1))),
                step("中间体：环上少了一对电子", "The intermediate: a ring one pair short",
                    "硝基接到一个碳上，这个碳同时连着 H 和 NO₂，变成四面体，不再属于共轭的环。环上剩 4 个电子、带一个正电荷，分散在邻位和对位 3 个碳上（图里只标了一个）。这个碳上的 C—H 键就要断开（红色虚线）。",
                    "The nitro group has bonded to one carbon, which now holds both H and NO₂, is tetrahedral and no longer part of the conjugated ring. Four electrons and one positive charge remain in the ring, spread over the two ortho and the para carbons (only one is marked). The C–H bond of that carbon is about to break (red dashes).",
                    cast.frame(sigma, open + ch + nitro + bond("r0", "q0", mark = BondMark.BREAK) + bond("r0", "n", mark = BondMark.NEW), charges = mapOf("r1" to 1, "n" to 1, "o2" to -1))),
                step("丢掉 H⁺：硝基苯", "H⁺ is lost: nitrobenzene",
                    "溶液里的 HSO₄⁻ 或水把这个碳上的 H⁺ 带走，C—H 键的电子回到环里，6 个电子的稳定结构又回来了。硝基转到和苯环同一个平面上。苯环上一个 H 换成了 —NO₂，是取代反应。",
                    "HSO₄⁻ or water in the solution takes the H⁺ from that carbon, the electrons of the C–H bond return to the ring and the stable six-electron system is back. The nitro group turns into the plane of the ring. One H of the ring has been replaced by –NO₂: a substitution.",
                    cast.frame(done, aromatic + ch + nitro + bond("r0", "n", mark = BondMark.NEW), charges = mapOf("n" to 1, "o2" to -1, "q0" to 1))),
            ),
            L10n(
                "苯的硝化和溴代是同一种反应（芳香亲电取代），只是亲电试剂换成了 NO₂⁺。浓硫酸在这里是催化剂，也吸收生成的水。硝基里氮带正电、一个氧带负电，两个 N—O 键其实一样长，负电荷由两个氧分担。温度超过 60 ℃ 会生成二硝基苯等副产物，所以用水浴控温。",
                "Nitration of benzene is the same kind of reaction as its bromination (electrophilic aromatic substitution) with NO₂⁺ as the electrophile. Sulfuric acid is the catalyst here and also takes up the water formed. In a nitro group nitrogen is positive and one oxygen negative; the two N–O bonds are really the same length and the negative charge is shared by both oxygens. Above 60 °C by-products such as dinitrobenzene form, hence the water bath.",
            ),
            L10n(
                "把反应后的混合物倒进水里，烧杯底部沉下淡黄色的油状液体：硝基苯。纯的硝基苯无色，有苦杏仁气味，密度比水大，有毒。",
                "Poured into water, the mixture leaves a pale yellow oil at the bottom of the beaker: nitrobenzene. Pure nitrobenzene is colourless, smells of bitter almonds, is denser than water and is poisonous.",
            ),
            both(pep("第二章第三节「芳香烃」", "Ch. 2 §3 (Aromatic hydrocarbons)"), clayden(21, "芳香亲电取代", "Electrophilic aromatic substitution")),
            conditionSteps = setOf(1, 2),
        )
    }

    // ---- Aldol condensation, second stage: CH3CH(OH)CH2CHO + OH⁻ → CH3CH=CHCHO + H2O + OH⁻ (v1.40.0) ----

    private fun aldolDehydration(): Reaction {
        // The carbon chain zigzags in the xy plane, facing the viewer; a small tilt brings the H that is taken (below, in
        // front) and the OH that leaves (above, behind) clear of the chain on screen.
        val cast =
            Cast(
                "c1" to "C", "o1" to "O", "h1" to "H", "c2" to "C", "a1" to "H", "a2" to "H", "c3" to "C", "b1" to "H", "o3" to "O", "h3" to "H",
                "c4" to "C", "m1" to "H", "m2" to "H", "m3" to "H", "ox" to "O", "hx" to "H", tilt = 20f,
            )
        fun turned(v: Vec3, degrees: Float) = Vec3(v.x * cos(rad(degrees)) - v.y * sin(rad(degrees)), v.x * sin(rad(degrees)) + v.y * cos(rad(degrees)), 0f)
        fun front(pair: List<Vec3>) = if (pair[0].z > pair[1].z) pair[0] else pair[1]
        fun back(pair: List<Vec3>) = if (pair[0].z > pair[1].z) pair[1] else pair[0]
        val c1 = Vec3(1.95f, 0.38f, 0f)
        val c2 = Vec3(0.65f, -0.37f, 0f)
        val c3 = Vec3(-0.65f, 0.38f, 0f)
        val c4 = Vec3(-1.95f, -0.37f, 0f)
        val along = MoleculeBuilder.norm(c2 - c1)
        val aldehyde = mapOf("c1" to c1, "c2" to c2, "o1" to c1 + turned(along, -120f) * 1.21f, "h1" to c1 + turned(along, 120f) * 1.10f)
        val below = twoH(c2, c1, c3, C_H)
        val above = twoH(c3, c2, c4, C_H)
        val taken = front(below)
        val reach = MoleculeBuilder.norm(taken - c2)
        val hydroxyl = c3 + MoleculeBuilder.norm(back(above) - c3) * 1.43f
        val leaving = MoleculeBuilder.norm(Vec3(-0.5f, 0.6f, -0.6f)) * O_H
        val aldol =
            aldehyde + mapOf("c3" to c3, "c4" to c4, "a2" to back(below), "b1" to front(above), "o3" to hydroxyl, "h3" to hydroxyl + leaving) +
                methyl(listOf("m1", "m2", "m3"), c4, c3)
        val lean = MoleculeBuilder.norm(Vec3(0.6f, -0.7f, 0.4f)) * O_H
        fun hydroxide(o: Vec3) = mapOf("ox" to o, "hx" to o + lean)
        val waterO = c2 + reach * 3.3f + Vec3(0.9f, -0.6f, 0f)
        val water = mapOf("ox" to waterO, "hx" to waterO + lean, "a1" to waterO + MoleculeBuilder.norm(Vec3(-0.9f, 0.1f, 0.4f)) * O_H)
        val start = aldol + mapOf("a1" to taken) + hydroxide(c2 + reach * 3.2f)
        val taking = aldol + mapOf("a1" to c2 + reach * 1.28f) + hydroxide(c2 + reach * 2.55f)
        val enolate = aldol + water
        // But-2-enal: C2=C3 is a double bond (1.34 Å), and what is on those two carbons lies in the plane of the chain.
        val closer = MoleculeBuilder.norm(c2 - c3) * 0.16f
        val d3 = c3 + closer
        val d4 = c4 + closer
        val goneO = c3 + Vec3(-0.4f, 2.3f, -1.7f)
        val done =
            aldehyde + water + methyl(listOf("m1", "m2", "m3"), d4, d3) +
                mapOf(
                    "c3" to d3, "c4" to d4,
                    "a2" to c2 + MoleculeBuilder.norm((MoleculeBuilder.norm(c1 - c2) + MoleculeBuilder.norm(d3 - c2)) * -1f) * C_H,
                    "b1" to d3 + MoleculeBuilder.norm((MoleculeBuilder.norm(c2 - d3) + MoleculeBuilder.norm(d4 - d3)) * -1f) * C_H,
                    "o3" to goneO, "h3" to goneO + leaving,
                )
        val base =
            listOf(
                bond("c1", "c2"), bond("c3", "c4"), bond("c1", "o1", order = 2), bond("c1", "h1"), bond("c4", "m1"), bond("c4", "m2"), bond("c4", "m3"),
                bond("c2", "a2"), bond("c3", "b1"), bond("o3", "h3"), bond("ox", "hx"),
            )
        return reaction(
            "mech_aldol_dehydration",
            listOf(Term(1, "C4H8O2", "CH3CH(OH)CH2CHO"), Term(1, "OH", "OH⁻")), listOf(Term(1, "C4H6O", "CH3CH=CHCHO"), Term(1, "H2O"), Term(1, "OH", "OH⁻")),
            L10n("稀 NaOH 溶液，加热", "dilute NaOH, heat"), ConditionKind.HEAT, listOf(ReactionType.ELIMINATION),
            listOf(
                step("3-羟基丁醛和 OH⁻", "3-Hydroxybutanal and OH⁻",
                    "羟醛加成的产物里，醛基旁边的 α-碳上还有氢，隔壁的碳上连着羟基。加热时它会再脱去一分子水。",
                    "In the product of the aldol addition the α-carbon next to the aldehyde group still has hydrogens, and the carbon beside it holds a hydroxyl group. On heating it goes on to lose a molecule of water.",
                    cast.frame(start, base + bond("c2", "c3") + bond("c2", "a1") + bond("c3", "o3"), charges = mapOf("ox" to -1))),
                step("OH⁻ 先夺走一个 α-H", "Hydroxide first takes an α-H",
                    "和加成那一步一样，OH⁻ 的氧去接 α-H（金色虚线），C—H 键就要断开（红色虚线）。",
                    "As in the addition, the oxygen of OH⁻ reaches for an α-H (gold dashes) and the C–H bond is about to break (red dashes).",
                    cast.frame(taking, base + bond("c2", "c3") + bond("c2", "a1", mark = BondMark.BREAK) + bond("ox", "a1", mark = BondMark.FORMING) + bond("c3", "o3"), charges = mapOf("ox" to -1))),
                step("负电荷把隔壁的 OH⁻ 挤走", "The negative charge pushes out the OH⁻ next door",
                    "得到水和带负电的中间体（这里画成负电荷在 α-碳上）。α-碳上的这对电子转去和隔壁的碳形成第二个键，那个碳就得放开羟基：C—OH 键就要断开（红色虚线）。先脱 H、后脱 OH，和卤代烃那种一步完成的消去不一样。",
                    "This gives water and a negatively charged intermediate (drawn here with the charge on the α-carbon). That pair of electrons turns to make a second bond to the carbon next door, which must then let go of its hydroxyl group: the C–OH bond is about to break (red dashes). H goes first and OH afterwards, unlike the one-step elimination of a haloalkane.",
                    cast.frame(enolate, base + bond("c2", "c3") + bond("ox", "a1", mark = BondMark.NEW) + bond("c3", "o3", mark = BondMark.BREAK), charges = mapOf("c2" to -1))),
                step("生成碳碳双键：2-丁烯醛", "The C=C bond is made: but-2-enal",
                    "新的 C=C 双键和 C=O 双键只隔一个单键，电子可以在四个原子上连成一片（共轭），所以这个产物比较稳定，脱水容易发生。OH⁻ 又回来了，它仍然只是催化剂。",
                    "The new C=C double bond is one single bond away from the C=O double bond, so their electrons can spread over four atoms (conjugation); the product is stabilised by this and the dehydration goes easily. OH⁻ is back again: still only the catalyst.",
                    cast.frame(done, base + bond("c2", "c3", order = 2, mark = BondMark.NEW) + bond("ox", "a1", mark = BondMark.NEW), charges = mapOf("o3" to -1))),
            ),
            L10n(
                "羟醛缩合的第二步（消去）：β-羟基醛受热脱水，生成 α,β-不饱和醛。加成和脱水合起来，两个乙醛变成一个 2-丁烯醛和一分子水，这才叫「缩合」。工业上用这个办法由乙醛制 2-丁烯醛，再加氢得到正丁醇。",
                "The second stage of the aldol condensation, the elimination: a β-hydroxy aldehyde loses water on heating and gives an α,β-unsaturated aldehyde. Addition and dehydration together turn two acetaldehyde molecules into one but-2-enal and one water, which is what makes it a condensation. Industry uses it to make but-2-enal from acetaldehyde and, by hydrogenation, butan-1-ol.",
            ),
            L10n(
                "没有明显的现象。生成的 2-丁烯醛是无色液体，有刺激性气味。",
                "Nothing obvious to see. The but-2-enal formed is a colourless liquid with a pungent smell.",
            ),
            both(pep("第三章第五节「有机合成」", "Ch. 3 §5 (Organic synthesis)"), clayden(26, "烯醇负离子和羰基化合物的反应：羟醛反应和克莱森反应", "Reactions of enolates with carbonyl compounds: the aldol and Claisen reactions")),
            conditionSteps = setOf(1, 2),
        )
    }

    // ---- Friedel–Crafts alkylation: C6H6 + (CH3)2CHCl + AlCl3 → C6H5CH(CH3)2 + HCl + AlCl3 (v1.103.0) ----

    /**
     * The example of the textbook's figure: benzene and 2-chloropropane give isopropylbenzene (cumene). Every statement
     * is from McMurry §16.3, its text and Figure 16.8 (read 2026-12-12). AlCl3 is drawn as atoms, not as a label: the
     * figure has it take the chloride (AlCl4⁻) and give it back with the proton (HCl + AlCl3).
     */
    private fun friedelCrafts(): Reaction {
        val methylA = listOf("a1", "a2", "a3")
        val methylB = listOf("b1", "b2", "b3")
        val chlorides = listOf("x1", "x2", "x3")
        val cast =
            Cast(
                "r0" to "C", "r1" to "C", "r2" to "C", "r3" to "C", "r4" to "C", "r5" to "C",
                "q0" to "H", "q1" to "H", "q2" to "H", "q3" to "H", "q4" to "H", "q5" to "H",
                "c2" to "C", "h2" to "H", "ca" to "C", "a1" to "H", "a2" to "H", "a3" to "H", "cb" to "C", "b1" to "H", "b2" to "H", "b3" to "H",
                "cl" to "Cl", "al" to "Al", "x1" to "Cl", "x2" to "Cl", "x3" to "Cl",
            )
        // The ring is tilted back as in the bromination, and sits low and to the right: the chloride, AlCl3 and later
        // HCl need the room on the left (u points left: laid out to the right at first, AlCl3 stood in front of the
        // card's text on the emulator). The picture is the same on both sides of the plane through u and n.
        val n = Vec3(0f, 0.766f, 0.643f)
        val u = X * -1f
        val v = MoleculeBuilder.cross(n, u)
        fun spoke(k: Int) = u * cos(rad(60f * k)) + v * sin(rad(60f * k))
        val centre = u * -2.6f + n * -1.9f
        val ring = (0 until 6).associate { k -> "r$k" to centre + spoke(k) * 1.39f }
        val hydrogens = (0 until 6).associate { k -> "q$k" to centre + spoke(k) * 2.48f }
        val benzene = ring + hydrogens
        val r0 = ring.getValue("r0")
        val out = spoke(0)
        val up = out * 0.578f + n * 0.816f
        val down = out * 0.578f - n * 0.816f

        /**
         * The isopropyl group on [c2]: its H along [inPlane] and a methyl group on either side of the picture's plane.
         * With an [axis] the carbon is tetrahedral and its fourth bond points along −axis; without one it is flat (the cation).
         */
        fun isopropyl(c2: Vec3, axis: Vec3?, inPlane: Vec3, cc: Float, phaseA: Float, phaseB: Float): Map<String, Vec3> {
            val lean = if (axis == null) Vec3.ZERO else axis * AXIAL
            val spread = if (axis == null) 1f else RADIAL
            val ca = c2 + (lean + (inPlane * -0.5f + v * 0.866f) * spread) * cc
            val cb = c2 + (lean + (inPlane * -0.5f - v * 0.866f) * spread) * cc
            return mapOf("c2" to c2, "h2" to c2 + (lean + inPlane * spread) * C_H, "ca" to ca, "cb" to cb) + methyl(methylA, ca, c2, phaseA) + methyl(methylB, cb, c2, phaseB)
        }

        fun aluminium(al: Vec3, directions: List<Vec3>, length: Float) = mapOf("al" to al) + chlorides.mapIndexed { i, id -> id to al + directions[i] * length }.toMap()
        // 2-Chloropropane waits above the ring carbon with its chlorine pointing out along u, at AlCl3.
        val away = MoleculeBuilder.norm(u * 0.97f + n * 0.26f)
        val acrossAway = u * -0.26f + n * 0.97f
        val high = r0 + n * 3.7f

        fun chloride(gap: Float, toAluminium: Float, pyramid: Float) =
            benzene + isopropyl(high, away * -1f, acrossAway * -1f, 1.53f, 0f, 0f) + mapOf("cl" to high + away * gap) +
                aluminium(high + away * (gap + toAluminium), flat(away).map { MoleculeBuilder.norm(it + away * pyramid) }, 2.07f)
        val start = chloride(1.79f, 3.0f, 0f)
        val grab = chloride(2.15f, 2.5f, 0.2f)
        val ions = benzene + isopropyl(high, null, acrossAway * -1f, 1.50f, 0f, 0f) + mapOf("cl" to high + away * 3.0f) + aluminium(high + away * 5.13f, tripod(away, 90f), 2.13f)
        // The flat cation turns its face to the ring and comes down on r0; AlCl4⁻ waits further along u.
        val low = r0 + n * 2.5f
        val anion = u * 4.0f + n * 0.5f
        val toAnion = MoleculeBuilder.norm(anion - low)
        val attack = benzene + isopropyl(low, null, u * -1f, 1.50f, 45f, 0f) + mapOf("cl" to anion - toAnion * 2.13f) + aluminium(anion, tripod(toAnion), 2.13f)
        // σ complex: r0 is tetrahedral, the isopropyl group above the ring and H below; a chlorine of AlCl4⁻ reaches for that H.
        val leaving = MoleculeBuilder.norm(u * 0.95f - n * 0.3f)
        val sigmaH = r0 + down * 1.10f
        val sigmaCl = sigmaH + leaving * 1.9f
        val letGo = MoleculeBuilder.norm(u * 0.74f + n * 0.2f)
        val sigma =
            benzene + isopropyl(r0 + up * 1.55f, up, u * -0.816f + n * 0.578f, 1.53f, 75f, 75f) + mapOf("q0" to sigmaH, "cl" to sigmaCl) +
                aluminium(sigmaCl + letGo * 2.35f, tripod(letGo, 30f), 2.13f)
        // Isopropylbenzene: the new carbon lies in the plane of the ring. HCl leaves under the ring, AlCl3 is free again.
        // (Along `down` at first: on the emulator HCl then stood among the lower methyl group's hydrogens, at 3.6 and at 4.3.
        // Then straight under the ring, 3.3 along −n: the viewer looks a little down on the Volume, and its H fell on a ring
        // hydrogen, QA q20-1. Now below the ring's near edge.)
        val goneH = r0 + Vec3(1.1f, -3.15f, 0.4f)
        val done =
            benzene + isopropyl(r0 + out * 1.51f, out, n, 1.53f, 0f, 45f) + mapOf("q0" to goneH, "cl" to goneH - out * 1.27f) +
                aluminium(u * 3.6f + n * -1.2f, flat(MoleculeBuilder.norm(u * 0.7f + n * 0.7f)), 2.07f)
        val aromatic = (0 until 6).map { k -> bond("r$k", "r${(k + 1) % 6}", order = if (k % 2 == 0) 2 else 1) }
        // In the σ complex r0–r1 and r5–r0 are single, r2=r3 and r4=r5 stay double, r1 carries the charge.
        val open = aromatic.mark("r0", "r1", BondMark.NONE, order = 1)
        val still =
            (1 until 6).map { bond("r$it", "q$it") } + listOf(bond("c2", "h2"), bond("c2", "ca"), bond("c2", "cb")) +
                methylA.map { bond("ca", it) } + methylB.map { bond("cb", it) } + chlorides.map { bond("al", it) }
        return reaction(
            "mech_friedel_crafts",
            listOf(Term(1, "C6H6"), Term(1, "C3H7Cl", "(CH3)2CHCl"), Term(1, "AlCl3")),
            listOf(Term(1, "C9H12", "C6H5CH(CH3)2"), Term(1, "HCl"), Term(1, "AlCl3")),
            null, null, listOf(ReactionType.SUBSTITUTION),
            listOf(
                step("苯、2-氯丙烷和 AlCl₃", "Benzene, 2-chloropropane and AlCl₃",
                    "傅–克烷基化把一个烷基接到苯环上：让芳香化合物和氯代烷在 AlCl₃ 存在下反应。这里是教材图里的例子，苯和 2-氯丙烷。环的上方是 2-氯丙烷，左上方带 3 个氯的是 AlCl₃。",
                    "A Friedel–Crafts alkylation puts an alkyl group on a benzene ring: an aromatic compound is treated with an alkyl chloride in the presence of AlCl₃. This is the example of the textbook's figure, benzene and 2-chloropropane. 2-Chloropropane is above the ring; the molecule with three chlorines at the upper left is AlCl₃.",
                    cast.frame(start, aromatic + still + bond("r0", "q0") + bond("c2", "cl"))),
                step("AlCl₃ 拉走氯", "AlCl₃ pulls the chlorine away",
                    "AlCl₃ 是催化剂：它帮助氯代烷解离出碳正离子，和 FeBr₃ 在溴代反应里把 Br₂ 极化是同一个道理。红色虚线是就要断开的 C—Cl 键，金色虚线是正在形成的 Al—Cl 键。",
                    "AlCl₃ is the catalyst: it helps the alkyl halide to give a carbocation, much as FeBr₃ polarises Br₂ in the bromination. Red dashes are the C–Cl bond about to break, gold dashes the Al–Cl bond being made.",
                    cast.frame(grab, aromatic + still + bond("r0", "q0") + bond("c2", "cl", mark = BondMark.BREAK) + bond("al", "cl", mark = BondMark.FORMING))),
                step("碳正离子和 AlCl₄⁻", "A carbocation and AlCl₄⁻",
                    "氯连到了铝上，成为 AlCl₄⁻。剩下的是异丙基碳正离子，中间的碳带正电：它就是这个反应的亲电试剂。",
                    "The chlorine is now on aluminium, as AlCl₄⁻. What is left is the isopropyl carbocation, positive on its middle carbon: the electrophile of this reaction.",
                    cast.frame(ions, aromatic + still + bond("r0", "q0") + bond("al", "cl", mark = BondMark.NEW), charges = mapOf("c2" to 1, "al" to -1))),
                step("苯环的一对电子去接碳正离子", "A pair of the ring's electrons attacks the carbocation",
                    "苯环的一对电子进攻碳正离子，形成 C—C 键（金色虚线）；环上一个双键里的一对电子被用掉（红色虚线）。",
                    "An electron pair from the aromatic ring attacks the carbocation and forms a C–C bond (gold dashes); a pair of one of the ring's double bonds is used up (red dashes).",
                    cast.frame(attack, aromatic.mark("r0", "r1", BondMark.BREAK_ONE) + still + bond("r0", "q0") + bond("al", "cl") + bond("r0", "c2", mark = BondMark.FORMING), charges = mapOf("c2" to 1, "al" to -1))),
                step("新的碳正离子中间体", "A new carbocation intermediate",
                    "C—C 键形成后，得到一个新的碳正离子中间体：正电荷到了环上（图里标在相邻的碳上）。AlCl₄⁻ 靠近连着异丙基的那个碳上的 H：金色虚线是正在形成的 H—Cl 键，红色虚线是就要断开的 C—H 键和 Al—Cl 键。",
                    "With the C–C bond made there is a new carbocation intermediate: the positive charge is now in the ring (marked here on the next carbon). AlCl₄⁻ comes up to the H on the carbon that holds the isopropyl group: gold dashes are the H–Cl bond being made, red dashes the C–H and Al–Cl bonds about to break.",
                    cast.frame(
                        sigma,
                        open + still + bond("r0", "c2", mark = BondMark.NEW) + bond("r0", "q0", mark = BondMark.BREAK) + bond("al", "cl", mark = BondMark.BREAK) + bond("q0", "cl", mark = BondMark.FORMING),
                        charges = mapOf("r1" to 1, "al" to -1),
                    )),
                step("失去质子：异丙苯", "The proton is lost: isopropylbenzene",
                    "失去这个质子，就得到中性的烷基化产物异丙苯（又叫枯烯）。H 和氯一起成为 HCl，AlCl₃ 又回到原来的样子。",
                    "Loss of the proton gives the neutral alkylated product, isopropylbenzene (cumene). The H leaves with the chlorine as HCl, and AlCl₃ is back as it started.",
                    cast.frame(done, aromatic + still + bond("r0", "c2", mark = BondMark.NEW) + bond("q0", "cl", mark = BondMark.NEW))),
            ),
            L10n(
                "这个反应以 1877 年发现它的 Charles Friedel 和 James Crafts 命名，是实验室里往苯环上接烷基的常用方法。它有几个限制：只有卤代烷能用，芳基卤和乙烯基卤不反应，因为它们的碳正离子能量太高，生成不了；环上已经连着强吸电子基（比如羰基）或者能被质子化的碱性氨基时，反应不发生；碳正离子有时会重排，用伯卤代烷时尤其明显：苯和 1-氯丁烷在 0 ℃ 反应，重排的（仲丁基）产物和没有重排的（丁基）产物大约是 2 : 1。",
                "The reaction is named after Charles Friedel and James Crafts, who found it in 1877, and is a much-used laboratory way of putting an alkyl group on a benzene ring. It has limits. Only alkyl halides work: aryl and vinylic halides do not react, because their carbocations are too high in energy to form. It fails on a ring that carries a strongly electron-withdrawing group such as a carbonyl, or a basic amino group that can be protonated. And the carbocation sometimes rearranges, particularly when it comes from a primary alkyl halide: benzene and 1-chlorobutane at 0 °C give about 2 : 1 rearranged (sec-butyl) to unrearranged (butyl) product.",
            ),
            L10n(
                "反应常常停不在只取代一次：第一个烷基接上以后，第二次取代更容易。苯和等物质的量的 2-氯-2-甲基丙烷反应，主要产物是对二叔丁基苯，另有少量叔丁基苯和没有反应的苯。只有用大大过量的苯，才能高产率地得到只取代一次的产物。",
                "The reaction is often hard to stop after one substitution: once the first alkyl group is on the ring, a second substitution is easier. Benzene with one mole equivalent of 2-chloro-2-methylpropane gives mainly p-di-tert-butylbenzene, with small amounts of tert-butylbenzene and unreacted benzene. Only a large excess of benzene gives a high yield of the product substituted once.",
            ),
            openstax("16.3", "Alkylation and Acylation of Aromatic Rings: The Friedel–Crafts Reaction"),
            conditionSteps = emptySet(),
        )
    }

    // ---- Halogenation of an alkene through a bromonium ion: C5H8 + Br2 → C5H8Br2 (v1.103.0) ----

    /**
     * Cyclopentene and bromine give only trans-1,2-dibromocyclopentane, the example the textbook uses to show the anti
     * stereochemistry. Every statement is from McMurry §8.2 (read 2026-12-12).
     */
    private fun bromonium(): Reaction {
        val cast =
            Cast(
                "c1" to "C", "c2" to "C", "c3" to "C", "c4" to "C", "c5" to "C", "h1" to "H", "h2" to "H",
                "h3a" to "H", "h3b" to "H", "h4a" to "H", "h4b" to "H", "h5a" to "H", "h5b" to "H", "b1" to "Br", "b2" to "Br",
                tilt = VIEW_TILT,
            )
        // The ring lies flat in the xz plane with C1–C2 at the front, as in the textbook's drawing: Br2 comes from
        // below, the bromide later from above. Everything is drawn a little high, to leave Br2 room below the ring.
        val up = Vec3(0f, 1f, 0f)
        val front = 1.0f
        val lift = 1.2f

        fun outward(p: Vec3, a: Vec3, b: Vec3) = MoleculeBuilder.norm((MoleculeBuilder.norm(a - p) + MoleculeBuilder.norm(b - p)) * -1f)

        /** The five carbons; [half] is half the C1–C2 distance (0.67 for C=C, more once it is a single bond). */
        fun carbons(half: Float) =
            mapOf(
                "c1" to Vec3(-half, lift, front), "c2" to Vec3(half, lift, front),
                "c3" to Vec3(1.236f, lift, front - 1.40f), "c4" to Vec3(0f, lift, front - 2.32f), "c5" to Vec3(-1.236f, lift, front - 1.40f),
            )

        fun out1(c: Map<String, Vec3>) = outward(c.getValue("c1"), c.getValue("c2"), c.getValue("c5"))

        fun out2(c: Map<String, Vec3>) = outward(c.getValue("c2"), c.getValue("c1"), c.getValue("c3"))

        /** The eight H; [tip1] and [tip2] say how far the H of C1 and of C2 leans up (+) or down (−) out of the ring's plane. */
        fun hydrogens(c: Map<String, Vec3>, tip1: Float, tip2: Float): Map<String, Vec3> {
            fun pair(carbon: String, a: String, b: String, above: String, below: String): Map<String, Vec3> {
                val e = outward(c.getValue(carbon), c.getValue(a), c.getValue(b))
                return mapOf(above to c.getValue(carbon) + (e * 0.577f + up * 0.816f) * C_H, below to c.getValue(carbon) + (e * 0.577f - up * 0.816f) * C_H)
            }
            return pair("c3", "c2", "c4", "h3a", "h3b") + pair("c4", "c3", "c5", "h4a", "h4b") + pair("c5", "c1", "c4", "h5a", "h5b") +
                mapOf(
                    "h1" to c.getValue("c1") + MoleculeBuilder.norm(out1(c) + up * tip1) * C_H,
                    "h2" to c.getValue("c2") + MoleculeBuilder.norm(out2(c) + up * tip2) * C_H,
                )
        }

        fun picture(half: Float, tip1: Float, tip2: Float, bromines: (Map<String, Vec3>) -> Pair<Vec3, Vec3>): Map<String, Vec3> {
            val c = carbons(half)
            val (b1, b2) = bromines(c)
            return c + hydrogens(c, tip1, tip2) + mapOf("b1" to b1, "b2" to b2)
        }

        fun under(x: Float, y: Float) = Vec3(x, lift + y, front)
        val start = picture(0.67f, 0f, 0f) { under(0f, -3.1f) to under(0f, -5.38f) }
        val near = picture(0.67f, 0.15f, 0.15f) { under(0f, -2.4f) to under(0f, -4.9f) }
        // Bromonium ion: a three-membered ring under C1–C2; the two H lean up, away from it. Br⁻ drifts off to the right.
        val onium = picture(0.74f, 0.45f, 0.45f) { under(0f, -1.82f) to Vec3(3.3f, lift - 1.6f, 1.4f) }
        // Br⁻ comes down on C2 from above; the bromine below lets go of C2 and stays on C1.
        val attack = picture(0.74f, 0.45f, 0f) { c -> under(-0.45f, -1.85f) to c.getValue("c2") + MoleculeBuilder.norm(out2(c) * 0.35f + up) * 2.45f }
        val done = picture(0.77f, 1.414f, -1.414f) { c -> c.getValue("c1") + (out1(c) * 0.577f - up * 0.816f) * 1.95f to c.getValue("c2") + (out2(c) * 0.577f + up * 0.816f) * 1.95f }
        val still =
            listOf(
                bond("c2", "c3"), bond("c3", "c4"), bond("c4", "c5"), bond("c5", "c1"), bond("c1", "h1"), bond("c2", "h2"),
                bond("c3", "h3a"), bond("c3", "h3b"), bond("c4", "h4a"), bond("c4", "h4b"), bond("c5", "h5a"), bond("c5", "h5b"),
            )
        return reaction(
            "mech_bromonium",
            listOf(Term(1, "C5H8"), Term(1, "Br2")), listOf(Term(1, "C5H8Br2")),
            null, null, listOf(ReactionType.ADDITION),
            listOf(
                step("环戊烯和溴", "Cyclopentene and bromine",
                    "溴和氯能很快地加到烯烃上，生成 1,2-二卤代物，这叫卤化。这里是溴加到环戊烯上：五元环平放着，双键在靠前的一边，Br₂ 在环的下方。",
                    "Bromine and chlorine add rapidly to alkenes to give 1,2-dihalides: halogenation. Here bromine adds to cyclopentene: the five-membered ring lies flat with its double bond at the front, and Br₂ is below the ring.",
                    cast.frame(start, still + bond("c1", "c2", order = 2) + bond("b1", "b2"))),
                step("烯烃和 Br₂ 作用，Br⁻ 同时离开", "The alkene meets Br₂ as Br⁻ leaves",
                    "溴鎓离子是一步生成的：烯烃和 Br₂ 作用，Br⁻ 同时离开。金色虚线是近处那个溴和两个双键碳之间正在形成的键，红色虚线是就要断开的 Br—Br 键和双键里的一个键。",
                    "The bromonium ion forms in a single step: the alkene interacts with Br₂ and Br⁻ is lost at the same time. Gold dashes are the bonds being made between the nearer bromine and the two alkene carbons, red dashes the Br–Br bond and the one bond of the double bond that are about to break.",
                    cast.frame(near, still + bond("c1", "c2", order = 2, mark = BondMark.BREAK_ONE) + bond("b1", "b2", mark = BondMark.BREAK) + bond("c1", "b1", mark = BondMark.FORMING) + bond("c2", "b1", mark = BondMark.FORMING))),
                step("中间体：溴鎓离子", "The intermediate: a bromonium ion",
                    "中间体不是碳正离子，而是溴鎓离子：溴同时连着两个碳，带正电。这是 George Kimball 和 Irving Roberts 在 1937 年为了解释这个反应的立体化学提出来的。个头大的溴原子把环的下面这一侧挡住了。",
                    "The intermediate is not a carbocation but a bromonium ion: a positively charged bromine bonded to both carbons. George Kimball and Irving Roberts proposed it in 1937 to explain the stereochemistry of this reaction. The large bromine atom shields the lower side of the ring.",
                    cast.frame(onium, still + bond("c1", "c2") + bond("c1", "b1", mark = BondMark.NEW) + bond("c2", "b1", mark = BondMark.NEW), charges = mapOf("b1" to 1, "b2" to -1))),
                step("Br⁻ 只能从另一面进攻", "Bromide can attack only from the other side",
                    "下面被溴挡着，Br⁻ 只能从相反的、没被挡住的上面一侧进攻（金色虚线）；被进攻的碳和下面那个溴之间的键断开（红色虚线）。",
                    "With the lower side shielded, Br⁻ can attack only from the opposite, open side, from above (gold dashes); the bond between the carbon it attacks and the bromine below breaks (red dashes).",
                    cast.frame(attack, still + bond("c1", "c2") + bond("c1", "b1", mark = BondMark.NEW) + bond("c2", "b1", mark = BondMark.BREAK) + bond("c2", "b2", mark = BondMark.FORMING), charges = mapOf("b1" to 1, "b2" to -1))),
                step("反式-1,2-二溴环戊烷", "trans-1,2-Dibromocyclopentane",
                    "两个溴一个在环的下面，一个在环的上面：这是反式产物。两个溴原子分别从双键的两个面加上去，这种加成方式叫反式（anti）加成。",
                    "One bromine is below the ring and one above it: the trans product. The two bromine atoms have come from opposite faces of the double bond, which is called anti stereochemistry.",
                    cast.frame(done, still + bond("c1", "c2") + bond("c1", "b1", mark = BondMark.NEW) + bond("c2", "b2", mark = BondMark.NEW))),
            ),
            L10n(
                "如果中间体是平面的碳正离子，环戊烯应该得到顺式和反式的混合物，所以简单的碳正离子机理解释不了这个反应的立体化学；溴鎓离子可以。后来 George Olah 在液态 SO₂ 里制得了稳定的环状溴鎓离子溶液并做了研究，溴鎓离子确实存在。氯的加成类似，中间体是氯鎓离子。氟太活泼，在实验室里难以控制；碘和大多数烯烃不反应。每年全世界合成近 5000 万吨 1,2-二氯乙烷，很多是用 Cl₂ 加到乙烯上得到的，它是溶剂，也是制造聚氯乙烯（PVC）的原料。",
                "If the intermediate were a planar carbocation, cyclopentene should give a mixture of cis and trans products, so a simple carbocation mechanism does not account for the stereochemistry; a bromonium ion does. Later George Olah prepared and studied stable solutions of cyclic bromonium ions in liquid SO₂: they do exist. Chlorine adds in the same way, through a chloronium ion. Fluorine is too reactive to control in the laboratory, and iodine does not react with most alkenes. Nearly 50 million tons of 1,2-dichloroethane are made in the world each year, much of it by adding Cl₂ to ethylene; it is a solvent and the starting material for poly(vinyl chloride), PVC.",
            ),
            L10n(
                "用环戊烯做这个反应，只生成反式-1,2-二溴环戊烷，没有顺式的。",
                "With cyclopentene the reaction gives only trans-1,2-dibromocyclopentane; the cis isomer is not formed.",
            ),
            openstax("8.2", "Halogenation of Alkenes: Addition of X2"),
            conditionSteps = emptySet(),
        )
    }

    // ---- Reduction of an aldehyde by hydride: C4H8O + H⁻ + H3O⁺ → C4H10O + H2O (v1.103.0) ----

    /**
     * Butanal gives 1-butanol, the textbook's example (NaBH4 in ethanol, then H3O⁺). The reagent is drawn the way the
     * textbook's drawing has it, as a hydride ion with its pair of electrons. Every statement is from McMurry §17.4
     * (read 2026-12-12). H3O⁺ waits at the lower right, bonded to nothing else, until the addition is over.
     */
    private fun hydrideReduction(): Reaction {
        val cast =
            Cast(
                "c1" to "C", "o" to "O", "hc" to "H", "hy" to "H", "c2" to "C", "h2a" to "H", "h2b" to "H", "c3" to "C", "h3a" to "H", "h3b" to "H",
                "c4" to "C", "h4a" to "H", "h4b" to "H", "h4c" to "H", "ow" to "O", "w1" to "H", "w2" to "H", "w3" to "H",
                tilt = VIEW_TILT,
            )
        // Laid out like the cyanohydrin: C=O in the xz plane, O to the right, the hydride coming down from +y. The
        // carbon chain zigzags away to the left in the same plane.
        val up = Vec3(0f, 1f, 0f)
        val shift = Vec3(0.9f, 0.6f, -0.9f)

        fun placed(positions: Map<String, Vec3>) = positions.mapValues { (_, p) -> p + shift }

        /** Butanal without the incoming H. [flat]: the carbonyl carbon is still trigonal; otherwise it is tetrahedral, its fourth bond pointing up. */
        fun chain(flat: Boolean): Map<String, Vec3> {
            val c1 = Vec3.ZERO
            val o = if (flat) X * 1.21f else Vec3(0.943f, -0.333f, 0f) * 1.43f
            val c2 = if (flat) Vec3(-0.5f, 0f, 0.866f) * 1.50f else Vec3(-0.471f, -0.333f, 0.816f) * 1.52f
            val hc = if (flat) Vec3(-0.5f, 0f, -0.866f) * 1.10f else Vec3(-0.471f, -0.333f, -0.816f) * 1.10f
            val c3 = c2 + Vec3(-0.990f, 0f, -0.139f) * 1.53f
            val c4 = c3 + Vec3(-0.5f, 0f, 0.866f) * 1.53f

            fun pair(c: Vec3, a: Vec3, b: Vec3, first: String, second: String): Map<String, Vec3> {
                val e = MoleculeBuilder.norm((MoleculeBuilder.norm(a - c) + MoleculeBuilder.norm(b - c)) * -1f)
                val s = MoleculeBuilder.norm(MoleculeBuilder.cross(a - c, b - c))
                return mapOf(first to c + (e * 0.577f + s * 0.816f) * C_H, second to c + (e * 0.577f - s * 0.816f) * C_H)
            }
            return mapOf("c1" to c1, "o" to o, "hc" to hc, "c2" to c2, "c3" to c3, "c4" to c4) +
                pair(c2, c1, c3, "h2a", "h2b") + pair(c3, c2, c4, "h3a", "h3b") + methyl(listOf("h4a", "h4b", "h4c"), c4, c3)
        }

        // From the alkoxide oxygen to the H it takes, and on to the water's oxygen: straight down, so that C–O–H is bent.
        val toWater = MoleculeBuilder.norm(Vec3(0.1f, -0.995f, 0f))

        fun hydronium(ow: Vec3, w1: Vec3) =
            mapOf("ow" to ow, "w1" to w1, "w2" to ow + Vec3(0.471f, -0.333f, 0.816f) * 0.98f, "w3" to ow + Vec3(0.471f, -0.333f, -0.816f) * 0.98f)
        val wait = Vec3(2.3f, -3.6f, 0.4f)
        val waiting = hydronium(wait, wait + up * 0.98f)
        val aldehyde = chain(true)
        val alkoxide = chain(false)
        val oxygen = alkoxide.getValue("o")
        val start = placed(aldehyde + mapOf("hy" to up * 3.4f) + waiting)
        val near = placed(aldehyde + mapOf("hy" to up * 2.1f) + waiting)
        val oxide = placed(alkoxide + mapOf("hy" to up * 1.10f) + waiting)
        val proton = placed(alkoxide + mapOf("hy" to up * 1.10f) + hydronium(oxygen + toWater * 2.75f, oxygen + toWater * 1.6f))
        val done = placed(alkoxide + mapOf("hy" to up * 1.10f) + hydronium(oxygen + toWater * 3.16f, oxygen + toWater * 0.96f))
        val still =
            listOf(
                bond("c1", "hc"), bond("c1", "c2"), bond("c2", "c3"), bond("c3", "c4"), bond("c2", "h2a"), bond("c2", "h2b"), bond("c3", "h3a"), bond("c3", "h3b"),
                bond("c4", "h4a"), bond("c4", "h4b"), bond("c4", "h4c"), bond("ow", "w2"), bond("ow", "w3"),
            )
        return reaction(
            "mech_hydride_reduction",
            listOf(Term(1, "C4H8O", "CH3CH2CH2CHO"), Term(1, "H", "H⁻"), Term(1, "H3O", "H3O⁺")), listOf(Term(1, "C4H10O", "CH3CH2CH2CH2OH"), Term(1, "H2O")),
            L10n("① NaBH₄，乙醇 ② H₃O⁺", "1. NaBH₄, ethanol; 2. H₃O⁺"), ConditionKind.NOTE, listOf(ReactionType.ADDITION),
            listOf(
                step("丁醛、H⁻ 和 H₃O⁺", "Butanal, H⁻ and H₃O⁺",
                    "还原羰基化合物是制备醇最通用的方法：给 C=O 加上氢，就得到醇。醛还原得到伯醇。这里画的醛是教材里的例子丁醛。实验室里通常用硼氢化钠 NaBH₄，因为它安全、好操作。这里按教材的画法，把加上去的氢画成一个带着一对电子的氢负离子 H⁻（在上方）。右下方的 H₃O⁺ 是第二步才加进去的。",
                    "Reducing a carbonyl compound is the most general way of making an alcohol: hydrogen is added to C=O. An aldehyde gives a primary alcohol. The aldehyde drawn is the textbook's example, butanal. In the laboratory sodium borohydride, NaBH₄, is the usual choice because it is safe and easy to handle. As in the textbook's drawing, the hydrogen that adds is shown as a hydride ion, H⁻, with its pair of electrons (above). The H₃O⁺ at the lower right is added only in the second step.",
                    cast.frame(start, still + bond("c1", "o", order = 2) + bond("ow", "w1"), charges = mapOf("hy" to -1, "ow" to 1))),
                step("氢负离子进攻羰基碳", "The hydride ion attacks the carbonyl carbon",
                    "羰基的碳带部分正电，是亲电的；亲核的氢负离子加到这个碳上（金色虚线），C=O 里的一对电子退到氧上（红色虚线）。",
                    "The carbon of the carbonyl group is positively polarised and electrophilic; the nucleophilic hydride ion adds to it (gold dashes), and a pair of the C=O electrons moves onto oxygen (red dashes).",
                    cast.frame(near, still + bond("c1", "o", order = 2, mark = BondMark.BREAK_ONE) + bond("ow", "w1") + bond("c1", "hy", mark = BondMark.FORMING), charges = mapOf("hy" to -1, "ow" to 1))),
                step("中间体：烷氧负离子", "The intermediate: an alkoxide ion",
                    "最初的产物是烷氧负离子：碳上多了一个 H，氧带负电。",
                    "The first product is an alkoxide ion: the carbon has gained an H and the oxygen is negative.",
                    cast.frame(oxide, still + bond("c1", "o") + bond("c1", "hy", mark = BondMark.NEW) + bond("ow", "w1"), charges = mapOf("o" to -1, "ow" to 1))),
                step("第二步：加入 H₃O⁺", "The second step: H₃O⁺ is added",
                    "加入 H₃O⁺，烷氧负离子被质子化：金色虚线是正在形成的 O—H 键，红色虚线是 H₃O⁺ 里就要断开的 O—H 键。",
                    "H₃O⁺ is added and protonates the alkoxide ion: gold dashes are the O–H bond being made, red dashes the O–H bond of H₃O⁺ about to break.",
                    cast.frame(proton, still + bond("c1", "o") + bond("c1", "hy", mark = BondMark.NEW) + bond("o", "w1", mark = BondMark.FORMING) + bond("ow", "w1", mark = BondMark.BREAK), charges = mapOf("o" to -1, "ow" to 1))),
                step("1-丁醇", "1-Butanol",
                    "得到醇：1-丁醇，是伯醇。还原醛、酮时，只有一个氢原子加到羰基碳上；羟基上的 H 是 H₃O⁺ 给的。",
                    "The alcohol: 1-butanol, a primary alcohol. In the reduction of an aldehyde or ketone one hydrogen atom is delivered to the carbonyl carbon; the H of the hydroxyl group comes from H₃O⁺.",
                    cast.frame(done, still + bond("c1", "o") + bond("c1", "hy", mark = BondMark.NEW) + bond("o", "w1", mark = BondMark.NEW))),
            ),
            L10n(
                "酮还原得到仲醇。LiAlH₄ 也常用来还原醛、酮：它比 NaBH₄ 活泼得多，也危险得多，遇水剧烈反应，加热到 120 ℃ 以上会爆炸性分解。羧酸和酯还原得到伯醇，一般要用 LiAlH₄：NaBH₄ 还原酯很慢，完全不还原羧酸。生物体内的醛、酮还原由辅酶 NADH 或 NADPH 完成：辅酶给出氢负离子，得到的负离子中间体再被酸质子化，机理和实验室里的相似。",
                "A ketone gives a secondary alcohol. LiAlH₄ is also much used to reduce aldehydes and ketones: it is far more reactive than NaBH₄ and far more dangerous, reacts violently with water and decomposes explosively above 120 °C. Carboxylic acids and esters are reduced to primary alcohols, usually with LiAlH₄: NaBH₄ reduces esters very slowly and carboxylic acids not at all. In living organisms aldehydes and ketones are reduced by the coenzymes NADH or NADPH: the coenzyme donates a hydride ion and the anion formed is then protonated by acid, a mechanism similar to the laboratory one.",
            ),
            L10n(
                "硼氢化钠是白色晶体，可以在空气里称量，在水或醇的溶液里使用。教材的例子：丁醛先用 NaBH₄（乙醇中）处理，再加 H₃O⁺，得到 1-丁醇，产率 85%。",
                "Sodium borohydride is a white crystalline solid that can be weighed in the open air and used in water or alcohol solution. The textbook's example: butanal treated with NaBH₄ in ethanol and then with H₃O⁺ gives 1-butanol in 85% yield.",
            ),
            openstax("17.4", "Alcohols from Carbonyl Compounds: Reduction"),
            // The label stays on through every step between the reactants and the products (ConditionsAndLabelsTest).
            conditionSteps = setOf(1, 2, 3),
        )
    }

    // ---- Keto–enol tautomerism, base-catalysed: CH3COCH3 + OH⁻ → CH2=C(OH)CH3 + OH⁻ (v1.103.0) ----

    /**
     * Acetone and its enol, by the base-catalysed route of the textbook's figure: the base takes an α hydrogen, the
     * enolate ion is protonated on oxygen. Every statement is from McMurry §22.1 (read 2026-12-12).
     */
    private fun enol(): Reaction {
        val cast =
            Cast(
                "c1" to "C", "o" to "O", "ca" to "C", "a1" to "H", "a2" to "H", "ha" to "H", "cb" to "C", "b1" to "H", "b2" to "H", "b3" to "H", "ow" to "O", "hw" to "H",
                tilt = VIEW_TILT,
            )
        // Acetone flat in the xz plane, C=O pointing right; the α carbon is the methyl group at the back left, so that
        // (seen tilted) the base and the water stand clear above the molecule.
        val up = Vec3(0f, 1f, 0f)
        val shift = Vec3(0.3f, -1.0f, 0.4f)

        fun placed(positions: Map<String, Vec3>) = positions.mapValues { (_, p) -> p + shift }
        val c1 = Vec3.ZERO
        val toAlpha = Vec3(-0.5f, 0f, -0.866f)
        val toOther = Vec3(-0.5f, 0f, 0.866f)
        val other = toOther * 1.51f
        val otherMethyl = mapOf("c1" to c1, "cb" to other) + methyl(listOf("b1", "b2", "b3"), other, c1)
        // Keto form: the α carbon is tetrahedral; the H the base takes points straight up, the other two down, either side.
        val alpha = toAlpha * 1.51f
        val side = MoleculeBuilder.cross(toAlpha, up)
        val upH = toAlpha * AXIAL + up * RADIAL
        val keto =
            otherMethyl + mapOf(
                "o" to X * 1.22f, "ca" to alpha,
                "a1" to alpha + (toAlpha * AXIAL + (up * -0.5f + side * 0.866f) * RADIAL) * C_H,
                "a2" to alpha + (toAlpha * AXIAL + (up * -0.5f - side * 0.866f) * RADIAL) * C_H,
            )

        /** The enolate or the enol: C=C to the α carbon, whose two H now lie in the plane of the molecule. */
        fun flatAlpha(carbonOxygen: Float): Map<String, Vec3> {
            val ca = toAlpha * 1.36f
            return otherMethyl + mapOf("o" to X * carbonOxygen, "ca" to ca, "a1" to ca + Vec3(-1f, 0f, 0f) * 1.08f, "a2" to ca + Vec3(0.5f, 0f, -0.866f) * 1.08f)
        }
        // The hydroxide comes down on that H from above, a little to the left and back.
        val down = MoleculeBuilder.norm(Vec3(-0.25f, 1f, -0.2f))
        val hydroxideH = MoleculeBuilder.norm(Vec3(-0.5f, 0.75f, -0.3f)) * O_H
        val start = keto + (alpha + upH * C_H).let { ha -> mapOf("ha" to ha, "ow" to ha + down * 2.6f, "hw" to ha + down * 2.6f + hydroxideH) }
        val taking = keto + (alpha + upH * 1.25f).let { ha -> mapOf("ha" to ha, "ow" to ha + down * 1.35f, "hw" to ha + down * 1.35f + hydroxideH) }
        // Water (the hydroxide's O with its own H and the α H) leaves the carbon and swings over towards the oxygen.
        val enolate = flatAlpha(1.30f)
        val water = Vec3(0.6f, 2.9f, -0.9f)
        val ion = enolate + mapOf("ow" to water, "hw" to water + MoleculeBuilder.norm(Vec3(0.75f, -0.6f, 0.2f)) * O_H, "ha" to water + MoleculeBuilder.norm(Vec3(-0.6f, 0.75f, -0.3f)) * O_H)
        val toWater = MoleculeBuilder.norm(Vec3(0.45f, 1f, 0.1f))
        val keptH = MoleculeBuilder.norm(Vec3(0.6f, 0.7f, 0.3f)) * O_H
        val giving = enolate.getValue("o").let { o -> enolate + mapOf("hw" to o + toWater * 1.5f, "ow" to o + toWater * 2.65f, "ha" to o + toWater * 2.65f + keptH) }
        val enolForm = flatAlpha(1.36f)
        val done = enolForm.getValue("o").let { o -> enolForm + mapOf("hw" to o + toWater * O_H, "ow" to o + toWater * 3.1f, "ha" to o + toWater * 3.1f + keptH) }
        val still = listOf(bond("c1", "cb"), bond("cb", "b1"), bond("cb", "b2"), bond("cb", "b3"), bond("ca", "a1"), bond("ca", "a2"))
        val ketone = still + bond("c1", "o", order = 2) + bond("c1", "ca")
        val enolBonds = still + bond("c1", "o") + bond("c1", "ca", order = 2, mark = BondMark.NEW)
        return reaction(
            "mech_enol",
            listOf(Term(1, "C3H6O", "CH3COCH3"), Term(1, "OH", "OH⁻")), listOf(Term(1, "C3H6O", "CH2=C(OH)CH3"), Term(1, "OH", "OH⁻")),
            null, null, emptyList(),
            listOf(
                step("丙酮和 OH⁻", "Acetone and OH⁻",
                    "α 碳上有氢的羰基化合物，和它的烯醇式异构体处于平衡之中。这种自发的互相转变通常只是换了一个氢的位置，叫互变异构。酸和碱都能催化它，这里是碱催化。羰基旁边的碳是 α 碳（图里靠后的那个甲基），羰基使它上面的氢有弱酸性。",
                    "A carbonyl compound with a hydrogen on its α carbon is in equilibrium with its enol isomer. This spontaneous interconversion, usually just a change in the position of one hydrogen, is called tautomerism. Both acids and bases catalyse it; this is the base-catalysed route. The carbon next to the carbonyl group is the α carbon (the methyl group at the back here), and the carbonyl group makes its hydrogens weakly acidic.",
                    cast.frame(placed(start), ketone + bond("ca", "ha") + bond("ow", "hw"), charges = mapOf("ow" to -1))),
                step("碱夺走一个 α-H", "The base removes an α hydrogen",
                    "OH⁻ 夺走 α 碳上的一个氢：金色虚线是正在形成的 O—H 键，红色虚线是就要断开的 C—H 键。",
                    "OH⁻ takes one hydrogen from the α carbon: gold dashes are the O–H bond being made, red dashes the C–H bond about to break.",
                    cast.frame(placed(taking), ketone + bond("ca", "ha", mark = BondMark.BREAK) + bond("ow", "ha", mark = BondMark.FORMING) + bond("ow", "hw"), charges = mapOf("ow" to -1))),
                step("烯醇负离子", "The enolate ion",
                    "得到烯醇负离子和一分子水。烯醇负离子有两种共振式，负电荷在 α 碳上，或者在氧上；图里画的是负电荷在氧上、碳碳之间是双键的那一种。",
                    "An enolate ion and a molecule of water. The enolate ion has two resonance structures, with the negative charge on the α carbon or on oxygen; the one drawn here has the charge on oxygen and a double bond between the carbons.",
                    cast.frame(placed(ion), enolBonds + bond("ow", "ha", mark = BondMark.NEW) + bond("ow", "hw"), charges = mapOf("o" to -1))),
                step("氧接上 H⁺", "Oxygen is protonated",
                    "如果烯醇负离子在 α 碳上重新接上 H⁺，就变回酮式，等于什么都没有变。如果接上 H⁺ 的是氧，就得到烯醇式：金色虚线是正在形成的 O—H 键，红色虚线是水分子里就要断开的 O—H 键。",
                    "If the enolate ion is protonated on the α carbon, the keto form is back and nothing has changed. If it is protonated on oxygen, the enol is formed: gold dashes are the O–H bond being made, red dashes the O–H bond of water about to break.",
                    cast.frame(placed(giving), enolBonds + bond("ow", "ha") + bond("o", "hw", mark = BondMark.FORMING) + bond("ow", "hw", mark = BondMark.BREAK), charges = mapOf("o" to -1))),
                step("烯醇式，OH⁻ 复原", "The enol, and OH⁻ again",
                    "这就是烯醇式：羟基连在碳碳双键的碳上。碱催化剂 OH⁻ 又回来了。酮式和烯醇式是两种结构不同的化合物（构造异构体），原子的连接方式不同；共振式则只是同一种化合物的不同画法。",
                    "This is the enol: a hydroxyl group on a carbon of a C=C double bond. The base catalyst, OH⁻, is back. The keto and enol forms are two different compounds (constitutional isomers) whose atoms are arranged differently; resonance forms are only different pictures of one compound.",
                    cast.frame(placed(done), enolBonds + bond("o", "hw", mark = BondMark.NEW) + bond("ow", "ha", mark = BondMark.NEW), charges = mapOf("ow" to -1))),
            ),
            L10n(
                "大多数只有一个羰基的化合物，平衡时几乎全是酮式，纯的烯醇通常很难分离出来：室温下环己酮里烯醇式只有约 0.0001%。只有被共轭或分子内氢键稳定时，烯醇式才会占多数：2,4-戊二酮约 76% 是烯醇式。烯醇虽然少，却非常活泼，羰基化合物的很多反应都要靠它。只有 α 位的氢有酸性：β、γ、δ 位的氢被夺走后，负离子得不到羰基的共振稳定。酸催化走另一条路：羰基氧先接上 H⁺，得到的正离子再从 α 碳上失去 H⁺。",
                "Most compounds with one carbonyl group are almost entirely in the keto form at equilibrium, and the pure enol is usually hard to isolate: cyclohexanone holds only about 0.0001% of its enol at room temperature. The enol predominates only when conjugation or an intramolecular hydrogen bond stabilises it: 2,4-pentanedione is about 76% enol. Scarce as they are, enols are very reactive and are behind much of the chemistry of carbonyl compounds. Only the α hydrogens are acidic: an anion made by removing a β, γ or δ hydrogen cannot be stabilised by resonance with the carbonyl group. Acid catalysis takes another route: the carbonyl oxygen is protonated first, and the cation then loses H⁺ from its α carbon.",
            ),
            L10n(
                "丙酮里几乎全是酮式：按教材给的数字，烯醇式只占约 0.000 000 1%。",
                "Acetone is almost entirely in the keto form: by the textbook's figure only about 0.000 000 1% is the enol.",
            ),
            openstax("22.1", "Keto–Enol Tautomerism"),
            conditionSteps = emptySet(),
        )
    }

    // ---- Nucleophilic aromatic substitution: o-ClC6H4NO2 + OH⁻ → o-HOC6H4NO2 + Cl⁻ (v1.103.0) ----

    /**
     * The addition–elimination route of the textbook's figure: hydroxide adds to the carbon that holds chlorine, the
     * carbanion (Meisenheimer complex) loses chloride. Every statement is from McMurry §16.6 (read 2026-12-12).
     */
    private fun snar(): Reaction {
        val cast =
            Cast(
                "r0" to "C", "r1" to "C", "r2" to "C", "r3" to "C", "r4" to "C", "r5" to "C",
                "q1" to "H", "q2" to "H", "q3" to "H", "q4" to "H", "cl" to "Cl", "n" to "N", "o1" to "O", "o2" to "O", "oh" to "O", "hh" to "H",
            )
        // The ring is tilted back as in the bromination and the nitration, so that what comes down onto it can be seen.
        val n = Vec3(0f, 0.766f, 0.643f)
        val u = X
        val v = MoleculeBuilder.cross(n, u)
        fun spoke(k: Int) = u * cos(rad(60f * k)) + v * sin(rad(60f * k))
        val centre = n * -1.3f + v * 0.5f + u * -0.5f
        val ring = (0 until 6).associate { k -> "r$k" to centre + spoke(k) * 1.39f }
        val hydrogens = (1 until 5).associate { k -> "q$k" to centre + spoke(k) * 2.48f }
        val r0 = ring.getValue("r0")
        val out = spoke(0)
        // The nitro group is on r5, the lower and nearer neighbour (the hydroxide comes down from above), in the plane of the ring.
        val tangent = u * sin(rad(60f)) + v * cos(rad(60f))
        val nitrogen = centre + spoke(5) * 2.86f
        val base =
            ring + hydrogens + mapOf(
                "n" to nitrogen,
                "o1" to nitrogen + MoleculeBuilder.norm(spoke(5) * 0.5f + tangent * 0.866f) * 1.22f,
                "o2" to nitrogen + MoleculeBuilder.norm(spoke(5) * 0.5f - tangent * 0.866f) * 1.22f,
            )

        fun hydroxide(oxygen: Vec3, towardsH: Vec3) = mapOf("oh" to oxygen, "hh" to oxygen + MoleculeBuilder.norm(towardsH) * O_H)
        // In the complex r0 holds both groups: OH stands steeper and Cl lies flatter than the symmetric ±54.7° (109° between
        // them), so that Cl stays clear of the nitro group on screen.
        val up = out * 0.3f + n * 0.954f
        val down = out * 0.8f - n * 0.6f
        val start = base + mapOf("cl" to r0 + out * 1.74f) + hydroxide(r0 + n * 3.1f + out * 0.6f, n * 0.5f + out)
        val near = base + mapOf("cl" to r0 + out * 1.74f) + hydroxide(r0 + n * 2.25f + out * 0.4f, n * 0.5f + out)
        val complex = base + mapOf("cl" to r0 + down * 1.80f) + hydroxide(r0 + up * 1.43f, n * 0.3f + out * 0.95f)
        val done = base + mapOf("cl" to r0 + down * 3.8f) + hydroxide(r0 + out * 1.36f, out * 0.33f + v * 0.94f)
        val ch = (1 until 5).map { bond("r$it", "q$it") }
        // The Kekulé form of the textbook's figure: a double bond between the carbon with Cl and the carbon with NO2.
        val aromatic = (0 until 6).map { k -> bond("r$k", "r${(k + 1) % 6}", order = if (k % 2 == 1) 2 else 1) }
        // In the complex r0 has four single bonds; r1=r2 and r3=r4 stay double, r5 carries the charge.
        val open = aromatic.mark("r5", "r0", BondMark.NONE, order = 1)
        // The nitro group is drawn the usual way: N⁺ with one N=O and one N–O⁻.
        val still = ch + bond("r5", "n") + bond("n", "o1", order = 2) + bond("n", "o2") + bond("oh", "hh")
        val nitroCharges = mapOf("n" to 1, "o2" to -1)
        return reaction(
            "mech_snar",
            listOf(Term(1, "C6H4ClNO2", "o-ClC6H4NO2"), Term(1, "OH", "OH⁻")), listOf(Term(1, "C6H5NO3", "o-HOC6H4NO2"), Term(1, "Cl", "Cl⁻")),
            L10n("130 ℃", "130 °C"), ConditionKind.HEAT, listOf(ReactionType.SUBSTITUTION),
            listOf(
                step("邻硝基氯苯和 OH⁻", "o-Chloronitrobenzene and OH⁻",
                    "苯环上的取代通常是亲电取代。但环上连着吸电子基团的卤代芳烃，也能发生亲核取代。它走的不是卤代烷的 SN1 或 SN2：卤素离去后得到的芳基正离子不稳定，所以 SN1 不行；连卤素的碳被苯环挡住，亲核试剂无法从背面进攻，所以 SN2 也不行。",
                    "Substitution on a benzene ring is usually electrophilic. An aryl halide that has an electron-withdrawing substituent can also undergo nucleophilic substitution. It does not go the SN1 or SN2 way of the alkyl halides: the aryl cation left by a departing halide is unstable, so SN1 is out; the carbon that holds the halogen is shielded by the ring from a backside approach, so SN2 is out as well.",
                    cast.frame(start, aromatic + still + bond("r0", "cl"), charges = nitroCharges + ("oh" to -1))),
                step("OH⁻ 加到环上", "OH⁻ adds to the ring",
                    "第一步是加成：亲核试剂 OH⁻ 加到缺电子的芳环上，进攻的正是连着氯的那个碳（金色虚线）。同时环上一个双键的一对电子让出来（红色虚线），移到连着硝基的碳上。",
                    "The first step is an addition: the nucleophile, OH⁻, adds to the electron-poor aromatic ring, at the very carbon that holds chlorine (gold dashes). A pair of electrons of one double bond of the ring gives way (red dashes) and moves onto the carbon that holds the nitro group.",
                    cast.frame(near, aromatic.mark("r5", "r0", BondMark.BREAK_ONE) + still + bond("r0", "cl") + bond("r0", "oh", mark = BondMark.FORMING), charges = nitroCharges + ("oh" to -1))),
                step("中间体：Meisenheimer 络合物", "The intermediate: a Meisenheimer complex",
                    "得到一个带负电荷的中间体（碳负离子），靠共振稳定，以发现者的名字叫作 Meisenheimer 络合物。图里画的是负电荷在连着硝基的碳上的那一种；这个负电荷还能和硝基共振，所以硝基能稳定它。连着 OH 的碳上还连着 Cl，C—Cl 键接着就要断开（红色虚线）。",
                    "A negatively charged intermediate (a carbanion), stabilised by resonance and called a Meisenheimer complex after its discoverer. It is drawn here with the charge on the carbon that holds the nitro group; that charge is also in resonance with the nitro group, which is how the nitro group stabilises it. The carbon that now holds OH still holds Cl, and the C–Cl bond is about to break (red dashes).",
                    cast.frame(complex, open + still + bond("r0", "oh", mark = BondMark.NEW) + bond("r0", "cl", mark = BondMark.BREAK), charges = nitroCharges + ("r5" to -1))),
                step("Cl⁻ 离去：邻硝基苯酚", "Cl⁻ leaves: o-nitrophenol",
                    "第二步是消除：碳负离子中间体失去 Cl⁻，得到取代产物。OH 取代了 Cl。",
                    "The second step is an elimination: the carbanion intermediate loses chloride ion and gives the substitution product. OH has taken the place of Cl.",
                    cast.frame(done, aromatic + still + bond("r0", "oh", mark = BondMark.NEW), charges = nitroCharges + ("cl" to -1))),
            ),
            L10n(
                "只有离去基团的邻位或对位有吸电子基团时，芳香亲核取代才会发生：这样中间体的负电荷才能通过共振得到稳定，间位的取代基没有这种作用。所以对硝基氯苯和邻硝基氯苯在 130 ℃ 能和 OH⁻ 反应，间硝基氯苯不反应。和亲电取代正好相反：使苯环在亲电取代中钝化的吸电子基团（硝基、羰基、氰基等），在亲核取代中使苯环活化；它们在亲电取代中是间位定位基，在亲核取代中是邻、对位定位基。亲电取代换掉的是环上的氢，亲核取代换掉的是离去基团，通常是卤离子。用途之一：2,4-二硝基氟苯（Sanger 试剂）和蛋白质反应，给肽链一端氨基酸的 NH₂ 接上一个「标记」。",
                "Nucleophilic aromatic substitution occurs only when an electron-withdrawing substituent sits ortho or para to the leaving group: only then is the negative charge of the intermediate stabilised by resonance, and a meta substituent gives no such stabilisation. So p-chloronitrobenzene and o-chloronitrobenzene react with OH⁻ at 130 °C, and m-chloronitrobenzene does not. It is the reverse of electrophilic substitution: the electron-withdrawing groups that deactivate a ring for electrophilic substitution (nitro, carbonyl, cyano and so on) activate it for nucleophilic substitution, and they are meta directors in the one and ortho–para directors in the other. Electrophilic substitution replaces a hydrogen of the ring; nucleophilic substitution replaces a leaving group, usually a halide ion. One use: 2,4-dinitrofluorobenzene (Sanger's reagent) reacts with a protein and attaches a “label” to the NH₂ group of the amino acid at one end of the chain.",
            ),
            L10n(
                "环上有三个硝基的 2,4,6-三硝基氯苯，在室温下就和 NaOH 水溶液反应，生成 2,4,6-三硝基苯酚。",
                "With three nitro groups it goes at room temperature: 2,4,6-trinitrochlorobenzene reacts with aqueous NaOH to give 2,4,6-trinitrophenol.",
            ),
            openstax("16.6", "Nucleophilic Aromatic Substitution"),
            conditionSteps = setOf(1, 2),
        )
    }

    // ---- Hydroboration: C6H10 (1-methylcyclopentene) + BH3 → C6H11BH2 (v1.104.0) ----

    /**
     * The one step of the textbook's Figure 8.6: B–H adds across the double bond through a four-centre transition
     * state, boron to the carbon without the methyl group, boron and hydrogen to the same face. The oxidation that
     * follows is told in the text only. Every statement is from McMurry §8.5 (read 2026-12-12).
     */
    private fun hydroboration(): Reaction {
        val cast =
            Cast(
                "c1" to "C", "c2" to "C", "c3" to "C", "c4" to "C", "c5" to "C", "cm" to "C", "m1" to "H", "m2" to "H", "m3" to "H", "h2" to "H",
                "h3a" to "H", "h3b" to "H", "h4a" to "H", "h4b" to "H", "h5a" to "H", "h5b" to "H", "b" to "B", "hb" to "H", "bh1" to "H", "bh2" to "H",
            )
        // The ring is tilted back as in the aromatic cards and borane comes up from below it. It is also turned 57°
        // about its own axis: C1 (with the methyl group) is at the right and C2 in front, so that what ends up above and
        // below these two carbons has no ring atom behind it on screen.
        val n = Vec3(0f, 0.766f, 0.643f)
        val u = X
        val v = MoleculeBuilder.cross(n, u)
        val turn = rad(57f)

        fun turned(a: Float, b: Float) = u * (a * cos(turn) - b * sin(turn)) + v * (a * sin(turn) + b * cos(turn))
        val centre = Vec3(-0.4f, 1.0f, 0f)

        fun at(a: Float, b: Float) = centre + turned(a, b - 1.024f)

        fun outward(a: Float, b: Float) = MoleculeBuilder.norm(turned(a, b))
        val along = outward(1f, 0f) // from C2 towards C1
        val sideways = outward(0f, 1f)
        val o1 = outward(0.5475f, -0.8368f)
        val o2 = outward(-0.5475f, -0.8368f)
        val saturated = listOf("3" to outward(-0.9567f, 0.2910f), "4" to outward(0f, 1f), "5" to outward(0.9567f, 0.2910f))

        fun upward(o: Vec3) = o * 0.577f + n * 0.816f

        fun downward(o: Vec3) = o * 0.577f - n * 0.816f
        val boronHydrogen = 1.19f

        /** The five ring carbons ([half]: half the C1–C2 distance) and the six H of the three CH2 groups. */
        fun ring(half: Float): Map<String, Vec3> {
            val carbons = mapOf("c1" to at(half, 0f), "c2" to at(-half, 0f), "c3" to at(-1.236f, 1.4f), "c4" to at(0f, 2.319f), "c5" to at(1.236f, 1.4f))
            return carbons + saturated.flatMap { (k, o) -> listOf("h${k}a" to carbons.getValue("c$k") + upward(o) * C_H, "h${k}b" to carbons.getValue("c$k") + downward(o) * C_H) }
        }

        fun withMethyl(carbons: Map<String, Vec3>, direction: Vec3, length: Float): Map<String, Vec3> {
            val c1 = carbons.getValue("c1")
            val cm = c1 + MoleculeBuilder.norm(direction) * length
            return carbons + mapOf("cm" to cm) + methyl(listOf("m1", "m2", "m3"), cm, c1)
        }
        // The alkene: both carbons flat. Borane lies flat under it, boron under C2, one B–H pointing under C1.
        val alkene = withMethyl(ring(0.67f), o1, 1.50f).let { it + mapOf("h2" to it.getValue("c2") + o2 * 1.08f) }
        val b0 = alkene.getValue("c2") - n * 3.0f
        val start =
            alkene + mapOf(
                "b" to b0, "hb" to b0 + along * boronHydrogen,
                "bh1" to b0 + (along * -0.5f + sideways * 0.866f) * boronHydrogen, "bh2" to b0 + (along * -0.5f - sideways * 0.866f) * boronHydrogen,
            )
        // The four-centre transition state: the two carbons begin to pyramidalise, what they hold bends upwards.
        val bent = withMethyl(ring(0.70f), o1 * 0.9f + n * 0.44f, 1.50f).let { it + mapOf("h2" to it.getValue("c2") + MoleculeBuilder.norm(o2 * 0.9f + n * 0.44f) * 1.08f) }
        val b1 = bent.getValue("c2") - n * 2.0f
        val state =
            bent + mapOf(
                // QA q21-1: the moving H is drawn 0.6 Å out from the ring, so that on screen it is not on C2's own H.
                "b" to b1, "hb" to bent.getValue("c1") - n * 1.45f - along * 0.1f - sideways * 0.6f,
                "bh1" to b1 + MoleculeBuilder.norm(along * -0.5f + sideways * 0.866f - n * 0.35f) * boronHydrogen,
                "bh2" to b1 + MoleculeBuilder.norm(along * -0.5f - sideways * 0.866f - n * 0.35f) * boronHydrogen,
            )
        // The organoborane: B on C2 and the new H on C1, both below the ring (syn); the methyl group and C2's own H above.
        val alkyl = withMethyl(ring(0.77f), upward(o1), 1.52f).let { it + mapOf("h2" to it.getValue("c2") + upward(o2) * C_H) }
        val toBoron = downward(o2)
        val b2 = alkyl.getValue("c2") + toBoron * 1.56f
        val w = MoleculeBuilder.norm(sideways - toBoron * MoleculeBuilder.dot(sideways, toBoron))
        val done =
            alkyl + mapOf(
                "b" to b2, "hb" to alkyl.getValue("c1") + downward(o1) * C_H,
                "bh1" to b2 + (toBoron * 0.5f + w * 0.866f) * boronHydrogen, "bh2" to b2 + (toBoron * 0.5f - w * 0.866f) * boronHydrogen,
            )
        val still =
            listOf(
                bond("c2", "c3"), bond("c3", "c4"), bond("c4", "c5"), bond("c5", "c1"), bond("c1", "cm"), bond("cm", "m1"), bond("cm", "m2"), bond("cm", "m3"), bond("c2", "h2"),
                bond("c3", "h3a"), bond("c3", "h3b"), bond("c4", "h4a"), bond("c4", "h4b"), bond("c5", "h5a"), bond("c5", "h5b"), bond("b", "bh1"), bond("b", "bh2"),
            )
        return reaction(
            "mech_hydroboration",
            listOf(Term(1, "C6H10"), Term(1, "BH3")), listOf(Term(1, "C6H13B", "C6H11BH2")),
            L10n("四氢呋喃（THF）", "THF"), ConditionKind.NOTE, listOf(ReactionType.ADDITION),
            listOf(
                step("1-甲基环戊烯和 BH₃", "1-Methylcyclopentene and BH₃",
                    "硼氢化：硼烷 BH₃ 的一个 B—H 键加到烯烃的双键上，生成有机硼烷 RBH₂。硼原子的价层只有 6 个电子，没有凑满 8 个，所以硼烷是很活泼的路易斯酸；在四氢呋喃溶液里，它接受溶剂分子的一对电子，成为稳定的 BH₃–THF 络合物。图里硼烷在环的下方：硼对着没有甲基的那个双键碳，一个 B—H 键伸向连着甲基的那个碳。",
                    "Hydroboration: a B–H bond of borane, BH₃, adds to the double bond of an alkene and gives an organoborane, RBH₂. Boron has only six electrons in its valence shell rather than an octet, so borane is a very reactive Lewis acid; in tetrahydrofuran solution it accepts an electron pair from a solvent molecule and forms a stable BH₃–THF complex. Here borane is below the ring: boron faces the double-bond carbon that has no methyl group, and one B–H bond reaches towards the carbon that holds the methyl group.",
                    cast.frame(start, still + bond("c1", "c2", order = 2) + bond("b", "hb"))),
                step("一步完成：四个原子围成的过渡态", "One step: a transition state of four atoms",
                    "硼氢化和许多别的烯烃加成不同：它一步完成，中间没有碳正离子。C—H 键和 C—B 键同时形成，而且在双键的同一面（金色虚线）；红色虚线是就要断开的 B—H 键，和双键里就要打开的那一根。硼接到空间位阻较小的那个碳上，也就是没有甲基的碳；硼挨着甲基的另一种过渡态更拥挤，能量更高，不会形成。",
                    "Hydroboration differs from many other alkene additions: it occurs in a single step, without a carbocation intermediate. The C–H and C–B bonds form at the same time and on the same face of the double bond (gold dashes); red dashes are the B–H bond about to break and the one of the two C=C bonds about to open. Boron attaches to the less sterically crowded carbon, the one without the methyl group; the other transition state, with boron next to the methyl group, is more crowded, higher in energy and not formed.",
                    cast.frame(state, still + bond("c1", "c2", order = 2, mark = BondMark.BREAK_ONE) + bond("c2", "b", mark = BondMark.FORMING) + bond("c1", "hb", mark = BondMark.FORMING) + bond("b", "hb", mark = BondMark.BREAK))),
                step("有机硼烷：硼和氢在同一面", "The organoborane: boron and hydrogen on the same face",
                    "硼和氢加在双键的同一面，这叫顺式（syn）加成；硼在取代基较少的碳上。接下来用碱性过氧化氢氧化，硼被 —OH 换下来，立体化学不变，所以得到反-2-甲基环戊醇：图里硼在环的下面，甲基在环的上面。合起来等于水对双键的顺式、反马氏加成。",
                    "Boron and hydrogen have added to the same face of the double bond, which is called syn addition; boron is on the less highly substituted carbon. Oxidation with basic hydrogen peroxide then replaces boron by –OH with the same stereochemistry, so the product is trans-2-methylcyclopentanol: here boron is below the ring and the methyl group above it. Overall it is a syn, non-Markovnikov addition of water to the double bond.",
                    cast.frame(done, still + bond("c1", "c2") + bond("c2", "b", mark = BondMark.NEW) + bond("c1", "hb", mark = BondMark.NEW))),
            ),
            L10n(
                "硼氢化由 H. C. Brown 在 1959 年发现。它给出反马氏产物，和给出马氏产物的羟汞化–脱汞法正好互补。烯烃和 BH₃ 在四氢呋喃里反应时，加成很快连续发生三次，生成三烷基硼 R₃B：1 当量 BH₃ 和 3 当量环己烯生成三环己基硼。再用碱性过氧化氢水溶液处理，三个 C—B 键都断开，三个碳各接上一个 —OH，得到 3 当量环己醇。硼氢化–氧化两步合起来，净结果是双键的水合。图里按教材的机理图只画了第一次加成。",
                "Hydroboration was discovered by H. C. Brown in 1959. It gives the non-Markovnikov product and so complements oxymercuration–demercuration, which gives the Markovnikov product. When an alkene reacts with BH₃ in tetrahydrofuran, addition occurs rapidly three times and a trialkylborane, R₃B, is formed: 1 equivalent of BH₃ and 3 equivalents of cyclohexene give tricyclohexylborane. Treatment with aqueous hydrogen peroxide in basic solution then breaks the three C–B bonds, an –OH bonds to each of the three carbons, and 3 equivalents of cyclohexanol are produced. The net effect of the two steps, hydroboration and oxidation, is hydration of the double bond. Only the first addition is drawn here, as in the textbook's figure of the mechanism.",
            ),
            L10n(
                "1-甲基环戊烯经硼氢化–氧化得到反-2-甲基环戊醇。",
                "Hydroboration–oxidation of 1-methylcyclopentene gives trans-2-methylcyclopentanol.",
            ),
            openstax("8.5", "Hydration of Alkenes: Addition of H₂O by Hydroboration"),
            conditionSteps = setOf(1),
        )
    }

    // ---- Addition to a conjugated diene: CH2=CH–CH=CH2 + HBr → CH2=CH–CHBr–CH3 (v1.104.0) ----

    /**
     * HBr and 1,3-butadiene by way of the allylic cation, whose two resonance forms are two steps with the atoms in
     * the same places. The path ends in the 1,2-adduct; the 1,4-adduct is in the text. Every statement is from McMurry
     * §14.2 (read 2026-12-12).
     */
    private fun dieneAddition(): Reaction {
        val cast =
            Cast("c1" to "C", "c2" to "C", "c3" to "C", "c4" to "C", "h1a" to "H", "h1b" to "H", "h2" to "H", "h3" to "H", "h4a" to "H", "h4b" to "H", "hx" to "H", "br" to "Br", tilt = VIEW_TILT)
        // Laid out like the Markovnikov addition: the diene zigzags in the xz plane, HBr comes down from +y onto the end carbon C1.
        val up = Vec3(0f, 1f, 0f)
        val dA = Vec3(0.866f, 0f, -0.5f)
        val dB = Vec3(0.866f, 0f, 0.5f)
        val back = Vec3(0f, 0f, -1f)
        val front = Vec3(0f, 0f, 1f)
        val c2 = Vec3(-0.75f, -0.6f, -0.3f)
        // QA q21-2: C2's own H points away from the viewer and sat on the line Br⁻ comes down (step 5) or behind C2
        // (step 6). The whole picture is turned 35° about the vertical through C2, which brings that H out to the side.
        val turn = rad(-35f)

        fun turnedAll(m: Map<String, Vec3>) =
            m.mapValues { (_, p) -> (p - c2).let { q -> c2 + Vec3(q.x * cos(turn) + q.z * sin(turn), q.y, -q.x * sin(turn) + q.z * cos(turn)) } }

        /** The four carbons with the given bond lengths, and the H of C3 and C4, which stay flat throughout. */
        fun chain(l12: Float, l23: Float, l34: Float): Map<String, Vec3> {
            val c1 = c2 - dA * l12
            val c3 = c2 + dB * l23
            val c4 = c3 + dA * l34
            return mapOf("c1" to c1, "c2" to c2, "c3" to c3, "c4" to c4, "h3" to c3 + front * 1.08f, "h4a" to c4 + dB * 1.08f, "h4b" to c4 + back * 1.08f)
        }

        /** C1 as a methyl group: the H that came from HBr and its own two. */
        fun withMethyl(carbons: Map<String, Vec3>) = carbons + methyl(listOf("hx", "h1a", "h1b"), carbons.getValue("c1"), c2)
        val flat = chain(1.34f, 1.47f, 1.34f)
        val diene = flat + mapOf("h1a" to flat.getValue("c1") + front * 1.08f, "h1b" to flat.getValue("c1") - dB * 1.08f, "h2" to c2 + back * 1.08f)
        val start0 = diene + mapOf("hx" to flat.getValue("c1") + up * 2.3f, "br" to flat.getValue("c1") + up * 3.71f)
        val near0 = diene + mapOf("hx" to flat.getValue("c1") + up * 1.7f, "br" to flat.getValue("c1") + up * 3.11f)
        // The allylic cation has one geometry for both resonance forms: C2–C3 and C3–C4 are drawn the same length.
        val allyl = withMethyl(chain(1.50f, 1.40f, 1.40f)) + mapOf("h2" to c2 + back * 1.08f)
        val cation0 = allyl + mapOf("br" to allyl.getValue("c3") + up * 3.3f)
        val attack0 = allyl + mapOf("br" to c2 + up * 2.5f)
        // The 1,2-adduct: C2 is tetrahedral, bromine above it and its own H below.
        val adduct = withMethyl(chain(1.50f, 1.50f, 1.34f)) + mapOf("br" to c2 + (back * 0.577f + up * 0.816f) * 1.94f, "h2" to c2 + (back * 0.577f - up * 0.816f) * C_H)
        // The product in a conformer turned 30° about C2–C3: C2's H comes from behind C2 to beside it.
        val axis = MoleculeBuilder.norm(adduct.getValue("c3") - c2)
        val twist = rad(30f)
        val done0 =
            adduct.mapValues { (id, p) ->
                if (id !in setOf("c1", "hx", "h1a", "h1b", "br", "h2")) p
                else (p - c2).let { v -> c2 + v * cos(twist) + MoleculeBuilder.cross(axis, v) * sin(twist) + axis * (MoleculeBuilder.dot(axis, v) * (1f - cos(twist))) }
            }
        val (start, near, cation, attack, done) = listOf(start0, near0, cation0, attack0, done0).map(::turnedAll)
        val hydrogens = listOf(bond("c1", "h1a"), bond("c1", "h1b"), bond("c2", "h2"), bond("c3", "h3"), bond("c4", "h4a"), bond("c4", "h4b"))
        // The form with the charge on C2 (C3=C4) and the form with the charge on C4 (C2=C3).
        val formA = hydrogens + bond("c1", "c2") + bond("hx", "c1", mark = BondMark.NEW) + bond("c2", "c3") + bond("c3", "c4", order = 2)
        val formB = hydrogens + bond("c1", "c2") + bond("hx", "c1", mark = BondMark.NEW) + bond("c2", "c3", order = 2) + bond("c3", "c4")
        return reaction(
            "mech_diene_addition",
            listOf(Term(1, "C4H6", "CH2=CHCH=CH2"), Term(1, "HBr")), listOf(Term(1, "C4H7Br", "CH2=CHCHBrCH3")),
            null, null, listOf(ReactionType.ADDITION),
            listOf(
                step("1,3-丁二烯和溴化氢", "1,3-Butadiene and hydrogen bromide",
                    "共轭二烯也很容易发生亲电加成，但得到的总是混合物。HBr 加到 1,3-丁二烯上，得到两种产物（不算顺反异构体）。下面先看它怎样走到 1,2-加成产物，最后一步再说另一种产物。",
                    "Conjugated dienes also undergo electrophilic addition readily, but mixtures of products are invariably obtained. Addition of HBr to 1,3-butadiene gives two products (not counting cis–trans isomers). The steps here follow the route to the 1,2-addition product; the last step tells of the other one.",
                    cast.frame(start, hydrogens + bond("c1", "c2", order = 2) + bond("c2", "c3") + bond("c3", "c4", order = 2) + bond("hx", "br"))),
                step("H⁺ 加到末端的碳上", "H⁺ adds to an end carbon",
                    "1,3-丁二烯和 H⁺ 这样的亲电试剂反应，可能生成两种碳正离子：伯的、非烯丙基的碳正离子，和仲的烯丙基碳正离子。烯丙基碳正离子有两种共振式，更稳定，生成得也更快。H⁺ 加到末端的碳上（金色虚线），得到的就是烯丙基碳正离子；红色虚线是打开的那一个键和就要断开的 H—Br 键。",
                    "When 1,3-butadiene reacts with an electrophile such as H⁺, two carbocations are possible: a primary, nonallylic carbocation and a secondary allylic cation. The allylic cation is stabilised by resonance between two forms, so it is more stable and forms faster. H⁺ adding to an end carbon (gold dashes) gives the allylic cation; red dashes are the bond that opens and the H–Br bond about to break.",
                    cast.frame(near, hydrogens + bond("c1", "c2", order = 2, mark = BondMark.BREAK_ONE) + bond("c2", "c3") + bond("c3", "c4", order = 2) + bond("hx", "br", mark = BondMark.BREAK) + bond("hx", "c1", mark = BondMark.FORMING))),
                step("烯丙基碳正离子", "The allylic cation",
                    "「烯丙基」的意思是「挨着双键」：带正电的碳紧挨着一个碳碳双键。这是它的一种共振式，正电荷画在连着甲基的那个碳上。",
                    "Allylic means next to a double bond: the positive carbon is next to a carbon–carbon double bond. This is one of its resonance forms, with the positive charge drawn on the carbon that holds the methyl group.",
                    cast.frame(cation, formA, charges = mapOf("c2" to 1, "br" to -1))),
                step("同一个离子的另一种画法", "The same ion, drawn the other way",
                    "这是另一种共振式：双键画在中间，正电荷画在另一头的碳上。原子都没有动，变的只是双键和正电荷画在哪里。真实的离子里，正电荷由这两个碳共同分担。",
                    "This is the other resonance form: the double bond is drawn in the middle and the positive charge on the carbon at the far end. No atom has moved; only where the double bond and the charge are drawn has changed. In the real ion the positive charge is shared by these two carbons.",
                    cast.frame(cation, formB, charges = mapOf("c4" to 1, "br" to -1))),
                step("Br⁻ 接到连着甲基的那个碳上", "Br⁻ bonds to the carbon that holds the methyl group",
                    "两个碳都分担着正电荷，所以 Br⁻ 可以接到其中任何一个上。连着甲基的那个碳正电荷更多，Br⁻ 主要接到它上面（金色虚线）。",
                    "Both carbons share the positive charge, so Br⁻ can bond to either. The carbon that holds the methyl group is the more positive one, and Br⁻ bonds mainly to it (gold dashes).",
                    cast.frame(attack, formA + bond("c2", "br", mark = BondMark.FORMING), charges = mapOf("c2" to 1, "br" to -1))),
                step("3-溴-1-丁烯：1,2-加成", "3-Bromo-1-butene: 1,2-addition",
                    "H 和 Br 加在同一个双键的两个碳上，叫 1,2-加成，得到 3-溴-1-丁烯（71%），是通常的马氏产物。如果 Br⁻ 接到另一头的碳上，得到的是 1-溴-2-丁烯（29%）：双键移到了 2 号和 3 号碳之间，H 和 Br 加在 1 号和 4 号碳上，叫 1,4-加成。",
                    "H and Br have added to the two carbons of one double bond: 1,2-addition, giving 3-bromo-1-butene (71%), the typical Markovnikov product. Had Br⁻ bonded to the carbon at the far end, the product would be 1-bromo-2-butene (29%): the double bond has moved to between carbons 2 and 3 and H and Br have added to carbons 1 and 4, which is called 1,4-addition.",
                    cast.frame(done, hydrogens + bond("c1", "c2") + bond("hx", "c1", mark = BondMark.NEW) + bond("c2", "c3") + bond("c3", "c4", order = 2) + bond("c2", "br", mark = BondMark.NEW))),
            ),
            L10n(
                "共轭二烯的亲电加成和普通烯烃很不一样：经过烯丙基碳正离子，得到 1,2- 和 1,4-加成产物的混合物。除了 HBr，许多别的亲电试剂也能加到共轭二烯上，通常也得到混合物：Br₂ 加到 1,3-丁二烯上，得到 3,4-二溴-1-丁烯和 1,4-二溴-2-丁烯。不共轭的二烯就没有这种情况：1,4-戊二烯加 2 当量 HCl，得到的是 2,4-二氯戊烷。用 NBS 对烯烃做溴代时也见到类似的产物混合物，那个反应经过的是烯丙基自由基。",
                "Electrophilic addition to a conjugated diene is strikingly different from that to an ordinary alkene: it goes through an allylic cation and gives a mixture of 1,2- and 1,4-addition products. Many other electrophiles besides HBr add to conjugated dienes, usually also giving mixtures: Br₂ and 1,3-butadiene give 3,4-dibromo-1-butene and 1,4-dibromo-2-butene. A nonconjugated diene does not behave this way: 1,4-pentadiene and 2 equivalents of HCl give 2,4-dichloropentane. A similar mixture of products is seen in the NBS bromination of alkenes, which goes through an allylic radical.",
            ),
            L10n(
                "1,3-丁二烯和 HBr 得到 3-溴-1-丁烯（71%，1,2-加成）和 1-溴-2-丁烯（29%，1,4-加成）。",
                "1,3-Butadiene and HBr give 3-bromo-1-butene (71%, 1,2-addition) and 1-bromo-2-butene (29%, 1,4-addition).",
            ),
            openstax("14.2", "Electrophilic Additions to Conjugated Dienes: Allylic Carbocations"),
            conditionSteps = emptySet(),
        )
    }

    // ---- Benzyne: C6H5Cl + OH⁻ → C6H5OH + Cl⁻, elimination then addition (v1.104.0) ----

    /**
     * The textbook's scheme: hydroxide takes the H next to the carbon that holds chlorine and chloride leaves (benzyne),
     * then water adds. The water that adds is the one the elimination made, so the atoms balance. Every statement is
     * from McMurry §16.7 (read 2026-12-12).
     */
    private fun benzyne(): Reaction {
        val cast =
            Cast(
                "r0" to "C", "r1" to "C", "r2" to "C", "r3" to "C", "r4" to "C", "r5" to "C",
                "q1" to "H", "q2" to "H", "q3" to "H", "q4" to "H", "q5" to "H", "cl" to "Cl", "oh" to "O", "hh" to "H",
            )
        // The ring is tilted back as in the other aromatic cards. The carbon that loses its H is r5, the lower and nearer
        // neighbour of the carbon with chlorine, so the base, the water and the chloride all stay below the side card.
        val n = Vec3(0f, 0.766f, 0.643f)
        val u = X
        val v = MoleculeBuilder.cross(n, u)
        fun spoke(k: Int) = u * cos(rad(60f * k)) + v * sin(rad(60f * k))
        val centre = Vec3(-1.3f, 0.9f, 0f)
        val ring = (0 until 6).associate { k -> "r$k" to centre + spoke(k) * 1.39f }
        val hydrogens = (1 until 5).associate { k -> "q$k" to centre + spoke(k) * 2.48f }
        val base = ring + hydrogens
        val r0 = ring.getValue("r0")
        val out = spoke(0)
        val ortho = spoke(5)
        val away = MoleculeBuilder.norm(out * 0.8f - n * 0.6f)
        val ownH = MoleculeBuilder.norm(ortho * 0.35f - out * 0.3f - n * 0.9f) * O_H

        fun hydroxide(oxygen: Vec3) = mapOf("oh" to oxygen, "hh" to oxygen + ownH)
        val start = base + mapOf("cl" to r0 + out * 1.74f, "q5" to centre + ortho * 2.48f) + hydroxide(centre + ortho * 5.1f)
        val near = base + mapOf("cl" to r0 + MoleculeBuilder.norm(out + away * 0.35f) * 2.15f, "q5" to centre + ortho * 2.62f) + hydroxide(centre + ortho * 3.85f)
        val water = centre + ortho * 4.5f
        val aryne = base + mapOf("cl" to r0 + away * 3.5f, "q5" to water + MoleculeBuilder.norm(ortho * -0.75f + out * 0.66f) * O_H) + hydroxide(water)
        val oxygen = r0 + out * 1.36f
        val done = base + mapOf("cl" to r0 + away * 3.5f, "oh" to oxygen, "q5" to oxygen + MoleculeBuilder.norm(out * 0.33f + v * 0.94f) * O_H, "hh" to centre + ortho * 2.48f)
        val ch = (1 until 5).map { bond("r$it", "q$it") }
        // The Kekulé form with a double bond between the carbon with Cl and the carbon that loses H.
        val aromatic = (0 until 6).map { k -> bond("r$k", "r${(k + 1) % 6}", order = if (k % 2 == 1) 2 else 1) }
        return reaction(
            "mech_benzyne",
            listOf(Term(1, "C6H5Cl"), Term(1, "OH", "OH⁻")), listOf(Term(1, "C6H6O", "C6H5OH"), Term(1, "Cl", "Cl⁻")),
            L10n("NaOH 稀溶液，340 ℃，170 atm", "dilute aqueous NaOH, 340 °C, 170 atm"), ConditionKind.HEAT, listOf(ReactionType.SUBSTITUTION),
            listOf(
                step("氯苯和 OH⁻", "Chlorobenzene and OH⁻",
                    "环上没有吸电子取代基的卤代苯，在大多数条件下不和亲核试剂反应。但在高温高压下，连氯苯也能被迫反应：1928 年陶氏化学公司的化学家发现，用稀 NaOH 水溶液在 340 ℃、170 个大气压下处理氯苯，可以在工业规模上制得苯酚。",
                    "Halobenzenes without electron-withdrawing substituents do not react with nucleophiles under most conditions. At high temperature and pressure, however, even chlorobenzene can be forced to react: chemists at the Dow Chemical Company discovered in 1928 that phenol could be made on an industrial scale by treating chlorobenzene with dilute aqueous NaOH at 340 °C under 170 atm.",
                    cast.frame(start, aromatic + ch + bond("r0", "cl") + bond("r5", "q5") + bond("oh", "hh"), charges = mapOf("oh" to -1))),
                step("消去 HCl", "HCl is eliminated",
                    "OH⁻ 夺走氯旁边那个碳上的氢（金色虚线是正在形成的 O—H 键），氯带着一对电子离开（红色虚线是就要断开的 C—H 键和 C—Cl 键）。从氯苯上去掉了 HCl，这是一步消去。",
                    "OH⁻ takes the hydrogen from the carbon next to the one that holds chlorine (gold dashes are the O–H bond being made), and chlorine leaves with a pair of electrons (red dashes are the C–H and C–Cl bonds about to break). HCl has been removed from chlorobenzene: an elimination.",
                    cast.frame(near, aromatic + ch + bond("r0", "cl", mark = BondMark.BREAK) + bond("r5", "q5", mark = BondMark.BREAK) + bond("oh", "q5", mark = BondMark.FORMING) + bond("oh", "hh"), charges = mapOf("oh" to -1))),
                step("苯炔", "Benzyne",
                    "中间体是苯炔：环上两个相邻的碳之间多了一个键（金色）。它太活泼，分离不出纯的化合物。它的电子结构像一个严重变形的炔：普通炔的三键用 sp 杂化的碳，苯炔的三键用的却是 sp² 杂化的碳；普通三键的两个 π 键都由 p 轨道重叠而成，苯炔里一个 π 键由 p 轨道重叠而成，另一个由两个 sp² 轨道重叠而成，这个键在环的平面里，非常弱。",
                    "The intermediate is benzyne: two neighbouring ring carbons are joined by one more bond (gold). It is too reactive to be isolated as a pure compound. Its electronic structure is that of a highly distorted alkyne: a typical triple bond uses sp-hybridised carbons, the benzyne triple bond sp²-hybridised ones; a typical triple bond has two π bonds made by p–p overlap, while benzyne has one π bond made by p–p overlap and one made by sp²–sp² overlap, which lies in the plane of the ring and is very weak.",
                    cast.frame(aryne, aromatic.mark("r5", "r0", BondMark.NEW, order = 3) + ch + bond("oh", "q5", mark = BondMark.NEW) + bond("oh", "hh"), charges = mapOf("cl" to -1))),
                step("水加上去：苯酚", "Water adds: phenol",
                    "有水存在时，水加到苯炔上，得到苯酚：—OH 接到一个碳上，H 接到相邻的碳上（金色）。先消去、再加成，合起来是 —OH 取代了 —Cl。苯炔里这两个碳是等价的，—OH 接到哪一个上都可以；画面只画了接回原来连 Cl 的那个碳的一种。「现象与原理」里的 ¹⁴C 实验就是证据：标记在两个碳上各占一半。",
                    "In the presence of water, addition to benzyne occurs and gives phenol: –OH bonds to one carbon and H to the carbon next to it (gold). Elimination followed by addition: overall, –OH has taken the place of –Cl. The two carbons of the benzyne are equivalent, so –OH can bond to either; the picture shows only the case where it returns to the carbon that held Cl. The ¹⁴C experiment under What and why is the evidence: the label ends up equally on both carbons.",
                    cast.frame(done, aromatic + ch + bond("r0", "oh", mark = BondMark.NEW) + bond("oh", "q5") + bond("r5", "hh", mark = BondMark.NEW), charges = mapOf("cl" to -1))),
            ),
            L10n(
                "别的强碱也能发生类似的取代：溴苯和氨基钾 KNH₂ 在液氨里反应得到苯胺。奇怪的是，如果溴苯的 C1 用放射性的 ¹⁴C 标记，产物里标记在 C1 和 C2 上的各占一半，说明反应经过一个对称的中间体，C1 和 C2 在其中是等价的。捕获实验给出了进一步的证据：有呋喃这样的共轭二烯在场时，会发生 Diels–Alder 反应，说明这个对称的中间体是溴苯消去 HBr 生成的苯炔。",
                "A similar substitution occurs with other strong bases: bromobenzene and potassium amide, KNH₂, in liquid ammonia give aniline. Curiously, when the bromobenzene is labelled with radioactive ¹⁴C at C1, the product has equal amounts of the label at C1 and C2, which implies a symmetrical intermediate in which C1 and C2 are equivalent. Trapping experiments give further evidence: in the presence of a conjugated diene such as furan a Diels–Alder reaction occurs, implying that the symmetrical intermediate is a benzyne, formed by elimination of HBr from bromobenzene.",
            ),
            L10n(
                "氯苯用稀 NaOH 水溶液在 340 ℃、170 个大气压下处理，得到苯酚。",
                "Chlorobenzene treated with dilute aqueous NaOH at 340 °C under 170 atm gives phenol.",
            ),
            openstax("16.7", "Benzyne"),
            conditionSteps = setOf(1, 2),
        )
    }

    // ---- Decarboxylation of a β-keto acid: CH3COCH2COOH → CH3COCH3 + CO2 (v1.104.0) ----

    /**
     * The textbook's cyclic scheme with R = H and R′ = CH3: the carboxyl H goes to the ketone oxygen while the bond to
     * the carboxyl carbon breaks, CO2 and an enol come out, and the enol becomes the ketone. Every statement is from
     * McMurry §22.7 (read 2026-12-12).
     */
    private fun decarboxylation(): Reaction {
        val cast =
            Cast(
                "ck" to "C", "ok" to "O", "cm" to "C", "m1" to "H", "m2" to "H", "m3" to "H",
                "ca" to "C", "ha1" to "H", "ha2" to "H", "cc" to "C", "o2" to "O", "oh" to "O", "ho" to "H",
            )
        // The six atoms of the ring lie in one plane, which faces the viewer but is turned a little about the vertical,
        // so the two H of the α carbon, one on each face, are both seen (polish/decarboxylation_layout.py --search).
        val n = MoleculeBuilder.norm(Vec3(-0.45f, 0f, 0.893f))
        val u = MoleculeBuilder.norm(X - n * MoleculeBuilder.dot(X, n))
        val v = MoleculeBuilder.cross(n, u)
        val centre = Vec3(-0.9f, 0.2f, 0f)

        fun dir(a: Float, b: Float) = u * a + v * b

        fun at(a: Float, b: Float) = centre + dir(a, b)
        val ck = at(1.3f, 0.02f)
        val ca = at(0f, -0.75f)
        val cm = ck + dir(0.872f, -0.49f) * 1.51f
        val still = mapOf("ck" to ck, "cm" to cm) + methyl(listOf("m1", "m2", "m3"), cm, ck, 30f)
        // 1: the keto acid, folded so that O–H points at the ketone oxygen.
        val cc = at(-1.3f, 0.02f)
        val oh = cc + dir(0.011f, 1f) * 1.34f
        val alpha = mapOf("ca" to ca, "ha1" to ca + (dir(0f, -0.577f) + n * 0.816f) * C_H, "ha2" to ca + (dir(0f, -0.577f) - n * 0.816f) * C_H)
        val start =
            still + alpha +
                mapOf("ok" to ck + dir(-0.011f, 1f) * 1.22f, "cc" to cc, "oh" to oh, "o2" to cc + dir(-0.872f, -0.49f) * 1.21f, "ho" to oh + MoleculeBuilder.norm(dir(0.932f, 0.362f)) * 0.97f)
        // 2: half way round the ring: H between the two O, the bond to the carboxyl carbon stretched.
        val cc2 = at(-1.78f, 0.12f)
        val half =
            still + alpha +
                mapOf(
                    "ok" to ck + dir(-0.011f, 1f) * 1.22f, "cc" to cc2, "oh" to cc2 + MoleculeBuilder.norm(dir(0.2f, 1f)) * 1.27f,
                    "o2" to cc2 + MoleculeBuilder.norm(dir(-0.8f, -0.6f)) * 1.19f, "ho" to at(-0.1f, 1.72f),
                )
        // 3 and 4: carbon dioxide, off to the left, with the enol and then with acetone.
        val co = at(-3.1f, 0.25f)
        val axis = MoleculeBuilder.norm(dir(0.485f, 0.875f))
        val dioxide = mapOf("cc" to co, "oh" to co + axis * 1.16f, "o2" to co - axis * 1.16f)
        val ca3 = ck + dir(-0.861f, -0.51f) * 1.34f
        val ok3 = ck + dir(-0.011f, 1f) * 1.36f
        val enol =
            still + dioxide +
                mapOf("ca" to ca3, "ok" to ok3, "ho" to ok3 + MoleculeBuilder.norm(dir(-0.866f, 0.5f)) * O_H, "ha1" to ca3 + dir(-0.872f, 0.49f) * 1.08f, "ha2" to ca3 + dir(0.011f, -1f) * 1.08f)
        // Acetone: the carbon is a methyl group again; the H that was on oxygen comes onto its near face.
        val e1 = dir(-0.51f, 0.861f)
        val back = dir(-0.861f, -0.51f)

        fun third(phase: Float) = ca + (back * AXIAL + (e1 * cos(rad(phase)) + n * sin(rad(phase))) * RADIAL) * C_H
        val done = still + dioxide + mapOf("ca" to ca, "ok" to ck + dir(-0.011f, 1f) * 1.22f, "ho" to third(90f), "ha1" to third(330f), "ha2" to third(210f))
        val fixed = listOf(bond("ck", "cm"), bond("cm", "m1"), bond("cm", "m2"), bond("cm", "m3"), bond("ca", "ha1"), bond("ca", "ha2"), bond("cc", "o2", order = 2))
        return reaction(
            "mech_decarboxylation",
            listOf(Term(1, "C4H6O3", "CH3COCH2COOH")), listOf(Term(1, "C3H6O", "CH3COCH3"), Term(1, "CO2")),
            L10n("加热", "heat"), ConditionKind.HEAT, emptyList(),
            listOf(
                step("一种 β-酮酸：3-氧代丁酸", "A β-keto acid: 3-oxobutanoic acid",
                    "脱羧（失去 CO₂）不是羧酸的普遍反应，只有在 –CO₂H 两个原子之外还有第二个羰基的化合物才会这样：只有取代的丙二酸和 β-酮酸受热时失去 CO₂。这里画的是 3-氧代丁酸，酮羰基和 –CO₂H 之间隔着一个碳。",
                    "Decarboxylation (loss of CO₂) is not a general reaction of carboxylic acids. It is unique to compounds that have a second carbonyl group two atoms away from the –CO₂H: only substituted malonic acids and β-keto acids lose CO₂ on heating. The acid drawn here is 3-oxobutanoic acid, with one carbon between the ketone carbonyl and the –CO₂H.",
                    cast.frame(start, fixed + bond("ck", "ok", order = 2) + bond("ck", "ca") + bond("ca", "cc") + bond("cc", "oh") + bond("oh", "ho"))),
                step("六个原子围成一圈", "Six atoms in a ring",
                    "脱羧经过一个环状的机理。羧基上的 H 转到酮的氧上（金色虚线）；红色虚线是就要断开的三处：羧基的 O—H 键、连着羧基碳的那个 C—C 键，和酮的 C=O 里的一根。电子沿着这个环挪了一圈。所以第二个羰基必须在恰好合适的位置上。",
                    "The decarboxylation occurs by a cyclic mechanism. The H of the carboxyl group goes to the ketone oxygen (gold dashes); red dashes mark the three bonds about to break: the O–H of the carboxyl group, the C–C bond to the carboxyl carbon and one bond of the ketone C=O. The electrons move round the ring. That is why a second carbonyl group has to be appropriately positioned.",
                    cast.frame(half, fixed + bond("ck", "ok", order = 2, mark = BondMark.BREAK_ONE) + bond("ck", "ca") + bond("ca", "cc", mark = BondMark.BREAK) + bond("cc", "oh") + bond("oh", "ho", mark = BondMark.BREAK) + bond("ok", "ho", mark = BondMark.FORMING))),
                step("CO₂ 和烯醇", "CO₂ and an enol",
                    "CO₂ 离开了：原来连着 H 的那个氧，现在和碳之间是双键（金色）。最先生成的不是酮，而是烯醇：C=C 双键和 O—H 键也是新的（金色）。",
                    "CO₂ has left: the oxygen that held the H is now double-bonded to carbon (gold). The initial product is not the ketone but an enol: the C=C double bond and the O–H bond are new too (gold).",
                    cast.frame(enol, fixed + bond("ck", "ok") + bond("ck", "ca", order = 2, mark = BondMark.NEW) + bond("ok", "ho", mark = BondMark.NEW) + bond("cc", "oh", order = 2, mark = BondMark.NEW))),
                step("烯醇变成酮：丙酮", "The enol becomes the ketone: acetone",
                    "烯醇再变成酮，这里是丙酮（丙酮和它的烯醇怎样互变，另有一张机理卡）。乙酰乙酸酯合成最后靠的就是这一步：烷基化以后的乙酰乙酸酯与盐酸水溶液共热，水解成 β-酮酸，β-酮酸再脱羧，得到酮。这样，卤代烷变成了多三个碳的甲基酮。",
                    "The enol then becomes the ketone, here acetone (how acetone and its enol interconvert has a mechanism card of its own). The acetoacetic ester synthesis ends with this step: on heating with aqueous HCl the alkylated acetoacetic ester is hydrolysed to a β-keto acid, which then loses CO₂ to give a ketone. In this way an alkyl halide becomes a methyl ketone with three more carbons.",
                    cast.frame(done, fixed + bond("ck", "ok", order = 2, mark = BondMark.NEW) + bond("ck", "ca") + bond("ca", "ho", mark = BondMark.NEW) + bond("cc", "oh", order = 2, mark = BondMark.NEW))),
            ),
            L10n(
                "丙二酸酯合成的最后一步是同一种脱羧：烷基化的丙二酸酯与盐酸水溶液共热，两个酯基水解，再失去 CO₂，得到取代的一元羧酸，最先生成的同样是烯醇。丙二酸酯合成把卤代烃变成多两个碳的羧酸（RX → RCH₂CO₂H）；乙酰乙酸酯合成把卤代烃变成多三个碳的甲基酮。「生成烯醇负离子、烷基化、水解并脱羧」这三步，适用于所有带酸性 α 氢的 β-酮酯。",
                "The malonic ester synthesis ends with the same kind of decarboxylation: on heating with aqueous HCl an alkylated malonic ester has its two ester groups hydrolysed and then loses CO₂ to give a substituted monocarboxylic acid, again by way of an enol. The malonic ester synthesis turns an alkyl halide into a carboxylic acid with two more carbons (RX → RCH₂CO₂H); the acetoacetic ester synthesis turns an alkyl halide into a methyl ketone with three more carbons. The three-step sequence of enolate ion formation, alkylation and hydrolysis/decarboxylation applies to all β-keto esters with acidic α hydrogens.",
            ),
            L10n(
                "β-酮酸受热失去 CO₂，得到酮。",
                "A β-keto acid loses CO₂ on heating and gives a ketone.",
            ),
            openstax("22.7", "Alkylation of Enolate Ions"),
        )
    }

    // ---- Acid-catalysed opening of an epoxide: C6H10O + H3O⁺ + H2O → C6H12O2 + H3O⁺ (v1.105.0) ----

    /**
     * The textbook's first scheme: 1,2-epoxycyclohexane is protonated, water attacks one ring carbon from the side
     * opposite the oxygen, and the oxonium ion gives its extra H to water: trans-1,2-cyclohexanediol and H3O⁺ again.
     * Every statement is from McMurry §18.5 (read 2026-12-12). The ring is drawn as in [bromonium]: flat, C1–C2 in front.
     */
    private fun epoxideOpening(): Reaction {
        val cast =
            Cast(
                "c1" to "C", "c2" to "C", "c3" to "C", "c4" to "C", "c5" to "C", "c6" to "C", "h1" to "H", "h2" to "H",
                "h3a" to "H", "h3b" to "H", "h4a" to "H", "h4b" to "H", "h5a" to "H", "h5b" to "H", "h6a" to "H", "h6b" to "H",
                "oe" to "O", "hp" to "H", "oa" to "O", "ha1" to "H", "ha2" to "H", "ow" to "O", "hw1" to "H", "hw2" to "H",
                tilt = VIEW_TILT,
            )
        val up = Vec3(0f, 1f, 0f)
        val front = 1.0f
        val lift = 0.6f

        fun outward(p: Vec3, a: Vec3, b: Vec3) = MoleculeBuilder.norm((MoleculeBuilder.norm(a - p) + MoleculeBuilder.norm(b - p)) * -1f)
        // The ring is drawn as a flat hexagon (the textbook draws it that way too); the epoxide oxygen is under C1–C2.
        val c =
            mapOf(
                "c1" to Vec3(-0.75f, lift, front), "c2" to Vec3(0.75f, lift, front), "c3" to Vec3(1.5f, lift, front - 1.30f),
                "c4" to Vec3(0.75f, lift, front - 2.60f), "c5" to Vec3(-0.75f, lift, front - 2.60f), "c6" to Vec3(-1.5f, lift, front - 1.30f),
            )
        val c1 = c.getValue("c1")
        val c2 = c.getValue("c2")
        val out1 = outward(c1, c2, c.getValue("c6"))
        val out2 = outward(c2, c1, c.getValue("c3"))

        /** The ten H; [tip1] and [tip2] say how far the H of C1 and of C2 leans up (+) or down (−) out of the ring's plane. */
        fun hydrogens(tip1: Float, tip2: Float): Map<String, Vec3> {
            fun pair(carbon: String, a: String, b: String, above: String, below: String): Map<String, Vec3> {
                val e = outward(c.getValue(carbon), c.getValue(a), c.getValue(b))
                return mapOf(above to c.getValue(carbon) + (e * 0.577f + up * 0.816f) * C_H, below to c.getValue(carbon) + (e * 0.577f - up * 0.816f) * C_H)
            }
            return pair("c3", "c2", "c4", "h3a", "h3b") + pair("c4", "c3", "c5", "h4a", "h4b") + pair("c5", "c4", "c6", "h5a", "h5b") + pair("c6", "c5", "c1", "h6a", "h6b") +
                mapOf("h1" to c1 + MoleculeBuilder.norm(out1 + up * tip1) * C_H, "h2" to c2 + MoleculeBuilder.norm(out2 + up * tip2) * C_H)
        }

        fun under(x: Float, y: Float) = Vec3(x, lift + y, front)

        /** The acid's oxygen with the two H it keeps; the H it gives away is "hp". */
        fun acid(o: Vec3) =
            mapOf(
                "oa" to o, "ha1" to o + MoleculeBuilder.norm(Vec3(0.94f, -0.33f, 0f)) * 0.98f,
                "ha2" to o + MoleculeBuilder.norm(Vec3(-0.47f, -0.33f, 0.814f)) * 0.98f,
            )

        /** The same oxygen once it is beside the ring, its two H turned away from [toward]. */
        fun acidFacing(o: Vec3, toward: Vec3): Map<String, Vec3> {
            val t = MoleculeBuilder.norm(toward - o)
            val helper = if (kotlin.math.abs(t.y) < 0.9f) up else X
            val u = MoleculeBuilder.norm(helper - t * MoleculeBuilder.dot(helper, t))
            val v = MoleculeBuilder.cross(t, u)
            return mapOf(
                "oa" to o, "ha1" to o + MoleculeBuilder.norm(t * -0.33f + u * 0.94f) * 0.98f,
                "ha2" to o + MoleculeBuilder.norm(t * -0.33f + (u * -0.5f + v * 0.866f) * 0.94f) * 0.98f,
            )
        }

        /** The water that attacks, its two H pointing up and apart. */
        fun water(o: Vec3) =
            mapOf("ow" to o, "hw1" to o + MoleculeBuilder.norm(Vec3(0.8f, 0.6f, 0f)) * O_H, "hw2" to o + MoleculeBuilder.norm(Vec3(-0.8f, 0.6f, 0f)) * O_H)
        // Opposite the C1–O bond of the epoxide: the back side of C1, above the ring and a little to the left.
        val above1 = MoleculeBuilder.norm(Vec3(-0.52f, 0.86f, 0f))
        val rest = Vec3(-3.5f, lift - 1.3f, 1.6f)
        val epoxide = c + hydrogens(0.45f, 0.45f) + mapOf("oe" to under(0f, -1.24f))
        val down = Vec3(0f, -0.8f, 0.6f)
        // 1: H3O⁺ under the epoxide oxygen, water above C1. 2: the proton half way. 3: the protonated epoxide.
        val start = epoxide + mapOf("hp" to under(0f, -2.92f)) + acid(under(0f, -3.9f)) + water(c1 + above1 * 3.3f)
        val give = epoxide + mapOf("hp" to under(0f, -2.38f)) + acid(under(0f, -3.65f)) + water(c1 + above1 * 3.3f)
        val onium = epoxide + mapOf("hp" to under(0f, -1.24f) + down * O_H) + acid(rest) + water(c1 + above1 * 3.3f)
        // 4: water comes down on C1; the oxygen below lets go of C1 and stays on C2.
        val oe4 = under(0.35f, -1.30f)
        val attack = c + hydrogens(0.2f, 0.45f) + mapOf("oe" to oe4, "hp" to oe4 + down * O_H) + acid(rest) + water(c1 + above1 * 2.2f)
        // 5 and 6: the diol: O–H up on C1, O–H down on C2. The oxonium oxygen's second H leaves along b1.
        val d1 = out1 * 0.577f + up * 0.816f
        val d2 = out2 * 0.577f - up * 0.816f
        val ow = c1 + d1 * 1.43f
        val oe = c2 + d2 * 1.43f
        val a1 = MoleculeBuilder.norm(out1 * 0.816f - up * 0.2f)
        val p1 = a1 - d1 * MoleculeBuilder.dot(a1, d1)
        val p2 = p1 * cos(rad(120f)) - MoleculeBuilder.cross(d1, p1) * sin(rad(120f))
        val b1 = MoleculeBuilder.norm(d1 * 0.33f + MoleculeBuilder.norm(p2) * 0.94f)
        // QA #22 (q22-1): the added water's two H swap slots and turn −50° about C1–O: the H that leaves goes out to the left, clear of C6's H.
        val stays = about(b1, d1, -50f)
        val leaves = about(a1, d1, -50f)
        val diol =
            c + hydrogens(-1.414f, 1.414f) +
                mapOf("oe" to oe, "hp" to oe + MoleculeBuilder.norm(out2 * 0.816f + up * 0.2f) * O_H, "ow" to ow, "hw1" to ow + stays * O_H)
        val take = diol + mapOf("hw2" to ow + leaves * 1.10f) + acidFacing(ow + leaves * 2.55f, ow)
        val done = diol + mapOf("hw2" to ow + leaves * 1.77f) + acidFacing(ow + leaves * 2.75f, ow)

        // The whole picture is turned 20° about the vertical, so that the water above C1 is not seen in front of the ring
        // (polish/epoxide_opening_layout.py: a search over the turn and the tilt for the least overlap on screen).
        fun turned(p: Map<String, Vec3>): Map<String, Vec3> {
            val cs = cos(rad(-20f))
            val sn = sin(rad(-20f))
            return p.mapValues { (_, q) -> Vec3(q.x * cs + q.z * sn, q.y, -q.x * sn + q.z * cs) }
        }
        val still =
            listOf(
                bond("c1", "c2"), bond("c2", "c3"), bond("c3", "c4"), bond("c4", "c5"), bond("c5", "c6"), bond("c6", "c1"),
                bond("c1", "h1"), bond("c2", "h2"), bond("c3", "h3a"), bond("c3", "h3b"), bond("c4", "h4a"), bond("c4", "h4b"),
                bond("c5", "h5a"), bond("c5", "h5b"), bond("c6", "h6a"), bond("c6", "h6b"),
                bond("oa", "ha1"), bond("oa", "ha2"), bond("ow", "hw1"), bond("c2", "oe"),
            )
        return reaction(
            "mech_epoxide_opening",
            listOf(Term(1, "C6H10O"), Term(1, "H3O", "H₃O⁺"), Term(1, "H2O")), listOf(Term(1, "C6H12O2", "C6H10(OH)2"), Term(1, "H3O", "H₃O⁺")),
            L10n("稀酸水溶液，室温", "dilute aqueous acid, room temperature"), ConditionKind.NOTE, emptyList(),
            listOf(
                step("环氧化物、H₃O⁺ 和水", "An epoxide, H₃O⁺ and water",
                    "环氧化物和别的醚一样能被酸断开，但条件温和得多，因为三元环有环张力：室温下的稀酸水溶液就足以让它水解。这里画的是教材里的例子 1,2-环氧环己烷：六元环平放着，环氧的氧在靠前那条边的下方，H₃O⁺ 在它下面，一个水分子在环的上方。",
                    "Epoxides are cleaved by acid just as other ethers are, but under much milder conditions because of ring strain: dilute aqueous acid at room temperature is enough to hydrolyse them. The epoxide drawn is the textbook's example, 1,2-epoxycyclohexane: the six-membered ring lies flat, the epoxide oxygen is below its front edge, H₃O⁺ is under that oxygen and a water molecule is above the ring.",
                    cast.frame(turned(start), still + bond("c1", "oe") + bond("oa", "hp") + bond("ow", "hw2"), charges = mapOf("oa" to 1))),
                step("酸把 H⁺ 交给环氧的氧", "The acid gives H⁺ to the epoxide oxygen",
                    "环氧的氧先接受一个质子。金色虚线是氧和 H 之间正在形成的键，红色虚线是 H₃O⁺ 里就要断开的 O—H 键。",
                    "The epoxide oxygen is protonated first. Gold dashes are the bond being made between that oxygen and the H, red dashes the O–H bond of H₃O⁺ that is about to break.",
                    cast.frame(turned(give), still + bond("c1", "oe") + bond("ow", "hw2") + bond("oe", "hp", mark = BondMark.FORMING) + bond("oa", "hp", mark = BondMark.BREAK), charges = mapOf("oa" to 1))),
                step("质子化的环氧化物", "The protonated epoxide",
                    "氧上多了一个 H，带正电：这是质子化的环氧化物，亲核试剂进攻的就是它。交出质子的那个水分子退到左边。",
                    "The oxygen now carries an H and a positive charge: the protonated epoxide, which is what the nucleophile attacks. The water molecule that gave up the proton has moved off to the left.",
                    cast.frame(turned(onium), still + bond("c1", "oe") + bond("ow", "hw2") + bond("oe", "hp", mark = BondMark.NEW), charges = mapOf("oe" to 1))),
                step("水从背面进攻", "Water attacks from the back side",
                    "亲核试剂（这里是水）从环氧的氧的背面进攻一个环氧碳（金色虚线），方式像 SN2；这个碳和氧之间的键断开（红色虚线），三元环打开。",
                    "The nucleophile, here water, attacks one epoxide carbon from the side opposite the epoxide oxygen (gold dashes), an SN2-like backside attack; the bond between that carbon and the oxygen breaks (red dashes) and the three-membered ring opens.",
                    cast.frame(turned(attack), still + bond("ow", "hw2") + bond("oe", "hp", mark = BondMark.NEW) + bond("c1", "ow", mark = BondMark.FORMING) + bond("c1", "oe", mark = BondMark.BREAK), charges = mapOf("oe" to 1))),
                step("水取走多出来的 H⁺", "Water takes the extra H⁺",
                    "加上去的水的氧连着两个 H，带正电。一个水分子从它那里取走一个 H⁺（金色虚线是正在形成的键，红色虚线是就要断开的 O—H 键）。",
                    "The oxygen of the water that added carries two H and a positive charge. A water molecule takes one H⁺ from it (gold dashes: the bond being made; red dashes: the O–H bond about to break).",
                    cast.frame(turned(take), still + bond("oe", "hp", mark = BondMark.NEW) + bond("c1", "ow", mark = BondMark.NEW) + bond("oa", "hw2", mark = BondMark.FORMING) + bond("ow", "hw2", mark = BondMark.BREAK), charges = mapOf("ow" to 1))),
                step("反式-1,2-环己二醇", "trans-1,2-Cyclohexanediol",
                    "两个 –OH 一个在环的上面，一个在环的下面：产物是反式的 1,2-二醇。1,2-二醇也叫邻二醇（vicinal glycol）：vicinal 的意思是「相邻」，glycol 就是二醇。H₃O⁺ 又回来了：酸只起催化作用。",
                    "One –OH is above the ring and one below it: the product is a trans-1,2-diol. 1,2-Diols are also called vicinal glycols: vicinal means “adjacent”, and a glycol is a diol. H₃O⁺ is back: the acid acts only as a catalyst.",
                    cast.frame(turned(done), still + bond("oe", "hp", mark = BondMark.NEW) + bond("c1", "ow", mark = BondMark.NEW) + bond("oa", "hw2", mark = BondMark.NEW), charges = mapOf("oa" to 1))),
            ),
            L10n(
                "除了 H₃O⁺，别的酸也能打开环氧化物：用无水 HX，得到反式的卤代醇。不对称的环氧化物在哪个碳上被进攻，要看它的结构，而且常常得到混合物：两个环氧碳都是伯碳或仲碳时，亲核试剂主要进攻取代较少的碳（像 SN2 的结果）；有一个是叔碳时，主要进攻取代较多的碳（像 SN1 的结果）。例如 1,2-环氧丙烷和 HCl 主要生成 1-氯-2-丙醇，2-甲基-1,2-环氧丙烷主要生成 2-氯-2-甲基-1-丙醇。酸催化开环的过渡态几何形状像 SN2，却带有很强的 SN1 式的碳正离子性质。和别的醚不同，环氧化物还能被碱和亲核试剂打开：那是典型的 SN2 反应，进攻位阻较小的环氧碳。",
                "Acids other than H₃O⁺ open epoxides too: anhydrous HX gives a trans halohydrin. Which carbon of an unsymmetrical epoxide is attacked depends on its structure, and a mixture is often formed: when both epoxide carbons are primary or secondary, the nucleophile attacks mainly the less highly substituted one (an SN2-like result); when one is tertiary, mainly the more highly substituted one (an SN1-like result). 1,2-Epoxypropane and HCl give mainly 1-chloro-2-propanol, while 2-methyl-1,2-epoxypropane gives mainly 2-chloro-2-methyl-1-propanol. The transition state of the acid-catalysed opening has an SN2-like geometry but a high degree of SN1-like carbocation character. Unlike other ethers, epoxides are also opened by bases and nucleophiles: a typical SN2 reaction, at the less hindered epoxide carbon.",
            ),
            L10n(
                "1,2-环氧环己烷在稀酸水溶液里水解，得到反式-1,2-环己二醇（教材给的产率是 86%）。",
                "1,2-Epoxycyclohexane is hydrolysed in dilute aqueous acid to trans-1,2-cyclohexanediol (86% yield in the textbook).",
            ),
            openstax("18.5", "Reactions of Epoxides: Ring-Opening"),
            conditionSteps = setOf(1, 2, 3, 4),
        )
    }

    // ---- Claisen condensation: 2 CH3COOC2H5 + C2H5O⁻ → CH3COCH2COOC2H5 + C2H5OH + C2H5O⁻ (v1.106.0) ----

    /** [v] turned by [degrees] about the axis [n]. */
    private fun about(v: Vec3, n: Vec3, degrees: Float): Vec3 {
        val k = MoleculeBuilder.norm(n)
        val t = rad(degrees)
        return v * cos(t) + MoleculeBuilder.cross(k, v) * sin(t) + k * (MoleculeBuilder.dot(k, v) * (1f - cos(t)))
    }

    /** The ethyl group on the oxygen at [o] whose other neighbour is at [q]: in the plane with normal [n], zigzag, ids e<tag>, f<tag> and their H. */
    private fun ethylOn(tag: String, o: Vec3, q: Vec3, n: Vec3, side: Float): Map<String, Vec3> {
        val e = o + about(MoleculeBuilder.norm(q - o), n, side) * 1.43f
        val f = e + about(MoleculeBuilder.norm(o - e), n, -kotlin.math.sign(side) * 109.5f) * 1.53f
        val (h1, h2) = twoH(e, o, f, C_H)
        return mapOf("e$tag" to e, "f$tag" to f, "e${tag}1" to h1, "e${tag}2" to h2) + methyl(listOf("f${tag}1", "f${tag}2", "f${tag}3"), f, e)
    }

    /** Ethyl acetate flat in the plane with normal [n]: carbonyl C c<tag> at [c], its CH3 (m<tag>) along [towardsMethyl]; the ethyl is on the C=O side (the Z conformation). */
    private fun ethylAcetate(tag: String, c: Vec3, towardsMethyl: Vec3, n: Vec3, sign: Float): Map<String, Vec3> {
        val dm = MoleculeBuilder.norm(towardsMethyl)
        val q = c + about(dm, n, -sign * 120f) * 1.34f
        return mapOf("c$tag" to c, "o$tag" to c + about(dm, n, sign * 120f) * 1.21f, "m$tag" to c + dm * 1.50f, "q$tag" to q) + ethylOn(tag, q, c, n, -sign * 115f)
    }

    /**
     * McMurry §23.7, Figure 23.5 (read 2026-12-14): ethoxide takes an α-H of ethyl acetate (a), the ester enolate adds to the
     * carbonyl carbon of a second ethyl acetate (b), and the tetrahedral intermediate expels ethoxide: ethyl acetoacetate.
     * The figure's last two steps (ethoxide takes the doubly activated H, H₃O⁺ puts it back) are told in the text only.
     * Not tilted: b lies in a plane facing up and towards the viewer and a comes in along that plane's normal. Every number
     * is from factory polish/claisen_layout.py (a search for the least overlap on screen, as the emulator shows the Volume).
     */
    private fun claisen(): Reaction {
        val cast =
            Cast(
                "ca" to "C", "oa" to "O", "qa" to "O", "ma" to "C", "ma1" to "H", "ma2" to "H", "ma3" to "H",
                "ea" to "C", "fa" to "C", "ea1" to "H", "ea2" to "H", "fa1" to "H", "fa2" to "H", "fa3" to "H",
                "cb" to "C", "ob" to "O", "qb" to "O", "mb" to "C", "mb1" to "H", "mb2" to "H", "mb3" to "H",
                "eb" to "C", "fb" to "C", "eb1" to "H", "eb2" to "H", "fb1" to "H", "fb2" to "H", "fb3" to "H",
                "qx" to "O", "ex" to "C", "fx" to "C", "ex1" to "H", "ex2" to "H", "fx1" to "H", "fx2" to "H", "fx3" to "H",
            )
        val z = Vec3(0f, 0f, 1f)
        val nb = Vec3(0f, cos(rad(45f)), sin(rad(45f)))
        val cb = Vec3(0.27f, -0.85f, -0.31f)
        val acceptor = ethylAcetate("b", cb, about(about(X, nb, 45f), nb, 120f), nb, -1f).let { it + methyl(listOf("mb1", "mb2", "mb3"), it.getValue("mb"), cb, 105f) }
        // a: its α-carbon ma; the carbonyl carbon is 109.5° from −nb, so one α-H (later the lone pair) points at b.
        val toCarbonyl = MoleculeBuilder.norm(nb * AXIAL + X * RADIAL)
        val planeA = about(MoleculeBuilder.norm(MoleculeBuilder.cross(toCarbonyl, nb)), toCarbonyl, 300f)

        /** Ethyl acetate a with its α-carbon at [ma]; second: the direction of the α-H that is taken. */
        fun donor(ma: Vec3): Pair<Map<String, Vec3>, Vec3> {
            val ca = ma + toCarbonyl * 1.50f
            val phase = (0 until 360 step 2).maxBy { MoleculeBuilder.dot(tripod(ma - ca, it.toFloat())[0], nb * -1f) }.toFloat()
            val hs = tripod(ma - ca, phase)
            return ethylAcetate("a", ca, toCarbonyl * -1f, planeA, 1f) + mapOf("ma1" to ma + hs[0] * C_H, "ma2" to ma + hs[1] * C_H, "ma3" to ma + hs[2] * C_H) to hs[0]
        }
        fun ethoxide(o: Vec3, toward: Vec3) = mapOf("qx" to o) + ethylOn("x", o, toward, z, 115f)
        val p1 = cb + Vec3(-3.13f, 2.1f, 1.16f)
        val (apart, h) = donor(p1)
        val start = acceptor + apart + ethoxide(p1 + h * (C_H + 2.0f), p1)
        val taking = acceptor + apart + mapOf("ma1" to p1 + h * 1.28f) + ethoxide(p1 + h * 2.58f, p1)
        // Ethanol waits on the left from step 3 on.
        val qx = Vec3(-4.76f, 0.42f, -3.2f)
        val oh = Vec3(cos(rad(240f)), sin(rad(240f)), 0f)
        val ethanol = ethoxide(qx, qx + oh) + mapOf("ma1" to qx + oh * O_H)
        fun enolate(ma: Vec3) = donor(ma).first - "ma1"
        val attack = acceptor + enolate(cb + nb * 2.3f) + ethanol
        // The tetrahedral carbon: b's three old bonds bend away from a.
        fun bent(id: String): Vec3 {
            val d = MoleculeBuilder.norm(acceptor.getValue(id) - cb)
            return MoleculeBuilder.norm(nb * -AXIAL + MoleculeBuilder.norm(d - nb * MoleculeBuilder.dot(d, nb)) * RADIAL)
        }
        val bo = bent("ob")
        val bm = bent("mb")
        val bq = bent("qb")
        fun carbonyl(o: Vec3, m: Vec3, oLength: Float) = mapOf("cb" to cb, "ob" to cb + o * oLength, "mb" to cb + m * 1.50f) + methyl(listOf("mb1", "mb2", "mb3"), cb + m * 1.50f, cb, 105f)
        val qb4 = cb + bq * 1.47f
        val tetrahedral = carbonyl(bo, bm, 1.40f) + mapOf("qb" to qb4) + ethylOn("b", qb4, cb, about(MoleculeBuilder.norm(MoleculeBuilder.cross(bq, bo)), bq, 30f), -115f) + enolate(cb + nb * 1.54f) + ethanol
        // The product: b's carbon flat again, with a along nb; the ethoxide that left is on its own at the bottom right.
        val side = about(MoleculeBuilder.norm(bo - nb * MoleculeBuilder.dot(bo, nb)), nb, 345f)
        val gone = Vec3(1.69f, -3.9f, -1.24f)
        val done =
            carbonyl(nb * -0.5f + side * 0.866f, nb * -0.5f - side * 0.866f, 1.21f) + mapOf("qb" to gone) +
                ethylOn("b", gone, gone + Vec3(cos(rad(165f)), sin(rad(165f)), 0f), z, -115f) + enolate(cb + nb * 1.51f) + ethanol
        fun ester(t: String) =
            listOf(
                bond("c$t", "o$t", order = 2), bond("c$t", "q$t"), bond("q$t", "e$t"), bond("e$t", "f$t"), bond("e$t", "e${t}1"), bond("e$t", "e${t}2"),
                bond("f$t", "f${t}1"), bond("f$t", "f${t}2"), bond("f$t", "f${t}3"), bond("c$t", "m$t"), bond("m$t", "m${t}2"), bond("m$t", "m${t}3"),
            )
        val ethyl = listOf(bond("qx", "ex"), bond("ex", "fx"), bond("ex", "ex1"), bond("ex", "ex2"), bond("fx", "fx1"), bond("fx", "fx2"), bond("fx", "fx3"))
        val base = ester("a") + ester("b") + bond("mb", "mb1") + ethyl
        val opened = base.without("cb", "qb").mark("cb", "ob", BondMark.NONE, order = 1)
        return reaction(
            "mech_claisen",
            listOf(Term(2, "C4H8O2", "CH3COOC2H5"), Term(1, "C2H5O", "C2H5O⁻")),
            listOf(Term(1, "C6H10O3", "CH3COCH2COOC2H5"), Term(1, "C2H6O", "C2H5OH"), Term(1, "C2H5O", "C2H5O⁻")),
            L10n("乙醇钠，乙醇；最后加 H₃O⁺", "NaOEt in ethanol, then H₃O⁺"), ConditionKind.NOTE, emptyList(),
            listOf(
                step("两个乙酸乙酯分子和乙氧基负离子", "Two ethyl acetate molecules and ethoxide",
                    "酯和醛、酮一样有弱酸性：羰基旁边 α-碳上的氢能被碱夺走。乙酸乙酯用一份乙醇钠处理，两个分子缩合成一个 β-酮酸酯——乙酰乙酸乙酯。两个酯分子之间的这个反应叫克莱森缩合。",
                    "Esters, like aldehydes and ketones, are weakly acidic: a base can take a hydrogen from the α-carbon next to the carbonyl group. Treated with one equivalent of sodium ethoxide, two molecules of ethyl acetate condense to a β-keto ester, ethyl acetoacetate. This reaction between two ester molecules is the Claisen condensation.",
                    cast.frame(start, base + bond("ma", "ma1"), charges = mapOf("qx" to -1))),
                step("乙氧基负离子夺走一个 α-H", "Ethoxide takes one α-H",
                    "乙氧基负离子的氧去接 α-H（金色虚线），C—H 键就要断开（红色虚线），成键的一对电子留在碳上。",
                    "The oxygen of ethoxide reaches for an α-H (gold dashes); the C–H bond is about to break (red dashes) and its pair of electrons stays on the carbon.",
                    cast.frame(taking, base + bond("ma", "ma1", mark = BondMark.BREAK) + bond("qx", "ma1", mark = BondMark.FORMING), charges = mapOf("qx" to -1))),
                step("烯醇负离子进攻另一个酯", "The enolate attacks the other ester",
                    "得到一分子乙醇和酯的烯醇负离子。它的负电荷由 α-碳和羰基的氧分担，这里画成落在碳上的那种写法。这个碳进攻另一个酯分子的羰基碳（金色虚线），那里 C=O 的一对电子退到氧上（红色虚线）。到这一步，和羟醛缩合一样是亲核加成。",
                    "This gives a molecule of ethanol and the ester enolate. Its charge is shared by the α-carbon and the carbonyl oxygen; it is drawn here in the form with the charge on carbon. That carbon attacks the carbonyl carbon of the second ester molecule (gold dashes), while a pair of that C=O moves onto oxygen (red dashes). So far it is a nucleophilic addition, as in the aldol condensation.",
                    cast.frame(attack, base.mark("cb", "ob", BondMark.BREAK_ONE) + bond("qx", "ma1", mark = BondMark.NEW) + bond("ma", "cb", mark = BondMark.FORMING), charges = mapOf("ma" to -1))),
                step("四面体中间体赶走乙氧基负离子", "The tetrahedral intermediate expels ethoxide",
                    "被进攻的碳变成了四面体，氧带负电。和羟醛缩合不同的就在这里：羟醛反应的这个中间体接上 H⁺ 成醇；酯的这个中间体却赶走一个烷氧基负离子——这里是乙氧基负离子（红色虚线是就要断开的 C—O 键），C=O 重新形成，结果是酰基取代。",
                    "The carbon that was attacked is now tetrahedral and its oxygen is negative. This is the one difference from the aldol condensation: there the tetrahedral intermediate is protonated to give an alcohol; here it expels an alkoxide leaving group, ethoxide (the red dashes are the C–O bond about to break), and C=O forms again: an acyl substitution.",
                    cast.frame(tetrahedral, opened + bond("cb", "qb", mark = BondMark.BREAK) + bond("qx", "ma1") + bond("ma", "cb", mark = BondMark.NEW), charges = mapOf("ob" to -1))),
                step("乙酰乙酸乙酯", "Ethyl acetoacetate",
                    "得到乙酰乙酸乙酯，一个 β-酮酸酯：两个 C=O 中间夹着一个 CH₂。这个 CH₂ 上的氢被两个羰基同时活化，酸性很强，乙氧基负离子的碱性足以把它夺走（画面没有画这一步）。所以碱要用足一整份，不能只用催化量；这一步去质子也把平衡完全推向产物，产率通常很高。最后加酸（H₃O⁺）把这个 H 还回去，得到乙酰乙酸乙酯（书上的产率是 75%）。",
                    "The product is ethyl acetoacetate, a β-keto ester: a CH₂ between two C=O groups. A hydrogen on that CH₂ is doubly activated and highly acidic, and ethoxide is basic enough to take it (not drawn). That is why a full equivalent of base is needed rather than a catalytic amount; this deprotonation also drives the equilibrium completely to the product side, so yields are usually high. Acid (H₃O⁺) added at the end puts the H back and gives ethyl acetoacetate (75 % in the book's example).",
                    cast.frame(done, opened.mark("cb", "ob", BondMark.NEW, order = 2) + bond("qx", "ma1", mark = BondMark.NEW) + bond("ma", "cb", mark = BondMark.NEW), charges = mapOf("qb" to -1))),
            ),
            L10n(
                "克莱森缩合：有 α-H 的酯在一份醇钠作用下，一个分子的 α-碳连到另一个分子的羰基碳上，失去一分子醇，生成 β-酮酸酯。机理和羟醛缩合相似，区别只在四面体中间体的去向：羟醛反应里它接上 H⁺ 成醇，克莱森缩合里它赶走烷氧基。这个反应是可逆的：β-酮酸酯也能被碱切成两段。乙酰乙酸乙酯再经过烷基化、水解和脱羧，就是「β-酮酸脱羧」卡里讲的乙酰乙酸酯合成。",
                "The Claisen condensation: with one equivalent of an alkoxide base, the α-carbon of one ester molecule that has an α-H bonds to the carbonyl carbon of another, an alcohol is lost and a β-keto ester forms. The mechanism is like the aldol condensation's; only the fate of the tetrahedral intermediate differs: protonated to an alcohol in the aldol reaction, expelling an alkoxide in the Claisen condensation. The reaction is reversible: a β-keto ester can be cleaved by base into two fragments. Alkylated, hydrolysed and decarboxylated, ethyl acetoacetate gives the acetoacetic ester synthesis of the β-keto acid decarboxylation card.",
            ),
            L10n(
                "两分子酯缩合成一分子 β-酮酸酯和一分子醇。",
                "Two molecules of ester condense to one of β-keto ester and one of alcohol.",
            ),
            both(openstax("23.7", "The Claisen Condensation Reaction"), openstax("22.7", "Alkylation of Enolate Ions")),
            conditionSteps = setOf(1, 2, 3),
        )
    }

    // ---- Acetal formation: CH3COCH3 + 2 CH3OH (H⁺) → (CH3)2C(OCH3)2 + H2O (v1.106.0) ----

    /** A methoxy group or methanol on the oxygen at [o], whose bond or lone pair points at [toward]: methyl C [tag] (H tag1..3) and, unless [h] is null, the O–H hydrogen [h]. */
    private fun methoxy(o: Vec3, toward: Vec3, phase: Float, tag: String, h: String?): Map<String, Vec3> {
        val t = tripod(o - toward, phase)
        val cm = o + t[0] * 1.43f
        return mapOf(tag to cm) + methyl(listOf("${tag}1", "${tag}2", "${tag}3"), cm, o) + (if (h == null) emptyMap() else mapOf(h to o + t[1] * O_H))
    }

    /**
     * McMurry §19.10, Figure 19.11 (read 2026-12-14): the carbonyl O is protonated, an alcohol adds, the protonated
     * hemiacetal loses H⁺; the hemiacetal's –OH is protonated and leaves as water (E1-like), giving an oxonium ion; a
     * second alcohol adds and the protonated acetal loses H⁺. Drawn with acetone and methanol (the book's example is
     * cyclohexanone). Not tilted; every number is from factory polish/acetal_layout.py.
     */
    private fun acetal(): Reaction {
        val cast =
            Cast(
                "c" to "C", "o" to "O", "m1" to "C", "m2" to "C", "h1a" to "H", "h1b" to "H", "h1c" to "H", "h2a" to "H", "h2b" to "H", "h2c" to "H",
                "hp" to "H",
                "p" to "O", "k" to "C", "k1" to "H", "k2" to "H", "k3" to "H", "hq" to "H",
                "r" to "O", "j" to "C", "j1" to "H", "j2" to "H", "j3" to "H", "hr" to "H",
            )
        val up = Vec3(0f, 1f, 0f)
        val z = Vec3(0f, 0f, 1f)
        val c = Vec3(0.54f, 0.56f, -0.75f)
        // The first methanol comes in along n, at right angles to the flat acetone.
        val n = about(z, up, 240f)
        val dO = about(across(n).first, n, 345f)
        val d1 = about(dO, n, 120f)
        val d2 = about(dO, n, -120f)
        fun bent(d: Vec3, axis: Vec3) = MoleculeBuilder.norm(axis * -AXIAL + MoleculeBuilder.norm(d - axis * MoleculeBuilder.dot(d, axis)) * RADIAL)
        fun methyls(e1: Vec3, e2: Vec3, length: Float = 1.50f) =
            mapOf("c" to c, "m1" to c + e1 * length, "m2" to c + e2 * length) +
                methyl(listOf("h1a", "h1b", "h1c"), c + e1 * length, c, 15f) + methyl(listOf("h2a", "h2b", "h2c"), c + e2 * length, c, 15f)
        val flat = methyls(d1, d2)
        val oFlat = c + dO * 1.21f
        val toH = about(dO * -1f, n, 120f)
        val r0 = Vec3(-3.76f, -2.35f, 0.4f)
        val waiting = methoxy(r0, r0 + MoleculeBuilder.norm(Vec3(1.27f, 1.3f, -0.09f)), 225f, "j", "hr") + ("r" to r0)
        fun firstMethanol(at: Vec3) = methoxy(at, c, 240f, "k", "hq") + ("p" to at)
        fun methoxyP(at: Vec3) = methoxy(at, c, 240f, "k", null) + ("p" to at)
        fun secondMethanol(at: Vec3) = methoxy(at, c, 165f, "j", "hr") + ("r" to at)
        val start = flat + mapOf("o" to oFlat, "hp" to oFlat + toH * (O_H + 1.6f)) + firstMethanol(c + n * 3.3f) + waiting
        val attack = flat + mapOf("o" to c + dO * 1.25f, "hp" to c + dO * 1.25f + toH * O_H) + firstMethanol(c + n * 2.2f) + waiting
        // Tetrahedral: the old bonds bend away from the methanol.
        val bo = bent(dO, n)
        val oT = c + bo * 1.43f
        val onO = tripod(oT - c, 75f)
        val tetrahedral = methyls(bent(d1, n), bent(d2, n), 1.53f) + mapOf("o" to oT, "hp" to oT + onO[0] * O_H)
        // The H⁺ on its way from the methanol oxygen to the –OH: 1.6 Å from both (any closer and it sits on the carbon).
        val pT = c + n * 1.48f
        val mid = (pT + oT) * 0.5f
        val half = kotlin.math.sqrt(MoleculeBuilder.dot(pT - oT, pT - oT)) / 2f
        val handing = tetrahedral + (firstMethanol(pT) - "hq") + waiting + ("hq" to mid + MoleculeBuilder.norm(mid - c) * kotlin.math.sqrt(1.6f * 1.6f - half * half))
        val ether = firstMethanol(c + n * 1.43f) - "hq"
        val oL = c + bo * 1.85f
        val onL = tripod(oL - c, 75f)
        val leaving = tetrahedral + ether + waiting + mapOf("o" to oL, "hp" to oL + onL[0] * O_H, "hq" to oL + onL[1] * O_H)
        // The oxonium ion is flat again, facing where the water left (u); the second methanol comes in along u.
        val u = bo
        val eP = MoleculeBuilder.norm(n - u * MoleculeBuilder.dot(n, u))
        val was1 = bent(d1, n).let { MoleculeBuilder.norm(it - u * MoleculeBuilder.dot(it, u)) }
        val (e1, e2) = listOf(about(eP, u, 120f), about(eP, u, -120f)).sortedBy { (it - was1).let { d -> MoleculeBuilder.dot(d, d) } }
        val w = Vec3(-4.23f, 3.06f, 1.16f)
        val wa = about(X, z, 60f)
        val water = mapOf("o" to w, "hp" to w + wa * O_H, "hq" to w + about(wa, z, 104.5f) * O_H)
        val oxonium = methyls(e1, e2) + methoxyP(c + eP * 1.28f) + water + secondMethanol(c + u * 2.2f)
        val sp3 = methyls(bent(e1, u), bent(e2, u), 1.53f) + methoxyP(c + bent(eP, u) * 1.43f) + water
        val done = sp3 + (secondMethanol(c + u * 1.43f) - "hr") + ("hr" to Vec3(-2.74f, 1.71f, 0.84f))
        val skeleton =
            listOf(
                bond("c", "m1"), bond("c", "m2"), bond("m1", "h1a"), bond("m1", "h1b"), bond("m1", "h1c"), bond("m2", "h2a"), bond("m2", "h2b"), bond("m2", "h2c"),
                bond("p", "k"), bond("k", "k1"), bond("k", "k2"), bond("k", "k3"), bond("r", "j"), bond("j", "j1"), bond("j", "j2"), bond("j", "j3"),
            )
        val water2 = listOf(bond("o", "hp"), bond("o", "hq"))
        return reaction(
            "mech_acetal",
            listOf(Term(1, "C3H6O", "CH3COCH3"), Term(2, "CH4O", "CH3OH"), Term(1, "H", "H⁺")),
            listOf(Term(1, "C5H12O2", "(CH3)2C(OCH3)2"), Term(1, "H2O", "H2O"), Term(1, "H", "H⁺")),
            L10n("酸催化，除去生成的水", "acid catalyst, water removed"), ConditionKind.CATALYST, listOf(ReactionType.ADDITION),
            listOf(
                step("丙酮、两分子甲醇和一点酸", "Acetone, two methanols and a little acid",
                    "醇和水一样是弱亲核试剂，在中性条件下加到醛、酮上很慢。有酸时就快了。这里的酸画成一个 H⁺。书上的例子是环己酮和甲醇（HCl 催化）；这里换成丙酮，原子少一些。",
                    "Alcohols, like water, are weak nucleophiles and add to aldehydes and ketones only slowly under neutral conditions. With acid it is fast. The acid is drawn here as a bare H⁺. The book's example is cyclohexanone with methanol and HCl; acetone is used here because it has fewer atoms.",
                    cast.frame(start, skeleton + bond("c", "o", order = 2) + bond("p", "hq") + bond("r", "hr"), charges = mapOf("hp" to 1), partial = mapOf("c" to 1, "o" to -1))),
                step("酸让羰基质子化，甲醇进攻", "Acid protonates the carbonyl; methanol attacks",
                    "H⁺ 接到羰基的氧上（画成带正电的氧），羰基的活性因此增大。甲醇的氧用一对孤对电子进攻羰基碳（金色虚线），C=O 的一对电子退到氧上（红色虚线）。",
                    "H⁺ adds to the carbonyl oxygen (drawn as a positive oxygen), and protonation makes the carbonyl group more reactive. The oxygen of methanol attacks the carbonyl carbon with a lone pair (gold dashes) while a pair of the C=O moves onto oxygen (red dashes).",
                    cast.frame(attack, skeleton + bond("c", "o", order = 2, mark = BondMark.BREAK_ONE) + bond("o", "hp", mark = BondMark.NEW) + bond("p", "hq") + bond("r", "hr") + bond("c", "p", mark = BondMark.FORMING), charges = mapOf("o" to 1))),
                step("半缩醛：H⁺ 从一个氧换到另一个氧", "The hemiacetal: H⁺ moves from one oxygen to the other",
                    "甲醇的氧连上了碳，这时它带正电；它失去 H⁺（红色虚线），剩下的是半缩醛：同一个碳上连着一个羟基和一个醚基（—OCH₃）。半缩醛的生成是可逆的，平衡通常偏向羰基化合物。有酸时反应还会往下走：H⁺ 接到 —OH 的氧上（金色虚线）。书上这是两步；这里画成一步，用的是同一个 H⁺。",
                    "The methanol oxygen is now bonded to the carbon and is positive; it loses H⁺ (red dashes), leaving a hemiacetal: a hydroxyl and an ether group (–OCH₃) on one carbon. Hemiacetals form reversibly, and the equilibrium normally favours the carbonyl compound. In acid the reaction goes further: H⁺ adds to the oxygen of the –OH (gold dashes). The book has these as two steps; here they are one, with the same H⁺.",
                    cast.frame(handing, skeleton + bond("c", "o") + bond("o", "hp") + bond("c", "p", mark = BondMark.NEW) + bond("p", "hq", mark = BondMark.BREAK) + bond("o", "hq", mark = BondMark.FORMING) + bond("r", "hr"), charges = mapOf("hq" to 1))),
                step("失去一分子水", "A molecule of water leaves",
                    "—OH 变成了 —OH₂⁺，它像 E1 反应那样以水分子离开（红色虚线是就要断开的 C—O 键）。",
                    "The –OH is now –OH₂⁺, and it leaves as a molecule of water, as in an E1 reaction (the red dashes are the C–O bond about to break).",
                    cast.frame(leaving, skeleton + bond("c", "o", mark = BondMark.BREAK) + bond("o", "hp") + bond("o", "hq", mark = BondMark.NEW) + bond("c", "p") + bond("r", "hr"), charges = mapOf("o" to 1))),
                step("氧鎓离子，第二分子甲醇进攻", "The oxonium ion; a second methanol attacks",
                    "剩下的是氧鎓离子：碳和带正电的氧之间是双键。第二分子甲醇进攻这个碳（金色虚线），C=O⁺ 的一对电子退到氧上（红色虚线）——这是第二次亲核加成。",
                    "What is left is an oxonium ion, with a double bond between the carbon and the positive oxygen. A second methanol attacks that carbon (gold dashes) while a pair of the C=O⁺ moves onto oxygen (red dashes): the second nucleophilic addition.",
                    cast.frame(oxonium, skeleton + water2 + bond("c", "p", order = 2, mark = BondMark.BREAK_ONE) + bond("r", "hr") + bond("c", "r", mark = BondMark.FORMING), charges = mapOf("p" to 1))),
                step("缩醛（缩酮）和水", "The acetal (ketal) and water",
                    "第二个甲醇的氧连上碳后带正电，失去一个质子，反应就完成了（这一步质子化的缩醛没有单独画）。羰基的氧被两个 —OCH₃ 换掉了：这是缩醛，由酮生成的也常叫缩酮（这一个是 2,2-二甲氧基丙烷）。H⁺ 又回来了，酸只起催化作用。每一步都可逆：把生成的水蒸出去，反应就向缩醛进行；用大量酸的水溶液处理，缩醛又变回酮和醇。",
                    "Once bonded, the second methanol oxygen is positive; loss of a proton completes the reaction (the protonated acetal is not drawn on its own). The carbonyl oxygen has been replaced by two –OCH₃ groups: an acetal, often called a ketal when it comes from a ketone (this one is 2,2-dimethoxypropane). The H⁺ is back, so the acid is only a catalyst. Every step is reversible: distilling off the water as it forms drives the reaction to the acetal, and a large excess of aqueous acid turns the acetal back into the ketone and alcohol.",
                    cast.frame(done, skeleton + water2 + bond("c", "p", mark = BondMark.NEW) + bond("c", "r", mark = BondMark.NEW), charges = mapOf("hr" to 1))),
            ),
            L10n(
                "醛、酮在酸催化下和两分子醇可逆地反应，生成缩醛（由酮生成的常叫缩酮）和水。先加成一分子醇得到半缩醛；它的 —OH 质子化后失去水，得到氧鎓离子；第二分子醇再加成，失去 H⁺ 就是缩醛。缩醛和其他醚一样，对碱、氢负离子还原剂、格氏试剂和催化氢化都不反应，遇酸却会断开，所以常用来在别处反应时保护醛、酮的羰基，用完再用酸的水溶液去掉。这种结构在糖类化学里尤其常见：葡萄糖主要以环状半缩醛的形式存在。",
                "Aldehydes and ketones react reversibly with two molecules of an alcohol, with an acid catalyst, to give an acetal (often called a ketal when it comes from a ketone) and water. One alcohol adds first to give a hemiacetal; its –OH is protonated and lost as water, giving an oxonium ion; a second alcohol adds, and loss of H⁺ gives the acetal. Like other ethers, acetals do not react with bases, hydride reducing agents, Grignard reagents or catalytic hydrogenation, but acid cleaves them; so they protect an aldehyde or ketone carbonyl while chemistry is done elsewhere in the molecule, and aqueous acid removes them afterwards. These groups are particularly common in carbohydrate chemistry: glucose exists mainly as a cyclic hemiacetal.",
            ),
            L10n(
                "酮和两分子醇在酸催化下生成缩醛和水。",
                "A ketone and two molecules of alcohol give an acetal and water, with an acid catalyst.",
            ),
            openstax("19.10", "Nucleophilic Addition of Alcohols: Acetal Formation"),
            conditionSteps = setOf(1, 2, 3, 4),
        )
    }

    // ---- Wittig reaction: cyclohexanone + Ph3P=CH2 → methylenecyclohexane + Ph3P=O (v1.111.0) ------------------------

    private fun wittig(): Reaction {
        val cast =
            Cast(
                "c1" to "C", "o" to "O", "r2a" to "C", "r2b" to "C", "r3a" to "C", "r3b" to "C", "r4" to "C",
                "h2a" to "H", "h2b" to "H", "h2c" to "H", "h2d" to "H", "h3a" to "H", "h3b" to "H", "h3c" to "H", "h3d" to "H", "h4a" to "H", "h4b" to "H",
                "cy" to "C", "hy1" to "H", "hy2" to "H", "p" to "P", "ph1" to "C", "ph2" to "C", "ph3" to "C",
                tilt = VIEW_TILT,
                names = mapOf("ph1" to "Ph", "ph2" to "Ph", "ph3" to "Ph"),
            )
        // Cyclohexanone is PubChem's MMFF94 conformer (CID 7967), turned so that the carbonyl carbon is at the origin, C=O
        // points along +x and the ring lies roughly in the xz plane; the ring stays where it is in every frame. The ylide
        // comes up from below, its carbon under the carbonyl carbon. Each phenyl group is one ball marked Ph, 1.82 Å from P.
        // QA #28: the Ph cones are turned so that no Ph hides behind P from the default view (q28-2), and Ph3P=O ends up
        // above the ring rather than next to the caption card (q28-3).
        val ring =
            mapOf(
                "r4" to Vec3(-2.724f, 1.001f, 0f), "r3a" to Vec3(-1.863f, 1.086f, 1.258f), "r3b" to Vec3(-1.862f, 1.086f, -1.258f),
                "r2a" to Vec3(-0.796f, 0f, 1.286f), "r2b" to Vec3(-0.796f, 0f, -1.286f),
                "h4a" to Vec3(-3.289f, 0.061f, -0.001f), "h4b" to Vec3(-3.455f, 1.817f, 0f),
                "h3a" to Vec3(-2.497f, 1.002f, 2.147f), "h3b" to Vec3(-1.382f, 2.071f, 1.298f), "h3c" to Vec3(-1.380f, 2.072f, -1.297f), "h3d" to Vec3(-2.496f, 1.003f, -2.148f),
                "h2a" to Vec3(-1.249f, -0.990f, 1.405f), "h2b" to Vec3(-0.116f, 0.168f, 2.129f), "h2c" to Vec3(-0.116f, 0.167f, -2.128f), "h2d" to Vec3(-1.249f, -0.990f, -1.405f),
            )
        val c1 = Vec3.ZERO
        val up = Vec3(0f, 1f, 0f)
        val side = Vec3(0f, 0f, -1f)
        // Towards the viewer, before the tilt.
        val view = Vec3(0f, sin(rad(VIEW_TILT)), cos(rad(VIEW_TILT)))
        /** Three groups round [axis] at the tetrahedral angle, the first one [phase] degrees from [ref]. */
        fun cone(centre: Vec3, axis: Vec3, length: Float, ref: Vec3, phase: Float = 0f): List<Vec3> {
            val a = MoleculeBuilder.norm(axis)
            val p = MoleculeBuilder.norm(ref - a * MoleculeBuilder.dot(ref, a))
            val q = MoleculeBuilder.cross(a, p)
            return (0 until 3).map { k -> rad(phase + 120f * k).let { t -> centre + (a * AXIAL + (p * cos(t) + q * sin(t)) * RADIAL) * length } }
        }
        /** The two H of a CH2 double-bonded to [partner], in the plane that holds [plane]. */
        fun flatPair(carbon: Vec3, partner: Vec3, plane: Vec3): List<Vec3> {
            val d = MoleculeBuilder.norm(partner - carbon)
            val inPlane = MoleculeBuilder.norm(plane - d * MoleculeBuilder.dot(plane, d))
            return listOf(1f, -1f).map { s -> carbon + (d * -0.5f + inPlane * (0.866f * s)) * C_H }
        }
        /** The two H of a tetrahedral CH2 whose other bonds go to [n1] and [n2]. */
        fun tetraPair(carbon: Vec3, n1: Vec3, n2: Vec3): List<Vec3> {
            val a = MoleculeBuilder.norm(n1 - carbon)
            val b = MoleculeBuilder.norm(n2 - carbon)
            val away = MoleculeBuilder.norm(a + b) * -1f
            val normal = MoleculeBuilder.norm(MoleculeBuilder.cross(a, b))
            return listOf(1f, -1f).map { s -> carbon + (away * 0.577f + normal * (0.816f * s)) * C_H }
        }
        fun phenyls(at: List<Vec3>) = mapOf("ph1" to at[0], "ph2" to at[1], "ph3" to at[2])
        /** [v] turned [degrees] round [axis] (Rodrigues). */
        fun turned(v: Vec3, axis: Vec3, degrees: Float): Vec3 {
            val a = MoleculeBuilder.norm(axis)
            val t = rad(degrees)
            return v * cos(t) + MoleculeBuilder.cross(a, v) * sin(t) + a * (MoleculeBuilder.dot(a, v) * (1f - cos(t)))
        }
        fun ylide(below: Float): Map<String, Vec3> {
            // QA #29 (q29-2): turned so that no ylide H sits behind the gold dashes or on a ring H at step 2.
            val cy = c1 - up * below - side * 1.0f + X * 0.3f
            val axis = MoleculeBuilder.norm(X + view * 0.9f)
            val p = cy + axis * 1.66f
            val h = flatPair(cy, p, turned(side, axis, -30f))
            return mapOf("cy" to cy, "p" to p, "hy1" to h[0], "hy2" to h[1]) + phenyls(cone(p, axis, 1.82f, up * -1f, 60f))
        }
        val ketone = ring + mapOf("c1" to c1, "o" to X * 1.22f)
        // The oxaphosphetane: the carbonyl carbon is now tetrahedral, O above it and the old ylide carbon below it.
        val ringO = (X * 0.577f + up * 0.816f) * 1.43f
        val ringC = (X * 0.577f - up * 0.816f) * 1.54f
        val ringP = X * 2.195f
        val fourRing =
            tetraPair(ringC, c1, ringP).let { h -> ring + mapOf("c1" to c1, "o" to ringO, "cy" to ringC, "p" to ringP, "hy1" to h[0], "hy2" to h[1]) } +
                phenyls(cone(ringP, MoleculeBuilder.norm(X + view * 0.4f - up * 0.2f), 1.82f, up, 100f))
        // Coming apart: Ph3PO moves off as one piece while the CH2 closes in on the ring carbon.
        val push = up * 0.4f - X * 0.2f
        val closer = MoleculeBuilder.norm(ringC) * 1.40f - ringC
        val apart =
            fourRing.mapValues { (id, p) ->
                when (id) {
                    "o", "p", "ph1", "ph2", "ph3" -> p + push
                    "cy", "hy1", "hy2" -> p + closer
                    else -> p
                }
            }
        val oxide = X * 0.2f + up * 2.6f - side * 0.4f
        val axis = MoleculeBuilder.norm(X * 0.6f + up)
        val phosphorus = oxide + axis * 1.48f
        val alkene = X * 1.34f
        val done =
            flatPair(alkene, c1, side).let { h -> ring + mapOf("c1" to c1, "cy" to alkene, "hy1" to h[0], "hy2" to h[1], "o" to oxide, "p" to phosphorus) } +
                phenyls(cone(phosphorus, axis, 1.82f, side, 100f))
        val frames = listOf(ketone + ylide(3.6f), ketone + ylide(2.6f), fourRing, apart, done)
        // Centred, then 0.6 Å to the left, away from the caption card (q28-3).
        val centre = frames.flatMap { it.values }.let { all -> all.fold(Vec3.ZERO) { s, v -> s + v } * (1f / all.size) } + X * 0.6f
        fun placed(n: Int) = frames[n].mapValues { (_, p) -> p - centre }
        val skeleton =
            listOf(
                bond("c1", "r2a"), bond("c1", "r2b"), bond("r2a", "r3a"), bond("r2b", "r3b"), bond("r3a", "r4"), bond("r3b", "r4"),
                bond("r2a", "h2a"), bond("r2a", "h2b"), bond("r2b", "h2c"), bond("r2b", "h2d"), bond("r3a", "h3a"), bond("r3a", "h3b"),
                bond("r3b", "h3c"), bond("r3b", "h3d"), bond("r4", "h4a"), bond("r4", "h4b"), bond("cy", "hy1"), bond("cy", "hy2"),
                bond("p", "ph1"), bond("p", "ph2"), bond("p", "ph3"),
            )
        val before = skeleton + bond("c1", "o", order = 2) + bond("cy", "p", order = 2)
        val meeting =
            skeleton + bond("c1", "o", order = 2, mark = BondMark.BREAK_ONE) + bond("cy", "p", order = 2, mark = BondMark.BREAK_ONE) +
                bond("c1", "cy", mark = BondMark.FORMING) + bond("o", "p", mark = BondMark.FORMING)
        val closed = skeleton + bond("c1", "o") + bond("cy", "p") + bond("c1", "cy", mark = BondMark.NEW) + bond("o", "p", mark = BondMark.NEW)
        val opening = skeleton + bond("c1", "o", mark = BondMark.BREAK) + bond("cy", "p", mark = BondMark.BREAK) + bond("c1", "cy") + bond("o", "p")
        val after = skeleton + bond("c1", "cy", order = 2, mark = BondMark.NEW) + bond("o", "p", order = 2, mark = BondMark.NEW)
        return reaction(
            "mech_wittig",
            listOf(Term(1, "C6H10O", "C6H10O"), Term(1, "C19H17P", "Ph3P=CH2")), listOf(Term(1, "C7H12", "C6H10=CH2"), Term(1, "C18H15OP", "Ph3P=O")),
            L10n("四氢呋喃（THF）里", "in tetrahydrofuran (THF)"), ConditionKind.NOTE, listOf(ReactionType.ADDITION, ReactionType.ELIMINATION),
            listOf(
                step("环己酮和亚甲基三苯基膦", "Cyclohexanone and methylenetriphenylphosphorane",
                    "左边是环己酮，右下是磷叶立德 Ph₃P=CH₂，也叫膦烷（phosphorane）。标着 Ph 的球各代表一个苯基 C₆H₅，为了看得清楚，没有把苯环画出来。叶立德是一种中性的偶极化合物，相邻两个原子一个带正电、一个带负电（⁻CH₂–P⁺Ph₃）；书上也把它写成 C=P 双键，这里就这样画。",
                    "On the left is cyclohexanone; below right is the phosphorus ylide Ph₃P=CH₂, also called a phosphorane. Each ball marked Ph stands for a phenyl group, C₆H₅, drawn as one ball so the picture stays readable. An ylide is a neutral, dipolar compound with adjacent positive and negative charges (⁻CH₂–P⁺Ph₃); the book also writes it with a C=P double bond, and it is drawn that way here.",
                    cast.frame(placed(0), before)),
                step("叶立德加到羰基上", "The ylide adds to the carbonyl group",
                    "叶立德的碳靠近羰基碳，磷靠近羰基氧，准备成键（金色虚线）；C=O 和 C=P 各打开一个键（红色虚线）。书上说，这一步按反应物的结构和具体的实验条件不同，有两条路：一条是一步完成的环加成，和第尔斯–阿尔德反应类似；另一条是先发生亲核加成，生成叫内鎓盐（betaine）的偶极中间体，再闭环。这里画的是一步的那条。",
                    "The ylide carbon approaches the carbonyl carbon and phosphorus approaches the carbonyl oxygen, ready to bond (gold dashes); C=O and C=P each open one bond (red dashes). The book says this addition goes by different pathways depending on the structure of the reactants and the exact experimental conditions: a one-step cycloaddition like the Diels–Alder reaction, or a nucleophilic addition giving a dipolar intermediate called a betaine, which then closes the ring. The one-step pathway is drawn here.",
                    cast.frame(placed(1), meeting)),
                step("氧磷杂环丁烷：一个四元环", "The oxaphosphetane: a four-membered ring",
                    "得到一个四元环中间体，叫氧磷杂环丁烷（oxaphosphetane），环上是碳、碳、磷、氧。它不能分离出来，会自己分解。",
                    "The result is a four-membered cyclic intermediate called an oxaphosphetane, with carbon, carbon, phosphorus and oxygen in the ring. It is not isolated; it decomposes by itself.",
                    cast.frame(placed(2), closed)),
                step("四元环拆开", "The ring comes apart",
                    "环上的 C—O 键和 C—P 键断开（红色虚线）。",
                    "The C–O and C–P bonds of the ring break (red dashes).",
                    cast.frame(placed(3), opening)),
                step("亚甲基环己烷和三苯基氧化膦", "Methylenecyclohexane and triphenylphosphine oxide",
                    "生成烯烃和三苯基氧化膦 Ph₃P=O。效果相当于酮的氧原子和连在磷上的 =CH₂ 换了位置，所以新的 C=C 正好在原来 C=O 的位置。环己酮这样只得到亚甲基环己烷一种烯烃；如果改用甲基溴化镁加成、再用 POCl₃ 脱水，得到的是大约 9 : 1 的两种烯烃的混合物。",
                    "The products are the alkene and triphenylphosphine oxide, Ph₃P=O. In effect the oxygen atom of the ketone and the =CH₂ on phosphorus have changed places, so the new C=C is exactly where the C=O was. Cyclohexanone gives methylenecyclohexane as the only alkene this way; adding methylmagnesium bromide and then dehydrating with POCl₃ instead gives a roughly 9 : 1 mixture of two alkenes.",
                    cast.frame(placed(4), after)),
            ),
            L10n(
                "维蒂希反应：醛或酮和磷叶立德发生亲核加成，C=O 变成 C=C。以德国化学家 Georg Wittig 命名，他获得了 1979 年诺贝尔化学奖。叶立德的制法：三苯基膦和伯卤代烷（以及一部分仲卤代烷）发生 SN2 反应，得到烷基三苯基鏻盐，再用丁基锂这样的强碱拿走磷旁边碳上的氢。单取代、二取代、三取代的烯烃都能这样做出来，四取代的因为位阻做不了。",
                "The Wittig reaction: an aldehyde or ketone and a phosphorus ylide undergo a nucleophilic addition that turns C=O into C=C. It is named after the German chemist Georg Wittig, who won the 1979 Nobel Prize in Chemistry. The ylide is made by an SN2 reaction of triphenylphosphine with a primary (or some secondary) alkyl halide, giving an alkyltriphenylphosphonium salt, and then a strong base such as butyllithium removes a hydrogen from the carbon next to phosphorus. Monosubstituted, disubstituted and trisubstituted alkenes can be made this way; tetrasubstituted alkenes cannot, because of steric hindrance.",
            ),
            L10n(
                "维蒂希反应在制药工业里用得很多。比如 BASF 公司合成维生素 A，用的就是一个 15 碳的叶立德和一个 5 碳的醛之间的维蒂希反应。",
                "Wittig reactions are used commercially to make many pharmaceutical products. BASF, for example, makes vitamin A by a Wittig reaction between a 15-carbon ylide and a 5-carbon aldehyde.",
            ),
            openstax("19.11", "Nucleophilic Addition of Phosphorus Ylides: The Wittig Reaction"),
            conditionSteps = setOf(1, 2, 3),
            uses = true,
        )
    }

    // ---- Acid-catalysed hydration: (CH3)2C=CH2 + H2O → (CH3)3COH, H3O+ as catalyst (v1.117.0) ----------

    private fun hydration(): Reaction {
        val cast =
            Cast(
                "c1" to "C", "c2" to "C", "c3" to "C", "c4" to "C", "h1a" to "H", "h1b" to "H",
                "m3a" to "H", "m3b" to "H", "m3c" to "H", "m4a" to "H", "m4b" to "H", "m4c" to "H",
                "hx" to "H", "oa" to "O", "ha" to "H", "hb" to "H", "ow" to "O", "hw1" to "H", "hw2" to "H",
                tilt = VIEW_TILT,
            )
        val m3 = listOf("m3a", "m3b", "m3c")
        val m4 = listOf("m4a", "m4b", "m4c")
        val up = Vec3(0f, 1f, 0f)
        // 2-Methylpropene lies flat in the xz plane; the acid comes down from +y onto the CH2 end, the water onto the
        // middle carbon.
        val c2 = Vec3(0.14f, 0f, 0f)
        val flatC1 = Vec3(-1.2f, 0f, 0f)
        val c3 = c2 + Vec3(0.5f, 0f, 0.866f) * 1.50f
        val c4 = c2 + Vec3(0.5f, 0f, -0.866f) * 1.50f
        val skeleton = mapOf("c2" to c2, "c3" to c3, "c4" to c4) + methyl(m3, c3, c2) + methyl(m4, c4, c2)
        val alkene =
            skeleton + mapOf(
                "c1" to flatC1, "h1a" to flatC1 + Vec3(-0.5f, 0f, 0.866f) * C_H, "h1b" to flatC1 + Vec3(-0.5f, 0f, -0.866f) * C_H,
            )

        /** Two H on an oxygen at [o], O_H from it, on the far side from [along]. */
        fun twoH(o: Vec3, along: Vec3, phase: Float, length: Float = O_H) = tripod(along, phase).let { d -> mapOf("ha" to o + d[0] * length, "hb" to o + d[1] * length) }
        fun hydronium(hx: Vec3) = (hx + up * 0.98f).let { o -> mapOf("hx" to hx, "oa" to o) + twoH(o, up, 180f, 0.98f) }
        fun water(o: Vec3) = mapOf("ow" to o) + tripod(up, 30f).let { d -> mapOf("hw1" to o + d[0] * O_H, "hw2" to o + d[1] * O_H) }
        val waiting = water(Vec3(1.6f, 3.0f, 0f))
        val start = alkene + hydronium(Vec3(-1.2f, 2.3f, 0f)) + waiting
        val near = alkene + hydronium(Vec3(-1.2f, 1.7f, 0f)) + waiting

        // The CH2 end is now CH3; the positive charge is on the middle carbon. The water left behind moves up and away.
        val c1 = Vec3(-1.36f, 0f, 0f)
        val ends = tripod(X * -1f, 0f)
        val methylEnd = mapOf("c1" to c1, "hx" to c1 + ends[0] * C_H, "h1a" to c1 + ends[1] * C_H, "h1b" to c1 + ends[2] * C_H)
        val leftOa = Vec3(-1.6f, 3.0f, 0.4f)
        val leftWater = mapOf("oa" to leftOa) + twoH(leftOa, up, 180f)
        val cation = skeleton + methylEnd + leftWater + waiting
        val attack = skeleton + methylEnd + leftWater + water(c2 + Vec3(0.1f, 2.3f, 0f))

        // The middle carbon is tetrahedral again: O straight up, the three carbons bent down. The left-over water comes to
        // the H on the oxonium oxygen that points its way.
        fun down(f: Vec3) = f * RADIAL + up * -AXIAL
        val c1T = c2 + down(X * -1f) * 1.54f
        val c3T = c2 + down(Vec3(0.5f, 0f, 0.866f)) * 1.54f
        val c4T = c2 + down(Vec3(0.5f, 0f, -0.866f)) * 1.54f
        val tetra = mapOf("c2" to c2, "c1" to c1T, "c3" to c3T, "c4" to c4T) + methyl(m3, c3T, c2) + methyl(m4, c4T, c2) +
            methyl(listOf("hx", "h1a", "h1b"), c1T, c2)
        val onO = tripod(up, 180f)
        val toward = onO[0]
        fun oxonium(length: Float) = (c2 + up * length).let { o -> mapOf("ow" to o, "hw2" to o + onO[1] * O_H) }
        val owPlus = c2 + up * 1.50f
        val oaNear = owPlus + toward * 2.9f
        val protonated = tetra + oxonium(1.50f) + mapOf("hw1" to owPlus + toward * O_H, "oa" to oaNear) + twoH(oaNear, toward, 60f)
        val owDone = c2 + up * 1.43f
        val oaDone = owDone + toward * 2.75f
        val done = tetra + oxonium(1.43f) + mapOf("oa" to oaDone, "hw1" to oaDone - toward * 0.98f) + twoH(oaDone, toward, 60f, 0.98f)

        val methyls = listOf(bond("c2", "c3"), bond("c2", "c4")) + (m3.map { bond("c3", it) } + m4.map { bond("c4", it) })
        val end = listOf(bond("c1", "h1a"), bond("c1", "h1b"))
        val acid = listOf(bond("oa", "ha"), bond("oa", "hb"))
        val waterBonds = listOf(bond("ow", "hw1"), bond("ow", "hw2"))
        return reaction(
            "mech_hydration",
            listOf(Term(1, "C4H8", "(CH3)2C=CH2"), Term(1, "H3O", "H₃O⁺"), Term(1, "H2O")), listOf(Term(1, "C4H10O", "(CH3)3COH"), Term(1, "H3O", "H₃O⁺")),
            L10n("强酸催化，如 H₂SO₄", "a strong acid catalyst such as H₂SO₄"), ConditionKind.CATALYST, listOf(ReactionType.ADDITION),
            listOf(
                step("2-甲基丙烯和水合氢离子", "2-Methylpropene and the hydronium ion",
                    "在强酸（如硫酸）催化下，水能加到烯烃的双键上，生成醇。这里画的是教材的例子：2-甲基丙烯和水合氢离子 H₃O⁺。",
                    "With a strong acid catalyst such as sulfuric acid, water adds to the double bond of an alkene to give an alcohol. Drawn here is the textbook's example: 2-methylpropene and the hydronium ion, H₃O⁺.",
                    cast.frame(start, methyls + end + acid + waterBonds + bond("c1", "c2", order = 2) + bond("hx", "oa"), charges = mapOf("oa" to 1))),
                step("双键接上 H⁺", "The double bond takes H⁺",
                    "第一步是烯烃质子化：双键的一对电子去和 H₃O⁺ 上的一个 H 成键（金色虚线），双键打开一个（红色虚线），这个 H 和氧之间的键断开，氧留在一个水分子里。",
                    "The first step is protonation of the alkene: a pair of electrons from the double bond bonds to one H of H₃O⁺ (gold dashes), one bond of the double bond opens (red dashes), and that H lets go of its oxygen, which is left in a molecule of water.",
                    cast.frame(near, methyls + end + acid + waterBonds + bond("c1", "c2", order = 2, mark = BondMark.BREAK_ONE) + bond("hx", "oa", mark = BondMark.BREAK) + bond("hx", "c1", mark = BondMark.FORMING), charges = mapOf("oa" to 1))),
                step("碳正离子中间体", "The carbocation intermediate",
                    "质子化得到碳正离子中间体：H 接在 CH₂ 那一端，带正电的是中间连着两个甲基的碳。",
                    "Protonation gives a carbocation intermediate: the H is on the CH₂ end, and the positive carbon is the middle one, which carries the two methyl groups.",
                    cast.frame(cation, methyls + end + acid + waterBonds + bond("c1", "c2") + bond("hx", "c1", mark = BondMark.NEW), charges = mapOf("c2" to 1))),
                step("水和碳正离子反应", "Water reacts with the carbocation",
                    "碳正离子和水反应：一个水分子用氧上的一对电子和带正电的碳成键（金色虚线）。",
                    "The carbocation reacts with water: a water molecule bonds to the positive carbon with a pair of electrons on its oxygen (gold dashes).",
                    cast.frame(attack, methyls + end + acid + waterBonds + bond("c1", "c2") + bond("hx", "c1", mark = BondMark.NEW) + bond("c2", "ow", mark = BondMark.FORMING), charges = mapOf("c2" to 1))),
                step("质子化的醇", "The protonated alcohol",
                    "先得到的是质子化的醇 ROH₂⁺：氧连着三个原子，带正电。旁边的水分子来接走氧上的一个 H⁺（金色虚线）。",
                    "The first product is a protonated alcohol, ROH₂⁺: its oxygen holds three atoms and is positive. The nearby water molecule comes for one H⁺ on that oxygen (gold dashes).",
                    cast.frame(protonated, methyls + end + acid + bond("ow", "hw2") + bond("ow", "hw1", mark = BondMark.BREAK) + bond("c1", "c2") + bond("hx", "c1", mark = BondMark.NEW) + bond("c2", "ow", mark = BondMark.NEW) + bond("oa", "hw1", mark = BondMark.FORMING), charges = mapOf("ow" to 1))),
                step("2-甲基-2-丙醇，酸回来了", "2-Methyl-2-propanol, and the acid is back",
                    "质子化的醇失去 H⁺，得到中性的醇 2-甲基-2-丙醇。接走 H⁺ 的水又成了 H₃O⁺：酸催化剂重新生成。",
                    "Losing H⁺, the protonated alcohol gives the neutral alcohol, 2-methyl-2-propanol. The water that took the H⁺ is H₃O⁺ again: the acid catalyst is regenerated.",
                    cast.frame(done, methyls + end + acid + bond("ow", "hw2") + bond("c1", "c2") + bond("hx", "c1", mark = BondMark.NEW) + bond("c2", "ow", mark = BondMark.NEW) + bond("oa", "hw1", mark = BondMark.NEW), charges = mapOf("oa" to 1))),
            ),
            L10n(
                "烯烃的酸催化水合：烯烃质子化生成碳正离子中间体，碳正离子和水反应生成质子化的醇 ROH₂⁺，它失去 H⁺ 得到醇，酸催化剂重新生成。这个反应在实验室里用处不大，因为它要高温（乙烯要 250 ℃）和强酸条件；实验室里常用羟汞化–脱汞的方法给烯烃水合。",
                "Acid-catalysed hydration of an alkene: protonation of the alkene gives a carbocation intermediate, which reacts with water to give a protonated alcohol, ROH₂⁺; loss of H⁺ gives the alcohol and regenerates the acid catalyst. The reaction is of little value in the laboratory because it needs high temperatures (250 °C for ethylene) and strongly acidic conditions; in the laboratory, alkenes are often hydrated by oxymercuration–demercuration.",
            ),
            L10n(
                "工业上用乙烯水合制乙醇：乙烯和水在磷酸催化下、250 ℃ 反应，生成乙醇。美国每年这样生产约 9 万吨乙醇。",
                "Industry makes ethanol by hydrating ethylene: ethylene and water react at 250 °C with a phosphoric acid catalyst to give ethanol. About 90,000 tons of ethanol is made this way in the United States each year.",
            ),
            openstax("8.4", "Hydration of Alkenes: Addition of H2O by Oxymercuration"),
            conditionSteps = setOf(1, 2, 3, 4),
            uses = true,
        )
    }

    // ---- Halohydrin formation: CH3CH=CHCH3 + Br2 + 2H2O → CH3CHBrCH(OH)CH3 + H3O+ + Br- (v1.120.0) ----------

    /**
     * McMurry §8.3 and its Figure 8.3 (read 2026-12-17): with much water about, water instead of Br⁻ opens the
     * bromonium ion of 2-butene, and a second water takes the H⁺ from the oxygen. The two methyls are on opposite sides
     * of C=C, as in the figure; Br₂ comes from below, the waters wait above, so the product's Br and OH are anti.
     */
    /** [frame] turned [degrees] about the line through [centre] along [axis]; the bromide ion "b2" stays put. */
    private fun turnedAbout(frame: Map<String, Vec3>, centre: Vec3, axis: Vec3, degrees: Float): Map<String, Vec3> {
        val k = MoleculeBuilder.norm(axis)
        val c = cos(rad(degrees))
        val s = sin(rad(degrees))
        return frame.mapValues { (id, p) ->
            if (id == "b2") return@mapValues p
            val w = p - centre
            val kw = k.x * w.x + k.y * w.y + k.z * w.z
            val kxw = Vec3(k.y * w.z - k.z * w.y, k.z * w.x - k.x * w.z, k.x * w.y - k.y * w.x)
            centre + w * c + kxw * s + k * (kw * (1 - c))
        }
    }

    private fun halohydrin(): Reaction {
        val cast =
            Cast(
                "c1" to "C", "c2" to "C", "c3" to "C", "c4" to "C", "h1" to "H", "h2" to "H",
                "m3a" to "H", "m3b" to "H", "m3c" to "H", "m4a" to "H", "m4b" to "H", "m4c" to "H",
                "b1" to "Br", "b2" to "Br", "ow" to "O", "hw1" to "H", "hw2" to "H", "oa" to "O", "ha" to "H", "hb" to "H",
                tilt = VIEW_TILT,
            )
        val m3 = listOf("m3a", "m3b", "m3c")
        val m4 = listOf("m4a", "m4b", "m4c")
        val up = Vec3(0f, 1f, 0f)
        // In the plane: C1 on the left with its CH3 to the front, C2 on the right with its CH3 to the back.
        val methyl1 = Vec3(-0.5f, 0f, 0.866f)
        val hydrogen1 = Vec3(-0.5f, 0f, -0.866f)
        val methyl2 = Vec3(0.5f, 0f, -0.866f)
        val hydrogen2 = Vec3(0.5f, 0f, 0.866f)

        /** The butene carbons and their H; [tip1] and [tip2] lean the groups on C1 and C2 up (+) out of the plane. */
        fun butene(half: Float, tip1: Float, tip2: Float): Map<String, Vec3> {
            val c1 = Vec3(-half, 0f, 0f)
            val c2 = Vec3(half, 0f, 0f)
            val c3 = c1 + MoleculeBuilder.norm(methyl1 + up * tip1) * 1.51f
            val c4 = c2 + MoleculeBuilder.norm(methyl2 + up * tip2) * 1.51f
            return mapOf(
                "c1" to c1, "c2" to c2, "c3" to c3, "c4" to c4,
                "h1" to c1 + MoleculeBuilder.norm(hydrogen1 + up * tip1) * C_H, "h2" to c2 + MoleculeBuilder.norm(hydrogen2 + up * tip2) * C_H,
            ) + methyl(m3, c3, c1, 35f) + methyl(m4, c4, c2, 20f)
        }

        // The product: both carbons tetrahedral, Br down from C1 and O up from C2 (anti). The groups are turned
        // 30° about the C–C bond and the whole product 35° about the vertical (QA #37 q37-2, QA #38 q38-2), so
        // that from the front and from up to 20° either side no methyl hides behind its carbon.
        val twist = rad(-30f)
        fun turn(v: Vec3) = Vec3(v.x, v.y * cos(twist) - v.z * sin(twist), v.y * sin(twist) + v.z * cos(twist))
        val c1T = Vec3(-0.77f, 0f, 0f)
        val c2T = Vec3(0.77f, 0f, 0f)
        val brDown = turn(Vec3(-AXIAL, -RADIAL, 0f))
        val oUp = turn(Vec3(AXIAL, RADIAL, 0f))
        val c3T = c1T + turn(Vec3(-AXIAL, RADIAL * 0.5f, RADIAL * 0.866f)) * 1.53f
        val c4T = c2T + turn(Vec3(AXIAL, -RADIAL * 0.5f, -RADIAL * 0.866f)) * 1.53f
        val product =
            mapOf(
                "c1" to c1T, "c2" to c2T, "c3" to c3T, "c4" to c4T,
                "h1" to c1T + turn(Vec3(-AXIAL, RADIAL * 0.5f, -RADIAL * 0.866f)) * C_H, "h2" to c2T + turn(Vec3(AXIAL, -RADIAL * 0.5f, RADIAL * 0.866f)) * C_H,
                "b1" to c1T + brDown * 1.94f,
            ) + methyl(m3, c3T, c1T, 100f) + methyl(m4, c4T, c2T, 70f)

        fun water(ids: Triple<String, String, String>, o: Vec3, away: Vec3, length: Float = O_H) =
            tripod(away, 30f).let { d -> mapOf(ids.first to o, ids.second to o + d[0] * length, ids.third to o + d[1] * length) }
        val nucleophile = Triple("ow", "hw1", "hw2")
        val base = Triple("oa", "ha", "hb")
        val bromide = Vec3(-3.2f, -1.5f, 1.8f)
        // Both waters wait above the double bond: the one that will attack over C2, the one that will take H⁺ over C1.
        val waiting = water(nucleophile, Vec3(3.0f, 3.0f, -0.1f), up) + water(base, Vec3(-1.0f, 3.4f, -0.6f), up)

        val start = butene(0.67f, 0f, 0f) + waiting + mapOf("b1" to Vec3(0f, -3.1f, 0f), "b2" to Vec3(0f, -5.38f, 0f))
        val near = butene(0.67f, 0.15f, 0.15f) + waiting + mapOf("b1" to Vec3(0f, -2.4f, 0f), "b2" to Vec3(0f, -4.9f, 0f))
        // Bromonium ion: a three-membered ring under C1–C2, the groups on both carbons lean up, away from it.
        val onium = butene(0.74f, 0.25f, 0.25f) + waiting + mapOf("b1" to Vec3(0f, -1.82f, 0f), "b2" to bromide)
        // Water comes down on C2 from above, the side away from the bromine; the bromine lets go of C2 and stays on C1.
        val attacking = butene(0.74f, 0.25f, 0f)
        val owNear = attacking.getValue("c2") + MoleculeBuilder.norm(X * 0.35f + up) * 2.45f
        // QA #38 (q38-1) and QA #39 (q39-1): the water sits a little left of and in front of its line to C2, and the
        // whole step is turned 12° about the forming O–C2 bond, so that on screen the gold dashes run clear of the
        // methyl C4 and its H, from the front and from QA's side cameras (Br–C2···O stays about 155°, from behind).
        val c2Attacked = attacking.getValue("c2")
        val owAttack = owNear + Vec3(-0.5f, -0.2f, 0.2f)
        val attack = turnedAbout(
            attacking + water(nucleophile, owAttack, owNear - c2Attacked) + water(base, Vec3(-1.0f, 3.4f, -0.6f), up) +
                mapOf("b1" to Vec3(-0.45f, -1.85f, 0f), "b2" to bromide),
            c2Attacked, owAttack - c2Attacked, -12f,
        )

        /** [frame] turned [degrees] about the vertical; the bromide ion, once it has left, stays where it waits. */
        fun yawed(frame: Map<String, Vec3>, degrees: Float = -35f, keepBromide: Boolean = true): Map<String, Vec3> {
            val yaw = rad(degrees)
            return frame.mapValues { (id, p) -> if (keepBromide && id == "b2") p else Vec3(p.x * cos(yaw) + p.z * sin(yaw), p.y, -p.x * sin(yaw) + p.z * cos(yaw)) }
        }
        // The oxonium oxygen holds three atoms; the second water comes to the H that points its way.
        val owPlus = c2T + oUp * 1.50f
        val onO = tripod(oUp, 180f)
        val toward = onO[0]
        val oaNear = owPlus + toward * 2.9f
        val protonated = yawed(product + mapOf("b2" to bromide, "ow" to owPlus, "hw1" to owPlus + toward * O_H, "hw2" to owPlus + onO[1] * O_H, "oa" to oaNear) +
            tripod(toward, 60f).let { d -> mapOf("ha" to oaNear + d[0] * O_H, "hb" to oaNear + d[1] * O_H) })
        val owDone = c2T + oUp * 1.43f
        val oaDone = owDone + toward * 2.75f
        val done = yawed(product + mapOf("b2" to bromide, "ow" to owDone, "hw2" to owDone + onO[1] * O_H, "oa" to oaDone, "hw1" to oaDone - toward * 0.98f) +
            tripod(toward, 60f).let { d -> mapOf("ha" to oaDone + d[0] * 0.98f, "hb" to oaDone + d[1] * 0.98f) })

        val groups = listOf(bond("c1", "c3"), bond("c2", "c4"), bond("c1", "h1"), bond("c2", "h2")) + m3.map { bond("c3", it) } + m4.map { bond("c4", it) }
        val baseBonds = listOf(bond("oa", "ha"), bond("oa", "hb"))
        val waters = listOf(bond("ow", "hw1"), bond("ow", "hw2")) + baseBonds
        val onRing = listOf(bond("c1", "c2"), bond("c1", "b1", mark = BondMark.NEW))
        return reaction(
            "mech_halohydrin",
            listOf(Term(1, "C4H8", "CH3CH=CHCH3"), Term(1, "Br2"), Term(2, "H2O")),
            listOf(Term(1, "C4H9BrO", "CH3CHBrCH(OH)CH3"), Term(1, "H3O", "H₃O⁺"), Term(1, "Br", "Br⁻")),
            null, null, listOf(ReactionType.ADDITION),
            listOf(
                step("2-丁烯、溴和水", "2-Butene, bromine and water",
                    "烯烃和 Br₂ 或 Cl₂ 在水存在下反应，生成 1,2-卤代醇，叫卤代醇。这里画的是教材的例子：2-丁烯（两个甲基在双键两侧）和 Br₂，周围有大量的水。双键平放着，Br₂ 在下方，两个水分子在上方。",
                    "An alkene reacts with Br₂ or Cl₂ in the presence of water to give a 1,2-halo alcohol, called a halohydrin. Drawn here is the textbook's example: 2-butene (its two methyl groups on opposite sides of the double bond) and Br₂, with plenty of water about. The double bond lies flat, Br₂ is below it and two water molecules are above.",
                    cast.frame(yawed(start, -6f, keepBromide = false), groups + waters + bond("c1", "c2", order = 2) + bond("b1", "b2"))),
                step("烯烃和 Br₂ 作用", "The alkene reacts with Br₂",
                    "第一步和烯烃加溴一样：烯烃和 Br₂ 反应，生成溴鎓离子中间体。金色虚线是近处那个溴和两个双键碳之间正在形成的键，红色虚线是要断开的 Br—Br 键和双键中的一根。",
                    "The first step is the same as in the addition of Br₂: the alkene reacts with Br₂ to give a bromonium ion intermediate. Gold dashes are the bonds being made between the nearer bromine and the two alkene carbons, red dashes the Br–Br bond and one bond of the double bond, which break.",
                    cast.frame(yawed(near, -6f, keepBromide = false), groups + waters + bond("c1", "c2", order = 2, mark = BondMark.BREAK_ONE) + bond("b1", "b2", mark = BondMark.BREAK) + bond("c1", "b1", mark = BondMark.FORMING) + bond("c2", "b1", mark = BondMark.FORMING))),
                step("溴鎓离子：水和 Br⁻ 竞争", "The bromonium ion: water competes with Br⁻",
                    "只有 Br⁻ 时，溴鎓离子和这唯一的亲核试剂 Br⁻ 反应，得到二溴代物。如果还有别的亲核试剂，溴鎓离子会被它截住，转向别的产物：水的浓度很高时，水和 Br⁻ 竞争做亲核试剂。",
                    "With Br⁻ the only nucleophile present, the bromonium ion reacts with it to give the dibromide. If another nucleophile is present, it can intercept the bromonium ion and divert it to a different product: in a high concentration of water, water competes with Br⁻ as the nucleophile.",
                    cast.frame(yawed(onium, -6f, keepBromide = true), groups + waters + bond("c1", "c2") + bond("c1", "b1", mark = BondMark.NEW) + bond("c2", "b1", mark = BondMark.NEW), charges = mapOf("b1" to 1, "b2" to -1))),
                step("水打开溴鎓离子的环", "Water opens the bromonium ion ring",
                    "水做亲核试剂：它用氧上的一对孤对电子打开溴鎓离子的环，和碳成键（金色虚线）。水从溴的另一面过来，这个碳和溴之间的键断开（红色虚线）。",
                    "Water acts as a nucleophile: it uses a lone pair of electrons on its oxygen to open the bromonium ion ring and form a bond to carbon (gold dashes). It comes from the side away from the bromine, and the bond between that carbon and the bromine breaks (red dashes).",
                    cast.frame(yawed(attack, -6f, keepBromide = true), groups + waters + bond("c1", "c2") + bond("c1", "b1", mark = BondMark.NEW) + bond("c2", "b1", mark = BondMark.BREAK) + bond("c2", "ow", mark = BondMark.FORMING), charges = mapOf("b1" to 1, "b2" to -1))),
                step("氧带上了正电", "Now the oxygen is positive",
                    "这一步是氧把电子给了出去，所以现在带正电的是氧。另一个水分子来接走氧上的一个 H⁺（金色虚线）。",
                    "Oxygen donated its electrons in this step, so it now has the positive charge. A second water molecule comes for one H⁺ on that oxygen (gold dashes).",
                    cast.frame(protonated, groups + baseBonds + onRing + bond("c2", "ow", mark = BondMark.NEW) + bond("ow", "hw2") + bond("ow", "hw1", mark = BondMark.BREAK) + bond("oa", "hw1", mark = BondMark.FORMING), charges = mapOf("ow" to 1, "b2" to -1))),
                step("3-溴-2-丁醇", "3-Bromo-2-butanol",
                    "氧失去 H⁺，得到 H₃O⁺ 和中性的溴代醇 3-溴-2-丁醇。Br 在下、OH 在上，分别连在原来双键的两个碳上：净结果相当于 HO—Br 加到了双键上。",
                    "Loss of H⁺ from the oxygen gives H₃O⁺ and the neutral bromohydrin, 3-bromo-2-butanol. Br below and OH above sit on the two carbons of the former double bond: the net effect is addition of HO–Br to the alkene.",
                    cast.frame(done, groups + baseBonds + onRing + bond("c2", "ow", mark = BondMark.NEW) + bond("ow", "hw2") + bond("oa", "hw1", mark = BondMark.NEW), charges = mapOf("oa" to 1, "b2" to -1))),
            ),
            L10n(
                "卤代醇的生成：烯烃和 Br₂ 先生成溴鎓离子。只有 Br⁻ 时，它和溴鎓离子反应，得到 1,2-二溴代物；有大量的水时，水和 Br⁻ 竞争做亲核试剂，打开溴鎓离子，再失去 H⁺，得到溴代醇。净结果相当于 HO—Br 加到双键上。",
                "Halohydrin formation: the alkene and Br₂ first give a bromonium ion. With only Br⁻ present it reacts with the bromonium ion to give the 1,2-dibromide; in a high concentration of water, water competes with Br⁻ as the nucleophile, opens the bromonium ion and, after loss of H⁺, gives a bromohydrin. The net effect is addition of HO–Br to the alkene.",
            ),
            L10n(
                "实际做法：多数烯烃不溶于水，所以常在含水的二甲亚砜（DMSO）里做这个反应，用 N-溴代丁二酰亚胺（NBS）作 Br₂ 的来源。NBS 稳定、好操作，在水里慢慢分解，以可控的速度放出 Br₂；直接用溴也可以，但更危险、更难操作。例如苯乙烯这样得到 2-溴-1-苯基乙醇，产率 70%，苯环不反应。海洋生物里也有卤代醇生成，由卤过氧化物酶完成。",
                "In practice few alkenes are soluble in water, so the reaction is often carried out in aqueous dimethyl sulfoxide (DMSO) with N-bromosuccinimide (NBS) as the source of Br₂. NBS is stable and easily handled and slowly decomposes in water to give Br₂ at a controlled rate; bromine itself can be used, but it is more dangerous and harder to handle. Styrene, for example, gives 2-bromo-1-phenylethanol this way in 70 % yield, and the aromatic ring does not react. Marine organisms form halohydrins too, with enzymes called haloperoxidases.",
            ),
            openstax("8.3", "Halohydrins from Alkenes: Addition of HO-X"),
            conditionSteps = emptySet(),
            uses = true,
        )
    }

    // ---- Acid chloride and ammonia: CH3COCl + 2NH3 → CH3CONH2 + NH4Cl (v1.114.0) ----------

    private fun aminolysis(): Reaction {
        val cast =
            Cast(
                "c1" to "C", "o" to "O", "cl" to "Cl", "c2" to "C", "m1" to "H", "m2" to "H", "m3" to "H",
                "n" to "N", "hn1" to "H", "hn2" to "H", "hn3" to "H", "nb" to "N", "hb1" to "H", "hb2" to "H", "hb3" to "H",
                tilt = VIEW_TILT, flip = true,
            )
        val c1 = Vec3.ZERO
        val acyl = listOf("m1", "m2", "m3")
        val nh = listOf("hn1", "hn2", "hn3")
        val hb = listOf("hb1", "hb2", "hb3")

        /** Three H on [centre], [length] from it, pointing away from [parent]. */
        fun threeH(ids: List<String>, centre: Vec3, parent: Vec3, length: Float, phase: Float): Map<String, Vec3> =
            tripod(centre - parent, phase).mapIndexed { i, d -> ids[i] to centre + d * length }.toMap()
        fun methylAt(carbon: Vec3, phase: Float) = mapOf("c2" to carbon) + threeH(acyl, carbon, c1, C_H, phase)

        // The acid chloride lies flat in the xz plane, turned 40° in it so that on screen the ammonia's path down to the
        // carbonyl carbon is clear of the methyl group.
        fun flat(degrees: Float, length: Float) = Vec3(cos(rad(degrees)), 0f, sin(rad(degrees))) * length
        val chloride = mapOf("c1" to c1, "o" to flat(40f, 1.19f), "cl" to flat(280f, 1.79f)) + methylAt(flat(160f, 1.51f), 50f)
        fun ammonia(n: Vec3) = mapOf("n" to n) + threeH(nh, n, c1, 1.02f, 15f)
        // The second ammonia waits up on the left until the last step.
        val waiting = Vec3(-3.56f, 2.54f, 1.78f)
        val second = mapOf("nb" to waiting) + threeH(hb, waiting, waiting + Vec3(-0.07f, -0.86f, 0.52f), 1.02f, 30f)
        val approach = Vec3(-0.57f, 2.1f, 0.69f)
        val start = chloride + ammonia(Vec3(-0.49f, 3.1f, 0.69f)) + second
        val near = chloride + ammonia(approach) + second

        // Tetrahedral carbon: N along the line it came in on; O, the methyl group and Cl each bend away from it.
        val inward = MoleculeBuilder.norm(approach)
        fun bentAway(d: Vec3): Vec3 {
            val a = inward * -1f
            return MoleculeBuilder.norm(a * AXIAL + MoleculeBuilder.norm(d - a * MoleculeBuilder.dot(d, a)) * RADIAL)
        }
        val oT = bentAway(chloride.getValue("o"))
        val clT = bentAway(chloride.getValue("cl"))
        val nT = inward * 1.50f
        val tetra = mapOf("c1" to c1, "o" to oT * 1.38f, "cl" to clT * 1.80f, "n" to nT) + methylAt(bentAway(chloride.getValue("c2")) * 1.54f, 45f) +
            threeH(nh, nT, c1, 1.03f, 40f) + second

        // O, N and the methyl group flatten into the plane at right angles to the old C–Cl bond, turned a little towards
        // the viewer so that the three H on N⁺ all show. Cl⁻ leaves along that bond but drops back to the depth of the
        // condition tag below it, which it would otherwise cover.
        val view = Vec3(0f, sin(rad(VIEW_TILT)), -cos(rad(VIEW_TILT)))
        val gone = MoleculeBuilder.norm(clT - view * 0.8f)
        val normal = MoleculeBuilder.norm(clT + view * -0.16f)
        val oF = MoleculeBuilder.norm(oT - normal * MoleculeBuilder.dot(oT, normal))
        val w = MoleculeBuilder.norm(MoleculeBuilder.cross(normal, oF))
        val sides = listOf(1f, -1f).map { s -> oF * cos(rad(120f)) + w * (s * sin(rad(120f))) }
        val nF = sides.maxBy { MoleculeBuilder.dot(it, inward) }
        val flatMethyl = methylAt(sides.minBy { MoleculeBuilder.dot(it, inward) } * 1.52f, 65f)
        val nPlus = nF * 1.49f
        val lost = mapOf("c1" to c1, "o" to oF * 1.23f, "cl" to gone * 3.3f, "n" to nPlus) + flatMethyl + threeH(nh, nPlus, c1, 1.03f, 25f) + second

        // Acetamide: N is flat with its two H in the amide plane; the H⁺ it gave up is on the second nitrogen, now NH₄⁺.
        val nA = nF * 1.35f
        val back = nF * -1f
        val side = MoleculeBuilder.norm(MoleculeBuilder.cross(normal, back))
        val taken = MoleculeBuilder.norm(normal * -1f + Vec3(-0.21f, 0.23f, -0.03f))
        val nb = nA + taken * 2.9f
        val hn1 = nA + taken * (2.9f - 1.03f)
        val done =
            mapOf(
                "c1" to c1, "o" to oF * 1.23f, "cl" to gone * 3.4f, "n" to nA, "nb" to nb, "hn1" to hn1,
                "hn2" to nA + (back * cos(rad(120f)) + side * sin(rad(120f))) * 1.01f, "hn3" to nA + (back * cos(rad(120f)) - side * sin(rad(120f))) * 1.01f,
            ) + flatMethyl + threeH(hb, nb, hn1, 1.03f, 30f)

        val base =
            listOf(
                bond("c1", "c2"), bond("c2", "m1"), bond("c2", "m2"), bond("c2", "m3"), bond("n", "hn2"), bond("n", "hn3"),
                bond("nb", "hb1"), bond("nb", "hb2"), bond("nb", "hb3"),
            )
        return reaction(
            "mech_aminolysis",
            listOf(Term(1, "C2H3ClO", "CH3COCl"), Term(2, "NH3", "NH3")), listOf(Term(1, "C2H5NO", "CH3CONH2"), Term(1, "NH4Cl", "NH4Cl")),
            L10n("氨用两倍量", "two equivalents of ammonia"), ConditionKind.NOTE, listOf(ReactionType.SUBSTITUTION),
            listOf(
                step("乙酰氯和氨", "Acetyl chloride and ammonia",
                    "酰氯是羧酸衍生物里最活泼的一类：氯的电负性大，把羰基碳上的电子拉过去，羰基碳带一点正电。氨的氮上有一对孤电子对，是亲核试剂。",
                    "Acid chlorides are among the most reactive carboxylic acid derivatives: the electronegative chlorine draws electrons away from the carbonyl carbon, which is left slightly positive. Ammonia has a lone pair on nitrogen and is a nucleophile.",
                    cast.frame(start, base + bond("c1", "o", order = 2) + bond("c1", "cl") + bond("n", "hn1"), partial = mapOf("c1" to 1, "o" to -1))),
                step("氨从平面上方进攻羰基碳", "Ammonia attacks the carbonyl carbon from above the plane",
                    "氮用孤电子对接近羰基碳（金色虚线），C=O 的一对电子同时退到氧上（红色虚线）。这一步加成通常是整个反应里最慢的一步。",
                    "Nitrogen brings its lone pair towards the carbonyl carbon (gold dashes) while one pair of the C=O electrons moves back onto oxygen (red dashes). This addition is usually the slowest step of the reaction.",
                    cast.frame(near, base + bond("c1", "o", order = 2, mark = BondMark.BREAK_ONE) + bond("c1", "cl") + bond("n", "hn1") + bond("n", "c1", mark = BondMark.FORMING), partial = mapOf("c1" to 1, "o" to -1))),
                step("四面体中间体", "The tetrahedral intermediate",
                    "新的 C—N 键形成。原来平面的羰基碳现在连着四个基团：CH₃、O⁻、Cl 和 NH₃⁺，成了四面体。氧带负电，氮带正电，整个中间体是电中性的。",
                    "The new C–N bond is made. The carbon that was flat now holds four groups, CH₃, O⁻, Cl and NH₃⁺, and is tetrahedral. Oxygen is negative and nitrogen positive; the intermediate as a whole is neutral.",
                    cast.frame(tetra, base + bond("c1", "o") + bond("c1", "cl") + bond("n", "hn1") + bond("n", "c1", mark = BondMark.NEW), charges = mapOf("o" to -1, "n" to 1))),
                step("C=O 重新形成，Cl⁻ 离开", "C=O forms again and chloride leaves",
                    "氧上的一对电子回来重新形成 C=O，碳就得放开一个基团：C—Cl 键断开，氯带着这对电子成为 Cl⁻ 离开。氯被 NH₃ 取代了：先加成、再消去，这就是羰基上的亲核取代。",
                    "A pair of electrons on oxygen comes back to re-form C=O, so the carbon must let one group go: the C–Cl bond breaks and chlorine leaves with that pair as Cl⁻. Chlorine has been replaced by NH₃: addition, then elimination, which is nucleophilic acyl substitution.",
                    cast.frame(lost, base + bond("c1", "o", order = 2) + bond("n", "hn1") + bond("n", "c1", mark = BondMark.NEW), charges = mapOf("n" to 1, "cl" to -1))),
                step("第二个氨拿走 H⁺", "A second ammonia takes H⁺",
                    "氮上多一个 H，带正电。第二个 NH₃ 把这个 H⁺ 拿走，得到乙酰胺和 NH₄⁺；NH₄⁺ 和 Cl⁻ 就是副产物氯化铵。所以氨要用两倍量：一份和酰氯反应，一份接住生成的 HCl。",
                    "Nitrogen has one H too many and is positive. A second NH₃ takes that H⁺, giving acetamide and NH₄⁺; NH₄⁺ and Cl⁻ are the by-product ammonium chloride. That is why two equivalents of ammonia are used: one reacts with the acid chloride, the other takes up the HCl formed.",
                    cast.frame(done, base + bond("c1", "o", order = 2) + bond("n", "c1", mark = BondMark.NEW) + bond("nb", "hn1", mark = BondMark.NEW), charges = mapOf("nb" to 1, "cl" to -1))),
            ),
            L10n(
                "酰氯和氨或胺反应很快，生成酰胺。反应会生成 HCl，所以胺要用两倍量：一份和酰氯反应，一份和 HCl 生成铵盐；也常用一份胺加一份便宜的碱（比如 NaOH）。一取代、二取代的胺都可以，三取代的胺（R₃N）不行。这是羰基上的亲核取代：亲核试剂先加到 C=O 上，得到四面体中间体，再赶走原来连在羰基碳上的一个基团。教材里的例子是 2-甲基丙酰氯和两份氨生成 2-甲基丙酰胺和氯化铵；这里画的是结构最简单的乙酰氯。",
                "Acid chlorides react rapidly with ammonia and amines to give amides. HCl is formed, so two equivalents of the amine are used: one reacts with the acid chloride and one with the HCl, giving an ammonium chloride salt; often one equivalent of the amine is used with one of an inexpensive base such as NaOH instead. Monosubstituted and disubstituted amines can be used, but not trisubstituted amines (R₃N). This is nucleophilic acyl substitution: the nucleophile adds to C=O to give a tetrahedral intermediate, which then expels one of the groups first bonded to the carbonyl carbon. The textbook's example is 2-methylpropanoyl chloride with two equivalents of ammonia, giving 2-methylpropanamide and ammonium chloride; the simplest acid chloride, acetyl chloride, is drawn here.",
            ),
            L10n(
                "工业上用这个反应制药。比如镇静药三甲氧啉（trimetozine），就是用 3,4,5-三甲氧基苯甲酰氯和吗啉在一份 NaOH 存在下反应制得的。",
                "Industry makes medicines this way. The sedative trimetozine, for example, is made from 3,4,5-trimethoxybenzoyl chloride and the amine morpholine in the presence of one equivalent of NaOH.",
            ),
            both(openstax("21.4", "Chemistry of Acid Halides"), openstax("21.2", "Nucleophilic Acyl Substitution Reactions")),
            conditionSteps = setOf(1, 2, 3),
            uses = true,
        )
    }

    val ALL: List<Reaction> by lazy { listOf(sn2(), sn1(), e2(), e1(), markovnikov(), bromobenzene(), cyanohydrin(), imine(), grignard(), conjugate(), radicalChain(), dielsAlder(), polyethylene(), peptide(), saponification(), esterificationMechanism(), aldol(), aldolDehydration(), nitrobenzene(), friedelCrafts(), bromonium(), hydrideReduction(), enol(), snar(), hydroboration(), dieneAddition(), benzyne(), decarboxylation(), epoxideOpening(), claisen(), acetal(), wittig(), aminolysis(), hydration(), halohydrin()) }
}
