package com.example.elementspace.p7c3a91e4.data.repository

import com.example.elementspace.p7c3a91e4.domain.model.Compound
import com.example.elementspace.p7c3a91e4.domain.model.CompoundKind
import com.example.elementspace.p7c3a91e4.domain.model.L10n
import com.example.elementspace.p7c3a91e4.domain.usecase.ChemicalFormula

/**
 * What two elements make together (v1.19.0, 碰一碰): binary compounds and well-known alloys, each with
 * one line on what it is and where it is met, and its source. School compounds cite the PEP (人教版)
 * textbook section; the others cite the chapter of Greenwood & Earnshaw, Chemistry of the Elements.
 *
 * This is a list of what exists, not of what forms when the two simple substances meet: many of these
 * are made by other routes (the card says so).
 */
object Compounds {
    private fun pep(zh: String, en: String) = L10n("人教版$zh", "PEP $en")

    private val J_WATER = pep("九年级上册 第四单元「自然界的水」", "Chemistry Grade 9 Vol. 1, Unit 4 (Water)")
    private val J_O2 = pep("九年级上册 第二单元「我们周围的空气」", "Chemistry Grade 9 Vol. 1, Unit 2 (The air around us)")
    private val J_CARBON = pep("九年级上册 第六单元「碳和碳的氧化物」", "Chemistry Grade 9 Vol. 1, Unit 6 (Carbon and its oxides)")
    private val J_FUEL = pep("九年级上册 第七单元「燃料及其利用」", "Chemistry Grade 9 Vol. 1, Unit 7 (Fuels)")
    private val J_METAL = pep("九年级下册 第八单元「金属和金属材料」", "Chemistry Grade 9 Vol. 2, Unit 8 (Metals and metallic materials)")
    private val J_ACID = pep("九年级下册 第十单元「酸和碱」", "Chemistry Grade 9 Vol. 2, Unit 10 (Acids and bases)")
    private val J_SALT = pep("九年级下册 第十一单元「盐 化肥」", "Chemistry Grade 9 Vol. 2, Unit 11 (Salts and fertilisers)")
    private val H_NA = pep("高中化学 必修第一册 第二章第一节「钠及其化合物」", "High-school Chemistry Book 1, Ch. 2 §1 (Sodium and its compounds)")
    private val H_CL = pep("高中化学 必修第一册 第二章第二节「氯及其化合物」", "High-school Chemistry Book 1, Ch. 2 §2 (Chlorine and its compounds)")
    private val H_FE = pep("高中化学 必修第一册 第三章第一节「铁及其化合物」", "High-school Chemistry Book 1, Ch. 3 §1 (Iron and its compounds)")
    private val H_ALLOY = pep("高中化学 必修第一册 第三章第二节「金属材料」", "High-school Chemistry Book 1, Ch. 3 §2 (Metallic materials)")
    private val H_PERIODIC = pep("高中化学 必修第一册 第四章第一节「原子结构与元素周期表」", "High-school Chemistry Book 1, Ch. 4 §1 (Atomic structure and the periodic table)")
    private val H_BOND = pep("高中化学 必修第一册 第四章第三节「化学键」", "High-school Chemistry Book 1, Ch. 4 §3 (Chemical bonds)")
    private val H_S = pep("高中化学 必修第二册 第五章第一节「硫及其化合物」", "High-school Chemistry Book 2, Ch. 5 §1 (Sulfur and its compounds)")
    private val H_N = pep("高中化学 必修第二册 第五章第二节「氮及其化合物」", "High-school Chemistry Book 2, Ch. 5 §2 (Nitrogen and its compounds)")
    private val H_SI = pep("高中化学 必修第二册 第五章第三节「无机非金属材料」", "High-school Chemistry Book 2, Ch. 5 §3 (Inorganic non-metallic materials)")
    private val H_ORG = pep("高中化学 必修第二册 第七章「有机化合物」", "High-school Chemistry Book 2, Ch. 7 (Organic compounds)")
    private val H_RES = pep("高中化学 必修第二册 第八章第一节「自然资源的开发利用」", "High-school Chemistry Book 2, Ch. 8 §1 (Using natural resources)")
    private val X_SHAPE = pep("高中化学 选择性必修2 第二章第二节「分子的空间结构」", "Structure of Matter, Ch. 2 §2 (Molecular shapes)")
    private val X_COVALENT = pep("高中化学 选择性必修2 第三章第二节「分子晶体与共价晶体」", "Structure of Matter, Ch. 3 §2 (Molecular and covalent crystals)")
    private val X_IONIC = pep("高中化学 选择性必修2 第三章第三节「金属晶体与离子晶体」", "Structure of Matter, Ch. 3 §3 (Metallic and ionic crystals)")

    /** Greenwood & Earnshaw, Chemistry of the Elements, 2nd ed. (1997), by chapter. */
    private fun ge(chapter: Int, zh: String, en: String) =
        L10n("Greenwood & Earnshaw《元素化学》第 2 版 第 $chapter 章「$zh」", "Greenwood & Earnshaw, Chemistry of the Elements, 2nd ed., Ch. $chapter ($en)")

    private val G_H = ge(3, "氢", "Hydrogen")
    private val G_ALKALI = ge(4, "锂、钠、钾、铷、铯、钫", "Li, Na, K, Rb, Cs, Fr")
    private val G_ALKALINE = ge(5, "铍、镁、钙、锶、钡、镭", "Be, Mg, Ca, Sr, Ba, Ra")
    private val G_B = ge(6, "硼", "Boron")
    private val G_AL = ge(7, "铝、镓、铟、铊", "Al, Ga, In, Tl")
    private val G_C = ge(8, "碳", "Carbon")
    private val G_SI = ge(9, "硅", "Silicon")
    private val G_SN = ge(10, "锗、锡、铅", "Ge, Sn, Pb")
    private val G_N = ge(11, "氮", "Nitrogen")
    private val G_P = ge(12, "磷", "Phosphorus")
    private val G_S = ge(15, "硫", "Sulfur")
    private val G_SE = ge(16, "硒、碲、钋", "Se, Te, Po")
    private val G_HAL = ge(17, "卤素", "The halogens")
    private val G_NOBLE = ge(18, "稀有气体", "The noble gases")
    private val G_LA = ge(20, "钪、钇、镧、锕", "Sc, Y, La, Ac")
    private val G_TI = ge(21, "钛、锆、铪", "Ti, Zr, Hf")
    private val G_V = ge(22, "钒、铌、钽", "V, Nb, Ta")
    private val G_CR = ge(23, "铬、钼、钨", "Cr, Mo, W")
    private val G_MN = ge(24, "锰、锝、铼", "Mn, Tc, Re")
    private val G_FE = ge(25, "铁、钌、锇", "Fe, Ru, Os")
    private val G_CO = ge(26, "钴、铑、铱", "Co, Rh, Ir")
    private val G_NI = ge(27, "镍、钯、铂", "Ni, Pd, Pt")
    private val G_CU = ge(28, "铜、银、金", "Cu, Ag, Au")
    private val G_ZN = ge(29, "锌、镉、汞", "Zn, Cd, Hg")
    private val G_LN = ge(30, "镧系元素", "The lanthanides")
    private val G_AN = ge(31, "锕系元素", "The actinides")

    private fun both(a: L10n, b: L10n) = L10n("${a.zh}；${b.zh}", "${a.en}; ${b.en}")

    private class Row(val pair: Set<String>, val compound: Compound)

    private fun row(kind: CompoundKind, formula: String, zh: String, en: String, noteZh: String, noteEn: String, source: L10n, molecule: String? = null, crystal: String? = null) =
        Row(ChemicalFormula.count(formula).keys, Compound(formula, L10n(zh, en), kind, L10n(noteZh, noteEn), source, molecule, crystal))

    private fun ionic(formula: String, zh: String, en: String, noteZh: String, noteEn: String, source: L10n, crystal: String? = null) = row(CompoundKind.IONIC, formula, zh, en, noteZh, noteEn, source, crystal = crystal)

    private fun molecular(formula: String, zh: String, en: String, noteZh: String, noteEn: String, source: L10n, molecule: String? = null, crystal: String? = null) =
        row(CompoundKind.MOLECULAR, formula, zh, en, noteZh, noteEn, source, molecule, crystal)

    private fun network(formula: String, zh: String, en: String, noteZh: String, noteEn: String, source: L10n) = row(CompoundKind.NETWORK, formula, zh, en, noteZh, noteEn, source)

    private fun metallic(formula: String, zh: String, en: String, noteZh: String, noteEn: String, source: L10n) = row(CompoundKind.INTERSTITIAL, formula, zh, en, noteZh, noteEn, source)

    private fun intermetallic(formula: String, zh: String, en: String, noteZh: String, noteEn: String, source: L10n) = row(CompoundKind.INTERMETALLIC, formula, zh, en, noteZh, noteEn, source)

    private fun alloy(a: String, b: String, zh: String, en: String, noteZh: String, noteEn: String, source: L10n) =
        Row(setOf(a, b), Compound(null, L10n(zh, en), CompoundKind.ALLOY, L10n(noteZh, noteEn), source))

    private val ROWS: List<Row> =
        listOf(
            // ---- hydrogen ------------------------------------------------------------------------
            molecular("H2O", "水", "Water", "生命离不开的溶剂；氢气燃烧的唯一产物。", "The solvent of life; the only product when hydrogen burns.", J_WATER, "water"),
            molecular("H2O2", "过氧化氢", "Hydrogen peroxide", "水溶液叫双氧水，用于消毒；加二氧化锰就放出氧气。", "Its solution disinfects; add manganese dioxide and it gives off oxygen.", J_O2, "h2o2"),
            molecular("CH4", "甲烷", "Methane", "天然气、沼气的主要成分，最简单的有机物。", "The main part of natural gas and biogas; the simplest organic compound.", J_FUEL, "methane"),
            molecular("C2H6", "乙烷", "Ethane", "两个碳原子以单键相连的烷烃。", "The alkane with two carbons joined by a single bond.", H_ORG, "ethane"),
            molecular("C2H4", "乙烯", "Ethylene", "含碳碳双键；产量用来衡量一个国家的石油化工水平，还能催熟水果。", "Has a C=C double bond; its output measures a country's petrochemical industry, and it ripens fruit.", H_ORG, "ethylene"),
            molecular("C2H2", "乙炔", "Acetylene", "含碳碳三键；氧炔焰温度超过 3000 ℃，用来切割和焊接金属。", "Has a C≡C triple bond; the oxy-acetylene flame passes 3000 °C and cuts and welds metal.", H_ORG, "acetylene"),
            molecular("C6H6", "苯", "Benzene", "六个碳原子连成平面的环，六个碳碳键完全一样。", "Six carbons in a flat ring with six identical carbon–carbon bonds.", H_ORG, "benzene"),
            molecular("NH3", "氨", "Ammonia", "工业上由氮气和氢气合成（哈伯法），是氮肥的源头。", "Made in industry from nitrogen and hydrogen (the Haber process); the source of nitrogen fertilisers.", H_N, "nh3"),
            molecular("N2H4", "肼", "Hydrazine", "无色油状液体，强还原剂；和它的衍生物一起用作火箭燃料。", "A colourless oily liquid and strong reducing agent; it and its derivatives are rocket fuels.", G_N),
            molecular("HF", "氟化氢", "Hydrogen fluoride", "水溶液氢氟酸能腐蚀玻璃，要装在塑料瓶里。", "Its solution, hydrofluoric acid, etches glass and is kept in plastic bottles.", G_HAL, "hf"),
            molecular("HCl", "氯化氢", "Hydrogen chloride", "溶于水就是盐酸；胃酸的主要成分也是盐酸。", "Dissolved in water it is hydrochloric acid, which is also the acid in the stomach.", both(J_ACID, H_CL), "hcl"),
            molecular("HBr", "溴化氢", "Hydrogen bromide", "水溶液氢溴酸是强酸，酸性比盐酸强。", "Its solution, hydrobromic acid, is a strong acid, stronger than hydrochloric acid.", G_HAL, "hbr"),
            molecular("HI", "碘化氢", "Hydrogen iodide", "受热容易分解；水溶液氢碘酸是很强的酸，也是强还原剂。", "Decomposes easily on heating; its solution is a very strong acid and a strong reducing agent.", G_HAL, "hi"),
            molecular("H2S", "硫化氢", "Hydrogen sulfide", "臭鸡蛋气味的剧毒气体，火山气体和腐败的蛋白质里都有。", "A very toxic gas with the smell of rotten eggs, found in volcanic gas and rotting protein.", H_S, "h2s"),
            molecular("PH3", "磷化氢", "Phosphine", "剧毒气体，用作粮仓熏蒸剂。", "A very toxic gas used to fumigate grain stores.", G_P, "ph3"),
            molecular("SiH4", "甲硅烷", "Silane", "在空气中自燃；受热分解出高纯硅，用于芯片和太阳能电池。", "Ignites in air; on heating it deposits pure silicon for chips and solar cells.", G_SI, "sih4"),
            molecular("B2H6", "乙硼烷", "Diborane", "两个硼原子靠两个「氢桥」连在一起：一对电子同时拉住三个原子（三中心两电子键）。", "Its two borons are held by two hydrogen bridges, each a single electron pair shared by three atoms (a three-centre two-electron bond).", G_B),
            ionic("NaH", "氢化钠", "Sodium hydride", "这里氢得到电子变成 H⁻；遇水立刻放出氢气。", "Here hydrogen gains an electron to become H⁻; it releases hydrogen at once in water.", G_H),
            ionic("LiH", "氢化锂", "Lithium hydride", "很轻的储氢材料；1 kg 遇水能放出约 2.8 m³ 氢气。", "A very light hydrogen store: 1 kg gives about 2.8 m³ of hydrogen with water.", G_H),
            ionic("CaH2", "氢化钙", "Calcium hydride", "遇水放出氢气，野外用它制氢，实验室用它干燥溶剂。", "Gives hydrogen with water: a field source of hydrogen and a laboratory drying agent.", G_H),
            // ---- oxides of non-metals --------------------------------------------------------------
            molecular("CO", "一氧化碳", "Carbon monoxide", "燃料不完全燃烧的产物，有毒（煤气中毒）；高炉里用它把铁矿石还原成铁。", "Formed when fuel burns incompletely and toxic; in the blast furnace it reduces iron ore to iron.", J_CARBON, "co"),
            molecular("CO2", "二氧化碳", "Carbon dioxide", "光合作用的原料，也是主要的温室气体；固体叫干冰。", "Raw material of photosynthesis and the main greenhouse gas; the solid is dry ice.", J_CARBON, "co2", crystal = "dryice"),
            molecular("N2O", "一氧化二氮", "Nitrous oxide", "俗称笑气，曾用作麻醉剂。", "\"Laughing gas\", once used as an anaesthetic.", G_N, "n2o"),
            molecular("NO", "一氧化氮", "Nitric oxide", "闪电时氮气和氧气化合的产物；遇空气立刻变成红棕色的 NO₂。", "Formed from nitrogen and oxygen in lightning; turns into red-brown NO₂ at once in air.", H_N, "no"),
            molecular("NO2", "二氧化氮", "Nitrogen dioxide", "红棕色有毒气体；溶于水生成硝酸，是酸雨和光化学烟雾的成因之一。", "A red-brown toxic gas; with water it gives nitric acid, a cause of acid rain and photochemical smog.", H_N, "no2"),
            molecular("N2O5", "五氧化二氮", "Dinitrogen pentoxide", "硝酸的酸酐：和水化合就是硝酸。", "The anhydride of nitric acid: add water and you have nitric acid.", G_N),
            molecular("SO2", "二氧化硫", "Sulfur dioxide", "硫燃烧的产物，能漂白，也用作食品防腐剂；是酸雨的主要成因。", "Formed when sulfur burns; a bleach and food preservative, and the main cause of acid rain.", H_S, "so2"),
            molecular("SO3", "三氧化硫", "Sulfur trioxide", "和水化合生成硫酸；由 SO₂ 催化氧化得到。", "Combines with water to give sulfuric acid; made by catalytic oxidation of SO₂.", H_S, "so3"),
            molecular("P2O5", "五氧化二磷", "Phosphorus pentoxide", "磷燃烧冒出的白烟就是它（分子其实是 P₄O₁₀）；吸水性极强，用作干燥剂。", "The white smoke of burning phosphorus (the molecule is really P₄O₁₀); a very powerful drying agent.", J_O2),
            network("SiO2", "二氧化硅", "Silicon dioxide", "沙子、石英、水晶的主要成分；每个 Si 连 4 个 O，整块晶体连成一体。光导纤维就是它。", "The main part of sand, quartz and rock crystal; every Si is joined to four O through the whole crystal. Optical fibre is made of it.", both(H_SI, X_COVALENT)),
            molecular("ClO2", "二氧化氯", "Chlorine dioxide", "黄绿色气体，高效的自来水消毒剂。", "A yellow-green gas and an efficient disinfectant for tap water.", H_CL),
            molecular("Cl2O7", "七氧化二氯", "Dichlorine heptoxide", "高氯酸的酸酐；这里氯显最高价 +7。", "The anhydride of perchloric acid; chlorine has its highest oxidation state, +7.", G_HAL),
            molecular("OF2", "二氟化氧", "Oxygen difluoride", "氧显 +2 价的少见例子：氟得电子的能力比氧还强。", "A rare case of oxygen at +2: fluorine attracts electrons more strongly than oxygen.", G_HAL, "of2"),
            molecular("XeO3", "三氧化氙", "Xenon trioxide", "无色晶体，极易爆炸。", "Colourless crystals that explode very easily.", G_NOBLE),
            network("B2O3", "氧化硼", "Boron trioxide", "玻璃状固体；加进玻璃里得到耐热的硼硅玻璃（烧杯、试管的材料）。", "A glassy solid; added to glass it gives heat-resistant borosilicate glass, the material of beakers and test tubes.", G_B),
            // ---- oxides of metals ------------------------------------------------------------------
            ionic("Na2O", "氧化钠", "Sodium oxide", "钠在常温下和氧气反应的产物，白色固体。", "The white solid formed when sodium meets oxygen at room temperature.", H_NA),
            ionic("Na2O2", "过氧化钠", "Sodium peroxide", "钠在空气中燃烧的产物，淡黄色；能和 CO₂、水反应放出氧气，用在呼吸面具和潜水艇里。", "Pale yellow, formed when sodium burns in air; it gives oxygen with CO₂ and water, so it is used in breathing masks and submarines.", H_NA),
            ionic("Li2O", "氧化锂", "Lithium oxide", "锂在空气中燃烧主要生成它（不像钠那样生成过氧化物）。", "The main product when lithium burns in air (it does not form a peroxide as sodium does).", G_ALKALI),
            ionic("K2O", "氧化钾", "Potassium oxide", "化肥的含钾量习惯上折算成 K₂O 来表示。", "The potassium content of fertilisers is by custom quoted as K₂O.", G_ALKALI),
            ionic("KO2", "超氧化钾", "Potassium superoxide", "钾在空气中燃烧的产物，橙黄色；吸收 CO₂ 放出 O₂，用在矿井和航天的供氧装置里。", "Orange-yellow, formed when potassium burns in air; it absorbs CO₂ and gives O₂ in the oxygen supplies of mines and spacecraft.", G_ALKALI),
            ionic("MgO", "氧化镁", "Magnesium oxide", "镁条燃烧生成的白色粉末；熔点 2852 ℃，用作耐火材料。", "The white powder left when magnesium burns; melting at 2852 °C, it is a refractory material.", J_O2),
            ionic("CaO", "氧化钙", "Calcium oxide", "俗称生石灰；遇水放出大量的热变成熟石灰，用作食品干燥剂。", "Quicklime; with water it gives out much heat and becomes slaked lime. Used to keep food dry.", J_ACID),
            ionic("BaO", "氧化钡", "Barium oxide", "白色固体，和水化合成氢氧化钡。", "A white solid that combines with water to give barium hydroxide.", G_ALKALINE),
            ionic("BaO2", "过氧化钡", "Barium peroxide", "早期用它和稀硫酸反应来制过氧化氢。", "Hydrogen peroxide was first made from it and dilute sulfuric acid.", G_ALKALINE),
            ionic("Al2O3", "氧化铝", "Aluminium oxide", "铝表面那层致密的保护膜；天然晶体叫刚玉，含少量杂质就是红宝石、蓝宝石。既能和酸反应，也能和强碱反应。", "The dense film that protects aluminium; the natural crystal is corundum, and with traces of impurity it is ruby or sapphire. It reacts with both acids and strong bases.", H_ALLOY),
            ionic("FeO", "氧化亚铁", "Iron(II) oxide", "黑色粉末，不稳定，在空气中受热变成 Fe₃O₄。", "A black powder, unstable: heated in air it turns into Fe₃O₄.", H_FE),
            ionic("Fe2O3", "氧化铁", "Iron(III) oxide", "红棕色，俗称铁红；赤铁矿和铁锈的主要成分，用作红色颜料。", "Red-brown; the main part of haematite and of rust, and a red pigment.", H_FE),
            ionic("Fe3O4", "四氧化三铁", "Iron(II,III) oxide", "黑色、有磁性；铁丝在氧气里燃烧的产物，磁铁矿的主要成分。", "Black and magnetic; formed when iron wire burns in oxygen, and the main part of magnetite.", both(J_O2, H_FE)),
            ionic("CuO", "氧化铜", "Copper(II) oxide", "黑色固体；铜在空气中加热生成它。", "A black solid, formed when copper is heated in air.", J_METAL),
            ionic("Cu2O", "氧化亚铜", "Copper(I) oxide", "砖红色固体；用新制氢氧化铜检验醛基（葡萄糖）时出现的沉淀就是它。", "A brick-red solid: the precipitate seen when an aldehyde (glucose) is tested with fresh copper(II) hydroxide.", H_ORG),
            ionic("ZnO", "氧化锌", "Zinc oxide", "白色粉末，用在防晒霜、橡胶和白色颜料里。", "A white powder used in sunscreen, rubber and white pigment.", G_ZN),
            ionic("TiO2", "二氧化钛", "Titanium dioxide", "俗称钛白，最常用的白色颜料；在光照下能催化分解有机物和水。", "Titanium white, the commonest white pigment; under light it catalyses the breakdown of organic matter and of water.", G_TI),
            ionic("MnO2", "二氧化锰", "Manganese dioxide", "黑色粉末；过氧化氢、氯酸钾分解制氧气的催化剂，干电池的正极材料。", "A black powder; the catalyst for making oxygen from hydrogen peroxide or potassium chlorate, and the positive electrode of dry cells.", J_O2),
            ionic("Cr2O3", "三氧化二铬", "Chromium(III) oxide", "绿色固体，俗称铬绿，用作颜料。", "A green solid used as the pigment chrome green.", G_CR),
            ionic("V2O5", "五氧化二钒", "Vanadium pentoxide", "橙黄色固体；工业制硫酸时把 SO₂ 氧化成 SO₃ 的催化剂。", "An orange-yellow solid; the catalyst that oxidises SO₂ to SO₃ in making sulfuric acid.", both(H_S, G_V)),
            ionic("WO3", "三氧化钨", "Tungsten trioxide", "黄色固体；用氢气还原它得到金属钨。通电能变色，用在调光玻璃上。", "A yellow solid; reducing it with hydrogen gives tungsten metal. It changes colour under a voltage and is used in smart glass.", G_CR),
            ionic("PbO", "氧化铅", "Lead(II) oxide", "黄色固体，俗称密陀僧；用于制铅玻璃。", "A yellow solid, litharge; used in lead glass.", G_SN),
            ionic("PbO2", "二氧化铅", "Lead dioxide", "棕黑色固体；铅蓄电池的正极。", "A dark brown solid; the positive plate of the lead–acid battery.", G_SN),
            ionic("SnO2", "二氧化锡", "Tin dioxide", "锡石的主要成分，炼锡的原料；也用在气体传感器里。", "The main part of cassiterite, the ore of tin; also used in gas sensors.", G_SN),
            ionic("HgO", "氧化汞", "Mercury(II) oxide", "红色粉末，加热分解成汞和氧气。拉瓦锡就是用它研究出空气的成分。", "A red powder that splits into mercury and oxygen on heating. Lavoisier used it to work out what air is made of.", J_O2),
            ionic("Ag2O", "氧化银", "Silver oxide", "棕黑色固体，受热分解成银和氧气；纽扣电池的正极。", "A dark brown solid that splits into silver and oxygen on heating; the positive electrode of button cells.", G_CU),
            ionic("UO2", "二氧化铀", "Uranium dioxide", "黑色陶瓷块，核电站燃料棒里装的就是它。", "Black ceramic pellets: the fuel inside the rods of nuclear power stations.", G_AN),
            // ---- halides ---------------------------------------------------------------------------
            ionic("NaCl", "氯化钠", "Sodium chloride", "食盐。钠原子把 1 个电子给氯原子，Na⁺ 和 Cl⁻ 一个挨一个排成晶体。", "Table salt. Each sodium atom gives one electron to a chlorine atom, and the Na⁺ and Cl⁻ ions stack into a crystal.", both(H_BOND, X_IONIC), crystal = "nacl"),
            ionic("NaF", "氟化钠", "Sodium fluoride", "含氟牙膏里的氟来源之一，能让牙釉质更耐酸。", "One source of the fluoride in toothpaste; it makes tooth enamel more resistant to acid.", G_HAL),
            ionic("NaBr", "溴化钠", "Sodium bromide", "白色晶体；往它的溶液里通氯气，会置换出溴。", "White crystals; chlorine passed into its solution sets bromine free.", H_PERIODIC),
            ionic("NaI", "碘化钠", "Sodium iodide", "白色晶体；掺铊的碘化钠晶体用来探测 γ 射线。", "White crystals; thallium-doped sodium iodide crystals detect gamma rays.", G_HAL),
            ionic("LiF", "氟化锂", "Lithium fluoride", "离子键很强，熔点 848 ℃；对紫外线透明，用作光学窗口。", "Very strongly ionic, melting at 848 °C; transparent to ultraviolet light and used for optical windows.", G_ALKALI),
            ionic("KCl", "氯化钾", "Potassium chloride", "最常用的钾肥；低钠盐里用它代替一部分食盐。", "The commonest potash fertiliser; it replaces part of the salt in low-sodium salt.", J_SALT),
            ionic("KBr", "溴化钾", "Potassium bromide", "对红外线透明，红外光谱实验里用它压片装样品。", "Transparent to infrared light: samples for infrared spectra are pressed into discs of it.", G_HAL),
            ionic("KI", "碘化钾", "Potassium iodide", "加碘盐里碘的来源之一；淀粉碘化钾试纸遇氯气变蓝。", "One source of the iodine in iodised salt; starch–iodide paper turns blue in chlorine.", H_PERIODIC),
            ionic("CsCl", "氯化铯", "Caesium chloride", "和食盐一样是 1:1 的离子化合物，晶体结构却不同：每个离子周围有 8 个带相反电荷的离子。", "A 1:1 ionic compound like salt, yet with a different crystal structure: every ion has eight ions of the opposite charge around it.", X_IONIC, crystal = "cscl"),
            ionic("MgCl2", "氯化镁", "Magnesium chloride", "海水里含量仅次于食盐的盐；电解熔融的氯化镁得到金属镁。点豆腐的卤水主要成分也是它。", "The second most abundant salt in sea water; electrolysing the molten salt gives magnesium. It is also the coagulant used to set tofu.", H_RES),
            ionic("CaCl2", "氯化钙", "Calcium chloride", "极易吸水，用作干燥剂和融雪剂。", "Takes up water very readily: a drying agent and a de-icer for roads.", G_ALKALINE),
            ionic("CaF2", "氟化钙", "Calcium fluoride", "天然矿物叫萤石，是制氢氟酸的原料；有些萤石在紫外线下会发光（荧光一词由此而来）。", "The mineral fluorite, the raw material for hydrofluoric acid; some fluorite glows under ultraviolet light, which is where the word fluorescence comes from.", both(X_IONIC, G_ALKALINE), crystal = "caf2"),
            molecular("AlCl3", "氯化铝", "Aluminium chloride", "虽然是金属和非金属组成的，却是共价化合物：气态时两个分子结合成 Al₂Cl₆，熔融时不导电。", "Although made of a metal and a non-metal it is covalent: in the gas two molecules join as Al₂Cl₆, and the melt does not conduct.", both(H_BOND, G_AL)),
            ionic("FeCl2", "氯化亚铁", "Iron(II) chloride", "溶液浅绿色；铁和盐酸反应得到它。", "Its solution is pale green; formed from iron and hydrochloric acid.", H_FE),
            ionic("FeCl3", "氯化铁", "Iron(III) chloride", "铁在氯气中燃烧的产物；溶液棕黄色，能腐蚀铜，用来刻蚀电路板。带明显的共价性，气态时是 Fe₂Cl₆。", "Formed when iron burns in chlorine; its brown-yellow solution dissolves copper and etches circuit boards. It is markedly covalent: the vapour is Fe₂Cl₆.", H_FE),
            ionic("CuCl2", "氯化铜", "Copper(II) chloride", "铜在氯气中燃烧冒出棕黄色的烟就是它；浓溶液绿色，稀溶液蓝色。", "The brown-yellow smoke of copper burning in chlorine; its concentrated solution is green, the dilute one blue.", H_CL),
            ionic("CuCl", "氯化亚铜", "Copper(I) chloride", "白色固体，难溶于水；有机合成的催化剂。", "A white solid, insoluble in water; a catalyst in organic synthesis.", G_CU),
            ionic("AgCl", "氯化银", "Silver chloride", "白色沉淀，不溶于稀硝酸：检验氯离子靠的就是它。", "A white precipitate that does not dissolve in dilute nitric acid: this is the test for chloride ions.", H_CL),
            ionic("AgBr", "溴化银", "Silver bromide", "淡黄色固体，见光分解出银：胶卷和相纸的感光材料。", "A pale yellow solid that light breaks down to silver: the light-sensitive material of film and photographic paper.", G_CU),
            ionic("AgI", "碘化银", "Silver iodide", "黄色固体；晶体结构和冰相近，撒进云里做人工降雨的晶核。", "A yellow solid; its crystal structure is close to that of ice, so it seeds clouds for artificial rain.", G_CU),
            ionic("ZnCl2", "氯化锌", "Zinc chloride", "极易溶于水；焊接时用它的溶液除去金属表面的氧化物。", "Extremely soluble in water; its solution cleans oxide off metal before soldering.", G_ZN),
            molecular("HgCl2", "氯化汞", "Mercury(II) chloride", "俗称升汞，剧毒；是直线形的共价分子，水溶液几乎不导电。", "Corrosive sublimate, very toxic; a linear covalent molecule whose solution hardly conducts.", G_ZN),
            molecular("Hg2Cl2", "氯化亚汞", "Mercury(I) chloride", "俗称甘汞；两个汞原子直接相连（Hg—Hg）。用在甘汞电极里。", "Calomel; its two mercury atoms are bonded to each other (Hg–Hg). Used in the calomel electrode.", G_ZN),
            ionic("PbI2", "碘化铅", "Lead(II) iodide", "金黄色沉淀；热溶液冷却时析出闪亮的金色片状晶体（「黄金雨」实验）。", "A golden-yellow precipitate; a hot solution deposits glittering gold flakes as it cools (the \"golden rain\" experiment).", G_SN),
            molecular("SnCl4", "四氯化锡", "Tin(IV) chloride", "无色发烟液体，是共价分子。", "A colourless fuming liquid made of covalent molecules.", G_SN),
            molecular("TiCl4", "四氯化钛", "Titanium tetrachloride", "无色液体，在潮湿空气里冒白烟；用镁还原它得到金属钛。", "A colourless liquid that fumes in moist air; reducing it with magnesium gives titanium metal.", G_TI),
            molecular("CCl4", "四氯化碳", "Carbon tetrachloride", "不溶于水的无色液体，能把碘和溴从水里萃取出来。", "A colourless liquid, insoluble in water, that extracts iodine and bromine from water.", H_ORG, "ccl4"),
            molecular("CF4", "四氟化碳", "Carbon tetrafluoride", "极不活泼的气体；芯片工厂用它刻蚀硅。", "An extremely inert gas; chip plants etch silicon with it.", G_C, "cf4"),
            molecular("SiCl4", "四氯化硅", "Silicon tetrachloride", "遇水冒白烟；提纯后用氢气还原可得高纯硅。", "Fumes in moist air; purified and reduced with hydrogen it gives pure silicon.", G_SI, "sicl4"),
            molecular("SiF4", "四氟化硅", "Silicon tetrafluoride", "氢氟酸腐蚀玻璃时放出的气体。", "The gas given off when hydrofluoric acid etches glass.", G_SI, "sif4"),
            molecular("PCl3", "三氯化磷", "Phosphorus trichloride", "磷在不足量的氯气里燃烧生成它，是无色液体。", "A colourless liquid formed when phosphorus burns in a limited supply of chlorine.", G_P, "pcl3"),
            molecular("PCl5", "五氯化磷", "Phosphorus pentachloride", "磷在足量的氯气里燃烧生成它，是淡黄色固体。", "A pale yellow solid formed when phosphorus burns in plenty of chlorine.", G_P, "pcl5"),
            molecular("SF6", "六氟化硫", "Sulfur hexafluoride", "极不活泼、比空气重 5 倍的气体，高压开关里的绝缘气。", "An extremely inert gas five times denser than air: the insulating gas of high-voltage switchgear.", G_S, "sf6"),
            molecular("BF3", "三氟化硼", "Boron trifluoride", "硼周围只有 6 个电子，很容易再接受一对：常用的催化剂。", "Boron has only six electrons around it and readily accepts another pair: a common catalyst.", both(X_SHAPE, G_B), "bf3"),
            molecular("BeCl2", "氯化铍", "Beryllium chloride", "气态分子是直线形；铍虽是金属，氯化铍却是共价化合物。", "The gas-phase molecule is linear; beryllium is a metal, yet its chloride is covalent.", both(X_SHAPE, G_ALKALINE), "becl2"),
            molecular("NF3", "三氟化氮", "Nitrogen trifluoride", "稳定的无色气体；芯片和面板工厂用它清洗设备。", "A stable colourless gas; chip and display plants clean their equipment with it.", G_N, "nf3"),
            molecular("NCl3", "三氯化氮", "Nitrogen trichloride", "黄色油状液体，极易爆炸。泳池的「消毒水味」有一部分来自它。", "A yellow oily liquid that explodes very easily. Part of the \"swimming-pool smell\" is due to it.", G_N),
            molecular("ClF3", "三氟化氯", "Chlorine trifluoride", "卤素之间也能化合。氧化性极强，能点燃沙子和石棉。", "Halogens also combine with each other. An extremely strong oxidiser: it sets fire to sand and asbestos.", G_HAL, "clf3"),
            molecular("ICl", "一氯化碘", "Iodine monochloride", "红棕色，27 ℃ 就熔化；卤素互化物。有机分析里用它测定油脂的不饱和程度（碘值）。", "Red-brown, melting at 27 °C; an interhalogen. It measures how unsaturated a fat is (the iodine value).", G_HAL),
            molecular("XeF2", "二氟化氙", "Xenon difluoride", "无色晶体。稀有气体也能形成化合物。", "Colourless crystals. Even a noble gas can form compounds.", G_NOBLE, "xef2"),
            molecular("XeF4", "四氟化氙", "Xenon tetrafluoride", "氙和氟加热直接化合，1962 年首次得到。", "Made directly by heating xenon with fluorine, first in 1962.", G_NOBLE, "xef4"),
            molecular("XeF6", "六氟化氙", "Xenon hexafluoride", "无色晶体，氙的氟化物里氧化性最强的一个。", "Colourless crystals, the strongest oxidiser of xenon's fluorides.", G_NOBLE),
            molecular("KrF2", "二氟化氪", "Krypton difluoride", "很不稳定，室温下就慢慢分解；比氟气本身还强的氧化剂。", "Very unstable, decomposing slowly even at room temperature; a stronger oxidiser than fluorine itself.", G_NOBLE),
            molecular("UF6", "六氟化铀", "Uranium hexafluoride", "56 ℃ 就升华成气体。浓缩铀靠的就是它：含铀-235 的分子稍轻一点，在离心机里被分出来。", "Sublimes to a gas at 56 °C. Uranium is enriched through it: molecules with uranium-235 are slightly lighter and are separated in centrifuges.", G_AN),
            // ---- sulfides, selenides ---------------------------------------------------------------
            ionic("Na2S", "硫化钠", "Sodium sulfide", "溶液显强碱性；用于皮革脱毛和处理含重金属的废水。", "Its solution is strongly alkaline; used to unhair hides and to treat waste water containing heavy metals.", G_S),
            ionic("FeS", "硫化亚铁", "Iron(II) sulfide", "铁粉和硫粉混合加热生成的黑色固体；和稀酸反应放出硫化氢。", "The black solid formed on heating iron filings with sulfur; with dilute acid it gives hydrogen sulfide.", H_S),
            ionic("FeS2", "二硫化亚铁", "Iron disulfide", "黄铁矿，金黄色、有金属光泽，俗称「愚人金」；制硫酸的原料。", "Pyrite, brassy yellow with a metallic lustre: \"fool's gold\"; a raw material for sulfuric acid.", H_S),
            ionic("Cu2S", "硫化亚铜", "Copper(I) sulfide", "铜和硫加热生成的黑色固体：硫的氧化性不强，只能把铜氧化到 +1 价。", "The black solid formed on heating copper with sulfur: sulfur is a mild oxidiser and takes copper only to +1.", H_S),
            ionic("CuS", "硫化铜", "Copper(II) sulfide", "黑色沉淀，连稀硫酸、稀盐酸都溶不了它。", "A black precipitate that not even dilute sulfuric or hydrochloric acid dissolves.", G_CU),
            ionic("ZnS", "硫化锌", "Zinc sulfide", "闪锌矿的主要成分；掺入少量铜或银后受激发会发光，用在荧光屏和夜光材料里。", "The main part of zinc blende; with a trace of copper or silver it glows when excited, as in screens and luminous paint.", G_ZN, crystal = "zns"),
            ionic("CdS", "硫化镉", "Cadmium sulfide", "黄色固体，颜料「镉黄」；也是光敏电阻的材料。", "A yellow solid, the pigment cadmium yellow; also the material of light-dependent resistors.", G_ZN),
            ionic("CdSe", "硒化镉", "Cadmium selenide", "做成几纳米大的颗粒（量子点）后，颗粒越小发出的光越蓝。量子点获得 2023 年诺贝尔化学奖。", "Made into particles a few nanometres across (quantum dots), the smaller the particle the bluer its light. Quantum dots won the 2023 Nobel Prize in Chemistry.", both(G_SE, L10n("诺贝尔奖委员会 2023 年化学奖公告", "Nobel Committee, Chemistry Prize announcement 2023"))),
            ionic("HgS", "硫化汞", "Mercury(II) sulfide", "红色的叫朱砂，古代的红色颜料和印泥。汞洒了撒硫粉，就是让它变成硫化汞。", "The red form is cinnabar, the red pigment and seal ink of antiquity. Sulfur is sprinkled on spilt mercury to turn it into this.", G_ZN),
            ionic("PbS", "硫化铅", "Lead(II) sulfide", "方铅矿，炼铅的主要矿石；最早的矿石收音机用它做检波器。", "Galena, the main ore of lead; the first crystal radios used it as the detector.", G_SN),
            ionic("Ag2S", "硫化银", "Silver sulfide", "银器变黑，就是表面生成了它。", "Silverware turns black because this forms on its surface.", G_CU),
            network("MoS2", "二硫化钼", "Molybdenum disulfide", "辉钼矿；像石墨一样一层一层的，层间容易滑动，是固体润滑剂。剥成单层后是研究很热的二维半导体。", "Molybdenite; layered like graphite, its layers slide easily, making it a solid lubricant. Peeled to a single layer it is a much-studied two-dimensional semiconductor.", G_CR),
            molecular("CS2", "二硫化碳", "Carbon disulfide", "易挥发、易燃的液体，能溶解硫和白磷。", "A volatile, flammable liquid that dissolves sulfur and white phosphorus.", G_C, "cs2"),
            molecular("P4S3", "三硫化四磷", "Tetraphosphorus trisulfide", "「随处划」火柴头里的可燃物。", "The fuel in the heads of strike-anywhere matches.", G_P),
            // ---- nitrides, carbides, phosphides ----------------------------------------------------
            ionic("Mg3N2", "氮化镁", "Magnesium nitride", "镁在空气里燃烧时，除了氧化镁还生成少量氮化镁；遇水放出氨气。", "When magnesium burns in air a little of this forms beside the oxide; with water it gives ammonia.", G_ALKALINE),
            ionic("Li3N", "氮化锂", "Lithium nitride", "锂是唯一在常温下就能和氮气直接化合的碱金属。", "Lithium is the only alkali metal that combines with nitrogen at room temperature.", G_ALKALI),
            ionic("NaN3", "叠氮化钠", "Sodium azide", "汽车安全气囊里的气体发生剂：受撞击后瞬间分解出大量氮气。剧毒。", "The gas generator in car airbags: on impact it decomposes at once into a large volume of nitrogen. Very toxic.", G_N),
            network("Si3N4", "氮化硅", "Silicon nitride", "又硬又耐高温的陶瓷，用来做轴承滚珠和发动机部件。", "A hard ceramic that withstands high temperature, used for bearing balls and engine parts.", H_SI),
            network("BN", "氮化硼", "Boron nitride", "和碳是等电子体：六方氮化硼像石墨，又白又滑；立方氮化硼像金刚石，硬度仅次于金刚石。", "Isoelectronic with carbon: hexagonal boron nitride is like graphite, white and slippery; cubic boron nitride is like diamond and second only to it in hardness.", G_B),
            network("AlN", "氮化铝", "Aluminium nitride", "导热好又绝缘的陶瓷，用作芯片的散热基板。", "A ceramic that conducts heat well yet insulates, used as a heat-spreading base for chips.", G_AL),
            network("GaN", "氮化镓", "Gallium nitride", "蓝光 LED 的材料（2014 年诺贝尔物理学奖），白光 LED 灯由此而来；快充充电器里用的也是它。", "The material of the blue LED (Nobel Prize in Physics, 2014), which made white LED lighting possible; also used in fast chargers.", both(G_AL, L10n("诺贝尔奖委员会 2014 年物理学奖公告", "Nobel Committee, Physics Prize announcement 2014"))),
            metallic("TiN", "氮化钛", "Titanium nitride", "金黄色、非常硬；钻头和刀具上那层金色涂层就是它。", "Golden yellow and very hard: the gold-coloured coating on drill bits and cutting tools.", G_TI),
            network("SiC", "碳化硅", "Silicon carbide", "俗称金刚砂，结构和金刚石相似，硬度很高；用作磨料，也是电动车里的耐高压半导体。", "Carborundum, with a diamond-like structure and great hardness; an abrasive, and a high-voltage semiconductor in electric cars.", both(H_SI, X_COVALENT)),
            ionic("CaC2", "碳化钙", "Calcium carbide", "俗称电石；遇水放出乙炔，从前的矿灯就靠它。", "Calcium carbide; with water it gives acetylene, the fuel of old miners' lamps.", G_C),
            ionic("Al4C3", "碳化铝", "Aluminium carbide", "黄色固体，遇水放出甲烷。", "A yellow solid that gives methane with water.", G_C),
            metallic("Fe3C", "碳化三铁", "Iron carbide", "又叫渗碳体，又硬又脆；钢里碳的主要存在形式，它的多少和分布决定了钢的硬度。", "Cementite, hard and brittle; the form most of the carbon in steel takes, and its amount and distribution set the steel's hardness.", G_FE),
            metallic("WC", "碳化钨", "Tungsten carbide", "硬度接近金刚石；和钴烧结成硬质合金，做钻头、刀具和圆珠笔的笔珠。", "Nearly as hard as diamond; sintered with cobalt it makes drill bits, cutting tools and the balls of ballpoint pens.", G_CR),
            network("B4C", "碳化硼", "Boron carbide", "最硬的材料之一，又很轻，用于防弹装甲；也能吸收中子，用在核反应堆的控制棒里。", "One of the hardest materials and very light, used in body armour; it also absorbs neutrons in reactor control rods.", G_B),
            network("C3N4", "氮化碳", "Carbon nitride", "石墨相氮化碳是黄色粉末，不含金属，在可见光下就能催化水分解出氢气（2009 年首次报道）。", "Graphitic carbon nitride is a yellow, metal-free powder that splits water to hydrogen under visible light (first reported in 2009).", L10n("Wang 等，Nature Materials 8, 76–80 (2009)，doi:10.1038/nmat2317", "Wang et al., Nature Materials 8, 76–80 (2009), doi:10.1038/nmat2317")),
            network("GaAs", "砷化镓", "Gallium arsenide", "电子在里面跑得比在硅里快；手机的射频芯片、激光器和卫星上的太阳能电池用它。", "Electrons move faster in it than in silicon; used in phone radio chips, lasers and the solar cells of satellites.", G_AL),
            network("InP", "磷化铟", "Indium phosphide", "光纤通信里激光器和探测器的材料。", "The material of the lasers and detectors in fibre-optic communication.", G_AL),
            // ---- alloys and intermetallic compounds --------------------------------------------------
            alloy("Fe", "C", "钢、生铁", "Steel and cast iron", "铁里熔进少量碳就成了铁合金：含碳 2%～4.3% 的是生铁，0.03%～2% 的是钢。碳越多越硬、越脆。", "Iron with a little carbon dissolved in it: 2–4.3% carbon is cast iron, 0.03–2% is steel. More carbon makes it harder and more brittle.", both(J_METAL, H_ALLOY)),
            alloy("Cu", "Zn", "黄铜", "Brass", "金黄色，比纯铜硬，容易加工；做乐器、水龙头和弹壳。", "Golden yellow, harder than pure copper and easy to work; used for musical instruments, taps and cartridge cases.", J_METAL),
            alloy("Cu", "Sn", "青铜", "Bronze", "人类最早使用的合金；商周的青铜器就是它。", "The first alloy people used; the ritual vessels of the Shang and Zhou dynasties are bronze.", J_METAL),
            alloy("Cu", "Ni", "白铜", "Cupronickel", "银白色，耐腐蚀；很多硬币是用它做的。", "Silvery and corrosion-resistant; many coins are made of it.", G_CU),
            alloy("Cu", "Al", "硬铝、铝青铜", "Duralumin and aluminium bronze", "铝里加少量铜（再加镁、锰）就是硬铝，又轻又结实，用来造飞机；铜里加铝则是耐腐蚀的铝青铜。", "Aluminium with a little copper (plus magnesium and manganese) is duralumin, light and strong, used for aircraft; copper with aluminium is corrosion-resistant aluminium bronze.", H_ALLOY),
            alloy("Fe", "Cr", "不锈钢", "Stainless steel", "钢里加入铬（通常还有镍）；铬在表面形成一层致密的氧化膜，所以不容易生锈。", "Steel with chromium (and usually nickel); the chromium forms a dense oxide film on the surface, so it resists rusting.", both(J_METAL, H_ALLOY)),
            alloy("Fe", "Ni", "铁镍合金", "Iron–nickel alloys", "含镍 36% 的因瓦合金受热几乎不膨胀，用在精密仪器里。铁陨石和地核的主要成分也是铁镍合金。", "Invar, with 36% nickel, hardly expands when heated and is used in precision instruments. Iron meteorites and the Earth's core are also iron–nickel alloy.", G_FE),
            alloy("Fe", "Mn", "锰钢", "Manganese steel", "含锰约 13% 的钢越敲越硬，用来做钢轨的道岔、挖掘机的铲齿。", "Steel with about 13% manganese hardens the more it is hammered; used for rail crossings and excavator teeth.", H_ALLOY),
            alloy("Na", "K", "钠钾合金", "Sodium–potassium alloy", "常温下是液体；导热好，用作快中子反应堆的导热剂。", "Liquid at room temperature; it conducts heat well and is the coolant of fast-neutron reactors.", H_NA),
            alloy("Al", "Li", "铝锂合金", "Aluminium–lithium alloy", "锂是最轻的金属，加进铝里能让合金更轻、更硬；用来造飞机和火箭的燃料箱。", "Lithium is the lightest metal; adding it to aluminium makes the alloy lighter and stiffer, for aircraft and rocket fuel tanks.", G_AL),
            alloy("Al", "Mg", "镁铝合金", "Magnesium–aluminium alloy", "又轻又结实，用来做笔记本电脑和相机的外壳、汽车轮毂。", "Light and strong: used for laptop and camera bodies and car wheels.", G_AL),
            alloy("Ti", "Al", "钛合金", "Titanium alloy", "钛里加铝（和钒）；强度高、密度小、耐腐蚀，和人体相容，用于飞机发动机和人造关节。", "Titanium with aluminium (and vanadium); strong, light, corrosion-resistant and compatible with the body, used in jet engines and artificial joints.", H_ALLOY),
            intermetallic("NiTi", "镍钛合金", "Nitinol", "形状记忆合金：变形后一加热就恢复原来的形状。用于牙齿矫正丝和血管支架。", "A shape-memory alloy: bend it, warm it, and it returns to its original shape. Used for orthodontic wires and stents.", H_ALLOY),
            intermetallic("LaNi5", "镧镍合金", "Lanthanum–nickel alloy", "储氢合金：能大量吸收氢气，稍一加热又放出来；镍氢电池的负极材料。", "A hydrogen-storage alloy: it soaks up large amounts of hydrogen and releases it on gentle heating; the negative electrode of nickel–metal hydride batteries.", H_ALLOY),
            intermetallic("TiFe", "钛铁合金", "Titanium–iron alloy", "储氢合金，在室温下就能可逆地吸收和放出氢气。", "A hydrogen-storage alloy that takes up and releases hydrogen reversibly at room temperature.", H_ALLOY),
            intermetallic("Nb3Sn", "铌三锡", "Niobium–tin", "低温超导体（18 K 以下电阻为零）；国际热核聚变实验堆 ITER 的强磁体线圈用它绕成。", "A low-temperature superconductor (zero resistance below 18 K); the strong magnet coils of the ITER fusion reactor are wound from it.", G_V),
            alloy("Nb", "Ti", "铌钛合金", "Niobium–titanium alloy", "用得最多的超导材料：医院核磁共振仪和大型强子对撞机的磁体都用它。", "The most widely used superconductor: the magnets of hospital MRI scanners and of the Large Hadron Collider are made of it.", G_V),
            intermetallic("SmCo5", "钐钴合金", "Samarium–cobalt", "强力永磁体，高温下也不退磁。", "A powerful permanent magnet that keeps its magnetism at high temperature.", G_LN),
            alloy("Au", "Cu", "K 金、玫瑰金", "Carat gold and rose gold", "纯金太软，加铜变硬；铜越多颜色越红。18K 金含金 75%。", "Pure gold is too soft; copper hardens it, and the more copper the redder the colour. 18-carat gold is 75% gold.", J_METAL),
            alloy("Au", "Ag", "金银合金", "Gold–silver alloy", "天然的金银合金叫琥珀金，最早的金属货币就是用它铸的。", "The natural gold–silver alloy is electrum, from which the first coins were struck.", G_CU),
            alloy("Ag", "Cu", "标准银", "Sterling silver", "含银 92.5%、铜 7.5%，比纯银硬；首饰上的「925」就是这个意思。", "92.5% silver and 7.5% copper, harder than pure silver; this is what \"925\" on jewellery means.", G_CU),
            alloy("Pb", "Sn", "焊锡", "Solder", "熔点比铅和锡都低（最低 183 ℃），用来焊接电路；因为铅有毒，现在多用无铅焊锡。", "Melts lower than either lead or tin (as low as 183 °C) and joins circuits; because lead is toxic, lead-free solder is now usual.", J_METAL),
            alloy("Hg", "Ag", "银汞齐", "Silver amalgam", "汞能溶解很多金属，形成的合金叫汞齐；银汞齐曾广泛用来补牙。", "Mercury dissolves many metals to form amalgams; silver amalgam was long used to fill teeth.", G_ZN),
            alloy("Hg", "Na", "钠汞齐", "Sodium amalgam", "钠溶在汞里，反应没有金属钠那么剧烈，是有机合成里温和的还原剂。", "Sodium dissolved in mercury reacts less violently than sodium metal: a mild reducing agent in organic synthesis.", G_ZN),
            alloy("Pt", "Ir", "铂铱合金", "Platinum–iridium alloy", "又硬又耐腐蚀；1889 年到 2019 年间定义「千克」的国际千克原器就是用它做的。", "Hard and corrosion-resistant; the International Prototype Kilogram that defined the kilogram from 1889 to 2019 was made of it.", G_NI),
            alloy("Pt", "Rh", "铂铑合金", "Platinum–rhodium alloy", "工业上把氨氧化成一氧化氮（制硝酸的第一步）用的催化剂网；也用作高温热电偶。", "The catalyst gauze that oxidises ammonia to nitric oxide (the first step to nitric acid); also used for high-temperature thermocouples.", both(H_N, G_NI)),
            alloy("Ga", "In", "镓铟合金", "Gallium–indium alloy", "熔点约 16 ℃，常温下是无毒的液态金属；用于柔性电路和散热。", "Melting near 16 °C, it is a non-toxic liquid metal at room temperature, used in flexible circuits and cooling.", G_AL),
            alloy("Co", "Cr", "钴铬合金", "Cobalt–chromium alloy", "耐磨、耐腐蚀，用来做人造关节和牙科修复体。", "Wear- and corrosion-resistant: used for artificial joints and dental restorations.", G_CO),
            alloy("Bi", "Sn", "低熔点合金", "Fusible alloy", "含铋的合金熔点很低（有的不到 100 ℃），用在保险丝和自动喷淋头里。", "Alloys with bismuth melt very low (some below 100 °C) and are used in fuses and automatic sprinkler heads.", G_SN),
        )

    /** Compounds and alloys by the pair of element symbols, in the order written above. */
    val ALL: Map<Set<String>, List<Compound>> = ROWS.groupBy({ it.pair }, { it.compound })

    /** What [a] and [b] make together; empty when the list has nothing for the pair. */
    fun between(a: String, b: String): List<Compound> = ALL[setOf(a, b)].orEmpty()
}
