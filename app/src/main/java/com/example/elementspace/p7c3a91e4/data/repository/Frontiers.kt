package com.example.elementspace.p7c3a91e4.data.repository

import com.example.elementspace.p7c3a91e4.domain.model.FrontierTopic
import com.example.elementspace.p7c3a91e4.domain.model.L10n
import com.example.elementspace.p7c3a91e4.domain.model.Paper

/**
 * 前沿 (v1.21.0; 28 topics since v1.41.0): topics from current chemistry and materials research. Facts are limited to what
 * the cited papers and the Nobel Committee's announcements say; every DOI was resolved against Crossref
 * (title, authors, journal, volume, pages, year) on 2026-12-04. Numbers that keep moving (record
 * efficiencies) are given as "more than" a value that had been certified by then.
 */
object Frontiers {
    private fun nobel(year: Int, field: String, fieldZh: String, who: String, whoZh: String) =
        L10n("$year 年诺贝尔${fieldZh}奖：$whoZh", "Nobel Prize in $field $year: $who")

    val ALL: List<FrontierTopic> =
        listOf(
            FrontierTopic(
                id = "mof",
                title = L10n("金属有机框架：一克材料，几千平方米的内表面", "Metal–organic frameworks: thousands of square metres inside one gram"),
                tagline = L10n("金属离子当「接头」，有机分子当「杆子」，搭出满是空腔的晶体。", "Metal ions as joints and organic molecules as struts build crystals full of cavities."),
                prize = nobel(2025, "Chemistry", "化学", "Susumu Kitagawa, Richard Robson, Omar Yaghi", "北川进、理查德·罗布森、奥马尔·亚吉"),
                what = L10n(
                    "把金属离子（或几个金属原子组成的小簇）和两头都能配位的有机分子混在一起，它们会自己拼成规则的三维骨架，骨架之间全是纳米大小的孔。1999 年报道的 MOF-5 用的是锌氧簇（Zn₄O）和对苯二甲酸根，抽掉孔里的溶剂后骨架不塌，比表面积达到每克约 2900 平方米。",
                    "Mix metal ions (or small clusters of metal atoms) with organic molecules that can bind at both ends and they assemble themselves into a regular three-dimensional framework riddled with nanometre-sized pores. MOF-5, reported in 1999, joins zinc–oxygen clusters (Zn₄O) with terephthalate; it keeps its framework when the solvent is removed from the pores and has a surface area of about 2900 square metres per gram.",
                ),
                why = L10n(
                    "换一种金属、换一根「杆子」，孔的大小和内壁的性质就跟着变，所以可以为某种分子量身定做一个「笼子」：从烟气里抓二氧化碳，储存氢气和甲烷，甚至在沙漠的夜里从空气中收集水。",
                    "Change the metal or the strut and the size of the pores and the nature of their walls change with it, so a cage can be tailored to one kind of molecule: catching carbon dioxide from flue gas, storing hydrogen and methane, even harvesting water from desert air at night.",
                ),
                open = L10n(
                    "已经合成出的 MOF 有几万种。现在的难题是让它们在潮湿、高温和反复使用中不坏，并且便宜到能成吨生产。",
                    "Tens of thousands of MOFs have been made. The open problems are keeping them intact through moisture, heat and repeated use, and making them cheaply by the tonne.",
                ),
                elements = listOf(30, 6, 8),
                papers = listOf(Paper("Li, Eddaoudi, O'Keeffe, Yaghi", "Design and synthesis of an exceptionally stable and highly porous metal-organic framework", "Nature 402, 276–279", 1999, "10.1038/46248")),
            ),
            FrontierTopic(
                id = "quantum_dots",
                title = L10n("量子点：同一种物质，颗粒大小决定颜色", "Quantum dots: one substance, and its size sets its colour"),
                tagline = L10n("几纳米大的半导体颗粒，越小发的光越蓝。", "Semiconductor particles a few nanometres across: the smaller, the bluer their light."),
                prize = nobel(2023, "Chemistry", "化学", "Moungi Bawendi, Louis Brus, Aleksey Yekimov", "蒙吉·巴文迪、路易斯·布鲁斯、阿列克谢·叶基莫夫"),
                what = L10n(
                    "把硒化镉这样的半导体做成只有几纳米的晶粒（几百到几千个原子），电子被关在里面活动不开，能量就只能取几个分立的值，像原子一样。晶粒越小，这些能级隔得越开，发出的光波长越短：约 2 纳米的硒化镉发蓝光，约 6 纳米的发红光。",
                    "Make a semiconductor such as cadmium selenide into crystals only a few nanometres across (hundreds to thousands of atoms) and the electrons, shut inside, can only take a few separate energies, as in an atom. The smaller the crystal the further apart these levels lie and the shorter the wavelength of its light: cadmium selenide about 2 nm across glows blue, about 6 nm glows red.",
                ),
                why = L10n(
                    "1993 年巴文迪小组找到了一种方法，能做出大小几乎完全一样的晶粒，颜色于是又纯又可调。今天的量子点电视用它们发出纯净的红光和绿光，生物学家用它们给细胞里的东西做标记。",
                    "In 1993 Bawendi's group found a way to make crystals of almost exactly one size, so the colour became pure and adjustable. Quantum-dot televisions now use them for clean red and green light, and biologists use them to tag things inside cells.",
                ),
                open = L10n(
                    "镉有毒，所以人们在找不含镉的量子点（磷化铟、钙钛矿）；还想让量子点直接通电发光，以及用在太阳能电池和单光子光源上。",
                    "Cadmium is toxic, so cadmium-free dots (indium phosphide, perovskites) are being developed; so are dots that light up directly under a current, and uses in solar cells and single-photon sources.",
                ),
                elements = listOf(48, 34, 49, 15),
                papers = listOf(Paper("Murray, Norris, Bawendi", "Synthesis and characterization of nearly monodisperse CdE (E = sulfur, selenium, tellurium) semiconductor nanocrystallites", "J. Am. Chem. Soc. 115, 8706–8715", 1993, "10.1021/ja00072a025")),
            ),
            FrontierTopic(
                id = "click",
                title = L10n("点击化学：像扣安全带一样把分子扣在一起", "Click chemistry: snapping molecules together like a seat belt"),
                tagline = L10n("又快、又专一、几乎没有副产物的连接反应，在活细胞里也能用。", "Joining reactions that are fast, selective and almost free of by-products, usable even inside living cells."),
                prize = nobel(2022, "Chemistry", "化学", "Carolyn Bertozzi, Morten Meldal, K. Barry Sharpless", "卡罗琳·贝尔托齐、莫滕·梅尔达尔、巴里·夏普莱斯"),
                what = L10n(
                    "夏普莱斯 2001 年提出：与其费力模仿自然界的复杂合成，不如只用少数几种「一扣就上」的可靠反应来拼装分子。最有名的一个是叠氮（—N₃）和炔（—C≡C—H）在一价铜催化下合成一个五元的三唑环，2002 年由梅尔达尔和夏普莱斯两个小组各自独立发现。",
                    "In 2001 Sharpless proposed that, rather than labouring to imitate nature's complicated syntheses, chemists should assemble molecules with a few reliable reactions that simply click. The most famous joins an azide (–N₃) and an alkyne (–C≡C–H) into a five-membered triazole ring under copper(I) catalysis; Meldal's and Sharpless's groups discovered it independently in 2002.",
                ),
                why = L10n(
                    "铜对细胞有毒。贝尔托齐把炔放进一个绷紧的八元环里，不用铜也能反应，而且不干扰细胞里原有的化学（生物正交反应）。这样就能在活细胞表面给特定的糖分子装上荧光标记，看它们去了哪里。",
                    "Copper is toxic to cells. Bertozzi put the alkyne into a strained eight-membered ring so that it reacts without copper and without disturbing the cell's own chemistry (bioorthogonal reactions). Specific sugar molecules on living cells can thus be given a fluorescent tag and followed.",
                ),
                open = L10n(
                    "点击反应现在用来筛选药物、制造抗体偶联药物和新材料；人们还在寻找更多能在体内安全进行的反应。",
                    "Click reactions are now used to screen drugs and to make antibody–drug conjugates and new materials; more reactions that run safely inside the body are being sought.",
                ),
                elements = listOf(29, 7, 6),
                papers =
                    listOf(
                        Paper("Kolb, Finn, Sharpless", "Click Chemistry: Diverse Chemical Function from a Few Good Reactions", "Angew. Chem. Int. Ed. 40, 2004–2021", 2001, "10.1002/1521-3773(20010601)40:11<2004::AID-ANIE2004>3.0.CO;2-5"),
                        Paper("Rostovtsev, Green, Fokin, Sharpless", "A Stepwise Huisgen Cycloaddition Process: Copper(I)-Catalyzed Regioselective “Ligation” of Azides and Terminal Alkynes", "Angew. Chem. Int. Ed. 41, 2596–2599", 2002, "10.1002/1521-3773(20020715)41:14<2596::AID-ANIE2596>3.0.CO;2-4"),
                        Paper("Tornøe, Christensen, Meldal", "Peptidotriazoles on Solid Phase: [1,2,3]-Triazoles by Regiospecific Copper(I)-Catalyzed 1,3-Dipolar Cycloadditions of Terminal Alkynes to Azides", "J. Org. Chem. 67, 3057–3064", 2002, "10.1021/jo011148j"),
                    ),
            ),
            FrontierTopic(
                id = "organocatalysis",
                title = L10n("不对称有机催化：用小分子造出「单手」的分子", "Asymmetric organocatalysis: small molecules that make one-handed molecules"),
                tagline = L10n("不用金属也不用酶，一个氨基酸就能当催化剂。", "No metal and no enzyme: a single amino acid can be the catalyst."),
                prize = nobel(2021, "Chemistry", "化学", "Benjamin List, David MacMillan", "本杰明·李斯特、戴维·麦克米伦"),
                what = L10n(
                    "很多分子像左右手一样有两种互为镜像的形式（手性），药物往往只有其中一种有效。过去人们以为，要只造出一种「手」，催化剂只能是金属配合物或酶。2000 年，李斯特发现脯氨酸这种简单的氨基酸就能催化不对称的羟醛反应；同年麦克米伦设计出小的有机分子催化不对称的狄尔斯–阿尔德反应。",
                    "Many molecules come in two mirror-image forms, like left and right hands (chirality), and often only one of them works as a drug. It was thought that making just one hand needed a metal complex or an enzyme as catalyst. In 2000 List found that the simple amino acid proline catalyses an asymmetric aldol reaction, and in the same year MacMillan designed small organic molecules that catalyse an asymmetric Diels–Alder reaction.",
                ),
                why = L10n(
                    "有机小分子便宜、无毒、不怕空气和水，很适合工业生产。现在不少药物的合成步骤已经改用有机催化。",
                    "Small organic molecules are cheap, non-toxic and indifferent to air and water, which suits industrial production. Steps in the synthesis of a number of drugs now use organocatalysis.",
                ),
                open = L10n(
                    "催化剂用量还偏多，很多反应还找不到合适的有机催化剂；把它和光催化、电化学结合是眼下的热点。",
                    "The amount of catalyst needed is still rather high and many reactions have no suitable organocatalyst yet; combining it with photocatalysis and electrochemistry is a current focus.",
                ),
                elements = listOf(6, 7, 8),
                papers =
                    listOf(
                        Paper("List, Lerner, Barbas", "Proline-Catalyzed Direct Asymmetric Aldol Reactions", "J. Am. Chem. Soc. 122, 2395–2396", 2000, "10.1021/ja994280y"),
                        Paper("Ahrendt, Borths, MacMillan", "New Strategies for Organic Catalysis: The First Highly Enantioselective Organocatalytic Diels–Alder Reaction", "J. Am. Chem. Soc. 122, 4243–4244", 2000, "10.1021/ja000092s"),
                    ),
            ),
            FrontierTopic(
                id = "li_ion",
                title = L10n("锂离子电池：锂离子在两层「书架」之间来回搬家", "Lithium-ion batteries: lithium ions moving between two bookshelves"),
                tagline = L10n("手机、电动车里的电池，靠的是锂离子嵌进、脱出层状材料。", "The battery in phones and electric cars works by lithium ions slipping into and out of layered materials."),
                prize = nobel(2019, "Chemistry", "化学", "John Goodenough, M. Stanley Whittingham, Akira Yoshino", "约翰·古迪纳夫、斯坦利·惠廷厄姆、吉野彰"),
                what = L10n(
                    "锂是最轻的金属，也最容易失去电子，所以最适合做电池。但金属锂太活泼、不安全。办法是不用金属锂，只让锂离子（Li⁺）在正负极两种层状材料之间来回穿梭：充电时从正极脱出、嵌进负极的碳层之间，放电时再回去。1980 年古迪纳夫发现钴酸锂（LiCoO₂）可以做正极，电压达到 4 伏左右。",
                    "Lithium is the lightest metal and gives up its electron most readily, which makes it ideal for a battery; but the metal itself is too reactive to be safe. The answer is to use no lithium metal and let only lithium ions (Li⁺) shuttle between two layered materials: on charging they leave the positive electrode and slip between the carbon layers of the negative one, and on discharge they go back. In 1980 Goodenough found that lithium cobalt oxide (LiCoO₂) works as the positive electrode at about 4 volts.",
                ),
                why = L10n(
                    "1991 年这种电池上市，从此有了能放进口袋的手机和电脑，后来又有了电动车和储存风电、光电的大电池。",
                    "The battery went on sale in 1991 and made pocket-sized phones and computers possible, then electric cars and the large batteries that store wind and solar power.",
                ),
                open = L10n(
                    "钴又贵又少，所以有了磷酸铁锂和高镍正极；人们还在研究用固体电解质的固态电池、用钠代替锂的钠离子电池，以及怎样回收旧电池里的金属。",
                    "Cobalt is costly and scarce, hence lithium iron phosphate and high-nickel electrodes; work continues on solid-state batteries with a solid electrolyte, sodium-ion batteries that replace lithium with sodium, and recovering the metals from spent cells.",
                ),
                elements = listOf(3, 27, 6, 26, 11),
                papers = listOf(Paper("Mizushima, Jones, Wiseman, Goodenough", "LixCoO2 (0<x≤1): A new cathode material for batteries of high energy density", "Mater. Res. Bull. 15, 783–789", 1980, "10.1016/0025-5408(80)90012-4")),
            ),
            FrontierTopic(
                id = "perovskite",
                title = L10n("钙钛矿太阳能电池：十几年从 3.8% 到 26% 以上", "Perovskite solar cells: from 3.8% to more than 26% in a dozen years"),
                tagline = L10n("一类能用溶液「刷」出来的吸光晶体，效率已追上单晶硅。", "Light-absorbing crystals that can be coated from solution and now rival crystalline silicon."),
                prize = null,
                what = L10n(
                    "钙钛矿是一种晶体结构的名字，通式 ABX₃。用在太阳能电池里的那一类，A 是甲胺离子（CH₃NH₃⁺）或铯离子，B 是铅离子，X 是碘离子：每个铅被 6 个碘围成八面体，八面体共用顶点连成骨架，A 填在空隙里。2009 年宫坂力小组第一次把它用在电池里，效率只有 3.8%。",
                    "Perovskite is the name of a crystal structure with the general formula ABX₃. In the kind used in solar cells A is a methylammonium (CH₃NH₃⁺) or caesium ion, B is a lead ion and X is iodide: each lead sits in an octahedron of six iodides, the octahedra share corners to form the framework, and A fills the gaps. Miyasaka's group first used it in a cell in 2009, with an efficiency of only 3.8%.",
                ),
                why = L10n(
                    "它吸光能力很强，很薄的一层就够，而且可以在不高的温度下从溶液里成膜，比硅片省能、省料。实验室里单结电池的效率已超过 26%；叠在硅电池上面做成叠层电池，效率已超过 34%。",
                    "It absorbs light very strongly, so a very thin layer is enough, and it can be deposited from solution at modest temperatures, using less energy and material than silicon wafers. Single-junction laboratory cells have passed 26%, and stacked on a silicon cell as a tandem they have passed 34%.",
                ),
                open = L10n(
                    "怕水、怕热、怕光照久了会分解，寿命还比不上硅电池；里面的铅也是个环境问题，人们在试着用锡代替。",
                    "It is degraded by water, heat and long exposure to light, so its lifetime still falls short of silicon; the lead in it is an environmental concern too, and tin is being tried in its place.",
                ),
                elements = listOf(82, 53, 55, 50),
                papers = listOf(Paper("Kojima, Teshima, Shirai, Miyasaka", "Organometal Halide Perovskites as Visible-Light Sensitizers for Photovoltaic Cells", "J. Am. Chem. Soc. 131, 6050–6051", 2009, "10.1021/ja809598r")),
                models = listOf("perovskite"),
            ),
            FrontierTopic(
                id = "graphene",
                title = L10n("石墨烯：只有一个原子厚的碳", "Graphene: carbon one atom thick"),
                tagline = L10n("用胶带从石墨上一层层撕下来的，打开了二维材料的大门。", "Peeled from graphite with sticky tape, it opened the door to two-dimensional materials."),
                prize = nobel(2010, "Physics", "物理学", "Andre Geim, Konstantin Novoselov", "安德烈·海姆、康斯坦丁·诺沃肖洛夫"),
                what = L10n(
                    "石墨是一层层碳原子叠起来的，每层里碳原子排成六边形的蜂窝。2004 年海姆和诺沃肖洛夫用胶带反复粘撕石墨，得到了只有一层原子的薄片，并测出它能导电。这就是石墨烯。",
                    "Graphite is a stack of layers in which carbon atoms form a hexagonal honeycomb. In 2004 Geim and Novoselov peeled graphite again and again with sticky tape, obtained flakes a single atom thick and showed that they conduct electricity. This is graphene.",
                ),
                why = L10n(
                    "它是已知最薄的材料，也是最结实的材料之一，电子在里面跑得极快。在它之后，人们又剥出了氮化硼、二硫化钼等几百种二维材料，还能像搭积木一样把不同的层叠起来。",
                    "It is the thinnest material known and one of the strongest, and electrons move through it extremely fast. After it hundreds of other two-dimensional materials were peeled off, boron nitride and molybdenum disulfide among them, and different layers can be stacked like building blocks.",
                ),
                open = L10n(
                    "2018 年发现，把两层石墨烯错开约 1.1° 叠在一起，它在低温下会变成超导体。这个「魔角」开出了一个新领域：靠转角来调控材料的性质。",
                    "In 2018 two graphene layers stacked with a twist of about 1.1° were found to become superconducting at low temperature. This magic angle opened a new field: tuning a material's properties by the twist between its layers.",
                ),
                elements = listOf(6, 5, 42),
                papers =
                    listOf(
                        Paper("Novoselov, Geim, Morozov, Jiang et al.", "Electric Field Effect in Atomically Thin Carbon Films", "Science 306, 666–669", 2004, "10.1126/science.1102896"),
                        Paper("Cao, Fatemi, Fang, Watanabe et al.", "Unconventional superconductivity in magic-angle graphene superlattices", "Nature 556, 43–50", 2018, "10.1038/nature26160"),
                    ),
            ),
            FrontierTopic(
                id = "c60",
                title = L10n("富勒烯 C₆₀：60 个碳原子拼成的足球", "Buckminsterfullerene C₆₀: a football of sixty carbon atoms"),
                tagline = L10n("碳除了金刚石和石墨，还有笼子一样的分子。", "Besides diamond and graphite, carbon also forms cage-like molecules."),
                prize = nobel(1996, "Chemistry", "化学", "Robert Curl, Harold Kroto, Richard Smalley", "罗伯特·柯尔、哈罗德·克罗托、理查德·斯莫利"),
                what = L10n(
                    "1985 年，克罗托、柯尔和斯莫利用激光气化石墨，在产物里发现了一种特别稳定的、正好由 60 个碳原子组成的分子。他们推断它是一个空心的球：12 个五边形和 20 个六边形，和足球的拼法一样。",
                    "In 1985 Kroto, Curl and Smalley vaporised graphite with a laser and found among the products an unusually stable molecule of exactly sixty carbon atoms. They deduced that it is a hollow ball of 12 pentagons and 20 hexagons, stitched together like a football.",
                ),
                why = L10n(
                    "它让人们意识到碳还能卷成封闭的笼子和管子，随后发现的碳纳米管和石墨烯都由此而来。",
                    "It showed that carbon can also curl into closed cages and tubes; carbon nanotubes and graphene followed from that realisation.",
                ),
                open = L10n(
                    "天文学家已经在行星状星云和星际空间里探测到了 C₆₀；它的衍生物被用在有机太阳能电池里。",
                    "Astronomers have detected C₆₀ in planetary nebulae and in interstellar space, and its derivatives are used in organic solar cells.",
                ),
                elements = listOf(6),
                papers = listOf(Paper("Kroto, Heath, O'Brien, Curl, Smalley", "C60: Buckminsterfullerene", "Nature 318, 162–163", 1985, "10.1038/318162a0")),
            ),
            FrontierTopic(
                id = "single_atom",
                title = L10n("单原子催化：让每一个贵金属原子都干活", "Single-atom catalysis: putting every precious atom to work"),
                tagline = L10n("把铂一个原子一个原子地分散开，固定在载体上。", "Platinum spread out atom by atom and anchored on a support."),
                prize = null,
                what = L10n(
                    "铂、钯这些贵金属是很好的催化剂，但通常做成纳米颗粒，只有表面的原子碰得到反应物，里面的都浪费了。2011 年张涛、李隽、刘景月等人把单个的铂原子固定在氧化铁的表面，证明这样孤立的原子催化一氧化碳氧化的活性很高，并提出了「单原子催化」这个概念。",
                    "Precious metals such as platinum and palladium are excellent catalysts, but they are usually made as nanoparticles in which only the surface atoms meet the reactants and those inside are wasted. In 2011 Tao Zhang, Jun Li, Jingyue Liu and co-workers anchored single platinum atoms on the surface of iron oxide, showed that these isolated atoms are highly active for the oxidation of carbon monoxide, and proposed the term single-atom catalysis.",
                ),
                why = L10n(
                    "金属的利用率接近 100%，贵金属用量可以大大减少；而且每个活性位点都长得一样，更容易弄清催化到底是怎么发生的。",
                    "Nearly every metal atom is used, so far less precious metal is needed; and since every active site looks the same it is easier to work out how the catalysis really happens.",
                ),
                open = L10n(
                    "单个原子容易聚到一起变回颗粒，怎样在高温和高负载量下把它们稳住，是这个领域的核心问题。它正被用于燃料电池、二氧化碳转化和精细化工。",
                    "Single atoms tend to clump back into particles; keeping them apart at high temperature and high loading is the central problem. The approach is being applied to fuel cells, converting carbon dioxide and fine chemicals.",
                ),
                elements = listOf(78, 26, 8, 46),
                papers = listOf(Paper("Qiao, Wang, Yang, Allard et al.", "Single-atom catalysis of CO oxidation using Pt1/FeOx", "Nature Chemistry 3, 634–641", 2011, "10.1038/nchem.1095")),
            ),
            FrontierTopic(
                id = "superheavy",
                title = L10n("超重元素：周期表的尽头在哪里", "Superheavy elements: where does the periodic table end"),
                tagline = L10n("118 号元素只造出过几个原子，存在不到千分之一秒。", "Only a few atoms of element 118 have ever been made, each lasting less than a thousandth of a second."),
                prize = null,
                what = L10n(
                    "92 号铀之后的元素几乎都要靠人工合成：用加速器把一种原子核打到另一种上，让它们偶尔融合。118 号元素是俄罗斯杜布纳和美国利弗莫尔的科学家合作造出来的：用钙-48 轰击锎-249，一共只观测到几个原子，半衰期不到 1 毫秒。它在 2016 年被命名为 Oganesson（Og），第七周期到此填满。",
                    "Almost every element beyond uranium, number 92, has to be made artificially: an accelerator fires one kind of nucleus at another and now and then two fuse. Element 118 was made in a collaboration between Dubna in Russia and Livermore in the United States by bombarding californium-249 with calcium-48; only a few atoms were seen, with a half-life under a millisecond. It was named oganesson (Og) in 2016, completing the seventh period.",
                ),
                why = L10n(
                    "理论预言，质子数和中子数凑到某些「幻数」附近时，超重原子核会特别稳定，形成一座「稳定岛」。能不能登上这座岛，关系到我们对原子核的理解。超重元素的化学性质也可能不再服从同族规律，因为内层电子运动得接近光速。",
                    "Theory predicts that near certain magic numbers of protons and neutrons superheavy nuclei should be unusually stable, forming an island of stability. Reaching it would test our understanding of the nucleus. The chemistry of superheavy elements may also break the pattern of their groups, because their inner electrons move at close to the speed of light.",
                ),
                open = L10n(
                    "119 号和 120 号元素还没有造出来，它们将开启第八周期。钙-48 已经不够用了，几个实验室正在试用钛-50、铬-54 这些更重的「炮弹」。",
                    "Elements 119 and 120, which would begin an eighth period, have not yet been made. Calcium-48 no longer suffices, and several laboratories are trying heavier projectiles such as titanium-50 and chromium-54.",
                ),
                elements = listOf(118, 20, 98, 92),
                papers = listOf(Paper("Oganessian, Utyonkov, Lobanov, Abdullin et al.", "Synthesis of the isotopes of elements 118 and 116 in the 249Cf and 245Cm + 48Ca fusion reactions", "Phys. Rev. C 74, 044602", 2006, "10.1103/PhysRevC.74.044602")),
            ),
            FrontierTopic(
                id = "hea",
                title = L10n("高熵合金：五种金属等量混在一起", "High-entropy alloys: five metals in equal parts"),
                tagline = L10n("传统合金以一种金属为主；这里谁也不是主角。", "Ordinary alloys are built on one main metal; here none is the principal."),
                prize = null,
                what = L10n(
                    "钢以铁为主，铝合金以铝为主。2004 年，英国的坎托和台湾的叶均蔚各自报道：把五种或更多金属按差不多相等的比例熔在一起，得到的不是一堆杂乱的化合物，而常常是结构很简单的单一固溶体。最有名的是铬、锰、铁、钴、镍各占五分之一的「坎托合金」。",
                    "Steel is built on iron and aluminium alloys on aluminium. In 2004 Cantor in Britain and Yeh in Taiwan independently reported that melting five or more metals together in nearly equal proportions gives, not a jumble of compounds, but often a single solid solution with a very simple structure. The best known is the Cantor alloy: chromium, manganese, iron, cobalt and nickel, one fifth each.",
                ),
                why = L10n(
                    "可选的配方多得数不清。坎托合金在液氮温度下反而更强、更韧，而一般金属越冷越脆；别的高熵合金有的极耐高温，有的极耐腐蚀。",
                    "The number of possible recipes is beyond counting. The Cantor alloy becomes stronger and tougher at liquid-nitrogen temperature, where ordinary metals turn brittle; other high-entropy alloys resist extreme heat or corrosion.",
                ),
                open = L10n(
                    "配方太多，试不过来，所以人们用计算和机器学习来预测哪些组合值得做；这个思路也已经用到了陶瓷和催化剂上。",
                    "There are too many recipes to try, so computation and machine learning are used to predict which combinations are worth making; the idea has also been carried over to ceramics and catalysts.",
                ),
                elements = listOf(24, 25, 26, 27, 28),
                papers =
                    listOf(
                        Paper("Cantor, Chang, Knight, Vincent", "Microstructural development in equiatomic multicomponent alloys", "Mater. Sci. Eng. A 375–377, 213–218", 2004, "10.1016/j.msea.2003.10.257"),
                        Paper("Gludovatz, Hohenwarter, Catoor, Chang et al.", "A fracture-resistant high-entropy alloy for cryogenic applications", "Science 345, 1153–1158", 2014, "10.1126/science.1254581"),
                    ),
            ),
            FrontierTopic(
                id = "hydride_superconductor",
                title = L10n("高压氢化物：零下 23 ℃ 的超导体", "Hydrides under pressure: a superconductor at −23 °C"),
                tagline = L10n("离室温超导只差一步，但要一百多万个大气压。", "One step from room-temperature superconductivity, at more than a million atmospheres."),
                prize = null,
                what = L10n(
                    "超导体的电阻为零，但通常要冷到零下两百多度。2015 年，德国的埃雷梅茨小组把硫化氢压到约 150 万个大气压，它变成了超导体，转变温度 203 K（零下 70 ℃）。2019 年他们又在氢化镧里测到 250 K（零下 23 ℃），压强约 170 万个大气压。",
                    "A superconductor has zero resistance but usually has to be cooled to more than two hundred degrees below zero. In 2015 Eremets's group in Germany squeezed hydrogen sulfide to about 1.5 million atmospheres and it became a superconductor at 203 K (−70 °C). In 2019 they measured 250 K (−23 °C) in lanthanum hydride at about 1.7 million atmospheres.",
                ),
                why = L10n(
                    "氢原子最轻，振动最快，理论上最有利于超导。这些实验证实了理论的预言，说明室温超导在原理上是可能的。",
                    "Hydrogen atoms are the lightest and vibrate fastest, which in theory favours superconductivity most. These experiments confirmed the prediction and showed that room-temperature superconductivity is possible in principle.",
                ),
                open = L10n(
                    "这样的压强只能在两颗金刚石的尖端之间实现，样品比头发丝还细。能不能在常压下保持住，还没有答案。2020 年和 2023 年有两篇声称实现室温超导的论文，后来都被期刊撤稿了：这个领域需要特别小心地求证。",
                    "Such pressures exist only between the tips of two diamonds, on samples thinner than a hair. Whether the effect can be kept at ordinary pressure is unanswered. Two papers, in 2020 and 2023, that claimed room-temperature superconductivity were later retracted by the journal: this is a field where claims need especially careful checking.",
                ),
                elements = listOf(1, 16, 57),
                papers =
                    listOf(
                        Paper("Drozdov, Eremets, Troyan, Ksenofontov, Shylin", "Conventional superconductivity at 203 kelvin at high pressures in the sulfur hydride system", "Nature 525, 73–76", 2015, "10.1038/nature14964"),
                        Paper("Drozdov, Kong, Minkov, Besedin et al.", "Superconductivity at 250 K in lanthanum hydride under high pressures", "Nature 569, 528–531", 2019, "10.1038/s41586-019-1201-8"),
                    ),
            ),
            FrontierTopic(
                id = "molecular_machines",
                title = L10n("分子机器：只会朝一个方向转的分子马达", "Molecular machines: a molecular motor that turns one way only"),
                tagline = L10n("比头发丝细几万倍的轮子、轴和马达。", "Wheels, axles and motors tens of thousands of times thinner than a hair."),
                prize = nobel(2016, "Chemistry", "化学", "Jean-Pierre Sauvage, J. Fraser Stoddart, Bernard Feringa", "让-皮埃尔·索瓦日、弗雷泽·斯托达特、伯纳德·费林加"),
                what = L10n(
                    "索瓦日把两个环状分子像链条一样套在一起；斯托达特把一个环穿在一根分子「轴」上，让它能来回滑动。1999 年费林加做出了第一个分子马达：一个碳碳双键两边连着两片「桨叶」，用光一照，它就绕着双键朝固定的方向一圈圈地转。",
                    "Sauvage linked two ring-shaped molecules like the links of a chain; Stoddart threaded a ring on a molecular axle so that it can slide to and fro. In 1999 Feringa made the first molecular motor: two paddles on either side of a carbon–carbon double bond which, under light, rotate about the bond round and round in one fixed direction.",
                ),
                why = L10n(
                    "分子平时只会乱动。让它朝一个方向运动，就像第一次造出了电动机：以后能用它做什么，现在还很难想象。2011 年费林加小组做出了四个「轮子」都是分子马达的纳米小车，能在金属表面上往前开。",
                    "Molecules ordinarily just jiggle at random. Making one move in a single direction is like building the first electric motor: what it will be used for is still hard to foresee. In 2011 Feringa's group built a nanocar whose four wheels are molecular motors and which drives forward across a metal surface.",
                ),
                open = L10n(
                    "人们正在试着让许多分子马达一起用力，做成能伸缩的人工肌肉、能按指令开合的药物载体和会自己改变形状的材料。",
                    "Researchers are trying to make many motors pull together: artificial muscles that contract, drug carriers that open on command and materials that change their own shape.",
                ),
                elements = listOf(6),
                papers =
                    listOf(
                        Paper("Koumura, Zijlstra, van Delden, Harada, Feringa", "Light-driven monodirectional molecular rotor", "Nature 401, 152–155", 1999, "10.1038/43646"),
                        Paper("Kudernac, Ruangsupapichat, Parschau, Maciá et al.", "Electrically driven directional motion of a four-wheeled molecule on a metal surface", "Nature 479, 208–211", 2011, "10.1038/nature10587"),
                    ),
            ),
            FrontierTopic(
                id = "alphafold",
                title = L10n("AlphaFold：让计算机算出蛋白质的形状", "AlphaFold: computing the shape of a protein"),
                tagline = L10n("一条氨基酸链会折成什么样子？这个问题困扰了化学家五十年。", "What shape will a chain of amino acids fold into? The question puzzled chemists for fifty years."),
                prize = nobel(2024, "Chemistry", "化学", "David Baker; Demis Hassabis, John Jumper", "戴维·贝克；德米斯·哈萨比斯、约翰·江珀"),
                what = L10n(
                    "蛋白质是 20 种氨基酸连成的长链，链会自己折叠成特定的三维形状，形状决定它能做什么。用实验测一个结构常常要花几年。2020 年，哈萨比斯和江珀的 AlphaFold2 第一次做到：只给氨基酸的顺序，预测出的结构大多数能和实验结果一样准。",
                    "A protein is a long chain of twenty kinds of amino acid that folds by itself into a particular three-dimensional shape, and the shape decides what it can do. Determining one structure by experiment often takes years. In 2020 Hassabis and Jumper's AlphaFold2 managed for the first time, given only the order of the amino acids, to predict most structures as accurately as experiment.",
                ),
                why = L10n(
                    "它已经预测了两亿多个蛋白质的结构并公开，几乎覆盖了所有已知的蛋白质。贝克则反过来做：先设计一个自然界没有的形状，再算出什么样的氨基酸顺序能折成它，由此造出了全新的蛋白质。",
                    "It has predicted and published more than two hundred million protein structures, covering almost every known protein. Baker works the other way round: he designs a shape that does not exist in nature, computes which sequence of amino acids will fold into it, and so makes entirely new proteins.",
                ),
                open = L10n(
                    "预测蛋白质怎样动、怎样和药物分子以及别的蛋白质结合，仍然很难；设计出能在工业上使用的人造酶是下一个目标。",
                    "Predicting how proteins move and how they bind drug molecules and each other is still hard; designing artificial enzymes good enough for industry is the next goal.",
                ),
                elements = listOf(6, 7, 8),
                papers = listOf(Paper("Jumper, Evans, Pritzel, Green et al.", "Highly accurate protein structure prediction with AlphaFold", "Nature 596, 583–589", 2021, "10.1038/s41586-021-03819-2")),
            ),
            FrontierTopic(
                id = "crispr",
                title = L10n("CRISPR：能按地址剪开 DNA 的分子剪刀", "CRISPR: molecular scissors that cut DNA at a chosen address"),
                tagline = L10n("一段 RNA 当「地址」，一个蛋白质当「剪刀」。", "A piece of RNA is the address and a protein is the scissors."),
                prize = nobel(2020, "Chemistry", "化学", "Emmanuelle Charpentier, Jennifer Doudna", "埃马纽埃尔·沙尔庞捷、珍妮弗·杜德纳"),
                what = L10n(
                    "DNA 是一条很长的链，骨架由磷酸和糖交替连成。细菌有一种对付病毒的办法：蛋白质 Cas9 带着一段 RNA，RNA 和病毒 DNA 上互补的那一段配上对，Cas9 就在那里把 DNA 的磷酸酯键切断。2012 年沙尔庞捷和杜德纳证明，只要换一段 RNA，就能让 Cas9 去剪任何指定的位置。",
                    "DNA is a very long chain whose backbone alternates phosphate and sugar. Bacteria defend themselves against viruses with the protein Cas9, which carries a piece of RNA: where the RNA pairs with the matching stretch of viral DNA, Cas9 cuts the phosphate ester bonds of the DNA. In 2012 Charpentier and Doudna showed that by changing the RNA, Cas9 can be sent to cut at any chosen place.",
                ),
                why = L10n(
                    "改写基因从此变得又快又便宜，成了生物实验室的日常工具。2023 年，第一种基于 CRISPR 的疗法获批，用来治疗镰状细胞病和β地中海贫血。",
                    "Rewriting genes became quick and cheap, an everyday laboratory tool. In 2023 the first therapy based on CRISPR was approved, for sickle-cell disease and beta-thalassaemia.",
                ),
                open = L10n(
                    "剪错地方（脱靶）的风险还要再降低；新一代的方法不剪断 DNA，而是直接把一个碱基改成另一个。它也带来了必须认真对待的伦理问题。",
                    "The risk of cutting in the wrong place (off-target effects) must be reduced further; newer methods do not cut the DNA at all but change one base directly into another. The technique also raises ethical questions that have to be taken seriously.",
                ),
                elements = listOf(15, 7, 6),
                papers = listOf(Paper("Jinek, Chylinski, Fonfara, Hauer, Doudna, Charpentier", "A Programmable Dual-RNA–Guided DNA Endonuclease in Adaptive Bacterial Immunity", "Science 337, 816–821", 2012, "10.1126/science.1225829")),
            ),
            // ---- v1.34.0: seven more (DOIs checked against Crossref, 2026-12-04) ----
            FrontierTopic(
                id = "cof",
                title = L10n("共价有机框架：只用轻元素搭的多孔晶体", "Covalent organic frameworks: porous crystals built from light elements only"),
                tagline = L10n("不用金属，靠 B—O、C—N 这样的共价键把有机分子拼成整齐的网。", "No metal: covalent bonds such as B–O and C–N join organic molecules into a regular net."),
                prize = null,
                what = L10n(
                    "金属有机框架用金属离子当接头；共价有机框架连接头也是共价键。2005 年的第一批用的是含硼酸基的苯环分子：它们彼此脱水，硼和氧连成六元环，把分子拼成一层层蜂窝状的网，层与层叠起来就留下笔直的孔道。整块材料只有硼、碳、氧、氢。",
                    "A metal–organic framework uses metal ions as joints; in a covalent organic framework even the joints are covalent bonds. The first ones, in 2005, were made from benzene molecules carrying boronic acid groups: they lose water to each other, boron and oxygen close into six-membered rings and the molecules are stitched into honeycomb sheets, which stack to leave straight channels. The whole material is boron, carbon, oxygen and hydrogen.",
                ),
                why = L10n(
                    "全是轻原子，所以很轻；全是强的共价键，所以比较耐热。孔的大小和内壁的基团都可以在设计分子时定下来，可以用来分离气体、储存气体、做催化剂的骨架和电池的电极材料。",
                    "Made only of light atoms, it is very light; held only by strong covalent bonds, it stands heat fairly well. The size of the pores and the groups lining them are set when the molecules are designed, for separating and storing gases, as a scaffold for catalysts and as electrode material for batteries.",
                ),
                open = L10n(
                    "共价键一旦形成就不容易拆开重来，所以很难长出大块的单晶，多数是细小的粉末。最早用的硼氧环遇水会分解，后来换成更耐水的 C=N 等连接方式。怎样大量、便宜地做出结晶好的材料，还在摸索。",
                    "A covalent bond, once made, is not easily undone and remade, so large single crystals are hard to grow and most samples are fine powders. The boron–oxygen rings of the first ones are broken by water; later linkages such as C=N resist it better. Making well-crystallised material cheaply and in bulk is still being worked out.",
                ),
                elements = listOf(5, 6, 8),
                papers = listOf(Paper("Côté, Benin, Ockwig, O'Keeffe, Matzger, Yaghi", "Porous, Crystalline, Covalent Organic Frameworks", "Science 310, 1166–1170", 2005, "10.1126/science.1120411")),
            ),
            FrontierTopic(
                id = "directed_evolution",
                title = L10n("酶的定向进化：在试管里重演自然选择", "Directed evolution of enzymes: natural selection replayed in a test tube"),
                tagline = L10n("不去算怎么改，而是随机改、挑最好的、再改，一轮一轮往上爬。", "Do not calculate what to change: change at random, keep the best, change again, and climb round by round."),
                prize = nobel(2018, "Chemistry", "化学", "Frances Arnold (with George Smith and Gregory Winter)", "弗朗西丝·阿诺德（与乔治·史密斯、格雷戈里·温特分享）"),
                what = L10n(
                    "酶是蛋白质做的催化剂，在水里、常温下工作，但人需要的反应条件往往不是这样。做法是：给酶的基因引入随机突变，得到成千上万个略有不同的酶，测出其中表现最好的几个，以它们为起点再来一轮。1993 年的这篇论文让一种蛋白酶经过几轮之后，在很浓的有机溶剂里的活性提高了两百多倍。",
                    "Enzymes are catalysts made of protein that work in water at ordinary temperatures, which is often not what a chemist needs. The method: put random mutations into the gene of an enzyme to get thousands of slightly different enzymes, find the few that perform best, and start the next round from them. In this 1993 paper a few rounds raised the activity of a protease in concentrated organic solvent more than two hundredfold.",
                ),
                why = L10n(
                    "这样改出来的酶已经在工厂里用：洗衣粉里耐碱耐热的酶，生产糖尿病药西格列汀的酶，把植物原料变成燃料和化学品的酶。它们代替了要用重金属、高压或有毒溶剂的步骤。",
                    "Enzymes improved this way are at work in factories: alkali- and heat-proof enzymes in washing powder, the enzyme that makes the diabetes drug sitagliptin, enzymes that turn plant material into fuels and chemicals. They replace steps that needed heavy metals, high pressure or toxic solvents.",
                ),
                open = L10n(
                    "每一轮都要造出并测试大量变体，很费时间。现在人们用机器学习预测哪些突变值得试，也在教酶催化自然界根本没有的反应，比如形成碳—硅键。",
                    "Every round means making and testing a great many variants, which takes time. Machine learning is now used to predict which mutations are worth trying, and enzymes are being taught reactions that do not exist in nature, such as forming carbon–silicon bonds.",
                ),
                elements = listOf(6, 7, 8, 16),
                papers = listOf(Paper("Chen, Arnold", "Tuning the activity of an enzyme for unusual environments: sequential random mutagenesis of subtilisin E for catalysis in dimethylformamide", "Proc. Natl. Acad. Sci. USA 90, 5618–5622", 1993, "10.1073/pnas.90.12.5618")),
            ),
            FrontierTopic(
                id = "petase",
                title = L10n("吃塑料的酶：让饮料瓶回到原料", "Plastic-eating enzymes: turning bottles back into their raw materials"),
                tagline = L10n("一种细菌长出了能切开聚酯的酶，人们正把它改得更快。", "A bacterium evolved an enzyme that cuts polyester, and people are making it faster."),
                prize = null,
                what = L10n(
                    "饮料瓶的塑料 PET 是聚酯：对苯二甲酸和乙二醇一个接一个用酯基连起来。2016 年，日本的研究者在一个回收塑料瓶的地方找到一种细菌，它分泌两种酶，把酯基一个个水解开，最后得到的正是对苯二甲酸和乙二醇，细菌拿它们当食物。",
                    "PET, the plastic of drink bottles, is a polyester: terephthalic acid and ethylene glycol joined one after another through ester groups. In 2016 researchers in Japan found, at a bottle-recycling site, a bacterium that secretes two enzymes which hydrolyse those ester groups one by one, ending with terephthalic acid and ethylene glycol, which the bacterium uses as food.",
                ),
                why = L10n(
                    "现在回收塑料瓶大多是熔了重做，每做一次质量就差一点。用酶把它拆回两种原料，再聚合，得到的和新的一样，可以一直循环下去。",
                    "Most bottle recycling today melts the plastic and reshapes it, and the quality drops a little each time. Taking it apart with enzymes into its two raw materials and polymerising again gives plastic as good as new, round and round.",
                ),
                open = L10n(
                    "天然的酶很慢：一片薄膜要几个星期。瓶身里排列整齐（结晶）的部分尤其难啃。经过改造的酶已经快了很多，开始有工厂在试。更难的是聚乙烯、聚丙烯：它们的链上只有 C—C 键，没有可以水解的酯基。",
                    "The natural enzyme is slow: weeks for a thin film. The orderly (crystalline) part of a bottle is especially hard to attack. Engineered enzymes are far faster and are being tried in pilot plants. Much harder are polyethylene and polypropylene, whose chains are all C–C bonds with no ester group to hydrolyse.",
                ),
                elements = listOf(6, 8, 1),
                papers = listOf(Paper("Yoshida, Hiraga, Takehana, Taniguchi, Yamaji, Maeda, Toyohara, Miyamoto, Kimura, Oda", "A bacterium that degrades and assimilates poly(ethylene terephthalate)", "Science 351, 1196–1199", 2016, "10.1126/science.aad6359")),
            ),
            FrontierTopic(
                id = "co2_reduction",
                title = L10n("电还原二氧化碳：用电把废气变回燃料", "Electroreduction of carbon dioxide: electricity turns a waste gas back into fuel"),
                tagline = L10n("同样通电，金电极出一氧化碳，铜电极却能出甲烷和乙烯。", "With the same current a gold electrode gives carbon monoxide, but a copper one gives methane and ethylene."),
                prize = null,
                what = L10n(
                    "把二氧化碳通进水溶液，在电极上给它电子，它就被还原。1985 年堀善夫比较了多种金属电极：金、银主要出一氧化碳，锡、铅主要出甲酸根，只有铜能把碳一直加氢，得到甲烷，后来还发现乙烯和乙醇。为什么偏偏是铜，至今仍在研究。",
                    "Bubble carbon dioxide into a water solution, give it electrons at an electrode, and it is reduced. In 1985 Yoshio Hori compared many metal electrodes: gold and silver give mainly carbon monoxide, tin and lead mainly formate, and only copper carries the carbon on to methane, and, as found later, ethylene and ethanol. Why copper alone does this is still being studied.",
                ),
                why = L10n(
                    "如果电来自太阳能和风能，这就是把排出去的二氧化碳重新变成燃料和化工原料，也是把多余的电存进化学键里的一种办法。",
                    "If the electricity comes from sun and wind, this turns emitted carbon dioxide back into fuels and chemical feedstocks, and is also a way of storing surplus electricity in chemical bonds.",
                ),
                open = L10n(
                    "铜一次会出十几种产物，很难只要其中一种；水自己被还原出氢气，会抢走电子；一大部分二氧化碳和碱反应变成碳酸盐，白白损失。要让它在经济上划算，还差得远。",
                    "Copper gives a dozen products at once, and getting just one is hard; water is itself reduced to hydrogen, stealing electrons; a large share of the carbon dioxide reacts with alkali to carbonate and is lost. It is still far from paying its way.",
                ),
                elements = listOf(29, 6, 8, 79, 47),
                papers = listOf(Paper("Hori, Kikuchi, Suzuki", "Production of CO and CH4 in electrochemical reduction of CO2 at metal electrodes in aqueous hydrogencarbonate solution", "Chem. Lett. 14, 1695–1698", 1985, "10.1246/cl.1985.1695")),
            ),
            FrontierTopic(
                id = "green_ammonia",
                title = L10n("绿色合成氨：不烧天然气，能不能做出化肥", "Green ammonia: can fertiliser be made without burning natural gas"),
                tagline = L10n("N≡N 三键是最牢的化学键之一，一百多年来只有高温高压这一条路。", "The N≡N triple bond is one of the strongest there is, and for over a century heat and pressure have been the only way through."),
                prize = null,
                what = L10n(
                    "哈伯法在四五百摄氏度、一两百个大气压下让氮气和氢气在铁催化剂上化合成氨，氢气来自天然气或煤。全世界一半人口的粮食靠它做的化肥。新的想法是在常温常压下用电直接把氮气还原成氨。这篇 2019 年的论文先做了一件基础的事：很多「成功」的报道其实测到的是杂质里的氨，作者给出了用氮-15 标记来验证的严格办法，并确认用锂做媒介的那条路线确实能把氮气变成氨。",
                    "The Haber process combines nitrogen and hydrogen into ammonia over an iron catalyst at four to five hundred degrees Celsius and one to two hundred atmospheres, with the hydrogen taken from natural gas or coal. Half the world's food depends on the fertiliser it makes. The new idea is to reduce nitrogen straight to ammonia with electricity at room temperature and pressure. This 2019 paper did something basic first: many reported successes had in fact measured ammonia from impurities, and the authors set out a strict test using nitrogen-15 labelling, confirming that the route mediated by lithium really does turn nitrogen into ammonia.",
                ),
                why = L10n(
                    "合成氨用掉全世界能源的百分之一到二，排放的二氧化碳也是这个量级。如果能用可再生的电在田边小规模地做，化肥就不必依赖化石燃料和大工厂；氨本身也可以当不含碳的燃料。",
                    "Ammonia synthesis uses one to two per cent of the world's energy and emits carbon dioxide on the same scale. If it could be done on a small scale beside the fields with renewable electricity, fertiliser would no longer depend on fossil fuel and giant plants; ammonia itself can also serve as a carbon-free fuel.",
                ),
                open = L10n(
                    "现在电还原的速度和效率离实用还差几个数量级：大部分电子都跑去生成氢气了。另一条更现实的路是仍然用哈伯法，但氢气改由电解水来制。",
                    "The rate and efficiency of electroreduction are still orders of magnitude short of practical: most of the electrons go to making hydrogen. A nearer-term route keeps the Haber process but makes its hydrogen by electrolysing water.",
                ),
                elements = listOf(7, 1, 3, 26),
                papers = listOf(Paper("Andersen, Čolić, Yang, Schwalbe, Nielander, McEnaney, … Chorkendorff", "A rigorous electrochemical ammonia synthesis protocol with quantitative isotope measurements", "Nature 570, 504–508", 2019, "10.1038/s41586-019-1260-x")),
            ),
            FrontierTopic(
                id = "metathesis",
                title = L10n("烯烃复分解：让碳碳双键交换舞伴", "Olefin metathesis: carbon–carbon double bonds change partners"),
                tagline = L10n("两个 C=C 双键各自断开，再交叉着重新接上。", "Two C=C double bonds each break and join up again crosswise."),
                prize = nobel(2005, "Chemistry", "化学", "Yves Chauvin, Robert Grubbs, Richard Schrock", "伊夫·肖万、罗伯特·格拉布、理查德·施罗克"),
                what = L10n(
                    "催化剂是一个金属原子和碳之间的双键（金属卡宾）。它和烯烃的 C=C 并排靠拢，先合成一个含金属的四元环，再从另一个方向裂开：结果是金属换了一个碳伙伴，烯烃也换了一半。如此往复，双键两头的基团就被重新搭配。这篇 1999 年的论文报道了第二代钌催化剂：活性高，又不怕空气和水。",
                    "The catalyst is a double bond between a metal atom and carbon (a metal carbene). It lines up beside the C=C of an alkene, the two close into a four-membered ring containing the metal, and the ring opens the other way: the metal has a new carbon partner and so has half the alkene. Repeated, this reshuffles the groups on the two ends of double bonds. This 1999 paper reported the second-generation ruthenium catalyst: highly active, and unharmed by air and water.",
                ),
                why = L10n(
                    "碳碳键是有机分子的骨架，而它恰恰最难随意拆装。有了这个反应，可以把长链两端的双键接起来关成大环（很多药物是大环），可以把环状烯烃打开连成高分子，也可以把植物油改造成化工原料。",
                    "Carbon–carbon bonds are the skeleton of organic molecules, and exactly the bonds hardest to take apart and remake at will. With this reaction the double bonds at two ends of a chain can be joined to close a large ring (many drugs are large rings), cyclic alkenes can be opened into polymers, and plant oils turned into chemical feedstocks.",
                ),
                open = L10n(
                    "新生成的双键有顺、反两种排法，怎样只要其中一种，仍是难题。钌很贵，人们想用铁这样便宜的金属做同样的事，还没有成功。",
                    "The new double bond can form cis or trans, and getting only one of them is still hard. Ruthenium is expensive; doing the same with a cheap metal such as iron has not yet succeeded.",
                ),
                elements = listOf(44, 6, 42),
                papers = listOf(Paper("Scholl, Ding, Lee, Grubbs", "Synthesis and Activity of a New Generation of Ruthenium-Based Olefin Metathesis Catalysts Coordinated with 1,3-Dimesityl-4,5-dihydroimidazol-2-ylidene Ligands", "Org. Lett. 1, 953–956", 1999, "10.1021/ol990909q")),
            ),
            FrontierTopic(
                id = "photoredox",
                title = L10n("可见光催化：用一盏灯推动化学反应", "Visible-light photoredox catalysis: a lamp drives the chemistry"),
                tagline = L10n("催化剂吸收一个光子，变成既能给电子、又能拿电子的活泼状态。", "The catalyst absorbs a photon and becomes a reactive state that can both give and take an electron."),
                prize = null,
                what = L10n(
                    "多数有机分子不吸收可见光。加一点会吸光的催化剂，比如钌和联吡啶的配合物：它吸收蓝光后，一个电子被抬到高能级，这时它既容易丢掉这个电子，又容易再接一个。它和反应物之间一次只转移一个电子，于是在室温下温和地产生出自由基。2008 年的这篇论文把它和有机小分子催化合在一起，做出了以前很难的不对称反应。",
                    "Most organic molecules do not absorb visible light. Add a little catalyst that does, such as a complex of ruthenium with bipyridine: on absorbing blue light one of its electrons is lifted to a high level, and it can now easily lose that electron or accept another. It passes single electrons to and from the reactants, gently making radicals at room temperature. This 2008 paper combined it with a small organic catalyst to do an asymmetric reaction that had been very hard.",
                ),
                why = L10n(
                    "自由基能做很多离子做不到的事，但以前产生它们要用有毒的试剂或高温。现在一盏 LED 灯就够了。制药公司用它在快做好的复杂分子上直接换一个基团，省去从头合成。",
                    "Radicals can do much that ions cannot, but making them used to need toxic reagents or heat. Now an LED lamp is enough. Drug companies use it to swap a single group on a nearly finished complex molecule, saving a synthesis from scratch.",
                ),
                open = L10n(
                    "光照不进大反应釜的深处，放大生产要改用细管子里流动的做法。常用的催化剂含钌、铱，又贵又稀少，人们在找能代替它们的有机染料和铜、铁的配合物。",
                    "Light does not reach deep into a large vessel, so scaling up means running the reaction as a flow through thin tubes. The usual catalysts contain ruthenium and iridium, costly and scarce; organic dyes and complexes of copper and iron are being sought to replace them.",
                ),
                elements = listOf(44, 77, 6, 7),
                papers = listOf(Paper("Nicewicz, MacMillan", "Merging Photoredox Catalysis with Organocatalysis: The Direct Asymmetric Alkylation of Aldehydes", "Science 322, 77–80", 2008, "10.1126/science.1161976")),
            ),
            FrontierTopic(
                id = "solid_state_battery",
                title = L10n("固态电池：把会着火的电解液换成固体", "Solid-state batteries: a solid in place of the flammable liquid"),
                tagline = L10n("锂离子在一种晶体里跑得和在液体里一样快。", "Lithium ions move through a crystal as fast as through a liquid."),
                prize = null,
                what = L10n(
                    "锂离子电池里，锂离子靠有机电解液在两极之间来回移动，这种液体容易燃烧。2011 年东京工业大学的研究组报道了 Li₁₀GeP₂S₁₂：一种硫化物晶体，晶格里有一条条供锂离子通过的通道，室温下的离子电导率约 12 mS/cm，赶上了液体电解液。",
                    "In a lithium-ion battery the ions travel between the electrodes through an organic liquid that burns easily. In 2011 a group at Tokyo Institute of Technology reported Li₁₀GeP₂S₁₂, a sulfide crystal with channels in its lattice for lithium ions; its ionic conductivity at room temperature, about 12 mS/cm, matches the liquid electrolytes.",
                ),
                why = L10n(
                    "固体电解质不会漏、不易燃，电池更安全。它还有望让负极直接用金属锂，同样大小的电池能存更多的电。这是电动汽车下一代电池的主要方向之一。",
                    "A solid electrolyte does not leak and does not catch fire easily, so the battery is safer. It may also allow lithium metal itself as the negative electrode, storing more energy in the same space. It is one of the main routes to the next generation of batteries for electric cars.",
                ),
                open = L10n(
                    "固体和固体之间接触不紧密，界面电阻大；充放电时电极体积变化，界面会开裂。锂枝晶仍然可能穿过固体造成短路。硫化物遇到水汽会放出有毒的硫化氢，锗又很贵，大规模生产的成本还没降下来。",
                    "Solid meets solid poorly, so the resistance at the interface is high, and the electrodes change volume on cycling and crack it. Lithium dendrites can still grow through the solid and short the cell. Sulfides give off toxic hydrogen sulfide in moist air, germanium is costly, and the cost of mass production has yet to come down.",
                ),
                elements = listOf(3, 32, 15, 16),
                papers = listOf(Paper("Kamaya, Homma, Yamakawa, Hirayama et al.", "A lithium superionic conductor", "Nature Mater. 10, 682–686", 2011, "10.1038/nmat3066")),
            ),
            FrontierTopic(
                id = "cross_coupling",
                title = L10n("钯催化偶联：把两块碳骨架接在一起", "Palladium cross-coupling: joining two carbon frameworks"),
                tagline = L10n("一个带卤素的碳和一个带硼的碳，经钯的手连成 C—C 键。", "A carbon bearing a halogen and a carbon bearing boron are joined into a C–C bond by palladium."),
                prize = nobel(2010, "Chemistry", "化学", "Richard Heck, Ei-ichi Negishi, Akira Suzuki", "理查德·赫克、根岸英一、铃木章"),
                what = L10n(
                    "铃木偶联分三步，钯原子转一圈回到原样：钯先插进 C—X 键（X 是溴或碘）；硼上连着的那个碳基团在碱的帮助下换到钯上；钯上的两个碳基团连在一起离开。只要很少一点钯，就能把两个现成的分子片段准确地接起来。",
                    "The Suzuki coupling runs in three steps, after which the palladium atom is as it began: palladium inserts into the C–X bond (X is bromine or iodine); the carbon group on boron moves onto palladium with the help of a base; the two carbon groups on palladium join and leave together. A trace of palladium is enough to connect two ready-made fragments exactly where intended.",
                ),
                why = L10n(
                    "碳碳键是有机分子的骨架，而造碳碳键一直是合成里最难的事。这类反应条件温和，硼试剂稳定、毒性低、不怕水，很快成了药物、农药和显示屏发光材料生产中最常用的反应之一。",
                    "Carbon–carbon bonds are the skeleton of organic molecules, and making them has always been the hard part of synthesis. These reactions run under mild conditions, and boron reagents are stable, of low toxicity and tolerant of water; they quickly became some of the most used reactions in making medicines, crop-protection chemicals and the light-emitting materials of displays.",
                ),
                open = L10n(
                    "钯又贵又稀少，药品里残留的钯必须除到极低。人们在试用便宜的镍、铁、铜代替它，也在设法让更便宜但更难断开的 C—Cl 键和 C—O 键参加反应。",
                    "Palladium is costly and scarce, and what remains in a medicine must be removed to very low levels. Cheap nickel, iron and copper are being tried in its place, and ways are sought to bring in the cheaper but harder-to-break C–Cl and C–O bonds.",
                ),
                elements = listOf(46, 5, 6),
                papers = listOf(Paper("Miyaura, Suzuki", "Palladium-Catalyzed Cross-Coupling Reactions of Organoboron Compounds", "Chem. Rev. 95, 2457–2483", 1995, "10.1021/cr00039a007")),
            ),
            FrontierTopic(
                id = "water_splitting",
                title = L10n("光解水：用阳光把水变成氢气", "Photocatalytic water splitting: hydrogen from water and sunlight"),
                tagline = L10n("半导体吸收一个光子，放出的电子和空穴把水拆成氢气和氧气。", "A semiconductor absorbs a photon; the electron and hole it frees split water into hydrogen and oxygen."),
                prize = null,
                what = L10n(
                    "1972 年藤岛昭和本多健一把一块二氧化钛晶体和一根铂丝浸在水里连成回路，用紫外光照二氧化钛：二氧化钛一边冒出氧气，铂一边冒出氢气。光子把二氧化钛里的电子打到高能级，留下的空穴夺走水的电子生成 O₂，电子流到铂上把 H⁺ 还原成 H₂。",
                    "In 1972 Fujishima and Honda dipped a crystal of titanium dioxide and a platinum wire in water, joined them in a circuit and shone ultraviolet light on the titanium dioxide: oxygen bubbled from it and hydrogen from the platinum. A photon lifts an electron in titanium dioxide to a high level; the hole left behind takes electrons from water, giving O₂, and the electron flows to the platinum and reduces H⁺ to H₂.",
                ),
                why = L10n(
                    "氢气燃烧只生成水，但现在的氢气大多由天然气制得，同时放出二氧化碳。如果能直接用阳光和水制氢，就有了一种不排碳、又能储存的燃料。",
                    "Hydrogen burns to water alone, but most hydrogen today is made from natural gas, with carbon dioxide released as well. Making it directly from sunlight and water would give a fuel that emits no carbon and can be stored.",
                ),
                open = L10n(
                    "二氧化钛只吸收紫外光，而紫外光只占阳光能量的百分之几；能吸收可见光的材料又往往不耐用。目前大面积示范装置把太阳能变成氢能的效率还不到 1%，催化剂的寿命、氢气和氧气的安全分离也都没有解决。",
                    "Titanium dioxide absorbs only ultraviolet light, a few per cent of the energy of sunlight, and materials that absorb visible light tend not to last. Large demonstration panels so far turn under 1% of the solar energy into hydrogen, and the lifetime of the catalysts and the safe separation of hydrogen from oxygen are unsolved too.",
                ),
                elements = listOf(22, 8, 1, 78),
                papers = listOf(Paper("Fujishima, Honda", "Electrochemical Photolysis of Water at a Semiconductor Electrode", "Nature 238, 37–38", 1972, "10.1038/238037a0")),
            ),
            FrontierTopic(
                id = "afm_bonds",
                title = L10n("看见化学键：用针尖摸出一个分子的形状", "Seeing bonds: feeling out the shape of one molecule with a tip"),
                tagline = L10n("针尖上粘一个 CO 分子，就能分辨出分子里的每一个环。", "With a single CO molecule on the tip, every ring in a molecule can be told apart."),
                prize = null,
                what = L10n(
                    "原子力显微镜用一根极细的针尖在样品上方扫描，测量针尖受到的力。2009 年 IBM 苏黎世实验室的研究者在针尖顶端粘上一个一氧化碳分子，在超高真空和 5 K（约 −268 ℃）下贴近一个并五苯分子：图像里清楚地出现了五个并排的六元环，连 C—H 键的位置都看得出。",
                    "An atomic force microscope scans a very fine tip above a sample and measures the force on it. In 2009 researchers at IBM Zurich put one carbon monoxide molecule on the end of the tip and, in ultra-high vacuum at 5 K (about −268 °C), brought it close to a pentacene molecule: the image showed its five fused six-membered rings plainly, and even where the C–H bonds are.",
                ),
                why = L10n(
                    "以前分子的结构是从谱图和衍射数据里推出来的，这是第一次直接看到单个分子的骨架。后来人们用它分辨单键和双键，给反应的中间体拍照，辨认原油和陨石里结构未知的分子。",
                    "Molecular structures used to be deduced from spectra and diffraction data; this was the first direct view of the skeleton of a single molecule. It has since been used to tell single bonds from double ones, to photograph reaction intermediates, and to identify molecules of unknown structure in crude oil and meteorites.",
                ),
                open = L10n(
                    "它只能看吸附在平整表面上、差不多是平面的分子，要极低的温度和超高真空，一次只能看一个分子。立体的、柔软的分子，以及室温下、溶液里的分子，还看不了。",
                    "It works only for nearly flat molecules lying on a smooth surface, needs very low temperature and ultra-high vacuum, and looks at one molecule at a time. Three-dimensional and floppy molecules, and molecules at room temperature or in solution, are still out of reach.",
                ),
                elements = listOf(6, 1, 8),
                papers = listOf(Paper("Gross, Mohn, Moll, Liljeroth, Meyer", "The Chemical Structure of a Molecule Resolved by Atomic Force Microscopy", "Science 325, 1110–1114", 2009, "10.1126/science.1176210")),
            ),
            FrontierTopic(
                id = "cyclocarbon",
                title = L10n("环碳 C₁₈：只由碳原子连成的一个环", "Cyclo[18]carbon: a ring made of carbon atoms alone"),
                tagline = L10n("18 个碳原子首尾相连，是金刚石、石墨、富勒烯之外的又一种碳。", "Eighteen carbon atoms joined end to end: another form of carbon beside diamond, graphite and the fullerenes."),
                prize = null,
                what = L10n(
                    "每个碳原子只和左右两个碳相连的环状分子，化学家设想了几十年，但它太活泼，一直分离不出来。2019 年牛津大学和 IBM 的研究者把一个含 C₁₈ 环、外面挂着 6 个 CO 的分子放在低温的氯化钠薄层上，用显微镜针尖的电压脉冲把 CO 一对一对打掉，剩下光秃秃的 C₁₈ 环。图像显示环上是单键和三键交替排列。",
                    "A ring molecule in which each carbon is bonded only to its two neighbours had been imagined for decades, but it is too reactive to isolate. In 2019 researchers at Oxford and IBM placed a molecule containing a C₁₈ ring with six CO groups attached on a thin film of sodium chloride at low temperature and knocked the CO groups off two at a time with voltage pulses from a microscope tip, leaving the bare C₁₈ ring. The images show single and triple bonds alternating round the ring.",
                ),
                why = L10n(
                    "这是一种全新的碳单质：金刚石里每个碳连四个原子，石墨和富勒烯里连三个，这里只连两个。它证明了可以用针尖一个原子一个原子地“做”分子，后来又用同样的办法做出了 C₁₀、C₁₄、C₁₆ 等更小的碳环。",
                    "It is a new form of the element: each carbon is bonded to four atoms in diamond, to three in graphite and the fullerenes, and here to two. It showed that a molecule can be made atom by atom with a tip, and the same approach has since given the smaller rings C₁₀, C₁₄ and C₁₆.",
                ),
                open = L10n(
                    "它只能在极低温的惰性表面上一个一个地存在，两个环一碰就会连在一起。能不能成批制备、它能不能像预言的那样做成分子尺度的电子元件，都还不知道。",
                    "It exists only one molecule at a time on an inert surface at very low temperature; two rings that touch fuse together. Whether it can be made in quantity, and whether it can serve as a molecular-scale electronic component as predicted, is not yet known.",
                ),
                elements = listOf(6, 8, 11, 17),
                papers = listOf(Paper("Kaiser, Scriven, Schulz, Gawel, Gross, Anderson", "An sp-hybridized molecular carbon allotrope, cyclo[18]carbon", "Science 365, 1299–1301", 2019, "10.1126/science.aay1914")),
            ),
            FrontierTopic(
                id = "sodium_ion",
                title = L10n("钠离子电池：用食盐里的钠代替锂", "Sodium-ion batteries: the sodium of table salt in place of lithium"),
                tagline = L10n("原理和锂离子电池一样，来回跑的换成了 Na⁺。", "The same principle as a lithium-ion battery, with Na⁺ doing the travelling."),
                prize = null,
                what = L10n(
                    "充电时 Na⁺ 从正极出来，穿过电解液嵌进负极，放电时再回去。正极可以用含铁、锰的层状氧化物或普鲁士蓝一类的化合物。Na⁺ 嵌不进石墨的层间，负极改用结构杂乱的硬碳。",
                    "On charging, Na⁺ leaves the positive electrode, crosses the electrolyte and enters the negative one; on discharge it goes back. The positive electrode can be a layered oxide containing iron and manganese, or a compound of the Prussian blue family. Na⁺ does not fit between the layers of graphite, so the negative electrode is hard carbon, whose structure is disordered.",
                ),
                why = L10n(
                    "钠在地壳里的含量是锂的上千倍，海水里更是取之不尽，不必担心资源集中在少数几个地方。正极可以不用钴和镍，负极的集流体可以用铝箔代替铜箔，成本更低。它在低温下的表现也比锂离子电池好，已经开始用在储能电站和小型电动车上。",
                    "Sodium is over a thousand times more abundant in the Earth's crust than lithium, and limitless in sea water, so supply does not hang on a few places. The positive electrode needs no cobalt or nickel, and the negative current collector can be aluminium foil instead of copper, which lowers the cost. It also works better in the cold than lithium-ion cells, and has begun to be used in grid storage and small electric vehicles.",
                ),
                open = L10n(
                    "Na⁺ 比 Li⁺ 重，也大，同样重量的电池存的电比锂离子电池少。硬碳负极第一次充电时要白白消耗一部分钠，寿命和成本也还要改进。",
                    "Na⁺ is heavier and larger than Li⁺, so a battery of the same weight stores less energy than a lithium-ion one. The hard-carbon negative electrode uses up some sodium for good on the first charge, and lifetime and cost still need work.",
                ),
                elements = listOf(11, 6, 26, 25),
                papers = listOf(Paper("Yabuuchi, Kubota, Dahbi, Komaba", "Research Development on Sodium-Ion Batteries", "Chem. Rev. 114, 11636–11682", 2014, "10.1021/cr500192f")),
            ),
        )

    fun topic(id: String): FrontierTopic? = ALL.firstOrNull { it.id == id }

    /** Topics that turn on this element, for its card. */
    fun forElement(atomicNumber: Int): List<FrontierTopic> = ALL.filter { atomicNumber in it.elements }
}
