package com.example.elementspace.p7c3a91e4.data.repository

import com.example.elementspace.p7c3a91e4.domain.model.L10n
import com.example.elementspace.p7c3a91e4.domain.model.MolAtom
import com.example.elementspace.p7c3a91e4.domain.model.MolBond
import com.example.elementspace.p7c3a91e4.domain.model.Molecule
import com.example.elementspace.p7c3a91e4.domain.model.Skeleton
import com.example.elementspace.p7c3a91e4.domain.model.Vec3
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Crystal structures (v1.22.0): one unit cell of each, shown in the molecule Volume. Atoms sit where the
 * structure type puts them, scaled by the measured cell edge (Å); a stick joins nearest neighbours only
 * and, in an ionic or metallic crystal, stands for "these two touch", not for a covalent bond.
 *
 * Structure types: 人教版 选择性必修2 第三章「晶体结构与性质」 (NaCl, CsCl, CaF₂, dry ice, metals).
 * Cell edges: Wyckoff, Crystal Structures, 2nd ed. (1963); CsPbI₃ from Trots & Myagkota (2008).
 * [NEAREST] keeps the nearest-neighbour distance of each for the tests.
 */
object Crystals {
    private val S_IONIC = L10n("人教版高中化学 选择性必修2 第三章第三节「金属晶体与离子晶体」", "PEP Structure of Matter, Ch. 3 §3 (Metallic and ionic crystals)")
    private val S_MOLECULAR = L10n("人教版高中化学 选择性必修2 第三章第二节「分子晶体与共价晶体」", "PEP Structure of Matter, Ch. 3 §2 (Molecular and covalent crystals)")
    private val S_CELL = L10n("晶胞边长：Wyckoff, Crystal Structures 第 2 版（1963）", "Cell edges: Wyckoff, Crystal Structures, 2nd ed. (1963)")
    private val S_CSPBI3 = L10n("晶胞边长：Trots & Myagkota, J. Phys. Chem. Solids 69, 2520–2526 (2008), doi:10.1016/j.jpcs.2008.05.007", "Cell edge: Trots & Myagkota, J. Phys. Chem. Solids 69, 2520–2526 (2008), doi:10.1016/j.jpcs.2008.05.007")
    private val S_DRYICE = L10n("晶胞和原子坐标：Simon & Peters, Acta Cryst. B36, 2750–2751 (1980), doi:10.1107/S0567740880009879", "Cell and atom positions: Simon & Peters, Acta Cryst. B36, 2750–2751 (1980), doi:10.1107/S0567740880009879")
    private val S_WELLS = L10n("Wells, Structural Inorganic Chemistry 第 5 版（1984）", "Wells, Structural Inorganic Chemistry, 5th ed. (1984)")

    private fun src(vararg parts: L10n) = L10n(parts.joinToString("；") { it.zh }, parts.joinToString("; ") { it.en })

    /** Atoms of one cell in ångström; [join] adds a stick between every pair of the given kinds [length] apart. */
    private class Cell {
        val atoms = ArrayList<MolAtom>()
        val bonds = ArrayList<MolBond>()

        fun add(symbol: String, x: Float, y: Float, z: Float): Int {
            atoms += MolAtom(symbol, Vec3(x, y, z))
            return atoms.lastIndex
        }

        fun join(a: String, b: String, length: Float, tolerance: Float = 0.04f) {
            for (i in atoms.indices) for (j in i + 1 until atoms.size) {
                val kinds = setOf(atoms[i].symbol, atoms[j].symbol)
                if (kinds != setOf(a, b)) continue
                if (abs(atoms[i].position.distanceTo(atoms[j].position) - length) <= tolerance) bonds += MolBond(i, j)
            }
        }

        /** A stick between every [stick].a and [stick].b that are [stick].min to [stick].max apart. */
        fun join(stick: Stick) {
            for (i in atoms.indices) for (j in i + 1 until atoms.size) {
                if (setOf(atoms[i].symbol, atoms[j].symbol) != setOf(stick.a, stick.b)) continue
                if (atoms[i].position.distanceTo(atoms[j].position) in stick.min..stick.max) bonds += MolBond(i, j)
            }
        }

        /** The different lengths of the sticks between [a] and [b], shortest first, as text with two decimals. */
        fun lengths(a: String, b: String): List<String> {
            val all = bonds.filter { setOf(atoms[it.a].symbol, atoms[it.b].symbol) == setOf(a, b) }.map { atoms[it.a].position.distanceTo(atoms[it.b].position) }.sorted()
            val groups = ArrayList<MutableList<Float>>()
            all.forEach { d -> if (groups.isNotEmpty() && d - groups.last().first() < 0.02f) groups.last() += d else groups += mutableListOf(d) }
            return groups.map { String.format(Locale.US, "%.2f", it.average()) }
        }

        val outline = ArrayList<Pair<Vec3, Vec3>>()

        /** The twelve edges of the cube of edge [a] with one corner at the origin. */
        fun cube(a: Float) {
            for (axis in 0..2) for (u in 0..1) for (w in 0..1) {
                fun point(t: Float) = when (axis) { 0 -> Vec3(t, u * a, w * a); 1 -> Vec3(u * a, t, w * a); else -> Vec3(u * a, w * a, t) }
                outline += point(0f) to point(a)
            }
        }

        fun bond(a: Int, b: Int, order: Int) {
            bonds += MolBond(a, b, order)
        }

        fun centred(): Cell {
            // The middle of the cell when it has an outline (the O atoms of dry ice poke out of it), else of the atoms.
            val points = outline.flatMap { listOf(it.first, it.second) }.ifEmpty { atoms.map { it.position } }
            val lo = Vec3(points.minOf { it.x }, points.minOf { it.y }, points.minOf { it.z })
            val hi = Vec3(points.maxOf { it.x }, points.maxOf { it.y }, points.maxOf { it.z })
            val c = (lo + hi) * 0.5f
            atoms.replaceAll { it.copy(position = it.position - c) }
            outline.replaceAll { (p, q) -> (p - c) to (q - c) }
            return this
        }
    }

    /** The corners and face centres of a cube of edge [a]. */
    private fun fcc(a: Float): List<Vec3> =
        buildList {
            for (i in 0..2) for (j in 0..2) for (k in 0..2) {
                // Corners have no coordinate at a/2, face centres exactly two.
                if (listOf(i, j, k).count { it == 1 } in setOf(0, 2)) add(Vec3(i * a / 2f, j * a / 2f, k * a / 2f))
            }
        }

    /** [corner] on the corners and face centres, [centre] on the edge middles and in the middle of the cell. */
    private fun rockSalt(corner: String, centre: String, a: Float) =
        Cell().apply {
            for (i in 0..2) for (j in 0..2) for (k in 0..2) add(if ((i + j + k) % 2 == 0) corner else centre, i * a / 2f, j * a / 2f, k * a / 2f)
            join(corner, centre, a / 2f)
            cube(a)
        }.centred()

    private fun caesiumChloride(a: Float) =
        Cell().apply {
            for (i in 0..1) for (j in 0..1) for (k in 0..1) add("Cl", i * a, j * a, k * a)
            add("Cs", a / 2f, a / 2f, a / 2f)
            join("Cs", "Cl", a * sqrt(3f) / 2f)
            cube(a)
        }.centred()

    private val HALF_TETRAHEDRAL = listOf(Vec3(0.25f, 0.25f, 0.25f), Vec3(0.75f, 0.75f, 0.25f), Vec3(0.75f, 0.25f, 0.75f), Vec3(0.25f, 0.75f, 0.75f))

    /** [corner] on the corners and face centres, [inside] in half of the tetrahedral holes. */
    private fun zincBlende(inside: String, corner: String, a: Float) =
        Cell().apply {
            fcc(a).forEach { add(corner, it.x, it.y, it.z) }
            HALF_TETRAHEDRAL.forEach { add(inside, it.x * a, it.y * a, it.z * a) }
            join(inside, corner, a * sqrt(3f) / 4f)
            cube(a)
        }.centred()

    /** [corner] on the corners and face centres, [inside] in all eight tetrahedral holes (CaF₂; turned round in Li₂O). */
    private fun fluorite(corner: String, inside: String, a: Float) =
        Cell().apply {
            fcc(a).forEach { add(corner, it.x, it.y, it.z) }
            for (i in listOf(0.25f, 0.75f)) for (j in listOf(0.25f, 0.75f)) for (k in listOf(0.25f, 0.75f)) add(inside, i * a, j * a, k * a)
            join(corner, inside, a * sqrt(3f) / 4f)
            cube(a)
        }.centred()

    /** ABX₃: [corner] (A) on the corners, [centre] (B) in the middle, [face] (X) on the six face centres. */
    private fun perovskite(corner: String, centre: String, face: String, a: Float) =
        Cell().apply {
            for (i in 0..1) for (j in 0..1) for (k in 0..1) add(corner, i * a, j * a, k * a)
            add(centre, a / 2f, a / 2f, a / 2f)
            listOf(Vec3(0f, 0.5f, 0.5f), Vec3(1f, 0.5f, 0.5f), Vec3(0.5f, 0f, 0.5f), Vec3(0.5f, 1f, 0.5f), Vec3(0.5f, 0.5f, 0f), Vec3(0.5f, 0.5f, 1f)).forEach { add(face, it.x * a, it.y * a, it.z * a) }
            join(centre, face, a / 2f)
            cube(a)
        }.centred()

    /** Cuprite, Cu₂O: O on the corners and in the middle, each Cu half-way from the middle O to a corner O (four of the eight). */
    private fun cuprite(a: Float) =
        Cell().apply {
            for (i in 0..1) for (j in 0..1) for (k in 0..1) add("O", i * a, j * a, k * a)
            add("O", a / 2f, a / 2f, a / 2f)
            HALF_TETRAHEDRAL.forEach { add("Cu", it.x * a, it.y * a, it.z * a) }
            join("Cu", "O", a * sqrt(3f) / 4f)
            cube(a)
        }.centred()

    /** Rutile metal–O distances: the two along the cell's face diagonal and the four others. */
    private fun rutileBonds(a: Float, c: Float, u: Float) = sqrt(2f) * u * a to sqrt(2f * (0.5f - u) * (0.5f - u) * a * a + c * c / 4f)

    /**
     * Rutile, P4₂/mnm, c upright: [metal] on the corners and in the middle; O at ±(u, u, 0) on the bottom and top
     * faces and at ±(½ + u, ½ − u, ½) inside. The six O round a metal are not quite equally far (see [rutileBonds]).
     */
    private fun rutile(metal: String, a: Float, c: Float, u: Float) =
        Cell().apply {
            for (i in 0..1) for (j in 0..1) for (k in 0..1) add(metal, i * a, j * c, k * a)
            add(metal, a / 2f, c / 2f, a / 2f)
            for (y in listOf(0f, c)) {
                add("O", u * a, y, u * a)
                add("O", (1f - u) * a, y, (1f - u) * a)
            }
            add("O", (0.5f + u) * a, c / 2f, (0.5f - u) * a)
            add("O", (0.5f - u) * a, c / 2f, (0.5f + u) * a)
            val (along, others) = rutileBonds(a, c, u)
            join(metal, "O", (along + others) / 2f, tolerance = abs(along - others) / 2f + 0.02f)
            for (i in 0..1) for (k in 0..1) {
                outline += Vec3(i * a, 0f, k * a) to Vec3(i * a, c, k * a)
                for (y in listOf(0f, c)) {
                    outline += Vec3(0f, y, k * a) to Vec3(a, y, k * a)
                    outline += Vec3(i * a, y, 0f) to Vec3(i * a, y, a)
                }
            }
        }.centred()

    /** Wurtzite distances: the bond along c and the three others. */
    private fun wurtziteBonds(a: Float, c: Float, u: Float) = u * c to sqrt(a * a / 3f + (0.5f - u) * (0.5f - u) * c * c)

    /**
     * Wurtzite, P6₃mc, drawn as the hexagonal prism of [hexagonal]: [lower] where the metal atoms of that picture
     * are, and one [upper] atom u·c above each of them (those above the top layer belong to the next cell).
     */
    private fun wurtzite(lower: String, upper: String, a: Float, c: Float, u: Float) =
        Cell().apply {
            val third = (Math.PI / 3).toFloat()
            val hexagon = (0 until 6).map { Vec3(a * cos(it * third), 0f, a * sin(it * third)) }
            val r = a / sqrt(3f)
            val middle = (0 until 3).map { Vec3(r * cos(third / 2f + it * 2f * third), c / 2f, r * sin(third / 2f + it * 2f * third)) }
            for (z in listOf(0f, c)) {
                add(lower, 0f, z, 0f)
                hexagon.forEach { add(lower, it.x, z, it.z) }
            }
            middle.forEach { add(lower, it.x, it.y, it.z) }
            add(upper, 0f, u * c, 0f)
            hexagon.forEach { add(upper, it.x, u * c, it.z) }
            middle.forEach { add(upper, it.x, it.y + u * c, it.z) }
            val (along, others) = wurtziteBonds(a, c, u)
            join(lower, upper, (along + others) / 2f, tolerance = abs(along - others) / 2f + 0.02f)
            for (k in 0 until 6) {
                val p = hexagon[k]
                val q = hexagon[(k + 1) % 6]
                outline += p to Vec3(p.x, c, p.z)
                outline += p to q
                outline += Vec3(p.x, c, p.z) to Vec3(q.x, c, q.z)
            }
        }.centred()

    /** Space group Pa3̄: C on the fcc sites, each molecule along one of the four body diagonals; O at ±0.1185 a along it. */
    private fun dryIce(a: Float) =
        Cell().apply {
            val x = 0.1185f * a
            fcc(a).forEach { p ->
                val f = listOf(p.x, p.y, p.z).map { abs(it - a / 2f) < 1e-3f }
                val axis =
                    when {
                        f[0] && f[2] -> Vec3(-1f, -1f, 1f)
                        f[1] && f[2] -> Vec3(-1f, 1f, -1f)
                        f[0] && f[1] -> Vec3(1f, -1f, -1f)
                        else -> Vec3(1f, 1f, 1f)
                    }
                val c = add("C", p.x, p.y, p.z)
                val o1 = add("O", p.x + axis.x * x, p.y + axis.y * x, p.z + axis.z * x)
                val o2 = add("O", p.x - axis.x * x, p.y - axis.y * x, p.z - axis.z * x)
                bond(c, o1, 2)
                bond(c, o2, 2)
            }
            cube(a)
        }.centred()

    private fun faceCentred(symbol: String, a: Float) =
        Cell().apply {
            fcc(a).forEach { add(symbol, it.x, it.y, it.z) }
            join(symbol, symbol, a / sqrt(2f))
            cube(a)
        }.centred()

    private fun bodyCentred(symbol: String, a: Float) =
        Cell().apply {
            for (i in 0..1) for (j in 0..1) for (k in 0..1) add(symbol, i * a, j * a, k * a)
            add(symbol, a / 2f, a / 2f, a / 2f)
            join(symbol, symbol, a * sqrt(3f) / 2f)
            cube(a)
        }.centred()

    /** Two hexagons with their centres (layer A) and the three atoms between them (layer B). */
    private fun hexagonal(symbol: String, a: Float, c: Float) =
        Cell().apply {
            val third = (Math.PI / 3).toFloat()
            for (z in listOf(0f, c)) {
                add(symbol, 0f, z, 0f)
                for (k in 0 until 6) add(symbol, a * cos(k * third), z, a * sin(k * third))
            }
            val r = a / sqrt(3f)
            for (k in 0 until 3) add(symbol, r * cos(third / 2f + k * 2f * third), c / 2f, r * sin(third / 2f + k * 2f * third))
            // In the layer the neighbours are a apart; between layers √(a²/3 + c²/4), nearly the same.
            join(symbol, symbol, (a + sqrt(a * a / 3f + c * c / 4f)) / 2f, tolerance = 0.06f)
            for (k in 0 until 6) outline += Vec3(a * cos(k * third), 0f, a * sin(k * third)) to Vec3(a * cos(k * third), c, a * sin(k * third))
        }.centred()

    /** A kind of stick of a drawn cell: between the elements [a] and [b] when they are [min] to [max] Å apart. */
    class Stick(val a: String, val b: String, val min: Float, val max: Float)

    /** An atom of a cell in fractional coordinates (parts of the cell edges a, b, c). */
    private class Site(val symbol: String, val x: Float, val y: Float, val z: Float)

    /**
     * One symmetry operation written the way the International Tables do, e.g. "-x+y,-x,z+1/2":
     * the new x, y, z as sums of ±x, ±y, ±z and a fraction.
     */
    private class Operation(text: String) {
        private val rows = IntArray(9)
        private val shift = FloatArray(3)

        init {
            // Database entries write them in several ways: "X, Y, Z", "1/2+x,1/2-y,-z", "x+0.5,y,z".
            text.lowercase().replace(" ", "").split(",").forEachIndexed { row, part ->
                Regex("[+-]?[^+-]+").findAll(part).forEach { term ->
                    val sign = if (term.value.startsWith("-")) -1 else 1
                    when (val body = term.value.trimStart('+', '-').trim()) {
                        "x" -> rows[row * 3] = sign
                        "y" -> rows[row * 3 + 1] = sign
                        "z" -> rows[row * 3 + 2] = sign
                        else -> shift[row] = sign * body.substringBefore("/").toFloat() / body.substringAfter("/", "1").toFloat()
                    }
                }
            }
        }

        fun on(s: Site): Site {
            val v = floatArrayOf(s.x, s.y, s.z)
            val out = FloatArray(3) { row -> rows[row * 3] * v[0] + rows[row * 3 + 1] * v[1] + rows[row * 3 + 2] * v[2] + shift[row] }
            return Site(s.symbol, out[0], out[1], out[2])
        }
    }

    /** x folded into 0 ≤ x < 1 (0.9999 counts as 0, so an atom on a cell face is not kept twice). */
    private fun fold(x: Float): Float {
        val f = x - floor(x)
        return if (f > 1f - 1e-3f) 0f else f
    }

    /**
     * Every atom of one cell: each of [sites] under each of [operations] and each [centring] shift, folded into the
     * cell, without the repeats that an atom on a symmetry element gives.
     */
    private fun orbit(sites: List<Site>, operations: List<String>, centring: List<Vec3> = listOf(Vec3(0f, 0f, 0f))): List<Site> {
        val all = ArrayList<Site>()
        val parsed = operations.map { Operation(it) }
        for (site in sites) for (operation in parsed) for (c in centring) {
            val p = operation.on(site)
            val q = Site(p.symbol, fold(p.x + c.x), fold(p.y + c.y), fold(p.z + c.z))
            if (all.none { it.symbol == q.symbol && abs(it.x - q.x) < 2e-3f && abs(it.y - q.y) < 2e-3f && abs(it.z - q.z) < 2e-3f }) all += q
        }
        return all
    }

    /** Rhombohedral centring of a cell on hexagonal axes (obverse setting). */
    private val RHOMBOHEDRAL = listOf(Vec3(0f, 0f, 0f), Vec3(2f / 3f, 1f / 3f, 1f / 3f), Vec3(1f / 3f, 2f / 3f, 2f / 3f))

    /** The edges (Å) and angles (degrees) of a cell: [alpha] between b and c, [beta] between a and c, [gamma] between a and b. */
    private class Shape(val a: Float, val b: Float, val c: Float, val alpha: Float = 90f, val beta: Float = 90f, val gamma: Float = 90f)

    private fun cubic(a: Float) = Shape(a, a, a)

    private fun hexagonalAxes(a: Float, c: Float) = Shape(a, a, c, gamma = 120f)

    /**
     * The cell [shape] filled with [sites] and joined by [sticks]; c is drawn upwards. An atom on a face, edge or
     * corner of the cell is drawn at every copy of it that touches the cell, as in a textbook picture. Every drawn
     * atom of kind [Stick.a] of a [whole] entry also gets all its [Stick.b] neighbours up to [Stick.max] away, those
     * outside the cell too: a carbonate ion or an SiO₄ tetrahedron is then drawn whole.
     */
    private fun lattice(shape: Shape, sites: List<Site>, sticks: List<Stick>, whole: List<Stick> = emptyList()) =
        Cell().apply {
            val (ca, cb, cg) = listOf(shape.alpha, shape.beta, shape.gamma).map { cos(Math.toRadians(it.toDouble())).toFloat() }
            val sg = sin(Math.toRadians(shape.gamma.toDouble())).toFloat()
            // a along the scene's x, b in the horizontal plane, c upwards (the scene's y) and leaning by α and β: a right-handed set.
            val ax = Vec3(shape.a, 0f, 0f)
            val bx = Vec3(shape.b * cg, 0f, -shape.b * sg)
            val cy = (ca - cb * cg) / sg
            val cx = Vec3(shape.c * cb, shape.c * sqrt(1f - cb * cb - cy * cy), -shape.c * cy)
            fun place(x: Float, y: Float, z: Float) = ax * x + bx * y + cx * z
            for (site in sites) {
                val copies = listOf(site.x, site.y, site.z).map { if (it < 1e-3f) listOf(it, it + 1f) else listOf(it) }
                for (x in copies[0]) for (y in copies[1]) for (z in copies[2]) place(x, y, z).let { add(site.symbol, it.x, it.y, it.z) }
            }
            for (w in whole) {
                val centres = atoms.filter { it.symbol == w.a }.map { it.position }
                for (p in centres) for (site in sites) {
                    if (site.symbol != w.b) continue
                    for (i in -1..1) for (j in -1..1) for (k in -1..1) {
                        val q = place(site.x + i, site.y + j, site.z + k)
                        if (p.distanceTo(q) <= w.max && atoms.none { it.symbol == site.symbol && it.position.distanceTo(q) < 0.01f }) add(site.symbol, q.x, q.y, q.z)
                    }
                }
            }
            sticks.forEach { join(it) }
            for (axis in 0..2) for (u in 0..1) for (w in 0..1) {
                fun point(t: Float) = when (axis) { 0 -> place(t, u.toFloat(), w.toFloat()); 1 -> place(u.toFloat(), t, w.toFloat()); else -> place(u.toFloat(), w.toFloat(), t) }
                outline += point(0f) to point(1f)
            }
        }.centred()

    /** [content]: the atoms of one cell by element, before the copies on its faces are drawn. */
    private class Entry(val molecule: Molecule, val nearest: Float, val sticks: List<Stick> = emptyList(), val content: Map<String, Int> = emptyMap())

    private fun cell(reference: String) = L10n("晶胞参数：$reference", "Cell: $reference")

    private val S_HALIDES = cell("Sirdeshmukh, Sirdeshmukh & Subhadra, Alkali Halides: A Handbook of Physical Properties (Springer, 2001)")
    private val S_ZINTL = cell("Zintl, Harder & Dauth, Z. Elektrochem. 40, 588 (1934)")
    private val S_HULL = cell("Hull & Keen, Phys. Rev. B 59, 750 (1999)")
    private val S_IOFFE = cell("Ioffe Institute, New Semiconductor Materials database (ioffe.ru/SVA/NSM)")
    private val S_VONNEGUT = L10n("冰核：Vonnegut, J. Appl. Phys. 18, 593 (1947)", "Ice nucleation: Vonnegut, J. Appl. Phys. 18, 593 (1947)")

    private val STICKS_IONS = L10n("连线只表示相邻的离子，不是共价键。", "The sticks only mark neighbouring ions; they are not covalent bonds.")
    private val STICKS_NEAR = L10n("连线只表示最近的邻居。", "The sticks only mark nearest neighbours.")

    private fun two(x: Float) = String.format(Locale.US, "%.2f", x)

    /** The element symbol of an ion label: Mg²⁺ → Mg. */
    private fun symbol(label: String) = label.takeWhile { it in 'A'..'Z' || it in 'a'..'z' }

    private fun note(text: L10n, sticks: L10n?) = if (sticks == null) text else L10n(text.zh + sticks.zh, text.en + " " + sticks.en)

    /** NaCl type: [c] and [a] are the names used in the text (Mg²⁺, O²⁻; plain symbols when the solid is not ionic). */
    private fun rockSaltEntry(id: String, name: L10n, formula: String, c: String, a: String, edge: Float, text: L10n, sticks: L10n? = STICKS_IONS, source: L10n = src(S_WELLS, S_CELL)) =
        entry(
            id, L10n("${name.zh}晶胞", "${name.en} unit cell"), formula, rockSalt(symbol(c), symbol(a), edge), edge / 2f,
            L10n(
                "立方晶胞，边长 ${two(edge)} Å，和氯化钠是同一种结构（岩盐型）。每个 $c 周围最近的是 6 个 $a，每个 $a 周围也是 6 个 $c：配位数都是 6。一个晶胞平均含 4 个 $c 和 4 个 $a。",
                "A cubic cell of edge ${two(edge)} Å with the structure of sodium chloride (the rock-salt type). Each $c has six $a nearest to it and each $a has six $c: both coordination numbers are 6. One cell holds on average 4 $c and 4 $a.",
            ),
            note(text, sticks), source,
        )

    /** CaF₂ type turned round (M₂X): the anion [a] on the corners and face centres, the cation [c] in the eight holes. */
    private fun antifluoriteEntry(id: String, name: L10n, formula: String, c: String, a: String, edge: Float, text: L10n, source: L10n = src(S_WELLS, S_CELL)) =
        entry(
            id, L10n("${name.zh}晶胞", "${name.en} unit cell"), formula, fluorite(symbol(a), symbol(c), edge), edge * sqrt(3f) / 4f,
            L10n(
                "立方晶胞，边长 ${two(edge)} Å。结构和萤石 CaF₂ 一样，只是阴、阳离子的位置对调（反萤石型）：$a 在顶点和面心，$c 填满 8 个四面体空隙。每个 $c 周围 4 个 $a，每个 $a 周围 8 个 $c。一个晶胞平均含 8 个 $c 和 4 个 $a。",
                "A cubic cell of edge ${two(edge)} Å. The structure is that of fluorite, CaF₂, with the places of cations and anions exchanged (antifluorite): $a sits at the corners and face centres and $c fills all eight tetrahedral holes. Each $c has four $a around it and each $a has eight $c. One cell holds on average 8 $c and 4 $a.",
            ),
            note(text, STICKS_IONS), source,
        )

    /** ZnS (zinc blende) type: [a] on the corners and face centres, [c] in half of the tetrahedral holes. */
    private fun zincBlendeEntry(id: String, name: L10n, formula: String, c: String, a: String, edge: Float, text: L10n, source: L10n = src(S_WELLS, S_CELL)) =
        entry(
            id, L10n("${name.zh}晶胞", "${name.en} unit cell"), formula, zincBlende(c, a, edge), edge * sqrt(3f) / 4f,
            L10n(
                "立方晶胞，边长 ${two(edge)} Å，和闪锌矿 ZnS 同一种结构。$a 在顶点和面心，$c 占一半的四面体空隙；每个 $c 连 4 个 $a，每个 $a 也连 4 个 $c（配位数 4）。一个晶胞平均含 4 个 $c 和 4 个 $a。",
                "A cubic cell of edge ${two(edge)} Å with the structure of zinc blende, ZnS. $a sits at the corners and face centres and $c fills half of the tetrahedral holes; each $c is joined to four $a and each $a to four $c (coordination number 4). One cell holds on average 4 $c and 4 $a.",
            ),
            text, source,
        )

    /** Wurtzite type; the internal parameter u is the ideal ⅜ unless a measured one is given. */
    private fun wurtziteEntry(id: String, name: L10n, formula: String, c: String, a: String, edgeA: Float, edgeC: Float, u: Float, text: L10n, source: L10n = src(S_WELLS, S_CELL)) =
        entry(
            id, L10n("${name.zh}的晶体（纤锌矿型）", "${name.en} crystal (wurtzite type)"), formula, wurtzite(c, a, edgeA, edgeC, u), wurtziteBonds(edgeA, edgeC, u).let { (it.first + it.second) / 2f },
            L10n(
                "六方晶体（纤锌矿型）：a = ${two(edgeA)} Å，c = ${two(edgeC)} Å。每个 $c 连 4 个 $a，每个 $a 也连 4 个 $c，都是四面体。它和闪锌矿型的差别只在原子层的叠法：这里是 ABAB…，闪锌矿型是 ABCABC…。图上画的是六棱柱形的一块，相当于 3 个晶胞。",
                "A hexagonal crystal (the wurtzite type): a = ${two(edgeA)} Å, c = ${two(edgeC)} Å. Each $c is joined to four $a and each $a to four $c, both tetrahedrally. It differs from the zinc-blende type only in how the layers of atoms are stacked: ABAB… here, ABCABC… there. The picture shows a hexagonal prism, the size of three unit cells.",
            ),
            text, source,
        )

    /** Rutile type, MO₂. */
    private fun rutileEntry(id: String, name: L10n, formula: String, m: String, edgeA: Float, edgeC: Float, u: Float, text: L10n, source: L10n = src(S_WELLS, S_CELL)) =
        entry(
            id, L10n("${name.zh}晶胞（金红石型）", "${name.en} unit cell (rutile type)"), formula, rutile(m, edgeA, edgeC, u), rutileBonds(edgeA, edgeC, u).let { (it.first + it.second) / 2f },
            L10n(
                "四方晶胞（金红石型）：a = ${two(edgeA)} Å，c = ${two(edgeC)} Å。$m 在 8 个顶点和体心；每个 $m 周围 6 个 O（八面体），每个 O 连 3 个 $m。一个晶胞平均含 2 个 $m 和 4 个 O。",
                "A tetragonal cell (the rutile type): a = ${two(edgeA)} Å, c = ${two(edgeC)} Å. $m sits at the eight corners and the centre; each $m has six O around it (an octahedron) and each O is joined to three $m. One cell holds on average 2 $m and 4 O.",
            ),
            text, source,
        )

    private fun entry(id: String, name: L10n, formula: String, cell: Cell, nearest: Float, geometry: L10n, property: L10n, source: L10n) =
        Entry(
            Molecule(
                id = id, name = name, formula = formula, condensed = formula, structural = null, skeleton = Skeleton.CRYSTAL,
                atoms = cell.atoms.toList(), bonds = cell.bonds.toList(), geometry = geometry, group = null, property = property, source = source, outline = cell.outline.toList(),
            ),
            nearest,
        )

    /**
     * Unit cells of the common solids of 碰一碰 (v1.72.0), drawn from their structure type and measured cell.
     * Structure types: Wells; cells: the reference in each entry. AGENTS.md (v1.72.0) says where each number was read.
     */
    private val MORE: List<Entry> =
        listOf(
            rockSaltEntry(
                "lih", L10n("氢化锂", "Lithium hydride"), "LiH", "Li⁺", "H⁻", 4.083f,
                L10n("氢在这里是带负电的 H⁻，占着氯化钠里 Cl⁻ 的位置。", "Hydrogen is here the negative ion H⁻, in the places that Cl⁻ takes in sodium chloride."),
                source = src(S_WELLS, cell("Smith & Miser, Compilation of the Properties of Lithium Hydride, NASA TM X-483 (1963)")),
            ),
            rockSaltEntry(
                "mgo", L10n("氧化镁", "Magnesium oxide"), "MgO", "Mg²⁺", "O²⁻", 4.211f,
                L10n("Mg²⁺ 和 O²⁻ 各带 2 个电荷，离子又小，彼此吸引得比 NaCl 里强得多，所以氧化镁的熔点比氯化钠（801 ℃）高两千多度。", "Mg²⁺ and O²⁻ each carry two charges and are small, so they attract far more strongly than the ions of NaCl: magnesium oxide melts more than two thousand degrees above sodium chloride (801 °C)."),
                source = src(S_WELLS, cell("Phys. Chem. Minerals 24, 547 (1997)")),
            ),
            rockSaltEntry(
                "cao", L10n("氧化钙", "Calcium oxide"), "CaO", "Ca²⁺", "O²⁻", 4.815f,
                L10n("和氧化镁同一种结构；Ca²⁺ 比 Mg²⁺ 大，晶胞也大一些。", "The same structure as magnesium oxide; Ca²⁺ is larger than Mg²⁺ and so is the cell."),
                source = src(S_WELLS, cell("Phys. Chem. Minerals 27, 103 (1999)")),
            ),
            rockSaltEntry(
                "feo", L10n("氧化亚铁", "Iron(II) oxide"), "FeO", "Fe²⁺", "O²⁻", 4.31f,
                L10n("实际的氧化亚铁总是缺一点铁（写作 Fe₁₋ₓO）：空出一些 Fe²⁺ 的位置，另一些 Fe²⁺ 变成 Fe³⁺ 来补足电荷。这是典型的非整比化合物，晶胞边长也随缺铁的多少略有变化。", "Real iron(II) oxide is always short of iron (written Fe₁₋ₓO): some Fe²⁺ places are empty and some other Fe²⁺ are Fe³⁺ to balance the charge. It is a classic non-stoichiometric compound, and the cell edge shifts a little with how much iron is missing."),
                source = src(S_WELLS, cell("Jette & Foote, J. Chem. Phys. 1, 29 (1933)")),
            ),
            rockSaltEntry(
                "lif", L10n("氟化锂", "Lithium fluoride"), "LiF", "Li⁺", "F⁻", 4.028f,
                L10n("Li⁺ 和 F⁻ 都很小，这是碱金属卤化物里最小的晶胞，离子间的吸引也最强。", "Li⁺ and F⁻ are both very small: this is the smallest cell among the alkali halides, with the strongest pull between the ions."),
                source = src(S_WELLS, cell("Ott, Z. Kristallogr. 63, 222 (1926)")),
            ),
            rockSaltEntry(
                "naf", L10n("氟化钠", "Sodium fluoride"), "NaF", "Na⁺", "F⁻", 4.634f,
                L10n("F⁻ 比 Cl⁻ 小，所以晶胞比氯化钠（5.64 Å）小。", "F⁻ is smaller than Cl⁻, so the cell is smaller than that of sodium chloride (5.64 Å)."),
                source = src(S_WELLS, cell("Acta Cryst. 14, 794 (1961)")),
            ),
            rockSaltEntry(
                "nabr", L10n("溴化钠", "Sodium bromide"), "NaBr", "Na⁺", "Br⁻", 5.97f,
                L10n("阴离子越大，晶胞越大：NaF < NaCl < NaBr < NaI。", "The larger the anion, the larger the cell: NaF < NaCl < NaBr < NaI."),
                source = src(S_WELLS, S_HALIDES),
            ),
            rockSaltEntry(
                "nai", L10n("碘化钠", "Sodium iodide"), "NaI", "Na⁺", "I⁻", 6.47f,
                L10n("钠的四种卤化物里晶胞最大的一个；I⁻ 比 Na⁺ 大得多。", "The largest cell of the four sodium halides; I⁻ is far larger than Na⁺."),
                source = src(S_WELLS, S_HALIDES),
            ),
            rockSaltEntry(
                "kcl", L10n("氯化钾", "Potassium chloride"), "KCl", "K⁺", "Cl⁻", 6.292f,
                L10n("K⁺ 和 Cl⁻ 的电子数都是 18（和氩原子一样），散射 X 射线的能力几乎相同：最早用 X 射线测晶体结构时，这两种离子几乎分不出来。", "K⁺ and Cl⁻ both have 18 electrons (like an argon atom) and scatter X-rays almost equally: in the first X-ray studies of crystals the two ions could hardly be told apart."),
                source = src(S_WELLS, S_HALIDES),
            ),
            rockSaltEntry(
                "kbr", L10n("溴化钾", "Potassium bromide"), "KBr", "K⁺", "Br⁻", 6.597f,
                L10n("和氯化钾同一种结构，Br⁻ 比 Cl⁻ 大，晶胞也大一些。", "The same structure as potassium chloride; Br⁻ is larger than Cl⁻ and so is the cell."),
                source = src(S_WELLS, S_HALIDES),
            ),
            rockSaltEntry(
                "ki", L10n("碘化钾", "Potassium iodide"), "KI", "K⁺", "I⁻", 7.07f,
                L10n("钾的氯化物、溴化物、碘化物里晶胞最大的一个。", "The largest cell among potassium chloride, bromide and iodide."),
                source = src(S_WELLS, S_HALIDES),
            ),
            rockSaltEntry(
                "agcl", L10n("氯化银", "Silver chloride"), "AgCl", "Ag⁺", "Cl⁻", 5.549f,
                L10n("结构和氯化钠一样，性质却差得远：Ag⁺ 和 Cl⁻ 之间有相当多的共价成分，所以氯化银难溶于水。", "The structure of sodium chloride but very different behaviour: the bonding between Ag⁺ and Cl⁻ has a good deal of covalent character, and silver chloride hardly dissolves in water."),
                source = src(S_WELLS, S_HULL),
            ),
            rockSaltEntry(
                "agbr", L10n("溴化银", "Silver bromide"), "AgBr", "Ag⁺", "Br⁻", 5.774f,
                L10n("晶体里总有少数 Ag⁺ 离开自己的位置，挤到空隙里（弗仑克尔缺陷）。这些能移动的 Ag⁺ 遇到光打出来的电子就变成银原子：胶卷感光靠的就是这一步。", "A few Ag⁺ always leave their places and sit in the gaps between ions (Frenkel defects). These mobile Ag⁺ meet the electrons set free by light and become silver atoms: the step by which film records an image."),
                source = src(S_WELLS, S_HULL),
            ),
            rockSaltEntry(
                "pbs", L10n("硫化铅（方铅矿）", "Lead(II) sulfide (galena)"), "PbS", "Pb", "S", 5.936f,
                L10n("方铅矿常长成立方体，敲碎了还是一块块小立方体：晶体沿着晶胞的面裂开。", "Galena often grows as cubes and breaks into smaller cubes: the crystal cleaves along the faces of the cell."),
                sticks = STICKS_NEAR,
            ),
            rockSaltEntry(
                "tin", L10n("氮化钛", "Titanium nitride"), "TiN", "Ti", "N", 4.241f,
                L10n("这种结构的化合物不一定是典型的离子晶体：氮化钛有金属光泽，还能导电。", "A compound with this structure need not be a typical ionic crystal: titanium nitride has a metallic lustre and conducts electricity."),
                sticks = STICKS_NEAR,
                source = src(S_WELLS, cell("Lengauer, J. Alloys Compd. 186, 293 (1992)")),
            ),
            antifluoriteEntry(
                "li2o", L10n("氧化锂", "Lithium oxide"), "Li2O", "Li⁺", "O²⁻", 4.619f,
                L10n("Li₂O、Na₂O、K₂O 都是这种结构。", "Li₂O, Na₂O and K₂O all have this structure."),
                source = src(S_WELLS, S_ZINTL),
            ),
            antifluoriteEntry(
                "na2o", L10n("氧化钠", "Sodium oxide"), "Na2O", "Na⁺", "O²⁻", 5.550f,
                L10n("阳离子是阴离子的两倍，所以配位数也是 4:8，正好和离子个数比 2:1 倒过来。", "There are twice as many cations as anions, so the coordination numbers are 4:8, the ion ratio 2:1 turned round."),
                source = src(S_WELLS, S_ZINTL),
            ),
            antifluoriteEntry(
                "k2o", L10n("氧化钾", "Potassium oxide"), "K2O", "K⁺", "O²⁻", 6.436f,
                L10n("和氧化钠同一种结构；K⁺ 比 Na⁺ 大，晶胞也大。", "The same structure as sodium oxide; K⁺ is larger than Na⁺ and so is the cell."),
                source = src(S_WELLS, S_ZINTL),
            ),
            antifluoriteEntry(
                "na2s", L10n("硫化钠", "Sodium sulfide"), "Na2S", "Na⁺", "S²⁻", 6.526f,
                L10n("和氧化钠同一种结构；S²⁻ 比 O²⁻ 大，晶胞也大。", "The same structure as sodium oxide; S²⁻ is larger than O²⁻ and so is the cell."),
                source = src(S_WELLS, S_ZINTL),
            ),
            entry(
                "uo2", L10n("二氧化铀晶胞", "Uranium dioxide unit cell"), "UO2", fluorite("U", "O", 5.471f), 5.471f * sqrt(3f) / 4f,
                L10n("立方晶胞，边长 5.47 Å，和萤石 CaF₂ 同一种结构。U⁴⁺ 在顶点和面心，O²⁻ 填满 8 个四面体空隙：每个 U⁴⁺ 周围 8 个 O²⁻，每个 O²⁻ 周围 4 个 U⁴⁺。一个晶胞平均含 4 个 U⁴⁺ 和 8 个 O²⁻。", "A cubic cell of edge 5.47 Å with the structure of fluorite, CaF₂. U⁴⁺ sits at the corners and face centres and O²⁻ fills all eight tetrahedral holes: each U⁴⁺ has eight O²⁻ around it and each O²⁻ has four U⁴⁺. One cell holds on average 4 U⁴⁺ and 8 O²⁻."),
                L10n("晶胞正中间是空的，多吸收的氧原子就挤在这些空位附近，所以二氧化铀很容易变成含氧更多的 UO₂₊ₓ。连线只表示相邻的离子，不是共价键。", "The very centre of the cell is empty and extra oxygen atoms crowd in near these empty places, so uranium dioxide easily takes up more oxygen to become UO₂₊ₓ. The sticks only mark neighbouring ions; they are not covalent bonds."),
                src(S_WELLS, cell("Leinders et al., J. Nucl. Mater. 459, 135 (2015)")),
            ),
            zincBlendeEntry(
                "cucl", L10n("氯化亚铜", "Copper(I) chloride"), "CuCl", "Cu", "Cl", 5.406f,
                L10n("每个 Cu 周围只有 4 个 Cl，不是氯化钠里的 6 个：Cu–Cl 键有明显的共价成分。", "Each Cu has only four Cl around it, not the six of sodium chloride: the Cu–Cl bond has marked covalent character."),
            ),
            zincBlendeEntry(
                "gaas", L10n("砷化镓", "Gallium arsenide"), "GaAs", "Ga", "As", 5.653f,
                L10n("把硅晶体里的原子一半换成 Ga、一半换成 As 就是它：Ga 有 3 个价电子，As 有 5 个，平均每个原子 4 个，和硅一样。", "Replace half the atoms of a silicon crystal by Ga and half by As and this is the result: Ga has three valence electrons and As five, four per atom on average, the same as silicon."),
                source = src(S_WELLS, S_IOFFE),
            ),
            zincBlendeEntry(
                "inp", L10n("磷化铟", "Indium phosphide"), "InP", "In", "P", 5.869f,
                L10n("和砷化镓同一种结构：也是一个第 13 族元素配一个第 15 族元素。", "The same structure as gallium arsenide: again one group 13 element with one group 15 element."),
                source = src(S_WELLS, S_IOFFE),
            ),
            zincBlendeEntry(
                "sic", L10n("碳化硅（立方）", "Silicon carbide (cubic)"), "SiC", "Si", "C", 4.360f,
                L10n("这是立方碳化硅（β-SiC）。碳化硅还有很多种原子层叠法不同的晶型，做功率器件用的多是六方的 4H-SiC。", "This is cubic silicon carbide (β-SiC). Silicon carbide has many other forms that differ in how the layers of atoms are stacked; power devices mostly use hexagonal 4H-SiC."),
                source = src(S_WELLS, S_IOFFE),
            ),
            zincBlendeEntry(
                "bn", L10n("立方氮化硼", "Cubic boron nitride"), "BN", "B", "N", 3.615f,
                L10n("这是立方氮化硼，结构和金刚石一样，只是原子换成一个 B、一个 N 交替。常见的六方氮化硼是像石墨那样的层状结构，这里没有画。", "This is cubic boron nitride: the diamond structure with B and N atoms in turn. The common hexagonal boron nitride is layered like graphite and is not drawn here."),
                source = src(S_WELLS, S_IOFFE),
            ),
            entry(
                "cu2o", L10n("氧化亚铜晶胞", "Copper(I) oxide unit cell"), "Cu2O", cuprite(4.269f), 4.269f * sqrt(3f) / 4f,
                L10n("立方晶胞，边长 4.27 Å（赤铜矿型）。O 在顶点和体心，每个 O 连 4 个 Cu（四面体）；每个 Cu 夹在两个 O 正中间，三个原子成一条直线（配位数 2）。一个晶胞平均含 4 个 Cu 和 2 个 O。", "A cubic cell of edge 4.27 Å (the cuprite type). O sits at the corners and the centre, each joined to four Cu (a tetrahedron); each Cu lies midway between two O, the three atoms in a straight line (coordination number 2). One cell holds on average 4 Cu and 2 O."),
                L10n("Cu⁺ 常常只连两个原子、排成直线。氧化银 Ag₂O 也是这种结构。", "Cu⁺ often binds just two atoms in a straight line. Silver oxide, Ag₂O, has this structure too."),
                src(S_WELLS, cell("Kirfel & Eichhorn, Acta Cryst. A46, 271 (1990)")),
            ),
            rutileEntry(
                "tio2", L10n("二氧化钛", "Titanium dioxide"), "TiO2", "Ti", 4.593f, 2.959f, 0.305f,
                L10n("这是金红石。二氧化钛还有锐钛矿和板钛矿两种晶型，光催化常用的是锐钛矿。", "This is rutile. Titanium dioxide has two other forms, anatase and brookite; photocatalysis mostly uses anatase."),
                source = src(S_WELLS, cell("Swope, Smyth & Larson, Am. Mineral. 80, 448 (1995)")),
            ),
            rutileEntry(
                "sno2", L10n("二氧化锡", "Tin dioxide"), "SnO2", "Sn", 4.737f, 3.186f, 0.306f,
                L10n("锡石就是这种结构。", "This is the structure of cassiterite."),
                source = src(S_WELLS, cell("Bolzan et al., Acta Cryst. B53, 373 (1997)")),
            ),
            rutileEntry(
                "mno2", L10n("二氧化锰", "Manganese dioxide"), "MnO2", "Mn", 4.404f, 2.877f, 0.305f,
                L10n("这是 β-MnO₂（软锰矿）。干电池里用的多是结构更松散的 γ-MnO₂。", "This is β-MnO₂ (pyrolusite). Dry cells mostly use γ-MnO₂, which has a more open structure."),
                source = src(S_WELLS, cell("Bolzan et al., Aust. J. Chem. 46, 939 (1993)")),
            ),
            rutileEntry(
                "pbo2", L10n("二氧化铅", "Lead dioxide"), "PbO2", "Pb", 4.958f, 3.388f, 0.307f,
                L10n("这是 β-PbO₂（块黑铅矿）。", "This is β-PbO₂ (plattnerite)."),
                source = src(S_WELLS, cell("D'Antonio & Santoro, Acta Cryst. B36, 2394 (1980)")),
            ),
            wurtziteEntry(
                "zno", L10n("氧化锌", "Zinc oxide"), "ZnO", "Zn", "O", 3.250f, 5.207f, 0.382f,
                L10n("这种结构沿 c 轴上下两头不一样（没有对称中心），晶体受压时两端出现相反的电荷：氧化锌是压电材料。", "Along the c axis the two ends of this structure differ (there is no centre of symmetry), so squeezing the crystal puts opposite charges on its ends: zinc oxide is piezoelectric."),
                source = src(S_WELLS, cell("Kisi & Elcombe, Acta Cryst. C45, 1867 (1989)")),
            ),
            wurtziteEntry(
                "aln", L10n("氮化铝", "Aluminium nitride"), "AlN", "Al", "N", 3.112f, 4.979f, 0.382f,
                L10n("和氧化锌同一种结构，同样有压电效应：手机里不少射频滤波器用的是氮化铝薄膜。", "The same structure as zinc oxide and likewise piezoelectric: many of the radio-frequency filters in phones use thin films of aluminium nitride."),
                source = src(S_WELLS, cell("Vurgaftman & Meyer, J. Appl. Phys. 94, 3675 (2003)")),
            ),
            wurtziteEntry(
                "gan", L10n("氮化镓", "Gallium nitride"), "GaN", "Ga", "N", 3.189f, 5.186f, 0.377f,
                L10n("蓝光 LED 里的氮化镓就是这种六方结构，通常一层层长在蓝宝石（Al₂O₃）衬底上。", "The gallium nitride of blue LEDs has this hexagonal structure, usually grown layer by layer on a sapphire (Al₂O₃) wafer."),
                source = src(S_WELLS, cell("Bougrov et al., in Properties of Advanced Semiconductor Materials (Wiley, 2001)")),
            ),
            wurtziteEntry(
                "cds", L10n("硫化镉", "Cadmium sulfide"), "CdS", "Cd", "S", 4.136f, 6.713f, 0.375f,
                L10n("天然的硫镉矿是这种六方结构；硫化镉也有立方的闪锌矿型。", "The mineral greenockite has this hexagonal structure; cadmium sulfide also exists in the cubic zinc-blende form."),
                source = src(S_WELLS, cell("Anthony et al., Handbook of Mineralogy: greenockite")),
            ),
            wurtziteEntry(
                "cdse", L10n("硒化镉", "Cadmium selenide"), "CdSe", "Cd", "Se", 4.299f, 7.010f, 0.377f,
                L10n("量子点里的硒化镉可以是这种六方结构，也可以是立方的闪锌矿型，取决于怎么合成。", "The cadmium selenide of quantum dots can have this hexagonal structure or the cubic zinc-blende one, depending on how it is made."),
                source = src(S_WELLS, cell("Freeman, Mair & Barnea, Acta Cryst. A33, 355 (1977)")),
            ),
            wurtziteEntry(
                "agi", L10n("碘化银（β 型）", "Silver iodide (β form)"), "AgI", "Ag", "I", 4.591f, 7.508f, 0.375f,
                L10n("这是常温下稳定的六方 β-AgI。普通的冰里氧原子也是这样排的，间距也很接近，水汽容易照着它的表面结成冰：人工降雨用碘化银做晶核就是这个道理。", "This is hexagonal β-AgI, the form stable at room temperature. The oxygen atoms of ordinary ice are arranged in the same way at nearly the same spacing, so water vapour readily freezes on its surface: the reason silver iodide is used to seed clouds."),
                source = src(S_WELLS, cell("Yoshiasa et al., Acta Cryst. B43, 434 (1987)"), S_VONNEGUT),
            ),
            entry(
                "batio3", L10n("钛酸钡晶胞（立方相）", "Barium titanate unit cell (cubic phase)"), "BaTiO3", perovskite("Ba", "Ti", "O", 4.01f), 2.005f,
                L10n("立方的钙钛矿型晶胞（约 120 ℃ 以上的高温相），边长约 4.01 Å。Ti⁴⁺ 在中心，6 个面心是 O²⁻，围成一个八面体；8 个顶点是 Ba²⁺。", "A cubic perovskite cell (the phase above about 120 °C) of edge about 4.01 Å. Ti⁴⁺ is at the centre, O²⁻ at the six face centres forming an octahedron round it, and Ba²⁺ at the eight corners."),
                L10n("冷到约 120 ℃ 以下，Ti⁴⁺ 会稍稍偏离八面体的中心，晶胞沿这个方向略微拉长（四方相），一头偏正一头偏负：钛酸钡的铁电性和压电性就是这样来的。", "Below about 120 °C the Ti⁴⁺ moves a little off the centre of its octahedron and the cell stretches slightly along that direction (the tetragonal phase), one end somewhat positive and the other negative: the origin of barium titanate's ferroelectric and piezoelectric behaviour."),
                src(S_WELLS, cell("Buttner & Maslen, Acta Cryst. B48, 764 (1992)")),
            ),
        )

    private val FACE_CENTRED = listOf(Vec3(0f, 0f, 0f), Vec3(0f, 0.5f, 0.5f), Vec3(0.5f, 0f, 0.5f), Vec3(0.5f, 0.5f, 0f))
    private val BODY_CENTRED = listOf(Vec3(0f, 0f, 0f), Vec3(0.5f, 0.5f, 0.5f))
    private val BASE_CENTRED = listOf(Vec3(0f, 0f, 0f), Vec3(0.5f, 0.5f, 0f))

    // Symmetry operations of the space groups below (International Tables for Crystallography, vol. A). The unit
    // tests check what they give: the number of atoms in a cell and the neighbours of each.
    private val IDENTITY = listOf("x,y,z")
    private val INVERSION = listOf("x,y,z", "-x,-y,-z")
    private val R3 = listOf("x,y,z", "-y,x-y,z", "-x+y,-x,z", "-x,-y,-z", "y,-x+y,-z", "x-y,x,-z")
    private val R3C = R3 + listOf("y,x,-z+1/2", "x-y,-y,-z+1/2", "-x,-x+y,-z+1/2", "-y,-x,z+1/2", "-x+y,y,z+1/2", "x,x-y,z+1/2")
    private val PA3_HALF =
        listOf(
            "x,y,z", "-x+1/2,-y,z+1/2", "-x,y+1/2,-z+1/2", "x+1/2,-y+1/2,-z", "z,x,y", "z+1/2,-x+1/2,-y",
            "-z+1/2,-x,y+1/2", "-z,x+1/2,-y+1/2", "y,z,x", "-y,z+1/2,-x+1/2", "y+1/2,-z+1/2,-x", "-y+1/2,-z,x+1/2",
        )
    private val PA3 = PA3_HALF + PA3_HALF.map { inverse(it) }

    /** P3₂21 with the origin of Kihara (1990): the two-fold axis along a passes through z = 0. */
    private val P3221 = listOf("x,y,z", "-y,x-y,z+2/3", "-x+y,-x,z+1/3", "x-y,-y,-z", "-x,-x+y,-z+1/3", "y,x,-z+2/3")
    private val I42D = listOf("x,y,z", "-x,-y,z", "y,-x,-z", "-y,x,-z", "-x+1/2,y,-z+3/4", "x+1/2,-y,-z+3/4", "-y+1/2,-x,z+3/4", "y+1/2,x,z+3/4")
    private val C2C = listOf("x,y,z", "-x,y,-z+1/2", "-x,-y,-z", "x,-y,z+1/2")

    /** [operation] followed by the inversion at the origin: every sign turned round. */
    private fun inverse(operation: String) =
        operation.split(",").joinToString(",") { part ->
            Regex("[+-]?[^+-]+").findAll(part.trim()).joinToString("") { if (it.value.startsWith("-")) "+" + it.value.drop(1) else "-" + it.value.trimStart('+') }.trimStart('+')
        }

    private fun cod(authors: String, year: Int, id: Int) =
        L10n("晶胞和原子坐标：$authors（$year），Crystallography Open Database $id", "Cell and atom positions: $authors ($year), Crystallography Open Database $id")

    private val PART = L10n("图里只画一个晶胞里的原子，晶胞边上的原子邻居不全；连线只表示最近的邻居。", "Only the atoms of one cell are drawn, so those on its edge lack some of their neighbours; a stick only marks nearest neighbours.")

    private fun whole(zh: String, en: String) =
        L10n("图里画的是一个晶胞里的原子，再加上把${zh}补全所需的原子；其余原子的邻居不全。", "The picture shows the atoms of one cell and the few more that are needed to make $en whole; the other atoms lack some of their neighbours.")

    private fun latticeEntry(
        id: String, name: L10n, formula: String, shape: Shape, sites: List<Site>, sticks: List<Stick>, geometry: (Cell) -> L10n, property: L10n, source: L10n,
        whole: List<Stick> = emptyList(),
    ): Entry {
        val cell = lattice(shape, sites, sticks, whole)
        return Entry(
            Molecule(
                id = id, name = name, formula = formula, condensed = formula, structural = null, skeleton = Skeleton.CRYSTAL,
                atoms = cell.atoms.toList(), bonds = cell.bonds.toList(), geometry = geometry(cell), group = null, property = property, source = source, outline = cell.outline.toList(),
            ),
            nearest = cell.bonds.minOf { cell.atoms[it.a].position.distanceTo(cell.atoms[it.b].position) }, sticks = sticks, content = sites.groupingBy { it.symbol }.eachCount(),
        )
    }

    /** Corundum type, R3̄c on hexagonal axes: the metal [m] at (0, 0, z), O at (x, 0, ¼). */
    private fun corundumEntry(id: String, name: L10n, formula: String, m: String, ion: String, a: Float, c: Float, z: Float, x: Float, text: L10n, source: L10n) =
        latticeEntry(
            id, L10n("${name.zh}晶胞（刚玉型）", "${name.en} unit cell (corundum type)"), formula, hexagonalAxes(a, c),
            orbit(listOf(Site(m, 0f, 0f, z), Site("O", x, 0f, 0.25f)), R3C, RHOMBOHEDRAL), listOf(Stick(m, "O", 1.8f, 2.2f)),
            { cell ->
                val (near, far) = cell.lengths(m, "O")
                L10n(
                    "六方晶胞（三方晶系，刚玉型）：a = ${two(a)} Å，c = ${two(c)} Å。O²⁻ 一层层叠起来，近似六方最密堆积，$ion 填在三分之二的八面体空隙里。每个 $ion 周围 6 个 O²⁻（3 个 $near Å，3 个 $far Å），每个 O²⁻ 连 4 个 $ion。一个晶胞含 12 个 $ion 和 18 个 O²⁻。",
                    "A hexagonal cell (trigonal system, the corundum type): a = ${two(a)} Å, c = ${two(c)} Å. The O²⁻ ions are stacked in layers, nearly in hexagonal close packing, and $ion fills two thirds of the octahedral holes. Each $ion has six O²⁻ around it (three at $near Å, three at $far Å) and each O²⁻ is joined to four $ion. One cell holds 12 $ion and 18 O²⁻.",
                )
            },
            note(text, PART), source,
        )

    /** Calcite type, R3̄c on hexagonal axes: the metal [m] at the origin, [centre] at (0, 0, ¼), O at (x, 0, ¼). */
    private fun calciteEntry(id: String, name: L10n, formula: String, m: String, ion: String, centre: String, group: String, groupEn: String, a: Float, c: Float, x: Float, text: L10n, source: L10n) =
        latticeEntry(
            id, L10n("${name.zh}晶胞（方解石型）", "${name.en} unit cell (calcite type)"), formula, hexagonalAxes(a, c),
            orbit(listOf(Site(m, 0f, 0f, 0f), Site(centre, 0f, 0f, 0.25f), Site("O", x, 0f, 0.25f)), R3C, RHOMBOHEDRAL),
            listOf(Stick(centre, "O", 1.2f, 1.35f), Stick(m, "O", 2f, 2.5f)),
            { cell ->
                val inside = cell.lengths(centre, "O").single()
                val around = cell.lengths(m, "O").single()
                L10n(
                    "六方晶胞（三方晶系，方解石型）：a = ${two(a)} Å，c = ${two(c)} Å。平面三角形的 $group（$centre–O $inside Å）一层层平躺着，和 $ion 的层沿 c 轴交替；相邻两层的 $group 朝向相反。每个 $ion 周围 6 个 O（$around Å），来自 6 个不同的 $group。一个晶胞含 6 个 $ion 和 6 个 $group。",
                    "A hexagonal cell (trigonal system, the calcite type): a = ${two(a)} Å, c = ${two(c)} Å. Flat triangular $group ions ($centre–O $inside Å) lie in layers that alternate with layers of $ion along c; the ions of one layer point the opposite way to those of the next. Each $ion has six O around it ($around Å), from six different $group ions. One cell holds 6 $ion and 6 $group.",
                )
            },
            note(text, whole("每个 $group ", "each $groupEn ion")), source,
            whole = listOf(Stick(centre, "O", 0f, 1.35f)),
        )

    /**
     * Spinel type, Fd3̄m with the origin at the centre (origin choice 2): [tetrahedral] at ⅛ ⅛ ⅛, [octahedral] at ½ ½ ½,
     * O at (u, u, u). [geometry] gets the two metal–oxygen distances, tetrahedral first.
     */
    private fun spinelEntry(id: String, name: L10n, formula: String, tetrahedral: String, octahedral: String, a: Float, u: Float, geometry: (String, String) -> L10n, text: L10n, source: L10n): Entry {
        val oxygen =
            listOf(
                Vec3(u, u, u), Vec3(-u + 0.75f, -u + 0.25f, u + 0.5f), Vec3(-u + 0.25f, u + 0.5f, -u + 0.75f), Vec3(u + 0.5f, -u + 0.75f, -u + 0.25f),
                Vec3(u + 0.75f, u + 0.25f, -u + 0.5f), Vec3(-u, -u, -u), Vec3(u + 0.25f, -u + 0.5f, u + 0.75f), Vec3(-u + 0.5f, u + 0.75f, u + 0.25f),
            )
        val sites =
            listOf(Site(tetrahedral, 0.125f, 0.125f, 0.125f), Site(tetrahedral, 0.875f, 0.375f, 0.375f)) +
                listOf(Vec3(0.5f, 0.5f, 0.5f), Vec3(0.25f, 0.75f, 0f), Vec3(0.75f, 0f, 0.25f), Vec3(0f, 0.25f, 0.75f)).map { Site(octahedral, it.x, it.y, it.z) } +
                oxygen.map { Site("O", it.x, it.y, it.z) }
        val sticks = setOf(tetrahedral, octahedral).map { Stick(it, "O", 1.8f, 2.15f) }
        return latticeEntry(
            id, L10n("${name.zh}晶胞（尖晶石型）", "${name.en} unit cell (spinel type)"), formula, cubic(a), orbit(sites, IDENTITY, FACE_CENTRED), sticks,
            { cell ->
                val lengths = if (tetrahedral == octahedral) cell.lengths(tetrahedral, "O") else listOf(cell.lengths(tetrahedral, "O").single(), cell.lengths(octahedral, "O").single())
                geometry(lengths[0], lengths[1])
            },
            note(text, PART), source,
        )
    }

    private fun spinelText(a: Float, four: String, six: String, near: String, far: String) =
        L10n(
            "立方晶胞（尖晶石型），边长 ${two(a)} Å。O²⁻ 近似按立方最密堆积排列；$four 占八分之一的四面体空隙（周围 4 个 O²⁻，$near Å），$six 占一半的八面体空隙（周围 6 个 O²⁻，$far Å）。一个晶胞含 8 个 $four、16 个 $six 和 32 个 O²⁻。",
            "A cubic cell (the spinel type) of edge ${two(a)} Å. The O²⁻ ions are nearly in cubic close packing; $four takes one eighth of the tetrahedral holes (four O²⁻ around it, at $near Å) and $six takes half of the octahedral holes (six O²⁻, at $far Å). One cell holds 8 $four, 16 $six and 32 O²⁻.",
        )

    /**
     * Unit cells drawn from measured atom positions (v1.75.0): cell, space group and the coordinates of one atom of
     * each kind, as read from the entry named in each source. AGENTS.md (v1.75.0) says where each number was read.
     */
    private val LATTICES: List<Entry> =
        listOf(
            rockSaltEntry(
                "bao", L10n("氧化钡", "Barium oxide"), "BaO", "Ba²⁺", "O²⁻", 5.523f,
                L10n("从氧化镁到氧化钡，碱土金属的氧化物都是这种结构；离子越大，晶胞越大（氧化镁的边长是 4.21 Å）。", "From magnesium oxide to barium oxide the oxides of the alkaline earth metals all have this structure; the larger the ion, the larger the cell (the edge of magnesium oxide is 4.21 Å)."),
            ),
            latticeEntry(
                "fes2", L10n("黄铁矿（二硫化亚铁）晶胞", "Pyrite (iron disulfide) unit cell"), "FeS2", cubic(5.416f),
                orbit(listOf(Site("Fe", 0f, 0f, 0f), Site("S", 0.3849f, 0.3849f, 0.3849f)), PA3), listOf(Stick("Fe", "S", 2.2f, 2.32f), Stick("S", "S", 2.1f, 2.22f)),
                { cell ->
                    val metal = cell.lengths("Fe", "S").single()
                    val pair = cell.lengths("S", "S").single()
                    L10n(
                        "立方晶胞，边长 5.42 Å。Fe 在顶点和面心，像氯化钠里的 Na⁺；S 两个两个结成 S₂（S–S $pair Å），S₂ 的中心在棱的中点和体心，像氯化钠里的 Cl⁻，轴沿着体对角线的方向。每个 Fe 周围 6 个 S（$metal Å），每个 S 连 3 个 Fe 和 1 个 S。一个晶胞含 4 个 Fe 和 8 个 S。",
                        "A cubic cell of edge 5.42 Å. Fe sits on the corners and face centres like Na⁺ in sodium chloride; the S atoms are joined in pairs, S₂ (S–S $pair Å), whose centres are at the middle of the edges and of the cell like Cl⁻ in sodium chloride, each pair pointing along a body diagonal. Each Fe has six S around it ($metal Å) and each S is joined to three Fe and one S. One cell holds 4 Fe and 8 S.",
                    )
                },
                note(
                    L10n("硫在这里是 S₂²⁻（过硫离子），所以铁是 +2 价，不是 +4 价。", "Sulfur is here the disulfide ion S₂²⁻, so the iron is iron(II), not iron(IV)."),
                    whole("每个 S₂ ", "each S₂ pair"),
                ),
                src(S_WELLS, cod("Rieder et al.", 2007, 9013069), cod("Bayliss", 1977, 9000594)),
                whole = listOf(Stick("S", "S", 0f, 2.22f)),
            ),
            corundumEntry(
                "al2o3", L10n("刚玉（氧化铝）", "Corundum (aluminium oxide)"), "Al2O3", "Al", "Al³⁺", 4.7602f, 12.9933f, 0.35216f, 0.30624f,
                L10n("刚玉的硬度是 9，仅次于金刚石。无色的刚玉里有少量 Al³⁺ 换成 Cr³⁺ 就是红宝石，掺了铁和钛的是蓝宝石。", "Corundum has hardness 9, next to diamond. Colourless corundum with a little of its Al³⁺ replaced by Cr³⁺ is ruby; with iron and titanium it is sapphire."),
                src(S_WELLS, cod("Lewis, Schwarzenbach & Flack", 1982, 9007496), cod("Newnham & de Haan", 1962, 9008081)),
            ),
            corundumEntry(
                "fe2o3", L10n("赤铁矿（氧化铁）", "Hematite (iron(III) oxide)"), "Fe2O3", "Fe", "Fe³⁺", 5.0346f, 13.7473f, 0.35534f, 0.3056f,
                L10n("和刚玉是同一种结构，Fe³⁺ 比 Al³⁺ 大，晶胞也大一些。赤铁矿是炼铁最主要的矿石。", "The same structure as corundum; Fe³⁺ is larger than Al³⁺ and so is the cell. Hematite is the chief ore of iron."),
                src(S_WELLS, cod("Finger & Hazen", 1980, 9015964), cod("Maslen et al.", 1994, 2101167)),
            ),
            corundumEntry(
                "cr2o3", L10n("三氧化二铬", "Chromium(III) oxide"), "Cr2O3", "Cr", "Cr³⁺", 4.9570f, 13.5923f, 0.34749f, 0.3057f,
                L10n("和刚玉是同一种结构，所以 Cr³⁺ 能顶替刚玉里的 Al³⁺：红宝石的红色就是这样来的。", "The same structure as corundum, which is why Cr³⁺ can take the place of Al³⁺ in corundum: that is where the red of ruby comes from."),
                src(S_WELLS, cod("Sawada", 1994, 9014036), cod("Newnham & de Haan", 1962, 9008084)),
            ),
            calciteEntry(
                "caco3", L10n("方解石（碳酸钙）", "Calcite (calcium carbonate)"), "CaCO3", "Ca", "Ca²⁺", "C", "CO₃²⁻", "carbonate", 4.988f, 17.061f, 0.2567f,
                L10n("石灰石和大理石里的碳酸钙就是方解石。透明的方解石（冰洲石）有很强的双折射：透过它看字，字是双的。碳酸钙的另一种晶型是文石，珍珠和很多贝壳里的是它。", "The calcium carbonate of limestone and marble is calcite. Clear calcite (Iceland spar) is strongly birefringent: print seen through it looks double. Another form of calcium carbonate is aragonite, the one in pearls and many shells."),
                src(S_WELLS, cod("Markgraf & Reeder", 1985, 9000965), cod("Maslen et al.", 1995, 9007689)),
            ),
            calciteEntry(
                "mgco3", L10n("菱镁矿（碳酸镁）", "Magnesite (magnesium carbonate)"), "MgCO3", "Mg", "Mg²⁺", "C", "CO₃²⁻", "carbonate", 4.635f, 15.019f, 0.2778f,
                L10n("和方解石是同一种结构，Mg²⁺ 比 Ca²⁺ 小，晶胞也小一些。", "The same structure as calcite; Mg²⁺ is smaller than Ca²⁺ and so is the cell."),
                src(S_WELLS, cod("Markgraf & Reeder", 1985, 9000971), cod("Maslen et al.", 1993, 2101057)),
            ),
            calciteEntry(
                "nano3", L10n("钠硝石（硝酸钠）", "Nitratine (sodium nitrate)"), "NaNO3", "Na", "Na⁺", "N", "NO₃⁻", "nitrate", 5.070f, 16.82f, 0.245f,
                L10n("和方解石是同一种结构：NO₃⁻ 和 CO₃²⁻ 一样是平面三角形，电子数也相同（等电子体）。", "The same structure as calcite: NO₃⁻ is a flat triangle like CO₃²⁻ and has the same number of electrons (they are isoelectronic)."),
                src(S_WELLS, cod("Paul & Pryor", 1972, 9007554)),
            ),
            latticeEntry(
                "fetio3", L10n("钛铁矿晶胞", "Ilmenite unit cell"), "FeTiO3", hexagonalAxes(5.0884f, 14.0855f),
                orbit(listOf(Site("Fe", 0f, 0f, 0.35537f), Site("Ti", 0f, 0f, 0.14640f), Site("O", 0.31743f, 0.02332f, 0.24506f)), R3, RHOMBOHEDRAL),
                listOf(Stick("Fe", "O", 1.9f, 2.3f), Stick("Ti", "O", 1.8f, 2.2f)),
                { cell ->
                    val (fe1, fe2) = cell.lengths("Fe", "O")
                    val (ti1, ti2) = cell.lengths("Ti", "O")
                    L10n(
                        "六方晶胞（三方晶系）：a = 5.09 Å，c = 14.09 Å。结构像刚玉，只是金属层沿 c 轴一层 Fe²⁺、一层 Ti⁴⁺ 轮流排。Fe 和 Ti 周围都是 6 个 O（Fe–O $fe1 和 $fe2 Å，Ti–O $ti1 和 $ti2 Å）。一个晶胞含 6 个 Fe、6 个 Ti 和 18 个 O。",
                        "A hexagonal cell (trigonal system): a = 5.09 Å, c = 14.09 Å. The structure is that of corundum, except that the metal layers along c are Fe²⁺ and Ti⁴⁺ in turn. Fe and Ti each have six O around them (Fe–O $fe1 and $fe2 Å, Ti–O $ti1 and $ti2 Å). One cell holds 6 Fe, 6 Ti and 18 O.",
                    )
                },
                note(L10n("钛铁矿是钛最主要的矿石：钛白粉和金属钛都从它来。", "Ilmenite is the chief ore of titanium: titanium white and the metal both come from it."), PART),
                src(S_WELLS, cod("Wechsler & Prewitt", 1984, 9000906), cod("Yamanaka et al.", 2007, 9010912)),
            ),
            spinelEntry(
                "mgal2o4", L10n("镁铝尖晶石", "Spinel"), "MgAl2O4", "Mg", "Al", 8.0844f, 0.2615f, { near, far -> spinelText(8.0844f, "Mg²⁺", "Al³⁺", near, far) },
                L10n("这是理想的排法；真实的晶体里常有一部分 Mg²⁺ 和 Al³⁺ 互相换了位置，加热后换得更多。", "This is the ideal arrangement; in a real crystal some Mg²⁺ and Al³⁺ have usually changed places, and more do so on heating."),
                src(S_WELLS, cod("Peterson, Lager & Hitterman", 1991, 9001364), cod("Redfern et al.", 1999, 9002044)),
            ),
            spinelEntry(
                "fe3o4", L10n("磁铁矿（四氧化三铁）", "Magnetite (iron(II,III) oxide)"), "Fe3O4", "Fe", "Fe", 8.3958f, 0.2547f,
                { near, far ->
                    L10n(
                        "立方晶胞（反尖晶石型），边长 8.40 Å。O²⁻ 近似按立方最密堆积排列；四面体空隙里的 8 个铁全是 Fe³⁺（周围 4 个 O²⁻，$near Å），八面体空隙里的 16 个铁一半是 Fe²⁺、一半是 Fe³⁺（周围 6 个 O²⁻，$far Å）。一个晶胞含 24 个 Fe 和 32 个 O²⁻。",
                        "A cubic cell (the inverse spinel type) of edge 8.40 Å. The O²⁻ ions are nearly in cubic close packing; the 8 iron atoms in tetrahedral holes are all Fe³⁺ (four O²⁻ around each, at $near Å), and of the 16 in octahedral holes half are Fe²⁺ and half Fe³⁺ (six O²⁻, at $far Å). One cell holds 24 Fe and 32 O²⁻.",
                    )
                },
                L10n("所以四氧化三铁可以写成 FeO·Fe₂O₃：Fe²⁺ 和 Fe³⁺ 的个数比是 1:2。它是天然的磁石。", "This is why it can be written FeO·Fe₂O₃: Fe²⁺ and Fe³⁺ are in the ratio 1:2. It is the natural lodestone."),
                src(S_WELLS, cod("Wechsler, Lindsley & Prewitt", 1984, 9000926), cod("Okudera et al.", 1996, 2101535)),
            ),
            spinelEntry(
                "fecr2o4", L10n("铬铁矿", "Chromite"), "FeCr2O4", "Fe", "Cr", 8.3765f, 0.26265f, { near, far -> spinelText(8.3765f, "Fe²⁺", "Cr³⁺", near, far) },
                L10n("天然的铬铁矿里总有一部分 Fe²⁺ 换成 Mg²⁺、一部分 Cr³⁺ 换成 Al³⁺，晶胞比这里略小。", "Natural chromite always has some of its Fe²⁺ replaced by Mg²⁺ and some Cr³⁺ by Al³⁺, and a slightly smaller cell than this."),
                src(S_WELLS, cod("Lenaz et al.", 2004, 9007325)),
            ),
            latticeEntry(
                "licoo2", L10n("钴酸锂晶胞", "Lithium cobalt oxide unit cell"), "LiCoO2", hexagonalAxes(2.8185f, 14.0664f),
                orbit(listOf(Site("Co", 0f, 0f, 0f), Site("Li", 0f, 0f, 0.5f), Site("O", 0f, 0f, 0.2592f)), INVERSION, RHOMBOHEDRAL), listOf(Stick("Co", "O", 1.85f, 2f)),
                { cell ->
                    val d = cell.lengths("Co", "O").single()
                    L10n(
                        "六方晶胞（三方晶系）：a = 2.82 Å，c = 14.07 Å，又细又高。每个 Co 周围 6 个 O（$d Å），这些八面体共用棱连成一片 CoO₂ 层；Li⁺ 单独成层，夹在两片 CoO₂ 层之间。一个晶胞的高度里有 3 层 CoO₂ 和 3 层 Li⁺，含 3 个 Li、3 个 Co 和 6 个 O。图里只在 Co 和 O 之间画了连线。",
                        "A hexagonal cell (trigonal system), tall and thin: a = 2.82 Å, c = 14.07 Å. Each Co has six O around it ($d Å), and these octahedra share edges to make a CoO₂ sheet; the Li⁺ ions form layers of their own between two such sheets. One cell is three CoO₂ sheets and three Li⁺ layers high and holds 3 Li, 3 Co and 6 O. Sticks are drawn only between Co and O.",
                    )
                },
                note(
                    L10n("充电时 Li⁺ 从层间脱出，经电解液嵌进石墨负极；放电时再回来。CoO₂ 层一直留在原地，所以能反复充放。", "On charging, Li⁺ leaves the space between the sheets and goes through the electrolyte into the graphite electrode; on discharge it comes back. The CoO₂ sheets stay where they are, which is why the cell can be cycled again and again."),
                    whole("每个 Co 的八面体", "the octahedron of each Co"),
                ),
                src(
                    L10n("Mizushima, Jones, Wiseman & Goodenough, Mater. Res. Bull. 15, 783 (1980)", "Mizushima, Jones, Wiseman & Goodenough, Mater. Res. Bull. 15, 783 (1980)"),
                    cod("Rosolen et al.", 1997, 1550397), cod("Lin et al.", 2012, 4505482),
                ),
                whole = listOf(Stick("Co", "O", 0f, 2f)),
            ),
            latticeEntry(
                "wc", L10n("碳化钨晶胞", "Tungsten carbide unit cell"), "WC", hexagonalAxes(2.9059f, 2.8377f),
                listOf(Site("W", 0f, 0f, 0f), Site("C", 2f / 3f, 1f / 3f, 0.5f)), listOf(Stick("W", "C", 2.1f, 2.3f)),
                { cell ->
                    val d = cell.lengths("W", "C").single()
                    L10n(
                        "六方晶胞：a = 2.91 Å，c = 2.84 Å。W 在 8 个顶点，C 在晶胞里面：它周围的 6 个 W（$d Å）排成一个三棱柱。每个 W 周围也是 6 个 C。一个晶胞只含 1 个 W 和 1 个 C。",
                        "A hexagonal cell: a = 2.91 Å, c = 2.84 Å. W is on the eight corners and C inside the cell, where the six W around it ($d Å) make a triangular prism. Each W likewise has six C around it. One cell holds just 1 W and 1 C.",
                    )
                },
                note(L10n("碳原子嵌在钨原子之间，结合得很牢，所以碳化钨又硬又难熔。", "The carbon atoms sit between the tungsten atoms and are held very firmly, which makes tungsten carbide both hard and hard to melt."), PART),
                src(S_WELLS, cod("Litasov et al.", 2010, 1501516)),
            ),
            latticeEntry(
                "sio2", L10n("石英（二氧化硅）晶胞", "Quartz (silicon dioxide) unit cell"), "SiO2", hexagonalAxes(4.9137f, 5.4047f),
                orbit(listOf(Site("Si", 0.4697f, 0f, 0f), Site("O", 0.4133f, 0.2672f, 0.1188f)), P3221), listOf(Stick("Si", "O", 1.55f, 1.65f)),
                { cell ->
                    val d = cell.lengths("Si", "O").joinToString("–")
                    L10n(
                        "常温下的 α-石英，六方晶胞（三方晶系）：a = 4.91 Å，c = 5.40 Å。每个 Si 连 4 个 O（$d Å），每个 O 连 2 个 Si，Si–O–Si 角约 144°。SiO₄ 四面体共用顶点，绕着 c 轴盘成螺旋。一个晶胞含 3 个 Si 和 6 个 O。",
                        "α-Quartz, the form at room temperature; a hexagonal cell (trigonal system): a = 4.91 Å, c = 5.40 Å. Each Si is joined to four O ($d Å) and each O to two Si, with an Si–O–Si angle of about 144°. The SiO₄ tetrahedra share corners and wind in a helix about c. One cell holds 3 Si and 6 O.",
                    )
                },
                note(
                    L10n("螺旋有左旋和右旋两种，所以石英晶体分左右两种，互为镜像。石英受压会在表面产生电荷（压电效应），石英表里的晶振用的就是它。", "The helix can be left- or right-handed, so quartz crystals come in two forms that are mirror images of each other. Squeezed, quartz puts charge on its faces (the piezoelectric effect), which is what the crystal in a quartz watch uses."),
                    whole("每个 SiO₄ 四面体", "each SiO₄ tetrahedron"),
                ),
                src(S_MOLECULAR, cod("Kihara", 1990, 9005017), cod("Levien, Prewitt & Weidner", 1980, 9000775)),
                whole = listOf(Stick("Si", "O", 0f, 1.65f)),
            ),
            latticeEntry(
                "cufes2", L10n("黄铜矿晶胞", "Chalcopyrite unit cell"), "CuFeS2", Shape(5.289f, 5.289f, 10.423f),
                orbit(listOf(Site("Cu", 0f, 0f, 0f), Site("Fe", 0f, 0f, 0.5f), Site("S", 0.2574f, 0.25f, 0.125f)), I42D, BODY_CENTRED), listOf(Stick("Cu", "S", 2.2f, 2.4f), Stick("Fe", "S", 2.2f, 2.4f)),
                { cell ->
                    val cu = cell.lengths("Cu", "S").single()
                    val fe = cell.lengths("Fe", "S").single()
                    L10n(
                        "四方晶胞：a = 5.29 Å，c = 10.42 Å，像两个闪锌矿晶胞上下叠在一起，原来 Zn 的位置由 Cu 和 Fe 有规律地轮流占据。每个 S 连 2 个 Cu 和 2 个 Fe（四面体），每个 Cu、Fe 周围都是 4 个 S（Cu–S $cu Å，Fe–S $fe Å）。一个晶胞含 4 个 Cu、4 个 Fe 和 8 个 S。",
                        "A tetragonal cell: a = 5.29 Å, c = 10.42 Å, like two zinc-blende cells one on top of the other, with Cu and Fe taking the places of Zn in a regular pattern. Each S is joined to two Cu and two Fe (a tetrahedron), and each Cu and Fe has four S around it (Cu–S $cu Å, Fe–S $fe Å). One cell holds 4 Cu, 4 Fe and 8 S.",
                    )
                },
                note(L10n("世界上大部分的铜是从黄铜矿里炼出来的。", "Most of the world's copper is smelted from chalcopyrite."), PART),
                src(S_WELLS, cod("Hall & Stewart", 1973, 9007572)),
            ),
            latticeEntry(
                "cuo", L10n("氧化铜（黑铜矿）晶胞", "Copper(II) oxide (tenorite) unit cell"), "CuO", Shape(4.6837f, 3.4226f, 5.1288f, beta = 99.54f),
                orbit(listOf(Site("Cu", 0.25f, 0.25f, 0f), Site("O", 0f, 0.4184f, 0.25f)), C2C, BASE_CENTRED), listOf(Stick("Cu", "O", 1.9f, 2f)),
                { cell ->
                    val d = cell.lengths("Cu", "O").joinToString("–")
                    L10n(
                        "单斜晶胞：a = 4.68 Å，b = 3.42 Å，c = 5.13 Å，β = 99.5°（a 和 c 不垂直）。每个 Cu 周围 4 个 O（$d Å），和它几乎在同一个平面上，排成四边形；每个 O 连 4 个 Cu（四面体）。一个晶胞含 4 个 Cu 和 4 个 O。",
                        "A monoclinic cell: a = 4.68 Å, b = 3.42 Å, c = 5.13 Å, β = 99.5° (a and c are not at right angles). Each Cu has four O around it ($d Å), almost in one plane with it, at the corners of a four-sided figure; each O is joined to four Cu (a tetrahedron). One cell holds 4 Cu and 4 O.",
                    )
                },
                note(
                    L10n("氧化镁、氧化亚铁是氯化钠那样的立方结构，氧化铜却不是：Cu²⁺ 常常是这种平面四边形的配位。铜氧化物高温超导体里的 CuO₂ 平面也是这样连的。", "Magnesium oxide and iron(II) oxide have the cubic structure of sodium chloride, but copper(II) oxide does not: Cu²⁺ is often found in this flat four-fold arrangement. The CuO₂ planes of the copper-oxide high-temperature superconductors are joined in the same way."),
                    whole("每个 Cu 的四边形", "the four-sided figure of each Cu"),
                ),
                src(S_WELLS, cod("Åsbrink & Norrby", 1970, 9014580), cod("Yamada et al.", 2000, 1526990)),
                whole = listOf(Stick("Cu", "O", 0f, 2f)),
            ),
            latticeEntry(
                "caoh2", L10n("氢氧化钙晶胞", "Calcium hydroxide unit cell"), "Ca(OH)2", hexagonalAxes(3.5918f, 4.9063f),
                orbit(listOf(Site("Ca", 0f, 0f, 0f), Site("O", 1f / 3f, 2f / 3f, 0.2341f), Site("H", 1f / 3f, 2f / 3f, 0.4248f)), INVERSION), listOf(Stick("Ca", "O", 2.3f, 2.45f), Stick("O", "H", 0.85f, 1.05f)),
                { cell ->
                    val metal = cell.lengths("Ca", "O").single()
                    val oh = cell.lengths("O", "H").single()
                    L10n(
                        "六方晶胞：a = 3.59 Å，c = 4.91 Å，层状结构（碘化镉型）。Ca²⁺ 排成一层，上下各盖一层 OH⁻：每个 Ca²⁺ 周围 6 个 O（$metal Å），每个 O 连 3 个 Ca²⁺，O–H（$oh Å）朝着层外。一个晶胞含 1 个 Ca²⁺ 和 2 个 OH⁻。",
                        "A hexagonal cell: a = 3.59 Å, c = 4.91 Å; a layer structure (the cadmium iodide type). A sheet of Ca²⁺ has a sheet of OH⁻ above and below it: each Ca²⁺ has six O around it ($metal Å), each O is joined to three Ca²⁺, and the O–H bond ($oh Å) points away from the sheet. One cell holds 1 Ca²⁺ and 2 OH⁻.",
                    )
                },
                note(L10n("层和层之间结合得弱，晶体容易沿着层裂成薄片。氢的位置是用中子衍射测的。", "The layers hold to one another only weakly, so the crystal splits easily into thin plates along them. The hydrogen positions were measured by neutron diffraction."), PART),
                src(S_WELLS, cod("Busing & Levy", 1957, 1008781), cod("Desgranges et al.", 1993, 1001768)),
            ),
        )

    // ---- v1.76.0: cells whose operators and sites are read by program from the database entries (CellData) ----

    /** bcc sulfur lattice of sulfur hydride at 150 GPa, room temperature: Einaga et al., arXiv:1509.03156 (a = 3.089(1) Å). */
    private const val H3S_EDGE = 3.089f

    private fun shape(d: CellData.Source) = Shape(d.a, d.b, d.c, d.alpha, d.beta, d.gamma)

    private fun sites(d: CellData.Source) = orbit(d.atoms.map { Site(it.symbol, it.x, it.y, it.z) }, d.operations)

    /** "1.58 Å、1.78 Å": every distinct length with its unit. */
    private fun each(lengths: List<String>, zh: Boolean) = lengths.joinToString(if (zh) "、" else ", ") { "$it Å" }

    private val ONLY_GROUPS =
        L10n(
            "连线只画酸根里面的共价键；金属离子和 O 之间是离子键，没有画线。图里是一个晶胞里的原子，再加上把每个酸根补全所需的 O。",
            "Sticks are drawn only for the covalent bonds inside each oxo-anion; between the metal ions and O the bonding is ionic and no stick is drawn. The picture shows the atoms of one cell and the few more O that make each anion whole.",
        )

    // A [whole] list of two, (O, centre) then (centre, O), first gives an O whose centre lies outside the cell that
    // centre and then every centre all its O: no O is left without a stick.
    private fun measured(d: CellData.Source, id: String, name: L10n, formula: String, sticks: List<Stick>, geometry: (Cell) -> L10n, property: L10n, source: L10n, whole: List<Stick> = emptyList()) =
        latticeEntry(id, name, formula, shape(d), sites(d), sticks, geometry, property, source, whole)

    private val MEASURED: List<Entry> =
        listOf(
            rockSaltEntry(
                "nah", L10n("氢化钠", "Sodium hydride"), "NaH", "Na⁺", "H⁻", 4.880f,
                L10n(
                    "和氯化钠是同一种结构，只是阴离子换成了 H⁻：氢在这里得到电子，是阴离子。碱金属的氢化物都是这种结构。",
                    "The same structure as sodium chloride with H⁻ in place of Cl⁻: here hydrogen has gained an electron and is the anion. All the alkali metal hydrides have this structure.",
                ),
                source = src(S_WELLS, S_CELL, L10n("Mao 等，Materials 8, 2191（2015）测得 4.8826 Å", "Mao et al., Materials 8, 2191 (2015) measured 4.8826 Å")),
            ),
            measured(
                CellData.LANI5, "lani5", L10n("镧镍合金 LaNi₅ 晶胞", "LaNi₅ unit cell"), "LaNi5", listOf(Stick("Ni", "Ni", 2.4f, 2.55f)),
                { cell ->
                    L10n(
                        "六方晶胞：a = ${two(CellData.LANI5.a)} Å，c = ${two(CellData.LANI5.c)} Å（CaCu₅ 型）。La 在晶胞的顶点。Ni 有两种位置：2 个和 La 在同一层，3 个在半高的那一层；相邻的 Ni 相距 ${each(cell.lengths("Ni", "Ni"), true)}。每个 La 周围最近的是同层的 6 个 Ni（2.89 Å），上下两层还各有 6 个（3.20 Å）。一个晶胞含 1 个 La 和 5 个 Ni。",
                        "A hexagonal cell: a = ${two(CellData.LANI5.a)} Å, c = ${two(CellData.LANI5.c)} Å (the CaCu₅ type). La is at the corners of the cell. Ni has two kinds of place: 2 in the same layer as La and 3 in the layer at half height; neighbouring Ni are ${each(cell.lengths("Ni", "Ni"), false)} apart. Nearest to each La are the 6 Ni of its own layer (2.89 Å), then 6 more in each of the layers above and below (3.20 Å). One cell holds 1 La and 5 Ni.",
                    )
                },
                note(
                    L10n("吸氢时，氢原子钻进金属原子之间的空隙，晶胞随之胀大；放氢后又缩回去。", "When it takes up hydrogen, the hydrogen atoms go into the holes between the metal atoms and the cell swells; it shrinks back when the hydrogen leaves."),
                    L10n("连线只表示相邻的 Ni，金属里并没有一根根的键。", "The sticks only mark neighbouring Ni; a metal has no separate bonds."),
                ),
                src(S_WELLS, cod("Kisi, Buckley & Gray", 1992, 1000025), cod("Burnasheva et al.", 1984, 4031653)),
            ),
            measured(
                CellData.CATIO3, "catio3", L10n("钛酸钙（钙钛矿）晶胞", "Calcium titanate (perovskite) unit cell"), "CaTiO3", listOf(Stick("Ti", "O", 1.9f, 2f)),
                { cell ->
                    L10n(
                        "正交晶胞：a = ${two(CellData.CATIO3.a)} Å，b = ${two(CellData.CATIO3.b)} Å，c = ${two(CellData.CATIO3.c)} Å。每个 Ti 周围 6 个 O（${each(cell.lengths("Ti", "O"), true)}），成八面体；八面体共用顶点上的 O，连成三维骨架。Ca²⁺ 在骨架的大空隙里，较近的 O 有 8 个（2.35–2.67 Å）。和理想的立方钙钛矿相比，这里的八面体略微倾斜：Ti–O–Ti 的夹角是 156°，不是 180°。一个晶胞含 4 个 Ca、4 个 Ti 和 12 个 O。",
                        "An orthorhombic cell: a = ${two(CellData.CATIO3.a)} Å, b = ${two(CellData.CATIO3.b)} Å, c = ${two(CellData.CATIO3.c)} Å. Each Ti has six O around it (${each(cell.lengths("Ti", "O"), false)}), an octahedron; the octahedra share the O at their corners and form a framework in three dimensions. Ca²⁺ sits in its large holes, with 8 nearer O (2.35–2.67 Å). Compared with the ideal cubic perovskite the octahedra here are slightly tilted: the Ti–O–Ti angle is 156°, not 180°. One cell holds 4 Ca, 4 Ti and 12 O.",
                    )
                },
                note(
                    L10n("「钙钛矿型结构」（通式 ABX₃）就是以这种矿物命名的；钛酸钡和钙钛矿太阳能电池的吸光材料都属于这一类。", "The perovskite structure type (general formula ABX₃) is named after this mineral; barium titanate and the light absorbers of perovskite solar cells belong to it."),
                    whole("每个 TiO₆ 八面体", "each TiO₆ octahedron"),
                ),
                src(S_WELLS, cod("Ali & Yashima", 2005, 1567488), cod("Knight", 2009, 9013383)),
                whole = listOf(Stick("Ti", "O", 0f, 2f)),
            ),
            measured(
                CellData.BASO4, "baso4", L10n("硫酸钡（重晶石）晶胞", "Barium sulfate (barite) unit cell"), "BaSO4", listOf(Stick("S", "O", 1.4f, 1.55f)),
                { cell ->
                    L10n(
                        "正交晶胞：a = ${two(CellData.BASO4.a)} Å，b = ${two(CellData.BASO4.b)} Å，c = ${two(CellData.BASO4.c)} Å。SO₄²⁻ 是四面体（S–O ${each(cell.lengths("S", "O"), true)}），一个个互不相连；Ba²⁺ 在它们之间，周围有 12 个 O（2.78–3.32 Å）。一个晶胞含 4 个 Ba²⁺ 和 4 个 SO₄²⁻。",
                        "An orthorhombic cell: a = ${two(CellData.BASO4.a)} Å, b = ${two(CellData.BASO4.b)} Å, c = ${two(CellData.BASO4.c)} Å. The SO₄²⁻ ions are tetrahedra (S–O ${each(cell.lengths("S", "O"), false)}) that do not touch one another; Ba²⁺ lies between them with 12 O around it (2.78–3.32 Å). One cell holds 4 Ba²⁺ and 4 SO₄²⁻.",
                    )
                },
                note(L10n("大的 Ba²⁺ 和 SO₄²⁻ 靠得紧、结合得牢，所以它既不溶于水也不溶于酸。", "The large Ba²⁺ and the SO₄²⁻ ions pack closely and hold together strongly, which is why it dissolves in neither water nor acids."), ONLY_GROUPS),
                src(S_WELLS, cod("Jacobsen et al.", 1998, 9004485), cod("Hill", 1977, 9004122)),
                whole = listOf(Stick("O", "S", 0f, 1.55f), Stick("S", "O", 0f, 1.55f)),
            ),
            measured(
                CellData.CASO4, "caso4", L10n("硫酸钙（硬石膏）晶胞", "Calcium sulfate (anhydrite) unit cell"), "CaSO4", listOf(Stick("S", "O", 1.4f, 1.55f)),
                { cell ->
                    L10n(
                        "正交晶胞：a 和 b 几乎相等，都约 ${two(CellData.CASO4.a)} Å，c = ${two(CellData.CASO4.c)} Å。SO₄²⁻ 是四面体（S–O ${each(cell.lengths("S", "O"), true)}），互不相连；每个 Ca²⁺ 周围 8 个 O（2.34–2.56 Å）。一个晶胞含 4 个 Ca²⁺ 和 4 个 SO₄²⁻。",
                        "An orthorhombic cell: a and b are almost equal, both about ${two(CellData.CASO4.a)} Å, and c = ${two(CellData.CASO4.c)} Å. The SO₄²⁻ ions are separate tetrahedra (S–O ${each(cell.lengths("S", "O"), false)}); each Ca²⁺ has 8 O around it (2.34–2.56 Å). One cell holds 4 Ca²⁺ and 4 SO₄²⁻.",
                    )
                },
                note(L10n("这是不含结晶水的硫酸钙（硬石膏）。石膏 CaSO₄·2H₂O 是另一种结构，里面还有水分子。", "This is calcium sulfate without water of crystallisation (anhydrite). Gypsum, CaSO₄·2H₂O, has a different structure with water molecules in it."), ONLY_GROUPS),
                src(S_WELLS, cod("Hawthorne & Ferguson", 1975, 9004096), cod("Kirfel & Will", 1980, 9017312)),
                whole = listOf(Stick("O", "S", 0f, 1.55f), Stick("S", "O", 0f, 1.55f)),
            ),
            measured(
                CellData.MG2SIO4, "mg2sio4", L10n("镁橄榄石晶胞", "Forsterite unit cell"), "Mg2SiO4", listOf(Stick("Si", "O", 1.55f, 1.7f)),
                { cell ->
                    L10n(
                        "正交晶胞：a = ${two(CellData.MG2SIO4.a)} Å，b = ${two(CellData.MG2SIO4.b)} Å，c = ${two(CellData.MG2SIO4.c)} Å。SiO₄ 四面体（Si–O ${each(cell.lengths("Si", "O"), true)}）一个个互不相连，这类硅酸盐叫岛状硅酸盐。Mg²⁺ 有两种位置，周围都是 6 个 O（2.05–2.21 Å），成八面体。一个晶胞含 8 个 Mg、4 个 Si 和 16 个 O。",
                        "An orthorhombic cell: a = ${two(CellData.MG2SIO4.a)} Å, b = ${two(CellData.MG2SIO4.b)} Å, c = ${two(CellData.MG2SIO4.c)} Å. The SiO₄ tetrahedra (Si–O ${each(cell.lengths("Si", "O"), false)}) are separate from one another; silicates of this kind are called island silicates. Mg²⁺ has two kinds of place, each with six O around it (2.05–2.21 Å), an octahedron. One cell holds 8 Mg, 4 Si and 16 O.",
                    )
                },
                note(L10n("和石英不同：石英里每个 O 连着两个 Si，四面体连成一整块；这里四面体之间靠 Mg²⁺ 隔开。", "Unlike quartz, where every O joins two Si and the tetrahedra form one network, here the tetrahedra are held apart by Mg²⁺."), ONLY_GROUPS),
                src(S_WELLS, cod("Smyth & Hazen", 1973, 9000319), cod("Fujino et al.", 1981, 9016385)),
                whole = listOf(Stick("O", "Si", 0f, 1.7f), Stick("Si", "O", 0f, 1.7f)),
            ),
            measured(
                CellData.ZRSIO4, "zrsio4", L10n("锆石晶胞", "Zircon unit cell"), "ZrSiO4", listOf(Stick("Si", "O", 1.55f, 1.7f)),
                { cell ->
                    L10n(
                        "四方晶胞：a = ${two(CellData.ZRSIO4.a)} Å，c = ${two(CellData.ZRSIO4.c)} Å。SiO₄ 四面体（Si–O ${each(cell.lengths("Si", "O"), true)}）互不相连；每个 Zr 周围 8 个 O，4 个近（2.13 Å）、4 个稍远（2.27 Å）。一个晶胞含 4 个 Zr、4 个 Si 和 16 个 O。",
                        "A tetragonal cell: a = ${two(CellData.ZRSIO4.a)} Å, c = ${two(CellData.ZRSIO4.c)} Å. The SiO₄ tetrahedra (Si–O ${each(cell.lengths("Si", "O"), false)}) are separate; each Zr has 8 O around it, 4 nearer (2.13 Å) and 4 a little farther (2.27 Å). One cell holds 4 Zr, 4 Si and 16 O.",
                    )
                },
                note(L10n("微量的铀能替换 Zr 进入晶格，铅却进不去；所以锆石里的铅几乎都是铀衰变来的，可以用来测年。", "Traces of uranium can take the place of Zr in the lattice but lead cannot, so nearly all the lead in a zircon came from the decay of uranium and can be used to date it."), ONLY_GROUPS),
                src(S_WELLS, cod("Hazen & Finger", 1979, 9000684), cod("Kolesov et al.", 2001, 9005518)),
                whole = listOf(Stick("O", "Si", 0f, 1.7f), Stick("Si", "O", 0f, 1.7f)),
            ),
            measured(
                CellData.SI3N4, "si3n4", L10n("氮化硅（β 型）晶胞", "Silicon nitride (β form) unit cell"), "Si3N4", listOf(Stick("Si", "N", 1.65f, 1.8f)),
                { cell ->
                    L10n(
                        "六方晶胞：a = ${two(CellData.SI3N4.a)} Å，c = ${two(CellData.SI3N4.c)} Å。每个 Si 连 4 个 N（四面体），每个 N 连 3 个 Si，并且和它们几乎在同一个平面上；Si–N ${each(cell.lengths("Si", "N"), true)}。整块晶体是共价键连成的一个三维网络。一个晶胞含 6 个 Si 和 8 个 N。",
                        "A hexagonal cell: a = ${two(CellData.SI3N4.a)} Å, c = ${two(CellData.SI3N4.c)} Å. Each Si is joined to four N (a tetrahedron) and each N to three Si, lying almost in one plane with them; Si–N ${each(cell.lengths("Si", "N"), false)}. The whole crystal is one network of covalent bonds in three dimensions. One cell holds 6 Si and 8 N.",
                    )
                },
                note(
                    L10n("到处都是又短又强的 Si–N 键，所以它又硬又耐高温。键长取自 2004 年的同步辐射测定；更早的两次测定在 1.70–1.79 Å 之间。", "Short, strong Si–N bonds run all through it, which makes it hard and able to stand high temperatures. The bond lengths are from a synchrotron study of 2004; two earlier studies gave 1.70–1.79 Å."),
                    whole("每个 Si 的 4 个 N", "the four N of each Si"),
                ),
                src(S_WELLS, cod("du Boulay et al.", 2004, 2102550), cod("Billy et al.", 1983, 1001244)),
                whole = listOf(Stick("Si", "N", 0f, 1.8f)),
            ),
            measured(
                CellData.FECL3, "fecl3", L10n("氯化铁晶胞", "Iron(III) chloride unit cell"), "FeCl3", listOf(Stick("Fe", "Cl", 2.3f, 2.45f)),
                { cell ->
                    L10n(
                        "六方晶胞（三方晶系）：a = ${two(CellData.FECL3.a)} Å，c = ${two(CellData.FECL3.c)} Å，层状结构（BiI₃ 型）。每个 Fe 周围 6 个 Cl（${each(cell.lengths("Fe", "Cl"), true)}），成八面体；每个 Cl 连 2 个 Fe。同一层里每个 Fe 有 3 个 Fe 邻居，排成蜂窝状。一个晶胞含 6 个 Fe 和 18 个 Cl。",
                        "A hexagonal cell (trigonal system): a = ${two(CellData.FECL3.a)} Å, c = ${two(CellData.FECL3.c)} Å; a layer structure (the BiI₃ type). Each Fe has six Cl around it (${each(cell.lengths("Fe", "Cl"), false)}), an octahedron; each Cl is joined to two Fe. Within a layer every Fe has three Fe neighbours, in a honeycomb. One cell holds 6 Fe and 18 Cl.",
                    )
                },
                note(
                    L10n("层和层之间只隔着 Cl，结合得弱；所以它熔点低、容易升华，蒸气里是 Fe₂Cl₆ 分子。", "Only Cl faces Cl between the layers and they hold weakly, so it melts at a low temperature and sublimes easily; the vapour consists of Fe₂Cl₆ molecules."),
                    whole("每个 FeCl₆ 八面体", "each FeCl₆ octahedron"),
                ),
                src(S_WELLS, cod("Hashimoto, Forster & Moss", 1989, 9012000), cod("Troyanov", 1993, 1535681)),
                whole = listOf(Stick("Fe", "Cl", 0f, 2.45f)),
            ),
            measured(
                CellData.CUS, "cus", L10n("硫化铜（铜蓝）晶胞", "Copper(II) sulfide (covellite) unit cell"), "CuS", listOf(Stick("Cu", "S", 2.1f, 2.4f), Stick("S", "S", 2f, 2.15f)),
                { cell ->
                    L10n(
                        "六方晶胞：a = ${two(CellData.CUS.a)} Å，c = ${two(CellData.CUS.c)} Å。Cu 有两种位置：三分之一的 Cu 周围只有 3 个 S，和它在同一平面上成三角形；三分之二的 Cu 周围 4 个 S，成四面体（Cu–S ${each(cell.lengths("Cu", "S"), true)}）。S 也有两种：三分之一是单个的，三分之二两两相连成 S₂（S–S ${each(cell.lengths("S", "S"), true)}）。一个晶胞含 6 个 Cu 和 6 个 S。",
                        "A hexagonal cell: a = ${two(CellData.CUS.a)} Å, c = ${two(CellData.CUS.c)} Å. Cu has two kinds of place: one third of the Cu have only three S around them, in one plane with the Cu, a triangle; two thirds have four S, a tetrahedron (Cu–S ${each(cell.lengths("Cu", "S"), false)}). S is of two kinds as well: one third are single and two thirds are joined in pairs, S₂ (S–S ${each(cell.lengths("S", "S"), false)}). One cell holds 6 Cu and 6 S.",
                    )
                },
                note(
                    L10n("化学式写作 CuS，晶体里却有成对的 S，所以它不能简单地看成 Cu²⁺ 和 S²⁻ 堆成的。S–S 的长度三次测定在 2.00–2.09 Å 之间，这里用的是 1976 年的数据。", "The formula is written CuS, yet the crystal contains pairs of S, so it cannot simply be seen as a packing of Cu²⁺ and S²⁻. Three studies put the S–S length between 2.00 and 2.09 Å; the one drawn is from 1976."),
                    whole("每个 Cu 的邻居和每对 S₂ ", "the neighbours of each Cu and each S₂ pair"),
                ),
                src(S_WELLS, cod("Evans & Konnert", 1976, 9000523), cod("Fjellvåg et al.", 1988, 9008388)),
                whole = listOf(Stick("Cu", "S", 0f, 2.4f), Stick("S", "S", 0f, 2.15f)),
            ),
            measured(
                CellData.PBO, "pbo", L10n("氧化铅（四方晶型，密陀僧）晶胞", "Lead(II) oxide (litharge) unit cell"), "PbO", listOf(Stick("Pb", "O", 2.25f, 2.4f)),
                { cell ->
                    L10n(
                        "四方晶胞：a = ${two(CellData.PBO.a)} Å，c = ${two(CellData.PBO.c)} Å，层状结构。O 排成一个平面的方格，Pb 交替地在它的上面和下面：每个 Pb 连 4 个 O（${each(cell.lengths("Pb", "O"), true)}），4 个 O 都在它的同一侧，Pb 在四方锥的顶上；每个 O 连 4 个 Pb（四面体）。一个晶胞含 2 个 Pb 和 2 个 O。",
                        "A tetragonal cell: a = ${two(CellData.PBO.a)} Å, c = ${two(CellData.PBO.c)} Å; a layer structure. The O atoms form a flat square net with Pb alternately above and below it: each Pb is joined to four O (${each(cell.lengths("Pb", "O"), false)}), all on one side of it, so that Pb is at the top of a square pyramid; each O is joined to four Pb (a tetrahedron). One cell holds 2 Pb and 2 O.",
                    )
                },
                note(
                    L10n("Pb²⁺ 的另一侧没有邻居，那里是它的一对孤对电子；层和层就以这一侧相对。氧化铅还有一种正交晶型。", "On its other side Pb²⁺ has no neighbour: its lone pair of electrons is there, and the layers face one another with these sides. Lead(II) oxide also has an orthorhombic form."),
                    whole("每个 Pb 的 4 个 O", "the four O of each Pb"),
                ),
                src(S_WELLS, cod("Boher et al.", 1985, 9012700), cod("Byström", 1945, 1537982)),
                whole = listOf(Stick("Pb", "O", 0f, 2.4f)),
            ),
            measured(
                CellData.V2O5, "v2o5", L10n("五氧化二钒晶胞", "Vanadium pentoxide unit cell"), "V2O5", listOf(Stick("V", "O", 1.5f, 2.1f)),
                { cell ->
                    L10n(
                        "正交晶胞：a = ${two(CellData.V2O5.a)} Å，b = ${two(CellData.V2O5.b)} Å，c = ${two(CellData.V2O5.c)} Å，层状结构。每个 V 周围 5 个 O，成四方锥，V–O 有 ${each(cell.lengths("V", "O"), true)} 四种：最短的那个朝着层外，只连这一个 V；其余的 O 连 2 个或 3 个 V，把四方锥连成层。第 6 个 O 在相邻的层上，远在 2.79 Å。一个晶胞含 4 个 V 和 10 个 O。",
                        "An orthorhombic cell: a = ${two(CellData.V2O5.a)} Å, b = ${two(CellData.V2O5.b)} Å, c = ${two(CellData.V2O5.c)} Å; a layer structure. Each V has five O around it, a square pyramid, with four V–O lengths: ${each(cell.lengths("V", "O"), false)}. The shortest points out of the layer and belongs to this V alone; the other O are joined to two or three V and link the pyramids into layers. A sixth O, in the next layer, is as far away as 2.79 Å. One cell holds 4 V and 10 O.",
                    )
                },
                note(
                    L10n("层和层之间结合得弱。那个特别短的 V–O 一般看作 V=O 双键。", "The layers hold to one another only weakly. The very short V–O is usually regarded as a V=O double bond."),
                    whole("每个 V 的 5 个 O", "the five O of each V"),
                ),
                src(S_WELLS, cod("Enjalbert & Galy", 1986, 2020756), cod("Shklover et al.", 1996, 9012221)),
                whole = listOf(Stick("O", "V", 0f, 2.1f), Stick("V", "O", 0f, 2.1f)),
            ),
            measured(
                CellData.NAN3, "nan3", L10n("叠氮化钠晶胞", "Sodium azide unit cell"), "NaN3", listOf(Stick("N", "N", 1.1f, 1.25f), Stick("Na", "N", 2.45f, 2.6f)),
                { cell ->
                    L10n(
                        "六方晶胞（三方晶系）：a = ${two(CellData.NAN3.a)} Å，c = ${two(CellData.NAN3.c)} Å。N₃⁻ 是直线形的，两个 N–N 键一样长（${each(cell.lengths("N", "N"), true)}），全都平行于 c 轴。Na⁺ 的层和 N₃⁻ 的层沿 c 轴交替；每个 Na⁺ 周围是 6 个 N₃⁻ 的端头 N（${each(cell.lengths("Na", "N"), true)}）。一个晶胞含 3 个 Na⁺ 和 3 个 N₃⁻。",
                        "A hexagonal cell (trigonal system): a = ${two(CellData.NAN3.a)} Å, c = ${two(CellData.NAN3.c)} Å. The N₃⁻ ion is straight with two equal N–N bonds (${each(cell.lengths("N", "N"), false)}), and all of them lie parallel to c. Layers of Na⁺ alternate with layers of N₃⁻ along c; each Na⁺ has the end N of six N₃⁻ ions around it (${each(cell.lengths("Na", "N"), false)}). One cell holds 3 Na⁺ and 3 N₃⁻.",
                    )
                },
                note(
                    L10n("N–N 的长度在氮气的三键（1.10 Å）和单键之间。", "The N–N length lies between that of the triple bond of nitrogen gas (1.10 Å) and a single bond."),
                    whole("每个 N₃⁻ ", "each N₃⁻ ion"),
                ),
                src(S_WELLS, cod("Stevens & Hope", 1977, 2310494), cod("Frevel", 1936, 1010392)),
                whole = listOf(Stick("N", "N", 0f, 1.25f), Stick("N", "N", 0f, 1.25f)),
            ),
            measured(
                CellData.AL4C3, "al4c3", L10n("碳化铝晶胞", "Aluminium carbide unit cell"), "Al4C3", listOf(Stick("Al", "C", 1.85f, 2.25f)),
                { cell ->
                    L10n(
                        "六方晶胞（三方晶系）：a = ${two(CellData.AL4C3.a)} Å，c = ${two(CellData.AL4C3.c)} Å，又细又高。每个 Al 周围 4 个 C（四面体）；C 有两种位置，一种周围 6 个 Al，另一种周围 5 个 Al。Al–C 有 ${each(cell.lengths("Al", "C"), true)} 几种。C 原子互不相连，最近的两个也相隔 3.16 Å。一个晶胞含 12 个 Al 和 9 个 C。",
                        "A hexagonal cell (trigonal system): a = ${two(CellData.AL4C3.a)} Å, c = ${two(CellData.AL4C3.c)} Å, tall and thin. Each Al has four C around it (a tetrahedron); C has two kinds of place, one with six Al around it and one with five. The Al–C lengths are ${each(cell.lengths("Al", "C"), false)}. No C is joined to another C: the nearest two are 3.16 Å apart. One cell holds 12 Al and 9 C.",
                    )
                },
                note(
                    L10n("晶体里的碳都是单个的，所以它遇水生成的是只含一个碳原子的甲烷；碳化钙里碳成对（C₂²⁻），遇水生成的就是乙炔。1934 年的测定和这里用的 1995 年数据，键长相差不到 0.05 Å。", "The carbon atoms in the crystal are all single, which is why water turns it into methane, with one carbon atom; in calcium carbide the carbon is in pairs (C₂²⁻) and water gives ethyne. The bond lengths of a study of 1934 differ from those of 1995 drawn here by less than 0.05 Å."),
                    whole("每个 C 周围的 Al ", "the Al around each C"),
                ),
                src(S_WELLS, L10n("晶胞和原子坐标：Gesing & Jeitschko, Z. Naturforsch. B 50, 196（1995），取自 AFLOW 晶体结构原型库 YAHB", "Cell and atom positions: Gesing & Jeitschko, Z. Naturforsch. B 50, 196 (1995), from the AFLOW library of crystallographic prototypes, YAHB"), cod("von Stackelberg & Schnorrenberg", 1934, 1540874)),
                whole = listOf(Stick("C", "Al", 0f, 2.25f)),
            ),
            measured(
                CellData.LI3N, "li3n", L10n("氮化锂晶胞", "Lithium nitride unit cell"), "Li3N", listOf(Stick("Li", "N", 1.9f, 2.15f)),
                { cell ->
                    L10n(
                        "六方晶胞：a = ${two(CellData.LI3N.a)} Å，c = ${two(CellData.LI3N.c)} Å。N 在晶胞的顶点。Li 有两种位置：2 个和 N 在同一层，每个 N 周围有 6 个这样的 Li，组成 Li₂N 层；另 1 个在上下两层的 N 正中间，把层连起来。所以每个 N 周围共 8 个 Li（Li–N ${each(cell.lengths("Li", "N"), true)}）。一个晶胞含 3 个 Li 和 1 个 N。",
                        "A hexagonal cell: a = ${two(CellData.LI3N.a)} Å, c = ${two(CellData.LI3N.c)} Å. N is at the corners of the cell. Li has two kinds of place: 2 in the same layer as N, where each N has six of them around it, making Li₂N layers; and 1 half-way between the N of one layer and the next, joining the layers. So each N has 8 Li around it in all (Li–N ${each(cell.lengths("Li", "N"), false)}). One cell holds 3 Li and 1 N.",
                    )
                },
                note(L10n("Li⁺ 能在这种晶体里很快地移动，所以氮化锂是研究得很多的固体锂离子导体。", "Li⁺ moves quickly through this crystal, so lithium nitride is a much studied solid conductor of lithium ions."), whole("每个 N 的 8 个 Li", "the eight Li of each N")),
                src(S_WELLS, cod("Kawada et al.", 1986, 1544904), L10n("Gregory 等（2002），AFLOW RYZL", "Gregory et al. (2002), AFLOW RYZL")),
                whole = listOf(Stick("N", "Li", 0f, 2.15f)),
            ),
            // ---- v1.77.0: structures the frontier topics name ----
            measured(
                CellData.YBA2CU3O7, "yba2cu3o7", L10n("钇钡铜氧 YBa₂Cu₃O₇ 晶胞", "YBa₂Cu₃O₇ (YBCO) unit cell"), "YBa2Cu3O7", listOf(Stick("Cu", "O", 1.8f, 2.35f)),
                { cell ->
                    L10n(
                        "正交晶胞：a = ${two(CellData.YBA2CU3O7.a)} Å，b = ${two(CellData.YBA2CU3O7.b)} Å，c = ${two(CellData.YBA2CU3O7.c)} Å，像三个钙钛矿小格子沿 c 叠在一起：中间一格的中心是 Y，上下两格的中心是 Ba，Cu 在顶点，但有些 O 的位置空着。Cu 有两种：靠近 Y 的两层 Cu 周围 5 个 O，成四方锥，锥底的 4 个 O 把 Cu 连成 CuO₂ 平面；晶胞上下底面的 Cu 周围 4 个 O，成平面四边形，沿 b 方向连成 Cu–O 链。Cu–O 的长度有 ${each(cell.lengths("Cu", "O"), true)}，最长的是平面上的 Cu 到锥顶那个 O。一个晶胞含 1 个 Y、2 个 Ba、3 个 Cu 和 7 个 O。",
                        "An orthorhombic cell: a = ${two(CellData.YBA2CU3O7.a)} Å, b = ${two(CellData.YBA2CU3O7.b)} Å, c = ${two(CellData.YBA2CU3O7.c)} Å, like three small perovskite cells stacked along c: Y is at the centre of the middle one, Ba at the centres of the other two, Cu at the corners, and some of the O places are empty. There are two kinds of Cu. The Cu in the two layers next to Y has five O around it, a square pyramid, and the four O of the base join the Cu into CuO₂ planes. The Cu on the bottom and top faces of the cell has four O in a flat square, joined along b into Cu–O chains. The Cu–O lengths are ${each(cell.lengths("Cu", "O"), false)}; the longest is from a Cu of the plane to the O at the top of its pyramid. One cell holds 1 Y, 2 Ba, 3 Cu and 7 O.",
                    )
                },
                note(
                    L10n(
                        "它在约 93 K 以下超导，是第一种转变温度高过液氮沸点（77 K）的超导体。链上的 O 可以失去一部分（写成 YBa₂Cu₃O₇₋ₓ）：失去得越多，转变温度越低，到 YBa₂Cu₃O₆ 就不超导了。",
                        "It superconducts below about 93 K, the first superconductor with a transition above the boiling point of liquid nitrogen (77 K). Some of the chain O can be lost (written YBa₂Cu₃O₇₋ₓ): the more is lost the lower the transition, and YBa₂Cu₃O₆ does not superconduct.",
                    ),
                    L10n("连线只画 Cu–O；Y 和 Ba 是离子，没有画线。", "Sticks are drawn only for Cu–O; Y and Ba are ions and carry no stick.").let { L10n(it.zh + PART.zh, it.en + " " + PART.en) },
                ),
                src(cod("Beech et al.", 1987, 1008353), cod("Williams et al.", 1988, 1000030)),
            ),
            measured(
                CellData.LA2CUO4, "la2cuo4", L10n("镧铜氧 La₂CuO₄ 晶胞", "La₂CuO₄ unit cell"), "La2CuO4", listOf(Stick("Cu", "O", 1.85f, 2.5f)),
                { cell ->
                    L10n(
                        "正交晶胞：a = ${two(CellData.LA2CUO4.a)} Å，b = ${two(CellData.LA2CUO4.b)} Å，c = ${two(CellData.LA2CUO4.c)} Å。CuO₂ 平面和 La–O 层沿 c 交替叠起来。每个 Cu 周围 6 个 O，成拉长的八面体（Cu–O ${each(cell.lengths("Cu", "O"), true)}）：平面里的 4 个近，上下 2 个远。八面体都略微歪向一边，所以晶胞是正交的。一个晶胞含 8 个 La、4 个 Cu 和 16 个 O。",
                        "An orthorhombic cell: a = ${two(CellData.LA2CUO4.a)} Å, b = ${two(CellData.LA2CUO4.b)} Å, c = ${two(CellData.LA2CUO4.c)} Å. CuO₂ planes and La–O layers are stacked in turn along c. Each Cu has six O around it in a stretched octahedron (Cu–O ${each(cell.lengths("Cu", "O"), false)}): the four in the plane are near, the two above and below are far. The octahedra all lean slightly to one side, which is why the cell is orthorhombic. One cell holds 8 La, 4 Cu and 16 O.",
                    )
                },
                note(
                    L10n(
                        "它本身不超导，是绝缘体。把一部分 La³⁺ 换成 Ba²⁺ 或 Sr²⁺，CuO₂ 平面里少了一些电子，才变成超导体：1986 年贝德诺尔茨和米勒看到 30 K 上下超导迹象的，就是掺钡的这类材料。",
                        "By itself it is an insulator, not a superconductor. Replace some of the La³⁺ by Ba²⁺ or Sr²⁺ and the CuO₂ planes lose some electrons; only then does it superconduct. The material in which Bednorz and Müller saw signs of superconductivity around 30 K in 1986 was of this kind, with barium.",
                    ),
                    whole("每个 Cu 的 6 个 O", "the six O of each Cu"),
                ),
                src(cod("Tuilier et al.", 1992, 1008541), L10n("Reehuis 等（2006），AFLOW Y6BX", "Reehuis et al. (2006), AFLOW Y6BX")),
                whole = listOf(Stick("Cu", "O", 0f, 2.5f)),
            ),
            measured(
                CellData.LIFEPO4, "lifepo4", L10n("磷酸铁锂晶胞", "Lithium iron phosphate unit cell"), "LiFePO4", listOf(Stick("P", "O", 1.45f, 1.65f)),
                { cell ->
                    L10n(
                        "正交晶胞：a = ${two(CellData.LIFEPO4.a)} Å，b = ${two(CellData.LIFEPO4.b)} Å，c = ${two(CellData.LIFEPO4.c)} Å（橄榄石型，和镁橄榄石 Mg₂SiO₄ 是同一种结构：Li 和 Fe 各占 Mg 的一种位置，P 占 Si 的位置）。PO₄ 四面体（P–O ${each(cell.lengths("P", "O"), true)}）互不相连。Fe²⁺ 和 Li⁺ 周围都是 6 个 O，成八面体（Fe–O 2.06–2.25 Å，Li–O 2.09–2.19 Å）。Li⁺ 沿 b 方向排成一列列，相邻两个相距 ${two(CellData.LIFEPO4.b / 2f)} Å。一个晶胞含 4 个 Li、4 个 Fe、4 个 P 和 16 个 O。",
                        "An orthorhombic cell: a = ${two(CellData.LIFEPO4.a)} Å, b = ${two(CellData.LIFEPO4.b)} Å, c = ${two(CellData.LIFEPO4.c)} Å (the olivine type, the structure of forsterite Mg₂SiO₄ with Li and Fe each on one of the two kinds of Mg place and P in place of Si). The PO₄ tetrahedra (P–O ${each(cell.lengths("P", "O"), false)}) are separate from one another. Fe²⁺ and Li⁺ each have six O around them, an octahedron (Fe–O 2.06–2.25 Å, Li–O 2.09–2.19 Å). The Li⁺ lie in rows along b, ${two(CellData.LIFEPO4.b / 2f)} Å apart. One cell holds 4 Li, 4 Fe, 4 P and 16 O.",
                    )
                },
                note(
                    L10n(
                        "充电时 Li⁺ 顺着 b 方向离开晶体，Fe²⁺ 变成 Fe³⁺，剩下 FePO₄，骨架基本不变；放电时反过来。1997 年古迪纳夫小组提出用它做锂离子电池的正极：不含钴，便宜，也更耐热。",
                        "On charging the Li⁺ leave the crystal along b and Fe²⁺ becomes Fe³⁺; what is left is FePO₄ with the framework nearly unchanged. On discharge the reverse happens. Goodenough's group proposed it as a positive electrode for lithium-ion batteries in 1997: no cobalt, cheap, and more stable when hot.",
                    ),
                    ONLY_GROUPS,
                ),
                src(cod("Streltsov et al.", 1993, 2100916), cod("Janssen et al.", 2013, 4001847), L10n("Padhi, Nanjundaswamy & Goodenough, J. Electrochem. Soc. 144, 1188（1997）", "Padhi, Nanjundaswamy & Goodenough, J. Electrochem. Soc. 144, 1188 (1997)")),
                whole = listOf(Stick("O", "P", 0f, 1.65f), Stick("P", "O", 0f, 1.65f)),
            ),
            latticeEntry(
                "h3s", L10n("高压下的 H₃S 晶胞", "H₃S unit cell under pressure"), "H3S", cubic(H3S_EDGE),
                listOf(Site("S", 0f, 0f, 0f), Site("S", 0.5f, 0.5f, 0.5f), Site("H", 0.5f, 0f, 0f), Site("H", 0f, 0.5f, 0f), Site("H", 0f, 0f, 0.5f), Site("H", 0f, 0.5f, 0.5f), Site("H", 0.5f, 0f, 0.5f), Site("H", 0.5f, 0.5f, 0f)),
                listOf(Stick("S", "H", 1.4f, 1.7f)),
                { cell ->
                    L10n(
                        "立方晶胞：约 150 GPa（150 万个大气压）下边长 ${two(H3S_EDGE)} Å。S 在顶点和体心（体心立方）。H 在棱的中点和面心：每个 H 正好在沿棱方向相隔一个边长的两个 S 中间，S–H ${each(cell.lengths("S", "H"), true)}。每个 S 周围 6 个 H，每个 H 连 2 个 S，已经分不出一个个分子了。一个晶胞含 2 个 S 和 6 个 H。",
                        "A cubic cell of edge ${two(H3S_EDGE)} Å at about 150 GPa (1.5 million atmospheres). S is at the corners and the body centre (body-centred cubic). H is at the middle of each edge and each face: every H lies exactly half-way between two S that are one cell edge apart, S–H ${each(cell.lengths("S", "H"), false)}. Each S has six H around it and each H is joined to two S; no separate molecules are left. One cell holds 2 S and 6 H.",
                    )
                },
                note(
                    L10n(
                        "硫化氢 H₂S 在这样的压强下不再是原来的分子；一般认为 203 K 的超导来自这种 H₃S。X 射线只能定出 S 的位置，氢太轻，看不见：图里 H 的位置来自理论预测，并且按计算，压强低一些时 H 会略偏向两个 S 中的一个。",
                        "At such pressures hydrogen sulfide H₂S is no longer the molecule it was; the superconductivity at 203 K is generally attributed to this H₃S. X-rays locate only the S atoms, hydrogen being too light to see: the H positions drawn here are the predicted ones, and by calculation the H sits slightly nearer one of its two S at somewhat lower pressure.",
                    ),
                    PART,
                ),
                L10n(
                    "晶胞边长（S 的位置）：Einaga 等，Nature Physics（2016），X 射线衍射，数值读自 arXiv:1509.03156；H 的位置：Duan 等，Sci. Rep. 4, 6968（2014）的理论预测；超导：Drozdov 等，Nature 525, 73（2015）",
                    "Cell edge (S positions): Einaga et al., Nature Physics (2016), X-ray diffraction, value read from arXiv:1509.03156; H positions: predicted by Duan et al., Sci. Rep. 4, 6968 (2014); superconductivity: Drozdov et al., Nature 525, 73 (2015)",
                ),
            ),
        )

    private val ENTRIES: List<Entry> =
        listOf(
            entry(
                "nacl", L10n("氯化钠晶胞", "Sodium chloride unit cell"), "NaCl", rockSalt("Na", "Cl", 5.640f), 2.820f,
                L10n("立方晶胞，边长 5.64 Å。每个 Na⁺ 周围最近的是 6 个 Cl⁻（上下、左右、前后），每个 Cl⁻ 周围也是 6 个 Na⁺：配位数都是 6。一个晶胞平均含 4 个 Na⁺ 和 4 个 Cl⁻。", "A cubic cell of edge 5.64 Å. Each Na⁺ has six Cl⁻ nearest to it (above and below, left and right, front and back) and each Cl⁻ has six Na⁺: both coordination numbers are 6. One cell holds on average 4 Na⁺ and 4 Cl⁻."),
                L10n("晶体里没有单个的「NaCl 分子」，化学式只表示离子的个数比是 1:1。熔点 801 ℃；熔化或溶于水后离子能自由移动，所以能导电。连线只表示相邻的离子，不是共价键。", "The crystal contains no separate NaCl molecules: the formula only gives the 1:1 ratio of ions. It melts at 801 °C; molten or dissolved, its ions move freely and it conducts. The sticks only mark neighbouring ions; they are not covalent bonds."),
                src(S_IONIC, S_CELL),
            ),
            entry(
                "cscl", L10n("氯化铯晶胞", "Caesium chloride unit cell"), "CsCl", caesiumChloride(4.123f), 3.571f,
                L10n("立方晶胞，边长 4.12 Å。Cs⁺ 在立方体中心，8 个顶点是 Cl⁻：配位数都是 8。一个晶胞平均含 1 个 Cs⁺ 和 1 个 Cl⁻。", "A cubic cell of edge 4.12 Å with Cs⁺ at the centre and Cl⁻ at the eight corners: both coordination numbers are 8. One cell holds on average one Cs⁺ and one Cl⁻."),
                L10n("同样是 1:1 的离子晶体，氯化铯和氯化钠的结构却不同：Cs⁺ 比 Na⁺ 大得多，周围容得下 8 个 Cl⁻。", "Also a 1:1 ionic crystal, yet built differently from sodium chloride: Cs⁺ is much larger than Na⁺ and has room for eight Cl⁻ around it."),
                src(S_IONIC, S_CELL),
            ),
            entry(
                "zns", L10n("闪锌矿（硫化锌）晶胞", "Zinc blende (zinc sulfide) unit cell"), "ZnS", zincBlende("Zn", "S", 5.409f), 2.342f,
                L10n("立方晶胞，边长 5.41 Å。S 在顶点和面心，Zn 占一半的四面体空隙；每个 Zn 连 4 个 S，每个 S 也连 4 个 Zn（配位数 4）。把两种原子都换成碳，就是金刚石的结构。", "A cubic cell of edge 5.41 Å. S sits at the corners and face centres and Zn fills half of the tetrahedral holes; each Zn is joined to four S and each S to four Zn (coordination number 4). Replace both kinds of atom by carbon and this is the structure of diamond."),
                L10n("闪锌矿是锌最主要的矿石。砷化镓和立方碳化硅这些半导体也是这种结构。", "Zinc blende is the chief ore of zinc. Semiconductors such as gallium arsenide and cubic silicon carbide have this structure too."),
                src(S_WELLS, S_CELL),
            ),
            entry(
                "caf2", L10n("萤石（氟化钙）晶胞", "Fluorite (calcium fluoride) unit cell"), "CaF2", fluorite("Ca", "F", 5.463f), 2.365f,
                L10n("立方晶胞，边长 5.46 Å。Ca²⁺ 在顶点和面心，F⁻ 填满全部 8 个四面体空隙：每个 Ca²⁺ 周围 8 个 F⁻，每个 F⁻ 周围 4 个 Ca²⁺。一个晶胞平均含 4 个 Ca²⁺ 和 8 个 F⁻。", "A cubic cell of edge 5.46 Å. Ca²⁺ sits at the corners and face centres and F⁻ fills all eight tetrahedral holes: each Ca²⁺ has eight F⁻ around it and each F⁻ has four Ca²⁺. One cell holds on average 4 Ca²⁺ and 8 F⁻."),
                L10n("配位数之比 8:4，正好是离子个数比 1:2 倒过来。核燃料二氧化铀（UO₂）也是这种结构。", "The coordination numbers 8:4 are the ion ratio 1:2 turned round. The nuclear fuel uranium dioxide (UO₂) has this structure as well."),
                src(S_IONIC, S_CELL),
            ),
            entry(
                "perovskite", L10n("钙钛矿型晶胞（CsPbI₃）", "Perovskite unit cell (CsPbI₃)"), "CsPbI3", perovskite("Cs", "Pb", "I", 6.289f), 3.145f,
                L10n("立方晶胞（高温相），边长约 6.29 Å。Pb²⁺ 在中心，6 个面心是 I⁻，围成一个八面体；8 个顶点是 Cs⁺。相邻晶胞的八面体共用顶点，连成骨架。", "A cubic cell (the high-temperature phase) of edge about 6.29 Å. Pb²⁺ is at the centre, I⁻ at the six face centres forming an octahedron round it, and Cs⁺ at the eight corners. The octahedra of neighbouring cells share corners to make the framework."),
                L10n("通式 ABX₃ 的这类结构叫钙钛矿型，名字来自矿物钙钛矿 CaTiO₃。把 Cs⁺ 换成甲胺离子，就是最早用在太阳能电池里的那种材料。CsPbI₃ 这种黑色的立方相在室温下不稳定，会慢慢变成不吸光的黄色相：这正是钙钛矿电池要解决的稳定性问题。", "Structures of the general formula ABX₃ are called perovskites after the mineral perovskite, CaTiO₃. With methylammonium in place of Cs⁺ this is the material first used in solar cells. This black cubic phase of CsPbI₃ is unstable at room temperature and slowly turns into a yellow phase that does not absorb light: exactly the stability problem perovskite cells have to solve."),
                src(S_WELLS, S_CSPBI3),
            ),
            entry(
                "dryice", L10n("干冰晶胞", "Dry ice unit cell"), "CO2", dryIce(5.624f), 1.154f,
                L10n("立方晶胞，边长 5.62 Å。CO₂ 分子在顶点和面心，分子的轴分别沿着立方体的四条体对角线方向。每个分子周围最近的有 12 个分子。", "A cubic cell of edge 5.62 Å. CO₂ molecules sit at the corners and face centres with their axes along the four body diagonals of the cube. Each molecule has twelve nearest neighbours."),
                L10n("分子之间只有微弱的范德华力，所以干冰很软，−78.5 ℃ 就直接升华成气体。分子里面的 C=O 键却很牢：升华时分子本身不变。", "Only weak van der Waals forces hold the molecules together, so dry ice is soft and sublimes straight to gas at −78.5 °C. The C=O bonds inside each molecule are strong: the molecules themselves do not change when it sublimes."),
                src(S_MOLECULAR, S_DRYICE),
            ),
            entry(
                "cu_fcc", L10n("铜晶胞（面心立方）", "Copper unit cell (face-centred cubic)"), "Cu", faceCentred("Cu", 3.615f), 2.556f,
                L10n("面心立方晶胞，边长 3.61 Å：8 个顶点和 6 个面的中心各有一个原子。每个原子周围最近的有 12 个原子，是球最紧密的堆法之一，空间利用率 74%。", "A face-centred cubic cell of edge 3.61 Å, with an atom at each of the eight corners and the six face centres. Every atom has twelve nearest neighbours: one of the closest ways of packing spheres, filling 74% of space."),
                L10n("金、银、铝、镍也是这种结构。原子层之间容易滑动，所以这些金属延展性好。连线只表示最近的邻居，不是共价键：金属里的价电子是所有原子共用的。", "Gold, silver, aluminium and nickel have this structure too. Layers of atoms slide over each other easily, which makes these metals ductile. The sticks only mark nearest neighbours and are not covalent bonds: in a metal the valence electrons are shared by all the atoms."),
                src(S_IONIC, S_CELL),
            ),
            entry(
                "fe_bcc", L10n("铁晶胞（体心立方）", "Iron unit cell (body-centred cubic)"), "Fe", bodyCentred("Fe", 2.866f), 2.482f,
                L10n("体心立方晶胞，边长 2.87 Å：8 个顶点加立方体中心一个原子。每个原子周围最近的有 8 个原子，空间利用率 68%。", "A body-centred cubic cell of edge 2.87 Å: eight corners and one atom at the centre of the cube. Every atom has eight nearest neighbours, filling 68% of space."),
                L10n("这是常温下的铁（α-铁）。加热到 912 ℃ 会变成面心立方的 γ-铁，能溶进更多的碳：钢的淬火靠的就是这个转变。钠、钾、钨也是体心立方。", "This is iron at room temperature (α-iron). Heated to 912 °C it becomes face-centred cubic γ-iron, which dissolves more carbon: the hardening of steel depends on this change. Sodium, potassium and tungsten are body-centred cubic as well."),
                src(S_IONIC, S_CELL),
            ),
            entry(
                "mg_hcp", L10n("镁的晶体（六方最密堆积）", "Magnesium crystal (hexagonal close packing)"), "Mg", hexagonal("Mg", 3.209f, 5.211f), 3.203f,
                L10n("原子一层层按 ABAB… 的方式叠起来：a = 3.21 Å，c = 5.21 Å。每个原子周围最近的有 12 个原子，空间利用率 74%，和面心立方一样紧密。", "Layers of atoms stacked ABAB…, with a = 3.21 Å and c = 5.21 Å. Every atom has twelve nearest neighbours and 74% of space is filled, as close as in the face-centred cubic packing."),
                L10n("锌、钛、钴也是这种结构。能滑动的方向比面心立方少，所以镁不如铝容易加工。连线只表示最近的邻居。", "Zinc, titanium and cobalt have this structure too. It has fewer directions of easy slip than the face-centred cubic packing, so magnesium is harder to work than aluminium. The sticks only mark nearest neighbours."),
                src(S_IONIC, S_CELL),
            ),
        ) + MORE + LATTICES + MEASURED

    val ALL: List<Molecule> = ENTRIES.map { it.molecule }

    /** The kinds of stick of the cells drawn from atom positions (v1.75.0), by id; the older cells have one stick length, [NEAREST]. */
    val STICKS: Map<String, List<Stick>> = ENTRIES.filter { it.sticks.isNotEmpty() }.associate { it.molecule.id to it.sticks }

    /** The atoms of one cell of those cells, by element. */
    val CONTENT: Map<String, Map<String, Int>> = ENTRIES.filter { it.content.isNotEmpty() }.associate { it.molecule.id to it.content }

    /** Nearest-neighbour distance (Å) of each structure, by id: every stick is this long. */
    val NEAREST: Map<String, Float> = ENTRIES.associate { it.molecule.id to it.nearest }
}
