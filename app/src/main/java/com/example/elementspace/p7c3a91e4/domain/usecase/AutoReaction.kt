package com.example.elementspace.p7c3a91e4.domain.usecase

import com.example.elementspace.p7c3a91e4.domain.model.BondMark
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
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Builds a reaction from its equation alone (M5): every formula unit is drawn as a small
 * schematic cluster, and the four steps show the atoms of the reactants regrouping into the
 * products — reactants, old bonds break, atoms separate, products with new bonds. The clusters
 * show which atoms belong together and that atoms are conserved, not real geometry.
 */
object AutoReaction {
    /** What the data row says; [visuals] and [condition] come from the condition key. */
    class Spec(
        val id: String,
        val equation: String,
        val condition: L10n?,
        val visuals: List<ConditionVisual>,
        val types: List<ReactionType>,
        val stages: Set<SchoolStage>,
        val source: L10n,
        val phenomenon: L10n,
    )

    fun parseSide(text: String): List<Term> =
        text.split(" + ").map { raw ->
            val t = raw.trim()
            val digits = t.takeWhile { it.isDigit() }
            Term(if (digits.isEmpty()) 1 else digits.toInt(), t.drop(digits.length))
        }

    fun build(spec: Spec): Reaction {
        val reversible = " <=> " in spec.equation
        val (left, right) = spec.equation.split(if (reversible) " <=> " else " = ").map(::parseSide)
        val pictures = frames(left, right)
        val leftCount = countText(ChemicalFormula.side(left))
        val rightCount = countText(ChemicalFormula.side(right))
        val conditionZh = spec.condition?.let { "条件：${it.zh}。" } ?: ""
        val conditionEn = spec.condition?.let { " Condition: ${it.en}." } ?: ""
        val steps =
            listOf(
                ReactionStep(L10n("反应物", "Reactants"), L10n("反应前：${leftCount.zh}。每个球是一个原子，标着元素符号。", "Before: ${leftCount.en}. Each ball is one atom, labelled with its symbol."), pictures[0], 0),
                ReactionStep(L10n("旧键断开", "Old bonds break"), L10n("反应物里的化学键断开（红色虚线）。$conditionZh", "The bonds in the reactants break (red dashes).$conditionEn"), pictures[1], 0),
                ReactionStep(L10n("原子重新组合", "Atoms regroup"), L10n("示意：原子分开，再按生成物的方式组合。", "Schematic: the atoms come apart and regroup as the products."), pictures[2], 0),
                ReactionStep(
                    L10n("生成物", "Products"),
                    L10n("反应后：${rightCount.zh}。原子的种类和个数都没变，只是重新组合（金色是新键）。", "After: ${rightCount.en}. Same kinds and numbers of atoms, only regrouped (gold = new bonds)."),
                    pictures[3],
                    0,
                ),
            )
        return Reaction(
            id = spec.id,
            reactants = left,
            products = right,
            condition = spec.condition,
            types = spec.types,
            stages = spec.stages,
            redox = emptyList(),
            loseLabel = L10n("", ""),
            gainLabel = L10n("", ""),
            steps = steps,
            property = L10n(spec.types.joinToString("") { DEFINITIONS.getValue(it).zh }, spec.types.joinToString(" ") { DEFINITIONS.getValue(it).en }),
            phenomenon = spec.phenomenon,
            source = spec.source,
            kind = ReactionKind.BONDS,
            reversible = reversible,
            visuals = spec.visuals,
            conditionSteps = setOf(1, 2),
            schematic = true,
        )
    }

    private val DEFINITIONS =
        mapOf(
            ReactionType.COMBINATION to L10n("化合反应：两种或两种以上物质生成另一种物质。", "Combination: two or more substances form one."),
            ReactionType.DECOMPOSITION to L10n("分解反应：一种物质生成两种或两种以上其他物质。", "Decomposition: one substance gives two or more."),
            ReactionType.DISPLACEMENT to L10n("置换反应：一种单质和一种化合物生成另一种单质和另一种化合物。", "Displacement: an element and a compound give another element and another compound."),
            ReactionType.DOUBLE_DISPLACEMENT to L10n("复分解反应：两种化合物互相交换成分，生成另外两种化合物。", "Double displacement: two compounds swap partners."),
            ReactionType.REDOX to L10n("氧化还原反应：反应前后有元素的化合价发生变化。", "Redox: some element's oxidation state changes."),
            ReactionType.IONIC_BOND to L10n("", ""),
            ReactionType.COVALENT_BOND to L10n("", ""),
            ReactionType.SUBSTITUTION to L10n("", ""),
            ReactionType.ADDITION to L10n("", ""),
            ReactionType.ESTERIFICATION to L10n("", ""),
            ReactionType.ELIMINATION to L10n("", ""),
            ReactionType.POLYMERIZATION to L10n("", ""),
            ReactionType.CONDENSATION to L10n("", ""),
        )

    private fun countText(counts: Map<String, Int>): L10n {
        val ordered = counts.entries.sortedBy { it.key }
        return L10n(ordered.joinToString("，") { "${it.key} ${it.value} 个" }, ordered.joinToString(", ") { "${it.key} ${it.value}" })
    }

    // ---- layout ----------------------------------------------------------------------------

    /** [loose]: an ion written outside the square brackets of a complex ion (Na in Na[Al(OH)4]); it stands beside the complex, with no bond drawn. */
    private class Atom(val symbol: String, val group: Int, var p: Vec3 = Vec3.ZERO, val loose: Boolean = false)

    private class Unit(val atoms: List<Atom>, val bonds: List<Pair<Int, Int>>) {
        /** Half the room it needs each way, including step 3 where it spreads by APART: a box, so flat molecules stack closely. */
        val halfWidth: Float get() = atoms.maxOf { kotlin.math.abs(it.p.x) } * APART + PAD
        val halfHeight: Float get() = atoms.maxOf { kotlin.math.abs(it.p.y) } * APART + PAD
    }

    private val NONMETALS = setOf("H", "He", "B", "C", "N", "O", "F", "Ne", "Si", "P", "S", "Cl", "Ar", "As", "Se", "Br", "Kr", "Te", "I", "Xe", "At", "Rn")

    /** Atoms that usually sit in the middle of their formula (S in SO₄, Mn in MnO₄, Xe in XeF₄ …). */
    private val CENTRES = listOf("S", "N", "C", "P", "Si", "B", "Cl", "Br", "I", "Se", "As", "Sb", "Te", "Xe", "Kr", "Rn", "Cr", "Mn", "V", "Mo", "W", "Re", "Tc", "Os", "Ru", "Ge", "Sn", "Pb", "Al", "Be", "Au", "Pt")

    private const val BOND = 1.5f
    private const val BOND_H = 1.05f

    /** Step 3 spreads each reactant cluster by this factor about its own centre. */
    private const val APART = 1.3f

    /** Space between clusters, ångström; leaves room for step 3's spread. */
    private const val GAP = 0.5f

    /** Room around a unit's outermost atom centres: a ball radius and a little air. */
    private const val PAD = 0.55f

    /** Atoms of one formula unit in order, with an id per parenthesised group copy (0 = main). */
    private fun atoms(formula: String): List<Atom> {
        val out = ArrayList<Atom>()
        var group = 0
        var i = 0
        // Square brackets set a complex ion off (Na[Al(OH)4]); what is outside them is a loose ion. A number after "]" is not handled.
        val complex = '[' in formula
        var inside = false
        fun number(): Int {
            val start = i
            while (i < formula.length && formula[i].isDigit()) i++
            return if (i == start) 1 else formula.substring(start, i).toInt()
        }
        fun symbol(): String {
            val start = i++
            while (i < formula.length && formula[i].isLowerCase()) i++
            return formula.substring(start, i)
        }
        while (i < formula.length) {
            when (formula[i]) {
                '[' -> { inside = true; i++ }
                ']' -> {
                    inside = false
                    i++
                    require(i >= formula.length || !formula[i].isDigit()) { "a multiplied [...] group is not drawn: $formula" }
                }
                '(' -> {
                    i++
                    val inner = ArrayList<Pair<String, Int>>()
                    while (formula[i] != ')') inner += symbol() to number()
                    i++
                    repeat(number()) {
                        group++
                        inner.forEach { (s, n) -> repeat(n) { out += Atom(s, group) } }
                    }
                }
                else -> {
                    val s = symbol()
                    repeat(number()) { out += Atom(s, 0, loose = complex && !inside) }
                }
            }
        }
        return out
    }

    private fun centreOf(list: List<Atom>): Atom? {
        val heavy = list.filter { it.symbol != "H" && it.symbol != "O" }
        val singles = heavy.groupBy { it.symbol }.filterValues { it.size == 1 }.keys
        val pick = CENTRES.firstOrNull { it in singles } ?: singles.firstOrNull { it in NONMETALS } ?: singles.firstOrNull()
        if (pick != null) return heavy.first { it.symbol == pick }
        val oxygens = list.filter { it.symbol == "O" }
        return if (heavy.isEmpty() && oxygens.size == 1) oxygens.first() else null
    }

    /** Lays one formula unit out around the origin (ångström, z = 0). */
    private fun unit(formula: String): Unit {
        val atoms = atoms(formula)
        val bonds = ArrayList<Pair<Int, Int>>()
        if (atoms.size == 1) return Unit(atoms, bonds)
        fun idx(a: Atom) = atoms.indexOf(a)

        /** [boundFirst]: the first oxygen of the ring is the one an oxoanion is bound through (it points at the metal), so no H goes on it. */
        fun place(list: List<Atom>, centre: Atom?, origin: Vec3, start: Float, spread: Float, boundFirst: Boolean = false, tied: Boolean = false) {
            val hs = list.filter { it.symbol == "H" && it != centre }
            val metalsOnO = if (centre != null && list.any { it.symbol == "O" && it != centre }) list.filter { it != centre && it.symbol != "O" && it.symbol != "H" && it.symbol !in NONMETALS } else emptyList()
            val ring = list.filter { it != centre && it.symbol != "H" && it !in metalsOnO }
            val oxygensHere = list.any { it.symbol == "O" && it != centre }
            // With no oxygen to carry them, H sits on the centre, spaced with its other neighbours (NH₄Cl, CH₄).
            val hOnCentre = centre != null && !oxygensHere
            if (centre != null) {
                centre.p = origin
                val around = if (hOnCentre) ring + hs else ring
                around.forEachIndexed { k, a ->
                    // A full circle starts on the x axis (CO₂ lies flat); a half fan is centred on its direction.
                    val t = start + spread * (k + if (spread > 6f) 0f else 0.5f) / around.size
                    a.p = origin + Vec3(cos(t), sin(t), 0f) * (if (a.symbol == "H") BOND_H else BOND)
                    if (!a.loose || tied) bonds += idx(centre) to idx(a)
                }
                if (hOnCentre) return
            } else if (ring.isNotEmpty()) {
                // No single centre (Fe₂O₃, N₂, P₂O₅ …): a ring, alternating elements where it can.
                val byElement = ring.groupBy { it.symbol }.values.map { ArrayDeque(it) }
                val ordered = ArrayList<Atom>()
                while (byElement.any { it.isNotEmpty() }) byElement.forEach { q -> q.removeFirstOrNull()?.let { ordered += it } }
                val n = ordered.size
                val r = if (n <= 2) BOND / 2f else (BOND * 0.87f / 2f) / sin((PI / n).toFloat())
                ordered.forEachIndexed { k, a ->
                    val t = start + 2f * PI.toFloat() * k / n
                    a.p = origin + Vec3(cos(t), sin(t), 0f) * r
                }
                if (n == 2) bonds += idx(ordered[0]) to idx(ordered[1])
                else if (n > 2) for (k in 0 until n) bonds += idx(ordered[k]) to idx(ordered[(k + 1) % n])
            }
            // Metals of a salt hang on an oxygen (Cu on SO₄), pointing away from the centre.
            val oxygens = list.filter { it.symbol == "O" && it != centre }
            val metalHosts = HashSet<Atom>()
            metalsOnO.forEachIndexed { k, m ->
                val host = oxygens[k % oxygens.size]
                metalHosts += host
                m.p = host.p + direction(host.p - origin) * (BOND * 1.1f)
                bonds += idx(host) to idx(m)
            }
            // H on an O if there is one, else on the centre, else on a ring atom; H₂ is a pair.
            // An O that already holds a metal is left alone (NaHCO₃: Na on one O, H on another).
            val bound = oxygens.firstOrNull()?.takeIf { boundFirst }
            val hosts = oxygens.filter { it !in metalHosts && it !== bound }.ifEmpty { oxygens }.ifEmpty { listOfNotNull(centre).ifEmpty { ring } }
            if (hosts.isEmpty()) {
                hs.forEachIndexed { k, h -> h.p = origin + Vec3(if (k == 0) -BOND_H / 2 else BOND_H / 2, 0f, 0f) }
                if (hs.size == 2) bonds += idx(hs[0]) to idx(hs[1])
                return
            }
            val assigned = hs.mapIndexed { k, h -> h to hosts[k % hosts.size] }
            val totals = assigned.groupingBy { it.second }.eachCount()
            val seen = HashMap<Atom, Int>()
            assigned.forEach { (h, host) ->
                val k = seen[host] ?: 0
                seen[host] = k + 1
                val out = host.p - origin
                val t =
                    if (out.length() < 1e-3f) start + k * 2f * PI.toFloat() / totals.getValue(host)
                    else atan2(out.y, out.x) + (k - (totals.getValue(host) - 1) / 2f) * 0.9f
                h.p = host.p + Vec3(cos(t), sin(t), 0f) * BOND_H
                bonds += idx(host) to idx(h)
            }
        }

        // An ion outside the square brackets is put down last, where there is room (v1.85.0).
        val main = atoms.filter { it.group == 0 && !it.loose }
        val groups = atoms.filter { it.group > 0 }.groupBy { it.group }.values.toList()
        val centre = centreOf(main)
        place(main, centre, Vec3.ZERO, 0f, 2f * PI.toFloat())
        groups.forEachIndexed { k, g ->
            val t = (PI / 2).toFloat() + 2f * PI.toFloat() * (k + 0.5f) / groups.size
            val dir = Vec3(cos(t), sin(t), 0f)
            val anchor = (centre ?: main.minByOrNull { (it.p - dir * 10f).length() })
            // Cyanide holds a metal through its carbon (v1.85.0: it used to be drawn C–N–metal).
            val cyanide = g.size == 2 && g.map { it.symbol }.toSet() == setOf("C", "N")
            val gc = if (cyanide) g.first { it.symbol == "C" } else centreOf(g) ?: g.first { it.symbol != "H" }
            // Oxoanions (NO₃, HCO₃) bind through an oxygen; OH, NH₄ and CO through their centre.
            val oxo = g.count { it.symbol == "O" } >= 3 && gc.symbol != "O"
            val via =
                if (oxo) {
                    // v1.49.0: the anion stands two bonds out with one oxygen turned to the metal, the others spaced round its
                    // centre. Until then it was a half fan facing away, tied back by a bond over twice the usual length, and
                    // the H of HCO₃ could land on the oxygen that held the metal (Ca(HCO₃)₂).
                    place(g, gc, (anchor?.p ?: Vec3.ZERO) + dir * (BOND * 2f), t + PI.toFloat(), 2f * PI.toFloat(), boundFirst = true)
                    g.first { it.symbol == "O" }
                } else {
                    place(g, gc, (anchor?.p ?: Vec3.ZERO) + dir * (BOND * if (g.size > 2) 2.2f else 1.3f), t - PI.toFloat() / 2f, PI.toFloat())
                    gc
                }
            if (anchor != null) bonds += idx(anchor) to idx(via)
        }
        // v1.85.0 (QA q13-1): an ion written outside the brackets used to take a place on the ring round the centre, which
        // could be the very spot a ligand group was put (Na on top of a CN of Na[Au(CN)2]); two atoms nearly on top of each
        // other made every ball of the picture shrink to half size. It now stands in the nearest free spot, with no bond.
        val settled = atoms.filter { !it.loose }.toMutableList()
        val outside = atoms.filter { it.loose }
        val anion = if (outside.size > 1) centreOf(outside)?.takeIf { c -> outside.any { it.symbol == "O" && it !== c } } else null
        // v1.94.0 (QA q14-2): and outside the coordination shell. The nearest free spot was often a gap between two ligands
        // right beside the metal: the two Cl⁻ of [Ni(NH3)6]Cl2 stood inside the octahedron, and the outer Fe of
        // KFe[Fe(CN)6] between two cyanides, as if they were bound to the metal.
        val shell = (settled.maxOfOrNull { it.p.length() } ?: 0f) + OUTSIDE
        if (anion != null) {
            // A counter-ion of several atoms (the sulfate of [Cu(NH3)4]SO4) is one cluster with its own bonds, a bond length clear of the complex.
            place(outside, anion, freeSpot(settled.map { it.p }, LOOSE_CLEAR + BOND, shell + BOND), 0f, 2f * PI.toFloat(), tied = true)
        } else {
            outside.forEach { ion ->
                ion.p = freeSpot(settled.map { it.p }, LOOSE_CLEAR, shell)
                settled += ion
            }
        }
        // Centre the unit.
        val mid = atoms.fold(Vec3.ZERO) { a, b -> a + b.p } * (1f / atoms.size)
        atoms.forEach { it.p = it.p - mid }
        return Unit(atoms, bonds)
    }

    /** Closest any other atom of the unit comes to a loose ion, ångström: two of the largest balls at full size, with air. */
    private const val LOOSE_CLEAR = 1.4f

    /**
     * How far beyond the outermost atom of a complex an ion written outside the brackets stands, ångström: more than a
     * bond length ([BOND]), so that it cannot be taken for one more atom on the end of a ligand.
     */
    private const val OUTSIDE = 1.6f

    /** The nearest point to the origin, from [from] out, that is [clear] from every atom in [taken]; above the centre first, then to either side. */
    private fun freeSpot(taken: List<Vec3>, clear: Float, from: Float): Vec3 {
        for (step in 0..60) {
            val r = from + 0.25f * step
            for (k in 0 until 24) {
                val t = (PI / 2).toFloat() + (if (k % 2 == 0) k / 2 else -(k + 1) / 2) * (PI / 12).toFloat()
                val p = Vec3(cos(t), sin(t), 0f) * r
                if (taken.all { (it - p).length() >= clear }) return p
            }
        }
        error("no room for a loose ion")
    }

    private fun direction(v: Vec3): Vec3 = if (v.length() < 1e-4f) Vec3(0f, 1f, 0f) else v * (1f / v.length())

    private class Placed(val unit: Unit, val offset: Vec3)

    /**
     * Units row by row, each row centred on the origin. Both sides of the
     * equation are drawn in the same place (v1.18.0): the atoms regroup where they are, so the
     * picture can be twice as large as when products stood beside the reactants.
     */
    private fun stack(rows: List<List<Unit>>): List<Placed> {
        val heights = rows.map { r -> 2f * r.maxOf { it.halfHeight } + GAP }
        val widths = rows.map { r -> r.sumOf { (2f * it.halfWidth + GAP).toDouble() }.toFloat() - GAP }
        var y = heights.sum() / 2f
        val out = ArrayList<Placed>()
        rows.forEachIndexed { ri, r ->
            var x = -widths[ri] / 2f
            val cy = y - heights[ri] / 2f
            r.forEach { u ->
                out += Placed(u, Vec3(x + u.halfWidth, cy, 0f))
                x += 2f * u.halfWidth + GAP
            }
            y -= heights[ri]
        }
        return out
    }

    /** Rows no wider than [limit] ångström: a row takes units until the next one would not fit (v1.85.0). */
    private fun flow(units: List<Unit>, limit: Float): List<List<Unit>> {
        val rows = ArrayList<MutableList<Unit>>()
        var width = 0f
        units.forEach { u ->
            val w = 2f * u.halfWidth
            if (rows.isEmpty() || width + GAP + w > limit + 1e-3f) {
                rows += mutableListOf(u)
                width = w
            } else {
                rows.last() += u
                width += GAP + w
            }
        }
        return rows
    }

    /** Width and height one side needs, with step 3's spread ([spread] = APART for reactants). */
    private fun extent(placed: List<Placed>, spread: Float): Pair<Float, Float> {
        val all = placed.flatMap { pl -> pl.unit.atoms.map { pl.offset + it.p * spread } }
        return (all.maxOf { it.x } - all.minOf { it.x } + 2f * MARGIN) to (all.maxOf { it.y } - all.minOf { it.y } + 2f * MARGIN)
    }

    /** The row length that lets the side be drawn largest in the WIDTH x HEIGHT window. */
    private fun bestSide(terms: List<Term>, spread: Float): List<Placed> {
        val units = terms.flatMap { t -> List(t.coefficient) { unit(t.formula) } }
        // Rows of one to four units, as before; then (v1.85.0, QA q13-1) rows filled by width, which is what lets two long
        // units share a row while four short ones share the next. The first of equally good layouts wins, so a picture
        // that rows of equal count already drew as large as it can be is unchanged.
        val widest = units.maxOf { 2f * it.halfWidth }
        val total = units.sumOf { (2f * it.halfWidth + GAP).toDouble() }.toFloat() - GAP
        val layouts = ((1..4).map { units.chunked(it) } + (0..FLOW_TRIES).map { k -> flow(units, widest + (total - widest) * k / FLOW_TRIES) }).distinct()
        val best = layouts.map(::stack).maxBy { placed -> extent(placed, spread).let { (w, h) -> min(WIDTH / w, HEIGHT / h) } }
        // Centre on the atoms themselves: rows are packed by radius, which is not where the atoms end.
        val all = best.flatMap { pl -> pl.unit.atoms.map { pl.offset + it.p * spread } }
        val mid = Vec3((all.maxOf { it.x } + all.minOf { it.x }) / 2f, (all.maxOf { it.y } + all.minOf { it.y }) / 2f, 0f)
        return best.map { Placed(it.unit, it.offset - mid) }
    }

    /** Row widths tried between the widest unit and everything in one row. */
    private const val FLOW_TRIES = 12

    /** Room around the outermost atom centres, ångström (a ball radius and a little air). */
    private const val MARGIN = 0.7f

    /**
     * The window the picture must fit, scene units. The side card starts at x = 0.8, but it stands nearer the viewer
     * than the picture, so a ball at x = 0.7 is seen touching its edge (QA q16-6, q17-5: the outer chlorine of SbCl₅).
     * Half-width 0.65 since v1.101.0 (0.7 before).
     */
    private const val WIDTH = 1.3f
    private const val HEIGHT = 1.0f

    /** Largest scene units per ångström: a two-atom picture should not fill the whole window. */
    private const val SCALE_MAX = 0.2f

    /** Balls are drawn this much larger than in real ball-and-stick models, so their symbols can be read. */
    private const val BALLS = 1.35f

    /** Ball radii in ångström, as the scene draws them (ui BallStick.ball); the overlap test checks the two agree. */
    private fun ball(symbol: String): Float = when (symbol) { "C" -> 0.36f; "H" -> 0.24f; "O" -> 0.34f; "Cl" -> 0.44f; "Br" -> 0.48f; else -> 0.4f }

    /** The four frames, in scene units, with atom ids kept from reactants to products. */
    fun frames(left: List<Term>, right: List<Term>): List<ReactionFrame> {
        val l = bestSide(left, APART)
        val r = bestSide(right, 1f)
        val (lw, lh) = extent(l, APART)
        val (rw, rh) = extent(r, 1f)
        val shift = Vec3.ZERO
        val scale = min(SCALE_MAX, min(WIDTH / max(lw, rw), HEIGHT / max(lh, rh)))

        // Reactant atom ids: a<unit>_<atom>.
        data class Slot(val id: String, val symbol: String, val unit: Int, val start: Vec3, val centre: Vec3)
        val slots = l.flatMapIndexed { ui, pl -> pl.unit.atoms.mapIndexed { ai, a -> Slot("a${ui}_$ai", a.symbol, ui, pl.offset + a.p, pl.offset) } }
        val startBonds = l.flatMapIndexed { ui, pl -> pl.unit.bonds.map { (i, j) -> FrameBond("a${ui}_$i", "a${ui}_$j") } }

        // Each product atom takes a reactant atom of the same element, preferring a reactant unit it already drew from.
        val used = HashSet<String>()
        val end = HashMap<String, Vec3>()
        val endBonds = ArrayList<FrameBond>()
        r.forEach { pl ->
            val taken = HashSet<Int>()
            val ids = pl.unit.atoms.map { a ->
                val slot = slots.firstOrNull { it.id !in used && it.symbol == a.symbol && it.unit in taken } ?: slots.first { it.id !in used && it.symbol == a.symbol }
                used += slot.id
                taken += slot.unit
                end[slot.id] = pl.offset + a.p
                slot.id
            }
            pl.unit.bonds.forEach { (i, j) -> endBonds += FrameBond(ids[i], ids[j], mark = BondMark.NEW) }
        }

        // Balls as large as BALLS allows without two of them touching in any frame.
        val layouts = listOf<(Slot) -> Vec3>({ it.start }, { it.centre + (it.start - it.centre) * APART }, { end.getValue(it.id) })
        var balls = BALLS
        layouts.forEach { positions ->
            for (i in slots.indices) for (j in i + 1 until slots.size) {
                val room = (positions(slots[i]) - positions(slots[j])).length() / (ball(slots[i].symbol) + ball(slots[j].symbol))
                balls = min(balls, room * 0.96f)
            }
        }

        fun frame(positions: (Slot) -> Vec3, bonds: List<FrameBond>) =
            ReactionFrame(atoms = slots.map { FrameAtom(it.id, it.symbol, (positions(it) - shift) * scale) }, bonds = bonds, atomScale = scale, ballScale = balls)

        return listOf(
            frame({ it.start }, startBonds),
            frame({ it.start }, startBonds.map { it.copy(mark = BondMark.BREAK) }),
            frame({ it.centre + (it.start - it.centre) * APART }, emptyList()),
            frame({ end.getValue(it.id) }, endBonds),
        )
    }
}
