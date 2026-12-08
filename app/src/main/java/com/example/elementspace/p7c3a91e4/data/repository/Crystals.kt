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

    private class Entry(val molecule: Molecule, val nearest: Float)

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
        ) + MORE

    val ALL: List<Molecule> = ENTRIES.map { it.molecule }

    /** Nearest-neighbour distance (Å) of each structure, by id: every stick is this long. */
    val NEAREST: Map<String, Float> = ENTRIES.associate { it.molecule.id to it.nearest }
}
