package com.example.elementspace.p7c3a91e4.data.repository

import com.example.elementspace.p7c3a91e4.domain.model.L10n
import com.example.elementspace.p7c3a91e4.domain.model.MolAtom
import com.example.elementspace.p7c3a91e4.domain.model.MolBond
import com.example.elementspace.p7c3a91e4.domain.model.Molecule
import com.example.elementspace.p7c3a91e4.domain.model.Skeleton
import com.example.elementspace.p7c3a91e4.domain.model.Vec3

/**
 * The common oxoacids as molecules (v1.33.0): sulfuric, sulfurous, nitric, phosphoric, carbonic and
 * hypochlorous acid. Geometry is GENERATED into OxoacidGeometry.kt by `python3 tools/pubchem_molecules.py
 * acids` (PubChem's computed conformer, MMFF94: bond lengths are computed values, a few per cent off
 * the measured ones). The cards are written by hand: what the acid does from the PEP textbooks, and the
 * rule that links structure to strength (the more oxygens without hydrogen, the stronger the acid:
 * Pauling's rules, Greenwood & Earnshaw ch. 3). The –OH groups are marked: their hydrogens are the ones
 * that ionise. Perchloric and nitrous acid are left out (no usable computed structure).
 */
object Oxoacids {
    private fun pep(zh: String, en: String) = L10n("人教版高中化学 $zh", "PEP High-school Chemistry, $en")

    private val RULE = L10n("酸性和结构的关系：Greenwood & Earnshaw《元素化学》第 3 章（鲍林规则）", "Structure and strength: Greenwood & Earnshaw, Chemistry of the Elements, ch. 3 (Pauling's rules)")
    // Short: it is also printed in 3D next to the molecule.
    private val HYDROXYL = L10n("能电离的 —OH", "Ionisable –OH")

    private fun build(id: String, name: L10n, formula: String, written: String, geometry: L10n, property: L10n, book: L10n): Molecule {
        val shape = OxoacidGeometry.SHAPES.getValue(id)
        val raw = shape.atoms.split(";").map { it.split(" ") }
        val bonds = shape.bonds.split(";").map { it.split("-").map(String::toInt) }.map { MolBond(it[0], it[1], it[2]) }
        val symbols = raw.map { it[0] }
        // An –OH group: every H and the O it is bonded to.
        val marked = bonds.filter { symbols[it.a] == "H" || symbols[it.b] == "H" }.flatMap { listOf(it.a, it.b) }.toSet()
        return Molecule(
            id = id, name = name, formula = formula, condensed = written, structural = null, skeleton = Skeleton.INORGANIC,
            atoms = raw.mapIndexed { i, a -> MolAtom(a[0], Vec3(a[1].toFloat(), a[2].toFloat(), a[3].toFloat()), group = i in marked) },
            bonds = bonds, geometry = geometry, group = HYDROXYL, property = property,
            source = L10n("${book.zh}；${RULE.zh}；3D 结构：PubChem CID ${shape.cid}（MMFF94 计算构象）", "${book.en}; ${RULE.en}; 3D structure: PubChem CID ${shape.cid} (MMFF94 computed conformer)"),
        )
    }

    val ALL: List<Molecule> by lazy {
        listOf(
            build(
                "h2so4", L10n("硫酸", "Sulfuric acid"), "H2SO4", "(HO)2SO2",
                L10n("硫在中心，4 个氧围成一个四面体：其中两个氧各连着一个氢（—OH），另外两个氧只和硫相连。", "Sulfur at the centre of a tetrahedron of four oxygens: two of them carry a hydrogen (–OH), the other two are bonded to sulfur only."),
                L10n("两个 —OH 上的氢都能电离，是二元酸。不带氢的氧有 2 个，它们把电子从 —OH 上拉走，氢就容易离开，所以是强酸。浓硫酸还能吸水、使有机物脱水炭化、在加热时氧化铜和碳。", "Both –OH hydrogens can ionise: a diprotic acid. Two oxygens carry no hydrogen; they pull electrons away from the –OH groups so the hydrogens leave easily, which makes it a strong acid. The concentrated acid also absorbs water, chars organic matter by dehydrating it and, when hot, oxidises copper and carbon."),
                pep("必修第二册 第五章第一节「硫及其化合物」", "Book 2, Ch. 5 §1 (Sulfur and its compounds)"),
            ),
            build(
                "h2so3", L10n("亚硫酸", "Sulfurous acid"), "H2SO3", "(HO)2SO",
                L10n("硫连着 3 个氧（两个 —OH，一个只连硫），硫上还有一对孤电子对，所以不是平面，是三角锥形。", "Sulfur is bonded to three oxygens (two –OH, one bonded to sulfur only) and keeps a lone pair, so the molecule is not flat but a pyramid."),
                L10n("二氧化硫溶于水生成，只存在于溶液里，受热又分解成 SO₂ 和水。不带氢的氧只有 1 个，比硫酸少一个，酸性也弱得多（中强酸）。在空气里会慢慢被氧化成硫酸：这是酸雨的来源之一。", "Formed when sulfur dioxide dissolves in water; it exists only in solution and breaks down again to SO₂ and water on heating. It has only one oxygen without hydrogen, one fewer than sulfuric acid, and is much weaker (moderately weak). Air slowly oxidises it to sulfuric acid: one source of acid rain."),
                pep("必修第二册 第五章第一节「硫及其化合物」", "Book 2, Ch. 5 §1 (Sulfur and its compounds)"),
            ),
            build(
                "hno3", L10n("硝酸", "Nitric acid"), "HNO3", "HONO2",
                L10n("氮在中心，3 个氧在同一平面围成三角形，其中一个氧带着氢。另外两个 N—O 键一样长：图上画成一个双键、一个单键只是一种写法。", "Nitrogen at the centre with three oxygens round it in one plane, one of them carrying the hydrogen. The other two N–O bonds are the same length: drawing one double and one single is only a way of writing it."),
                L10n("一元强酸（不带氢的氧有 2 个）。氧化性很强：能溶解铜、银，和金属反应一般不放出氢气，而是生成氮的氧化物。见光或受热分解出 NO₂，所以久置发黄，要装在棕色瓶里。", "A strong monoprotic acid (two oxygens without hydrogen). Strongly oxidising: it dissolves copper and silver, and with metals it gives oxides of nitrogen, not hydrogen. Light or heat breaks it down to NO₂, which turns old acid yellow; it is kept in brown bottles."),
                pep("必修第二册 第五章第二节「氮及其化合物」", "Book 2, Ch. 5 §2 (Nitrogen and its compounds)"),
            ),
            build(
                "h3po4", L10n("磷酸", "Phosphoric acid"), "H3PO4", "(HO)3PO",
                L10n("磷在中心，4 个氧围成四面体：3 个是 —OH，1 个只和磷相连。", "Phosphorus at the centre of a tetrahedron of four oxygens: three are –OH and one is bonded to phosphorus only."),
                L10n("3 个氢都能电离，是三元酸，一步比一步难。不带氢的氧只有 1 个，是中强酸。它不挥发、不容易被还原；可乐的酸味来自它，也是制磷肥的原料。", "All three hydrogens can ionise, each less readily than the last: a triprotic acid. With one oxygen without hydrogen it is moderately strong. It is not volatile and not easily reduced; it gives cola its tang and is the starting material for phosphate fertilisers."),
                L10n("Greenwood & Earnshaw《元素化学》第 12 章（磷）", "Greenwood & Earnshaw, Chemistry of the Elements, ch. 12 (Phosphorus)"),
            ),
            build(
                "h2co3", L10n("碳酸", "Carbonic acid"), "H2CO3", "(HO)2CO",
                L10n("碳在中心，3 个氧在同一平面围成三角形：两个 —OH，一个 C=O。", "Carbon at the centre with three oxygens round it in one plane: two –OH and one C=O."),
                L10n("二氧化碳溶于水生成的二元弱酸，很不稳定，稍一加热就分解成 CO₂ 和水：汽水开盖冒泡就是它在分解。雨水因为溶了 CO₂，pH 约 5.6。", "The weak diprotic acid formed when carbon dioxide dissolves in water. It is very unstable and breaks down to CO₂ and water on slight warming: the fizz of an opened drink. Rain has a pH of about 5.6 because of dissolved CO₂."),
                L10n("人教版九年级上册（2012）第六单元「碳和碳的氧化物」", "PEP Chemistry Grade 9 (2012) Vol. 1, Unit 6 (Carbon and its oxides)"),
            ),
            build(
                "hclo", L10n("次氯酸", "Hypochlorous acid"), "HClO", "HOCl",
                L10n("氧在中间，一边是氢、一边是氯，折线形。注意氢连在氧上，不是连在氯上。", "Oxygen in the middle with hydrogen on one side and chlorine on the other: bent. Note that the hydrogen is on oxygen, not on chlorine."),
                L10n("氯气溶于水生成。没有不带氢的氧，是很弱的酸，比碳酸还弱。但氧化性很强，能杀菌、使有色物质褪色：氯水和漂白液的漂白作用来自它。见光分解成盐酸和氧气。", "Formed when chlorine dissolves in water. With no oxygen free of hydrogen it is a very weak acid, weaker than carbonic acid. But it is strongly oxidising: it kills bacteria and bleaches dyes, and is what makes chlorine water and bleach work. Light breaks it down to hydrochloric acid and oxygen."),
                pep("必修第一册 第二章第二节「氯及其化合物」", "Book 1, Ch. 2 §2 (Chlorine and its compounds)"),
            ),
        )
    }
}
