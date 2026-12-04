package com.example.elementspace.p7c3a91e4.data.repository

import com.example.elementspace.p7c3a91e4.domain.model.L10n
import com.example.elementspace.p7c3a91e4.domain.model.MolAtom
import com.example.elementspace.p7c3a91e4.domain.model.MolBond
import com.example.elementspace.p7c3a91e4.domain.model.Molecule
import com.example.elementspace.p7c3a91e4.domain.model.Skeleton
import com.example.elementspace.p7c3a91e4.domain.model.Vec3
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

    private fun rockSalt(a: Float) =
        Cell().apply {
            for (i in 0..2) for (j in 0..2) for (k in 0..2) add(if ((i + j + k) % 2 == 0) "Na" else "Cl", i * a / 2f, j * a / 2f, k * a / 2f)
            join("Na", "Cl", a / 2f)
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

    private fun zincBlende(a: Float) =
        Cell().apply {
            fcc(a).forEach { add("S", it.x, it.y, it.z) }
            HALF_TETRAHEDRAL.forEach { add("Zn", it.x * a, it.y * a, it.z * a) }
            join("Zn", "S", a * sqrt(3f) / 4f)
            cube(a)
        }.centred()

    private fun fluorite(a: Float) =
        Cell().apply {
            fcc(a).forEach { add("Ca", it.x, it.y, it.z) }
            for (i in listOf(0.25f, 0.75f)) for (j in listOf(0.25f, 0.75f)) for (k in listOf(0.25f, 0.75f)) add("F", i * a, j * a, k * a)
            join("Ca", "F", a * sqrt(3f) / 4f)
            cube(a)
        }.centred()

    private fun perovskite(a: Float) =
        Cell().apply {
            for (i in 0..1) for (j in 0..1) for (k in 0..1) add("Cs", i * a, j * a, k * a)
            add("Pb", a / 2f, a / 2f, a / 2f)
            listOf(Vec3(0f, 0.5f, 0.5f), Vec3(1f, 0.5f, 0.5f), Vec3(0.5f, 0f, 0.5f), Vec3(0.5f, 1f, 0.5f), Vec3(0.5f, 0.5f, 0f), Vec3(0.5f, 0.5f, 1f)).forEach { add("I", it.x * a, it.y * a, it.z * a) }
            join("Pb", "I", a / 2f)
            cube(a)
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

    private fun entry(id: String, name: L10n, formula: String, cell: Cell, nearest: Float, geometry: L10n, property: L10n, source: L10n) =
        Entry(
            Molecule(
                id = id, name = name, formula = formula, condensed = formula, structural = null, skeleton = Skeleton.CRYSTAL,
                atoms = cell.atoms.toList(), bonds = cell.bonds.toList(), geometry = geometry, group = null, property = property, source = source, outline = cell.outline.toList(),
            ),
            nearest,
        )

    private val ENTRIES: List<Entry> =
        listOf(
            entry(
                "nacl", L10n("氯化钠晶胞", "Sodium chloride unit cell"), "NaCl", rockSalt(5.640f), 2.820f,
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
                "zns", L10n("闪锌矿（硫化锌）晶胞", "Zinc blende (zinc sulfide) unit cell"), "ZnS", zincBlende(5.409f), 2.342f,
                L10n("立方晶胞，边长 5.41 Å。S 在顶点和面心，Zn 占一半的四面体空隙；每个 Zn 连 4 个 S，每个 S 也连 4 个 Zn（配位数 4）。把两种原子都换成碳，就是金刚石的结构。", "A cubic cell of edge 5.41 Å. S sits at the corners and face centres and Zn fills half of the tetrahedral holes; each Zn is joined to four S and each S to four Zn (coordination number 4). Replace both kinds of atom by carbon and this is the structure of diamond."),
                L10n("闪锌矿是锌最主要的矿石。砷化镓和立方碳化硅这些半导体也是这种结构。", "Zinc blende is the chief ore of zinc. Semiconductors such as gallium arsenide and cubic silicon carbide have this structure too."),
                src(S_WELLS, S_CELL),
            ),
            entry(
                "caf2", L10n("萤石（氟化钙）晶胞", "Fluorite (calcium fluoride) unit cell"), "CaF2", fluorite(5.463f), 2.365f,
                L10n("立方晶胞，边长 5.46 Å。Ca²⁺ 在顶点和面心，F⁻ 填满全部 8 个四面体空隙：每个 Ca²⁺ 周围 8 个 F⁻，每个 F⁻ 周围 4 个 Ca²⁺。一个晶胞平均含 4 个 Ca²⁺ 和 8 个 F⁻。", "A cubic cell of edge 5.46 Å. Ca²⁺ sits at the corners and face centres and F⁻ fills all eight tetrahedral holes: each Ca²⁺ has eight F⁻ around it and each F⁻ has four Ca²⁺. One cell holds on average 4 Ca²⁺ and 8 F⁻."),
                L10n("配位数之比 8:4，正好是离子个数比 1:2 倒过来。核燃料二氧化铀（UO₂）也是这种结构。", "The coordination numbers 8:4 are the ion ratio 1:2 turned round. The nuclear fuel uranium dioxide (UO₂) has this structure as well."),
                src(S_IONIC, S_CELL),
            ),
            entry(
                "perovskite", L10n("钙钛矿型晶胞（CsPbI₃）", "Perovskite unit cell (CsPbI₃)"), "CsPbI3", perovskite(6.289f), 3.145f,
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
        )

    val ALL: List<Molecule> = ENTRIES.map { it.molecule }

    /** Nearest-neighbour distance (Å) of each structure, by id: every stick is this long. */
    val NEAREST: Map<String, Float> = ENTRIES.associate { it.molecule.id to it.nearest }
}
