package com.example.elementspace.p7c3a91e4.data.repository

import com.example.elementspace.p7c3a91e4.domain.model.Compound
import com.example.elementspace.p7c3a91e4.domain.model.CompoundKind
import com.example.elementspace.p7c3a91e4.domain.model.CompoundSample
import com.example.elementspace.p7c3a91e4.domain.model.L10n
import com.example.elementspace.p7c3a91e4.domain.usecase.ChemicalFormula

/**
 * What two elements make together (v1.19.0, 碰一碰): binary compounds and well-known alloys, each with
 * one line on what it is and where it is met, and its source. School compounds cite the PEP (人教版)
 * textbook section; the others cite the chapter of Greenwood & Earnshaw, Chemistry of the Elements.
 * The four rows of v1.93.0 and the four of v1.96.0 cite a section of OpenStax, Chemistry 2e, and say only what that section says.
 *
 * This is a list of what exists, not of what forms when the two simple substances meet: many of these
 * are made by other routes (the card says so).
 */
object Compounds {
    private fun pep(zh: String, en: String) = L10n("人教版$zh", "PEP $en")

    private val J_WATER = pep("九年级上册（2012）第四单元「自然界的水」", "Chemistry Grade 9 (2012) Vol. 1, Unit 4 (Water)")
    private val J_O2 = pep("九年级上册（2012）第二单元「我们周围的空气」", "Chemistry Grade 9 (2012) Vol. 1, Unit 2 (The air around us)")
    private val J_CARBON = pep("九年级上册（2012）第六单元「碳和碳的氧化物」", "Chemistry Grade 9 (2012) Vol. 1, Unit 6 (Carbon and its oxides)")
    private val J_FUEL = pep("九年级上册（2012）第七单元「燃料及其利用」", "Chemistry Grade 9 (2012) Vol. 1, Unit 7 (Fuels)")
    private val J_METAL = pep("九年级下册（2012）第八单元「金属和金属材料」", "Chemistry Grade 9 (2012) Vol. 2, Unit 8 (Metals and metallic materials)")
    private val J_ACID = pep("九年级下册（2012）第十单元「酸和碱」", "Chemistry Grade 9 (2012) Vol. 2, Unit 10 (Acids and bases)")
    private val J_SALT = pep("九年级下册（2012）第十一单元「盐 化肥」", "Chemistry Grade 9 (2012) Vol. 2, Unit 11 (Salts and fertilisers)")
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

    /** OpenStax, Chemistry 2e, by section (v1.93.0): rows that say only what the section says, as read on 2026-12-11. */
    private fun openstax(section: String, title: String) = L10n("OpenStax《Chemistry 2e》第 $section 节「$title」", "OpenStax, Chemistry 2e, §$section ($title)")

    private val OS_HAL = openstax("18.11", "Occurrence, Preparation, and Properties of Halogens")
    private val OS_MET = openstax("18.3", "Structure and General Properties of the Metalloids")
    private val OS_NON = openstax("18.4", "Structure and General Properties of the Nonmetals")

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
    private val G_AS = ge(13, "砷、锑、铋", "As, Sb, Bi")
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

    /** Nagamatsu, Nakagawa, Muranaka, Zenitani & Akimitsu, Nature 410, 63–64 (2001), DOI 10.1038/35065039. */
    private val P_MGB2 = L10n("Nagamatsu 等，《Nature》410 卷 63–64 页（2001），DOI 10.1038/35065039", "Nagamatsu et al., Nature 410, 63–64 (2001), DOI 10.1038/35065039")

    private fun both(a: L10n, b: L10n) = L10n("${a.zh}；${b.zh}", "${a.en}; ${b.en}")

    // QA q19-4 / q19-3 (v1.103.0): two statements no textbook carries, each read on its page on 2026-12-12.
    /** The kilogram prototype: 90 % Pt + 10 % Ir, sanctioned by the 1st CGPM in 1889, the definition until 20 May 2019. */
    private val BIPM_IPK = L10n("国际计量局（BIPM）网页「IPK」", "BIPM, web page “IPK” (bipm.org/en/mass-metrology/ipk)")

    /** A closed sprinkler head is held by a glass bulb or by a two-part metal link joined with a fusible alloy. */
    private val WIKI_SPRINKLER = L10n("维基百科（英文）「Fire sprinkler」词条", "Wikipedia, “Fire sprinkler”")

    private class Row(val pair: Set<String>, val compound: Compound)

    /**
     * 3D models for compounds that have neither a molecule nor a unit cell in the library (v1.70.0), by formula
     * (an alloy by its two symbols, "Os+Ir"). The model is the substance itself where it has a look worth showing
     * (minerals, powders, crystals) and otherwise the thing it is best known in; the caption says which.
     * Models: assets/models/compounds, made with Tripo and painted with tools/glb_paint.py.
     */
    private val SAMPLES: Map<String, CompoundSample> =
        mapOf(
            "As2O3" to CompoundSample("as2o3", L10n("旧时药房的毒药瓶：砒霜是历史上最有名的毒药。", "An old apothecary's poison bottle: white arsenic is the best-known poison in history.")),
            "Sb2O3" to CompoundSample("sb2o3", L10n("电缆盘：电线外皮的塑料里常加三氧化二锑，帮阻燃剂起作用。", "A cable reel: antimony trioxide goes into the plastic sheath of cables to help the flame retardant work.")),
            "As4S4" to CompoundSample("as4s4", L10n("雄黄矿物：橘红色的晶体。", "Realgar: orange-red crystals.")),
            "As2S3" to CompoundSample("as2s3", L10n("雌黄矿石：柠檬黄色。", "Orpiment: a lemon-yellow mineral.")),
            "Sb2S3" to CompoundSample("sb2s3", L10n("辉锑矿：铅灰色的针状晶体成簇放射。", "Stibnite: lead-grey needles growing in sprays.")),
            "SbF5" to CompoundSample("sbf5", L10n("试剂瓶：五氟化锑是无色的粘稠液体；它腐蚀玻璃，实际装在含氟塑料瓶里。", "A reagent bottle: antimony pentafluoride is a colourless, viscous liquid; it attacks glass, so real bottles are fluoroplastic.")),
            "Bi2Te3" to CompoundSample("bi2te3", L10n("车载小冰箱：靠碲化铋的热电片通电制冷，没有压缩机。", "A car cooler box: bismuth telluride modules cool it with an electric current and no compressor.")),
            "OsO4" to CompoundSample("oso4", L10n("一支封口的四氧化锇安瓿。模型只是示意：真的安瓿是透明玻璃，里面是淡黄色晶体，易挥发、剧毒。", "A sealed ampoule of osmium tetroxide. The model is only a sketch: a real ampoule is clear glass with pale yellow crystals inside, volatile and very toxic.")),
            "ZrO2" to CompoundSample("zro2", L10n("立方氧化锆：仿钻石的人造宝石。", "Cubic zirconia: the synthetic gem that imitates diamond.")),
            "HfO2" to CompoundSample("hfo2", L10n("硅晶圆：芯片里晶体管的栅极绝缘层用二氧化铪。", "A silicon wafer: hafnium dioxide is the gate insulator of the transistors in its chips.")),
            "Ta2O5" to CompoundSample("ta2o5", L10n("钽电容：里面的绝缘层是一层极薄的五氧化二钽。", "A tantalum capacitor: its insulating layer is a very thin film of tantalum pentoxide.")),
            "CeO2" to CompoundSample("ceo2", L10n("二氧化铈粉末：淡黄色，用来抛光玻璃。", "Ceria powder: pale yellow, used to polish glass.")),
            "Eu2O3" to CompoundSample("eu2o3", L10n("老式彩色电视：屏幕上发红光的荧光粉里有铕。", "An old colour television: the red phosphor on its screen contains europium.")),
            "Y2O3" to CompoundSample("y2o3", L10n("汽车的氧传感器：里面的氧化锆陶瓷掺了氧化钇。", "A car's oxygen sensor: the zirconia ceramic inside is doped with yttria.")),
            "In2O3" to CompoundSample("in2o3", L10n("液晶显示器：屏幕上的透明电极是掺锡的氧化铟（ITO）。", "An LCD monitor: its transparent electrodes are tin-doped indium oxide (ITO).")),
            "GeO2" to CompoundSample("geo2", L10n("光纤线盘：光纤芯的石英玻璃里掺了二氧化锗。", "A reel of optical fibre: the silica glass of the core is doped with germanium dioxide.")),
            "ThO2" to CompoundSample("tho2", L10n("汽灯：老式的纱罩里含二氧化钍，烧热后发出白亮的光。", "A gas lantern: old mantles contained thoria, which glows bright white when hot.")),
            "PuO2" to CompoundSample("puo2", L10n("火星车：「好奇号」靠二氧化钚（钚-238）衰变放出的热发电。", "A Mars rover: Curiosity makes its electricity from the heat of decaying plutonium-238 dioxide.")),
            "N2O4" to CompoundSample("n2o4", L10n("登月舱：阿波罗登月舱的发动机用四氧化二氮做氧化剂。", "A lunar module: the engines of the Apollo lunar module used dinitrogen tetroxide as the oxidiser.")),
            "I2O5" to CompoundSample("i2o5", L10n("一氧化碳检测仪：五氧化二碘把一氧化碳氧化、自己放出碘，是测定一氧化碳的经典方法（现在的仪器多用电化学传感器）。", "A carbon monoxide detector: iodine pentoxide oxidises CO and releases iodine, the classic way to measure it (today's instruments mostly use electrochemical sensors).")),
            "IF7" to CompoundSample("if7", L10n("五角双锥：七氟化碘分子的形状，碘在中心，七个氟在七个顶点。", "A pentagonal bipyramid: the shape of the IF₇ molecule, iodine at the centre and a fluorine at each of the seven corners.")),
            "WF6" to CompoundSample("wf6", L10n("气瓶：六氟化钨是气体，芯片厂用它在硅片上沉积钨。", "A gas cylinder: tungsten hexafluoride is a gas, used in chip plants to deposit tungsten on silicon.")),
            "CoCl2" to CompoundSample("cocl2", L10n("变色硅胶：含氯化钴，干的时候是蓝色，吸了水变粉红。", "Indicating silica gel: it contains cobalt chloride, blue when dry and pink once it has taken up water.")),
            "PdCl2" to CompoundSample("pdcl2", L10n("氯化钯粉末：暗红棕色。", "Palladium chloride powder: dark red-brown.")),
            "BaCl2" to CompoundSample("bacl2", L10n("滴瓶：氯化钡溶液，检验硫酸根离子用（溶液本身无色）。", "A dropper bottle of barium chloride solution, the test for sulfate ions (the solution itself is colourless).")),
            "CsI" to CompoundSample("csi", L10n("X 光机：探测器里的碘化铯把 X 射线变成可见光。", "An X-ray machine: caesium iodide in its detector turns X-rays into visible light.")),
            "CsAu" to CompoundSample("csau", L10n("金化铯晶体（示意）：黄色，像食盐一样是离子化合物。", "Caesium auride crystals (a sketch): yellow, an ionic compound like table salt.")),
            "HgI2" to CompoundSample("hgi2", L10n("碘化汞粉末：鲜红色，加热到约 127 ℃ 变成黄色。", "Mercury(II) iodide powder: scarlet, turning yellow when heated to about 127 °C.")),
            "CdTe" to CompoundSample("cdte", L10n("薄膜太阳能电池板：吸光的那一层是碲化镉。", "A thin-film solar panel: the layer that absorbs the light is cadmium telluride.")),
            "AlP" to CompoundSample("alp", L10n("粮袋：磷化铝片遇潮气放出磷化氢，用来熏蒸粮仓。", "A sack of grain: aluminium phosphide tablets give off phosphine in moist air and are used to fumigate grain stores.")),
            "MgB2" to CompoundSample("mgb2", L10n("超导线圈：二硼化镁可以做成线材。", "A coil of superconducting wire: magnesium diboride can be made into wire.")),
            "LaB6" to CompoundSample("lab6", L10n("电子显微镜：六硼化镧做它的电子源（阴极）。", "An electron microscope: lanthanum hexaboride is its electron source (the cathode).")),
            "TaC" to CompoundSample("tac", L10n("立铣刀：硬质合金刀具里加碳化钽。", "An end mill: tantalum carbide is added to cemented-carbide cutting tools.")),
            "MoSi2" to CompoundSample("mosi2", L10n("高温电炉的发热体：二硅化钼做的 U 形棒。", "The heating element of a high-temperature furnace: a U-shaped rod of molybdenum disilicide.")),
            "Os+Ir" to CompoundSample("osir", L10n("老式指南针：磁针轴尖用耐磨的锇铱合金。", "An old compass: the pivot of its needle is hard-wearing osmiridium.")),
            // v1.102.0: 40 common compounds and alloys (Tripo batch 9, textured).
            "CuSO4" to CompoundSample("cuso4", L10n("胆矾：带 5 个结晶水的硫酸铜是蓝色晶体。", "Blue vitriol: copper sulfate with five waters of crystallization forms blue crystals.")),
            "NaOH" to CompoundSample("naoh", L10n("一瓶烧碱：固体氢氧化钠有强腐蚀性，会吸水潮解。", "A bottle of caustic soda: solid sodium hydroxide is strongly corrosive and takes up water from the air.")),
            "Na2CO3" to CompoundSample("na2co3", L10n("洗衣粉：纯碱用于造玻璃、造纸和洗涤剂。", "Washing powder: soda ash goes into glass, paper and detergents.")),
            "FeSO4" to CompoundSample("feso4", L10n("补铁片：硫酸亚铁是补铁剂的常见成分。", "Iron tablets: iron(II) sulfate is a common ingredient of iron supplements.")),
            "KNO3" to CompoundSample("kno3", L10n("黑火药：硝酸钾、硫和木炭的混合物。", "Gunpowder: a mixture of potassium nitrate, sulfur and charcoal.")),
            "AgNO3" to CompoundSample("agno3", L10n("棕色试剂瓶：硝酸银见光分解，要装在棕色瓶里。", "A brown reagent bottle: silver nitrate decomposes in light, so it is kept in brown glass.")),
            "NH4Cl" to CompoundSample("nh4cl", L10n("剖开的干电池：氯化铵用在干电池里。", "A dry cell cut open: ammonium chloride is used in dry cells.")),
            "NaClO" to CompoundSample("naclo", L10n("漂白水：次氯酸钠是 84 消毒液和漂白水的有效成分。", "Bleach: sodium hypochlorite is the active ingredient of household bleach.")),
            "Ca(ClO)2" to CompoundSample("caclo2", L10n("泳池消毒片：次氯酸钙用来给游泳池消毒。", "Pool chlorine tablets: calcium hypochlorite disinfects swimming pools.")),
            "KClO3" to CompoundSample("kclo3", L10n("火柴：氯酸钾是火柴头里的氧化剂。", "Matches: potassium chlorate is the oxidizer in the match head.")),
            "KIO3" to CompoundSample("kio3", L10n("加碘盐：加进食盐里的是碘酸钾。", "Iodized salt: potassium iodate is added to table salt.")),
            "KMnO4" to CompoundSample("kmno4", L10n("高锰酸钾：紫黑色晶体。", "Potassium permanganate: purple-black crystals.")),
            "K2Cr2O7" to CompoundSample("k2cr2o7", L10n("重铬酸钾：橙红色晶体。", "Potassium dichromate: orange-red crystals.")),
            "PbCrO4" to CompoundSample("pbcro4", L10n("黄色校车：从前校车的黄色用的是颜料铬黄。", "A yellow school bus: the pigment chrome yellow once gave school buses their colour.")),
            "H2SiO3" to CompoundSample("h2sio3", L10n("干燥剂小包：硅酸脱去一部分水就成了硅胶。", "A desiccant sachet: silicic acid that has lost part of its water is silica gel.")),
            "Ca3(PO4)2" to CompoundSample("ca3po42", L10n("骨头：骨骼里的矿物质主要是钙的磷酸盐。", "A bone: the mineral in bones is mainly calcium phosphate.")),
            "Al(OH)3" to CompoundSample("aloh3", L10n("胃药片：氢氧化铝是一种胃药。", "Antacid tablets: aluminium hydroxide is used as an antacid.")),
            "Mg(OH)2" to CompoundSample("mgoh2", L10n("胃药：氢氧化镁是治疗胃酸过多的药物成分之一。", "Stomach medicine: magnesium hydroxide is an ingredient of medicines for excess stomach acid.")),
            "CaCl2" to CompoundSample("cacl2", L10n("除湿盒：氯化钙极易吸水，用作干燥剂。", "A moisture absorber: calcium chloride takes up water very readily and is used as a drying agent.")),
            "MgCl2" to CompoundSample("mgcl2", L10n("豆腐：点豆腐的卤水主要成分是氯化镁。", "Tofu: the bittern used to set tofu is mainly magnesium chloride.")),
            "Na2O2" to CompoundSample("na2o2", L10n("呼吸面具：过氧化钠和 CO₂、水反应放出氧气。", "A breathing mask: sodium peroxide reacts with CO₂ and water to give off oxygen.")),
            "CaC2" to CompoundSample("cac2", L10n("电石灯：电石遇水放出乙炔，从前的矿灯就靠它。", "A carbide lamp: calcium carbide gives off acetylene with water, which old miners' lamps burned.")),
            "HgS" to CompoundSample("hgs", L10n("印章和印泥：红色的硫化汞叫朱砂，是古代的印泥颜料。", "A seal and its ink paste: red mercury sulfide, cinnabar, was the pigment of seal paste.")),
            "Ag2S" to CompoundSample("ag2s", L10n("发黑的银勺：银器变黑，是表面生成了硫化银。", "A tarnished silver spoon: silverware turns black as silver sulfide forms on its surface.")),
            "MoS2" to CompoundSample("mos2", L10n("润滑脂：二硫化钼层间容易滑动，是固体润滑剂。", "Grease: the layers of molybdenum disulfide slide easily, which makes it a solid lubricant.")),
            "B4C" to CompoundSample("b4c", L10n("防弹衣：碳化硼又硬又轻，用于防弹装甲。", "Body armour: boron carbide is very hard and light and is used in armour plates.")),
            "C12H22O11" to CompoundSample("sucrose", L10n("方糖：白糖的主要成分是蔗糖。", "Sugar cubes: white sugar is mainly sucrose.")),
            "C6H10O5" to CompoundSample("starch", L10n("土豆和棉花：土豆含大量淀粉，棉花主要是纤维素。", "A potato and cotton: potatoes contain a lot of starch, and cotton is mainly cellulose.")),
            "NaNO2" to CompoundSample("nano2", L10n("火腿和香肠：少量亚硝酸钠用作肉类的防腐和发色剂。", "Ham and sausages: a little sodium nitrite preserves cured meat and keeps its colour.")),
            "N2H4O3" to CompoundSample("nh4no3", L10n("化肥：硝酸铵是含氮量高的氮肥。", "Fertilizer: ammonium nitrate is a nitrogen fertilizer with a high nitrogen content.")),
            "Fe+C" to CompoundSample("steel", L10n("钢轨：钢是含碳 0.03%～2% 的铁合金。", "Railway track: steel is an alloy of iron with 0.03%–2% carbon.")),
            "Cu+Zn" to CompoundSample("brass", L10n("小号：黄铜容易加工，用来做乐器。", "A trumpet: brass is easy to work and is used for musical instruments.")),
            "Cu+Sn" to CompoundSample("bronze", L10n("青铜鼎：商周的青铜器就是青铜做的。", "A bronze ding: the vessels of the Shang and Zhou dynasties were cast in bronze.")),
            "Fe+Cr" to CompoundSample("stainless", L10n("不锈钢锅：铬在表面形成一层致密的氧化膜，所以不容易生锈。", "A stainless steel pot: chromium forms a dense oxide film on the surface, so it does not rust easily.")),
            "Cu+Al" to CompoundSample("duralumin", L10n("飞机：硬铝又轻又结实，用来造飞机。", "An aeroplane: duralumin is light and strong and is used to build aircraft.")),
            "Pt+Ir" to CompoundSample("ptir", L10n("国际千克原器：2019 年 5 月 20 日之前，「千克」由它的质量定义。", "The international prototype kilogram: its mass defined the kilogram until 20 May 2019.")),
            "NiTi" to CompoundSample("niti", L10n("牙套：镍钛合金用于牙齿矫正丝。", "Braces: nitinol is used for orthodontic wire.")),
            "Pb+Sn" to CompoundSample("solder", L10n("焊锡丝和电烙铁：焊锡用来焊接电路。", "Solder wire and a soldering iron: solder joins electronic circuits.")),
            "Bi+Sn" to CompoundSample("fusible", L10n("自动喷淋头：有的喷淋头用易熔合金把两片金属连接片焊在一起，平时靠它堵住水；图中是另一种，用的是玻璃泡。", "A fire sprinkler: some are held closed by a two-part metal link joined with a fusible alloy; the one shown is the other kind, held closed by a glass bulb.")),
            "Fe+Ni" to CompoundSample("feni", L10n("铁陨石：铁陨石的主要成分是铁镍合金。", "An iron meteorite: iron meteorites are mainly iron–nickel alloy.")),
        )

    private fun row(kind: CompoundKind, formula: String, zh: String, en: String, noteZh: String, noteEn: String, source: L10n, molecule: String? = null, crystal: String? = null) =
        Row(ChemicalFormula.count(formula).keys, Compound(formula, L10n(zh, en), kind, L10n(noteZh, noteEn), source, molecule, crystal, sample = SAMPLES[formula]))

    private fun ionic(formula: String, zh: String, en: String, noteZh: String, noteEn: String, source: L10n, crystal: String? = null) = row(CompoundKind.IONIC, formula, zh, en, noteZh, noteEn, source, crystal = crystal)

    private fun molecular(formula: String, zh: String, en: String, noteZh: String, noteEn: String, source: L10n, molecule: String? = null, crystal: String? = null) =
        row(CompoundKind.MOLECULAR, formula, zh, en, noteZh, noteEn, source, molecule, crystal)

    private fun network(formula: String, zh: String, en: String, noteZh: String, noteEn: String, source: L10n, crystal: String? = null) = row(CompoundKind.NETWORK, formula, zh, en, noteZh, noteEn, source, crystal = crystal)

    private fun metallic(formula: String, zh: String, en: String, noteZh: String, noteEn: String, source: L10n, crystal: String? = null) = row(CompoundKind.INTERSTITIAL, formula, zh, en, noteZh, noteEn, source, crystal = crystal)

    private fun intermetallic(formula: String, zh: String, en: String, noteZh: String, noteEn: String, source: L10n, crystal: String? = null) =
        row(CompoundKind.INTERMETALLIC, formula, zh, en, noteZh, noteEn, source, crystal = crystal)

    private fun alloy(a: String, b: String, zh: String, en: String, noteZh: String, noteEn: String, source: L10n) =
        Row(setOf(a, b), Compound(null, L10n(zh, en), CompoundKind.ALLOY, L10n(noteZh, noteEn), source, sample = SAMPLES["$a+$b"]))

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
            molecular("N2H4", "肼", "Hydrazine", "无色油状液体，强还原剂；和它的衍生物一起用作火箭燃料。", "A colourless oily liquid and strong reducing agent; it and its derivatives are rocket fuels.", G_N, molecule = "n2h4"),
            molecular("HF", "氟化氢", "Hydrogen fluoride", "水溶液氢氟酸能腐蚀玻璃，要装在塑料瓶里。", "Its solution, hydrofluoric acid, etches glass and is kept in plastic bottles.", G_HAL, "hf"),
            molecular("HCl", "氯化氢", "Hydrogen chloride", "溶于水就是盐酸；胃酸的主要成分也是盐酸。", "Dissolved in water it is hydrochloric acid, which is also the acid in the stomach.", both(J_ACID, H_CL), "hcl"),
            molecular("HBr", "溴化氢", "Hydrogen bromide", "水溶液氢溴酸是强酸，酸性比盐酸强。", "Its solution, hydrobromic acid, is a strong acid, stronger than hydrochloric acid.", G_HAL, "hbr"),
            molecular("HI", "碘化氢", "Hydrogen iodide", "受热容易分解；水溶液氢碘酸是很强的酸，也是强还原剂。", "Decomposes easily on heating; its solution is a very strong acid and a strong reducing agent.", G_HAL, "hi"),
            molecular("H2S", "硫化氢", "Hydrogen sulfide", "臭鸡蛋气味的剧毒气体，火山气体和腐败的蛋白质里都有。", "A very toxic gas with the smell of rotten eggs, found in volcanic gas and rotting protein.", H_S, "h2s"),
            metallic(
                "H3S", "高压硫氢化物 H₃S", "Sulfur hydride H₃S (under pressure)",
                "只在约 150 万个大气压下存在：硫化氢被压成这种金属，在 203 K（零下 70 ℃）以下超导。",
                "Exists only at about 1.5 million atmospheres: hydrogen sulfide squeezed into this metal, which superconducts below 203 K (−70 °C).",
                L10n("Drozdov 等，Nature 525, 73（2015）", "Drozdov et al., Nature 525, 73 (2015)"), crystal = "h3s",
            ),
            molecular("PH3", "磷化氢", "Phosphine", "剧毒气体，用作粮仓熏蒸剂。", "A very toxic gas used to fumigate grain stores.", G_P, "ph3"),
            molecular("SiH4", "甲硅烷", "Silane", "在空气中自燃；受热分解出高纯硅，用于芯片和太阳能电池。", "Ignites in air; on heating it deposits pure silicon for chips and solar cells.", G_SI, "sih4"),
            molecular("B2H6", "乙硼烷", "Diborane", "两个硼原子靠两个「氢桥」连在一起：一对电子同时拉住三个原子（三中心两电子键）。", "Its two borons are held by two hydrogen bridges, each a single electron pair shared by three atoms (a three-centre two-electron bond).", G_B, molecule = "b2h6"),
            ionic("NaH", "氢化钠", "Sodium hydride", "这里氢得到电子变成 H⁻；遇水立刻放出氢气。", "Here hydrogen gains an electron to become H⁻; it releases hydrogen at once in water.", G_H, crystal = "nah"),
            ionic("LiH", "氢化锂", "Lithium hydride", "很轻的储氢材料；1 kg 遇水能放出约 2.8 m³ 氢气。", "A very light hydrogen store: 1 kg gives about 2.8 m³ of hydrogen with water.", G_H, crystal = "lih"),
            ionic("CaH2", "氢化钙", "Calcium hydride", "遇水放出氢气，野外用它制氢，实验室用它干燥溶剂。", "Gives hydrogen with water: a field source of hydrogen and a laboratory drying agent.", G_H),
            // ---- oxides of non-metals --------------------------------------------------------------
            molecular("CO", "一氧化碳", "Carbon monoxide", "燃料不完全燃烧的产物，有毒（煤气中毒）；高炉里用它把铁矿石还原成铁。", "Formed when fuel burns incompletely and toxic; in the blast furnace it reduces iron ore to iron.", J_CARBON, "co"),
            molecular("CO2", "二氧化碳", "Carbon dioxide", "光合作用的原料，也是主要的温室气体；固体叫干冰。", "Raw material of photosynthesis and the main greenhouse gas; the solid is dry ice.", J_CARBON, "co2", crystal = "dryice"),
            molecular("N2O", "一氧化二氮", "Nitrous oxide", "俗称笑气，曾用作麻醉剂。", "\"Laughing gas\", once used as an anaesthetic.", G_N, "n2o"),
            molecular("NO", "一氧化氮", "Nitric oxide", "闪电时氮气和氧气化合的产物；遇空气立刻变成红棕色的 NO₂。", "Formed from nitrogen and oxygen in lightning; turns into red-brown NO₂ at once in air.", H_N, "no"),
            molecular("NO2", "二氧化氮", "Nitrogen dioxide", "红棕色有毒气体；溶于水生成硝酸，是酸雨和光化学烟雾的成因之一。", "A red-brown toxic gas; with water it gives nitric acid, a cause of acid rain and photochemical smog.", H_N, "no2"),
            molecular("N2O5", "五氧化二氮", "Dinitrogen pentoxide", "硝酸的酸酐：和水化合就是硝酸。", "The anhydride of nitric acid: add water and you have nitric acid.", G_N, "n2o5"),
            molecular("SO2", "二氧化硫", "Sulfur dioxide", "硫燃烧的产物，能漂白，也用作食品防腐剂；是酸雨的主要成因。", "Formed when sulfur burns; a bleach and food preservative, and the main cause of acid rain.", H_S, "so2"),
            molecular("SO3", "三氧化硫", "Sulfur trioxide", "和水化合生成硫酸；由 SO₂ 催化氧化得到。", "Combines with water to give sulfuric acid; made by catalytic oxidation of SO₂.", H_S, "so3"),
            molecular("P2O5", "五氧化二磷", "Phosphorus pentoxide", "磷燃烧冒出的白烟就是它（分子其实是 P₄O₁₀）；吸水性极强，用作干燥剂。", "The white smoke of burning phosphorus (the molecule is really P₄O₁₀); a very powerful drying agent.", J_O2, molecule = "p4o10"),
            network("SiO2", "二氧化硅", "Silicon dioxide", "沙子、石英、水晶的主要成分；每个 Si 连 4 个 O，整块晶体连成一体。光导纤维就是它。", "The main part of sand, quartz and rock crystal; every Si is joined to four O through the whole crystal. Optical fibre is made of it.", both(H_SI, X_COVALENT), crystal = "sio2"),
            molecular("ClO2", "二氧化氯", "Chlorine dioxide", "黄绿色气体，高效的自来水消毒剂。", "A yellow-green gas and an efficient disinfectant for tap water.", H_CL, molecule = "clo2"),
            molecular("Cl2O7", "七氧化二氯", "Dichlorine heptoxide", "高氯酸的酸酐；这里氯显最高价 +7。", "The anhydride of perchloric acid; chlorine has its highest oxidation state, +7.", G_HAL, molecule = "cl2o7"),
            molecular("OF2", "二氟化氧", "Oxygen difluoride", "氧显 +2 价的少见例子：氟得电子的能力比氧还强。", "A rare case of oxygen at +2: fluorine attracts electrons more strongly than oxygen.", G_HAL, "of2"),
            molecular("XeO3", "三氧化氙", "Xenon trioxide", "无色晶体，极易爆炸。", "Colourless crystals that explode very easily.", G_NOBLE, molecule = "xeo3"),
            network("B2O3", "氧化硼", "Boron trioxide", "玻璃状固体；加进玻璃里得到耐热的硼硅玻璃（烧杯、试管的材料）。", "A glassy solid; added to glass it gives heat-resistant borosilicate glass, the material of beakers and test tubes.", G_B),
            // ---- oxides of metals ------------------------------------------------------------------
            ionic("Na2O", "氧化钠", "Sodium oxide", "钠在常温下和氧气反应的产物，白色固体。", "The white solid formed when sodium meets oxygen at room temperature.", H_NA, crystal = "na2o"),
            ionic("Na2O2", "过氧化钠", "Sodium peroxide", "钠在空气中燃烧的产物，淡黄色；能和 CO₂、水反应放出氧气，用在呼吸面具和潜水艇里。", "Pale yellow, formed when sodium burns in air; it gives oxygen with CO₂ and water, so it is used in breathing masks and submarines.", H_NA),
            ionic("Li2O", "氧化锂", "Lithium oxide", "锂在空气中燃烧主要生成它（不像钠那样生成过氧化物）。", "The main product when lithium burns in air (it does not form a peroxide as sodium does).", G_ALKALI, crystal = "li2o"),
            ionic("K2O", "氧化钾", "Potassium oxide", "化肥的含钾量习惯上折算成 K₂O 来表示。", "The potassium content of fertilisers is by custom quoted as K₂O.", G_ALKALI, crystal = "k2o"),
            ionic("KO2", "超氧化钾", "Potassium superoxide", "钾在空气中燃烧的产物，橙黄色；吸收 CO₂ 放出 O₂，用在矿井和航天的供氧装置里。", "Orange-yellow, formed when potassium burns in air; it absorbs CO₂ and gives O₂ in the oxygen supplies of mines and spacecraft.", G_ALKALI),
            ionic("MgO", "氧化镁", "Magnesium oxide", "镁条燃烧生成的白色粉末；熔点 2852 ℃，用作耐火材料。", "The white powder left when magnesium burns; melting at 2852 °C, it is a refractory material.", J_O2, crystal = "mgo"),
            ionic("CaO", "氧化钙", "Calcium oxide", "俗称生石灰；遇水放出大量的热变成熟石灰，用作食品干燥剂。", "Quicklime; with water it gives out much heat and becomes slaked lime. Used to keep food dry.", J_ACID, crystal = "cao"),
            ionic("BaO", "氧化钡", "Barium oxide", "白色固体，和水化合成氢氧化钡。", "A white solid that combines with water to give barium hydroxide.", G_ALKALINE, crystal = "bao"),
            ionic("BaO2", "过氧化钡", "Barium peroxide", "早期用它和稀硫酸反应来制过氧化氢。", "Hydrogen peroxide was first made from it and dilute sulfuric acid.", G_ALKALINE),
            ionic("Al2O3", "氧化铝", "Aluminium oxide", "铝表面那层致密的保护膜；天然晶体叫刚玉，含少量杂质就是红宝石、蓝宝石。既能和酸反应，也能和强碱反应。", "The dense film that protects aluminium; the natural crystal is corundum, and with traces of impurity it is ruby or sapphire. It reacts with both acids and strong bases.", H_ALLOY, crystal = "al2o3"),
            ionic("FeO", "氧化亚铁", "Iron(II) oxide", "黑色粉末，不稳定，在空气中受热变成 Fe₃O₄。", "A black powder, unstable: heated in air it turns into Fe₃O₄.", H_FE, crystal = "feo"),
            ionic("Fe2O3", "氧化铁", "Iron(III) oxide", "红棕色，俗称铁红；赤铁矿和铁锈的主要成分，用作红色颜料。", "Red-brown; the main part of haematite and of rust, and a red pigment.", H_FE, crystal = "fe2o3"),
            ionic("Fe3O4", "四氧化三铁", "Iron(II,III) oxide", "黑色、有磁性；铁丝在氧气里燃烧的产物，磁铁矿的主要成分。", "Black and magnetic; formed when iron wire burns in oxygen, and the main part of magnetite.", both(J_O2, H_FE), crystal = "fe3o4"),
            ionic("CuO", "氧化铜", "Copper(II) oxide", "黑色固体；铜在空气中加热生成它。", "A black solid, formed when copper is heated in air.", J_METAL, crystal = "cuo"),
            ionic("Cu2O", "氧化亚铜", "Copper(I) oxide", "砖红色固体；用新制氢氧化铜检验醛基（葡萄糖）时出现的沉淀就是它。", "A brick-red solid: the precipitate seen when an aldehyde (glucose) is tested with fresh copper(II) hydroxide.", H_ORG, crystal = "cu2o"),
            ionic("ZnO", "氧化锌", "Zinc oxide", "白色粉末，用在防晒霜、橡胶和白色颜料里。", "A white powder used in sunscreen, rubber and white pigment.", G_ZN, crystal = "zno"),
            ionic("TiO2", "二氧化钛", "Titanium dioxide", "俗称钛白，最常用的白色颜料；在光照下能催化分解有机物和水。", "Titanium white, the commonest white pigment; under light it catalyses the breakdown of organic matter and of water.", G_TI, crystal = "tio2"),
            ionic("MnO2", "二氧化锰", "Manganese dioxide", "黑色粉末；过氧化氢、氯酸钾分解制氧气的催化剂，干电池的正极材料。", "A black powder; the catalyst for making oxygen from hydrogen peroxide or potassium chlorate, and the positive electrode of dry cells.", J_O2, crystal = "mno2"),
            ionic("Cr2O3", "三氧化二铬", "Chromium(III) oxide", "绿色固体，俗称铬绿，用作颜料。", "A green solid used as the pigment chrome green.", G_CR, crystal = "cr2o3"),
            ionic("V2O5", "五氧化二钒", "Vanadium pentoxide", "橙黄色固体；工业制硫酸时把 SO₂ 氧化成 SO₃ 的催化剂。", "An orange-yellow solid; the catalyst that oxidises SO₂ to SO₃ in making sulfuric acid.", both(H_S, G_V), crystal = "v2o5"),
            ionic("WO3", "三氧化钨", "Tungsten trioxide", "黄色固体；用氢气还原它得到金属钨。通电能变色，用在调光玻璃上。", "A yellow solid; reducing it with hydrogen gives tungsten metal. It changes colour under a voltage and is used in smart glass.", G_CR),
            ionic("PbO", "氧化铅", "Lead(II) oxide", "黄色固体，俗称密陀僧；用于制铅玻璃。", "A yellow solid, litharge; used in lead glass.", G_SN, crystal = "pbo"),
            ionic("PbO2", "二氧化铅", "Lead dioxide", "棕黑色固体；铅蓄电池的正极。", "A dark brown solid; the positive plate of the lead–acid battery.", G_SN, crystal = "pbo2"),
            ionic("SnO2", "二氧化锡", "Tin dioxide", "锡石的主要成分，炼锡的原料；也用在气体传感器里。", "The main part of cassiterite, the ore of tin; also used in gas sensors.", G_SN, crystal = "sno2"),
            ionic("HgO", "氧化汞", "Mercury(II) oxide", "红色粉末，加热分解成汞和氧气。拉瓦锡就是用它研究出空气的成分。", "A red powder that splits into mercury and oxygen on heating. Lavoisier used it to work out what air is made of.", J_O2),
            ionic("Ag2O", "氧化银", "Silver oxide", "棕黑色固体，受热分解成银和氧气；纽扣电池的正极。", "A dark brown solid that splits into silver and oxygen on heating; the positive electrode of button cells.", G_CU),
            ionic("UO2", "二氧化铀", "Uranium dioxide", "黑色陶瓷块，核电站燃料棒里装的就是它。", "Black ceramic pellets: the fuel inside the rods of nuclear power stations.", G_AN, crystal = "uo2"),
            // ---- halides ---------------------------------------------------------------------------
            ionic("NaCl", "氯化钠", "Sodium chloride", "食盐。钠原子把 1 个电子给氯原子，Na⁺ 和 Cl⁻ 一个挨一个排成晶体。", "Table salt. Each sodium atom gives one electron to a chlorine atom, and the Na⁺ and Cl⁻ ions stack into a crystal.", both(H_BOND, X_IONIC), crystal = "nacl"),
            ionic("NaF", "氟化钠", "Sodium fluoride", "含氟牙膏里的氟来源之一，能让牙釉质更耐酸。", "One source of the fluoride in toothpaste; it makes tooth enamel more resistant to acid.", G_HAL, crystal = "naf"),
            ionic("NaBr", "溴化钠", "Sodium bromide", "白色晶体；往它的溶液里通氯气，会置换出溴。", "White crystals; chlorine passed into its solution sets bromine free.", H_PERIODIC, crystal = "nabr"),
            ionic("NaI", "碘化钠", "Sodium iodide", "白色晶体；掺铊的碘化钠晶体用来探测 γ 射线。", "White crystals; thallium-doped sodium iodide crystals detect gamma rays.", G_HAL, crystal = "nai"),
            ionic("LiF", "氟化锂", "Lithium fluoride", "离子键很强，熔点 848 ℃；对紫外线透明，用作光学窗口。", "Very strongly ionic, melting at 848 °C; transparent to ultraviolet light and used for optical windows.", G_ALKALI, crystal = "lif"),
            ionic("KCl", "氯化钾", "Potassium chloride", "最常用的钾肥；低钠盐里用它代替一部分食盐。", "The commonest potash fertiliser; it replaces part of the salt in low-sodium salt.", J_SALT, crystal = "kcl"),
            ionic("KBr", "溴化钾", "Potassium bromide", "对红外线透明，红外光谱实验里用它压片装样品。", "Transparent to infrared light: samples for infrared spectra are pressed into discs of it.", G_HAL, crystal = "kbr"),
            ionic("KI", "碘化钾", "Potassium iodide", "加碘盐里碘的来源之一；淀粉碘化钾试纸遇氯气变蓝。", "One source of the iodine in iodised salt; starch–iodide paper turns blue in chlorine.", H_PERIODIC, crystal = "ki"),
            ionic("CsCl", "氯化铯", "Caesium chloride", "和食盐一样是 1:1 的离子化合物，晶体结构却不同：每个离子周围有 8 个带相反电荷的离子。", "A 1:1 ionic compound like salt, yet with a different crystal structure: every ion has eight ions of the opposite charge around it.", X_IONIC, crystal = "cscl"),
            ionic("MgCl2", "氯化镁", "Magnesium chloride", "海水里含量仅次于食盐的盐；电解熔融的氯化镁得到金属镁。点豆腐的卤水主要成分也是它。", "The second most abundant salt in sea water; electrolysing the molten salt gives magnesium. It is also the coagulant used to set tofu.", H_RES),
            ionic("CaCl2", "氯化钙", "Calcium chloride", "极易吸水，用作干燥剂和融雪剂。", "Takes up water very readily: a drying agent and a de-icer for roads.", G_ALKALINE),
            ionic("CaF2", "氟化钙", "Calcium fluoride", "天然矿物叫萤石，是制氢氟酸的原料；有些萤石在紫外线下会发光（荧光一词由此而来）。", "The mineral fluorite, the raw material for hydrofluoric acid; some fluorite glows under ultraviolet light, which is where the word fluorescence comes from.", both(X_IONIC, G_ALKALINE), crystal = "caf2"),
            molecular("AlCl3", "氯化铝", "Aluminium chloride", "虽然是金属和非金属组成的，却是共价化合物：气态时两个分子结合成 Al₂Cl₆，熔融时不导电。", "Although made of a metal and a non-metal it is covalent: in the gas two molecules join as Al₂Cl₆, and the melt does not conduct.", both(H_BOND, G_AL), molecule = "al2cl6"),
            ionic("FeCl2", "氯化亚铁", "Iron(II) chloride", "溶液浅绿色；铁和盐酸反应得到它。", "Its solution is pale green; formed from iron and hydrochloric acid.", H_FE),
            ionic("FeCl3", "氯化铁", "Iron(III) chloride", "铁在氯气中燃烧的产物；溶液棕黄色，能腐蚀铜，用来刻蚀电路板。带明显的共价性，气态时是 Fe₂Cl₆。", "Formed when iron burns in chlorine; its brown-yellow solution dissolves copper and etches circuit boards. It is markedly covalent: the vapour is Fe₂Cl₆.", H_FE, crystal = "fecl3"),
            ionic("CuCl2", "氯化铜", "Copper(II) chloride", "铜在氯气中燃烧冒出棕黄色的烟就是它；浓溶液绿色，稀溶液蓝色。", "The brown-yellow smoke of copper burning in chlorine; its concentrated solution is green, the dilute one blue.", H_CL),
            ionic("CuCl", "氯化亚铜", "Copper(I) chloride", "白色固体，难溶于水；有机合成的催化剂。", "A white solid, insoluble in water; a catalyst in organic synthesis.", G_CU, crystal = "cucl"),
            ionic("AgCl", "氯化银", "Silver chloride", "白色沉淀，不溶于稀硝酸：检验氯离子靠的就是它。", "A white precipitate that does not dissolve in dilute nitric acid: this is the test for chloride ions.", H_CL, crystal = "agcl"),
            ionic("AgBr", "溴化银", "Silver bromide", "淡黄色固体，见光分解出银：胶卷和相纸的感光材料。", "A pale yellow solid that light breaks down to silver: the light-sensitive material of film and photographic paper.", G_CU, crystal = "agbr"),
            ionic("AgI", "碘化银", "Silver iodide", "黄色固体；晶体结构和冰相近，撒进云里做人工降雨的晶核。", "A yellow solid; its crystal structure is close to that of ice, so it seeds clouds for artificial rain.", G_CU, crystal = "agi"),
            ionic("ZnCl2", "氯化锌", "Zinc chloride", "极易溶于水；焊接时用它的溶液除去金属表面的氧化物。", "Extremely soluble in water; its solution cleans oxide off metal before soldering.", G_ZN),
            molecular("HgCl2", "氯化汞", "Mercury(II) chloride", "俗称升汞，剧毒；是直线形的共价分子，水溶液几乎不导电。", "Corrosive sublimate, very toxic; a linear covalent molecule whose solution hardly conducts.", G_ZN, molecule = "hgcl2"),
            molecular("Hg2Cl2", "氯化亚汞", "Mercury(I) chloride", "俗称甘汞；两个汞原子直接相连（Hg—Hg）。用在甘汞电极里。", "Calomel; its two mercury atoms are bonded to each other (Hg–Hg). Used in the calomel electrode.", G_ZN),
            ionic("PbI2", "碘化铅", "Lead(II) iodide", "金黄色沉淀；热溶液冷却时析出闪亮的金色片状晶体（「黄金雨」实验）。", "A golden-yellow precipitate; a hot solution deposits glittering gold flakes as it cools (the \"golden rain\" experiment).", G_SN),
            molecular("SnCl4", "四氯化锡", "Tin(IV) chloride", "无色发烟液体，是共价分子。", "A colourless fuming liquid made of covalent molecules.", G_SN, molecule = "sncl4"),
            molecular("TiCl4", "四氯化钛", "Titanium tetrachloride", "无色液体，在潮湿空气里冒白烟；用镁还原它得到金属钛。", "A colourless liquid that fumes in moist air; reducing it with magnesium gives titanium metal.", G_TI, molecule = "ticl4"),
            molecular("CCl4", "四氯化碳", "Carbon tetrachloride", "不溶于水的无色液体，能把碘和溴从水里萃取出来。", "A colourless liquid, insoluble in water, that extracts iodine and bromine from water.", H_ORG, "ccl4"),
            molecular("CF4", "四氟化碳", "Carbon tetrafluoride", "极不活泼的气体；芯片工厂用它刻蚀硅。", "An extremely inert gas; chip plants etch silicon with it.", G_C, "cf4"),
            molecular("SiCl4", "四氯化硅", "Silicon tetrachloride", "遇水冒白烟；提纯后用氢气还原可得高纯硅。", "Fumes in moist air; purified and reduced with hydrogen it gives pure silicon.", G_SI, "sicl4"),
            molecular("SiF4", "四氟化硅", "Silicon tetrafluoride", "氢氟酸腐蚀玻璃时放出的气体。", "The gas given off when hydrofluoric acid etches glass.", G_SI, "sif4"),
            molecular("PCl3", "三氯化磷", "Phosphorus trichloride", "磷在不足量的氯气里燃烧生成它，是无色液体。", "A colourless liquid formed when phosphorus burns in a limited supply of chlorine.", G_P, "pcl3"),
            molecular("PCl5", "五氯化磷", "Phosphorus pentachloride", "磷在足量的氯气里燃烧生成它，是淡黄色固体。", "A pale yellow solid formed when phosphorus burns in plenty of chlorine.", G_P, "pcl5"),
            molecular("PF3", "三氟化磷", "Phosphorus trifluoride", "无色无味的有毒气体：像一氧化碳一样能和血红蛋白里的铁结合。", "A colourless, odourless, toxic gas: like carbon monoxide it binds to the iron of haemoglobin.", G_P, "pf3"),
            molecular("PF5", "五氟化磷", "Phosphorus pentafluoride", "无色气体，分子是三角双锥；和氟化锂反应生成锂离子电池电解液里的 LiPF₆。", "A colourless gas with trigonal-bipyramidal molecules; with lithium fluoride it gives LiPF₆, the salt in lithium-ion battery electrolyte.", G_P, "pf5"),
            molecular("SF6", "六氟化硫", "Sulfur hexafluoride", "极不活泼、比空气重 5 倍的气体，高压开关里的绝缘气。", "An extremely inert gas five times denser than air: the insulating gas of high-voltage switchgear.", G_S, "sf6"),
            molecular("BF3", "三氟化硼", "Boron trifluoride", "硼周围只有 6 个电子，很容易再接受一对：常用的催化剂。", "Boron has only six electrons around it and readily accepts another pair: a common catalyst.", both(X_SHAPE, G_B), "bf3"),
            molecular("BeCl2", "氯化铍", "Beryllium chloride", "气态分子是直线形；铍虽是金属，氯化铍却是共价化合物。", "The gas-phase molecule is linear; beryllium is a metal, yet its chloride is covalent.", both(X_SHAPE, G_ALKALINE), "becl2"),
            molecular("NF3", "三氟化氮", "Nitrogen trifluoride", "稳定的无色气体；芯片和面板工厂用它清洗设备。", "A stable colourless gas; chip and display plants clean their equipment with it.", G_N, "nf3"),
            molecular("NCl3", "三氯化氮", "Nitrogen trichloride", "黄色油状液体，极易爆炸。泳池的「消毒水味」有一部分来自它。", "A yellow oily liquid that explodes very easily. Part of the \"swimming-pool smell\" is due to it.", G_N, molecule = "ncl3"),
            molecular("ClF3", "三氟化氯", "Chlorine trifluoride", "卤素之间也能化合。氧化性极强，能点燃沙子和石棉。", "Halogens also combine with each other. An extremely strong oxidiser: it sets fire to sand and asbestos.", G_HAL, "clf3"),
            molecular("ICl", "一氯化碘", "Iodine monochloride", "红棕色，27 ℃ 就熔化；卤素互化物。有机分析里用它测定油脂的不饱和程度（碘值）。", "Red-brown, melting at 27 °C; an interhalogen. It measures how unsaturated a fat is (the iodine value).", G_HAL, molecule = "icl"),
            molecular("XeF2", "二氟化氙", "Xenon difluoride", "无色晶体。稀有气体也能形成化合物。", "Colourless crystals. Even a noble gas can form compounds.", G_NOBLE, "xef2"),
            molecular("XeF4", "四氟化氙", "Xenon tetrafluoride", "氙和氟加热直接化合，1962 年首次得到。", "Made directly by heating xenon with fluorine, first in 1962.", G_NOBLE, "xef4"),
            molecular("XeF6", "六氟化氙", "Xenon hexafluoride", "无色晶体，氙的氟化物里氧化性最强的一个。", "Colourless crystals, the strongest oxidiser of xenon's fluorides.", G_NOBLE),
            molecular("KrF2", "二氟化氪", "Krypton difluoride", "很不稳定，室温下就慢慢分解；比氟气本身还强的氧化剂。", "Very unstable, decomposing slowly even at room temperature; a stronger oxidiser than fluorine itself.", G_NOBLE, molecule = "krf2"),
            molecular("UF6", "六氟化铀", "Uranium hexafluoride", "56 ℃ 就升华成气体。浓缩铀靠的就是它：含铀-235 的分子稍轻一点，在离心机里被分出来。", "Sublimes to a gas at 56 °C. Uranium is enriched through it: molecules with uranium-235 are slightly lighter and are separated in centrifuges.", G_AN, molecule = "uf6"),
            // ---- sulfides, selenides ---------------------------------------------------------------
            ionic("Na2S", "硫化钠", "Sodium sulfide", "溶液显强碱性；用于皮革脱毛和处理含重金属的废水。", "Its solution is strongly alkaline; used to unhair hides and to treat waste water containing heavy metals.", G_S, crystal = "na2s"),
            ionic("FeS", "硫化亚铁", "Iron(II) sulfide", "铁粉和硫粉混合加热生成的黑色固体；和稀酸反应放出硫化氢。", "The black solid formed on heating iron filings with sulfur; with dilute acid it gives hydrogen sulfide.", H_S),
            ionic("FeS2", "二硫化亚铁", "Iron disulfide", "黄铁矿，金黄色、有金属光泽，俗称「愚人金」；制硫酸的原料。", "Pyrite, brassy yellow with a metallic lustre: \"fool's gold\"; a raw material for sulfuric acid.", H_S, crystal = "fes2"),
            ionic("Cu2S", "硫化亚铜", "Copper(I) sulfide", "铜和硫加热生成的黑色固体：硫的氧化性不强，只能把铜氧化到 +1 价。", "The black solid formed on heating copper with sulfur: sulfur is a mild oxidiser and takes copper only to +1.", H_S),
            ionic("CuS", "硫化铜", "Copper(II) sulfide", "黑色沉淀，连稀硫酸、稀盐酸都溶不了它。", "A black precipitate that not even dilute sulfuric or hydrochloric acid dissolves.", G_CU, crystal = "cus"),
            ionic("ZnS", "硫化锌", "Zinc sulfide", "闪锌矿的主要成分；掺入少量铜或银后受激发会发光，用在荧光屏和夜光材料里。", "The main part of zinc blende; with a trace of copper or silver it glows when excited, as in screens and luminous paint.", G_ZN, crystal = "zns"),
            ionic("CdS", "硫化镉", "Cadmium sulfide", "黄色固体，颜料「镉黄」；也是光敏电阻的材料。", "A yellow solid, the pigment cadmium yellow; also the material of light-dependent resistors.", G_ZN, crystal = "cds"),
            ionic("CdSe", "硒化镉", "Cadmium selenide", "做成几纳米大的颗粒（量子点）后，颗粒越小发出的光越蓝。量子点获得 2023 年诺贝尔化学奖。", "Made into particles a few nanometres across (quantum dots), the smaller the particle the bluer its light. Quantum dots won the 2023 Nobel Prize in Chemistry.", both(G_SE, L10n("诺贝尔奖委员会 2023 年化学奖公告", "Nobel Committee, Chemistry Prize announcement 2023")), crystal = "cdse"),
            ionic("HgS", "硫化汞", "Mercury(II) sulfide", "红色的叫朱砂，古代的红色颜料和印泥。汞洒了撒硫粉，就是让它变成硫化汞。", "The red form is cinnabar, the red pigment and seal ink of antiquity. Sulfur is sprinkled on spilt mercury to turn it into this.", G_ZN),
            ionic("PbS", "硫化铅", "Lead(II) sulfide", "方铅矿，炼铅的主要矿石；最早的矿石收音机用它做检波器。", "Galena, the main ore of lead; the first crystal radios used it as the detector.", G_SN, crystal = "pbs"),
            ionic("Ag2S", "硫化银", "Silver sulfide", "银器变黑，就是表面生成了它。", "Silverware turns black because this forms on its surface.", G_CU),
            network("MoS2", "二硫化钼", "Molybdenum disulfide", "辉钼矿；像石墨一样一层一层的，层间容易滑动，是固体润滑剂。剥成单层后是研究很热的二维半导体。", "Molybdenite; layered like graphite, its layers slide easily, making it a solid lubricant. Peeled to a single layer it is a much-studied two-dimensional semiconductor.", G_CR),
            molecular("CS2", "二硫化碳", "Carbon disulfide", "易挥发、易燃的液体，能溶解硫和白磷。", "A volatile, flammable liquid that dissolves sulfur and white phosphorus.", G_C, "cs2"),
            molecular("P4S3", "三硫化四磷", "Tetraphosphorus trisulfide", "「随处划」火柴头里的可燃物。", "The fuel in the heads of strike-anywhere matches.", G_P),
            // ---- nitrides, carbides, phosphides ----------------------------------------------------
            ionic("Mg3N2", "氮化镁", "Magnesium nitride", "镁在空气里燃烧时，除了氧化镁还生成少量氮化镁；遇水放出氨气。", "When magnesium burns in air a little of this forms beside the oxide; with water it gives ammonia.", G_ALKALINE),
            ionic("Li3N", "氮化锂", "Lithium nitride", "锂是唯一在常温下就能和氮气直接化合的碱金属。", "Lithium is the only alkali metal that combines with nitrogen at room temperature.", G_ALKALI, crystal = "li3n"),
            ionic("NaN3", "叠氮化钠", "Sodium azide", "汽车安全气囊里的气体发生剂：受撞击后瞬间分解出大量氮气。剧毒。", "The gas generator in car airbags: on impact it decomposes at once into a large volume of nitrogen. Very toxic.", G_N, crystal = "nan3"),
            network("Si3N4", "氮化硅", "Silicon nitride", "又硬又耐高温的陶瓷，用来做轴承滚珠和发动机部件。", "A hard ceramic that withstands high temperature, used for bearing balls and engine parts.", H_SI, crystal = "si3n4"),
            network("BN", "氮化硼", "Boron nitride", "和碳是等电子体：六方氮化硼像石墨，又白又滑；立方氮化硼像金刚石，硬度仅次于金刚石。", "Isoelectronic with carbon: hexagonal boron nitride is like graphite, white and slippery; cubic boron nitride is like diamond and second only to it in hardness.", G_B, crystal = "bn"),
            network("AlN", "氮化铝", "Aluminium nitride", "导热好又绝缘的陶瓷，用作芯片的散热基板。", "A ceramic that conducts heat well yet insulates, used as a heat-spreading base for chips.", G_AL, crystal = "aln"),
            network("GaN", "氮化镓", "Gallium nitride", "蓝光 LED 的材料（2014 年诺贝尔物理学奖），白光 LED 灯由此而来；快充充电器里用的也是它。", "The material of the blue LED (Nobel Prize in Physics, 2014), which made white LED lighting possible; also used in fast chargers.", both(G_AL, L10n("诺贝尔奖委员会 2014 年物理学奖公告", "Nobel Committee, Physics Prize announcement 2014")), crystal = "gan"),
            metallic("TiN", "氮化钛", "Titanium nitride", "金黄色、非常硬；钻头和刀具上那层金色涂层就是它。", "Golden yellow and very hard: the gold-coloured coating on drill bits and cutting tools.", G_TI, crystal = "tin"),
            network("SiC", "碳化硅", "Silicon carbide", "俗称金刚砂，结构和金刚石相似，硬度很高；用作磨料，也是电动车里的耐高压半导体。", "Carborundum, with a diamond-like structure and great hardness; an abrasive, and a high-voltage semiconductor in electric cars.", both(H_SI, X_COVALENT), crystal = "sic"),
            ionic("CaC2", "碳化钙", "Calcium carbide", "俗称电石；遇水放出乙炔，从前的矿灯就靠它。", "Calcium carbide; with water it gives acetylene, the fuel of old miners' lamps.", G_C),
            ionic("Al4C3", "碳化铝", "Aluminium carbide", "黄色固体，遇水放出甲烷。", "A yellow solid that gives methane with water.", G_C, crystal = "al4c3"),
            metallic("Fe3C", "碳化三铁", "Iron carbide", "又叫渗碳体，又硬又脆；钢里碳的主要存在形式，它的多少和分布决定了钢的硬度。", "Cementite, hard and brittle; the form most of the carbon in steel takes, and its amount and distribution set the steel's hardness.", G_FE),
            metallic("WC", "碳化钨", "Tungsten carbide", "硬度接近金刚石；和钴烧结成硬质合金，做钻头、刀具和圆珠笔的笔珠。", "Nearly as hard as diamond; sintered with cobalt it makes drill bits, cutting tools and the balls of ballpoint pens.", G_CR, crystal = "wc"),
            network("B4C", "碳化硼", "Boron carbide", "最硬的材料之一，又很轻，用于防弹装甲；也能吸收中子，用在核反应堆的控制棒里。", "One of the hardest materials and very light, used in body armour; it also absorbs neutrons in reactor control rods.", G_B),
            network("C3N4", "氮化碳", "Carbon nitride", "石墨相氮化碳是黄色粉末，不含金属，在可见光下就能催化水分解出氢气（2009 年首次报道）。", "Graphitic carbon nitride is a yellow, metal-free powder that splits water to hydrogen under visible light (first reported in 2009).", L10n("Wang 等，Nature Materials 8, 76–80 (2009)，doi:10.1038/nmat2317", "Wang et al., Nature Materials 8, 76–80 (2009), doi:10.1038/nmat2317")),
            network("GaAs", "砷化镓", "Gallium arsenide", "电子在里面跑得比在硅里快；手机的射频芯片、激光器和卫星上的太阳能电池用它。", "Electrons move faster in it than in silicon; used in phone radio chips, lasers and the solar cells of satellites.", G_AL, crystal = "gaas"),
            network("InP", "磷化铟", "Indium phosphide", "光纤通信里激光器和探测器的材料。", "The material of the lasers and detectors in fibre-optic communication.", G_AL, crystal = "inp"),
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
            intermetallic("LaNi5", "镧镍合金", "Lanthanum–nickel alloy", "储氢合金：能大量吸收氢气，稍一加热又放出来；镍氢电池的负极材料。", "A hydrogen-storage alloy: it soaks up large amounts of hydrogen and releases it on gentle heating; the negative electrode of nickel–metal hydride batteries.", H_ALLOY, crystal = "lani5"),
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
            alloy("Pt", "Ir", "铂铱合金", "Platinum–iridium alloy", "又硬又耐腐蚀。国际千克原器是用 90% 铂、10% 铱的合金做的，1889 年由第一届国际计量大会批准；2019 年 5 月 20 日千克改用新定义之前，「千克」由它的质量定义。", "Hard and corrosion-resistant. The International Prototype Kilogram is made of an alloy of 90% platinum and 10% iridium and was sanctioned by the first General Conference on Weights and Measures in 1889; its mass defined the kilogram until the revised definition came into force on 20 May 2019.", both(G_NI, BIPM_IPK)),
            alloy("Pt", "Rh", "铂铑合金", "Platinum–rhodium alloy", "工业上把氨氧化成一氧化氮（制硝酸的第一步）用的催化剂网；也用作高温热电偶。", "The catalyst gauze that oxidises ammonia to nitric oxide (the first step to nitric acid); also used for high-temperature thermocouples.", both(H_N, G_NI)),
            alloy("Ga", "In", "镓铟合金", "Gallium–indium alloy", "熔点约 16 ℃，常温下是无毒的液态金属；用于柔性电路和散热。", "Melting near 16 °C, it is a non-toxic liquid metal at room temperature, used in flexible circuits and cooling.", G_AL),
            alloy("Co", "Cr", "钴铬合金", "Cobalt–chromium alloy", "耐磨、耐腐蚀，用来做人造关节和牙科修复体。", "Wear- and corrosion-resistant: used for artificial joints and dental restorations.", G_CO),
            alloy("Bi", "Sn", "低熔点合金", "Fusible alloy", "含铋的合金熔点很低（有的不到 100 ℃），用在保险丝和自动喷淋头里。", "Alloys with bismuth melt very low (some below 100 °C) and are used in fuses and automatic sprinkler heads.", both(G_SN, WIKI_SPRINKLER)),
            // ---- v1.69.0: more compounds of the heavier and rarer elements ----------------------------
            molecular("As2O3", "三氧化二砷", "Arsenic trioxide", "白色粉末，剧毒，古时叫砒霜；现在在医生手里用来治疗一种白血病（急性早幼粒细胞白血病）。", "A white powder and a notorious poison; today, in doctors' hands, it treats one kind of leukaemia (acute promyelocytic leukaemia).", G_AS),
            molecular("Sb2O3", "三氧化二锑", "Antimony trioxide", "白色粉末，加进塑料和织物里帮助阻燃。", "A white powder added to plastics and fabrics to help make them flame-retardant.", G_AS),
            molecular("As4S4", "雄黄", "Realgar", "橘红色的矿物，由 As₄S₄ 笼状分子组成；端午节的雄黄酒里放的就是它，有毒。", "An orange-red mineral made of cage-shaped As₄S₄ molecules; the realgar wine of the Dragon Boat Festival contains it. Toxic.", G_AS),
            network("As2S3", "雌黄", "Orpiment", "柠檬黄色的矿物，古代的黄色颜料；从前用它涂改写错的字，「信口雌黄」由此而来。", "A lemon-yellow mineral and an ancient yellow pigment; in old China it was used to paint over writing mistakes.", G_AS),
            network("Sb2S3", "三硫化二锑", "Antimony trisulfide", "辉锑矿，炼锑的主要矿石；安全火柴的火柴头里有它，古代也用作画眼线的黑色颜料。", "Stibnite, the main ore of antimony; it is in the heads of safety matches and was the black eye paint of the ancient world.", G_AS),
            molecular("SbF5", "五氟化锑", "Antimony pentafluoride", "黏稠的无色液体；和氟化氢或氟磺酸混合，得到比纯硫酸还强上亿倍的「超强酸」。", "A viscous colourless liquid; mixed with hydrogen fluoride or fluorosulfuric acid it gives superacids, more than a hundred million times stronger than pure sulfuric acid.", G_AS),
            network("Bi2Te3", "碲化铋", "Bismuth telluride", "热电材料：通上电流，一面变冷一面变热，用在车载小冰箱和芯片的制冷片里。", "A thermoelectric material: pass a current and one face cools while the other warms; used in portable coolers and chip-cooling modules.", G_AS),
            molecular("OsO4", "四氧化锇", "Osmium tetroxide", "淡黄色晶体，约 40 ℃ 就熔化，容易挥发，蒸气剧毒、伤眼睛；电子显微镜制样时用它给生物组织染色。", "Pale yellow crystals that melt at about 40 °C and evaporate easily; the vapour is very toxic and attacks the eyes. It stains biological tissue for electron microscopy.", G_FE),
            ionic("ZrO2", "二氧化锆", "Zirconium dioxide", "又硬又耐高温的白色陶瓷：陶瓷刀、假牙、汽车的氧传感器；立方晶型的还用来仿钻石。", "A hard white ceramic that stands great heat: ceramic knives, dental crowns, the oxygen sensors of cars; its cubic form imitates diamond.", G_TI),
            ionic("HfO2", "二氧化铪", "Hafnium dioxide", "2007 年起，电脑芯片的晶体管里用它代替二氧化硅做绝缘层，漏电更少。", "Since 2007 it has replaced silicon dioxide as the insulating layer in the transistors of computer chips, where it leaks less current.", G_TI),
            ionic("Ta2O5", "五氧化二钽", "Tantalum pentoxide", "钽电容里那层极薄的绝缘膜；手机和电脑里有很多这样的小电容。", "The very thin insulating film inside tantalum capacitors, many of which sit in every phone and computer.", G_V),
            ionic("CeO2", "二氧化铈", "Cerium dioxide", "淡黄色粉末，抛光玻璃和镜片用；在汽车尾气催化转化器里负责储存和释放氧。", "A pale yellow powder used to polish glass and lenses; in a car's catalytic converter it stores and releases oxygen.", G_LN),
            ionic("Eu2O3", "氧化铕", "Europium oxide", "少量掺进氧化钇里，受激发时发出鲜红的光：彩电和节能灯的红色荧光粉。", "A little of it in yttrium oxide glows bright red when excited: the red phosphor of colour televisions and energy-saving lamps.", G_LN),
            ionic("Y2O3", "氧化钇", "Yttrium oxide", "红色荧光粉的基质；加进二氧化锆里能把它稳定在立方晶型。", "The host of the red phosphor; added to zirconium dioxide it keeps it in the cubic form.", G_LA),
            ionic("In2O3", "氧化铟", "Indium oxide", "掺入少量锡就是氧化铟锡（ITO）：既透明又导电，触摸屏和液晶屏的电极都用它。", "With a little tin it is indium tin oxide (ITO): transparent yet conducting, the electrode of touch screens and liquid-crystal displays.", G_AL),
            network("GeO2", "二氧化锗", "Germanium dioxide", "掺进石英玻璃里能提高折射率，光纤中间传光的纤芯就是这样做的。", "Added to silica glass it raises the refractive index: this is how the light-carrying core of an optical fibre is made.", G_SN),
            ionic("ThO2", "二氧化钍", "Thorium dioxide", "熔点约 3390 ℃，是熔点最高的氧化物；从前的汽灯纱罩里有它，烧热后发出很亮的白光。", "Melting at about 3390 °C, the highest of any oxide; old gas-lamp mantles contained it and glowed brilliant white when hot.", G_AN),
            ionic("PuO2", "二氧化钚", "Plutonium dioxide", "钚-238 的二氧化物自己会发热；旅行者号探测器和好奇号火星车靠它发的热来发电。", "The dioxide of plutonium-238 keeps itself hot; the Voyager probes and the Curiosity rover make their electricity from its heat.", G_AN),
            molecular("N2O4", "四氧化二氮", "Dinitrogen tetroxide", "无色，和红棕色的二氧化氮互相转化（2NO₂ ⇌ N₂O₄）；用作火箭的氧化剂，和肼类燃料一碰就着。", "Colourless, in equilibrium with brown nitrogen dioxide (2NO₂ ⇌ N₂O₄); a rocket oxidiser that ignites on contact with hydrazine fuels.", G_N),
            molecular("I2O5", "五氧化二碘", "Diiodine pentoxide", "白色固体，常温下就能把一氧化碳定量地氧化成二氧化碳，用来测定空气里的一氧化碳。", "A white solid that oxidises carbon monoxide completely to carbon dioxide at room temperature: used to measure carbon monoxide in air.", G_HAL),
            molecular("IF7", "七氟化碘", "Iodine heptafluoride", "一个碘原子连着七个氟原子，形状是五角双锥：讲七配位时最常举的例子。", "One iodine atom holding seven fluorines in a pentagonal bipyramid: the standard example of seven-coordination.", G_HAL),
            molecular("WF6", "六氟化钨", "Tungsten hexafluoride", "无色气体，密度大约是空气的 10 倍，是最重的气体之一；芯片厂用它在硅片上沉积钨。", "A colourless gas about ten times as dense as air, one of the heaviest gases known; chip makers use it to deposit tungsten on silicon wafers.", G_CR),
            ionic("CoCl2", "氯化钴", "Cobalt(II) chloride", "无水时蓝色，吸了水变粉红色；变色硅胶干燥剂就是靠它指示有没有吸饱水。", "Blue when dry, pink when it has taken up water: it is the indicator in colour-changing silica gel.", G_CO),
            ionic("PdCl2", "氯化钯", "Palladium(II) chloride", "把乙烯氧化成乙醛的瓦克法用它做催化剂；遇到一氧化碳被还原出黑色的钯，可以检验一氧化碳。", "The catalyst of the Wacker process, which oxidises ethylene to acetaldehyde; carbon monoxide reduces it to black palladium, a test for the gas.", G_NI),
            ionic("BaCl2", "氯化钡", "Barium chloride", "可溶于水，有毒；它的溶液遇到硫酸根生成不溶于酸的白色沉淀，用来检验 SO₄²⁻。", "Soluble and toxic; its solution gives a white precipitate, insoluble in acid, with sulfate ions: the test for SO₄²⁻.", H_S),
            ionic("CsI", "碘化铯", "Caesium iodide", "被 X 射线或 γ 射线打中会发出闪光；医院的 X 光平板探测器和粒子探测器里用它。", "It gives a flash of light when struck by X-rays or gamma rays: used in hospital X-ray detectors and particle detectors.", G_ALKALI),
            ionic("CsAu", "金化铯", "Caesium auride", "两种金属组成的，却不是合金而是离子化合物：金从铯那里得到一个电子，成了 Au⁻。", "Made of two metals, yet not an alloy but an ionic compound: gold takes an electron from caesium and becomes Au⁻.", G_CU),
            network("HgI2", "碘化汞", "Mercury(II) iodide", "鲜红色固体，加热到 127 ℃ 以上变成黄色，冷却后又慢慢变回红色。", "A scarlet solid that turns yellow above 127 °C and slowly goes back to red on cooling.", G_ZN),
            network("CdTe", "碲化镉", "Cadmium telluride", "吸光本领很强的半导体，几微米厚的一层就能做成薄膜太阳能电池。", "A semiconductor that absorbs light so strongly that a layer a few micrometres thick makes a thin-film solar cell.", G_ZN),
            network("AlP", "磷化铝", "Aluminium phosphide", "粮仓熏蒸用的药片：遇到潮气放出剧毒的磷化氢，杀死害虫。", "The tablets used to fumigate grain stores: with moisture they give off very toxic phosphine, which kills the pests.", G_AL),
            metallic("MgB2", "二硼化镁", "Magnesium diboride", "很早就有的普通试剂，2001 年才发现它在 39 K 以下超导，在当时是铜氧化物以外最高的。", "A long-known ordinary reagent, found only in 2001 to superconduct below 39 K, then the highest temperature for anything but the copper oxides.", P_MGB2),
            metallic("LaB6", "六硼化镧", "Lanthanum hexaboride", "紫红色晶体，受热时很容易放出电子；电子显微镜里发射电子的阴极常用它。", "Purple-red crystals that give off electrons very readily when hot: the usual electron-emitting cathode of electron microscopes.", G_B),
            metallic("TaC", "碳化钽", "Tantalum carbide", "熔点接近 3900 ℃，是熔点最高的物质之一；加在硬质合金刀具里。", "Melting near 3900 °C, one of the highest melting points of any substance; added to hard-metal cutting tools.", G_C),
            metallic("MoSi2", "二硅化钼", "Molybdenum disilicide", "高温电炉的发热体：表面会生成一层二氧化硅保护膜，在空气里能用到 1700 ℃ 左右。", "The heating elements of high-temperature furnaces: a film of silica forms on the surface and protects it, so it works in air up to about 1700 °C.", G_SI),
            alloy("Os", "Ir", "锇铱合金", "Osmiridium", "天然就有的合金，极硬、耐磨；从前的钢笔尖、唱针和指南针的轴尖用它。", "An alloy found in nature, extremely hard and wear-resistant: once used for fountain-pen tips, gramophone needles and compass pivots.", G_FE),
            // ---- v1.93.0: from OpenStax Chemistry 2e §18.11; the models are in CovalentMolecules ----------
            molecular("BrF3", "三氟化溴", "Bromine trifluoride", "液体。卤素互化物：一个较重的卤素原子以单键连着奇数个较轻的卤素原子，由两种卤素反应得到。", "A liquid. An interhalogen: one atom of the heavier halogen joined by single bonds to an odd number of atoms of the lighter one, made by the reaction of the two halogens.", OS_HAL, "brf3"),
            molecular("BrCl", "氯化溴", "Bromine monochloride", "气体；溴和氯反应得到的卤素互化物。", "A gas; the interhalogen that comes from the reaction of bromine and chlorine.", OS_HAL, "brcl"),
            molecular("IBr", "溴化碘", "Iodine monobromide", "固体；碘和溴反应得到的卤素互化物。", "A solid; the interhalogen that comes from the reaction of iodine and bromine.", OS_HAL, "ibr"),
            molecular("SCl2", "二氯化硫", "Sulfur dichloride", "氯气和硫反应的产物。氟一般把元素氧化到最高价，过量的氟气和硫生成 SF₆；较重的卤素不一定做得到。", "What chlorine gives with sulfur. Fluorine generally oxidises an element to its highest state, and excess fluorine gives SF₆ with sulfur; the heavier halogens may not.", OS_HAL, "scl2"),
            // ---- v1.96.0: from OpenStax Chemistry 2e §18.3 and §18.4; the models are in CovalentMolecules -----
            molecular("BBr3", "三溴化硼", "Boron tribromide", "液体。硼的三卤化物可以由两种单质直接反应制得；分子没有极性，硼是 sp² 杂化，平面三角形。除三氟化硼外，硼的三卤化物遇水容易水解，生成硼酸和相应的氢卤酸。", "A liquid. The boron trihalides can be made by direct reaction of the elements; the molecule is nonpolar and trigonal planar, with sp² boron. Except for the trifluoride, the boron trihalides hydrolyse readily in water to boric acid and the hydrohalic acid.", OS_MET, "bbr3"),
            molecular("SiBr4", "四溴化硅", "Silicon tetrabromide", "硅在高温下和卤素反应，生成易挥发的四卤化物。除四氟化硅外，硅的卤化物对水极其敏感。", "Silicon reacts with the halogens at high temperatures to volatile tetrahalides. Except for the tetrafluoride, silicon halides are extremely sensitive to water.", OS_MET, "sibr4"),
            molecular("SiI4", "四碘化硅", "Silicon tetraiodide", "硅在高温下和卤素反应，生成易挥发的四卤化物。除四氟化硅外，硅的卤化物对水极其敏感。", "Silicon reacts with the halogens at high temperatures to volatile tetrahalides. Except for the tetrafluoride, silicon halides are extremely sensitive to water.", OS_MET, "sii4"),
            molecular("AsBr3", "三溴化砷", "Arsenic tribromide", "固体；砷和液溴化合的产物，砷从 0 价变成 +3 价。", "A solid; what arsenic and liquid bromine combine to, arsenic going from 0 to +3.", OS_NON, "asbr3"),
        )

    // ---- three elements (v1.23.0): acids, bases, salts and everyday organic compounds ----------------------

    private val O3 = pep("高中化学 选择性必修3「有机化学基础」", "Organic Chemistry (Selective Compulsory 3)")
    private val H_ORG4 = pep("高中化学 必修第二册 第七章第四节「基本营养物质」", "High-school Chemistry Book 2, Ch. 7 §4 (Basic nutrients)")
    private val J_LIFE = pep("九年级下册（2012）第十二单元「化学与生活」", "Chemistry Grade 9 (2012) Vol. 2, Unit 12 (Chemistry and life)")

    private fun three(kind: CompoundKind, formula: String, zh: String, en: String, noteZh: String, noteEn: String, source: L10n, shown: String? = null, molecule: String? = null, crystal: String? = null) =
        Row(ChemicalFormula.count(formula).keys, Compound(formula, L10n(zh, en), kind, L10n(noteZh, noteEn), source, molecule, crystal, shown = shown, sample = SAMPLES[formula]))

    private fun acid(formula: String, zh: String, en: String, noteZh: String, noteEn: String, source: L10n, shown: String? = null, molecule: String? = null) =
        three(CompoundKind.MOLECULAR, formula, zh, en, noteZh, noteEn, source, shown, molecule)

    private fun salt(formula: String, zh: String, en: String, noteZh: String, noteEn: String, source: L10n, shown: String? = null, crystal: String? = null) =
        three(CompoundKind.IONIC, formula, zh, en, noteZh, noteEn, source, shown, crystal = crystal)

    private val TERNARY_ROWS: List<Row> =
        listOf(
            // ---- acids -------------------------------------------------------------------------------
            acid("H2SO4", "硫酸", "Sulfuric acid", "产量最大的化工产品之一。浓硫酸吸水、脱水、强氧化，稀释时要把酸慢慢倒进水里。", "One of the chemicals made in the greatest quantity. The concentrated acid absorbs water, dehydrates and oxidises; to dilute it, pour the acid slowly into water.", both(J_ACID, H_S), molecule = "h2so4"),
            acid("H2SO3", "亚硫酸", "Sulfurous acid", "二氧化硫溶于水生成的弱酸，不稳定；酸雨里就有它，在空气中会慢慢被氧化成硫酸。", "The weak, unstable acid formed when sulfur dioxide dissolves in water; it is in acid rain and slowly oxidises in air to sulfuric acid.", H_S, molecule = "h2so3"),
            acid("HNO3", "硝酸", "Nitric acid", "强酸，氧化性很强，能溶解铜和银。见光会分解，要装在棕色瓶里。", "A strong and strongly oxidising acid that dissolves copper and silver. Light decomposes it, so it is kept in brown bottles.", H_N, molecule = "hno3"),
            acid("HNO2", "亚硝酸", "Nitrous acid", "只存在于冷的稀溶液里的弱酸。它的盐（亚硝酸钠）是肉制品的防腐剂，过量有毒。", "A weak acid that exists only in cold dilute solution. Its salt sodium nitrite preserves cured meat and is toxic in excess.", G_N, molecule = "hno2"),
            acid("H3PO4", "磷酸", "Phosphoric acid", "中强酸，不挥发、不容易被还原。可乐里的酸味来自它；也是磷肥的原料。", "A moderately strong acid, not volatile and not easily reduced. It gives cola its tang and is the starting point for phosphate fertilisers.", G_P, molecule = "h3po4"),
            acid("H2CO3", "碳酸", "Carbonic acid", "二氧化碳溶于水生成的弱酸，很不稳定，一加热就分解：汽水打开会冒泡。", "The weak acid formed when carbon dioxide dissolves in water; it is very unstable and decomposes on warming, which is why fizzy drinks bubble when opened.", J_CARBON, molecule = "h2co3"),
            acid("HClO", "次氯酸", "Hypochlorous acid", "氯气溶于水生成的弱酸，有强氧化性：氯水能漂白、能消毒靠的就是它。见光分解。", "The weak acid formed when chlorine dissolves in water; it is a strong oxidiser, and it is what makes chlorine water bleach and disinfect. Light decomposes it.", H_CL, molecule = "hclo"),
            acid("HClO4", "高氯酸", "Perchloric acid", "常见的无机含氧酸里最强的一个。", "The strongest of the common inorganic oxoacids.", G_HAL, molecule = "hclo4"),
            acid("H2SiO3", "硅酸", "Silicic acid", "不溶于水的弱酸，比碳酸还弱。脱去一部分水就成了硅胶：食品袋里的干燥剂。", "A weak acid, weaker than carbonic acid and insoluble in water. Partly dried it becomes silica gel, the drying agent in food packets.", H_SI),
            acid("H3BO3", "硼酸", "Boric acid", "很弱的酸，白色片状晶体。皮肤溅上碱液，冲洗后可以涂硼酸溶液。", "A very weak acid forming white flaky crystals. After alkali has been rinsed off the skin, boric acid solution may be applied.", both(J_ACID, G_B), molecule = "h3bo3"),
            acid("HCN", "氰化氢", "Hydrogen cyanide", "剧毒，有苦杏仁味；水溶液叫氢氰酸，是很弱的酸。H—C≡N 是直线形分子。", "Extremely toxic, with a smell of bitter almonds; its solution, hydrocyanic acid, is a very weak acid. H–C≡N is a linear molecule.", G_C, molecule = "hcn"),
            // ---- bases -------------------------------------------------------------------------------
            salt("NaOH", "氢氧化钠", "Sodium hydroxide", "俗称烧碱、火碱、苛性钠。强碱，有强腐蚀性；固体会吸水潮解，溶于水放出大量的热。", "Caustic soda. A strong, very corrosive base; the solid takes up moisture from the air and gives out much heat on dissolving.", both(J_ACID, H_NA)),
            salt("KOH", "氢氧化钾", "Potassium hydroxide", "强碱；碱性电池里的电解质。", "A strong base; the electrolyte in alkaline batteries.", G_ALKALI),
            salt("LiOH", "氢氧化锂", "Lithium hydroxide", "飞船和潜艇里用它吸收呼出的二氧化碳：同样质量，它吸收的 CO₂ 比别的碱都多。", "Used in spacecraft and submarines to absorb exhaled carbon dioxide: weight for weight it takes up more CO₂ than any other base.", G_ALKALI),
            salt("Ca(OH)2", "氢氧化钙", "Calcium hydroxide", "俗称熟石灰、消石灰；微溶于水，溶液就是澄清石灰水。用来砌砖、改良酸性土壤。", "Slaked lime; slightly soluble in water, and the solution is limewater. Used in mortar and to treat acid soil.", J_ACID, crystal = "caoh2"),
            salt("Ba(OH)2", "氢氧化钡", "Barium hydroxide", "可溶的强碱。它的晶体和氯化铵混合搅拌，是课本上典型的吸热反应。", "A soluble strong base. Stirring its crystals with ammonium chloride is the textbook example of an endothermic reaction.", pep("高中化学 必修第二册 第六章第一节「化学反应与能量变化」", "High-school Chemistry Book 2, Ch. 6 §1 (Chemical reactions and energy)")),
            salt("Mg(OH)2", "氢氧化镁", "Magnesium hydroxide", "难溶于水的白色固体；治疗胃酸过多的药物成分之一。", "A white solid, hardly soluble in water; an ingredient of remedies for excess stomach acid.", J_ACID),
            salt("Al(OH)3", "氢氧化铝", "Aluminium hydroxide", "白色胶状沉淀；既能和酸反应，又能和强碱反应（两性氢氧化物）。也是一种胃药。", "A white gelatinous precipitate that reacts with both acids and strong bases (an amphoteric hydroxide). Also an antacid.", H_ALLOY),
            salt("Fe(OH)2", "氢氧化亚铁", "Iron(II) hydroxide", "白色沉淀，在空气里迅速变成灰绿色，最后变成红褐色的氢氧化铁。", "A white precipitate that in air quickly turns grey-green and finally red-brown iron(III) hydroxide.", H_FE),
            salt("Fe(OH)3", "氢氧化铁", "Iron(III) hydroxide", "红褐色沉淀。把饱和氯化铁溶液滴进沸水，得到的是红褐色的氢氧化铁胶体。", "A red-brown precipitate. Dropping saturated iron(III) chloride solution into boiling water gives a red-brown colloid of it.", H_FE),
            salt("Cu(OH)2", "氢氧化铜", "Copper(II) hydroxide", "蓝色絮状沉淀；加热分解成黑色的氧化铜。新制的氢氧化铜用来检验葡萄糖。", "A blue flocculent precipitate that decomposes to black copper oxide on heating. Freshly made, it is the test for glucose.", J_ACID),
            acid("NH5O", "一水合氨", "Ammonia solution", "氨气溶于水，大部分结合成一水合氨，其中一小部分电离出 OH⁻，所以氨水显弱碱性。", "Dissolved in water, most ammonia combines as ammonia monohydrate, a little of which ionises to give OH⁻, so the solution is weakly alkaline.", H_N, shown = "NH3·H2O"),
            // ---- salts of the oxoacids ------------------------------------------------------------------
            salt("CaCO3", "碳酸钙", "Calcium carbonate", "石灰石、大理石、贝壳、蛋壳的主要成分；高温煅烧成生石灰；也是补钙剂。", "The main part of limestone, marble, shells and eggshell; roasted, it gives quicklime; also a calcium supplement.", J_SALT, crystal = "caco3"),
            salt("Na2CO3", "碳酸钠", "Sodium carbonate", "俗称纯碱、苏打；是盐，但溶液显碱性。用于造玻璃、造纸、洗涤剂。", "Soda ash. It is a salt, yet its solution is alkaline. Used to make glass, paper and detergents.", both(J_SALT, H_NA)),
            salt("K2CO3", "碳酸钾", "Potassium carbonate", "草木灰的主要成分，是一种钾肥；溶液显碱性，所以不能和铵态氮肥混用。", "The main part of plant ash and a potash fertiliser; its solution is alkaline, so it must not be mixed with ammonium fertilisers.", J_SALT),
            salt("MgCO3", "碳酸镁", "Magnesium carbonate", "菱镁矿的主要成分；体操运动员手上抹的「镁粉」就是它。", "The main part of magnesite; the chalk gymnasts put on their hands.", G_ALKALINE, crystal = "mgco3"),
            salt("BaCO3", "碳酸钡", "Barium carbonate", "不溶于水，却能溶于胃酸放出有毒的 Ba²⁺，所以不能代替硫酸钡做「钡餐」。", "Insoluble in water, yet it dissolves in stomach acid to release toxic Ba²⁺, so it cannot replace barium sulfate in a barium meal.", G_ALKALINE),
            salt("Na2SO4", "硫酸钠", "Sodium sulfate", "带 10 个结晶水的晶体叫芒硝；用于造纸、玻璃和洗衣粉。", "The crystals with ten molecules of water are Glauber's salt; used in paper, glass and washing powder.", G_S),
            salt("CaSO4", "硫酸钙", "Calcium sulfate", "带 2 个结晶水的是石膏：加热失去一部分水成熟石膏，加水又凝固，用来做模型、打石膏；点豆腐也用它。", "With two molecules of water it is gypsum: heated, it loses part of the water to give plaster of Paris, which sets again with water for casts and models; it also sets tofu.", H_S, crystal = "caso4"),
            salt("BaSO4", "硫酸钡", "Barium sulfate", "不溶于水也不溶于酸的白色固体；X 射线透不过它，所以做胃肠检查时喝的「钡餐」就是它。", "A white solid insoluble in water and in acids; X-rays do not pass through it, so it is the barium meal swallowed for stomach examinations.", H_S, crystal = "baso4"),
            salt("CuSO4", "硫酸铜", "Copper(II) sulfate", "无水的是白色粉末，遇水变蓝（检验水）；带 5 个结晶水的蓝色晶体叫胆矾。和石灰乳配成波尔多液杀菌。", "Anhydrous it is a white powder that turns blue with water (a test for water); the blue crystals with five molecules of water are blue vitriol. With lime it makes Bordeaux mixture, a fungicide.", both(J_SALT, H_S)),
            salt("FeSO4", "硫酸亚铁", "Iron(II) sulfate", "带 7 个结晶水的浅绿色晶体叫绿矾；补铁剂的常见成分。", "The pale green crystals with seven molecules of water are green vitriol; a common iron supplement.", H_FE),
            salt("ZnSO4", "硫酸锌", "Zinc sulfate", "锌和稀硫酸反应的产物；带 7 个结晶水的晶体叫皓矾。", "Formed from zinc and dilute sulfuric acid; the crystals with seven molecules of water are white vitriol.", J_METAL),
            salt("MgSO4", "硫酸镁", "Magnesium sulfate", "带 7 个结晶水的叫泻盐；医疗上用作泻药，也是镁肥。", "With seven molecules of water it is Epsom salt; a laxative in medicine and a magnesium fertiliser.", G_ALKALINE),
            salt("Al2(SO4)3", "硫酸铝", "Aluminium sulfate", "溶于水生成氢氧化铝胶体，能吸附水里的悬浮物，用来净水。", "In water it forms colloidal aluminium hydroxide, which carries down suspended matter: used to clarify water.", G_AL),
            salt("Na2SO3", "亚硫酸钠", "Sodium sulfite", "容易被空气氧化成硫酸钠；食品和造纸里用作漂白剂、防腐剂。", "Easily oxidised by air to the sulfate; a bleach and preservative in food and paper making.", H_S),
            salt("Na2S2O3", "硫代硫酸钠", "Sodium thiosulfate", "俗称大苏打、海波；冲洗胶卷时用它溶掉没有感光的溴化银，分析化学里用它滴定碘。", "\"Hypo\": it dissolves unexposed silver bromide when film is fixed, and is used to titrate iodine in analysis.", G_S),
            salt("NaNO3", "硝酸钠", "Sodium nitrate", "智利硝石的主要成分，氮肥。", "The main part of Chile saltpetre; a nitrogen fertiliser.", G_N, crystal = "nano3"),
            salt("KNO3", "硝酸钾", "Potassium nitrate", "同时含钾和氮的复合肥。黑火药的三种成分之一（另两种是硫和木炭）。", "A compound fertiliser carrying both potassium and nitrogen. One of the three ingredients of gunpowder, with sulfur and charcoal.", both(J_SALT, openstax("18.9", "Occurrence, Preparation, and Compounds of Oxygen"))),
            salt("NaNO2", "亚硝酸钠", "Sodium nitrite", "外观像食盐，有咸味，但有毒：误当食盐吃会中毒。少量用作肉类的防腐和发色剂。", "It looks and tastes like salt but is toxic: mistaking it for salt causes poisoning. Small amounts cure and colour meat.", J_SALT),
            salt("AgNO3", "硝酸银", "Silver nitrate", "检验氯离子的试剂；见光分解，要装在棕色瓶里。沾到皮肤上会留下黑斑。", "The reagent that tests for chloride ions; light decomposes it, so it is kept in brown bottles. It leaves black stains on skin.", H_CL),
            salt("Cu(NO3)2", "硝酸铜", "Copper(II) nitrate", "铜溶于硝酸得到的蓝色溶液里就是它。", "It is what the blue solution contains when copper dissolves in nitric acid.", H_N),
            salt("Pb(NO3)2", "硝酸铅", "Lead(II) nitrate", "少数易溶于水的铅盐之一；和碘化钾溶液混合生成金黄色的碘化铅。", "One of the few lead salts that dissolve readily; with potassium iodide solution it gives golden-yellow lead iodide.", G_SN),
            salt("N2H4O3", "硝酸铵", "Ammonium nitrate", "含氮量高的氮肥。溶于水吸收大量的热（冰袋）；受热或撞击会爆炸，储存要特别小心。", "A fertiliser rich in nitrogen. It absorbs much heat on dissolving (cold packs); heat or shock can make it explode, so it must be stored with great care.", H_N, shown = "NH4NO3"),
            salt("NH4Cl", "氯化铵", "Ammonium chloride", "氨气遇氯化氢冒出的白烟就是它。加热分解成氨和氯化氢，冷了又结合。氮肥，也用在干电池里。", "The white smoke formed when ammonia meets hydrogen chloride. Heat splits it into the two gases, which recombine on cooling. A fertiliser, also used in dry cells.", H_N),
            salt("NaClO", "次氯酸钠", "Sodium hypochlorite", "84 消毒液和漂白水的有效成分。不能和洁厕灵（盐酸）混用，否则放出有毒的氯气。", "The active ingredient of household bleach. It must never be mixed with toilet cleaner (hydrochloric acid): toxic chlorine is released.", H_CL),
            salt("Ca(ClO)2", "次氯酸钙", "Calcium hypochlorite", "漂白粉、漂粉精的有效成分；游泳池消毒用它。", "The active ingredient of bleaching powder; used to disinfect swimming pools.", H_CL),
            salt("KClO3", "氯酸钾", "Potassium chlorate", "和二氧化锰一起加热放出氧气，是实验室制氧气的方法之一；火柴头里的氧化剂。", "Heated with manganese dioxide it gives off oxygen, one laboratory way of making the gas; the oxidiser in match heads.", J_O2),
            salt("KClO4", "高氯酸钾", "Potassium perchlorate", "烟花和信号弹里的氧化剂。", "The oxidiser in fireworks and flares.", G_HAL),
            salt("KIO3", "碘酸钾", "Potassium iodate", "加碘盐里加的就是它。它比碘化钾稳定，但受热会分解，所以菜快出锅时再放盐。", "This is what iodised salt contains. It is more stable than potassium iodide but decomposes on heating, so salt is best added near the end of cooking.", J_LIFE),
            salt("KMnO4", "高锰酸钾", "Potassium permanganate", "紫黑色晶体，溶液紫红色；强氧化剂，稀溶液用于消毒。加热分解放出氧气。", "Purple-black crystals giving a purple solution; a strong oxidiser, used dilute as a disinfectant. Heated, it gives off oxygen.", J_O2),
            salt("K2MnO4", "锰酸钾", "Potassium manganate", "高锰酸钾加热分解后剩下的墨绿色固体里有它。", "It is in the dark green solid left when potassium permanganate is decomposed by heat.", J_O2),
            salt("K2Cr2O7", "重铬酸钾", "Potassium dichromate", "橙红色晶体，强氧化剂；遇酒精由橙色变成绿色，旧式的酒驾检测仪用的就是这个反应。六价铬有毒。", "Orange-red crystals and a strong oxidiser; alcohol turns it from orange to green, the reaction used in early breath tests. Chromium(VI) is toxic.", both(O3, G_CR)),
            salt("K2CrO4", "铬酸钾", "Potassium chromate", "黄色晶体；溶液加酸变成橙色的重铬酸根，加碱又变回黄色。", "Yellow crystals; acid turns its solution to orange dichromate and alkali turns it back to yellow.", pep("高中化学 选择性必修1 第二章第二节「化学平衡」", "Principles of Chemical Reactions, Ch. 2 §2 (Chemical equilibrium)")),
            salt("PbCrO4", "铬酸铅", "Lead chromate", "颜料「铬黄」，从前校车和道路标线的黄色；因为含铅和六价铬，现在已限制使用。", "The pigment chrome yellow, once the yellow of school buses and road markings; containing lead and chromium(VI), it is now restricted.", G_CR),
            salt("Na2SiO3", "硅酸钠", "Sodium silicate", "水溶液叫水玻璃，又黏又不燃烧，用作黏合剂和木材防火剂。装碱液的瓶子不能用玻璃塞，就是怕生成它把塞子粘住。", "Its solution is water glass, sticky and non-flammable: an adhesive and a fire-proofing for wood. Bottles of alkali must not have glass stoppers because it forms and glues the stopper in.", H_SI),
            salt("CaSiO3", "硅酸钙", "Calcium silicate", "普通玻璃和水泥里的成分之一；炼铁时石灰石把矿石里的二氧化硅变成它，成为炉渣。", "A component of ordinary glass and of cement; in the blast furnace limestone turns the silica in the ore into it, as slag.", H_SI),
            salt("Ca3(PO4)2", "磷酸钙", "Calcium phosphate", "磷矿石的主要成分；骨骼和牙齿里的矿物质也主要是钙的磷酸盐。", "The main part of phosphate rock; the mineral of bones and teeth is mostly calcium phosphate too.", G_P),
            salt("Na2B4O7", "四硼酸钠", "Sodium tetraborate", "带结晶水的叫硼砂；用于造耐热玻璃、陶瓷釉料和焊接时除去金属表面的氧化物。", "With water of crystallisation it is borax; used in heat-resistant glass, ceramic glazes and as a flux in soldering.", G_B),
            salt("NaAlO2", "偏铝酸钠", "Sodium aluminate", "铝、氧化铝或氢氧化铝溶于氢氧化钠溶液的产物（在溶液里实际是 [Al(OH)₄]⁻）。", "Formed when aluminium, its oxide or its hydroxide dissolves in sodium hydroxide solution (in solution it is really [Al(OH)₄]⁻).", H_ALLOY),
            salt("Na3AlF6", "六氟铝酸钠", "Sodium hexafluoroaluminate", "冰晶石。氧化铝熔点高达两千多度，溶在熔融的冰晶石里，九百多度就能电解出铝。", "Cryolite. Alumina melts above 2000 °C, but dissolved in molten cryolite it can be electrolysed to aluminium at under 1000 °C.", H_RES),
            salt("NaCN", "氰化钠", "Sodium cyanide", "剧毒。它的溶液能溶解金，所以用来从矿石里提取黄金。", "Extremely toxic. Its solution dissolves gold, so it is used to extract gold from ore.", G_C),
            salt("NaBH4", "硼氢化钠", "Sodium borohydride", "有机合成里常用的温和还原剂，能把醛、酮还原成醇。", "A mild reducing agent much used in organic synthesis; it reduces aldehydes and ketones to alcohols.", G_B),
            salt("LiAlH4", "氢化铝锂", "Lithium aluminium hydride", "很强的还原剂，遇水剧烈反应放出氢气。", "A powerful reducing agent that reacts violently with water, giving hydrogen.", G_AL),
            // ---- mixed oxides and minerals ----------------------------------------------------------------
            salt("LiCoO2", "钴酸锂", "Lithium cobalt oxide", "手机电池的正极材料：锂离子在一层层的钴氧骨架之间嵌进、脱出（见「前沿」里的锂离子电池）。", "The positive electrode of phone batteries: lithium ions slip in and out between layers of cobalt and oxygen (see lithium-ion batteries under Frontier).", L10n("Mizushima 等，Mater. Res. Bull. 15, 783–789 (1980)，doi:10.1016/0025-5408(80)90012-4", "Mizushima et al., Mater. Res. Bull. 15, 783–789 (1980), doi:10.1016/0025-5408(80)90012-4"), crystal = "licoo2"),
            salt("CaTiO3", "钛酸钙", "Calcium titanate", "矿物「钙钛矿」本尊：钙钛矿型结构就是以它命名的。", "The mineral perovskite itself, after which the perovskite structure is named.", G_TI, crystal = "catio3"),
            salt("BaTiO3", "钛酸钡", "Barium titanate", "钙钛矿型结构；受压会产生电压（压电），是电容器和超声探头里的陶瓷。", "A perovskite; it gives a voltage when squeezed (piezoelectric) and is the ceramic of capacitors and ultrasound probes.", G_TI, crystal = "batio3"),
            salt("CsPbI3", "碘化铅铯", "Caesium lead iodide", "全无机的钙钛矿太阳能电池材料（见「前沿」）。", "An all-inorganic perovskite for solar cells (see Frontier).", L10n("Trots & Myagkota, J. Phys. Chem. Solids 69, 2520–2526 (2008)，doi:10.1016/j.jpcs.2008.05.007", "Trots & Myagkota, J. Phys. Chem. Solids 69, 2520–2526 (2008), doi:10.1016/j.jpcs.2008.05.007"), crystal = "perovskite"),
            salt("MgAl2O4", "镁铝尖晶石", "Spinel", "天然晶体是宝石，红色的常被误认作红宝石；也是耐火材料。", "The natural crystal is a gemstone, the red kind long mistaken for ruby; also a refractory.", G_AL, crystal = "mgal2o4"),
            salt("FeTiO3", "钛铁矿", "Ilmenite", "提炼钛和生产钛白粉的主要矿石；月球的岩石里也有不少。", "The main ore for titanium metal and titanium white; lunar rock holds a good deal of it too.", G_TI, crystal = "fetio3"),
            salt("FeCr2O4", "铬铁矿", "Chromite", "铬唯一有开采价值的矿石；不锈钢里的铬就来自它。", "The only ore of chromium worth mining; the chromium in stainless steel comes from it.", G_CR, crystal = "fecr2o4"),
            salt("CuFeS2", "黄铜矿", "Chalcopyrite", "最重要的铜矿石，金黄色、有金属光泽。", "The most important copper ore, brass-yellow with a metallic lustre.", H_RES, crystal = "cufes2"),
            salt("Mg2SiO4", "镁橄榄石", "Forsterite", "橄榄石的一种；地球上地幔的主要矿物。", "A kind of olivine, the main mineral of the Earth's upper mantle.", G_SI, crystal = "mg2sio4"),
            salt("ZrSiO4", "锆石", "Zircon", "非常耐风化；里面微量的铀会衰变成铅，地质学家靠它测出了地球上最古老岩石的年龄。", "Extremely resistant to weathering; the trace of uranium in it decays to lead, which lets geologists date the oldest rocks on Earth.", G_TI, crystal = "zrsio4"),
            // ---- small molecules of three elements -----------------------------------------------------------
            acid("SiHCl3", "三氯氢硅", "Trichlorosilane", "粗硅和氯化氢反应生成它，提纯后用氢气还原，得到做芯片用的高纯硅。", "Made from crude silicon and hydrogen chloride; purified and reduced with hydrogen, it gives the very pure silicon for chips.", H_SI, molecule = "sihcl3"),
            acid("COCl2", "碳酰氯", "Phosgene", "俗称光气，剧毒，一战时用作毒气；今天是生产聚碳酸酯塑料的原料。", "Phosgene: extremely toxic, a poison gas of the First World War; today a feedstock for polycarbonate plastics.", G_C, molecule = "phosgene"),
            acid("SOCl2", "氯化亚砜", "Thionyl chloride", "把羧酸变成酰氯的常用试剂；也用在锂亚硫酰氯电池里。", "The usual reagent for turning carboxylic acids into acid chlorides; also used in lithium–thionyl chloride batteries.", G_S, molecule = "socl2"),
            acid("POCl3", "三氯氧磷", "Phosphoryl chloride", "无色发烟液体；生产阻燃剂和农药的原料。", "A colourless fuming liquid; a feedstock for flame retardants and pesticides.", G_P, molecule = "pocl3"),
            acid("CCl2F2", "二氯二氟甲烷", "Dichlorodifluoromethane", "氟利昂-12，从前冰箱里的制冷剂。它在高空被紫外线打出氯原子，破坏臭氧层，已被国际公约禁用。", "Freon-12, once the refrigerant in fridges. High in the atmosphere ultraviolet light frees chlorine atoms from it that destroy ozone; it is banned by international treaty.", O3, molecule = "ccl2f2"),
            // ---- a metal atom and whole molecules round it (v1.26.0; models in Complexes.kt) ----------------------
            acid("NiC4O4", "四羰基镍", "Nickel tetracarbonyl", "镍和一氧化碳在 50 ℃ 左右化合成的无色液体，剧毒；加热又分解出纯镍，蒙德用它提纯镍。", "A colourless, extremely toxic liquid formed from nickel and carbon monoxide at about 50 °C; heating gives back pure nickel, which is how Mond purified the metal.", G_NI, shown = "Ni(CO)4", molecule = "ni_co_4"),
            acid("FeC5O5", "五羰基铁", "Iron pentacarbonyl", "黄色有毒液体；铁原子周围连着 5 个一氧化碳分子，排成三角双锥。", "A yellow, toxic liquid: five carbon monoxide molecules round one iron atom in a trigonal bipyramid.", G_FE, shown = "Fe(CO)5", molecule = "fe_co_5"),
            acid("FeC10H10", "二茂铁", "Ferrocene", "橙色晶体：铁原子夹在两个五元碳环中间，像三明治。1951 年发现，开创了金属有机化学。", "Orange crystals: an iron atom sandwiched between two five-membered carbon rings. Found in 1951, it opened up organometallic chemistry.", G_FE, shown = "Fe(C5H5)2", molecule = "ferrocene"),
            // ---- carbon, hydrogen and one more ------------------------------------------------------------------
            acid("CH4O", "甲醇", "Methanol", "最简单的醇；有毒，喝下少量就会失明。是重要的化工原料和燃料。", "The simplest alcohol; toxic, a small amount can cause blindness. An important feedstock and fuel.", O3, shown = "CH3OH", molecule = "methanol"),
            acid("C2H6O", "乙醇", "Ethanol", "酒精。粮食发酵而来；医用酒精（体积分数 75%）用于消毒。", "Alcohol. Made by fermenting grain; medical alcohol (75% by volume) is a disinfectant.", H_ORG, shown = "C2H5OH", molecule = "ethanol"),
            acid("C2H4O2", "乙酸", "Acetic acid", "醋酸，食醋里的酸；比碳酸强，所以醋能除水垢。", "The acid of vinegar; stronger than carbonic acid, which is why vinegar removes limescale.", H_ORG, shown = "CH3COOH", molecule = "acetic"),
            acid("C4H8O2", "乙酸乙酯", "Ethyl acetate", "乙酸和乙醇生成的酯，有水果香味；指甲油的溶剂。", "The ester of acetic acid and ethanol, with a fruity smell; the solvent of nail varnish.", H_ORG, shown = "CH3COOC2H5", molecule = "ester"),
            acid("CH2O", "甲醛", "Formaldehyde", "有刺激性气味的气体，水溶液叫福尔马林，用来保存标本。新装修的房子里的主要污染物之一。", "A pungent gas; its solution, formalin, preserves specimens. One of the main pollutants in newly decorated rooms.", O3, shown = "HCHO", molecule = "formaldehyde"),
            acid("C2H4O", "乙醛", "Acetaldehyde", "乙醇被氧化的第一步产物；喝酒后脸红、头疼，主要是它在体内积累。", "The first product when ethanol is oxidised; flushing and headache after drinking are mostly due to its build-up in the body.", H_ORG, shown = "CH3CHO", molecule = "acetaldehyde"),
            acid("C3H6O", "丙酮", "Acetone", "最简单的酮，易挥发、能和水混溶；卸甲水的主要成分。", "The simplest ketone, volatile and miscible with water; the main part of nail-varnish remover.", O3, shown = "CH3COCH3", molecule = "acetone"),
            acid("C3H8O3", "丙三醇", "Glycerol", "俗称甘油；油脂水解的产物之一，能吸水保湿，护肤品里常见。", "Glycerine; one product of splitting fats, it holds water and is common in skin creams.", O3, molecule = "glycerol"),
            acid("C6H6O", "苯酚", "Phenol", "俗称石炭酸；羟基直接连在苯环上，显很弱的酸性。最早的外科消毒剂。", "Carbolic acid; with –OH directly on the benzene ring it is very weakly acidic. The first surgical antiseptic.", O3, shown = "C6H5OH", molecule = "phenol"),
            acid("C6H12O6", "葡萄糖", "Glucose", "光合作用的产物，细胞的主要能源；血糖指的就是血液里的葡萄糖。", "The product of photosynthesis and the cell's main fuel; blood sugar means the glucose in blood.", H_ORG4, molecule = "glucose"),
            acid("C12H22O11", "蔗糖", "Sucrose", "白糖、冰糖、红糖的主要成分；水解成一分子葡萄糖和一分子果糖。", "The sugar of the kitchen; it splits into one molecule of glucose and one of fructose.", H_ORG4),
            acid("C6H10O5", "淀粉和纤维素", "Starch and cellulose", "都是由许多葡萄糖单元连成的高分子，连接方式不同：淀粉我们能消化，纤维素不能。遇碘变蓝的是淀粉。", "Both are polymers of many glucose units joined in different ways: we can digest starch but not cellulose. It is starch that turns blue with iodine.", H_ORG4, shown = "(C6H10O5)n"),
            acid("C6H8O7", "柠檬酸", "Citric acid", "柠檬、橙子的酸味来源；饮料和糖果里的酸味剂，也能除水垢。", "The sourness of lemons and oranges; the acidulant of drinks and sweets, and a limescale remover.", J_LIFE, molecule = "citric"),
            acid("C3H6O3", "乳酸", "Lactic acid", "酸奶的酸味来源。聚乳酸是一种能被生物降解的塑料。", "The sourness of yoghurt. Polylactic acid is a biodegradable plastic.", O3, molecule = "l_lactic"),
            acid("CH5N", "甲胺", "Methylamine", "最简单的胺，有鱼腥味；它的阳离子 CH₃NH₃⁺ 就是钙钛矿太阳能电池里的「A」。", "The simplest amine, with a fishy smell; its cation CH₃NH₃⁺ is the A of perovskite solar cells.", O3, shown = "CH3NH2", molecule = "methylamine"),
            acid("C6H7N", "苯胺", "Aniline", "最重要的芳香胺；1856 年珀金用它偶然合成了第一种人造染料苯胺紫。", "The most important aromatic amine; in 1856 Perkin by chance made from it the first synthetic dye, mauveine.", O3, shown = "C6H5NH2", molecule = "aniline"),
            acid("CH3Cl", "一氯甲烷", "Chloromethane", "甲烷和氯气在光照下取代反应的第一步产物。", "The first product when methane and chlorine react in light.", H_ORG, molecule = "chloromethane"),
            acid("CHCl3", "三氯甲烷", "Chloroform", "俗称氯仿；曾用作麻醉剂，现在是常用的有机溶剂。", "Chloroform; once an anaesthetic, now a common organic solvent.", H_ORG, molecule = "chloroform"),
            acid("C2H3Cl", "氯乙烯", "Vinyl chloride", "聚合成聚氯乙烯（PVC）：水管、电线外皮和雨衣的材料。", "It polymerises to polyvinyl chloride (PVC), the material of pipes, cable sheathing and raincoats.", H_ORG, shown = "CH2=CHCl", molecule = "vinylchloride"),
        )

    /** Compounds and alloys by the pair of element symbols, in the order written above. */
    /**
     * The polyatomic ions made of two elements (v1.80.0), listed after the compounds of the pair: N and O also make
     * NO₃⁻ and NO₂⁻. [Compound.shown] carries the charge, which also tells NO₂⁻ from NO₂ and SO₃²⁻ from SO₃.
     */
    private fun ionRows(elements: Int): List<Row> =
        Ions.ALL.filter { it.symbols.size == elements }.map { m ->
            val reference = Ions.REFERENCE.getValue(m.id)
            Row(m.symbols, Compound(m.formula, m.name, CompoundKind.ION, reference.line ?: error("${m.id}: no line"), reference.book, moleculeId = m.id, shown = m.condensed))
        }

    /** The complex ions of [elements] elements (v1.82.0): Co and Cl also make [CoCl₄]²⁻; Cu, N and H make [Cu(NH₃)₄]²⁺. */
    private fun complexRows(elements: Int): List<Row> =
        Complexes.ALL.filter { it.symbols.size == elements }.mapNotNull { m ->
            val reference = Complexes.REFERENCE.getValue(m.id)
            reference.line?.let { Row(m.symbols, Compound(m.formula, m.name, CompoundKind.COMPLEX, it, reference.book!!, moleculeId = m.id, shown = m.condensed)) }
        }

    // ---- four elements (v1.105.0): acid salts and hydrates, each note from OpenStax Chemistry 2e ---------------

    private val OS_NAMES = openstax("2.7", "Chemical Nomenclature")
    private val OS_CARBONATE = openstax("18.6", "Occurrence, Preparation, and Properties of Carbonates")
    private val OS_OXYGEN = openstax("18.9", "Occurrence, Preparation, and Compounds of Oxygen")

    private val OS_HYDROLYSIS = openstax("14.4", "Hydrolysis of Salts")
    private val OS_CALORIMETRY = openstax("5.2", "Calorimetry")
    private val OS_COLLOIDS = openstax("11.5", "Colloids")
    private val OS_COUPLED = openstax("15.3", "Coupled Equilibria")
    private val OS_PERIODICITY = openstax("18.1", "Periodicity")
    private val OS_REACTIONS = openstax("4.2", "Classifying Chemical Reactions")
    private val OS_METALLOIDS = openstax("18.3", "Structure and General Properties of the Metalloids")
    private val OS_SHAPES = openstax("7.6", "Molecular Structure and Polarity")
    private val OS_AMINES = openstax("20.4", "Amines and Amides")

    private val QUATERNARY_ROWS: List<Row> =
        listOf(
            salt("NaHCO3", "碳酸氢钠", "Sodium hydrogen carbonate", "小苏打。发酵粉里有小苏打和一种固体酸：粉是干的时候不反应，一加水，酸就和碳酸氢根反应放出二氧化碳，面团兜住这些气体，就胀起来。", "Baking soda. Baking powder contains baking soda and a solid acid: nothing happens while the powder is dry, but once water is added the acid reacts with the hydrogen carbonate ions to give carbon dioxide, which the dough traps.", OS_CARBONATE),
            salt("KHCO3", "碳酸氢钾", "Potassium hydrogen carbonate", "碳酸氢盐是两性的，既是弱酸又是弱碱：它和氢氧化钾溶液反应生成碳酸钾和水；遇到酸，生成盐、二氧化碳和水。", "Hydrogen carbonates are amphoteric, both weak acids and weak bases: with potassium hydroxide solution it gives potassium carbonate and water; with acids, a salt, carbon dioxide and water.", OS_CARBONATE),
            salt("Ca(HCO3)2", "碳酸氢钙", "Calcium hydrogen carbonate", "只在溶液里稳定。含二氧化碳的水溶解石灰岩里的碳酸钙，生成的就是它，溶洞由此而来；水滴蒸发，又留下碳酸钙，长成钟乳石和石笋。", "Stable only in solution. It forms when water containing carbon dioxide dissolves the calcium carbonate of limestone, which is how caves form; when the drops evaporate they leave calcium carbonate again, as stalactites and stalagmites.", OS_CARBONATE),
            salt("KHC4H4O6", "酒石酸氢钾", "Potassium hydrogen tartrate", "英文俗名 cream of tartar（塔塔粉）。它是发酵粉里常用的一种固体酸：加水以后和碳酸氢根反应，放出二氧化碳。", "Cream of tartar. It is a solid acid commonly used in baking powder: once water is added it reacts with the hydrogen carbonate ions and carbon dioxide comes off.", OS_CARBONATE),
            salt("NaHSO4", "硫酸氢钠", "Sodium hydrogen sulfate", "硫酸是二元酸，所以既有硫酸盐（如 Na₂SO₄），也有硫酸氢盐。HSO₄⁻ 自己就是酸，所以硫酸氢钠显酸性；它是一些家用清洁剂的主要成分。", "Sulfuric acid is diprotic, so it forms both sulfates, such as Na₂SO₄, and hydrogen sulfates. The HSO₄⁻ ion is itself an acid, so sodium hydrogen sulfate behaves as one; it is the primary ingredient of some household cleansers.", OS_OXYGEN),
            salt("NaHSO3", "亚硫酸氢钠", "Sodium hydrogen sulfite", "固体受热，分解成亚硫酸钠、二氧化硫和水。实验室里制二氧化硫的一个简便办法，就是让强酸和亚硫酸盐或亚硫酸氢盐作用。", "Heating the solid gives sodium sulfite, sulfur dioxide and water. A convenient way to make sulfur dioxide in the laboratory is the action of a strong acid on a sulfite or a hydrogen sulfite.", OS_OXYGEN),
            salt("Ca(H2PO4)2", "磷酸二氢钙", "Calcium dihydrogen phosphate", "工业上制磷酸的一种办法是用浓硫酸处理磷矿石（磷酸钙）；产物加水稀释、滤去硫酸钙以后，得到的稀酸溶液里就混有它。", "One commercial way to make phosphoric acid is to treat calcium phosphate rock with concentrated sulfuric acid; after dilution with water and filtration to remove calcium sulfate, the dilute acid is contaminated with it.", OS_OXYGEN),
            salt("CuSO4(H2O)5", "五水合硫酸铜", "Copper(II) sulfate pentahydrate", "水合物：晶体里带着水分子的离子化合物。无水硫酸铜也以带五个水分子的水合物存在；名字里的「五水合」数的是每个化学式单位带几个水分子，化学式里用一个圆点接上 5H₂O。", "A hydrate: an ionic compound with water molecules as part of its crystals. Anhydrous copper(II) sulfate also exists as a hydrate with five water molecules; “pentahydrate” counts the water molecules per formula unit, and the formula appends them after a centred dot.", OS_NAMES, shown = "CuSO4·5H2O"),
            salt("Na2CO3(H2O)10", "十水合碳酸钠", "Sodium carbonate decahydrate", "带 10 个水分子的碳酸钠水合物；英文俗名 washing soda（洗涤碱），系统名称是十水合碳酸钠。", "The hydrate of sodium carbonate with 10 water molecules: washing soda is its common name, sodium carbonate decahydrate its systematic one.", OS_NAMES, shown = "Na2CO3·10H2O"),
            salt("Na2SO4(H2O)10", "十水合硫酸钠", "Sodium sulfate decahydrate", "教材把它和泻盐并列为重要的硫酸盐；每个 Na₂SO₄ 带 10 个水分子。", "The textbook names it with Epsom salts among the important sulfates; each Na₂SO₄ carries 10 water molecules.", OS_OXYGEN, shown = "Na2SO4·10H2O"),
            salt("MgSO4(H2O)7", "七水合硫酸镁", "Magnesium sulfate heptahydrate", "英文俗名 Epsom salts（泻盐），重要的硫酸盐之一；每个 MgSO₄ 带 7 个水分子。", "Epsom salts, one of the important sulfates; each MgSO₄ carries 7 water molecules.", OS_OXYGEN, shown = "MgSO4·7H2O"),
            // Batch 2 (v1.105.0).
            salt("CH3COONa", "乙酸钠", "Sodium acetate", "溶于水以后，Na⁺ 不影响 pH，乙酸根是弱碱，所以溶液显碱性。可以反复用的暖手袋里装的是它的过饱和溶液和一片金属片：把金属片弯一下，它就迅速结晶，结晶放热；再加热，它重新溶解，又能用。", "In water Na⁺ has no effect on the pH and the acetate ion is a weak base, so the solution is basic. A reusable hand warmer holds a supersaturated solution of it and a metal disc: bending the disc makes it crystallise quickly, which gives out heat; reheated, it dissolves again and can be reused.", both(OS_HYDROLYSIS, OS_CALORIMETRY)),
            salt("C17H35COONa", "硬脂酸钠", "Sodium stearate", "肥皂。脂肪酸的盐叫肥皂：动物脂肪用碳酸钾或氢氧化钠这样的碱处理，生成甘油和脂肪酸的盐。硬脂酸钠的一头是不带电、非极性的烃链 C₁₇H₃₅—，另一头是离子性的羧酸根 —CO₂⁻。", "Soap. The salts of fatty acids are called soaps: treating animal fats with a base such as potassium carbonate or sodium hydroxide gives glycerol and salts of fatty acids. Sodium stearate has an uncharged, nonpolar hydrocarbon chain, C₁₇H₃₅–, at one end and an ionic carboxylate group, –CO₂⁻, at the other.", OS_COLLOIDS),
            salt("Ca5(PO4)3OH", "羟基磷灰石", "Hydroxyapatite", "牙釉质的主要矿物成分，一种微溶的离子化合物。牙齿表面的细菌排出的酸和它溶出的氢氧根反应，加快釉质溶解，就成了龋齿。有些牙膏里加了 NaF 或 SnF₂：氟离子换下氢氧根，生成氟磷灰石 Ca₅(PO₄)₃F，釉质更耐酸。", "The major mineral component of tooth enamel, a sparingly soluble ionic compound. Acid waste from bacteria on the teeth reacts with the hydroxide it releases and hastens the dissolution of enamel: a cavity. Some toothpastes contain NaF or SnF₂: fluoride replaces the hydroxide, giving fluorapatite, Ca₅(PO₄)₃F, and the enamel resists acid better.", OS_COUPLED),
            salt("NaAl(OH)4", "四羟基合铝酸钠", "Sodium tetrahydroxoaluminate", "铝和碱反应的产物随条件而定，一种可能是 2Al + 2NaOH + 6H₂O → 2Na[Al(OH)₄] + 3H₂。铝和酸、和碱反应都放出氢气。这里的名称是按配位化合物的命名方式起的。", "What aluminium gives with a base depends on the conditions; one possibility is 2Al + 2NaOH + 6H₂O → 2Na[Al(OH)₄] + 3H₂. With both acids and bases, aluminium gives hydrogen gas. The name here follows the naming of coordination compounds.", OS_PERIODICITY, shown = "Na[Al(OH)4]"),
            salt("NH4ClO4", "高氯酸铵", "Ammonium perchlorate", "固体火箭推进剂里常用的氧化剂。一个典型的推进剂反应是固体铝被它氧化：10Al + 6NH₄ClO₄ → 4Al₂O₃ + 2AlCl₃ + 12H₂O + 3N₂。固体火箭燃料的反应属于燃烧反应。", "An oxidiser commonly used in solid rocket propellants. In a typical propellant reaction it oxidises solid aluminium: 10Al + 6NH₄ClO₄ → 4Al₂O₃ + 2AlCl₃ + 12H₂O + 3N₂. Solid rocket-fuel reactions are combustion reactions.", OS_REACTIONS),
            salt("(NH4)2CO3", "碳酸铵", "Ammonium carbonate", "有些盐由一种酸性离子和一种碱性离子组成，溶液的 pH 取决于两者的相对强弱。教材的一道练习：碳酸铵的水溶液显碱性。", "Some salts are made of an acidic ion and a basic ion, and the pH of their solutions depends on the relative strengths of the two. An exercise in the textbook: a solution of ammonium carbonate is basic.", OS_HYDROLYSIS),
            salt("Na2B4O7(H2O)10", "硼砂", "Borax", "商业上最重要的硼酸盐，是一些洗衣剂的重要成分。通常写成 Na₂B₄O₇·10H₂O，按阴离子的结构写是 Na₂[B₄O₅(OH)₄]·8H₂O。大部分直接采自干涸的湖。", "Commercially the most important borate, an important component of some laundry detergents. Commonly written Na₂B₄O₇·10H₂O; written for the structure of its anion it is Na₂[B₄O₅(OH)₄]·8H₂O. Most of the supply comes directly from dry lakes.", OS_METALLOIDS, shown = "Na2B4O7·10H2O"),
            // Batch 3 (v1.116.0).
            acid(
                "C2H5NO2", "甘氨酸", "Glycine",
                "最简单的氨基酸，结构简式 H₂NCH₂COOH：一头是氨基（—NH₂），一头是羧基（—COOH）。生物体大多用同样的 20 种氨基酸来构成蛋白质。",
                "The simplest amino acid, H₂NCH₂COOH: an amino group (–NH₂) at one end and a carboxyl group (–COOH) at the other. Most living things build their proteins from the same 20 amino acids.",
                L10n("${OS_SHAPES.zh}；${OS_AMINES.zh}", "${OS_SHAPES.en}; ${OS_AMINES.en}"), shown = "H2NCH2COOH", molecule = "glycine",
            ),
        )

    val ALL: Map<Set<String>, List<Compound>> = (ROWS + complexRows(2) + ionRows(2)).groupBy({ it.pair }, { it.compound })

    /** Compounds of exactly three elements, by the three symbols; the complex ions (v1.82.0) and then the ions of three elements (HCO₃⁻, SCN⁻, v1.81.0) come last. */
    val TERNARY: Map<Set<String>, List<Compound>> = (TERNARY_ROWS + complexRows(3) + ionRows(3)).groupBy({ it.pair }, { it.compound })

    /**
     * What [a] and [b] make with one more element: the third symbol and the compounds of the three, in
     * order of first appearance. This is what the result card offers under 再加一种元素.
     */
    fun withThird(a: String, b: String): List<Pair<String, List<Compound>>> =
        TERNARY.filterKeys { a in it && b in it && a != b }.map { (key, list) -> (key - a - b).single() to list }

    /** Compounds of exactly four elements (v1.105.0), by the four symbols. */
    val QUATERNARY: Map<Set<String>, List<Compound>> = QUATERNARY_ROWS.groupBy({ it.pair }, { it.compound })

    /**
     * What [a], [b] and [c] make with one more element: the fourth symbol and the compounds of the four, in order of
     * first appearance. This is what the result card offers under 再加第四种元素 once a third element is picked.
     */
    fun withFourth(a: String, b: String, c: String): List<Pair<String, List<Compound>>> =
        if (setOf(a, b, c).size < 3) emptyList() else QUATERNARY.filterKeys { a in it && b in it && c in it }.map { (key, list) -> (key - a - b - c).single() to list }

    /** Every compound and alloy of the list, two-element ones first. The ion rows are not substances and are left out. */
    fun all(): List<Compound> = ROWS.map { it.compound } + TERNARY_ROWS.map { it.compound }

    /** The compound whose 3D sample is models/compounds/[id].glb. */
    fun withSample(id: String): Compound? = all().firstOrNull { it.sample?.id == id }

    /** Ids in [SAMPLES] that no row uses: a typo in a formula would leave a model unreachable. */
    fun unusedSamples(): List<String> = SAMPLES.values.map { it.id } - all().mapNotNull { it.sample?.id }.toSet()

    /** What [a] and [b] make together; empty when the list has nothing for the pair. */
    fun between(a: String, b: String): List<Compound> = ALL[setOf(a, b)].orEmpty()
}
