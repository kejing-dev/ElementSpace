package com.example.elementspace.p7c3a91e4.data.repository

import com.example.elementspace.p7c3a91e4.domain.model.ElementForm
import com.example.elementspace.p7c3a91e4.domain.model.FrontierTopic
import com.example.elementspace.p7c3a91e4.domain.model.L10n
import com.example.elementspace.p7c3a91e4.domain.model.Paper

/**
 * 前沿 (v1.21.0; 117 topics since v1.102.0): topics from current chemistry and materials research. Facts are limited to what
 * the cited papers and the Nobel Committee's announcements say; every DOI was resolved against Crossref
 * (title, authors, journal, volume, pages, year) on 2026-12-04 (the eight topics of v1.45.0 on 2026-12-06, the seven of v1.55.0 and the six of v1.65.0 on 2026-12-07, the seven of v1.84.0 on 2026-12-09, the three of v1.91.0, the seven of v1.92.0, the nine of v1.95.0, the five of v1.98.0, the eight of v1.100.0, the twenty-eight of v1.101.0 and the one of v1.102.0 on 2026-12-11). The sixty of v1.91.0, v1.92.0, v1.95.0, v1.98.0, v1.100.0 and v1.101.0 say only what the abstract of their paper says, as read in PubMed or Crossref. The one of v1.102.0 (elements 109 to 111) says only what two abstracts on the publisher's pages and the title of its third paper say. Numbers that keep moving (record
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
                models = listOf("cdse"),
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
                models = listOf("methyltriazole"),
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
                models = listOf("l_proline"),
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
                models = listOf("licoo2", "lifepo4"),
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
                models = listOf("perovskite", "catio3"),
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
                forms = listOf(ElementForm(6, "graphite", L10n("石墨", "Graphite"))),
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
                    "它让人们意识到碳还能卷成封闭的笼子和管子；此后人们又发现了碳纳米管，后来还分离出了石墨烯。",
                    "It showed that carbon can also curl into closed cages and tubes; carbon nanotubes were found soon afterwards, and graphene was isolated later.",
                ),
                open = L10n(
                    "天文学家已经在行星状星云和星际空间里探测到了 C₆₀；它的衍生物被用在有机太阳能电池里。",
                    "Astronomers have detected C₆₀ in planetary nebulae and in interstellar space, and its derivatives are used in organic solar cells.",
                ),
                elements = listOf(6),
                papers = listOf(Paper("Kroto, Heath, O'Brien, Curl, Smalley", "C60: Buckminsterfullerene", "Nature 318, 162–163", 1985, "10.1038/318162a0")),
                forms = listOf(ElementForm(6, "c60", L10n("富勒烯", "Fullerene"))),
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
                models = listOf("co"),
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
                models = listOf("h2s", "h3s"),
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
                models = listOf("terephthalic", "glycol"),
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
                models = listOf("co2", "co", "methane", "ethylene"),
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
                models = listOf("n2", "h2", "nh3"),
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
                    "1972 年藤岛昭和本多健一把一块二氧化钛晶体和一个铂电极浸在水里连成回路，用紫外光照二氧化钛：二氧化钛一边冒出氧气，铂一边冒出氢气。光子把二氧化钛里的电子打到高能级，留下的空穴夺走水的电子生成 O₂，电子流到铂上把 H⁺ 还原成 H₂。",
                    "In 1972 Fujishima and Honda dipped a crystal of titanium dioxide and a platinum electrode in water, joined them in a circuit and shone ultraviolet light on the titanium dioxide: oxygen bubbled from it and hydrogen from the platinum. A photon lifts an electron in titanium dioxide to a high level; the hole left behind takes electrons from water, giving O₂, and the electron flows to the platinum and reduces H⁺ to H₂.",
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
                models = listOf("tio2", "water"),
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
                models = listOf("pentacene", "co"),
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
                    "On charging, Na⁺ leaves the positive electrode, crosses the electrolyte and enters the negative one; on discharge it goes back. The positive electrode can be a layered oxide containing iron and manganese, or a compound of the Prussian blue family. Na⁺ hardly goes in between the layers of graphite, so the negative electrode is hard carbon, whose structure is disordered.",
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
                models = listOf("nacl"),
            ),
            FrontierTopic(
                id = "conducting_polymers",
                title = L10n("导电塑料：让塑料像金属一样导电", "Conducting polymers: plastics that carry current like metals"),
                tagline = L10n("单双键交替的长链，再「掺」一点碘，电子就能沿着链跑。", "A long chain of alternating single and double bonds, a little iodine, and electrons can run along it."),
                prize = nobel(2000, "Chemistry", "化学", "Alan Heeger, Alan MacDiarmid, Hideki Shirakawa", "艾伦·黑格、艾伦·麦克迪尔米德、白川英树"),
                what = L10n(
                    "聚乙炔是乙炔一个接一个连成的长链，碳原子之间单键、双键交替排列。它本身几乎不导电。1977 年，三位科学家把聚乙炔薄膜放进碘蒸气里：碘从链上拿走一些电子，留下的空位可以沿着链移动，薄膜的导电能力一下子提高了大约一千万倍（诺贝尔奖公告的说法）。这种做法借用了半导体的说法，叫「掺杂」。",
                    "Polyacetylene is a long chain of acetylene units joined end to end, with single and double bonds alternating between the carbon atoms. By itself it hardly conducts. In 1977 three scientists exposed a polyacetylene film to iodine vapour: iodine takes some electrons from the chain, the gaps left behind can move along it, and the film's conductivity rose about ten million times (the figure given in the Nobel announcement). Borrowing a word from semiconductors, this is called doping.",
                ),
                why = L10n(
                    "塑料轻、软、便宜，能像墨水一样涂开或印出来。导电的塑料让这些好处进了电子产品：手机和电视的 OLED 屏幕、防静电涂层、可以弯折的电路和有机太阳能电池，都从这里起步。",
                    "Plastics are light, flexible and cheap, and can be spread or printed like ink. Conducting ones brought those advantages into electronics: the OLED screens of phones and televisions, antistatic coatings, circuits that bend and organic solar cells all started here.",
                ),
                open = L10n(
                    "聚乙炔在空气里很快变质，实际使用的是更稳定的聚噻吩、聚苯胺一类材料。有机半导体里电荷跑得还是比硅慢，寿命也短；人们正在把它们做成贴在皮肤上、甚至能和神经细胞交流的柔性器件。",
                    "Polyacetylene spoils quickly in air; what is used in practice are more stable materials such as polythiophenes and polyaniline. Charges still move more slowly in organic semiconductors than in silicon, and the materials age sooner; they are now being made into soft devices worn on the skin, or even talking to nerve cells.",
                ),
                elements = listOf(6, 1, 53),
                papers = listOf(Paper("Shirakawa, Louis, MacDiarmid, Chiang, Heeger", "Synthesis of electrically conducting organic polymers: halogen derivatives of polyacetylene, (CH)x", "J. Chem. Soc., Chem. Commun. 1977, 578", 1977, "10.1039/C39770000578")),
                models = listOf("acetylene", "thiophene"),
            ),
            FrontierTopic(
                id = "femtochemistry",
                title = L10n("飞秒化学：给正在断开的化学键拍「慢动作」", "Femtochemistry: slow-motion film of a bond as it breaks"),
                tagline = L10n("1 飞秒是 10⁻¹⁵ 秒；化学键断开只要几十到几百飞秒。", "A femtosecond is 10⁻¹⁵ s; a bond breaks in tens to hundreds of them."),
                prize = nobel(1999, "Chemistry", "化学", "Ahmed Zewail", "艾哈迈德·泽维尔"),
                what = L10n(
                    "分子里的原子振动一次只要 10–100 飞秒，反应中旧键断开、新键生成也就在这么短的时间里。泽维尔用两束极短的激光脉冲来「拍摄」：第一束让反应开始，第二束隔一小段时间去探测分子走到了哪一步；一点点改变间隔，就得到一帧帧画面。1987 年他们看到碘化氰 ICN 的 I–C 键从拉长到断开，全程大约 200 飞秒。",
                    "The atoms of a molecule take only 10–100 femtoseconds for one vibration, and old bonds break and new ones form in a reaction in about that time. Zewail filmed it with two very short laser pulses: the first starts the reaction, the second arrives a little later and probes how far the molecule has got; changing the delay step by step gives the frames. In 1987 they watched the I–C bond of cyanogen iodide, ICN, stretch and break, about 200 femtoseconds in all.",
                ),
                why = L10n(
                    "课本里说反应要经过一个「过渡态」，以前它只是推理出来的；飞秒化学第一次直接看到了它。在碘化钠 NaI 的实验里，还能看到分子在「共价」和「离子」两种状态之间来回摆动好几次才散开。知道了每一步用多长时间，才谈得上用光去控制反应往哪边走。",
                    "Textbooks say a reaction passes through a transition state, which used to be something inferred; femtochemistry saw it directly for the first time. In the experiment on sodium iodide, NaI, the molecule can be seen swinging several times between a covalent and an ionic state before it comes apart. Only when the time of each step is known can one think of steering a reaction with light.",
                ),
                open = L10n(
                    "原子动起来用飞秒，电子动起来还要快一千倍，要用阿秒（10⁻¹⁸ 秒）的光脉冲去看——2023 年诺贝尔物理学奖给了产生阿秒脉冲的方法。把这些手段用到溶液和蛋白质这样复杂的体系里，仍然很难。",
                    "Atoms move in femtoseconds; electrons move a thousand times faster and need pulses of attoseconds (10⁻¹⁸ s) — the 2023 Nobel Prize in Physics went to the methods that make them. Applying these tools to systems as crowded as solutions and proteins is still hard.",
                ),
                elements = listOf(53, 11, 6, 7),
                papers = listOf(Paper("Zewail", "Femtochemistry: Atomic-Scale Dynamics of the Chemical Bond", "J. Phys. Chem. A 104, 5660–5694", 2000, "10.1021/jp001460h")),
                models = listOf("nai"),
            ),
            FrontierTopic(
                id = "blue_led",
                title = L10n("蓝光 LED：补上白光缺的那一种颜色", "Blue LEDs: the colour that white light was missing"),
                tagline = L10n("氮化镓晶体通电发蓝光，再加一层荧光粉就是白光。", "Gallium nitride glows blue under a current; add a phosphor and the light is white."),
                prize = nobel(2014, "Physics", "物理学", "Isamu Akasaki, Hiroshi Amano, Shuji Nakamura", "赤崎勇、天野浩、中村修二"),
                what = L10n(
                    "发光二极管（LED）是两层半导体叠在一起：一层电子多，一层空位多，通电后两者在交界处相遇，把能量变成光，颜色由材料决定。红光和绿光的 LED 早就有了，蓝光的却难了三十年：合适的材料是氮化镓 GaN，可是长不出质量好的晶体，也做不出「空位多」的那一层。1990 年前后，三位科学家先后解决了这两个问题（空位多的一层靠掺镁），做出了明亮的蓝光 LED。",
                    "A light-emitting diode is two layers of semiconductor, one with extra electrons and one with extra holes; under a current they meet at the junction and turn their energy into light, whose colour depends on the material. Red and green LEDs had long existed, but blue ones resisted for three decades: the right material is gallium nitride, GaN, yet good crystals could not be grown and the layer rich in holes could not be made. Around 1990 the three laureates solved both problems (the hole-rich layer by adding magnesium) and made bright blue LEDs.",
                ),
                why = L10n(
                    "有了蓝光，红、绿、蓝才能合成白光；更常用的做法是让蓝光 LED 照在黄色荧光粉上。按 2014 年诺贝尔奖公告的数字，照明用掉全世界大约四分之一的电，白炽灯每瓦发光约 16 流明，荧光灯接近 70，LED 的纪录已超过 300。手机和电视屏幕的背光、蓝光光盘用的激光也都来自氮化镓。",
                    "With blue, red and green can be added up to white; more often a blue LED simply shines on a yellow phosphor. By the figures of the 2014 Nobel announcement, lighting takes about a quarter of the world's electricity; a filament bulb gives about 16 lumens per watt, a fluorescent lamp nearly 70, and the LED record was already above 300. The backlights of phone and television screens and the laser of Blu-ray discs also come from gallium nitride.",
                ),
                open = L10n(
                    "电流一大，LED 的效率就往下掉；绿光波段的效率比蓝光和红光都低。能杀菌的深紫外 LED（氮化铝镓）效率还很低。把 LED 缩到几微米、一个像素一颗的 micro-LED 屏幕，是眼镜式显示器想要的。",
                    "At high current an LED's efficiency droops, and in the green it is lower than in the blue or the red. Deep-ultraviolet LEDs (aluminium gallium nitride), which can disinfect, are still inefficient. Micro-LED screens, with one LED a few micrometres across for every pixel, are what head-worn displays are waiting for.",
                ),
                elements = listOf(31, 7, 49, 13, 12),
                papers = listOf(Paper("Nakamura, Mukai, Senoh", "Candela-class high-brightness InGaN/AlGaN double-heterostructure blue-light-emitting diodes", "Appl. Phys. Lett. 64, 1687–1689", 1994, "10.1063/1.111832")),
                models = listOf("gan"),
            ),
            FrontierTopic(
                id = "cuprates",
                title = L10n("铜氧化物高温超导：一块陶瓷，液氮里电阻为零", "Cuprate superconductors: a ceramic with no resistance in liquid nitrogen"),
                tagline = L10n("1986 年的意外发现，机理到今天还没有定论。", "A surprise of 1986 whose mechanism is still not settled."),
                prize = nobel(1987, "Physics", "物理学", "J. Georg Bednorz, K. Alexander Müller", "约翰内斯·贝德诺尔茨、亚历山大·米勒"),
                what = L10n(
                    "超导体冷到某个温度以下，电阻完全消失。1986 年以前，这个温度最高只有 23 K 左右，而且都是金属和合金。贝德诺尔茨和米勒却在一种含镧、钡、铜的氧化物陶瓷里看到了 30 K 上下开始的超导迹象。第二年，吴茂昆、朱经武等人把镧换成钇，得到的钇钡铜氧 YBa₂Cu₃O₇ 在 93 K 超导——高过了液氮的沸点 77 K。",
                    "Below a certain temperature a superconductor loses its electrical resistance completely. Before 1986 the highest such temperature was about 23 K, and only in metals and alloys. Bednorz and Müller saw signs of superconductivity beginning around 30 K in an oxide ceramic containing lanthanum, barium and copper. The next year Wu, Chu and co-workers put yttrium in place of lanthanum: yttrium barium copper oxide, YBa₂Cu₃O₇, superconducts at 93 K — above the boiling point of liquid nitrogen, 77 K.",
                ),
                why = L10n(
                    "液氮比液氦便宜得多，也好保存，超导从此不必依赖液氦。这类材料的晶体里都有一层层铜和氧组成的平面，超导就发生在这些平面上。它们已经被做成带材，用在输电电缆、强磁体和核聚变装置的线圈上。",
                    "Liquid nitrogen is far cheaper than liquid helium and easier to keep, so superconductivity no longer depended on helium. The crystals of these materials all contain planes of copper and oxygen, and the superconductivity happens in those planes. They are now made into tapes for power cables, strong magnets and the coils of fusion machines.",
                ),
                open = L10n(
                    "电子在铜氧平面里为什么会结成对，至今没有公认的理论。常压下的最高纪录是汞钡钙铜氧的 130 多 K（1993 年），三十多年没有被铜氧化物打破。陶瓷又脆又难加工，做成长导线成本很高。",
                    "Why electrons pair up in the copper–oxygen planes still has no agreed theory. The record at ordinary pressure, a little above 130 K in a mercury barium calcium copper oxide (1993), has not been beaten by a cuprate in over thirty years. Ceramics are brittle and hard to work, and long wires are costly to make.",
                ),
                elements = listOf(29, 8, 57, 56, 39),
                papers =
                    listOf(
                        Paper("Bednorz, Müller", "Possible high Tc superconductivity in the Ba−La−Cu−O system", "Z. Phys. B 64, 189–193", 1986, "10.1007/BF01303701"),
                        Paper("Wu, Ashburn, Torng, Hor et al.", "Superconductivity at 93 K in a new mixed-phase Y-Ba-Cu-O compound system at ambient pressure", "Phys. Rev. Lett. 58, 908–910", 1987, "10.1103/PhysRevLett.58.908"),
                    ),
                models = listOf("yba2cu3o7", "la2cuo4"),
            ),
            FrontierTopic(
                id = "pfas",
                title = L10n("「永久化学品」PFAS：怎样拆掉最牢的碳氟键", "PFAS, the “forever chemicals”: undoing the toughest carbon–fluorine bonds"),
                tagline = L10n("不粘、防水、耐高温的好处，换来了几乎不降解的麻烦。", "Non-stick, waterproof and heat-proof, at the price of almost never breaking down."),
                prize = null,
                what = L10n(
                    "PFAS 是一大类分子，碳链上的氢几乎全换成了氟。C–F 键是碳能形成的最强的单键之一，所以它们不怕热、不沾水也不沾油，被用在不粘锅涂层、防水衣料和灭火泡沫里。同样的原因，它们在自然界里几乎不分解，会随水流走，在生物体内越积越多。",
                    "PFAS are a large family of molecules in which nearly every hydrogen on the carbon chain has been replaced by fluorine. The C–F bond is one of the strongest single bonds carbon can form, so they shrug off heat, water and oil, and are used in non-stick coatings, waterproof fabrics and firefighting foams. For the same reason they hardly break down in nature, travel with water and build up in living things.",
                ),
                why = L10n(
                    "世界各地的雨水、饮用水和人的血液里都能测到 PFAS。其中的全氟辛酸 PFOA 在 2023 年被国际癌症研究机构列为对人类致癌。过去销毁它们要靠上千度的焚烧。2022 年的一项研究发现，一端带羧基的那一类 PFAS，在二甲基亚砜和水的混合液里加氢氧化钠、加热到 80–120 ℃，羧基先脱掉，剩下的碳链随后一段段断开，大部分氟变成无害的氟离子。",
                    "PFAS can be measured in rain, drinking water and human blood all over the world. One of them, perfluorooctanoic acid (PFOA), was classed as carcinogenic to humans by the International Agency for Research on Cancer in 2023. Destroying them used to mean burning at around a thousand degrees. A study in 2022 found that those PFAS ending in a carboxylic acid group, heated to 80–120 °C with sodium hydroxide in a mixture of dimethyl sulfoxide and water, first lose that group; the rest of the chain then comes apart piece by piece and most of the fluorine ends up as harmless fluoride ions.",
                ),
                open = L10n(
                    "这个办法对另一大类——一端是磺酸基的 PFAS（如 PFOS）——不起作用。先得把水里极稀的 PFAS 浓缩出来才谈得上处理；更根本的是找到不含氟、性能又够用的替代品。",
                    "The method does not work on the other large class, PFAS that end in a sulfonic acid group (such as PFOS). PFAS must first be concentrated out of water, where they are extremely dilute, before anything can be done to them; more fundamentally, fluorine-free substitutes that perform well enough are needed.",
                ),
                elements = listOf(9, 6),
                papers = listOf(Paper("Trang, Li, Xue, Ateia et al.", "Low-temperature mineralization of perfluorocarboxylic acids", "Science 377, 839–845", 2022, "10.1126/science.abm8868")),
                models = listOf("pfoa"),
            ),
            FrontierTopic(
                id = "robot_chemist",
                title = L10n("机器人化学家：实验室自己做实验、自己挑下一个", "Robot chemists: a laboratory that runs its own experiments and picks the next one"),
                tagline = L10n("8 天做了 688 个实验，找到活性高 6 倍的催化剂配方。", "688 experiments in 8 days, and a catalyst recipe six times more active."),
                prize = null,
                what = L10n(
                    "2020 年，利物浦大学的一台带机械臂的移动机器人在普通实验室里来回走动，自己称固体、加液体、把样品送去光照和检测。做什么实验由一个算法决定：它根据已有的结果，估计哪些配方最值得试，再安排下一批。机器人连续工作 8 天，在 10 个可调变量里做了 688 个实验，目标是找到在光照下从水里放出氢气更快的催化剂配方。",
                    "In 2020 a mobile robot with an arm, at the University of Liverpool, moved about an ordinary laboratory weighing solids, adding liquids and carrying samples to the lamp and the instruments by itself. Which experiments to do was decided by an algorithm that uses the results so far to judge which recipes are most worth trying and plans the next batch. The robot worked for 8 days without a break and did 688 experiments across 10 variables, looking for catalyst recipes that release hydrogen from water faster under light.",
                ),
                why = L10n(
                    "它找到的配方比起始配方活性高 6 倍。变量一多，可能的组合就多到人试不过来；机器不累、不偏心，记录又完整，适合做这种大范围的搜索。同样的思路正被用在电池材料、药物分子和合金的筛选上。",
                    "The recipe it found was six times more active than the one it started from. With many variables the possible combinations are more than people can try; a machine does not tire, has no favourites and records everything, which suits a wide search. The same idea is now being used to screen battery materials, drug molecules and alloys.",
                ),
                open = L10n(
                    "机器人只是在人划定的范围里搜索，提不出新的想法，也解释不了为什么。怎样让它用上化学知识和已发表的文献、怎样核实它「发现」的东西确实是新的，都还在摸索。",
                    "The robot only searches inside a space that people marked out; it proposes no new ideas and cannot say why something works. How to give it chemical knowledge and the published literature, and how to check that what it “discovers” is really new, are still being worked out.",
                ),
                elements = listOf(1, 8),
                papers = listOf(Paper("Burger, Maffettone, Gusev, Aitchison et al.", "A mobile robotic chemist", "Nature 583, 237–241", 2020, "10.1038/s41586-020-2442-2")),
            ),
            FrontierTopic(
                id = "mxene",
                title = L10n("MXene：用酸「抽掉」一层原子得到的二维材料", "MXenes: two-dimensional sheets made by etching one layer of atoms away"),
                tagline = L10n("几个原子厚的金属碳化物薄片，导电，又亲水。", "Metal carbide sheets a few atoms thick that conduct and take to water."),
                prize = null,
                what = L10n(
                    "有一类层状陶瓷，比如 Ti₃AlC₂，是钛和碳组成的薄层与铝原子层交替叠起来的。2011 年，研究者把它泡进氢氟酸：铝层被溶掉，剩下的 Ti₃C₂ 薄层一片片散开，表面挂上了 –OH、–F 等基团。换不同的金属，把碳换成氮，就得到一大家子，统称 MXene。",
                    "There is a class of layered ceramics, Ti₃AlC₂ for example, in which thin layers of titanium and carbon alternate with layers of aluminium atoms. In 2011 researchers put it in hydrofluoric acid: the aluminium layers dissolve and the Ti₃C₂ layers that remain come apart sheet by sheet, their surfaces now carrying groups such as –OH and –F. Change the metal, or put nitrogen in place of carbon, and a whole family results, known together as MXenes.",
                ),
                why = L10n(
                    "石墨烯导电但不亲水；MXene 既像金属一样导电，又能分散在水里，像墨水一样涂成膜。离子可以很快地进出片层之间，所以它被用来做充放电极快的超级电容器电极，也能做成很薄的电磁屏蔽膜。",
                    "Graphene conducts but does not mix with water; MXenes conduct like metals and also disperse in water, so they can be spread into films like ink. Ions move quickly in and out between the sheets, which makes them electrodes for supercapacitors that charge and discharge very fast, and very thin films that shield against electromagnetic waves.",
                ),
                open = L10n(
                    "薄片在水和空气里会慢慢氧化成二氧化钛。氢氟酸危险，人们在找不用它的制法。理论上预测的 MXene 很多，真正做出来的还只是一部分。",
                    "The sheets slowly oxidise to titanium dioxide in water and air. Hydrofluoric acid is dangerous, and routes that avoid it are being sought. Many MXenes have been predicted in theory; only some have actually been made.",
                ),
                elements = listOf(22, 6, 13, 9),
                papers = listOf(Paper("Naguib, Kurtoglu, Presser, Lu et al.", "Two-Dimensional Nanocrystals Produced by Exfoliation of Ti3AlC2", "Adv. Mater. 23, 4248–4253", 2011, "10.1002/adma.201102306")),
            ),
            FrontierTopic(
                id = "skeletal_editing",
                title = L10n("骨架编辑：往分子的环里插进一个原子", "Skeletal editing: slipping one atom into a molecule's ring"),
                tagline = L10n("不从头合成，直接把五元环改成六元环。", "No starting over: a five-membered ring is turned straight into a six-membered one."),
                prize = null,
                what = L10n(
                    "药物分子大多以碳和氮组成的环为骨架。以往要把骨架里的一个原子换掉或多加一个，只能回到起点重新合成。骨架编辑想做的是在做好的分子上直接改环。2021 年的一个例子：用一种叫氯代双吖丙啶的试剂，加热时它放出氮气，生成一个很活泼的「卡宾」碳，这个碳加到吡咯（含一个氮的五元环）上，环被撑开，变成六元的吡啶环；同样的办法把吲哚变成喹啉。",
                    "Most drug molecules are built on rings of carbon and nitrogen. Until recently, swapping one atom of that skeleton or adding one meant going back to the start and making the molecule again. Skeletal editing aims to alter the ring on the finished molecule. An example from 2021: a reagent called a chlorodiazirine gives off nitrogen gas when heated and leaves a very reactive carbene carbon; this adds to pyrrole (a five-membered ring with one nitrogen), the ring opens out and becomes the six-membered ring of pyridine. The same method turns indole into quinoline.",
                ),
                why = L10n(
                    "找新药时，化学家要做出几百个骨架略有不同的分子来比较。如果能在最后一步改骨架，一个现成的分子就能变出一串近亲，省下大量重复的合成。类似的反应还有从环里删掉一个氮原子、把碳原子换成氮原子。",
                    "In looking for a new drug, chemists make hundreds of molecules whose skeletons differ slightly and compare them. If the skeleton can be changed in the last step, one finished molecule yields a string of close relatives and much repeated synthesis is saved. Related reactions delete a nitrogen atom from a ring, or put a nitrogen atom in place of a carbon.",
                ),
                open = L10n(
                    "现在每种编辑只对少数几类环有效，分子上别的基团也常常受不了反应条件。目标是凑齐一套「工具」，能在任意位置插入、删除或替换单个原子。",
                    "Each kind of edit so far works on only a few types of ring, and other groups on the molecule often do not survive the conditions. The goal is a full set of tools that insert, delete or swap a single atom at any chosen position.",
                ),
                elements = listOf(6, 7, 17),
                papers = listOf(Paper("Dherange, Kelly, Liles, Sigman, Levin", "Carbon Atom Insertion into Pyrroles and Indoles Promoted by Chlorodiazirines", "J. Am. Chem. Soc. 143, 11337–11344", 2021, "10.1021/jacs.1c06287")),
                models = listOf("pyrrole", "pyridine", "indole", "quinoline"),
            ),
            FrontierTopic(
                id = "ozone",
                title = L10n("臭氧层和氟利昂：一个氯原子能毁掉成千上万个臭氧分子", "The ozone layer and CFCs: one chlorine atom destroys thousands of ozone molecules"),
                tagline = L10n("化学家先在纸上算出了危险，十年后南极上空真的出现了「空洞」。", "Chemists worked the danger out on paper; ten years later a hole really did open over Antarctica."),
                prize = nobel(1995, "Chemistry", "化学", "Paul Crutzen, Mario Molina, F. Sherwood Rowland", "保罗·克鲁岑、马里奥·莫利纳、舍伍德·罗兰"),
                what = L10n(
                    "平流层里的臭氧 O₃ 挡住了太阳光里大部分对生物有害的紫外线。氟利昂（氯氟烃）曾被大量用作制冷剂和喷雾剂，它在低空非常稳定，会慢慢飘到平流层。1974 年莫利纳和罗兰指出：那里的强紫外线会把它的 C—Cl 键打断，放出氯原子；氯原子夺走臭氧的一个氧（Cl + O₃ → ClO + O₂），ClO 再遇到氧原子又变回氯原子（ClO + O → Cl + O₂）。氯原子自己没有被消耗，是催化剂，可以一遍遍重复。",
                    "Ozone, O₃, in the stratosphere stops most of the ultraviolet light that harms living things. CFCs (chlorofluorocarbons) were once used in huge amounts as refrigerants and spray-can propellants; they are very stable near the ground and drift slowly up to the stratosphere. In 1974 Molina and Rowland pointed out that the strong ultraviolet light there breaks their C–Cl bonds and frees chlorine atoms; a chlorine atom takes one oxygen from ozone (Cl + O₃ → ClO + O₂), and ClO meeting an oxygen atom gives the chlorine atom back (ClO + O → Cl + O₂). The chlorine atom is not used up: it is a catalyst and goes round again and again.",
                ),
                why = L10n(
                    "1985 年，科学家发现南极上空的臭氧每年春天都大幅减少。1987 年各国签订《蒙特利尔议定书》，逐步停用氟利昂。这是科学预警变成全球行动的一个例子：大气里的氯已经在减少，臭氧层正在慢慢恢复。",
                    "In 1985 scientists found that the ozone over Antarctica thinned drastically every spring. In 1987 the Montreal Protocol was signed and CFCs were phased out. It is a case of a scientific warning turning into worldwide action: chlorine in the atmosphere is already falling and the ozone layer is slowly recovering.",
                ),
                open = L10n(
                    "氟利昂在大气里能存在几十年到上百年，所以恢复很慢，预计要到本世纪中叶前后。替代它的一些含氟气体不破坏臭氧，却是很强的温室气体，也在被逐步限制。",
                    "CFCs last for decades to more than a century in the air, so recovery is slow and is expected around the middle of this century. Some of the fluorinated gases that replaced them spare the ozone but are powerful greenhouse gases, and they are being restricted in turn.",
                ),
                elements = listOf(17, 8, 9, 6),
                papers = listOf(Paper("Molina, Rowland", "Stratospheric sink for chlorofluoromethanes: chlorine atom-catalysed destruction of ozone", "Nature 249, 810–812", 1974, "10.1038/249810a0")),
                models = listOf("ccl2f2", "o2"),
                forms = listOf(ElementForm(8, "o3", L10n("臭氧", "Ozone"))),
            ),
            FrontierTopic(
                id = "gfp",
                title = L10n("绿色荧光蛋白：让细胞里的蛋白质自己发光", "Green fluorescent protein: making the proteins of a cell light up by themselves"),
                tagline = L10n("来自水母的一个蛋白质，成了生物学家的「手电筒」。", "A protein from a jellyfish became the biologist's torch."),
                prize = nobel(2008, "Chemistry", "化学", "Osamu Shimomura, Martin Chalfie, Roger Tsien", "下村脩、马丁·查尔菲、钱永健"),
                what = L10n(
                    "1962 年下村脩从一种水母里分离出一个在紫外光下发绿光的蛋白质。它由 238 个氨基酸组成，折叠成一个桶，桶的中心有三个相邻的氨基酸会自己反应，连成一个能发光的小环，只需要氧气，不需要别的酶。1994 年查尔菲把它的基因放进细菌和线虫，这些生物果然发出了绿光。",
                    "In 1962 Osamu Shimomura isolated from a jellyfish a protein that glows green under ultraviolet light. It is a chain of 238 amino acids folded into a barrel; at the centre three neighbouring amino acids react with one another and close into a small ring that gives off light, needing only oxygen and no other enzyme. In 1994 Martin Chalfie put its gene into bacteria and into a roundworm, and these organisms duly glowed green.",
                ),
                why = L10n(
                    "把绿色荧光蛋白的基因接在想研究的蛋白质的基因后面，这个蛋白质一合成出来就带着一盏「小灯」，在活细胞里走到哪里都看得见。钱永健弄清了它发光的化学原理，又把它改造成蓝、青、黄等颜色，可以同时跟踪几种蛋白质。",
                    "Join the gene of green fluorescent protein to the gene of the protein one wants to study, and that protein is made with a little lamp attached, visible wherever it goes in a living cell. Roger Tsien worked out the chemistry of the glow and reshaped the protein to give blue, cyan and yellow, so several proteins can be followed at once.",
                ),
                open = L10n(
                    "荧光蛋白个头不小，接上去有时会妨碍原来的蛋白质工作；红光和近红外的荧光蛋白还不够亮，而这些光才能穿透较厚的组织。",
                    "A fluorescent protein is not small, and attaching it can sometimes get in the way of the protein it labels. Red and near-infrared ones, whose light passes through thicker tissue, are still not bright enough.",
                ),
                elements = listOf(6, 7, 8, 1),
                papers = listOf(Paper("Chalfie, Tu, Euskirchen, Ward, Prasher", "Green Fluorescent Protein as a Marker for Gene Expression", "Science 263, 802–805", 1994, "10.1126/science.8303295")),
            ),
            FrontierTopic(
                id = "quasicrystals",
                title = L10n("准晶体：有序，却不重复", "Quasicrystals: ordered, yet never repeating"),
                tagline = L10n("一张「不可能」的衍射图，改写了晶体的定义。", "An “impossible” diffraction pattern rewrote the definition of a crystal."),
                prize = nobel(2011, "Chemistry", "化学", "Dan Shechtman", "丹·谢赫特曼"),
                what = L10n(
                    "晶体里的原子按同一个单元一格一格地重复，所以只能有 2、3、4、6 次旋转对称，不可能有 5 次或 10 次。1982 年谢赫特曼把铝锰合金急速冷却，在电子显微镜下却看到了 10 次对称的衍射斑点。后来人们明白，这种物质里的原子排列有严格的规律，但永远不重复，就像用两种菱形瓷砖铺成的彭罗斯拼图。",
                    "In a crystal the atoms repeat one unit over and over, so it can only have 2-, 3-, 4- or 6-fold rotational symmetry, never 5- or 10-fold. In 1982 Dan Shechtman cooled an aluminium–manganese alloy very fast and saw, in the electron microscope, diffraction spots with 10-fold symmetry. It was later understood that the atoms of such a material follow a strict rule but never repeat, like a Penrose tiling made of two shapes of tile.",
                ),
                why = L10n(
                    "这个发现起初没人相信，谢赫特曼还因此被请出了研究组。1992 年国际晶体学联合会修改了晶体的定义：只要衍射图是明锐的斑点就算晶体，不再要求周期性。准晶体又硬又滑、导热差，被用在不粘锅涂层和强化钢里；2009 年人们报道了第一种天然的准晶体，样品来自俄罗斯东部的科里亚克山区，后来证明它是陨石的一部分。",
                    "At first nobody believed it, and Shechtman was asked to leave his research group. In 1992 the International Union of Crystallography changed the definition of a crystal: sharp diffraction spots are enough, and periodicity is no longer required. Quasicrystals are hard, slippery and poor conductors of heat, and are used in non-stick coatings and to strengthen steel; in 2009 the first natural one was reported, in a rock from the Koryak Mountains of eastern Russia that was later shown to be part of a meteorite.",
                ),
                open = L10n(
                    "准晶体里每个原子到底在哪里，至今很难完全定出来；它们为什么能在凝固时长成这种不重复的结构，也还在研究。",
                    "Exactly where every atom sits in a quasicrystal is still hard to determine in full; why they can grow into such a non-repeating structure as they solidify is also still being studied.",
                ),
                elements = listOf(13, 25),
                papers = listOf(Paper("Shechtman, Blech, Gratias, Cahn", "Metallic Phase with Long-Range Orientational Order and No Translational Symmetry", "Phys. Rev. Lett. 53, 1951–1953", 1984, "10.1103/PhysRevLett.53.1951")),
            ),
            FrontierTopic(
                id = "super_resolution",
                title = L10n("超分辨荧光显微：用光看清比光波还小的东西", "Super-resolution microscopy: seeing with light what is smaller than its wavelength"),
                tagline = L10n("让分子一个一个轮流发光，再把它们的位置拼起来。", "Let the molecules light up a few at a time, then put their positions together."),
                prize = nobel(2014, "Chemistry", "化学", "Eric Betzig, Stefan Hell, William Moerner", "埃里克·贝齐格、斯特凡·黑尔、威廉·莫纳"),
                what = L10n(
                    "光学显微镜分不清相距小于约 0.2 微米（光波长的一半）的两个点，这是 1873 年阿贝指出的极限。绕过它靠的是荧光分子的化学性质。一种办法（黑尔）：用一圈环形的激光把周围分子的荧光「熄掉」，只留中心极小的一点发光，再逐点扫描。另一种办法（贝齐格、莫纳）：每次只让少数几个分子亮起来，它们彼此离得远，每个的中心可以定得很准；重复成千上万次，把所有位置叠成一张图。",
                    "A light microscope cannot separate two points closer than about 0.2 micrometres (half the wavelength of light): the limit Ernst Abbe stated in 1873. The way round it uses the chemistry of fluorescent molecules. One method (Hell): a ring of laser light switches off the fluorescence of the surrounding molecules, leaving only a tiny spot at the centre glowing, and the spot is scanned point by point. The other (Betzig, Moerner): only a few molecules are lit at a time, far enough apart for the centre of each to be fixed very precisely; this is repeated thousands of times and all the positions are laid into one picture.",
                ),
                why = L10n(
                    "电子显微镜看得更细，但样品必须是死的。超分辨荧光显微能在活细胞里看到几十纳米的细节：神经细胞之间的突触、细胞里的骨架、单个蛋白质怎样聚在一起。",
                    "An electron microscope sees finer detail, but only in dead samples. Super-resolution fluorescence microscopy shows details of tens of nanometres in living cells: the synapses between nerve cells, the skeleton inside a cell, single proteins gathering together.",
                ),
                open = L10n(
                    "看得越细，需要的光越强、时间越长，容易把荧光分子「漂白」，也可能伤到细胞。更亮、更耐用、能反复开关的荧光分子，是化学家正在做的事。",
                    "The finer the detail, the stronger the light and the longer the time needed, which bleaches the fluorescent molecules and may harm the cell. Brighter, tougher fluorescent molecules that can be switched on and off many times are what chemists are working on.",
                ),
                elements = listOf(6, 7, 8),
                papers = listOf(Paper("Betzig, Patterson, Sougrat, Lindwasser et al.", "Imaging Intracellular Fluorescent Proteins at Nanometer Resolution", "Science 313, 1642–1645", 2006, "10.1126/science.1127344")),
            ),
            FrontierTopic(
                id = "cryo_em",
                title = L10n("冷冻电镜：把蛋白质「冻」在玻璃一样的冰里拍照", "Cryo-electron microscopy: photographing proteins frozen in glass-like ice"),
                tagline = L10n("不用结晶，也能看到生物大分子里的每个原子。", "Every atom of a large biological molecule, without growing a crystal."),
                prize = nobel(2017, "Chemistry", "化学", "Jacques Dubochet, Joachim Frank, Richard Henderson", "雅克·杜博歇、约阿希姆·弗兰克、理查德·亨德森"),
                what = L10n(
                    "电子显微镜里是真空，水会蒸发，蛋白质会塌掉；电子束还会把它打坏。杜博歇的办法是把一薄层样品溶液极快地冷却，水来不及结成冰晶，变成像玻璃一样的固体，蛋白质保持着原来的形状。这样拍出的每张照片都很模糊，弗兰克发明了算法，把几十万张不同角度的模糊照片合成一个清晰的三维结构。1990 年亨德森第一次用电子显微镜得到了一个蛋白质的原子级结构。",
                    "Inside an electron microscope is a vacuum: water evaporates and proteins collapse, and the electron beam damages them as well. Jacques Dubochet's answer was to cool a thin film of the sample solution so fast that the water has no time to form ice crystals and becomes a solid like glass, with the proteins keeping their shape. Each picture taken this way is very blurred; Joachim Frank devised the computation that merges hundreds of thousands of blurred pictures from different angles into one sharp three-dimensional structure. In 1990 Richard Henderson obtained the first atomic-level structure of a protein with an electron microscope.",
                ),
                why = L10n(
                    "很多重要的蛋白质长不出晶体，X 射线衍射对它们无能为力，比如嵌在细胞膜里的蛋白质和巨大的分子机器。2013 年以后有了新的电子探测器，分辨率大幅提高，冷冻电镜成了测定生物大分子结构的主要方法之一，新药的设计也常常从这样的结构出发。",
                    "Many important proteins will not form crystals, and X-ray diffraction can do nothing with them: proteins set in cell membranes, for instance, and huge molecular machines. With new electron detectors after 2013 the resolution rose sharply, and cryo-EM became one of the main ways of determining the structures of large biological molecules; the design of new drugs often starts from such a structure.",
                ),
                open = L10n(
                    "很小的蛋白质和形状多变的分子仍然难测；仪器昂贵，数据量巨大。人们还想直接在冷冻的细胞切片里看分子，而不是先把它们提纯出来。",
                    "Very small proteins and molecules that keep changing shape are still hard; the instruments are costly and the data enormous. People also want to see molecules directly in frozen slices of cells, without purifying them first.",
                ),
                elements = listOf(1, 8, 6, 7),
                papers = listOf(Paper("Henderson, Baldwin, Ceska, Zemlin et al.", "Model for the structure of bacteriorhodopsin based on high-resolution electron cryo-microscopy", "J. Mol. Biol. 213, 899–929", 1990, "10.1016/S0022-2836(05)80271-2")),
            ),
            FrontierTopic(
                id = "nanotubes",
                title = L10n("碳纳米管：把石墨烯卷成一根管子", "Carbon nanotubes: a sheet of graphene rolled into a tube"),
                tagline = L10n("直径只有几纳米到几十纳米，怎么卷决定它是金属还是半导体。", "A few to a few tens of nanometres across, and how it is rolled decides whether it is a metal or a semiconductor."),
                prize = null,
                what = L10n(
                    "1991 年饭岛澄男用电子显微镜观察碳棒电弧放电后负极上长出的沉积物，看到了针状的碳管：管壁是碳原子连成的六边形网，像一层石墨烯卷起来，一层套一层。后来又做出了只有一层壁的单壁碳纳米管，直径大约 1 纳米，长度却可以是直径的上百万倍。",
                    "In 1991 Sumio Iijima, looking with an electron microscope at the deposit grown on the negative electrode of an electric arc between carbon rods, saw needle-like tubes of carbon: their walls are a hexagonal net of carbon atoms, like a sheet of graphene rolled up, one tube inside another. Single-walled nanotubes were made later, about 1 nanometre across and up to millions of times longer than they are wide.",
                ),
                why = L10n(
                    "同样是六边形碳网，卷的方向不同，电子的行为就不同：有的管子像金属一样导电，有的是半导体。碳碳键很强，所以纳米管又轻又结实，导热也好。今天它最大的用途是加进锂离子电池的电极里帮助导电，也用来增强塑料和橡胶。",
                    "The same hexagonal net of carbon behaves differently according to the direction in which it is rolled: some tubes conduct like metals, others are semiconductors. The carbon–carbon bonds are very strong, so nanotubes are light and tough and carry heat well. Their largest use today is in the electrodes of lithium-ion batteries, where they help conduction; they also reinforce plastics and rubber.",
                ),
                open = L10n(
                    "合成出来的总是各种管子的混合物，要得到只有一种卷法的纳米管仍然很难，而做芯片恰恰需要纯的半导体型。把单根管子的强度带到一根看得见的纤维里，也还差得远。",
                    "What is made is always a mixture of tubes; getting nanotubes of one single kind is still hard, and chips need pure semiconducting ones. Carrying the strength of a single tube over into a fibre large enough to see is also a long way off.",
                ),
                elements = listOf(6),
                papers = listOf(Paper("Iijima", "Helical microtubules of graphitic carbon", "Nature 354, 56–58", 1991, "10.1038/354056a0")),
                forms = listOf(ElementForm(6, "graphite", L10n("石墨", "Graphite"))),
            ),
            FrontierTopic(
                id = "dna_origami",
                title = L10n("DNA 折纸：用碱基配对「编程」，折出纳米图案", "DNA origami: programming shapes on the nanometre scale with base pairing"),
                tagline = L10n("一条长链加两百多条短链，自己折成笑脸和地图。", "One long strand and some two hundred short ones fold themselves into smiley faces and maps."),
                prize = null,
                what = L10n(
                    "DNA 的两条链靠碱基配对结合：A 只配 T，G 只配 C。既然配对规则这么严格，就可以把它当成建筑材料。2006 年罗特蒙德取一条约 7000 个碱基的长单链（来自一种病毒），再设计两百多条短链，每条短链的两段分别和长链上相隔很远的两处配对，把那两处拉到一起，像订书钉一样。把它们混在一起加热再慢慢冷却，长链就自己折成了预先设计的形状，大小约 100 纳米。",
                    "The two strands of DNA hold together by base pairing: A pairs only with T, and G only with C. Rules as strict as these make DNA a building material. In 2006 Paul Rothemund took one long single strand of about 7000 bases (from a virus) and designed some two hundred short strands, each of which pairs with two stretches of the long strand that lie far apart and pulls them together, like a staple. Mixed, heated and slowly cooled, the long strand folds itself into the shape designed beforehand, about 100 nanometres across.",
                ),
                why = L10n(
                    "这是「自下而上」造东西的一个范例：不用任何工具去摆放原子，结构的信息全写在分子的序列里。折好的 DNA 像一块纳米尺度的面包板，可以在指定的位置精确到几纳米地安放蛋白质、金属颗粒或荧光分子；人们也在用它做能在特定细胞旁打开的药物「盒子」。",
                    "It is a model of building from the bottom up: no tool places the atoms, and all the information about the structure is written in the sequences of the molecules. The folded DNA works like a breadboard on the nanometre scale, on which proteins, metal particles or fluorescent molecules can be set at chosen places to within a few nanometres; people are also making boxes of it that open beside particular cells to release a drug.",
                ),
                open = L10n(
                    "合成那么多短链并不便宜；DNA 结构在体内会被酶降解，在缺少盐的环境里会散开。怎样做得更大、更结实、更便宜，是这个领域的共同课题。",
                    "Synthesising so many short strands is not cheap; DNA structures are broken down by enzymes in the body and fall apart where salt is lacking. Making them larger, sturdier and cheaper is the shared task of the field.",
                ),
                elements = listOf(6, 7, 8, 15),
                papers = listOf(Paper("Rothemund", "Folding DNA to create nanoscale shapes and patterns", "Nature 440, 297–302", 2006, "10.1038/nature04586")),
                models = listOf("adenine", "thymine", "methylguanine", "methylcytosine"),
            ),
            FrontierTopic(
                id = "nickelate",
                title = L10n("镍酸盐超导体：铜之外，又一类超过液氮温度的超导体", "Nickelate superconductors: a second family above the temperature of liquid nitrogen"),
                tagline = L10n("把镧、镍、氧的晶体压到十几万个大气压，80 K 就超导了。", "Squeeze a crystal of lanthanum, nickel and oxygen to over a hundred thousand atmospheres and it superconducts at 80 K."),
                prize = null,
                what = L10n(
                    "三十多年来，在液氮温度（77 K）以上还能整块超导的「非常规」超导体只有铜氧化物一家。2023 年，中山大学王猛小组在 La₃Ni₂O₇ 单晶里看到了超导的迹象：压强在 14.0 到 43.5 GPa 之间（14 GPa 约等于 14 万个大气压），转变温度最高 80 K。它的结构是两层镍氧面叠在一起，中间由一个氧原子把上下两个镍连起来；镍的 3d 轨道和氧的 2p 轨道强烈混合。",
                    "For more than thirty years the copper oxides were the only unconventional superconductors that superconduct in bulk above the boiling point of liquid nitrogen (77 K). In 2023 Meng Wang's group at Sun Yat-sen University saw signs of superconductivity in single crystals of La₃Ni₂O₇: at pressures between 14.0 and 43.5 GPa (14 GPa is about 140 000 atmospheres), with a transition temperature of up to 80 K. Its structure is a pair of nickel–oxygen layers stacked together, an oxygen atom between them joining the nickel above to the nickel below; nickel's 3d orbitals mix strongly with oxygen's 2p orbitals.",
                ),
                why = L10n(
                    "铜氧化物为什么超导，至今没有公认的解释。镍在周期表里紧挨着铜，现在有了第二类可以对比的材料：哪些地方一样、哪些地方不一样，正好用来检验各种理论。",
                    "Why the copper oxides superconduct has no accepted explanation to this day. Nickel sits next to copper in the periodic table, and there is now a second family to compare: what the two share and where they differ is just what the theories need to be tested against.",
                ),
                open = L10n(
                    "这么高的压强只能在金刚石对顶砧里实现，样品比芝麻还小。2024 年底起，已有小组报道在衬底上长出的薄膜不加压也出现了超导的迹象，起始温度约 40 K。能不能在常压下做到更高，是大家都在追的目标。",
                    "Such pressures exist only between the tips of a diamond anvil cell, on samples smaller than a sesame seed. Since late 2024, groups have reported signs of superconductivity without any applied pressure in thin films grown on a substrate, setting in at about 40 K. Whether that can be pushed higher at ambient pressure is what everyone is chasing.",
                ),
                elements = listOf(28, 57, 8),
                papers =
                    listOf(
                        Paper("Sun, Huo, Hu, Li et al.", "Signatures of superconductivity near 80 K in a nickelate under high pressure", "Nature 621, 493–498", 2023, "10.1038/s41586-023-06408-7"),
                        Paper("Ko, Yu, Liu, Bhatt et al.", "Signatures of ambient pressure superconductivity in thin film La3Ni2O7", "Nature 638, 935–940", 2025, "10.1038/s41586-024-08525-3"),
                    ),
            ),
            FrontierTopic(
                id = "teixobactin",
                title = L10n("新抗生素：到养不活的细菌里去找", "New antibiotics: looking among the bacteria that will not grow in the lab"),
                tagline = L10n("土壤里约 99% 的细菌在培养皿里长不出来，它们是一座没开过的矿。", "About 99% of the bacteria in soil will not grow on a dish: a mine nobody had opened."),
                prize = null,
                what = L10n(
                    "大多数抗生素是从土壤微生物里筛出来的，可是能在实验室里养活的那一小部分细菌，到 1960 年代就被筛得差不多了。外界环境里约 99% 的细菌种类养不活。2015 年，刘易斯小组想办法让这些细菌在原来的环境里生长（把它们隔在小室里放回土壤），从中筛到一种新抗生素 teixobactin（泰斯巴汀）。它抓住细菌造细胞壁用的两种原料分子（脂质 II 和脂质 III），细胞壁就造不成了。",
                    "Most antibiotics were found by screening the microorganisms of soil, but the small share of bacteria that can be grown in the laboratory had been screened almost dry by the 1960s. About 99% of the species in outside environments cannot be cultured. In 2015 Kim Lewis's group found ways to let such bacteria grow in their own surroundings (shut in small chambers and put back in the soil) and from them screened a new antibiotic, teixobactin. It seizes two of the molecules a bacterium builds its cell wall from (lipid II and lipid III), and the wall cannot be made.",
                ),
                why = L10n(
                    "细菌产生耐药性的速度，比新药上市的速度快。论文里，他们没能得到对 teixobactin 耐药的金黄色葡萄球菌或结核分枝杆菌突变株。它结合的不是蛋白质，而是细胞壁的原料分子；细菌靠改一个基因就能改掉蛋白质，要改这些原料却难得多。",
                    "Bacteria become resistant faster than new drugs arrive. In the paper, no mutants of Staphylococcus aureus or Mycobacterium tuberculosis resistant to teixobactin could be obtained. What it binds is not a protein but the raw material of the cell wall; a bacterium can change a protein by changing one gene, and changing these building blocks is far harder.",
                ),
                open = L10n(
                    "从发现到能用的药还有很长的路，teixobactin 到现在还没有成为药物。同样的办法能不能再找到别的新抗生素，尤其是能对付更难杀的革兰氏阴性菌的，是接下来的问题。",
                    "From a discovery to a usable drug is a long road, and teixobactin has not become a medicine yet. Whether the same approach will turn up more new antibiotics, above all ones for the Gram-negative bacteria that are harder to kill, is the next question.",
                ),
                elements = listOf(6, 7, 8, 1),
                papers = listOf(Paper("Ling, Schneider, Peoples, Spoering et al.", "A new antibiotic kills pathogens without detectable resistance", "Nature 517, 455–459", 2015, "10.1038/nature14098")),
            ),
            FrontierTopic(
                id = "attosecond",
                title = L10n("阿秒光脉冲：快到能看见电子在动", "Attosecond pulses: light fast enough to catch electrons moving"),
                tagline = L10n("1 阿秒是 10⁻¹⁸ 秒。一秒里的阿秒数，和宇宙诞生以来的秒数差不多。", "An attosecond is 10⁻¹⁸ s. There are about as many of them in a second as there have been seconds since the universe began."),
                prize = nobel(2023, "Physics", "物理学", "Pierre Agostini, Ferenc Krausz, Anne L'Huillier", "皮埃尔·阿戈斯蒂尼、费伦茨·克劳斯、安妮·吕利耶"),
                what = L10n(
                    "原子核的运动要用飞秒（10⁻¹⁵ 秒）来计，电子比它还快得多。可见光的一个振动周期就有一个多飞秒，所以用可见光做不出更短的脉冲。1987 年吕利耶发现，红外激光穿过稀有气体时，会产生许多频率是它整数倍的「泛音」光。把这些泛音合适地叠在一起，就能合成极短的脉冲：2001 年阿戈斯蒂尼得到了一串每个只有 250 阿秒的脉冲，克劳斯小组分离出了单独一个 650 阿秒的脉冲。",
                    "The motion of atomic nuclei is counted in femtoseconds (10⁻¹⁵ s); electrons are far faster still. One cycle of visible light already lasts more than a femtosecond, so visible light cannot make a shorter pulse. In 1987 Anne L'Huillier found that infrared laser light passing through a noble gas gives rise to many overtones, light at whole-number multiples of its frequency. Added together in the right way, the overtones make extremely short pulses: in 2001 Pierre Agostini obtained a train of pulses each lasting only 250 attoseconds, and Ferenc Krausz's group isolated a single pulse of 650 attoseconds.",
                ),
                why = L10n(
                    "化学反应说到底是电子的重新安排。飞秒激光让人看见了键怎样断开和形成时原子的运动；阿秒脉冲再往前一步，可以去量电子从原子里被打出来要花多少时间、电子在分子里怎样挪动。",
                    "A chemical reaction is in the end a rearrangement of electrons. Femtosecond lasers showed the atoms moving as bonds break and form; attosecond pulses go one step further and can time how long an electron takes to leave an atom and follow how electrons shift inside a molecule.",
                ),
                open = L10n(
                    "阿秒脉冲现在还很弱，装置也大。让它更亮、更短，并真正用它去「拍」分子里电子的运动，是正在做的事；人们也在试着用它识别不同的分子，比如用于医学检测。",
                    "Attosecond pulses are still weak and the apparatus is large. Making them brighter and shorter, and really filming the electrons moving in a molecule, is work in progress; people are also trying them as a way to tell molecules apart, for instance in medical tests.",
                ),
                elements = listOf(18, 10),
                papers =
                    listOf(
                        Paper("Paul, Toma, Breger, Mullot et al.", "Observation of a Train of Attosecond Pulses from High Harmonic Generation", "Science 292, 1689–1692", 2001, "10.1126/science.1059413"),
                        Paper("Hentschel, Kienberger, Spielmann, Reider et al.", "Attosecond metrology", "Nature 414, 509–513", 2001, "10.1038/35107000"),
                    ),
            ),
            FrontierTopic(
                id = "cisplatin",
                title = L10n("顺铂：一次细菌实验里意外发现的抗癌药", "Cisplatin: an anticancer drug found by accident in an experiment on bacteria"),
                tagline = L10n("本想看电场对细菌的影响，结果是铂电极溶下来的东西在起作用。", "The plan was to see what an electric field does to bacteria; what acted was something dissolving from the platinum electrode."),
                prize = null,
                what = L10n(
                    "1965 年，罗森堡想知道电场会不会影响细菌生长。通电以后，大肠杆菌不再分裂，却还在长，变成比正常长 300 倍的细丝。原因不是电场，而是铂电极在培养液里电解生成的铂化合物，浓度只有百万分之几。其中最有效的是顺铂 cis-[PtCl₂(NH₃)₂]：铂在中间，两个 Cl 和两个 NH₃ 排成平面正方形，两个 Cl 在同一侧。1969 年他们报道，这类铂化合物能抑制小鼠身上的肿瘤。",
                    "In 1965 Barnett Rosenberg wanted to know whether an electric field affects the growth of bacteria. With the current on, E. coli stopped dividing but kept growing, into filaments up to 300 times the normal length. The cause was not the field but platinum compounds formed by electrolysis from the platinum electrode in the culture medium, at only a few parts per million. The most effective of them was cisplatin, cis-[PtCl₂(NH₃)₂]: platinum at the centre of a flat square of two Cl and two NH₃, with the two Cl on the same side. In 1969 they reported that such platinum compounds inhibit tumours in mice.",
                ),
                why = L10n(
                    "顺铂进了细胞，两个 Cl 被水换下来，铂再和 DNA 上相邻的两个碱基成键，把 DNA 拉弯，细胞就没法复制 DNA 去分裂。两个 Cl 在对面的反铂够不着相邻的两个碱基，就没有这种作用：同样的原子，排列不同，药效完全不同。顺铂在 1970 年代末成为药物，至今仍是治疗睾丸癌、卵巢癌等的常用药。",
                    "Inside a cell the two Cl of cisplatin are replaced by water, and the platinum then bonds to two neighbouring bases of DNA and bends it, so the cell cannot copy its DNA and divide. Transplatin, with its Cl atoms opposite each other, cannot reach two neighbouring bases and has no such effect: the same atoms, arranged differently, make a completely different drug. Cisplatin became a medicine at the end of the 1970s and is still a standard treatment for testicular, ovarian and other cancers.",
                ),
                open = L10n(
                    "顺铂对肾和听力有损害，肿瘤也会产生耐药。后来的卡铂、奥沙利铂就是为了减轻毒性、扩大适用范围而设计的；怎样让铂只去肿瘤细胞，还在研究。",
                    "Cisplatin harms the kidneys and hearing, and tumours become resistant to it. Carboplatin and oxaliplatin were designed later to lessen the toxicity and widen the range; how to send the platinum only to tumour cells is still being worked on.",
                ),
                elements = listOf(78, 17, 7),
                papers =
                    listOf(
                        Paper("Rosenberg, Van Camp, Krigas", "Inhibition of Cell Division in Escherichia coli by Electrolysis Products from a Platinum Electrode", "Nature 205, 698–699", 1965, "10.1038/205698a0"),
                        Paper("Rosenberg, VanCamp, Trosko, Mansour", "Platinum Compounds: a New Class of Potent Antitumour Agents", "Nature 222, 385–386", 1969, "10.1038/222385a0"),
                    ),
                models = listOf("cisplatin", "transplatin"),
            ),
            FrontierTopic(
                id = "artemisinin",
                title = L10n("青蒿素：从古医书里找到线索的抗疟药", "Artemisinin: an antimalarial found with a clue from an ancient book"),
                tagline = L10n("关键是分子里那座「过氧桥」：两个氧原子连在一起。", "The key is the peroxide bridge in the molecule: two oxygen atoms joined to each other."),
                prize = nobel(2015, "Physiology or Medicine", "生理学或医学", "Tu Youyou (one half; the other half to William Campbell and Satoshi Ōmura)", "屠呦呦（获一半；另一半授予威廉·坎贝尔和大村智）"),
                what = L10n(
                    "1960 年代末，疟原虫对奎宁类老药产生了耐药。屠呦呦和同事在感染疟疾的动物身上大规模筛选中草药，黄花蒿（青蒿）的提取物有效，但结果时好时坏。她回头查古代医书，从中得到线索，改进了提取方法，终于稳定地得到有效成分，后来叫青蒿素。它的分子式是 C₁₅H₂₂O₅，只含碳、氢、氧，分子里有一座过氧桥 —O—O—，这在天然药物里很少见。",
                    "By the late 1960s the malaria parasite had become resistant to the old quinine-type drugs. Tu Youyou and her colleagues screened herbal remedies on a large scale in animals infected with malaria; an extract of the plant Artemisia annua worked, but not reliably. She went back to the ancient medical literature, found a clue there and changed the extraction, and at last obtained the active component consistently. It was later named artemisinin. Its formula is C₁₅H₂₂O₅, only carbon, hydrogen and oxygen, and the molecule contains a peroxide bridge, –O–O–, rare among natural medicines.",
                ),
                why = L10n(
                    "青蒿素是一类全新的抗疟药，能在疟原虫发育的早期就很快把它杀死。今天有疟疾的地方都在用它；和别的药联合使用，估计使疟疾的死亡率总体下降 20% 以上，儿童下降 30% 以上，仅在非洲每年就挽救十万以上的生命。",
                    "Artemisinin is an entirely new class of antimalarial that kills the parasite quickly, early in its development. It is used wherever there is malaria; in combination with other drugs it is estimated to cut deaths from malaria by more than 20% overall and by more than 30% in children, saving more than 100 000 lives a year in Africa alone.",
                ),
                open = L10n(
                    "一般认为，疟原虫体内的铁使过氧桥断开，生成活泼的自由基去破坏疟原虫，但细节还在研究。东南亚等地已经出现对青蒿素不那么敏感的疟原虫，这是眼下最让人担心的事。",
                    "The usual view is that iron inside the parasite breaks the peroxide bridge and the reactive radicals so formed damage the parasite, but the details are still being studied. Parasites less sensitive to artemisinin have appeared in South-East Asia and elsewhere, which is the chief worry at present.",
                ),
                elements = listOf(8, 6, 1, 26),
                papers = listOf(Paper("Tu", "The discovery of artemisinin (qinghaosu) and gifts from Chinese medicine", "Nature Medicine 17, 1217–1220", 2011, "10.1038/nm.2471")),
                models = listOf("artemisinin"),
            ),
            FrontierTopic(
                id = "mrna",
                title = L10n("mRNA 疫苗：给碱基做一点化学修饰", "mRNA vaccines: a small chemical change to one base"),
                tagline = L10n("人工合成的 mRNA 会被细胞当成入侵者；改掉一个碱基，警报就不响了。", "Cells treat synthetic mRNA as an invader; change one base and the alarm stays silent."),
                prize = nobel(2023, "Physiology or Medicine", "生理学或医学", "Katalin Karikó, Drew Weissman", "卡塔琳·考里科、德鲁·魏斯曼"),
                what = L10n(
                    "mRNA 是细胞里指挥合成蛋白质的「图纸」，由 A、U、G、C 四种碱基连成。把人工合成的 mRNA 送进细胞，本可以让细胞自己生产想要的蛋白质，可是它会引起强烈的炎症反应。考里科和魏斯曼注意到，哺乳动物细胞自己的 RNA 里，碱基常常带有化学修饰，而试管里合成的没有。他们合成了带各种修饰碱基的 mRNA，结果炎症反应几乎消失了。这项工作发表在 2005 年。",
                    "mRNA is the blueprint from which a cell makes a protein, a chain of four bases: A, U, G and C. Synthetic mRNA delivered into cells could make them produce any protein wanted, but it sets off a strong inflammatory reaction. Katalin Karikó and Drew Weissman noticed that in the RNA of mammalian cells the bases often carry chemical modifications, while RNA made in a test tube has none. They made mRNA with various modified bases, and the inflammatory response almost vanished. The work was published in 2005.",
                ),
                why = L10n(
                    "后来他们又发现，修饰过的 mRNA 做出的蛋白质也多得多。2020 年的新冠 mRNA 疫苗里，尿苷 U 就换成了它的一种修饰形式；mRNA 包在脂质小球里送进细胞，让细胞自己做出病毒表面的一种蛋白，免疫系统由此学会识别病毒。疫苗能在不到一年里做出来，靠的就是这些早已准备好的化学。",
                    "They later found that modified mRNA also yields far more protein. In the COVID-19 mRNA vaccines of 2020 the uridine, U, is replaced by a modified form of it; wrapped in tiny balls of lipid, the mRNA enters cells and has them make one protein from the surface of the virus, and from it the immune system learns to recognise the virus. That a vaccine could be made in under a year rested on this chemistry, ready long before.",
                ),
                open = L10n(
                    "mRNA 不稳定，疫苗要低温保存；脂质小球进了身体大多去了肝脏，要送到别的器官还很难。人们正在把同样的办法用到流感、癌症疫苗和补充缺失蛋白质的治疗上。",
                    "mRNA is fragile and the vaccines must be kept cold; the lipid particles mostly end up in the liver, and sending them to other organs is still hard. The same approach is being tried for influenza, for cancer vaccines and for treatments that supply a missing protein.",
                ),
                elements = listOf(7, 6, 8, 15),
                papers = listOf(Paper("Karikó, Buckstein, Ni, Weissman", "Suppression of RNA Recognition by Toll-like Receptors: The Impact of Nucleoside Modification and the Evolutionary Origin of RNA", "Immunity 23, 165–175", 2005, "10.1016/j.immuni.2005.06.008")),
                models = listOf("uracil"),
            ),
            // ---- v1.84.0: seven topics. Numbers are those of the cited abstracts (Crossref, 2026-12-09). ----
            FrontierTopic(
                id = "nuclear_clock",
                title = L10n("钍核钟：用激光拨动原子核", "The thorium nuclear clock: a laser that moves a nucleus"),
                tagline = L10n("原子钟数的是电子的跳动；钍-229 让人第一次能去数原子核的跳动。", "Atomic clocks count the jumps of electrons; thorium-229 lets us count the jumps of a nucleus for the first time."),
                prize = null,
                what = L10n(
                    "原子钟靠电子在两个能级之间跳跃时吸收的光的频率来计时。原子核也有能级，但要让它跳上去，通常得用 X 射线或 γ 射线，能量比激光高出成千上万倍。钍-229 是个例外：它的原子核有一个只高出约 8.4 电子伏的激发态，对应波长约 148 纳米的真空紫外光，激光够得着。2024 年，一个研究组把钍-229 掺进氟化钙晶体，用桌面大小的可调激光器照射，第一次看到了原子核被激光激发后发出的荧光；换成钍-232 的对照晶体就没有信号。测得的共振波长是 148.3821 纳米。同年另一组把这个核跃迁的频率直接和锶原子钟作了比较。",
                    "An atomic clock keeps time by the frequency of light that electrons absorb when they jump between two levels. A nucleus has levels too, but lifting it to one normally takes X-rays or gamma rays, thousands of times beyond the energy of any laser. Thorium-229 is the exception: its nucleus has an excited state only about 8.4 electronvolts up, which corresponds to vacuum-ultraviolet light of about 148 nanometres, within reach of a laser. In 2024 one group put thorium-229 into crystals of calcium fluoride, shone a tabletop tunable laser on them and saw, for the first time, the glow of nuclei excited by a laser; a control crystal with thorium-232 gave no signal. The resonance was measured at 148.3821 nanometres. In the same year another group compared the frequency of this nuclear transition directly with a strontium atomic clock.",
                ),
                why = L10n(
                    "原子核比原子小得多，外面又有电子层层挡着，外界的电场、磁场很难扰动它，所以用核跃迁做的钟有希望比现在的原子钟更稳。它还能做在固体晶体里，一小块晶体里就有极多的原子核同时在「走」。更准的钟不只是报时：可以用来检验物理学里的基本常数是不是真的一成不变。",
                    "A nucleus is far smaller than an atom and sits behind layers of electrons, so outside electric and magnetic fields hardly disturb it; a clock built on a nuclear transition could be steadier than today's atomic clocks. It could also be a solid: one small crystal holds an enormous number of nuclei all ticking at once. A better clock is more than a timekeeper: it can test whether the fundamental constants of physics really never change.",
                ),
                open = L10n(
                    "这还不是一台钟。真空紫外激光很难做得又稳又窄，跃迁的频率也要测得更准；晶体环境对原子核的细微影响还在研究。钍-229 自然界里没有，要从铀-233 的衰变产物里一点点分离出来。",
                    "This is not a clock yet. A vacuum-ultraviolet laser that is both steady and narrow is hard to build, and the frequency has to be pinned down more precisely; how the crystal around a nucleus shifts it slightly is still being studied. Thorium-229 does not occur in nature and has to be separated, a little at a time, from the decay products of uranium-233.",
                ),
                elements = listOf(90, 38),
                papers =
                    listOf(
                        Paper("Tiedau, Okhapkin, Zhang, Thielking, Zitzer, Peik, Schaden, Pronebner et al.", "Laser Excitation of the Th-229 Nucleus", "Physical Review Letters 132, 182501", 2024, "10.1103/PhysRevLett.132.182501"),
                        Paper("Zhang, Ooi, Higgins, Doyle, von der Wense, Beeks, Leitner, Kazakov et al.", "Frequency ratio of the 229mTh nuclear isomeric transition and the 87Sr atomic clock", "Nature 633, 63–70", 2024, "10.1038/s41586-024-07839-6"),
                    ),
            ),
            FrontierTopic(
                id = "promethium",
                title = L10n("钷：镧系里最后一个被看清的元素", "Promethium: the last lanthanide to be seen clearly"),
                tagline = L10n("61 号元素没有稳定的同位素；2024 年人们才第一次测出它在溶液里的键长。", "Element 61 has no stable isotope; only in 2024 was a bond length of it measured in solution."),
                prize = null,
                what = L10n(
                    "镧系十五个元素里，只有钷没有稳定的同位素，地壳里几乎找不到，1945 年才从核反应堆的裂变产物里分离出来。因为放射性强、量又极少，它的化学一直是镧系里的空白。2024 年，美国橡树岭国家实验室的研究组用一种新合成的有机配体（二甘醇酰胺）在水溶液里把钷-147（半衰期 2.62 年）稳稳地包住，再用同步辐射 X 射线吸收谱测出了钷和配体之间的键长。这样，从镧到镥整套结构相同的配合物第一次全部有了实验数据。",
                    "Of the fifteen lanthanides only promethium has no stable isotope; there is almost none in the Earth's crust, and it was first separated in 1945 from the fission products of a nuclear reactor. Strongly radioactive and available only in tiny amounts, it stayed the blank in lanthanide chemistry. In 2024 a group at Oak Ridge National Laboratory held promethium-147 (half-life 2.62 years) firmly in water with a newly made organic ligand, a diglycolamide, and measured the length of the bonds between promethium and the ligand by synchrotron X-ray absorption spectroscopy. With that, a full set of complexes of the same structure, from lanthanum to lutetium, had experimental data for the first time.",
                ),
                why = L10n(
                    "课本里讲「镧系收缩」：从镧到镥，原子序数增加，离子半径却一路变小。有了钷这一环，这条规律第一次完全靠溶液里的实验画了出来；数据还显示，键长在镧系的前半段缩得更快。稀土元素彼此性质太像，分离很难，知道键长怎样逐个变化，对设计分离稀土的配体有用。",
                    "Textbooks describe the lanthanide contraction: from lanthanum to lutetium the atomic number rises but the ions shrink. With promethium in place, the trend was drawn for the first time from experiments in solution alone, and the data show the bonds shortening faster in the first half of the series. The rare earths are so alike that separating them is hard; knowing how the bond lengths change from one to the next helps in designing ligands that tell them apart.",
                ),
                open = L10n(
                    "这次测的是溶液里的一种配合物；钷的大多数化合物仍然没有结构数据。能用的钷-147 很少，实验只能在有防护的专门实验室里做。",
                    "This was one complex in solution; most compounds of promethium still have no structural data. Very little promethium-147 is available, and the experiments can only be done in specially shielded laboratories.",
                ),
                elements = listOf(61),
                papers = listOf(Paper("Driscoll, White, Pramanik, Einkauf, Ravel, Bykov, Roy, Mayes et al.", "Observation of a promethium complex in solution", "Nature 629, 819–823", 2024, "10.1038/s41586-024-07267-6")),
            ),
            FrontierTopic(
                id = "berkelocene",
                title = L10n("锫茂：0.3 毫克做出的夹心分子", "Berkelocene: a sandwich molecule made from 0.3 milligrams"),
                tagline = L10n("97 号元素夹在两个碳环之间，人们看到了锫和碳之间的键。", "Element 97 between two rings of carbon: a look at bonds between berkelium and carbon."),
                prize = null,
                what = L10n(
                    "二茂铁是铁原子夹在两个五元碳环之间的「夹心」分子；铀也有类似的铀茂，夹它的是两个八元碳环（环辛四烯）。比钚更重的元素只能在反应堆里一点点造出来，又有强放射性，它们的金属有机化合物很少有人做成。2025 年，一个研究组只用 0.3 毫克锫-249，在隔绝空气的条件下合成了「锫茂」，并用单晶 X 射线衍射测出了结构：一个 +4 价的锫离子夹在两个带取代基的环辛四烯环之间，和铀茂很像。",
                    "Ferrocene is a sandwich: an iron atom between two five-membered rings of carbon. Uranium has a similar uranocene, held between two eight-membered rings (cyclooctatetraene). Elements heavier than plutonium can only be made a little at a time in reactors and are strongly radioactive, so their organometallic compounds have rarely been made. In 2025 a group used just 0.3 milligrams of berkelium-249 to make berkelocene with air kept out, and determined its structure by single-crystal X-ray diffraction: a berkelium ion in the +4 state between two substituted cyclooctatetraene rings, much like uranocene.",
                ),
                why = L10n(
                    "锕系元素的 5f 电子到底参不参与成键，是重元素化学的老问题。计算表明，锫茂里锫的 5f 轨道和碳环的 π 电子有共价重叠；+4 价的锫正好是 5f 轨道半充满的稳定排布，所以它从碳环得到的电子比铀茂里的铀少。周期表最下面一行的元素怎样成键，关系到核燃料后处理时怎样把它们分开。",
                    "Whether the 5f electrons of the actinides take part in bonding is an old question of heavy-element chemistry. Calculations show that in berkelocene the 5f orbitals of berkelium overlap covalently with the π electrons of the rings; berkelium in the +4 state has the stable half-filled 5f arrangement, so it takes less electron density from the rings than uranium does in uranocene. How the elements of the bottom row of the table bond matters for separating them when spent nuclear fuel is reprocessed.",
                ),
                open = L10n(
                    "锫-249 很难得到，放射性又会很快破坏样品，实验必须又快又省。比锫更重的锎、锿能不能做出同样的夹心分子，还没有答案。",
                    "Berkelium-249 is hard to obtain and its radioactivity soon damages a sample, so the experiments must be quick and frugal. Whether the heavier californium and einsteinium can form the same sandwich is not yet known.",
                ),
                elements = listOf(97, 6, 92),
                papers = listOf(Paper("Russo, Gaiser, Price, Sergentu, Wacker, Katzer, Peterson, Branson et al.", "Berkelium–carbon bonding in a tetravalent berkelocene", "Science 387, 974–978", 2025, "10.1126/science.adr3346")),
            ),
            FrontierTopic(
                id = "single_molecule_magnets",
                title = L10n("单分子磁体：一个分子就是一块磁铁", "Single-molecule magnets: one molecule, one magnet"),
                tagline = L10n("普通磁铁靠无数原子齐心协力；这里一个分子自己就能记住磁化方向。", "An ordinary magnet needs countless atoms acting together; here a single molecule remembers which way it was magnetised."),
                prize = null,
                what = L10n(
                    "磁铁能记住磁化方向，通常是大量原子的磁矩互相「拉着」的结果。1993 年，人们发现一种含 12 个锰原子的分子簇（Mn₁₂）在极低温下，单个分子就表现出磁滞：加过磁场再撤掉，它仍保持原来的方向。这类分子叫单分子磁体。难处是温度：早期的只能在液氦温度下工作。2018 年，一种镝的夹心配合物（镝离子夹在两个五元碳环之间）把出现磁滞的温度提高到了 80 K，第一次超过液氮的沸点 77 K。",
                    "A magnet remembers its direction because the magnetic moments of a great many atoms hold one another in line. In 1993 a cluster molecule with twelve manganese atoms (Mn₁₂) was found to show magnetic hysteresis as a single molecule at very low temperature: put it in a field, take the field away, and it keeps its direction. Such molecules are called single-molecule magnets. The difficulty is temperature: the early ones worked only at liquid-helium temperatures. In 2018 a sandwich complex of dysprosium, the ion held between two five-membered carbon rings, raised the temperature at which hysteresis is seen to 80 K, above the boiling point of liquid nitrogen (77 K) for the first time.",
                ),
                why = L10n(
                    "如果一个分子就能存一位信息，存储密度会比现在的硬盘高出许多。液氮比液氦便宜得多，也容易得到，所以越过 77 K 是一道重要的坎。镝这样的镧系离子磁矩大、方向性强，把配体排成合适的形状，就能让磁矩更难翻转：这是用化学合成去「设计」磁性。",
                    "If one molecule can hold one bit, data could be stored far more densely than on today's hard disks. Liquid nitrogen is much cheaper and easier to get than liquid helium, so passing 77 K was an important threshold. Lanthanide ions such as dysprosium have large, strongly directional moments, and arranging the ligands in the right shape makes the moment harder to flip: magnetism designed by chemical synthesis.",
                ),
                open = L10n(
                    "80 K 离室温还很远。这些分子大多怕空气和水；怎样把它们整齐地排在表面上，又怎样读写单个分子，都还没有解决。",
                    "80 K is still far from room temperature. Most of these molecules cannot stand air or water; how to line them up on a surface, and how to read and write a single one, are unsolved.",
                ),
                elements = listOf(66, 25),
                papers =
                    listOf(
                        Paper("Sessoli, Gatteschi, Caneschi, Novak", "Magnetic bistability in a metal-ion cluster", "Nature 365, 141–143", 1993, "10.1038/365141a0"),
                        Paper("Guo, Day, Chen, Tong, Mansikkamäki, Layfield", "Magnetic hysteresis up to 80 kelvin in a dysprosium metallocene single-molecule magnet", "Science 362, 1400–1403", 2018, "10.1126/science.aav0652"),
                    ),
            ),
            FrontierTopic(
                id = "lk99",
                title = L10n("LK-99：一场几周内被查清的「室温超导」", "LK-99: a claim of room-temperature superconductivity, settled within weeks"),
                tagline = L10n("全世界的实验室一起重复实验，最后发现起作用的是一种杂质。", "Laboratories around the world repeated the experiment and found that an impurity was doing the work."),
                prize = null,
                what = L10n(
                    "2023 年夏天，有研究者宣称，一种掺铜的铅磷灰石 Pb₁₀₋ₓCuₓ(PO₄)₆O（称为 LK-99）在常压、室温以上就能超导，还有样品在磁铁上半悬浮的视频。如果是真的，这会是百年一遇的发现，于是各国实验室立刻动手重复。几周之内答案就清楚了：样品里混有硫化亚铜 Cu₂S，它在一百摄氏度上下有一个结构相变，电阻会突然大幅变化，看上去像超导转变。有研究组长出了不含杂质的 LK-99 单晶：它是透明的，电阻极高，是绝缘体，没有超导。",
                    "In the summer of 2023 researchers claimed that a copper-doped lead apatite, Pb₁₀₋ₓCuₓ(PO₄)₆O, called LK-99, superconducts at ambient pressure above room temperature, with a video of a sample half floating over a magnet. If true it would have been the discovery of a century, and laboratories everywhere set about repeating it at once. Within weeks the answer was clear: the samples contained copper(I) sulfide, Cu₂S, which has a structural phase transition at around a hundred degrees Celsius where its resistance changes sharply, and that looks like a superconducting transition. One group grew single crystals of LK-99 free of the impurity: they are transparent, highly resistive insulators, with no superconductivity.",
                ),
                why = L10n(
                    "超导体电阻为零，可以无损耗地输电、做强磁体；现在的超导体都要低温或高压。这件事也是科学怎样自我纠错的一个例子：论文一公开，别人就去重复；合成固体时杂质很常见，一个漂亮的信号要先排除杂质的贡献；纯净的单晶比混着杂相的粉末更能说明问题。",
                    "A superconductor has zero resistance and could carry electricity without loss or make strong magnets; every one known needs low temperature or high pressure. The episode also shows how science corrects itself: once a claim is public, others repeat it; impurities are common when solids are made, and a striking signal must first be cleared of them; a pure single crystal tells more than a powder with other phases mixed in.",
                ),
                open = L10n(
                    "常压下的室温超导体至今没有找到。高压下的氢化物、铜氧化物和镍氧化物是目前转变温度最高的几类（见相关专题）。",
                    "No superconductor that works at room temperature and ambient pressure has been found. Hydrides under high pressure, the cuprates and the nickelates are the families with the highest transition temperatures so far (see their topics).",
                ),
                elements = listOf(82, 29, 15, 16),
                papers =
                    listOf(
                        Paper("Puphal, Akbar, Hepting, Goering, Isobe, Nugroho, Keimer", "Single crystal synthesis, structure, and magnetism of Pb10−xCux(PO4)6O", "APL Materials 11, 101128", 2023, "10.1063/5.0172755"),
                        Paper("Jain", "Superionic Phase Transition of Copper(I) Sulfide and Its Implication for Purported Superconductivity of LK-99", "The Journal of Physical Chemistry C 127, 18253–18255", 2023, "10.1021/acs.jpcc.3c05684"),
                        Paper("Zhu, Wu, Li, Luo", "First-order transition in LK-99 containing Cu2S", "Matter 6, 4401–4407", 2023, "10.1016/j.matt.2023.11.001"),
                    ),
            ),
            FrontierTopic(
                id = "protac",
                title = L10n("PROTAC：不去堵住蛋白质，而是让细胞把它拆掉", "PROTACs: do not block the protein, have the cell take it apart"),
                tagline = L10n("一个两头都能抓东西的分子，把致病蛋白拉到细胞的「回收站」跟前。", "A molecule with a grip at each end drags a disease protein up to the cell's own recycling machinery."),
                prize = null,
                what = L10n(
                    "多数药物是小分子，嵌进蛋白质的活性口袋把它堵住。可是许多致病蛋白没有合适的口袋。细胞自己有一套清除蛋白质的办法：一种叫泛素连接酶的酶给要清除的蛋白质挂上「泛素」标签，带标签的蛋白质就会被降解（这套机制的发现获 2004 年诺贝尔化学奖）。2001 年，有人设计了一种两头的分子，叫 PROTAC：一头抓住目标蛋白，另一头抓住泛素连接酶，中间用一段链连起来。第一个这样的分子 Protac-1 把目标蛋白拉到连接酶旁边，目标蛋白果然被挂上泛素并降解了。",
                    "Most drugs are small molecules that sit in the active pocket of a protein and block it. Many disease proteins, though, have no suitable pocket. The cell has its own way to clear proteins: enzymes called ubiquitin ligases tag a protein with ubiquitin, and a tagged protein is degraded (the discovery of this system won the 2004 Nobel Prize in Chemistry). In 2001 a two-ended molecule was designed, a PROTAC: one end grips the target protein, the other grips a ubiquitin ligase, with a chain between them. The first such molecule, Protac-1, brought its target next to the ligase, and the target was indeed tagged with ubiquitin and degraded.",
                ),
                why = L10n(
                    "这是换了一种思路：不要求分子堵住活性口袋，只要能抓住目标蛋白的任何一处就行，所以过去「无药可用」的蛋白质也有了办法。目标蛋白被拆掉以后，PROTAC 分子可以放出来再去抓下一个。按这个思路设计的药物已经进入治疗癌症的临床试验。",
                    "It is a different way of thinking: the molecule need not block the active pocket, only hold on to the target somewhere, so proteins once thought beyond the reach of drugs come within it. After the target is destroyed the PROTAC can be released to catch the next one. Drugs designed this way have entered clinical trials against cancers.",
                ),
                open = L10n(
                    "PROTAC 分子比一般的药大得多，不容易做成口服药，也不容易进入细胞。人体里有几百种泛素连接酶，目前用得上的只有少数几种；肿瘤也可能产生耐药。",
                    "A PROTAC is much larger than a usual drug, hard to make into a pill and slow to enter cells. The body has several hundred ubiquitin ligases, of which only a few can be used so far; tumours may also become resistant.",
                ),
                elements = listOf(7, 6, 8),
                papers = listOf(Paper("Sakamoto, Kim, Kumagai, Mercurio, Crews, Deshaies", "Protacs: Chimeric molecules that target proteins to the Skp1–Cullin–F box complex for ubiquitination and degradation", "Proceedings of the National Academy of Sciences 98, 8554–8559", 2001, "10.1073/pnas.141230798")),
            ),
            FrontierTopic(
                id = "one_electron_bond",
                title = L10n("单电子键：两个碳原子只共用一个电子", "The one-electron bond: two carbon atoms sharing a single electron"),
                tagline = L10n("课本说共价键是一对共用电子；2024 年，人们直接看到了只有一个电子的碳碳键。", "Textbooks say a covalent bond is a shared pair of electrons; in 2024 a carbon–carbon bond with only one was seen directly."),
                prize = null,
                what = L10n(
                    "共价键通常是两个原子共用一对电子。鲍林在 1931 年就提出，两个原子之间只有一个电子也可以成键；最简单的例子是氢分子离子 H₂⁺。可是在碳和碳之间，这样的键一直没有直接的实验证据。2024 年，日本的研究组选了一种分子，其中两个碳原子之间的单键被周围庞大的基团拉得特别长、特别弱。把这个分子氧化，拿走这条键上的一个电子，得到的晶体可以用 X 射线衍射测定结构：两个碳原子仍然靠剩下的那一个电子连在一起。",
                    "A covalent bond is normally a pair of electrons shared by two atoms. Linus Pauling proposed as early as 1931 that a single electron between two atoms can also make a bond; the simplest case is the hydrogen molecular ion, H₂⁺. Between two carbon atoms, however, there had been no direct experimental evidence of such a bond. In 2024 a group in Japan chose a molecule in which the single bond between two carbon atoms is stretched unusually long and weak by the bulky groups around it. Oxidising the molecule takes one electron out of that bond, and the crystals so obtained could be studied by X-ray diffraction: the two carbon atoms are still held together by the one electron that remains.",
                ),
                why = L10n(
                    "「一对电子一条键」是化学里最基本的图像之一；知道它的边界在哪里，才算真正懂得什么是化学键。单电子键很弱，很可能出现在一些反应的中间阶段，看清它有助于理解键是怎样形成和断开的。",
                    "One pair of electrons, one bond, is among the most basic pictures in chemistry; knowing where it stops is part of understanding what a chemical bond is. One-electron bonds are weak and probably appear part-way through some reactions, so seeing one clearly helps in understanding how bonds form and break.",
                ),
                open = L10n(
                    "目前只在这一类专门设计的分子里看到。别的元素之间、别的碳骨架上能不能做出稳定的单电子键，这样的键能用来做什么，还有待研究。",
                    "So far it has been seen only in molecules designed for the purpose. Whether stable one-electron bonds can be made between other elements or on other carbon frameworks, and what they might be good for, remains to be found out.",
                ),
                elements = listOf(6, 1),
                papers = listOf(Paper("Shimajiri, Kawaguchi, Suzuki, Ishigaki", "Direct evidence for a carbon–carbon one-electron σ-bond", "Nature 634, 347–351", 2024, "10.1038/s41586-024-07965-1")),
            ),
            FrontierTopic(
                id = "lithium_sulfur",
                title = L10n("锂硫电池：把不导电的硫关进碳的孔道里", "Lithium–sulphur batteries: insulating sulphur held in channels of carbon"),
                tagline = L10n("理论上能量密度可达普通锂离子电池的五倍，难处是硫不导电，中间产物还会溜走。", "In theory up to five times the energy density of ordinary lithium-ion cells; the trouble is that sulphur does not conduct and its intermediates escape."),
                prize = null,
                what = L10n(
                    "锂硫电池的正极是硫。硫是绝缘体，充放电时还会生成多硫化物——一类个头较大的阴离子，会从电极里扩散出去。2009 年，加拿大滑铁卢大学的研究组把硫填进一种导电的介孔碳的孔道里：碳骨架把硫限制在孔道内生长，给不导电的硫提供了电接触，Li⁺ 仍然能进能出。再在碳的表面接上一层聚合物，减慢多硫化物向电极外扩散，反应就进行得更完全。这样做出的正极，可逆容量最高达到 1320 mA·h/g。",
                    "The cathode of a lithium–sulphur battery is sulphur. Sulphur is an insulator, and during charge and discharge it forms polysulphides, rather large anions that diffuse out of the electrode. In 2009 a group at the University of Waterloo in Canada filled the channels of a conductive mesoporous carbon with sulphur: the carbon framework confines the sulphur as it grows inside the channels and gives the insulating sulphur its electrical contact, while Li⁺ can still get in and out. A polymer put on the carbon surface then slows the diffusion of the polysulphides out of the electrode, so that the reaction goes further towards completion. Cathodes made this way reached reversible capacities of up to 1,320 mA h g⁻¹.",
                ),
                why = L10n(
                    "按论文的说法，锂硫电池已经被研究了二十多年，因为它有望达到很高的质量比容量，理论能量密度最高可以是常规锂离子电池的五倍。这种把活性物质装进有序导电骨架的组装办法简单，也能推广到许多别的电极材料上。",
                    "In the paper's words, the lithium–sulphur battery had been under intense scrutiny for over two decades because it offers the possibility of high capacity for its weight and of theoretical energy densities up to a factor of five beyond conventional lithium-ion systems. Packing the active material into an ordered conducting framework is simple to do and can be extended to many other electrode materials.",
                ),
                open = L10n(
                    "孔道为什么能留住多硫化物（扩散受阻，加上碳的吸附），作者自己说的是「推测」。这是 2009 年的结果；此后的进展不在这篇论文里，这里不写。",
                    "Why the channels hold the polysulphides back (hindered diffusion, together with sorption on the carbon) is, in the authors' own word, something they speculate. This is a result of 2009; what has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(16, 3, 6),
                papers = listOf(Paper("Ji, Lee, Nazar", "A highly ordered nanostructured carbon–sulphur cathode for lithium–sulphur batteries", "Nature Materials 8, 500–506", 2009, "10.1038/nmat2460")),
            ),
            FrontierTopic(
                id = "semaglutide",
                title = L10n("司美格鲁肽：让一个多肽药一周只打一针", "Semaglutide: a peptide drug made to last a week"),
                tagline = L10n("给多肽接上一条脂肪酸链，让它搭着血液里的白蛋白慢慢走。", "A fatty acid chain on the peptide lets it ride on the albumin in the blood."),
                prize = null,
                what = L10n(
                    "利拉鲁肽是一种接了脂肪酸链的 GLP-1（胰高血糖素样肽-1）类似物，进入体内后会和血清白蛋白结合，获批用于治疗糖尿病和肥胖，每天注射一次。诺和诺德公司的研究组想把它改成一周一次，办法是提高分子对白蛋白的亲和力，并让它完全不被代谢降解。他们发现关键在两处：脂肪酸那一段，以及把它连到 GLP-1 上的连接方式。最后选中的分子就是司美格鲁肽：和人的 GLP-1 相比换了两个氨基酸（第 8 位换成 Aib，第 34 位换成精氨酸），并在第 26 位的赖氨酸上接了侧链。",
                    "Liraglutide is a GLP-1 (glucagon-like peptide-1) analogue carrying a fatty acid chain; in the body it binds to serum albumin, and it is approved for the treatment of diabetes and of obesity, injected once a day. A group at Novo Nordisk set out to turn it into a once-weekly drug by raising the molecule's affinity for albumin and making it fully stable against metabolic degradation. Two things turned out to be key: the fatty acid part, and the chemistry that links it to GLP-1. The molecule chosen in the end is semaglutide: compared with human GLP-1 it has two amino acids replaced (Aib at position 8, arginine at position 34) and carries its side chain on the lysine at position 26.",
                ),
                why = L10n(
                    "司美格鲁肽和 GLP-1 受体的亲和力（0.38 nM）降到了利拉鲁肽的三分之一左右，对白蛋白的亲和力却提高了。在小型猪身上，静脉注射后它的血浆半衰期是 46.1 小时，皮下注射后的平均滞留时间是 63.6 小时。和靶点结合得没那么紧了，在体内停留的时间却长得多。",
                    "Semaglutide's affinity for the GLP-1 receptor (0.38 nM) is about three times lower than liraglutide's, while its affinity for albumin is higher. In mini-pigs its plasma half-life was 46.1 hours after intravenous dosing and its mean residence time 63.6 hours after dosing under the skin. It grips its target less tightly and yet stays in the body far longer.",
                ),
                open = L10n(
                    "论文发表时（2015 年），司美格鲁肽正在做三期临床试验。它后来的临床结果不在这篇论文里，这里不写。",
                    "When the paper appeared, in 2015, semaglutide was in phase 3 clinical testing. Its later clinical results are not in this paper and are not told here.",
                ),
                elements = listOf(7, 6, 8),
                papers =
                    listOf(
                        Paper(
                            "Lau, Bloch, Schäffer, Pettersson, Spetzler, Kofoed, Madsen, Knudsen, McGuire, Steensgaard, Strauss, Gram, Knudsen, Nielsen, Thygesen, Reedtz-Runge, Kruse",
                            "Discovery of the Once-Weekly Glucagon-Like Peptide-1 (GLP-1) Analogue Semaglutide", "Journal of Medicinal Chemistry 58, 7370–7380", 2015, "10.1021/acs.jmedchem.5b00726",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "malleable_networks",
                title = L10n("可重塑的交联塑料：像玻璃一样能烧软了再加工", "Malleable cross-linked plastics: worked and welded like glass"),
                tagline = L10n("交联网络里的键互相交换位置，材料不溶解，却可以加热重新塑形。", "The bonds of the network swap places: the material does not dissolve, yet it can be reshaped when heated."),
                prize = null,
                what = L10n(
                    "永久交联的材料力学性能出色、耐溶剂，但一旦做成就不能再加工、再塑形。没有交联的聚合物，或者交联可以解开的聚合物，能加工，却会被溶剂溶解。2011 年，巴黎的一个研究组设计了一种环氧树脂网络：它靠交换反应改变网络的连接方式，而不发生解聚。结果这种材料既不溶解，又可以加工。",
                    "Permanently cross-linked materials have outstanding mechanical properties and resist solvents, but once made they cannot be processed or reshaped. Polymers without cross-links, or with cross-links that can come apart, can be processed, but they dissolve. In 2011 a group in Paris designed epoxy networks that rearrange the way they are connected by exchange reactions, without depolymerising. The result is insoluble and processable at once.",
                ),
                why = L10n(
                    "一般的有机物和聚合物，黏度在玻璃化转变附近会突然变化；这种网络的黏度却像石英玻璃那样随温度平缓地变化。所以它可以像玻璃一样，局部加热后锻打、焊接，不用模具就做出复杂的物件。",
                    "The viscosity of ordinary organic compounds and polymers changes abruptly near the glass transition; the viscosity of these networks changes gradually with temperature, as that of vitreous silica does. Like silica, therefore, the material can be wrought and welded by local heating into complex objects without moulds.",
                ),
                open = L10n(
                    "作者说这个想法容易放大生产，也能推广到别的化学反应上。这是 2011 年的说法；后来做到了哪一步不在这篇论文里，这里不写。",
                    "The authors say the concept can readily be scaled up and generalised to other chemistries. That was said in 2011; how far it has been taken since is not in this paper and is not told here.",
                ),
                elements = listOf(6, 8),
                papers = listOf(Paper("Montarnal, Capelot, Tournilhac, Leibler", "Silica-Like Malleable Materials from Permanent Organic Networks", "Science 334, 965–968", 2011, "10.1126/science.1212648")),
            ),
            FrontierTopic(
                id = "radioligand",
                title = L10n("放射性配体疗法：把放射性原子挂在认得肿瘤的分子上", "Radioligand therapy: a radioactive atom on a molecule that knows the tumour"),
                tagline = L10n("先用镓-68 的显像剂确认肿瘤带有靶点，再用镥-177 或锕-225 去治疗。", "Gallium-68 first shows that the tumour carries the target; lutetium-177 or actinium-225 then treats it."),
                prize = null,
                what = L10n(
                    "PSMA（前列腺特异性膜抗原）是前列腺癌的一个靶点，PSMA-617 是针对它的一种配体，可以带上放射性的金属原子。治疗之前，先用带镓-68 的 PSMA-11 做 PET/CT 扫描，确认肿瘤是 PSMA 阳性的；然后给病人用带镥-177 的 PSMA-617。2021 年发表的一项临床试验把 831 名已经接受过多种治疗的转移性去势抵抗性前列腺癌患者按 2 : 1 随机分成两组：一组在标准治疗之外加用 ¹⁷⁷Lu-PSMA-617（每 6 周一次，共 4 到 6 次），另一组只接受标准治疗。",
                    "PSMA (prostate-specific membrane antigen) is a target in prostate cancer, and PSMA-617 is a ligand for it that can carry a radioactive metal atom. Before treatment, a PET/CT scan with gallium-68-labelled PSMA-11 confirms that the tumour is PSMA-positive; the patient is then given PSMA-617 carrying lutetium-177. A clinical trial published in 2021 randomly assigned 831 patients with metastatic castration-resistant prostate cancer, all treated several times before, in a 2 : 1 ratio: one group received ¹⁷⁷Lu-PSMA-617 (every 6 weeks, four to six times) on top of standard care, the other standard care alone.",
                ),
                why = L10n(
                    "加用 ¹⁷⁷Lu-PSMA-617 的一组，影像学无进展生存期的中位数是 8.7 个月，对照组是 3.4 个月；总生存期的中位数是 15.3 个月，对照组是 11.3 个月。3 级及以上不良事件的发生率更高（52.7% 对 38.0%），但生活质量没有受到不利影响。",
                    "In the group given ¹⁷⁷Lu-PSMA-617, median imaging-based progression-free survival was 8.7 months against 3.4 months in the control group, and median overall survival 15.3 months against 11.3. Adverse events of grade 3 or above were more frequent (52.7% against 38.0%), but quality of life was not adversely affected.",
                ),
                open = L10n(
                    "把镥-177 换成放出 α 粒子的锕-225，是另一条路。2016 年的一篇报告讲了最早接受 ²²⁵Ac-PSMA-617 治疗的病人里病情很棘手的两位：两人的前列腺特异性抗原都降到了测不出的水平，影像上完全缓解，没有明显的血液毒性，口干是唯一值得一提的副作用。作者自己说，这种疗法「仍是实验性的」，那一组病例当时还在进行中。",
                    "Replacing lutetium-177 with actinium-225, which emits α particles, is another route. A report of 2016 describes two patients in highly challenging situations among the first to be treated with ²²⁵Ac-PSMA-617: in both, prostate-specific antigen fell below the measurable level and imaging showed a complete response, with no relevant haematological toxicity and a dry mouth as the only side effect worth mentioning. In the authors' own words the therapy was still experimental, and their case series was still going on.",
                ),
                elements = listOf(71, 89, 31),
                papers =
                    listOf(
                        Paper(
                            "Sartor, de Bono, Chi, Fizazi, Herrmann, Rahbar, Tagawa, Nordquist, Vaishampayan, El-Haddad, Park, Beer, Armour, Pérez-Contreras, DeSilvio, Kpamegan, Gericke, Messmann, Morris, Krause",
                            "Lutetium-177–PSMA-617 for Metastatic Castration-Resistant Prostate Cancer", "New England Journal of Medicine 385, 1091–1103", 2021, "10.1056/NEJMoa2107322",
                        ),
                        Paper(
                            "Kratochwil, Bruchertseifer, Giesel, Weis, Verburg, Mottaghy, Kopka, Apostolidis, Haberkorn, Morgenstern",
                            "²²⁵Ac-PSMA-617 for PSMA-Targeted α-Radiation Therapy of Metastatic Castration-Resistant Prostate Cancer", "Journal of Nuclear Medicine 57, 1941–1944", 2016, "10.2967/jnumed.116.178673",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "neodymium_magnet",
                title = L10n("钕铁硼磁体：钕、铁加一点硼", "Neodymium magnets: neodymium, iron and a little boron"),
                tagline = L10n("1984 年报道时，用它做出的永磁体磁能积创了纪录。", "When it was reported in 1984, permanent magnets made from it had a record energy product."),
                prize = null,
                what = L10n(
                    "1984 年，研究者报道了一种由钕、铁和少量硼（质量分数约 1%）组成的新化合物。它是四方结构，晶格常数 a = 0.880 nm、c = 1.221 nm，近似组成是 12%（原子分数）的钕、6% 的硼，其余是铁。它的磁性很突出：饱和磁化强度 1.35 T，各向异性常数约 3.5 MJ/m³，居里温度 585 K，比铁和轻稀土的二元化合物高得多。",
                    "In 1984 a new compound of neodymium, iron and a small quantity of boron (about 1% by weight) was reported. It has a tetragonal structure with lattice constants a = 0.880 nm and c = 1.221 nm, and its approximate composition is 12 atom % neodymium, 6 atom % boron and the rest iron. Its magnetic properties are remarkable: a saturation magnetisation of 1.35 T, an anisotropy constant of about 3.5 MJ/m³ and a Curie temperature of 585 K, much higher than those of the binary compounds of iron with the light rare earths.",
                ),
                why = L10n(
                    "用这种化合物做出的烧结永磁体，磁能积创了当时的纪录。组成为 Nd₁₅B₈Fe₇₇ 的典型样品：剩磁 1.23 T，最大磁能积 290 kJ/m³，密度 7.4 g/cm³。",
                    "Sintered permanent magnets based on the compound had a record high energy product. A typical specimen of composition Nd₁₅B₈Fe₇₇ had a remanence of 1.23 T, a maximum energy product of 290 kJ/m³ and a density of 7.4 g/cm³.",
                ),
                open = L10n(
                    "论文列出的数据里有一项是剩磁的温度系数：−1260 ppm/K，也就是温度每升高 1 K，剩磁下降约 0.126%。这是 1984 年的数据；之后的改进不在这篇论文里，这里不写。",
                    "Among the figures the paper lists is the temperature coefficient of the remanence: −1260 ppm/K, that is, the remanence falls by about 0.126% for each kelvin of warming. These are figures of 1984; later improvements are not in this paper and are not told here.",
                ),
                elements = listOf(60, 26, 5),
                papers = listOf(Paper("Sagawa, Fujimura, Togawa, Yamamoto, Matsuura", "New material for permanent magnets on a base of Nd and Fe (invited)", "Journal of Applied Physics 55, 2083–2087", 1984, "10.1063/1.333572")),
            ),
            FrontierTopic(
                id = "bismuth_decay",
                title = L10n("铋-209：「最重的稳定同位素」其实在衰变", "Bismuth-209: the 'heaviest stable isotope' does decay"),
                tagline = L10n("半衰期 1.9×10¹⁹ 年，2003 年才被确凿地测到。", "A half-life of 1.9×10¹⁹ years, detected beyond doubt only in 2003."),
                prize = null,
                what = L10n(
                    "铋在自然界只有一种同位素，铋-209，通常被看作最重的稳定同位素。其实它和自然界里大多数寿命极长的重核一样，对 α 衰变来说只是亚稳的。只是它的核结构使衰变的概率极低，放出的 α 粒子能量又低、难以探测，所以一直观察不到；早先专门用核乳胶去记录的实验都失败了。2003 年，法国的研究者用锗酸铋晶体做探测器（一种闪烁辐射热计），冷却到 20 mK，确凿地探测到了铋-209 的 α 衰变。",
                    "Bismuth has only one isotope in nature, bismuth-209, commonly regarded as the heaviest stable isotope. Like most other heavy nuclei that are abundant in nature and exceptionally long-lived, it is in fact only metastable with respect to α decay. Its nuclear structure makes the decay extremely improbable and the α particles low in energy and hard to detect, so the decay escaped observation; earlier experiments dedicated to recording it in nuclear emulsions failed. In 2003 researchers in France used detectors of bismuth germanate (scintillating bolometers) cooled to 20 mK and detected the α decay of bismuth-209 unambiguously.",
                ),
                why = L10n(
                    "测得每次衰变放出的能量是 3137 keV，半衰期是 (1.9 ± 0.2)×10¹⁹ 年，都和预期值一致。",
                    "The energy released in each decay was measured as 3,137 keV and the half-life as (1.9 ± 0.2)×10¹⁹ years, both in agreement with the expected values.",
                ),
                open = L10n(
                    "论文说，在 100 mK 以下工作的这类探测器效率和灵敏度更高，可以选用的靶材料也很多。别的极慢的衰变能不能这样测出来，摘要没有说。",
                    "The paper says that detectors of this kind, working below 100 mK, offer better efficiency and sensitivity and a broad choice of target materials. Whether other extremely slow decays can be measured this way the abstract does not say.",
                ),
                elements = listOf(83),
                papers = listOf(Paper("de Marcillac, Coron, Dambier, Leblanc, Moalic", "Experimental detection of α-particles from the radioactive decay of natural bismuth", "Nature 422, 876–878", 2003, "10.1038/nature01541")),
            ),
            FrontierTopic(
                id = "helium_compound",
                title = L10n("氦的化合物：高压下的 Na₂He", "A compound of helium: Na₂He under pressure"),
                tagline = L10n("公认没有化学活性的氦，在 113 GPa 以上和钠形成了稳定的化合物。", "Helium, held to be chemically inert, forms a stable compound with sodium above 113 GPa."),
                prize = null,
                what = L10n(
                    "氦一般被认为没有化学活性：它的闭壳层电子构型极其稳定，电子亲和能为零，电离能没有哪种元素比得上。除了少数几种包合物，没有已知的热力学稳定的氦化合物。2017 年，一个国际团队先用从头计算的进化算法 USPEX，再在金刚石对顶砧里做高压合成，发现了氦和钠的一种热力学稳定的化合物 Na₂He：它是萤石型结构，在 113 GPa 以上稳定。",
                    "Helium is generally understood to be chemically inert: its closed-shell electron configuration is extremely stable, its electron affinity is zero and its ionisation potential is unsurpassed. Apart from a few inclusion compounds, no thermodynamically stable compound of helium was known. In 2017 an international team, using first the ab initio evolutionary algorithm USPEX and then high-pressure synthesis in a diamond anvil cell, discovered a thermodynamically stable compound of helium and sodium, Na₂He, with a fluorite-type structure, stable above 113 GPa.",
                ),
                why = L10n(
                    "氦原子的存在使电子强烈地局域化，这种材料因此是绝缘体。它是一种「电子化合物」（electride）：成对的电子待在晶格的间隙里，在空的 Na₈ 立方体中形成八中心二电子键。",
                    "The presence of the helium atoms localises electrons strongly, which makes the material an insulator. It is an electride: pairs of electrons sit in the interstices of the lattice and form eight-centre two-electron bonds inside empty Na₈ cubes.",
                ),
                open = L10n(
                    "论文还预言，Na₂HeO 会以类似的结构存在，所需的压强低得多：15 GPa 以上。",
                    "The paper also predicts that Na₂HeO exists with a similar structure at a much lower pressure: above 15 GPa.",
                ),
                elements = listOf(2, 11),
                papers =
                    listOf(
                        Paper(
                            "Dong, Oganov, Goncharov, Stavrou, Lobanov, Saleh, Qian, Zhu, Gatti, Deringer, Dronskowski, Zhou, Prakapenka, Konôpková, Popov, Boldyrev, Wang",
                            "A stable compound of helium and sodium at high pressure", "Nature Chemistry 9, 440–445", 2017, "10.1038/nchem.2716",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "mercury_relativity",
                title = L10n("汞为什么熔点这么低：相对论", "Why mercury melts so low: relativity"),
                tagline = L10n("模拟表明，相对论效应把汞的熔点降低了 105 K。", "Simulations show that relativistic effects lower the melting point of mercury by 105 K."),
                prize = null,
                what = L10n(
                    "汞的熔点为什么这么低，论文称之为一个「老问题」。2013 年，研究者用蒙特卡罗方法模拟了大块的汞；模拟用的 diatomic-in-molecule 方法，来自对 Hg₂ 基态和激发态的精确相对论计算。",
                    "Why mercury melts at so low a temperature is, the paper says, an old problem. In 2013 researchers simulated bulk mercury by the Monte Carlo method, using the diatomic-in-molecule method derived from accurate relativistic calculations of the ground and excited states of Hg₂.",
                ),
                why = L10n(
                    "结果是：相对论效应使大块汞的熔点降低了 105 K。",
                    "The result: relativistic effects lower the melting temperature of bulk mercury by 105 K.",
                ),
                open = L10n(
                    "这是模拟给出的证据（论文题目用的词就是「证据」）。摘要没有给出模拟得到的熔点数值，这里也不写。",
                    "This is evidence from simulation (the paper's own title says \"evidence\"). The abstract does not give the melting point the simulations arrive at, and it is not given here.",
                ),
                elements = listOf(80),
                papers = listOf(Paper("Calvo, Pahl, Wormit, Schwerdtfeger", "Evidence for Low-Temperature Melting of Mercury owing to Relativity", "Angewandte Chemie International Edition 52, 7583–7585", 2013, "10.1002/anie.201302742")),
            ),
            FrontierTopic(
                id = "einsteinium",
                title = L10n("锿：用不到 200 纳克做的化学", "Einsteinium: chemistry with less than 200 nanograms"),
                tagline = L10n("锿是目前能造出足够的量来做常规宏观研究的最重的元素。", "Einsteinium is the heaviest element that can now be made in amounts large enough for classical macroscale studies."),
                prize = null,
                what = L10n(
                    "超钚元素（原子序数 95–103）位于周期表的边缘。用来预测过渡金属、主族元素和镧系元素性质的那些规律，对它们不那么适用；它们又稀少、有放射性，很难研究。2021 年，劳伦斯伯克利国家实验室等单位的研究者用不到 200 纳克的锿-254（半衰期 275.7 天），让它和一种含羟基吡啶酮的有机螯合配体形成配合物，用 X 射线吸收谱测定了锿的 L₃ 吸收边的能量和一个键长。",
                    "The transplutonium elements (atomic numbers 95–103) lie at the edge of the periodic table. The patterns used to predict the behaviour of transition metals, main-group elements and lanthanides apply less well to them, and their scarcity and radioactivity make them hard to study. In 2021 researchers at Lawrence Berkeley National Laboratory and other institutions took less than 200 nanograms of einsteinium-254 (half-life 275.7 days), made a coordination complex of it with an organic hydroxypyridinone-based chelating ligand, and used X-ray absorption spectroscopy to determine the energy of einsteinium's L₃ edge and one bond distance.",
                ),
                why = L10n(
                    "发光测量显示，Es³⁺ 的发光可以由配体来敏化（「天线」效应）；形成配合物后，发光向短波方向移动，这在原子序数更低的锕系元素里没有见过。作者认为，这说明锿处在一种中间的自旋-轨道耦合方式里，其中 j-j 耦合压过了罗素-桑德斯耦合。",
                    "Photophysical measurements show antenna sensitisation of the luminescence of Es³⁺, and a shift to shorter wavelengths on complexation that had not been seen in actinides of lower atomic number. The authors take this to indicate an intermediate spin–orbit coupling scheme in which j-j coupling prevails over Russell–Saunders coupling.",
                ),
                open = L10n(
                    "作者说，这些结果连同以前对锕系配合物的研究表明，还需要继续研究锕系元素的反常行为，尤其是那些稀少而寿命短的。",
                    "The authors say that these results, together with earlier studies of actinide complexes, show the need to go on studying the unusual behaviour of the actinides, especially the scarce and short-lived ones.",
                ),
                elements = listOf(99),
                papers =
                    listOf(
                        Paper(
                            "Carter, Shield, Smith, Jones, Wacker, Arnedo-Sanchez, Mattox, Moreau, Knope, Kozimor, Booth, Abergel",
                            "Structural and spectroscopic characterization of an einsteinium complex", "Nature 590, 85–88", 2021, "10.1038/s41586-020-03179-3",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "silicon_anode",
                title = L10n("硅负极：容量是石墨的十倍以上，却会把自己胀碎", "Silicon anodes: more than ten times graphite's capacity, but they shatter"),
                tagline = L10n("把硅做成纳米线，它就能承受嵌锂时的巨大形变。", "Made into nanowires, silicon can take the huge strain of lithium going in."),
                prize = null,
                what = L10n(
                    "硅是很有吸引力的锂电池负极材料：放电电位低，理论容量是已知材料里最高的（4200 mA·h/g），是现有石墨负极的十倍以上。但硅在嵌入和脱出锂时体积变化达 400%，会粉化，容量随之衰减，所以用处有限。2008 年发表的一项工作把硅做成纳米线电极：纳米线能承受很大的应变而不粉化，电接触和导电良好，锂嵌入的路程也短。",
                    "Silicon is an attractive anode material for lithium batteries: its discharge potential is low and its theoretical charge capacity is the highest known (4,200 mA h g⁻¹), more than ten times that of existing graphite anodes. But silicon changes its volume by 400% as lithium goes in and out, which pulverises it and makes the capacity fade, so its use has been limited. Work published in 2008 made the electrode out of silicon nanowires: they accommodate large strain without pulverising, keep good electrical contact and conduction, and give lithium only a short distance to travel.",
                ),
                why = L10n(
                    "这种电极达到了硅负极的理论容量，放电容量保持在这个最大值的 75% 左右，循环中几乎不衰减。论文开头说，便携电子设备、电动汽车和植入式医疗器械都需要容量更高、循环寿命更长的可充电锂电池。",
                    "The electrodes reached the theoretical charge capacity of silicon and kept a discharge capacity close to 75% of that maximum, with little fading during cycling. The paper opens by saying that portable electronics, electric vehicles and implantable medical devices all need rechargeable lithium batteries with higher capacity and longer cycle life.",
                ),
                open = L10n(
                    "这是 2008 年的实验室结果，摘要没有说循环了多少次。之后的进展不在这篇论文里，这里不写。",
                    "This is a laboratory result of 2008, and the abstract does not say how many cycles were run. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(14, 3),
                papers = listOf(Paper("Chan, Peng, Liu, McIlwrath, Zhang, Huggins, Cui", "High-performance lithium battery anodes using silicon nanowires", "Nature Nanotechnology 3, 31–35", 2008, "10.1038/nnano.2007.411")),
            ),
            FrontierTopic(
                id = "arsenic_leukemia",
                title = L10n("三氧化二砷治白血病：15 个复发的病人，14 个完全缓解", "Arsenic trioxide against leukaemia: 14 of 15 relapsed patients in complete remission"),
                tagline = L10n("一种含砷的化合物，静脉给药，用在维甲酸和化疗都不再起效的病人身上。", "A compound of arsenic, given into a vein to patients for whom retinoic acid and chemotherapy no longer work."),
                prize = null,
                what = L10n(
                    "急性早幼粒细胞白血病（APL）的病人，可以用全反式维甲酸（ATRA）诱导、再用化疗维持，达到完全缓解，但有人会复发。1997 年发表的一项研究评估了三氧化二砷（As₂O₃）对 15 名这样复发的病人的疗效：每天静脉给药 10 毫克。单用三氧化二砷的 10 人里有 9 人达到临床完全缓解；另外 5 人合用了小剂量化疗药或 ATRA，也都达到完全缓解。",
                    "Patients with acute promyelocytic leukaemia (APL) can reach complete remission with all-trans retinoic acid (ATRA) followed by chemotherapy, but some relapse. A study published in 1997 evaluated arsenic trioxide (As₂O₃) in 15 such relapsed patients, given into a vein at 10 mg a day. Nine of the ten treated with arsenic trioxide alone reached clinical complete remission, and so did the other five, who also received low-dose chemotherapy drugs or ATRA.",
                ),
                why = L10n(
                    "治疗期间没有出现骨髓抑制，副作用有限。研究者还在 8 名病人身上跟踪了砷的去向：血浆里的砷达到 5.54–7.30 μmol/L 的峰值后很快被清除，连续给药不改变这一规律；每天从尿里排出的砷约占当天剂量的 1%–8%；头发和指甲里的砷含量升高，停药后下降。论文的结论是：对 ATRA 和常规化疗都无效的 APL 病人，三氧化二砷是一种有效而且相对安全的药。",
                    "There was no bone-marrow depression during treatment and only limited side effects. In eight patients the researchers also followed where the arsenic went: plasma arsenic peaked at 5.54–7.30 μmol/L and was then rapidly eliminated, and continued dosing did not change this; the urine carried away about 1% to 8% of the day's dose each day; arsenic in hair and nails rose, and fell again after the drug was stopped. The paper concludes that arsenic trioxide is an effective and relatively safe drug for APL patients who no longer respond to ATRA and conventional chemotherapy.",
                ),
                open = L10n(
                    "这是 15 名病人的结果，摘要里没有提到对照组，也没有说缓解能维持多久。三氧化二砷剧毒，这里说的是医院里由医生静脉给药。之后的进展不在这篇论文里，这里不写。",
                    "These are the results for 15 patients; the abstract mentions no control group and does not say how long the remissions lasted. Arsenic trioxide is highly toxic: this is a drug given into a vein by doctors in a hospital. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(33),
                papers =
                    listOf(
                        Paper(
                            "Shen, Chen, Ni, Li, Xiong, Qiu, Zhu, Tang, Sun, Yang, Chen, Zhou, Fang, Wang, Ma, Zhang, Zhang, Chen, Chen, Wang",
                            "Use of Arsenic Trioxide (As₂O₃) in the Treatment of Acute Promyelocytic Leukemia (APL): II. Clinical Efficacy and Pharmacokinetics in Relapsed Patients", "Blood 89, 3354–3360", 1997, "10.1182/blood.V89.9.3354",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "zirconium_mof",
                title = L10n("锆基 MOF：500 ℃ 以上才分解的多孔晶体", "Zirconium MOFs: porous crystals that hold up to more than 500 °C"),
                tagline = L10n("强的 Zr–O 键，加上一个能可逆重排的 Zr₆ 簇。", "Strong Zr–O bonds, and a Zr₆ cluster that can rearrange and come back."),
                prize = null,
                what = L10n(
                    "多孔晶体是石油化工、催化、气体储存和选择性分离里的重要材料，但沸石这类氧化物材料的孔比较小，一般只有中等大小的分子那么大。金属有机框架（MOF）在这一点上是个突破。新的 MOF 出现得越来越快，可是新的、稳定的无机结构单元很少见。2008 年发表的一项工作报道了一种新的锆基无机结构单元，用它能合成比表面积很高、稳定性前所未有的 MOF。",
                    "Porous crystals are strategic materials in petrochemistry, catalysis, gas storage and selective separation, but zeolites and similar oxide materials have rather small pores, typically the size of medium-sized molecules. Metal–organic frameworks (MOFs) were a breakthrough here. New MOFs appear at an increasing pace, yet new, stable inorganic building bricks are rare. A paper of 2008 presented a new zirconium-based inorganic building brick that allows MOFs of very high surface area and unprecedented stability to be made.",
                ),
                why = L10n(
                    "论文说，大多数 MOF 的热稳定性、化学稳定性和机械稳定性都弱，这大概是限制它们大规模工业应用的最重要的一点。这种锆基 MOF 的分解温度在 500 ℃ 以上，能耐受大多数化学品，受到 10 吨/平方厘米的外压之后仍然是晶体。稳定性来自两点：Zr–O 键强；里面的 Zr₆ 簇在失去或加上 μ₃-OH 基团时能可逆地重排，而连接它的羧酸根不变。",
                    "The paper says that the weak thermal, chemical and mechanical stability of most MOFs is probably the most important property limiting their use on a large industrial scale. These zirconium MOFs decompose only above 500 °C, resist most chemicals and stay crystalline after 10 tons/cm² of external pressure. The stability rests on two things: strong Zr–O bonds, and an inner Zr₆ cluster that rearranges reversibly when μ₃-OH groups are removed or added, with no change in the carboxylates that connect it.",
                ),
                open = L10n(
                    "摘要说这类材料具备工业应用所需的强度，但没有给出具体的应用。之后的进展不在这篇论文里，这里不写。",
                    "The abstract says these materials have the toughness needed for industrial applications, but names no application. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(40),
                papers =
                    listOf(
                        Paper(
                            "Cavka, Jakobsen, Olsbye, Guillou, Lamberti, Bordiga, Lillerud",
                            "A New Zirconium Inorganic Building Brick Forming Metal Organic Frameworks with Exceptional Stability", "Journal of the American Chemical Society 130, 13850–13851", 2008, "10.1021/ja8057953",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "krypton_dating",
                title = L10n("氪-81 测年：给十二万年前的南极冰定年龄", "Krypton-81 dating: putting an age on 120,000-year-old Antarctic ice"),
                tagline = L10n("从 4 份各约 350 公斤的冰样的气泡里提取氪，用原子阱痕量分析来测。", "Krypton is drawn from the air bubbles in four ice samples of about 350 kg each and measured by Atom Trap Trace Analysis."),
                prize = null,
                what = L10n(
                    "极地的冰不断堆积，连同封在里面的空气，记录了地球过去的气候和大气成分。露出地表的冰是容易取到的古老冰样，但很难可靠地定年。2014 年发表的一项工作用氪-81 的放射性给古老的极地冰定了年龄：研究者从南极麦克默多干谷泰勒冰川的四块各约 350 公斤的冰样的气泡里提取氪，用原子阱痕量分析（ATTA）测定。得到的年龄和地层学方法独立估计的年龄相符，平均绝对偏差是 6 ± 2.5 千年。",
                    "Polar ice keeps accumulating and, with the air trapped in it, records Earth's past climate and atmosphere. Ice that crops out at the surface is an accessible archive of old ice but is hard to date reliably. A paper of 2014 dated ancient polar ice by the radioactivity of krypton-81: krypton was extracted from the air bubbles in four ice samples of about 350 kg each from Taylor Glacier in the McMurdo Dry Valleys, Antarctica, and measured by Atom Trap Trace Analysis (ATTA). The ages agree with independent estimates from stratigraphic dating, with a mean absolute offset of 6 ± 2.5 thousand years.",
                ),
                why = L10n(
                    "论文说，这种方法可以准确测定最老到 150 万年的冰。研究者用氪-85 和氩-39 的分析确认样品没有混入现代空气，又用含气量的测量确认冰里的气体没有丢失。他们发现，泰勒冰川靠近表面的地方有大量上一个间冰期（距今 13 万到 11.5 万年）的冰。",
                    "The paper says the technique allows accurate dating of ice up to 1.5 million years old. Analyses of krypton-85 and argon-39 showed that the samples were free of modern air, and measurements of air content showed that the ice had not lost gas. Ice from the previous interglacial period (130,000 to 115,000 years ago) turned out to be abundant near the surface of Taylor Glacier.",
                ),
                open = L10n(
                    "论文说，眼下一次氪-81 分析需要 40–80 公斤冰；随着所需的样品量继续减少，给冰芯定年是将来可能做到的事。",
                    "For now, the paper says, one krypton-81 analysis needs 40–80 kg of ice; as the sample needed keeps shrinking, dating ice cores is a future possibility.",
                ),
                elements = listOf(36),
                papers =
                    listOf(
                        Paper(
                            "Buizert, Baggenstos, Jiang, Purtschert, Petrenko, Lu, Müller, Kuhl, Lee, Severinghaus, Brook",
                            "Radiometric ⁸¹Kr dating identifies 120,000-year-old ice at Taylor Glacier, Antarctica", "Proceedings of the National Academy of Sciences 111, 6876–6881", 2014, "10.1073/pnas.1320329111",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "xenon_mri",
                title = L10n("超极化氙-129：让磁共振看见肺里的气体", "Hyperpolarised xenon-129: letting MRI see the gas in the lungs"),
                tagline = L10n("用激光把氙原子核的磁化强度提高到约十万倍。", "Laser light raises the magnetisation of xenon nuclei about a hundred thousand times."),
                prize = null,
                what = L10n(
                    "磁共振成像（MRI）靠的是组织里水分子的质子发出的信号。可是在一些生物环境里质子很难成像，尤其是肺，以及脑里那样的脂双层膜。1994 年发表的一项工作表明，用激光光泵和自旋交换把氙-129 原子核的自旋极化提高之后，氙气就可以用来做高分辨率的 MRI。这样得到的「超极化」氙-129，磁化强度增强到约 10⁵ 倍。",
                    "Magnetic resonance imaging (MRI) relies on the signal from the protons of water molecules in tissue. But protons are hard to image in some biological environments, notably the lungs and lipid bilayer membranes such as those in the brain. A paper of 1994 showed that xenon-129 gas can be used for high-resolution MRI once the nuclear-spin polarisation of its atoms is raised by laser optical pumping and spin exchange. In this 'hyperpolarised' xenon-129 the magnetisation is enhanced by a factor of about 10⁵.",
                ),
                why = L10n(
                    "研究者把超极化的氙-129 送进小鼠的肺，得到了肺里气体空间的图像，速度和分辨率都好于质子 MRI 或发射断层成像。论文说，氙是一种安全的全身麻醉剂，会迅速而安全地从肺进入血液，再到其他组织，在脂质和蛋白质成分里富集，所以循环系统、脑和其他重要器官的图像也可以得到；氙-129 的磁学行为对周围环境很敏感，又和水里的质子不同，应该能带来不一样的组织对比。",
                    "Introduced into mouse lungs, hyperpolarised xenon-129 gave images of the lung gas space with a speed and resolution better than proton MRI or emission tomography. The paper notes that xenon, a safe general anaesthetic, passes rapidly and safely from the lungs to the blood and on to other tissues, where it concentrates in lipid and protein components, so images of the circulatory system, the brain and other vital organs can also be obtained; and because the magnetic behaviour of xenon-129 is very sensitive to its surroundings and differs from that of the protons in water, it should give distinct tissue contrast.",
                ),
                open = L10n(
                    "这篇论文里拍到的是小鼠的肺；血液、脑和其他器官的成像，在摘要里是展望。之后的进展不在这篇论文里，这里不写。",
                    "What this paper imaged was the lungs of mice; imaging of blood, brain and other organs is an outlook in the abstract. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(54),
                papers =
                    listOf(
                        Paper(
                            "Albert, Cates, Driehuys, Happer, Saam, Springer, Wishnia",
                            "Biological magnetic resonance imaging using laser-polarized ¹²⁹Xe", "Nature 370, 199–201", 1994, "10.1038/370199a0",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "phase_change_memory",
                title = L10n("相变存储材料：锗锑碲合金在晶态和非晶态之间来回切换", "Phase-change materials: a Ge–Sb–Te alloy that switches between crystalline and amorphous"),
                tagline = L10n("DVD-RAM 用的 Ge₂Sb₂Te₅，能反复切换一千万次以上。", "Ge₂Sb₂Te₅, the material of DVD-RAM, can be switched more than ten million times."),
                prize = null,
                what = L10n(
                    "可擦写的相变光盘用的是相变材料：它的非晶态和晶态在光学性质上有反差。DVD-RAM 选用的材料是 Ge₂Sb₂Te₅。2004 年发表的一项工作研究了它的结构：激光把它变成非晶态时，共价键明显变短，短程有序的程度反而大大提高，这和一般共价固体的非晶化正好相反。论文认为，这种有序—无序转变来自锗原子的一次「翻伞」：从八面体位置翻到四面体位置，而强的共价键并不断开。",
                    "Rewritable phase-change optical discs use phase-change materials, whose amorphous and crystalline states differ in their optical properties. The material of choice in DVD-RAM is Ge₂Sb₂Te₅. A paper of 2004 studied its structure: when a laser makes it amorphous, the covalent bonds become markedly shorter and the short-range order increases substantially, in sharp contrast to the amorphisation of typical covalently bonded solids. The paper attributes this order–disorder transition to an 'umbrella flip' of germanium atoms from an octahedral position into a tetrahedral one, without breaking strong covalent bonds.",
                ),
                why = L10n(
                    "论文说，正是这种转变只有两个状态的特点，保证了 DVD 的速度和一千万次以上的可重复切换。2007 年的一篇综述说，相变材料已经用在可擦写的光存储里，作为新兴的非易失性电子存储器也很有潜力；弄清了它们的化学键（由 p 轨道促成），就可以设计出具有所需性质的相变合金。",
                    "It is this two-state nature of the transformation, the paper says, that ensures fast DVD performance and repeatable switching over ten million cycles. A review of 2007 says that phase-change materials are already used in rewritable optical storage and have great potential as an emerging non-volatile electronic memory, and that from an understanding of their chemical bonding, which is promoted by p orbitals, phase-change alloys with desired properties can be designed.",
                ),
                open = L10n(
                    "晶态到底是什么结构，两篇摘要的说法并不一样：2004 年的论文说 Ge₂Sb₂Te₅ 并不是当时公认的岩盐结构，更可能由取向随机的刚性结构单元组成；2007 年的综述说晶态常常是类似八面体的原子排布，伴有明显的晶格畸变和大量空位。这里不替它们下结论。",
                    "What the crystalline state actually is, the two abstracts do not put the same way: the 2004 paper says that Ge₂Sb₂Te₅ does not have the rocksalt structure of the consensus of the time, but more likely consists of rigid building blocks randomly oriented; the 2007 review says the crystalline state often shows an octahedral-like arrangement of atoms with pronounced lattice distortions and huge concentrations of vacancies. This card does not decide between them.",
                ),
                elements = listOf(52, 51, 32),
                papers =
                    listOf(
                        Paper(
                            "Kolobov, Fons, Frenkel, Ankudinov, Tominaga, Uruga",
                            "Understanding the phase-change mechanism of rewritable optical media", "Nature Materials 3, 703–708", 2004, "10.1038/nmat1215",
                        ),
                        Paper(
                            "Wuttig, Yamada",
                            "Phase-change materials for rewriteable data storage", "Nature Materials 6, 824–832", 2007, "10.1038/nmat2009",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "rubidium_perovskite",
                title = L10n("铷进钙钛矿：在太阳能电池的阳离子里再加一种", "Rubidium in perovskites: one more cation in the solar cell"),
                tagline = L10n("小面积上稳定效率最高 21.6%，85 ℃ 光照 500 小时后还剩 95%。", "Up to 21.6% stabilised efficiency on small areas, and 95% left after 500 hours in the light at 85 °C."),
                prize = null,
                what = L10n(
                    "论文开头说，当时用在钙钛矿太阳能电池里的阳离子，都符合进入晶格所要求的容忍因子。2016 年发表的这项工作表明，体积小、不易被氧化的铷离子（Rb⁺）可以嵌进一个「阳离子级联」里，得到材料性质优异的钙钛矿。小面积电池的稳定效率最高达到 21.6%（平均 20.2%），0.5 平方厘米的电池稳定效率为 19.0%，电致发光为 3.8%。",
                    "The paper opens by saying that all the cations then used in perovskite solar cells abide by the tolerance factor for incorporation into the lattice. This work of 2016 shows that the small and oxidation-stable rubidium cation (Rb⁺) can be embedded into a 'cation cascade' to give perovskite materials with excellent properties. Stabilised efficiencies reached up to 21.6% (average 20.2%) on small areas and 19.0% on a cell of 0.5 cm², with an electroluminescence of 3.8%.",
                ),
                why = L10n(
                    "带隙 1.63 eV 时开路电压达到 1.24 V，电势损失是 0.39 V；论文拿来比较的商用硅电池是 0.4 V。包了聚合物的电池在 85 ℃、全光照、最大功率点跟踪的条件下工作 500 小时后，仍保持初始性能的 95%。",
                    "An open-circuit voltage of 1.24 V at a band gap of 1.63 eV means a loss in potential of 0.39 V, against the 0.4 V the paper quotes for commercial silicon cells. Polymer-coated cells kept 95% of their initial performance after 500 hours at 85 °C under full illumination and maximum-power-point tracking.",
                ),
                open = L10n(
                    "这些是小面积实验室电池的数字，稳定性测试是 500 小时。之后的进展不在这篇论文里，这里不写。",
                    "These are figures for small laboratory cells, and the stability test ran for 500 hours. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(37),
                papers =
                    listOf(
                        Paper(
                            "Saliba, Matsui, Domanski, Seo, Ummadisingu, Zakeeruddin, Correa-Baena, Tress, Abate, Hagfeldt, Grätzel",
                            "Incorporation of rubidium cations into perovskite solar cells improves photovoltaic performance", "Science 354, 206–209", 2016, "10.1126/science.aah5557",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "vanadium_nitrogenase",
                title = L10n("钒固氮酶：能固氮的酶，也能把一氧化碳变成烃", "Vanadium nitrogenase: the enzyme that fixes nitrogen also turns carbon monoxide into hydrocarbons"),
                tagline = L10n("乙烯、乙烷和丙烷，出自一种名字里带钒的酶。", "Ethylene, ethane and propane, from an enzyme with vanadium in its name."),
                prize = null,
                what = L10n(
                    "钒固氮酶能把氮气（N₂）还原成氨。2010 年《科学》上一篇只有一页的论文报道，它还能把一氧化碳（CO）还原成乙烯、乙烷和丙烷。摘要一共两句话，这是第一句。",
                    "Vanadium nitrogenase reduces dinitrogen (N₂) to ammonia. A one-page paper in Science in 2010 reported that it also reduces carbon monoxide (CO) to ethylene, ethane and propane. The abstract is two sentences long, and that is the first.",
                ),
                why = L10n(
                    "摘要的第二句话是：这两个反应的相似，提示地球上的碳循环和氮循环在机理和演化上可能存在联系。",
                    "The second sentence: the parallelism between the two reactions suggests a potential link, in mechanism and in evolution, between the carbon and nitrogen cycles on Earth.",
                ),
                open = L10n(
                    "摘要没有给出产率和反应条件，也没有说这个反应是怎么进行的。碳循环和氮循环的联系，在摘要里是「提示」，不是结论。",
                    "The abstract gives no yields or conditions and does not say how the reaction goes. The link between the carbon and nitrogen cycles is something the abstract says the result suggests, not a conclusion.",
                ),
                elements = listOf(23),
                papers =
                    listOf(
                        Paper(
                            "Lee, Hu, Ribbe",
                            "Vanadium Nitrogenase Reduces CO", "Science 329, 642", 2010, "10.1126/science.1191455",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "lithium_niobate",
                title = L10n("铌酸锂光芯片：把电信号变成光信号的调制器做到芯片上", "Lithium niobate photonics: the modulator that turns electrical signals into light, on a chip"),
                tagline = L10n("每秒 210 吉比特，驱动电压和 CMOS 兼容。", "210 gigabits per second, at CMOS-compatible voltages."),
                prize = null,
                what = L10n(
                    "电光调制器把高速的电信号转成光信号，是现代通信网络里的关键器件。铌酸锂调制器几十年来一直是光电子产业的主力，但铌酸锂很难做微结构加工，所以一直难以集成到芯片上；现有的铌酸锂调制器体积大、价格贵、带宽有限，还需要很高的驱动电压。硅、磷化铟或聚合物做的集成调制器，又因为材料本身的限制，没能同时满足电压、带宽和损耗几方面的要求。2018 年发表的一项工作做出了单片集成的铌酸锂电光调制器。",
                    "Electro-optic modulators translate high-speed electronic signals into the optical domain and are critical components of modern telecommunication networks. Lithium niobate modulators have been the workhorse of the optoelectronic industry for decades, but the material is hard to microstructure, so it has been difficult to integrate on a chip; the current generation is bulky, expensive, limited in bandwidth and needs high drive voltages. Integrated modulators based on silicon, indium phosphide or polymers have not met the requirements for voltage, bandwidth and loss all at once, because of the intrinsic limits of those materials. A paper of 2018 demonstrated monolithically integrated lithium niobate electro-optic modulators.",
                ),
                why = L10n(
                    "这些调制器的驱动电压和 CMOS 兼容，数据速率最高到每秒 210 吉比特，芯片上的光损耗小于 0.5 分贝。论文说，这种可以规模化的器件可以为下一代光通信网络和微波光子系统提供成本低、功耗低、速度极高的方案。",
                    "The modulators work at a CMOS-compatible drive voltage, support data rates up to 210 gigabits per second and lose less than 0.5 decibels of light on the chip. The paper says such scalable devices could provide cost-effective, low-power and ultra-high-speed solutions for next-generation optical communication networks and microwave photonic systems.",
                ),
                open = L10n(
                    "论文还说，这条路线可能通向大规模、超低损耗、能在皮秒时间里重新配置的光子线路，用于量子和经典的各种用途；在摘要里这是展望。",
                    "The paper adds that the approach could lead to large-scale, ultra-low-loss photonic circuits reconfigurable on a picosecond timescale, for quantum and classical applications; in the abstract this is an outlook.",
                ),
                elements = listOf(41, 3),
                papers =
                    listOf(
                        Paper(
                            "Wang, Zhang, Chen, Bertrand, Shams-Ansari, Chandrasekhar, Winzer, Lončar",
                            "Integrated lithium niobate electro-optic modulators operating at CMOS-compatible voltages", "Nature 562, 101–104", 2018, "10.1038/s41586-018-0551-y",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "potassium_channel",
                title = L10n("钾离子通道：为什么让钾过去，却拦住更小的钠", "The potassium channel: why it lets potassium through and stops the smaller sodium"),
                tagline = L10n("一段只有 12 埃长的「选择性过滤器」，里面有两个 K⁺。", "A 'selectivity filter' only 12 ångströms long, with two K⁺ ions inside."),
                prize = nobel(2003, "Chemistry", "化学", "Roderick MacKinnon (one half; the other half to Peter Agre)", "罗德里克·麦金农（获一半；另一半授予彼得·阿格雷）"),
                what = L10n(
                    "1998 年发表的这项工作用 X 射线测出了一种钾离子通道的结构，数据的分辨率到 3.2 埃。这个通道来自链霉菌 Streptomyces lividans，是一种膜蛋白，序列和所有已知的钾通道相似，孔道区尤其相似。四个相同的亚基围成一个倒过来的圆锥，在孔道靠外的一端托着「选择性过滤器」。过滤器很窄，只有 12 埃长；孔道的其余部分较宽，内壁是疏水的氨基酸。",
                    "This work of 1998 determined the structure of a potassium channel by X-ray analysis, with data to 3.2 ångströms. The channel, from Streptomyces lividans, is an integral membrane protein whose sequence resembles that of all known K⁺ channels, particularly in the pore region. Four identical subunits form an inverted cone that cradles the selectivity filter at the outer end of the pore. The filter is narrow and only 12 ångströms long; the rest of the pore is wider and lined with hydrophobic amino acids.",
                ),
                why = L10n(
                    "过滤器的内壁是蛋白质主链上的羰基氧原子，来自钾通道特有的那段序列；结构上的约束使它保持张开，能和 K⁺ 配位，却不能和更小的 Na⁺ 配位。过滤器里有两个 K⁺，相距约 7.5 埃：它们之间的排斥帮助克服过滤器对离子的吸引，从而促进离子的传导。孔道里还有一个充满水的大空腔，加上螺旋的偶极，帮离子越过膜中央这道静电上不利的关口。",
                    "The filter is lined by main-chain carbonyl oxygen atoms from the K⁺ channel signature sequence, and structural constraints hold it open so that it coordinates K⁺ ions but not the smaller Na⁺ ions. It contains two K⁺ ions about 7.5 ångströms apart: the repulsion between them helps to overcome the attraction between the ions and the filter, which promotes conduction. A large water-filled cavity and helix dipoles help an ion past the electrostatically unfavourable centre of the membrane.",
                ),
                open = L10n(
                    "这是一个通道在 3.2 埃分辨率下的结构。通道怎样打开和关闭，摘要里没有说。之后的进展不在这篇论文里，这里不写。",
                    "This is the structure of one channel at 3.2 ångströms. How the channel opens and closes is not in the abstract. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(19),
                papers =
                    listOf(
                        Paper(
                            "Doyle, Morais Cabral, Pfuetzner, Kuo, Gulbis, Cohen, Chait, MacKinnon",
                            "The Structure of the Potassium Channel: Molecular Basis of K⁺ Conduction and Selectivity", "Science 280, 69–77", 1998, "10.1126/science.280.5360.69",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "diberyllocene",
                title = L10n("二茂二铍：铍和铍直接相连的稳定化合物", "Diberyllocene: a stable compound with a beryllium–beryllium bond"),
                tagline = L10n("CpBeBeCp：两个铍原子之间有一根键，每个铍是 +1 价。", "CpBeBeCp: a bond between two beryllium atoms, each of them Be(I)."),
                prize = null,
                what = L10n(
                    "二茂二铍 CpBeBeCp（Cp 是环戊二烯基负离子）在过去五十年里被研究过很多次，却一直没有在实验上得到表征。2023 年发表的这项工作，用一种二聚的镁(I) 配合物还原二茂铍（BeCp₂），制得并分离出了这种化合物，又用 X 射线晶体学测定了它在固态的结构。",
                    "Diberyllocene, CpBeBeCp (Cp is the cyclopentadienyl anion), had been the subject of many chemical investigations over five decades and had never been characterised by experiment. The work published in 2023 prepared and isolated it by reducing beryllocene (BeCp₂) with a dimeric magnesium(I) complex, and determined its structure in the solid state by X-ray crystallography.",
                ),
                why = L10n(
                    "二茂二铍在反应中作还原剂，生成铍–铝键和铍–锌键。量子化学计算表明，它的电子结构和最简单的同核双原子物种 Be₂ 有相似之处。",
                    "Diberyllocene acts as a reductant in reactions that form beryllium–aluminium and beryllium–zinc bonds. Quantum chemical calculations indicate parallels between its electronic structure and that of the simple homodiatomic species Be₂.",
                ),
                open = L10n(
                    "摘要没有给出铍–铍键的长度，也没有说这种化合物有什么用途。之后的进展不在这篇论文里，这里不写。",
                    "The abstract gives no length for the Be–Be bond and names no use for the compound. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(4),
                papers =
                    listOf(
                        Paper(
                            "Boronski, Crumpton, Wales, Aldridge",
                            "Diberyllocene, a stable compound of Be(I) with a Be–Be bond", "Science 380, 1147–1149", 2023, "10.1126/science.adh4419",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "scandium_ferroelectric",
                title = L10n("掺钪的氮化铝：以 III-V 族半导体为基础的铁电材料", "Scandium in aluminium nitride: a ferroelectric based on a III-V semiconductor"),
                tagline = L10n("Al₁₋ₓScₓN 薄膜里第一次明确看到铁电翻转。", "Ferroelectric switching, shown unambiguously for the first time in Al₁₋ₓScₓN thin films."),
                prize = null,
                what = L10n(
                    "2019 年发表的这项工作第一次明确证明，一种以 III-V 族半导体为基础的材料 Al₁₋ₓScₓN 能发生铁电翻转。作者把铁电性的出现和晶体结构的变化联系起来：随着钪含量和拉应变增加，原来的纤锌矿型结构连续地向层状六方结构畸变；他们预计这一点可以推广到其他 III 族氮化物固溶体。",
                    "The work published in 2019 demonstrated ferroelectric switching unambiguously, for the first time in a material based on a III-V semiconductor: Al₁₋ₓScₓN. The authors relate the appearance of ferroelectricity to a continuous distortion of the original wurtzite-type crystal structure towards a layered-hexagonal structure as the scandium content and the tensile strain increase, and expect this to extend to other III-nitride solid solutions.",
                ),
                why = L10n(
                    "测到的性质：矫顽场可以系统地调节，范围超过 3 MV/cm；剩余极化超过 100 μC/cm²；电滞回线接近理想的方形；顺电转变温度超过 600 °C。作者认为，这样的材料有助于满足对铁电薄膜的迫切需求：性能高，又和通用的半导体工艺相容，可用于存储器、微纳执行器等。",
                    "What was measured: coercive fields that can be adjusted systematically by more than 3 MV/cm, remanent polarisations above 100 μC/cm², an almost ideally square hysteresis loop, and a paraelectric transition temperature above 600 °C. The authors see such a material as helping to meet an urgent demand for ferroelectric thin films that perform well and are compatible with generic semiconductor technology, for memory, micro- and nano-actuators and other uses.",
                ),
                open = L10n(
                    "摘要说，这组性质在多晶铁电薄膜这个领域里「就我们所知目前没有先例」，这是作者自己的评价。之后的进展不在这篇论文里，这里不写。",
                    "The abstract calls the combination of properties unprecedented 'to our knowledge as of now' in the field of polycrystalline ferroelectric thin films: that is the authors' own assessment. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(21, 13),
                papers =
                    listOf(
                        Paper(
                            "Fichtner, Wolff, Lofink, Kienle, Wagner",
                            "AlScN: A III-V semiconductor based ferroelectric", "Journal of Applied Physics 125, 114103", 2019, "10.1063/1.5084945",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "bromine_essential",
                title = L10n("必需的溴：动物搭建 IV 型胶原离不开的微量元素", "Essential bromine: a trace element animals need to build collagen IV"),
                tagline = L10n("搭建 IV 型胶原的支架，需要溴离子。", "Bromide is required to assemble the collagen IV scaffold."),
                prize = null,
                what = L10n(
                    "溴以溴离子（Br⁻）的形式普遍存在于动物体内，但此前不知道它有什么必需的功能。2014 年发表的这项工作证明：peroxidasin 这种酶催化生成硫亚胺（sulfilimine）交联时，Br⁻ 是必需的辅因子。这种交联是一种翻译后修饰，存在于基底膜的 IV 型胶原支架里，对组织的发育和结构是必需的。溴离子先被转化成次溴酸，再形成一个溴代锍离子中间体，使反应在能量上偏向生成硫亚胺。",
                    "Bromine is present everywhere in animals as the bromide ion (Br⁻), yet it had no known essential function. The work published in 2014 demonstrated that Br⁻ is a required cofactor when the enzyme peroxidasin forms sulfilimine crosslinks. These crosslinks are a post-translational modification found in the collagen IV scaffold of basement membranes and are essential for tissue development and architecture. Bromide is converted to hypobromous acid, which forms a bromosulfonium-ion intermediate that energetically selects for sulfilimine formation.",
                ),
                why = L10n(
                    "食物里缺溴的果蝇会死亡，补回溴以后又能存活，说明溴在生理上是必需的。缺溴的果蝇出现的发育缺陷和基底膜缺陷，和 peroxidasin 突变体里看到的一样。作者由此得出结论：溴是所有动物必需的微量元素。",
                    "Dietary bromine deficiency is lethal in fruit flies (Drosophila), and giving bromine back restores viability, which shows that it is physiologically required. Bromine-deficient flies show the same developmental and basement-membrane defects as peroxidasin mutants. The authors conclude that bromine is an essential trace element for all animals.",
                ),
                open = L10n(
                    "实验是在果蝇身上做的。作者提出，缺溴可能和营养性疾病、吸烟相关疾病里看到的基底膜改变有关；摘要里用的是「可能」（may）。之后的进展不在这篇论文里，这里不写。",
                    "The experiments were done in fruit flies. The authors suggest that bromine deficiency may be relevant to the basement-membrane alterations seen in nutritional and smoking-related disease; the abstract's word is 'may'. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(35),
                papers =
                    listOf(
                        Paper(
                            "McCall, Cummings, Bhave, Vanacore, Page-McCaw, Hudson",
                            "Bromine Is an Essential Trace Element for Assembly of Collagen IV Scaffolds in Tissue Development and Architecture", "Cell 157, 1380–1392", 2014, "10.1016/j.cell.2014.05.009",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "technetium_cyclotron",
                title = L10n("回旋加速器造锝-99m：不再需要浓缩铀", "Technetium-99m from a cyclotron: no need for enriched uranium"),
                tagline = L10n("质子轰击钼-100，最多得到 348 GBq 的锝-99m。", "Protons on molybdenum-100 gave up to 348 GBq of technetium-99m."),
                prize = null,
                what = L10n(
                    "论文发表时（2014 年），锝-99m 由一批老化的核反应堆生产，需要浓缩铀，还会产生核废料。这项工作给出了一整套办法，用一台医用回旋加速器生产足够供应一个大城市地区的锝-99m。做法是：在钽板上用电泳沉积、再高温烧结，镀上 1.04–1.5 g 的钼-100，形成坚硬、附着牢固的一层；用 18 MeV 的质子照射 1–6.9 小时，束流 20–240 μA；靶自动取出，溶在 30% 的过氧化氢里，再用固相萃取或双相交换色谱提纯锝-99m。",
                    "When the paper appeared (2014), technetium-99m was produced by an ageing fleet of nuclear reactors that require enriched uranium and generate nuclear waste. The work reports a complete way to produce enough technetium-99m for a large urban area with a single medical cyclotron. Tantalum plates were coated with 1.04–1.5 g of molybdenum-100 by electrophoretic deposition and high-temperature sintering, which gave a hard, adherent layer. The targets were irradiated with 18 MeV protons for 1–6.9 hours at 20–240 μA, retrieved automatically and dissolved in 30% hydrogen peroxide, and the technetium-99m was purified by solid-phase extraction or biphasic exchange chromatography.",
                ),
                why = L10n(
                    "最多得到 348 GBq（9.4 居里）的锝-99m。得到的高锝酸盐通过了全部标准质量检验，可以用来配制常见的阴离子型、阳离子型和中性的锝放射性药物试剂盒。作者认为，对现有的回旋加速器设施稍作改造，就可以分散地生产这种医用同位素，不再需要浓缩铀，也没有处理铀靶带来的放射性废物。",
                    "Up to 348 GBq (9.4 Ci) of technetium-99m was produced. The resulting pertechnetate passed all standard quality control procedures and could be used to reconstitute typical anionic, cationic and neutral technetium radiopharmaceutical kits. The authors conclude that, with some modifications of existing cyclotron infrastructure, the medical isotope can be produced in a decentralised way, without enriched uranium and without the radioactive waste that comes from processing uranium targets.",
                ),
                open = L10n(
                    "摘要没有给出成本，也没有说产品里有哪些别的同位素。之后的进展不在这篇论文里，这里不写。",
                    "The abstract gives no cost and does not say which other isotopes are in the product. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(43, 42),
                papers =
                    listOf(
                        Paper(
                            "Bénard, Buckley, Ruth, Zeisler, Klug, Hanemaayer, Vuckovic, Hou, Celler, Appiah, Valliant, Kovacs, Schaffer",
                            "Implementation of Multi-Curie Production of 99mTc by Conventional Medical Cyclotrons", "Journal of Nuclear Medicine 55, 1017–1022", 2014, "10.2967/jnumed.113.133413",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "rhodium_alkane_borylation",
                title = L10n("烷烃末端硼化：铑催化剂只在链的末端接上硼", "Borylating the end of an alkane: a rhodium catalyst puts boron on the terminal carbon only"),
                tagline = L10n("直链烷烃只生成一种产物：直链的烷基硼烷。", "A linear alkane gives a single product: the linear alkylborane."),
                prize = null,
                what = L10n(
                    "2000 年发表的这项工作报道：一种过渡金属催化的反应能把直链烷烃的末端官能团化，而且只得到一种产物。催化剂是铑的配合物 Cp*Rh(η⁴-C₆Me₆)（Cp* 是 C₅Me₅，Me 是甲基）；它在加热条件下，用市售的硼烷试剂，高产率地生成直链的烷基硼烷。",
                    "The work published in 2000 reports a transition-metal-catalysed reaction that functionalises linear alkanes at the terminal position and gives a single product. The catalyst is the rhodium complex Cp*Rh(η⁴-C₆Me₆) (Cp* is C₅Me₅; Me is methyl): under thermal conditions, with commercially available borane reagents, it forms linear alkylboranes in high yield.",
                ),
                why = L10n(
                    "作者指出，这样就可以在加热条件下对烷烃做催化的、区域专一的官能团化。产物有机硼烷是化学里用途最广的合成中间体之一，很方便转化成醇、胺和其他常见的官能团化分子。",
                    "The authors point out that this allows catalytic, regiospecific functionalisation of alkanes under thermal conditions. The organoborane products are among the most versatile synthetic intermediates in chemistry and are convenient precursors to alcohols, amines and other common classes of functionalised molecules.",
                ),
                open = L10n(
                    "摘要没有给出具体的温度、产率和催化剂用量，也没有说带支链的烷烃怎么样。之后的进展不在这篇论文里，这里不写。",
                    "The abstract gives no temperature, yield figures or catalyst loading, and does not say what happens with branched alkanes. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(45, 5),
                papers =
                    listOf(
                        Paper(
                            "Chen, Schlecht, Semple, Hartwig",
                            "Thermal, Catalytic, Regiospecific Functionalization of Alkanes", "Science 287, 1995–1997", 2000, "10.1126/science.287.5460.1995",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "lanthanide_enzyme",
                title = L10n("离不开稀土的细菌：镧系元素做酶的辅因子", "A microbe that cannot grow without rare earths: lanthanides as an enzyme cofactor"),
                tagline = L10n("火山泥浆池里的一种嗜甲烷菌，没有镧系元素就不生长。", "A methane-eating microbe from a volcanic mudpot does not grow without lanthanides."),
                prize = null,
                what = L10n(
                    "Methylacidiphilum fumariolicum SolV 是从意大利一处火山泥浆池里分离出来的极端嗜酸的嗜甲烷微生物。这项工作表明，它的生长严格依赖镧系元素，也就是镧、铈、镨、钕这样的稀土元素。把细胞分级、再让它的甲醇脱氢酶结晶之后，作者发现镧系元素是这种酶必需的辅因子。",
                    "Methylacidiphilum fumariolicum SolV is an extremely acidophilic methane-eating microbe isolated from an Italian volcanic mudpot. This work shows that its growth depends strictly on lanthanides, rare earth elements such as lanthanum, cerium, praseodymium and neodymium. After fractionating the cells and crystallising the methanol dehydrogenase, the authors found the lanthanides to be essential as the cofactor of that enzyme.",
                ),
                why = L10n(
                    "在此之前，所有分离出来的 MxaF 型甲醇脱氢酶都用钙作催化辅因子。这株菌的酶由 xoxF 的同源基因编码；许多甲基营养菌的 XoxF 酶里都有可能结合稀土的序列特征，说明它们可能也是依赖镧系元素的酶。宏基因组研究显示，XoxF 型的酶在自然界比 MxaF 型的常见得多。",
                    "Until then every isolated MxaF-type methanol dehydrogenase contained calcium as its catalytic cofactor. The enzyme of this strain is encoded by an ortholog of xoxF, and the XoxF enzymes of many methylotrophs show potential rare-earth-binding motifs, which suggests that they too may depend on lanthanides. Metagenome studies showed XoxF-type enzymes to be much more prominent in nature than MxaF-type ones.",
                ),
                open = L10n(
                    "作者提出假说：镧系元素让这类依赖 PQQ 的甲醇脱氢酶有更好的催化性能。在摘要里这是假说，没有给出证明。之后的进展不在这篇论文里，这里不写。",
                    "The authors hypothesise that lanthanides give this PQQ-dependent methanol dehydrogenase superior catalytic properties. In the abstract this is a hypothesis, with no proof given. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(57, 58, 59, 60),
                papers =
                    listOf(
                        Paper(
                            "Pol, Barends, Dietl, Khadem et al.",
                            "Rare earth metals are essential for methanotrophic life in volcanic mudpots", "Environ. Microbiol. 16, 255–264", 2014, "10.1111/1462-2920.12249",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "gadolinium_brain",
                title = L10n("含钆造影剂：脑里两处的信号和用过的次数相关", "Gadolinium contrast agents: signal in two regions of the brain goes with the number of earlier doses"),
                tagline = L10n("齿状核和苍白球在不打造影剂的图像上变亮，和以前用过造影剂的次数相关。", "The dentate nucleus and globus pallidus grow brighter on unenhanced images, in step with the number of earlier doses."),
                prize = null,
                what = L10n(
                    "这项研究想弄清：以前用过含钆造影剂的次数，和不打造影剂的 T1 加权磁共振图像上齿状核、苍白球的高信号有没有关系。作者分析了 381 名连续做过脑部磁共振的病人，又把 19 名至少做过 6 次增强检查的病人和 16 名至少做过 6 次不增强检查的病人作了比较。",
                    "The study asked whether the number of earlier doses of a gadolinium-based contrast material is related to high signal intensity in the dentate nucleus and globus pallidus on unenhanced T1-weighted magnetic resonance images. The authors analysed 381 consecutive patients who had had brain imaging, and compared 19 patients with at least six contrast-enhanced examinations against 16 with at least six unenhanced ones.",
                ),
                why = L10n(
                    "齿状核与脑桥的信号比、苍白球与丘脑的信号比，都和以前用含钆造影剂的次数显著相关（P < 0.001）。做过增强检查的病人，这两个比值都显著高于只做过不增强检查的病人。",
                    "The dentate nucleus-to-pons and the globus pallidus-to-thalamus signal ratios both correlated significantly with the number of earlier gadolinium-based contrast administrations (P < .001). Both ratios were significantly greater in the patients who had had contrast-enhanced examinations than in those who had had unenhanced ones.",
                ),
                open = L10n(
                    "结论的措辞是：高信号「可能是」以前多次使用含钆造影剂的结果。摘要没有说信号变高是不是因为钆留在了脑里，也没有说这对健康有没有影响。之后的进展不在这篇论文里，这里不写。",
                    "The conclusion is worded with care: the high signal may be a consequence of the number of earlier administrations. The abstract does not say whether gadolinium itself stays in the brain, nor whether there is any effect on health. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(64),
                papers =
                    listOf(
                        Paper(
                            "Kanda, Ishii, Kawaguchi, Kitajima, Takenaka",
                            "High Signal Intensity in the Dentate Nucleus and Globus Pallidus on Unenhanced T1-weighted MR Images: Relationship with Increasing Cumulative Dose of a Gadolinium-based Contrast Material", "Radiology 270, 834–841", 2014, "10.1148/radiol.13131669",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "hafnia_ferroelectric",
                title = L10n("氧化铪薄膜：掺 SiO₂ 的薄膜里能形成有铁电行为的晶相", "Hafnium oxide thin films: SiO₂-doped films can form crystalline phases with ferroelectric behaviour"),
                tagline = L10n("掺一点 SiO₂ 的 10 nm 氧化铪薄膜，被封盖着结晶时得到一种正交相，测量暗示它是铁电的。", "A 10 nm hafnium oxide film with a little SiO₂, crystallised under a cap, gives an orthorhombic phase that the measurements suggest is ferroelectric."),
                prize = null,
                what = L10n(
                    "2011 年发表的这项工作报道，掺 SiO₂ 的氧化铪薄膜里可以形成有铁电行为的晶相。厚 10 nm、SiO₂ 含量低于 4 mol% 的薄膜结晶成单斜相和四方相的混合物；如果结晶时薄膜被机械地封盖住，单斜相的形成受到抑制，得到的是一种正交相。",
                    "The work published in 2011 reports that crystalline phases with ferroelectric behaviour can form in thin films of hafnium oxide doped with SiO₂. Films 10 nm thick with less than 4 mol% of SiO₂ crystallise as a mixture of monoclinic and tetragonal phases; if crystallisation takes place under mechanical encapsulation, the monoclinic phase is inhibited and an orthorhombic phase is obtained.",
                ),
                why = L10n(
                    "这种正交相有明显的压电响应；极化测量得到的剩余极化超过 10 μC/cm²，矫顽场为 1 MV/cm，这暗示它是铁电的。作者指出，铁电氧化铪和硅工艺相容得非常好，很适合做铁电场效应晶体管和电容器。",
                    "The orthorhombic phase shows a distinct piezoelectric response, and polarisation measurements give a remanent polarisation above 10 μC/cm² at a coercive field of 1 MV/cm, suggesting that the phase is ferroelectric. The authors point out that ferroelectric hafnium oxide is ideally suited to ferroelectric field-effect transistors and capacitors because of its excellent compatibility with silicon technology.",
                ),
                open = L10n(
                    "摘要说这些测量「暗示」这种相是铁电的，没有给出这种正交相的晶体结构，也没有报告做成的器件。之后的进展不在这篇论文里，这里不写。",
                    "The abstract says the measurements suggest that the phase is ferroelectric; it gives no crystal structure for the orthorhombic phase and reports no device. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(72),
                papers =
                    listOf(
                        Paper(
                            "Böscke, Müller, Bräuhaus, Schröder, Böttger",
                            "Ferroelectricity in hafnium oxide thin films", "Appl. Phys. Lett. 99, 102903", 2011, "10.1063/1.3634052",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "ytterbium_clock",
                title = L10n("镱原子光晶格钟：不稳定度到了 10⁻¹⁸", "The ytterbium optical lattice clock: instability at the 10⁻¹⁸ level"),
                tagline = L10n("两台用超冷镱原子的钟互相比对，平均 7 小时就到 1.6 × 10⁻¹⁸。", "Two clocks of ultracold ytterbium, compared with each other, reach 1.6 × 10⁻¹⁸ after 7 hours of averaging."),
                prize = null,
                what = L10n(
                    "这项工作建造并运行了两台光晶格钟，用的都是自旋极化的超冷镱原子。把两台钟互相比对，只平均了 7 小时，不稳定度就达到 1.6 × 10⁻¹⁸，作者称这在原子钟里前所未有。",
                    "The work describes the development and operation of two optical lattice clocks, both using spin-polarised, ultracold atomic ytterbium. A measurement comparing the two shows an instability of 1.6 × 10⁻¹⁸ after only 7 hours of averaging, which the authors call unprecedented for an atomic clock.",
                ),
                why = L10n(
                    "原子钟带来了全球定位、先进的通信，以及对基本常数是否变化的检验。计时精度到 10¹⁸ 分之一，可以用在相对论大地测量、更好的地面和空间导航与望远观测上，也可以对标准模型之外的物理作新的检验。",
                    "Atomic clocks have led to global positioning, advanced communications and tests of whether the fundamental constants vary. Timekeeping precise to 1 part in 10¹⁸ enables new applications in relativistic geodesy, better Earth- and space-based navigation and telescopy, and new tests of physics beyond the standard model.",
                ),
                open = L10n(
                    "摘要报告的是不稳定度，没有给出这两台钟的准确度。之后的进展不在这篇论文里，这里不写。",
                    "The abstract reports the instability and gives no figure for the accuracy of the two clocks. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(70),
                papers =
                    listOf(
                        Paper(
                            "Hinkley, Sherman, Phillips, Schioppo et al.",
                            "An Atomic Clock with 10⁻¹⁸ Instability", "Science 341, 1215–1218", 2013, "10.1126/science.1240420",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "samarium_ammonia",
                title = L10n("二碘化钐加水：常温常压下用钼催化剂固氮", "Samarium diiodide and water: nitrogen fixed by a molybdenum catalyst under ambient conditions"),
                tagline = L10n("SmI₂ 配上醇或水，钼配合物就能在常温常压下把氮气变成氨。", "With SmI₂ and an alcohol or water, molybdenum complexes turn nitrogen gas into ammonia under ambient conditions."),
                prize = null,
                what = L10n(
                    "2019 年发表的这项工作表明，把二碘化钐（SmI₂）和醇或水配合使用，钼配合物就能在常温常压下催化固氮。以钼催化剂计，最多可以生成 4350 当量的氨，转换频率约为每分钟 117 次。",
                    "The work published in 2019 shows that the combination of samarium(II) diiodide (SmI₂) with alcohols or water enables the fixation of nitrogen to be catalysed by molybdenum complexes under ambient conditions. Up to 4,350 equivalents of ammonia are produced, based on the molybdenum catalyst, with a turnover frequency of around 117 per minute.",
                ),
                why = L10n(
                    "由氮气合成氨是最重要的工业过程之一，目前主要靠哈伯–博施法，要在很高的温度和压力下进行，非常耗能。这项工作的产氨量和生成速率，分别比此前报道的人工反应体系高一个和两个数量级，速率接近固氮酶。高活性来自质子耦合的电子转移：醇和水配位到 SmI₂ 上以后，它们的 O–H 键被削弱。",
                    "Making ammonia from nitrogen gas is one of the most important industrial processes; the main method today is the Haber–Bosch process, which runs at very high temperatures and pressures and is therefore very energy-intensive. The amount of ammonia and its rate of formation here are one and two orders of magnitude larger, respectively, than in the artificial systems reported before, and the rate approaches that of nitrogenase enzymes. The high reactivity comes from a proton-coupled electron transfer made possible by the weakening of the O–H bonds of alcohols and water coordinated to SmI₂.",
                ),
                open = L10n(
                    "作者自己说，目前这个反应不适合在工业规模上使用。之后的进展不在这篇论文里，这里不写。",
                    "The authors say themselves that the reaction as it stands is not suitable for use on an industrial scale. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(62, 42, 7),
                papers =
                    listOf(
                        Paper(
                            "Ashida, Arashiba, Nakajima, Nishibayashi",
                            "Molybdenum-catalysed ammonia production with samarium diiodide and alcohols or water", "Nature 568, 536–540", 2019, "10.1038/s41586-019-1134-2",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "tantalum_weyl",
                title = L10n("砷化钽：实验上发现的外尔半金属", "Tantalum arsenide: a Weyl semimetal found by experiment"),
                tagline = L10n("在 TaAs 单晶里直接看到了费米弧和外尔节点。", "Fermi arcs and Weyl nodes, seen directly in single crystals of TaAs."),
                prize = null,
                what = L10n(
                    "外尔半金属是一种新的物态：外尔费米子在其中以演生准粒子的形式存在，拓扑分类保护着体样品边界上的费米弧表面态。2015 年发表的这项工作报道，在实验上发现了一种外尔半金属：砷化钽（TaAs）。",
                    "A Weyl semimetal is a new state of matter that hosts Weyl fermions as emergent quasiparticles and admits a topological classification that protects Fermi arc surface states on the boundary of a bulk sample. The work published in 2015 reports the experimental discovery of one: tantalum arsenide (TaAs).",
                ),
                why = L10n(
                    "作者用光电子能谱直接看到了 TaAs 单晶表面的费米弧，以及体内的外尔费米子锥和外尔节点。费米弧终止在外尔节点上，和它们的拓扑性质相符。作者说，这种不寻常的电子结构和粒子物理有很深的类比。",
                    "Using photoemission spectroscopy the authors directly observe Fermi arcs on the surface of TaAs single crystals, and the Weyl fermion cones and Weyl nodes in the bulk. The Fermi arcs terminate on the Weyl nodes, consistent with their topological character. The authors say that this unusual electronic structure has deep analogies with particle physics.",
                ),
                open = L10n(
                    "作者说这项工作为用实验研究外尔费米子打开了一个领域；摘要没有提到用途。之后的进展不在这篇论文里，这里不写。",
                    "The authors say the work opens the field for the experimental study of Weyl fermions; the abstract names no use. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(73, 33),
                papers =
                    listOf(
                        Paper(
                            "Xu, Belopolski, Alidoust, Neupane et al.",
                            "Discovery of a Weyl fermion semimetal and topological Fermi arcs", "Science 349, 613–617", 2015, "10.1126/science.aaa9297",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "europium_spin_coherence",
                title = L10n("掺铕的晶体：核自旋的相干时间长达六小时", "A europium-doped crystal: nuclear spins that stay coherent for six hours"),
                tagline = L10n("¹⁵¹Eu³⁺:Y₂SiO₅ 里的核自旋，在 2 K 下相干时间达到 370 ± 60 分钟。", "Nuclear spins in ¹⁵¹Eu³⁺:Y₂SiO₅ with a coherence time of 370 ± 60 minutes at 2 kelvin."),
                prize = null,
                what = L10n(
                    "这项工作在掺铕的硅酸钇晶体（¹⁵¹Eu³⁺:Y₂SiO₅）里，用光探测核磁共振技术测量了铕离子基态的一个超精细跃迁。在 100 毫秒内（光在全球尺度上传播所需的时间）测得的退相干速率是每秒 8 × 10⁻⁵；用上动态解耦之后，2 K 下的相干时间达到 370 ± 60 分钟。",
                    "The measurements were made on a ground-state hyperfine transition of europium ions doped into yttrium orthosilicate (¹⁵¹Eu³⁺:Y₂SiO₅), using optically detected nuclear magnetic resonance. Over 100 milliseconds, the time light needs to travel on a global scale, the decoherence rate was 8 × 10⁻⁵ per second; with dynamic decoupling a coherence time of 370 ± 60 minutes was reached at 2 kelvin.",
                ),
                why = L10n(
                    "直接用光分发纠缠，超过几百公里就受传输损耗的限制。量子中继方案要在传输线路沿途放许多量子存储器，存储时间必须远长于光直接传输的时间。这里测到的退相干速率，比其他任何适合做光量子存储器的体系至少低一个数量级。",
                    "Distributing entanglement directly with light is limited to a few hundred kilometres by losses in transmission. The quantum repeater protocol places many quantum memories along the channel, and they must store the information for times long compared with the direct transmission time. The decoherence rate observed here is at least an order of magnitude lower than that of any other system suitable for an optical quantum memory.",
                ),
                open = L10n(
                    "作者指出，相干时间长到这个程度，晶体里的核自旋以每小时 9 公里的速度运送，随距离的退相干会比光纤里的光还低，所以一些很早的想法（运送自旋而不是运送光）可以重新考虑。摘要报告的是核自旋的相干时间，没有报告把光存进去再取出来的实验。之后的进展不在这篇论文里，这里不写。",
                    "The authors point out that with such a coherence time, nuclear spins travelling at 9 kilometres per hour in a crystal would lose less coherence with distance than light in an optical fibre, so that some very early ideas (transporting the spins rather than the light) can be revisited. The abstract reports the coherence time of the nuclear spins, not an experiment that stores light and reads it out again. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(63, 39),
                papers =
                    listOf(
                        Paper(
                            "Zhong, Hedges, Ahlefeldt, Bartholomew et al.",
                            "Optically addressable nuclear spins in a solid with a six-hour coherence time", "Nature 517, 177–180", 2015, "10.1038/nature14025",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "tungsten_ditelluride",
                title = L10n("二碲化钨：大得不饱和的磁阻", "Tungsten ditelluride: a magnetoresistance so large that it does not saturate"),
                tagline = L10n("WTe₂ 在 0.53 K、60 T 时磁阻达到 1300 万 %。", "In WTe₂ the magnetoresistance reaches 13 million per cent at 0.53 K in a field of 60 T."),
                prize = null,
                what = L10n(
                    "磁阻是材料的电阻在外加磁场下发生的变化。2014 年发表的这项工作报道，非磁性的层状过渡金属二硫属化物 WTe₂ 在低温下有极大的正磁阻：4.5 K、14.7 T 时是 452,700%，0.53 K、60 T 时是 1300 万 %。",
                    "Magnetoresistance is the change in a material's electrical resistance in response to an applied magnetic field. The work published in 2014 reports an extremely large positive magnetoresistance at low temperatures in WTe₂, a non-magnetic layered transition-metal dichalcogenide: 452,700 per cent at 4.5 kelvin in a field of 14.7 tesla, and 13 million per cent at 0.53 kelvin in a field of 60 tesla.",
                ),
                why = L10n(
                    "磁阻大的材料在室温下被用作磁传感器，也用在磁存储和硬盘里。和别的材料不同，WTe₂ 的磁阻即使在很高的外加磁场下也不饱和。",
                    "Materials with large magnetoresistance are used at room temperature as magnetic sensors, in magnetic memory and in hard drives. In contrast with other materials, the magnetoresistance of WTe₂ does not saturate even at very high applied fields.",
                ),
                open = L10n(
                    "这种效应的起因和后果还有待确定；用它做薄膜、纳米结构和器件，作者也列为今后的方向。之后的进展不在这篇论文里，这里不写。",
                    "The origin and the consequences of the effect remain to be determined, and the authors name thin films, nanostructures and devices based on it as work still to come. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(74, 52),
                papers =
                    listOf(
                        Paper(
                            "Ali, Xiong, Flynn, Tao et al.",
                            "Large, non-saturating magnetoresistance in WTe2", "Nature 514, 205–208", 2014, "10.1038/nature13763",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "terbium_single_molecule_magnet",
                title = L10n("双层酞菁铽：一个分子就是一块磁体", "Terbium double-decker: one molecule that behaves as a magnet"),
                tagline = L10n("夹着 Tb³⁺ 或 Dy³⁺ 的双层酞菁配合物，单个分子的磁化就弛豫得很慢。", "Double-decker phthalocyanine complexes of Tb³⁺ or Dy³⁺ show slow relaxation of the magnetisation as a property of the single molecule."),
                prize = null,
                what = L10n(
                    "2003 年发表的这项工作报道，含 Tb³⁺ 或 Dy³⁺ 的双层酞菁配合物表现出缓慢的磁化弛豫，而且这是单个分子的性质。出现这种行为的温度范围，比过渡金属簇型的单分子磁体高得多。",
                    "The work published in 2003 reports that double-decker phthalocyanine complexes with Tb³⁺ or Dy³⁺ show slow magnetisation relaxation as a single-molecular property. The temperature ranges in which this was observed were far higher than those of the transition-metal-cluster single-molecule magnets.",
                ),
                why = L10n(
                    "温度能高出这么多，是因为弛豫的机理和过渡金属簇型单分子磁体不同。磁矩翻转的有效能垒由镧系离子周围的配体场决定：配体场让能量最低的简并子能级有很大的 |Jz|，并且和基态多重态里其余的子能级在能量上隔得很开。",
                    "The rise in temperature comes from a relaxation mechanism different from that of the transition-metal-cluster magnets. The effective energy barrier for reversing the magnetic moment is set by the ligand field around the lanthanide ion, which gives the lowest degenerate substate a large |Jz| and separates it widely in energy from the other substates of the ground-state multiplet.",
                ),
                open = L10n(
                    "摘要没有给出具体的温度和能垒数值，也没有说这样的分子能用来做什么。之后的进展不在这篇论文里，这里不写。",
                    "The abstract gives no figures for the temperatures or the barrier and names no use for such molecules. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(65, 66),
                papers =
                    listOf(
                        Paper(
                            "Ishikawa, Sugita, Ishikawa, Koshihara, Kaizu",
                            "Lanthanide Double-Decker Complexes Functioning as Magnets at the Single-Molecular Level", "J. Am. Chem. Soc. 125, 8694–8695", 2003, "10.1021/ja029629n",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "holmium_single_atom_bit",
                title = L10n("单个钬原子：读写一个原子大小的磁比特", "A single holmium atom: reading and writing a magnetic bit one atom in size"),
                tagline = L10n("氧化镁表面上的单个钬原子，磁信息能各自保持许多小时。", "Single holmium atoms on magnesium oxide each keep their magnetic information for many hours."),
                prize = null,
                what = L10n(
                    "单原子比特是经典高密度磁存储的极限。在此之前，能单独寻址的最小双稳态磁比特由 3 到 12 个原子组成。2017 年发表的这项工作演示了对氧化镁（MgO）上单个钬原子磁性的读和写：用扫描隧道显微镜，靠隧道磁阻读出钬的状态，用电流脉冲写入。这些原子各自把磁信息保持许多小时。",
                    "The single-atom bit is the ultimate limit of the classical approach to high-density magnetic storage. Until then the smallest individually addressable bistable magnetic bits consisted of 3 to 12 atoms. The work published in 2017 demonstrates reading and writing the magnetism of individual holmium atoms on magnesium oxide (MgO): with a scanning tunnelling microscope the states are read by tunnel magnetoresistance and written with current pulses. The atoms independently keep their magnetic information over many hours.",
                ),
                why = L10n(
                    "作者在旁边放一个铁原子做传感器，用单原子电子自旋共振证实这些长寿命的状态来自磁性，并测得钬在这个表面上有 10.1 ± 0.1 玻尔磁子的面外磁矩。他们还搭了一个有两个钬比特的原子尺度结构，写入全部四种状态，再分别用磁阻和电子自旋共振读出。作者的结论是，单原子磁存储确实是可能的。",
                    "Single-atom electron spin resonance on a nearby iron sensor atom confirms that the long-lived states are magnetic in origin, and shows that holmium has a large out-of-plane moment of 10.1 ± 0.1 Bohr magnetons on this surface. The authors also built an atomic-scale structure with two holmium bits, wrote its four possible states and read them out both by magnetoresistance and by electron spin resonance. Their conclusion is that single-atom magnetic memory is indeed possible.",
                ),
                open = L10n(
                    "摘要没有给出实验的温度，也没有说这样的比特离能用的存储器还有多远。之后的进展不在这篇论文里，这里不写。",
                    "The abstract does not give the temperature of the experiment or say how far such bits are from a usable memory. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(67, 12),
                papers =
                    listOf(
                        Paper(
                            "Natterer, Yang, Paul, Willke et al.",
                            "Reading and writing single-atom magnets", "Nature 543, 226–228", 2017, "10.1038/nature21371",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "erbium_condensate",
                title = L10n("铒的玻色–爱因斯坦凝聚：可以调节的偶极量子气体", "Bose–Einstein condensation of erbium: a dipolar quantum gas that can be tuned"),
                tagline = L10n("蒸发冷却得到最多含 7 万个 ¹⁶⁸Er 原子的纯凝聚体。", "Evaporative cooling gives pure condensates of up to 70,000 atoms of ¹⁶⁸Er."),
                prize = null,
                what = L10n(
                    "2012 年发表的这项工作报道实现了铒原子的玻色–爱因斯坦凝聚。作者在光偶极阱里做蒸发冷却，得到 ¹⁶⁸Er 的纯凝聚体，最多含 7×10⁴ 个原子。",
                    "The work published in 2012 reports Bose–Einstein condensation of erbium atoms. By evaporative cooling in an optical dipole trap the authors produce pure condensates of ¹⁶⁸Er containing up to 7×10⁴ atoms.",
                ),
                why = L10n(
                    "作者还在低磁场下观察到磁 Feshbach 共振：损失谱异常丰富，在 3 高斯以内这样窄的磁场范围里就有六个损失共振。他们用其中一个低场 Feshbach 共振做出了可调的偶极玻色–爱因斯坦凝聚体，并观察到它特有的 d 波塌缩。",
                    "The authors also observe magnetic Feshbach resonances at low magnetic fields: the loss spectrum is extraordinarily rich, with six loss resonances already in a narrow range of fields up to 3 gauss. They use one low-field Feshbach resonance to produce a tunable dipolar Bose–Einstein condensate and observe its characteristic d-wave collapse.",
                ),
                open = L10n(
                    "摘要没有给出凝聚发生的温度，也没有解释损失谱为什么这样丰富。之后的进展不在这篇论文里，这里不写。",
                    "The abstract gives no temperature for the condensation and does not explain why the loss spectrum is so rich. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(68),
                papers =
                    listOf(
                        Paper(
                            "Aikawa, Frisch, Mark, Baier et al.",
                            "Bose-Einstein Condensation of Erbium", "Phys. Rev. Lett. 108, 210401", 2012, "10.1103/PhysRevLett.108.210401",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "thulium_photon_avalanche",
                title = L10n("掺铥纳米晶：单个纳米颗粒里的光子雪崩", "Thulium-doped nanocrystals: photon avalanching in a single nanoparticle"),
                tagline = L10n("发光随泵浦光强的 26 次方增长，用简单的共聚焦显微镜就得到 70 纳米以下的分辨率。", "Emission grows with the 26th power of the pump intensity, and simple confocal microscopy reaches a resolution below 70 nanometres."),
                prize = null,
                what = L10n(
                    "雪崩现象靠很陡的非线性，让小的扰动产生大得不成比例的响应。光子雪崩此前只在块体材料和聚集体里观察到。2021 年发表的这项工作在室温下、在单个纳米结构里实现了光子雪崩：小的、掺 Tm³⁺ 的上转换纳米晶。这种雪崩纳米颗粒可以用连续激光泵浦，具有光子雪崩的全部特征：明确的激发功率阈值、阈值处特别长的上升时间，以及比基态吸收大一万倍以上的激发态吸收。",
                    "Avalanche phenomena use steeply nonlinear dynamics to turn small perturbations into disproportionately large responses. Photon avalanching had been observed only in bulk materials and aggregates. The work published in 2021 realises it at room temperature in single nanostructures: small upconverting nanocrystals doped with Tm³⁺. These avalanching nanoparticles can be pumped by continuous-wave lasers and show all the defining features of photon avalanching: clear excitation-power thresholds, an exceptionally long rise time at threshold, and an excited-state absorption more than 10,000 times larger than the ground-state absorption.",
                ),
                why = L10n(
                    "超过雪崩阈值以后，发光随泵浦光强的 26 次方增长。作者据此实现了单光束的超分辨成像：只用简单的扫描共聚焦显微镜，不做任何计算处理，空间分辨率在 70 纳米以下，而且工作在生物组织最透明的近红外波段。作者说，和现有的超分辨技术、计算方法结合，这种颗粒能得到更高的分辨率，需要的激发光强比别的探针低约 100 倍。",
                    "Beyond the avalanching threshold the emission scales with the 26th power of the pump intensity. With this the authors realise single-beam super-resolution imaging: a spatial resolution below 70 nanometres with only simple scanning confocal microscopy and no computational analysis, in the near-infrared windows where biological tissue is most transparent. Paired with existing super-resolution techniques and computational methods, the authors say, the particles give higher resolution at excitation intensities about 100 times lower than other probes.",
                ),
                open = L10n(
                    "作者认为这种颗粒还可能用于亚波长成像以及光学和环境传感；在摘要里这些是提出来的用途，没有给出实验。之后的进展不在这篇论文里，这里不写。",
                    "The authors suggest further uses in sub-wavelength imaging and in optical and environmental sensing; in the abstract these are proposals, with no experiment given. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(69),
                papers =
                    listOf(
                        Paper(
                            "Lee, Xu, Liu, Teitelboim et al.",
                            "Giant nonlinear optical responses from photon-avalanching nanoparticles", "Nature 589, 230–235", 2021, "10.1038/s41586-020-03092-9",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "rhenium_diboride",
                title = L10n("二硼化铼：常压下合成的超硬材料", "Rhenium diboride: a superhard material made at ambient pressure"),
                tagline = L10n("电弧熔炼得到的 ReB₂ 平均硬度 48 GPa，能在金刚石表面留下划痕。", "ReB₂ made by arc melting has an average hardness of 48 GPa and leaves scratch marks on diamond."),
                prize = null,
                what = L10n(
                    "制造超硬材料几乎都要用高压合成，通常需要几个吉帕的压力。2007 年发表的这项工作报道，在常压下用电弧熔炼大量合成的二硼化铼（ReB₂），可以和高压方法得到的材料相比。显微压痕测量给出的平均硬度是 48 GPa（载荷 0.49 N），它在金刚石表面留下的划痕证实了它是超硬材料。",
                    "Making superhard materials rarely strays from high-pressure synthesis, which typically needs gigapascals of applied pressure. The work published in 2007 reports that rhenium diboride (ReB₂), made in bulk quantities by arc melting under ambient pressure, rivals materials produced with high-pressure methods. Microindentation gave an average hardness of 48 GPa under a load of 0.49 N, and scratch marks left on a diamond surface confirmed that it is superhard.",
                ),
                why = L10n(
                    "它沿 c 轴的不可压缩性和金刚石的线性不可压缩性一样大。原位高压 X 射线衍射给出的体模量是 360 GPa，径向衍射表明它能承受很高的差应力。作者认为，在生成碳化物使金刚石这类传统材料不能用的场合，它可能用于切削。",
                    "Its incompressibility along the c axis equals the linear incompressibility of diamond. In situ high-pressure X-ray diffraction gave a bulk modulus of 360 GPa, and radial diffraction showed that it can support a remarkably high differential stress. The authors suggest that it may find use in cutting where the formation of carbides rules out traditional materials such as diamond.",
                ),
                open = L10n(
                    "摘要只给了 0.49 N 这一个载荷下的硬度；切削上的用途是作者的设想，没有给出试验。之后的进展不在这篇论文里，这里不写。",
                    "The abstract gives the hardness at one load only, 0.49 N; the use in cutting is the authors' suggestion, with no trial reported. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(75, 5),
                papers =
                    listOf(
                        Paper(
                            "Chung, Weinberger, Levine, Cumberland et al.",
                            "Synthesis of Ultra-Incompressible Superhard Rhenium Diboride at Ambient Pressure", "Science 316, 436–439", 2007, "10.1126/science.1139322",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "osmium_diboride",
                title = L10n("二硼化锇：沿一个方向比金刚石还难压缩", "Osmium diboride: along one axis, harder to compress than diamond"),
                tagline = L10n("OsB₂ 的体模量为 365–395 GPa，能划伤蓝宝石窗口。", "OsB₂ has a bulk modulus of 365–395 GPa and scratches a sapphire window."),
                prize = null,
                what = L10n(
                    "对耐磨、耐划材料的需要推动人们寻找新的超硬材料。2005 年发表的这项工作用两条设计原则来找极难压缩的超硬材料：高的价电子密度和高的键共价性。第一个例子是二硼化锇（OsB₂）。用原位高压 X 射线衍射测得它的体模量在 365–395 GPa 之间。",
                    "The need for wear- and scratch-resistant materials drives the search for new superhard materials. The work published in 2005 applies two design parameters to find ultra-incompressible, superhard materials: high valence electron density and high bond covalency. Its first example is osmium diboride (OsB₂), whose bulk modulus, measured by in situ high-pressure X-ray diffraction, lies in the range 365–395 GPa.",
                ),
                why = L10n(
                    "这个数值比金刚石的体模量略低，但 OsB₂ 的晶体结构各向异性，沿正交晶系 c 方向的轴向压缩率比金刚石的还小。OsB₂ 还能划伤蓝宝石窗口，说明它的硬度超过 2000 kg/mm²。",
                    "This is slightly less than the bulk modulus of diamond, but because the crystal structure of OsB₂ is anisotropic, the compressibility along the orthorhombic c direction is less than the axis compressibility of diamond. OsB₂ also scratches a sapphire window, indicating that its hardness exceeds 2000 kg/mm².",
                ),
                open = L10n(
                    "摘要里的硬度只是一个下限，是由划伤蓝宝石得出的，没有压痕硬度的数值。之后的进展不在这篇论文里，这里不写。",
                    "The hardness in the abstract is only a lower bound, taken from the scratch on sapphire; no indentation hardness is given. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(76, 5),
                papers =
                    listOf(
                        Paper(
                            "Cumberland, Weinberger, Gilman, Clark et al.",
                            "Osmium Diboride, An Ultra-Incompressible, Hard Material", "J. Am. Chem. Soc. 127, 7264–7265", 2005, "10.1021/ja043806y",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "astatine_ionization",
                title = L10n("砹的电离能：第一次测出来", "Astatine's ionisation potential: measured for the first time"),
                tagline = L10n("用激光电离光谱测得砹原子的第一电离能是 9.31751(8) eV。", "Laser ionisation spectroscopy gives 9.31751(8) eV for the first ionisation potential of the astatine atom."),
                prize = null,
                what = L10n(
                    "放射性元素砹在自然界只有痕量，它的性质只能靠研究极少量人工制造的同位素，或者靠理论计算来了解。电离能是从价层移走一个电子所需的能量，是影响化学行为最重要的性质之一。2013 年发表的这项工作用激光光谱探测砹在电离阈附近的光谱，由观察到的一系列里德伯态第一次确定了砹原子的电离能：9.31751(8) eV。",
                    "The radioactive element astatine exists only in trace amounts in nature, so its properties can be explored only by studying minute quantities of artificially produced isotopes or by calculation. The ionisation potential, the energy needed to remove one electron from the valence shell, is one of the most important properties for chemical behaviour. The work published in 2013 probes the optical spectrum of astatine near the ionisation threshold by laser spectroscopy; the observed series of Rydberg states gave the first determination of the ionisation potential of the astatine atom, 9.31751(8) eV.",
                ),
                why = L10n(
                    "作者做了新的从头算来支持实验结果。这个测量值可以作为量子化学计算砹的性质时的基准，也可以作为理论预言 117 号超重元素电离能的基准；117 号元素是砹最重的同族元素。",
                    "New ab initio calculations were performed to support the experimental result. The measured value serves as a benchmark for quantum chemistry calculations of the properties of astatine, and for the theoretical prediction of the ionisation potential of superheavy element 117, the heaviest homologue of astatine.",
                ),
                open = L10n(
                    "摘要只报道了电离能这一个量，没有由它得出关于砹的化学的具体结论。之后的进展不在这篇论文里，这里不写。",
                    "The abstract reports this one quantity and draws no specific conclusion from it about the chemistry of astatine. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(85, 117),
                papers =
                    listOf(
                        Paper(
                            "Rothe, Andreyev, Antalic, Borschevsky et al.",
                            "Measurement of the first ionization potential of astatine by laser ionization spectroscopy", "Nat. Commun. 4, 1835", 2013, "10.1038/ncomms2819",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "radium_monofluoride",
                title = L10n("一氟化镭：一种能测寿命只有几十毫秒的放射性分子的方法", "Radium monofluoride: an approach that can measure radioactive molecules lasting only tens of milliseconds"),
                tagline = L10n("在 CERN 的 ISOLDE 装置上测到了 RaF 分子能量较低的电子态。", "Low-lying electronic states of RaF molecules were measured at the ISOLDE facility at CERN."),
                prize = null,
                what = L10n(
                    "放射性分子是指其中一个或几个原子有放射性原子核的分子。镭没有稳定同位素，所以一氟化镭（RaF）一直难以研究。2020 年发表的这项工作提出一种实验方法，可以测量寿命只有几十毫秒的分子：在 CERN 的 ISOLDE 离子束装置上用共线共振电离，测量了几种同位素纯的 RaF 分子能量较低的电子态。",
                    "Radioactive molecules are molecules in which one or more atoms have a radioactive nucleus. Radium has no stable isotopes, which has impeded the study of radium monofluoride (RaF). The work published in 2020 presents an experimental approach that can measure molecules with lifetimes of just tens of milliseconds: energetically low-lying electronic states of different isotopically pure RaF molecules were measured by collinear resonance ionisation at the ISOLDE ion-beam facility at CERN.",
                ),
                why = L10n(
                    "分子光谱可以用来探索自然界的基本规律、寻找标准模型之外的新物理。放射性分子可以含有又重又变形的原子核，对宇称和时间反演破缺的效应很敏感；在含八极形变镭同位素的分子里，破坏对称性的核矩的效应会被大大增强。理论预言 RaF 的电子结构适合激光冷却；作者说，他们的结果为这种分子存在合适的激光冷却方案提供了证据。",
                    "Molecular spectroscopy offers ways to explore the fundamental laws of nature and to search for new physics beyond the standard model. Radioactive molecules can contain heavy and deformed nuclei, which makes them highly sensitive to parity- and time-reversal-violating effects; the effects of symmetry-violating nuclear moments are strongly enhanced in molecules containing octupole-deformed radium isotopes. RaF is predicted to have an electronic structure suited to laser cooling, and the authors say their results provide evidence that a suitable laser-cooling scheme exists for these molecules.",
                ),
                open = L10n(
                    "摘要报道的是电子态的测量和存在激光冷却方案的证据，没有报道激光冷却本身，也没有报道对称性破缺的测量；作者把这称为走向高精度研究的关键一步。之后的进展不在这篇论文里，这里不写。",
                    "The abstract reports the measurement of electronic states and evidence that a laser-cooling scheme exists; it reports neither laser cooling itself nor a measurement of symmetry violation. The authors call it a key step towards high-precision studies. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(88, 9),
                papers =
                    listOf(
                        Paper(
                            "Garcia Ruiz, Berger, Billowes, Binnersley et al.",
                            "Spectroscopy of short-lived radioactive molecules", "Nature 581, 396–400", 2020, "10.1038/s41586-020-2299-4",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "plutonium_superconductor",
                title = L10n("PuCoGa₅：含钚的超导体，转变温度超过 18 K", "PuCoGa₅: a plutonium superconductor with a transition temperature above 18 K"),
                tagline = L10n("转变温度约 18.5 K，比铀基、铈基重费米子体系的最高值高一个数量级。", "Its transition temperature of about 18.5 K is an order of magnitude above the highest seen in the uranium- and cerium-based heavy-fermion systems."),
                prize = null,
                what = L10n(
                    "钚的电子结构直接影响它的冶金性质，但人们对它了解得很少：钚的 5f 电子正处在局域和巡游的边界上，理论处理起来已经到了现有电子结构计算的极限。2002 年发表的这项工作在 PuCoGa₅ 里发现了超导，转变温度约 18.5 K。",
                    "The electronic structure of plutonium directly influences its metallurgical properties, yet it is poorly understood: the 5f electrons of plutonium are poised on the border between localised and itinerant, and their theoretical treatment pushes the limits of current electronic structure calculations. The work published in 2002 reports the discovery of superconductivity in PuCoGa₅, with a transition temperature of about 18.5 K.",
                ),
                why = L10n(
                    "作者认为，这种超导直接来自钚反常的电子性质，它在两类由自旋涨落导致的超导体之间架起了桥：已知的重费米子超导体和高温铜氧化物超导体。他们提出超导机理是非常规的；这样看，转变温度比铀基和铈基重费米子体系的最高值高一个数量级，也许是自然的。",
                    "The authors argue that the superconductivity results directly from plutonium's anomalous electronic properties, and that it bridges two classes of spin-fluctuation-mediated superconductors: the known heavy-fermion superconductors and the high-temperature copper oxides. They suggest that the mechanism is unconventional; seen that way, a transition temperature an order of magnitude above the highest of the uranium- and cerium-based heavy-fermion systems may be natural.",
                ),
                open = L10n(
                    "机理是作者的主张（原文用的是 argue 和 suggest），摘要没有给出证明。PuCoGa₅ 的临界电流很大，来自辐射自损伤形成的钉扎中心；作者说，要不是其中有钚这种危险材料，这对应用超导会有技术上的意义。之后的进展不在这篇论文里，这里不写。",
                    "The mechanism is the authors' argument (their words are 'argue' and 'suggest'); the abstract gives no proof. PuCoGa₅ carries a large critical current, which comes from pinning centres created by radiation-induced self damage; the authors say this would matter technologically for applied superconductivity if the hazardous material plutonium were not a constituent. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(94, 27, 31),
                papers =
                    listOf(
                        Paper(
                            "Sarrao, Morales, Thompson, Scott et al.",
                            "Plutonium-based superconductivity with a transition temperature above 18 K", "Nature 420, 297–299", 2002, "10.1038/nature01212",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "thallium_topological_insulator",
                title = L10n("TlBiSe₂：含铊的三维拓扑绝缘体", "TlBiSe₂: a three-dimensional topological insulator that contains thallium"),
                tagline = L10n("角分辨光电子能谱看到了体带隙里呈 X 形色散的表面金属态。", "Angle-resolved photoemission shows a metallic surface state with an X-shaped dispersion inside the bulk band gap."),
                prize = null,
                what = L10n(
                    "TlBiSe₂ 属于三元硫属化物，理论上曾提出这类材料可能是一类新的三维拓扑绝缘体。2010 年发表的这项工作对它做了角分辨光电子能谱，找到了直接证据：在体带隙里有一个非平庸的表面金属态，能量色散呈 X 形。",
                    "TlBiSe₂ is one of the ternary chalcogenides that theory had proposed as candidates for a new class of three-dimensional topological insulators. The work published in 2010 performed angle-resolved photoemission spectroscopy on it and found direct evidence for a nontrivial metallic surface state with an X-shaped energy dispersion within the bulk band gap.",
                ),
                why = L10n(
                    "作者说，这个结果确定无疑地表明 TlBiSe₂ 是强拓扑绝缘体，在布里渊区中心有单个狄拉克锥。观察到的体带隙是 0.35 eV，在论文发表时已知的拓扑绝缘体里最大，作者因此认为它是研究室温拓扑现象最有希望的材料。",
                    "The authors say the result establishes unambiguously that TlBiSe₂ is a strong topological insulator with a single Dirac cone at the centre of the Brillouin zone. The observed bulk band gap of 0.35 eV was the largest among the topological insulators known when the paper appeared, which in the authors' view makes it the most promising material for studying topological phenomena at room temperature.",
                ),
                open = L10n(
                    "摘要没有给出测量的温度，也没有报道室温下的拓扑现象；「最有希望」是作者的评价。之后的进展不在这篇论文里，这里不写。",
                    "The abstract gives no temperature for the measurement and reports no topological phenomenon at room temperature; 'most promising' is the authors' assessment. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(81, 83, 34),
                papers =
                    listOf(
                        Paper(
                            "Sato, Segawa, Guo, Sugawara et al.",
                            "Direct Evidence for the Dirac-Cone Topological Surface States in the Ternary Chalcogenide TlBiSe2", "Phys. Rev. Lett. 105, 136802", 2010, "10.1103/PhysRevLett.105.136802",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "polonium_simple_cubic",
                title = L10n("钋为什么是简单立方：计算说是相对论效应", "Why polonium is simple cubic: calculations point to relativity"),
                tagline = L10n("第一性原理计算把 α-Po 的简单立方结构归因于相对论的质量–速度项和达尔文项。", "Ab initio calculations trace the simple cubic structure of α-Po to the relativistic mass-velocity and Darwin terms."),
                prize = null,
                what = L10n(
                    "2007 年发表的这项工作用第一性原理电子结构计算解释 α-钋为什么偏爱简单立方结构：原因是相对论的质量–速度项和达尔文项。",
                    "The work published in 2007 uses ab initio electronic structure calculations to explain why α-polonium prefers the simple cubic structure: it is due to the relativistic mass-velocity and Darwin terms.",
                ),
                why = L10n(
                    "计算还说明了 α-钋极端的弹性各向异性：这是简单立方晶体结构本身固有的性质。作者并预言，在 1–3 GPa 的压强下它会转变成两种三方结构的混合物。",
                    "The calculations also account for the extreme elastic anisotropy of α-polonium: it is an intrinsic property of the simple cubic crystal structure. The authors predict a transformation to a mixture of two trigonal structures at pressures of 1–3 GPa.",
                ),
                open = L10n(
                    "这些都是计算的结论，压强下的转变是预言，摘要没有报道实验。这篇论文后来有一篇评论和作者的答复（Phys. Rev. Lett. 102, 079701 和 079702），它们说了什么这里没有读，也不写。",
                    "All of this is the result of calculation, and the transformation under pressure is a prediction; the abstract reports no experiment. A comment on the paper and the authors' reply were published later (Phys. Rev. Lett. 102, 079701 and 079702); what they say was not read and is not told here.",
                ),
                elements = listOf(84),
                papers =
                    listOf(
                        Paper(
                            "Legut, Friák, Šob",
                            "Why Is Polonium Simple Cubic and So Highly Anisotropic?", "Phys. Rev. Lett. 99, 016402", 2007, "10.1103/PhysRevLett.99.016402",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "protactinium_peroxo_cluster",
                title = L10n("镤：锕系化学和过渡金属化学的交汇点", "Protactinium: where actinide and transition-metal chemistry meet"),
                tagline = L10n("合成了一个镤的过氧簇；计算表明 5f 和 6d 轨道在镤的化学里参与得一样多。", "A protactinium peroxo cluster was made; calculations show the 5f and 6d orbitals taking equal part in the chemistry of protactinium."),
                prize = null,
                what = L10n(
                    "5f 和 6d 轨道在锕系元素化学里起什么作用，从这些元素被发现和合成以来一直受到关注。相对论效应使这两种轨道的能量沿锕系从左到右发生变化；5f 和 6d 的原子态在镤这里能量交叉，所以镤可能是过渡金属化学和锕系化学的交汇点。2018 年发表的这项工作报道合成了一个镤的过氧簇 A₆(Pa₄O(O₂)₆F₁₂)（A 是 Rb、Cs 或 (CH₃)₄N），它是在寻找锕系多金属氧酸盐的过程中得到的。",
                    "The role of the 5f and 6d orbitals in the chemistry of the actinides has been of interest since these elements were discovered and made. Relativistic effects change the energies of the two kinds of orbital across the series; the 5f and 6d atomic states cross in energy at protactinium, which makes it a potential intersection between transition-metal and actinide chemistry. The work published in 2018 reports the synthesis of a protactinium peroxo cluster, A₆(Pa₄O(O₂)₆F₁₂) with A = Rb, Cs or (CH₃)₄N, formed in pursuit of an actinide polyoxometalate.",
                ),
                why = L10n(
                    "密度泛函理论水平的量子化学计算表明，5f 和 6d 轨道在镤的化学里参与的程度相等，而更重的锕系元素里 5f 轨道的参与越来越多。作者说，早期锕系元素成键轨道特征的这种周期性变化，突出了 5f 轨道对它们的反应性和化学结构的影响。",
                    "Quantum chemical calculations at the density functional theory level show equal participation of the 5f and 6d orbitals in the chemistry of protactinium, and increasing 5f participation for the heavier actinides. The authors say these periodic changes in the orbital character of the bonding in the early actinides highlight the influence of the 5f orbitals on their reactivity and chemical structure.",
                ),
                open = L10n(
                    "轨道参与的程度是计算的结论。摘要说这个簇是在寻找锕系多金属氧酸盐时得到的，没有说是否得到了多金属氧酸盐。之后的进展不在这篇论文里，这里不写。",
                    "The orbital participation is a result of calculation. The abstract says the cluster was formed in pursuit of an actinide polyoxometalate and does not say whether one was obtained. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(91),
                papers =
                    listOf(
                        Paper(
                            "Wilson, De Sio, Vallet",
                            "Protactinium and the intersection of actinide and transition metal chemistry", "Nat. Commun. 9, 622", 2018, "10.1038/s41467-018-02972-z",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "neptunium_organometallic",
                title = L10n("镎(III) 的金属有机化合物：三个新分子", "Organometallic neptunium(III): three new compounds"),
                tagline = L10n("超铀元素的金属有机化学沉寂多年，这项工作合成并表征了三个 Np(III) 化合物。", "The organometallic chemistry of the transuranic elements had lain dormant; this work makes and characterises three Np(III) compounds."),
                prize = null,
                what = L10n(
                    "研究超铀元素的金属有机配合物，可以了解金属–配体成键里的共价成分；超铀锕系离子和较轻的镧系离子之间的细微差别，对有效处理核废料有根本的重要性。铀的金属有机化学集中在 U(III) 上并有很大进展，超铀元素的在技术上难得多，一直沉寂；镎的主要限于 Np(IV)。2016 年发表的这项工作报道合成了三个新的 Np(III) 金属有机化合物，并表征了它们的分子结构和电子结构。",
                    "Transuranic organometallic complexes give insight into the covalent contributions to metal–ligand bonding; the subtle differences between the transuranium actinide ions and their lighter lanthanide counterparts are of fundamental importance for the effective remediation of nuclear waste. The organometallic chemistry of uranium has focused on U(III) and advanced greatly; that of the transuranics is technically far more challenging and had remained dormant, and for neptunium it was limited mainly to Np(IV). The work published in 2016 reports the synthesis of three new Np(III) organometallic compounds and the characterisation of their molecular and electronic structures.",
                ),
                why = L10n(
                    "这些研究提示，Np(III) 配合物可能成为单分子磁体，更低的氧化态 Np(II) 在化学上是可以达到的。和镧系的类似物相比，在关键的 Np(III) 轨道里观察到显著的 d 电子和 f 电子贡献。",
                    "The studies suggest that Np(III) complexes could act as single-molecule magnets and that the lower oxidation state Np(II) is chemically accessible. In comparison with lanthanide analogues, significant d- and f-electron contributions to key Np(III) orbitals are observed.",
                ),
                open = L10n(
                    "单分子磁体和 Np(II) 在摘要里都只是「提示」，没有说已经做出来。之后的进展不在这篇论文里，这里不写。",
                    "The single-molecule magnet and Np(II) are both suggestions in the abstract; neither is said to have been made. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(93),
                papers =
                    listOf(
                        Paper(
                            "Dutkiewicz, Farnaby, Apostolidis, Colineau et al.",
                            "Organometallic neptunium(III) complexes", "Nat. Chem. 8, 797–802", 2016, "10.1038/nchem.2520",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "nobelium_laser_spectroscopy",
                title = L10n("锘：一次一个原子的激光光谱", "Nobelium: laser spectroscopy one atom at a time"),
                tagline = L10n("找到了锘原子的基态跃迁，并得到它的电离能的上限。", "The ground-state transition of the nobelium atom was identified, and an upper limit obtained for its ionisation potential."),
                prize = null,
                what = L10n(
                    "超镄元素（原子序数大于 100）的原子结构在实验上一直是未知的：这些放射性元素靠核聚变反应产生，每秒最多只有几个原子，而且必须在产生之后立刻研究，所以一直没法做光学光谱。2016 年发表的这项工作报道了对锘（102 号）一次一个原子的激光共振电离光谱，找到了它从 ¹S₀ 到 ¹P₁ 的基态跃迁；再结合观察到的一个里德伯系的数据，得到了锘的电离能的上限。",
                    "The atomic structure of the transfermium elements (atomic numbers above 100) had been experimentally unknown: these radioactive elements are produced in nuclear fusion reactions at a few atoms per second at most and must be studied immediately after they are made, which had ruled out optical spectroscopy. The work published in 2016 reports laser resonance ionisation spectroscopy of nobelium (element 102) one atom at a time and identifies its ground-state transition from ¹S₀ to ¹P₁; combined with data from an observed Rydberg series, this gives an upper limit for the ionisation potential of nobelium.",
                ),
                why = L10n(
                    "作者说，这样直接用激光激发外层电子得到的准确结果，目前最好的、包含量子电动力学效应的相对论多体计算还达不到，因为这类复杂体系的跃迁能量在模型里有很大的不确定度。这项工作为高精度测量比锘更重的元素的各种原子和原子核性质打开了门，也推动今后的理论工作。",
                    "The authors say that such accurate results from direct laser excitation of outer-shell electrons cannot be reached by state-of-the-art relativistic many-body calculations that include quantum electrodynamic effects, because the modelled transition energies of such complex systems carry large uncertainties. The work opens the door to high-precision measurements of atomic and nuclear properties of elements heavier than nobelium and motivates future theory.",
                ),
                open = L10n(
                    "摘要给出的是电离能的上限，不是数值；跃迁的能量摘要里没有写。之后的进展不在这篇论文里，这里不写。",
                    "The abstract gives an upper limit for the ionisation potential, not a value, and does not state the energy of the transition. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(102),
                papers =
                    listOf(
                        Paper(
                            "Laatiaoui, Lauth, Backe, Block et al.",
                            "Atom-at-a-time laser resonance ionization spectroscopy of nobelium", "Nature 538, 495–498", 2016, "10.1038/nature19345",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "lawrencium_ionization",
                title = L10n("铹的第一电离能：一次一个原子测出来", "Lawrencium's first ionisation potential: measured one atom at a time"),
                tagline = L10n("用半衰期 27 秒的 ²⁵⁶Lr 测得 4.96 eV，和相对论计算的预言一致。", "Measured with ²⁵⁶Lr, half-life 27 seconds: 4.96 eV, in agreement with the relativistic prediction."),
                prize = null,
                what = L10n(
                    "元素的化学性质主要由价层电子的排布决定。相对论效应影响第六周期重元素的电子结构，到第七周期（包括锕系）急剧增强，甚至影响基态的电子排布。第一电离能是从中性原子移走一个价电子所需的能量，它反映最外层的电子排布。2015 年发表的这项工作报道，最重的锕系元素铹（103 号）的第一电离能的实验值是 4.96 eV（+0.08 / −0.07）。测量用的是 ²⁵⁶Lr（半衰期 27 秒），装置是高效的表面电离离子源和放射性同位素探测系统，接在质量分离器上。",
                    "The chemical properties of an element are governed mainly by the configuration of its valence electrons. Relativistic effects influence the electronic structure of the heavy elements of the sixth row and increase dramatically in the seventh, including the actinides, even affecting ground-state configurations. The first ionisation potential, the energy needed to remove one valence electron from a neutral atom, reflects the outermost configuration. The work published in 2015 reports an experimental value of 4.96 eV (+0.08 / −0.07) for the heaviest actinide, lawrencium (element 103). It was measured with ²⁵⁶Lr (half-life 27 seconds), using an efficient surface ion source and a radioisotope detection system coupled to a mass separator.",
                ),
                why = L10n(
                    "测量值和这项工作里用相对论计算预言的 4.963(15) eV 非常一致。作者说，这为理论计算提供了可靠的基准，也为一次一个原子地测量超重元素（锕系后元素）的第一电离能开了路。",
                    "The measured value agrees excellently with the 4.963(15) eV predicted in the same work by state-of-the-art relativistic calculations. The authors say this gives theory a reliable benchmark and opens the way to measuring the first ionisation potentials of superheavy elements (the transactinides) one atom at a time.",
                ),
                open = L10n(
                    "摘要没有说这个数值对应哪一种基态电子排布。之后的进展不在这篇论文里，这里不写。",
                    "The abstract does not say which ground-state configuration the value corresponds to. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(103),
                papers =
                    listOf(
                        Paper(
                            "Sato, Asai, Borschevsky, Stora et al.",
                            "Measurement of the first ionization potential of lawrencium, element 103", "Nature 520, 209–211", 2015, "10.1038/nature14342",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "seaborgium_carbonyl",
                title = L10n("𬭳的羰基配合物：一次一个原子的化学", "A seaborgium carbonyl complex: chemistry one atom at a time"),
                tagline = L10n("106 号元素的羰基配合物，挥发性和钼、钨的六羰基配合物相同。", "A carbonyl complex of element 106 is as volatile as the hexacarbonyls of molybdenum and tungsten."),
                prize = null,
                what = L10n(
                    "研究锕系后元素的实验可以为化学理论提供基准，也检验周期表趋势的预言能力。此前在气相化学反应里合成的，都是锕系后元素处于最高氧化态的简单无机化合物；一次只有一个原子的产率、很短的半衰期和苛刻的实验条件，限制了能做出来的化合物的数目。2014 年发表的这项工作把先在短寿命的钼、钨同位素上试过的气相羰基化技术，用来制备 106 号元素𬭳的羰基配合物。",
                    "Experiments on the transactinide elements give chemical theory benchmark results and test the predictive power of trends in the periodic table. Until then, gas-phase reactions had given only simple inorganic compounds with the transactinide in its highest oxidation state; single-atom production rates, short half-lives and harsh experimental conditions limited the number of compounds within reach. The work published in 2014 applies a gas-phase carbonylation technique, tested beforehand on short-lived isotopes of molybdenum and tungsten, to prepare a carbonyl complex of seaborgium, element 106.",
                ),
                why = L10n(
                    "这个挥发性的𬭳配合物，挥发性以及和二氧化硅表面的反应性，都和较轻的同族元素钼、钨的六羰基配合物相同。把产物的吸附焓和理论预言、和较轻同族元素的数据相比，支持它的组成是 Sg(CO)₆。",
                    "The volatile seaborgium complex showed the same volatility and the same reactivity with a silicon dioxide surface as the hexacarbonyl complexes of the lighter homologues molybdenum and tungsten. Comparing the product's adsorption enthalpy with theoretical predictions and with data for the lighter congeners supported the formulation Sg(CO)₆.",
                ),
                open = L10n(
                    "Sg(CO)₆ 这个组成是由吸附焓的比较「支持」的，摘要没有说直接测定了结构。之后的进展不在这篇论文里，这里不写。",
                    "The formulation Sg(CO)₆ is 'supported' by the comparison of adsorption enthalpies; the abstract does not say that a structure was determined directly. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(106, 42, 74),
                papers =
                    listOf(
                        Paper(
                            "Even, Yakushev, Düllmann, Haba et al.",
                            "Synthesis and detection of a seaborgium carbonyl complex", "Science 345, 1491–1493", 2014, "10.1126/science.1255720",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "hassium_tetroxide",
                title = L10n("𬭶的化学：七个原子生成挥发性的氧化物", "The chemistry of hassium: seven atoms give a volatile oxide"),
                tagline = L10n("探测到的七个 108 号元素的原子立刻被氧化成挥发性很高的氧化物，行为和锇相似。", "The seven detected atoms of element 108 are oxidised at once to a highly volatile oxide and behave like osmium."),
                prize = null,
                what = L10n(
                    "周期表给元素的化学性质分类，但对最重的锕系后元素，这种作用到了极限：价电子层上越来越强的相对论效应，会使化学性质偏离已知的趋势。104 号和 105 号元素的化学性质确实受相对论效应影响，106 号和 107 号则符合它们在周期表里的位置。2002 年发表的这项工作报道了对 108 号元素𬭶的化学分离和表征，一共只探测到七个原子，是 ²⁶Mg 和 ²⁴⁸Cm 的聚变反应生成的 ²⁶⁹Hs 和 ²⁷⁰Hs。",
                    "The periodic table classifies the chemical properties of the elements, but for the heaviest ones, the transactinides, this role reaches its limits: increasingly strong relativistic effects on the valence shells can make chemical properties deviate from known trends. For elements 104 and 105 relativistic effects do influence the chemistry, whereas elements 106 and 107 behave as their positions in the table suggest. The work published in 2002 reports the chemical separation and characterisation of element 108, hassium, with only seven atoms detected: ²⁶⁹Hs and ²⁷⁰Hs from the fusion of ²⁶Mg with ²⁴⁸Cm.",
                ),
                why = L10n(
                    "𬭶原子立刻被氧化成一种挥发性很高的氧化物，推测是 HsO₄。作者测定了它在探测器表面上的吸附焓，和同样条件下测得的四氧化锇 OsO₄ 的吸附焓相当。这说明𬭶和较轻的同族元素锇化学性质相似，符合它在周期表第 8 族的位置。",
                    "The hassium atoms are immediately oxidised to a highly volatile oxide, presumably HsO₄. The authors determine its enthalpy of adsorption on their detector surface and find it comparable to that of osmium tetroxide, OsO₄, measured under identical conditions. This is evidence that hassium and its lighter homologue osmium are chemically similar, as expected from hassium's position in group 8.",
                ),
                open = L10n(
                    "氧化物的化学式在摘要里是「推测是 HsO₄」。之后的进展不在这篇论文里，这里不写。",
                    "In the abstract the formula of the oxide is 'presumably HsO₄'. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(108, 76, 96, 12),
                papers =
                    listOf(
                        Paper(
                            "Düllmann, Brüchle, Dressler, Eberhardt et al.",
                            "Chemical investigation of hassium (element 108)", "Nature 418, 859–862", 2002, "10.1038/nature00980",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "copernicium_adsorption",
                title = L10n("112 号元素鿔：两个原子的化学", "Element 112, copernicium: chemistry with two atoms"),
                tagline = L10n("两个 ²⁸³112 原子吸附在金表面上：很容易挥发，又和氡不同，和金有金属性的相互作用。", "Two atoms of ²⁸³112 adsorbed on gold: very volatile and, unlike radon, in a metallic interaction with the surface."),
                prize = null,
                what = L10n(
                    "相对论效应会强烈影响最重元素的化学性质。112 号元素有闭壳层的电子结构，外层 s 轨道是填满的，所以它可能特别容易偏离第 12 族应有的性质趋势；最早的实验得出它不像较轻的同族元素汞，但那些实验的产生和鉴定方法使结论受到怀疑。2007 年发表的这项工作给出了更可靠的化学表征：短寿命的 ²⁸⁷114 发生 α 衰变，生成两个 ²⁸³112 原子（²⁸⁷114 本身由 ⁴⁸Ca 和 ²⁴²Pu 的聚变反应生成），这两个原子吸附在金的表面上。",
                    "Relativistic effects can strongly influence the chemical properties of the heaviest elements. Element 112 has a closed-shell electronic structure with a filled outer s orbital, which may make it particularly prone to deviate from the trends expected in group 12; first experiments concluded that it does not behave like its lighter homologue mercury, but the production and identification methods cast doubt on that result. The work published in 2007 gives a more reliable chemical characterisation: two atoms of ²⁸³112 were produced through the alpha decay of the short-lived ²⁸⁷114 (itself formed in the fusion of ⁴⁸Ca with ²⁴²Pu) and adsorbed on a gold surface.",
                ),
                why = L10n(
                    "把 ²⁸³112 的吸附特性直接和汞、和稀有气体氡相比，作者发现 112 号元素很容易挥发，而且和氡不同，它和金表面有金属性的相互作用。这些吸附特性确定了 112 号元素是典型的第 12 族元素。作者说，成功产生它也确定无疑地表明，由 ⁴⁸Ca 引发的、和锕系元素的核聚变反应可以走向超重元素的稳定岛。",
                    "Comparing the adsorption of ²⁸³112 directly with that of mercury and of the noble gas radon, the authors find that element 112 is very volatile and, unlike radon, shows a metallic interaction with the gold surface. These characteristics establish element 112 as a typical element of group 12. Its successful production, the authors say, also establishes unambiguously the approach to the island of stability of superheavy elements through ⁴⁸Ca-induced nuclear fusion reactions with actinides.",
                ),
                open = L10n(
                    "结论建立在两个原子上。摘要里只把它叫作 112 号元素；鿔是这个元素现在的名字。之后的进展不在这篇论文里，这里不写。",
                    "The conclusion rests on two atoms. The abstract calls it only element 112; copernicium is the element's present name. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(112, 80, 86, 114),
                papers =
                    listOf(
                        Paper(
                            "Eichler, Aksenov, Belozerov, Bozhikov et al.",
                            "Chemical characterization of element 112", "Nature 447, 72–75", 2007, "10.1038/nature05761",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "tennessine_synthesis",
                title = L10n("117 号元素：钙-48 和锫-249 聚变合成", "Element 117: made by fusing calcium-48 with berkelium-249"),
                tagline = L10n("⁴⁸Ca 和 ²⁴⁹Bk 的聚变反应生成了 ²⁹³117 和 ²⁹⁴117。", "Fusion of ⁴⁸Ca with ²⁴⁹Bk produced the isotopes ²⁹³117 and ²⁹⁴117."),
                prize = null,
                what = L10n(
                    "2010 年发表的这项工作报道发现了原子序数为 117 的新化学元素。同位素 ²⁹³117 和 ²⁹⁴117 是在 ⁴⁸Ca 和 ²⁴⁹Bk 的聚变反应里产生的；用杜布纳充气反冲分离器鉴定出了包含 11 个新原子核的衰变链。",
                    "The work published in 2010 reports the discovery of a new chemical element with atomic number 117. The isotopes ²⁹³117 and ²⁹⁴117 were produced in fusion reactions between ⁴⁸Ca and ²⁴⁹Bk, and decay chains involving 11 new nuclei were identified with the Dubna gas-filled recoil separator.",
                ),
                why = L10n(
                    "测得的衰变性质表明，原子序数不小于 111 的较重同位素稳定性明显升高。作者说，这验证了人们寻找已久的超重核「稳定岛」的设想。",
                    "The measured decay properties show a strong rise of stability for the heavier isotopes with atomic number 111 and above. The authors say this validates the concept of the long-sought island of enhanced stability for superheavy nuclei.",
                ),
                open = L10n(
                    "摘要没有给出产生了多少个原子，也没有给出半衰期。摘要里只把它叫作原子序数 117 的元素；鿬是这个元素现在的名字。之后的进展不在这篇论文里，这里不写。",
                    "The abstract gives neither the number of atoms produced nor any half-life. It calls the element only by its atomic number, 117; tennessine is its present name. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(117, 97, 20),
                papers =
                    listOf(
                        Paper(
                            "Oganessian, Abdullin, Bailey, Benker et al.",
                            "Synthesis of a New Element with Atomic Number Z = 117", "Phys. Rev. Lett. 104, 142502", 2010, "10.1103/PhysRevLett.104.142502",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "francium_charge_radii",
                title = L10n("钫：用激光量缺中子同位素的原子核", "Francium: measuring neutron-deficient nuclei with lasers"),
                tagline = L10n("共线共振电离光谱测了 ²⁰²⁻²⁰⁵Fr 的磁矩和同位素位移。", "Collinear resonance ionisation spectroscopy gave the magnetic moments and isotope shifts of ²⁰²⁻²⁰⁵Fr."),
                prize = null,
                what = L10n(
                    "2013 年发表的这项工作在欧洲核子研究中心的 ISOLDE，用共线共振电离光谱测量了缺中子的钫同位素 ²⁰²Fr 到 ²⁰⁵Fr 的磁矩和同位素位移。对 ²⁰²Fr，从产生到探测的效率测得是 1%；非共振电离和碰撞电离造成的本底，保持在每 10⁵ 个束流粒子不到一个离子。",
                    "The work published in 2013 measured the magnetic moments and isotope shifts of the neutron-deficient francium isotopes ²⁰²Fr to ²⁰⁵Fr at ISOLDE-CERN using collinear resonance ionisation spectroscopy. A production-to-detection efficiency of 1% was measured for ²⁰²Fr, and the background from non-resonant and collisional ionisation was kept below one ion in 10⁵ beam particles.",
                ),
                why = L10n(
                    "把测得的电荷半径和球形液滴模型的预言相比，作者得出结论：基态波函数一直到 ²⁰⁵Fr 都保持球形，在 ²⁰³Fr（中子数 116）观察到偏离。",
                    "Comparing the measured charge radii with the predictions of the spherical droplet model, the authors conclude that the ground-state wave function remains spherical down to ²⁰⁵Fr, with a departure observed in ²⁰³Fr (116 neutrons).",
                ),
                open = L10n(
                    "摘要没有给出磁矩和电荷半径的数值。之后的进展不在这篇论文里，这里不写。",
                    "The abstract gives no values for the magnetic moments or the charge radii. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(87),
                papers =
                    listOf(
                        Paper(
                            "Flanagan, Lynch, Billowes, Bissell et al.",
                            "Collinear Resonance Ionization Spectroscopy of Neutron-Deficient Francium Isotopes", "Phys. Rev. Lett. 111, 212501", 2013, "10.1103/PhysRevLett.111.212501",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "americium_covalency",
                title = L10n("镅和氯之间的共价性：西博格 1954 年的假说", "Covalency between americium and chlorine: Seaborg's 1954 hypothesis"),
                tagline = L10n("X 射线吸收谱和计算定量了 AmCl₆³⁻ 里 Am–Cl 键的共价成分。", "X-ray absorption spectroscopy and calculations quantify the covalent part of the Am–Cl bond in AmCl₆³⁻."),
                prize = null,
                what = L10n(
                    "共价性（轨道混合）对几乎所有化合物和材料的化学、物理性质都起核心作用，但很难测量，靠估计和推断常常引起激烈争论。1954 年西博格和合作者提出，5f 轨道的共价性是镅在氯化物基质里行为独特的原因之一，由此引出了 60 年的争议。2017 年发表的这项工作用配体 K 边 X 射线吸收谱和电子结构计算，定量 AmCl₆³⁻ 里 Am–Cl 相互作用的共价成键程度；作者说这可以说是最难研究的体系之一。",
                    "Covalency (orbital mixing) plays a central part in the chemical and physical properties of almost any compound or material, yet it is hard to measure, and estimating or inferring it often leads to fierce debate. In 1954 Seaborg and co-workers proposed that covalency from the 5f orbitals contributed to the unique behaviour of americium in chloride matrices, which sparked a 60-year controversy. The work published in 2017 uses ligand K-edge X-ray absorption spectroscopy and electronic structure calculations to quantify the covalent bonding of the Am–Cl interaction in AmCl₆³⁻, arguably one of the most difficult systems to study.",
                ),
                why = L10n(
                    "作者观察到 5f 和 6d 轨道都和 Cl 3p 轨道混合，其中 6d 轨道的贡献更大。和等电子的 EuCl₆³⁻ 比较表明，Cl 3p 和 Eu(III) 5d 轨道混合的量，与 Am(III) 6d 轨道的相近。同时，结果证实了西博格 1954 年的假说：Am(III) 5f 轨道的共价性比 Eu(III) 4f 轨道的混合更显著。",
                    "The authors observe mixing of both the 5f and the 6d orbitals with the Cl 3p orbitals, with the 6d contribution the more substantial. Comparison with the isoelectronic EuCl₆³⁻ indicates that the amount of Cl 3p mixing with the Eu(III) 5d orbitals is similar to that with the Am(III) 6d orbitals. Meanwhile the results confirm Seaborg's 1954 hypothesis that Am(III) 5f-orbital covalency is more substantial than 4f-orbital mixing for Eu(III).",
                ),
                open = L10n(
                    "摘要没有给出轨道混合的数值。之后的进展不在这篇论文里，这里不写。",
                    "The abstract gives no figures for the orbital mixing. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(95, 17, 63),
                papers =
                    listOf(
                        Paper(
                            "Cross, Su, Batista, Cary et al.",
                            "Covalency in Americium(III) Hexachloride", "J. Am. Chem. Soc. 139, 8667–8677", 2017, "10.1021/jacs.7b03755",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "fermium_charge_radii",
                title = L10n("镄的原子核有多大：沿同位素链的激光光谱", "How big a fermium nucleus is: laser spectroscopy along the isotopic chain"),
                tagline = L10n("多种核模型的预言彼此一致，提示和较轻的核相比，壳效应对核大小的影响减弱了。", "The consistency of the nuclear models' predictions suggests that shell effects matter less for the size than in lighter nuclei."),
                prize = null,
                what = L10n(
                    "原子核的壳层结构决定了质子数在 100 上下及以上的最重核素的稳定性和存在的极限；壳效应也影响原子核的大小和形状。但是，把最重的天然核素和人工产生的超重元素连起来的重锕系元素，电荷半径和核矩的实验信息很少。2024 年发表的这项工作沿镄（100 号）的同位素链做了激光光谱测量，并把锘（102 号）同位素链的数据扩展到一个关键区域。作者用多种产生方案和不同的先进技术测定原子跃迁的同位素位移，再从中得出原子核均方电荷半径的变化。",
                    "Nuclear shell structure determines the stability and the limits of existence of the heaviest nuclides, those with proton numbers of about 100 and above; shell effects also affect the sizes and shapes of nuclei. Yet experimental information on the charge radii and nuclear moments of the heavy actinides, which link the heaviest naturally abundant nuclides with the artificially produced superheavy elements, is sparse. The work published in 2024 presents laser spectroscopy along the isotopic chain of fermium (element 100) and extends the data for nobelium (element 102) across a key region. Several production schemes and different advanced techniques were used to determine isotope shifts in atomic transitions, from which changes in the nuclear mean-square charge radii were extracted.",
                ),
                why = L10n(
                    "一系列基于能量密度泛函的核模型，很好地再现了观察到的核大小的平滑演变。作者说，模型预言的高度一致，以及对不同同位素的预言彼此相似，都提示这里进入了一个新的区域：和较轻的原子核相比，壳效应对大小的影响减弱了。",
                    "A range of nuclear models based on energy density functionals reproduce well the observed smooth evolution of the nuclear size. The remarkable consistency of the model predictions and the similarity of the predictions for different isotopes both suggest, the authors say, a transition to a regime in which shell effects have a diminished effect on the size compared with lighter nuclei.",
                ),
                open = L10n(
                    "摘要没有列出测了哪些同位素，也没有给出半径的数值。之后的进展不在这篇论文里，这里不写。",
                    "The abstract neither lists the isotopes measured nor gives values for the radii. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(100, 102),
                papers =
                    listOf(
                        Paper(
                            "Warbinek, Rickert, Raeder, Albrecht-Schönzart et al.",
                            "Smooth trends in fermium charge radii and the impact of shell effects", "Nature 634, 1075–1079", 2024, "10.1038/s41586-024-08062-z",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "heavy_actinide_ionization",
                title = L10n("镄、钔、锘、铹的第一电离能：锕系到铹结束", "First ionisation potentials of Fm, Md, No and Lr: the actinide series ends at lawrencium"),
                tagline = L10n("电离能随 5f 轨道填充而升高，到锘填满，铹的最低。", "The ionisation potential rises as the 5f orbital fills, the orbital is full at nobelium, and lawrencium has the lowest."),
                prize = null,
                what = L10n(
                    "2018 年发表的这项工作报道了重锕系元素镄（100 号）、钔（101 号）、锘（102 号）和铹（103 号）的第一电离能。方法以表面电离过程为基础，和在线质量分离技术联用，一次只有一个原子。测得的数值和与测量同时做的相对论计算的预言符合得很好。",
                    "The work published in 2018 reports the first ionisation potentials of the heavy actinides fermium (element 100), mendelevium (101), nobelium (102) and lawrencium (103). The method is based on a surface ionisation process coupled to online mass separation, one atom at a time. The measured values agree well with those predicted by relativistic calculations performed alongside the measurements.",
                ),
                why = L10n(
                    "和镧系元素里早已确立的规律相似，重锕系元素的第一电离能到锘为止随 5f 轨道的填充而升高，铹的则是锕系里最低的。作者说，这清楚地表明 5f 轨道在锘填满，电子排布是 [Rn]5f¹⁴7s²，而铹在锘的原子实之外有一个束缚很弱的电子；和镧系类比，结果明确证实锕系到铹结束。",
                    "As is well established for the lanthanides, the first ionisation potentials of the heavy actinides increase up to nobelium as the 5f orbital fills, while that of lawrencium is the lowest among the actinides. The authors say this clearly demonstrates that the 5f orbital is full at nobelium, with the configuration [Rn]5f¹⁴7s², and that lawrencium has a weakly bound electron outside the nobelium core; by analogy with the lanthanides, the results unequivocally verify that the actinide series ends with lawrencium.",
                ),
                open = L10n(
                    "摘要没有给出四个电离能的数值。之后的进展不在这篇论文里，这里不写。",
                    "The abstract does not give the four values. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(100, 101, 102, 103),
                papers =
                    listOf(
                        Paper(
                            "Sato, Asai, Borschevsky, Beerwerth et al.",
                            "First Ionization Potentials of Fm, Md, No, and Lr: Verification of Filling-Up of 5f Electrons and Confirmation of the Actinide Series", "J. Am. Chem. Soc. 140, 14609–14613", 2018, "10.1021/jacs.8b09068",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "rutherfordium_fluoride",
                title = L10n("104 号元素𬬻的氟配合：和锆、铪不一样", "Fluoride complexation of element 104, rutherfordium: unlike zirconium and hafnium"),
                tagline = L10n("一次一个原子的阴离子交换色谱：𬬻在氢氟酸里的吸附行为和同族的锆、铪很不相同。", "Anion-exchange chromatography one atom at a time: in hydrofluoric acid rutherfordium adsorbs quite differently from zirconium and hafnium."),
                prize = null,
                what = L10n(
                    "2004 年发表的这项工作用阴离子交换色谱，一次一个原子地研究了 104 号元素𬬻的氟配合。𬬻由 ²⁴⁸Cm(¹⁸O,5n)²⁶¹Rf 反应产生。作者在 1.9–13.9 M 的氢氟酸里考察了𬬻的阴离子交换色谱行为，同时考察了第 4 族元素锆和铪，它们分别由 ¹⁸O 引发的、在锗靶和钆靶上的反应产生。",
                    "The work published in 2004 studies the fluoride complexation of element 104, rutherfordium, by anion-exchange chromatography on an atom-at-a-time scale. The rutherfordium was produced in the reaction ²⁴⁸Cm(¹⁸O,5n)²⁶¹Rf. Its anion-exchange behaviour was investigated in 1.9–13.9 M hydrofluoric acid together with that of the group 4 elements zirconium and hafnium, produced in ¹⁸O-induced reactions on germanium and gadolinium targets respectively.",
                ),
                why = L10n(
                    "结果发现，𬬻在阴离子交换树脂上的吸附行为和锆、铪很不相同。作者认为这提示相对论效应影响了𬬻的氟配合。",
                    "The adsorption of rutherfordium on the anion-exchange resin was found to be quite different from that of zirconium and hafnium, which the authors take to suggest an influence of relativistic effects on its fluoride complexation.",
                ),
                open = L10n(
                    "相对论效应的影响在摘要里是「提示」；摘要没有说𬬻形成的是哪一种氟配合物。之后的进展不在这篇论文里，这里不写。",
                    "The influence of relativistic effects is a suggestion in the abstract, which does not say which fluoride complex rutherfordium forms. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(104, 40, 72, 9),
                papers =
                    listOf(
                        Paper(
                            "Haba, Tsukada, Asai, Toyoshima et al.",
                            "Fluoride Complexation of Element 104, Rutherfordium", "J. Am. Chem. Soc. 126, 5219–5224", 2004, "10.1021/ja031824u",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "dubnium_oxychloride",
                title = L10n("105 号元素𬭊的挥发性化合物：DbOCl₃", "A volatile compound of element 105, dubnium: DbOCl₃"),
                tagline = L10n("单个𬭊原子生成氯氧化物；挥发性顺序是 NbOCl₃ > TaOCl₃ ≥ DbOCl₃。", "Single dubnium atoms form the oxychloride; the volatility runs NbOCl₃ > TaOCl₃ ≥ DbOCl₃."),
                prize = null,
                what = L10n(
                    "2021 年发表的这项工作用在线气相色谱技术，在 350–600 °C 的温度范围里研究了单个 105 号元素𬭊原子以挥发性的氯氧化物形式的生成和化学表征。",
                    "The work published in 2021 uses on-line gas-phase chromatography, in the temperature range 350–600 °C, to investigate the formation and chemical characterisation of single atoms of dubnium, element 105, in the form of its volatile oxychloride.",
                ),
                why = L10n(
                    "在完全相同的化学条件下和周期表第 5 族较轻的同族元素做比较，清楚地表明挥发性的顺序是 NbOCl₃ > TaOCl₃ ≥ DbOCl₃。作者由实验结果导出了 DbOCl₃ 的热化学数据，并说这项研究为锕系后元素化学性质的理论计算提供了可靠的实验信息。",
                    "Comparative studies with the lighter homologues of group 5 under exactly the same chemical conditions clearly indicate the volatility sequence NbOCl₃ > TaOCl₃ ≥ DbOCl₃. From the results the authors derive thermochemical data for DbOCl₃, and they say the study delivers reliable experimental information for theoretical calculations of the chemical properties of the transactinides.",
                ),
                open = L10n(
                    "摘要没有给出热化学数据的数值。之后的进展不在这篇论文里，这里不写。",
                    "The abstract does not give the thermochemical values. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(105, 41, 73),
                papers =
                    listOf(
                        Paper(
                            "Chiera, Sato, Eichler, Tomitsuka et al.",
                            "Chemical Characterization of a Volatile Dubnium Compound, DbOCl3", "Angew. Chem. Int. Ed. 60, 17871–17874", 2021, "10.1002/anie.202102808",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "bohrium_oxychloride",
                title = L10n("107 号元素𬭛的化学：六个原子", "The chemistry of element 107, bohrium: six atoms"),
                tagline = L10n("六个𬭛原子以氯氧化物的形式被分离和表征，行为符合它在周期表里的位置。", "Six atoms of bohrium were separated and characterised as the oxychloride; they behave as the element's place in the table suggests."),
                prize = null,
                what = L10n(
                    "周期表的排列突出了元素化学性质的相似，这反映它们的电子结构。但对最重的元素，预期性质的周期性会出现偏离：在原子核附近出现概率大的轨道里，电子被很大的核电荷加速到相对论速度，束缚能增大，轨道收缩；这使核电荷被屏蔽得更有效，外层的 d 和 f 轨道相应地变得不稳定。104 号和 105 号元素里，相对论效应打断了所在各族的特征趋势，106 号元素则符合预期的周期性。2000 年发表的这项工作报道了对六个 107 号元素𬭛原子的化学分离和表征，形式是它的氯氧化物。",
                    "The arrangement of the periodic table highlights resemblances in chemical properties, which reflect electronic structure. For the heaviest elements, deviations from periodicity are expected: electrons in orbitals with a high probability density near the nucleus are accelerated by the large nuclear charge to relativistic velocities, which increases their binding energies and contracts the orbitals; the nuclear charge is then screened more efficiently and the outer d and f orbitals are destabilised. For elements 104 and 105 relativistic effects interrupt the characteristic trends of their columns, whereas element 106 behaves in accordance with the expected periodicity. The work published in 2000 reports the chemical separation and characterisation of six atoms of element 107, bohrium, in the form of its oxychloride.",
                ),
                why = L10n(
                    "作者发现，这种化合物的挥发性比同族较轻元素的氯氧化物低。这证实了相对论计算的预言：𬭛和 106 号元素一样，行为与根据它在周期表里的位置所预期的相符。",
                    "The authors find the compound less volatile than the oxychlorides of the lighter elements of its group, confirming relativistic calculations which predict that bohrium, like element 106, behaves as expected from its position in the periodic table.",
                ),
                open = L10n(
                    "摘要没有写出氯氧化物的化学式，也没有点出较轻的同族元素是哪几个。之后的进展不在这篇论文里，这里不写。",
                    "The abstract neither writes out the formula of the oxychloride nor names the lighter elements of the group. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(107),
                papers =
                    listOf(
                        Paper(
                            "Eichler, Brüchle, Dressler, Düllmann et al.",
                            "Chemical characterization of bohrium (element 107)", "Nature 407, 63–65", 2000, "10.1038/35024044",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "nihonium_moscovium_adsorption",
                title = L10n("鿭和镆的化学：各自比同族的铊、铋更难吸附，比相邻的鿔、𫓧更活泼", "The chemistry of nihonium and moscovium: each adsorbs more weakly than its homologue (thallium, bismuth) and is more reactive than its neighbour (copernicium, flerovium)"),
                tagline = L10n("气–固色谱首次测定了 113 号和 115 号元素在氧化硅表面上的吸附焓。", "Gas–solid chromatography gives the first adsorption enthalpies of elements 113 and 115 on a silicon oxide surface."),
                prize = null,
                what = L10n(
                    "2024 年发表的这项工作用气–固色谱法和一套新的色谱与探测联合装置，研究了超重元素鿭（113 号）和镆（115 号）的化学反应性。镆的同位素 ²⁸⁸Mc 由 ⁴⁸Ca 离子和 ²⁴³Am 靶的核聚变反应在德国达姆施塔特的 GSI 亥姆霍兹中心产生；在充气分离器 TASCA 里分离出 ²⁸⁸Mc 离子之后，考察了 ²⁸⁸Mc 和它的衰变产物 ²⁸⁴Nh 在氧化硅表面和金表面上的吸附。",
                    "The work published in 2024 studies the chemical reactivity of the superheavy elements nihonium (element 113) and moscovium (element 115) by gas–solid chromatography with a new combined chromatography and detection setup. The isotope ²⁸⁸Mc was produced in the fusion of ⁴⁸Ca ions with ²⁴³Am targets at the GSI Helmholtzzentrum in Darmstadt, Germany; after ²⁸⁸Mc ions had been isolated in the gas-filled separator TASCA, the adsorption of ²⁸⁸Mc and of its decay product ²⁸⁴Nh on silicon oxide and gold surfaces was investigated.",
                ),
                why = L10n(
                    "这项工作第一次测定了两个元素在氧化硅表面上的吸附焓：镆的 −ΔH 是 54 kJ/mol（+11 / −5），鿭的是 58 kJ/mol（+8 / −3），都是 68% 置信区间，和先进的相对论计算结果符合得好。两个元素和氧化硅表面的相互作用，都比各自较轻的同族元素铊和铋弱；但它们又比相邻的闭壳层、准闭壳层元素鿔（112 号）和𫓧（114 号）更活泼。作者用强相对论效应对这些元素价层原子轨道的影响来解释这个趋势。",
                    "The work determines for the first time the adsorption enthalpies of the two elements on the silicon oxide surface: −ΔH is 54 kJ/mol (+11 / −5) for moscovium and 58 kJ/mol (+8 / −3) for nihonium, both at 68% confidence, in good agreement with advanced relativistic calculations. Both elements interact more weakly with the silicon oxide surface than their lighter homologues thallium and bismuth, yet they are more reactive than the neighbouring closed-shell and quasi-closed-shell elements copernicium (112) and flerovium (114). The authors explain the trend by the influence of strong relativistic effects on the valence atomic orbitals of these elements.",
                ),
                open = L10n(
                    "摘要没有给出金表面上的吸附焓，也没有说一共探测到多少个原子。之后的进展不在这篇论文里，这里不写。",
                    "The abstract gives no adsorption enthalpy on gold and does not say how many atoms were detected. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(113, 115, 81, 83, 112, 114),
                papers =
                    listOf(
                        Paper(
                            "Yakushev, Khuyagbaatar, Düllmann, Block et al.",
                            "Manifestation of relativistic effects in the chemical properties of nihonium and moscovium revealed by gas chromatography studies", "Front. Chem. 12, 1474820", 2024, "10.3389/fchem.2024.1474820",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "livermorium_titanium_beam",
                title = L10n("用钛-50 束流造𫟷：为寻找 118 号之后的元素铺路", "Making livermorium with a titanium-50 beam: a step towards elements beyond 118"),
                tagline = L10n("⁵⁰Ti 束流照射 ²⁴⁴Pu 靶，观察到两条归属于 ²⁹⁰Lv 的衰变链。", "A ⁵⁰Ti beam on a ²⁴⁴Pu target gave two decay chains assigned to ²⁹⁰Lv."),
                prize = null,
                what = L10n(
                    "2024 年发表的这项工作在劳伦斯伯克利国家实验室的 88 英寸回旋加速器上，研究了 ⁵⁰Ti 束流和 ²⁴⁴Pu 靶生成𫟷（116 号）的反应。实验的目标是用比 ⁴⁸Ca 更重的束流照射锕系靶，产生原子序数不小于 114 的超重元素。产生的𫟷离子用伯克利充气分离器和不需要的束流、核反应产物分开，注入一套新启用的焦平面探测器系统。观察到两条衰变链，归属于 ²⁹⁰Lv 的衰变。",
                    "The work published in 2024 investigates, at the 88-Inch Cyclotron of Lawrence Berkeley National Laboratory, the reaction of a ⁵⁰Ti beam with a ²⁴⁴Pu target that produces livermorium (element 116). The experiment aimed to produce a superheavy element with atomic number 114 or above by irradiating an actinide target with a beam heavier than ⁴⁸Ca. The livermorium ions produced were separated from the unwanted beam and reaction products with the Berkeley Gas-filled Separator and implanted into a newly commissioned focal-plane detector system. Two decay chains were observed and assigned to the decay of ²⁹⁰Lv.",
                ),
                why = L10n(
                    "测得的产生截面是 0.44 pb（+0.58 / −0.28），对应靶中心处的质心系能量 220(3) MeV。作者说，这是第一次发表用 ⁵⁰Ti 束流在「稳定岛」附近产生超重元素的测量，是寻找 118 号之后的新元素必不可少的前奏。",
                    "The production cross section was measured to be 0.44 pb (+0.58 / −0.28) at a centre-of-target centre-of-mass energy of 220(3) MeV. The authors say this is the first published measurement of the production of a superheavy element near the island of stability with a ⁵⁰Ti beam, and an essential precursor in the search for new elements beyond 118.",
                ),
                open = L10n(
                    "结果建立在两条衰变链上；摘要没有报道任何新元素。之后的进展不在这篇论文里，这里不写。",
                    "The result rests on two decay chains, and the abstract reports no new element. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(116, 22, 94),
                papers =
                    listOf(
                        Paper(
                            "Gates, Orford, Rudolph, Appleton et al.",
                            "Toward the Discovery of New Elements: Production of Livermorium (Z = 116) with 50Ti", "Phys. Rev. Lett. 133, 172502", 2024, "10.1103/PhysRevLett.133.172502",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "elements_109_to_111",
                title = L10n("109、110、111 号元素：靠 α 衰变认出来的几个原子核", "Elements 109, 110 and 111: a few nuclei identified by their α decays"),
                tagline = L10n("111 号元素观察到 3 个原子核，²⁶⁹110 观察到一条衰变链。", "Element 111 was observed as three nuclei, and ²⁶⁹110 as one decay chain."),
                prize = null,
                what = L10n(
                    "1995 年发表的两篇论文报道了 110 号和 111 号元素（𫟼和𬬭）的原子核。在寻找 110 号元素的实验里，作者先精确测量了 ⁵⁰Ti + ²⁰⁸Pb 和 ⁵⁸Fe + ²⁰⁸Pb 两个聚变反应的激发函数，用来确定产生这些重元素的最佳束流能量；由此得出，用 ⁶²Ni + ²⁰⁸Pb → ²⁶⁹110 + 1n 产生 ²⁶⁹110 时，复合核的最佳激发能是 12.3 MeV。在对应的 311 MeV 束流能量下，他们观察到一条由 4 次相继的 α 衰变组成的衰变链，可以明确归属于 ²⁶⁹110。111 号元素是在德国达姆施塔特 GSI 的 SHIP 上产生并明确鉴定的：用 318 MeV 和 320 MeV 的 ⁶⁴Ni 照射 ²⁰⁹Bi 靶，观察到 3 个 ²⁷²111 原子核。更早的一篇 1982 年的论文，标题说的是在 ⁵⁸Fe 照射 ²⁰⁹Bi 的反应里观察到一次关联的 α 衰变，标题把它写作 ²⁶⁷109（109 号元素，鿏）。",
                    "Two papers published in 1995 report nuclei of elements 110 and 111 (darmstadtium and roentgenium). In the experiment carried out to identify element 110, the authors first measured with high precision the excitation functions of the fusion reactions ⁵⁰Ti + ²⁰⁸Pb and ⁵⁸Fe + ²⁰⁸Pb to find the optimum projectile energies for producing these heavy elements; from these data the optimum excitation energy of the compound nucleus for making ²⁶⁹110 in the reaction ⁶²Ni + ²⁰⁸Pb → ²⁶⁹110 + 1n is 12.3 MeV. At the corresponding beam energy of 311 MeV they observed a decay chain of four subsequent α decays that can be unambiguously assigned to ²⁶⁹110. Element 111 was produced and unambiguously identified at SHIP, GSI Darmstadt, Germany: three nuclei of ²⁷²111 were observed when ²⁰⁹Bi targets were irradiated with ⁶⁴Ni projectiles of 318 MeV and 320 MeV. An earlier paper, of 1982, has as its title the observation of one correlated α decay in the reaction of ⁵⁸Fe on ²⁰⁹Bi, which the title writes as ²⁶⁷109 (element 109, meitnerium).",
                ),
                why = L10n(
                    "²⁶⁹110 的归属依据是延迟的 α–α 符合，并用到了此前实验里精确测得的 108 号到 102 号元素子体同位素的衰变数据。它的半衰期是 270 μs（+1300 / −120），放出 11.132 ± 0.020 MeV 的 α 粒子，产生截面是 3.3 pb（+6.2 / −2.7）。²⁷²111 在两个能量下的截面是 1.7 pb（+3.3 / −1.4）和 3.5 pb（+4.6 / −2.3）；这些原子核经 α 衰变变成 109 号和 107 号元素当时最重的新同位素（质量数 268 和 264），衰变链一直跟踪到已知的 ²⁶⁰105 和 ²⁵⁶Lr。",
                    "The assignment of ²⁶⁹110 rests on delayed α–α coincidences and uses the accurately measured decay data of the daughter isotopes of elements 108 to 102 from the earlier experiments. The isotope decays with a half-life of 270 μs (+1300 / −120) by emitting α particles of 11.132 ± 0.020 MeV, and its production cross-section is 3.3 pb (+6.2 / −2.7). For ²⁷²111 the cross-sections at the two energies are 1.7 pb (+3.3 / −1.4) and 3.5 pb (+4.6 / −2.3); the nuclei decay by α emission into new isotopes of elements 109 and 107, the heaviest known at the time (mass numbers 268 and 264), and the decay chains were followed down to the known nuclei ²⁶⁰105 and ²⁵⁶Lr.",
                ),
                open = L10n(
                    "两篇摘要只讲原子核的产生和衰变，没有涉及这三个元素的化学性质。1982 年那篇论文在出版社网页上没有摘要，这里只用了它的标题。之后的进展不在这些论文里，这里不写。",
                    "The two abstracts deal only with how the nuclei are made and how they decay, and say nothing about the chemistry of the three elements. The 1982 paper has no abstract on the publisher's page, so only its title is used here. What has happened since is not in these papers and is not told here.",
                ),
                elements = listOf(109, 110, 111, 83, 82, 28, 26),
                papers =
                    listOf(
                        Paper(
                            "Hofmann, Ninov, Heßberger, Armbruster et al.",
                            "The new element 111", "Z. Phys. A 350, 281–282", 1995, "10.1007/BF01291182",
                        ),
                        Paper(
                            "Hofmann, Ninov, Heßberger, Armbruster et al.",
                            "Production and decay of ²⁶⁹110", "Z. Phys. A 350, 277–280", 1995, "10.1007/BF01291181",
                        ),
                        Paper(
                            "Münzenberg, Armbruster, Heßberger, Hofmann et al.",
                            "Observation of one correlated α-decay in the reaction ⁵⁸Fe on ²⁰⁹Bi → ²⁶⁷109", "Z. Phys. A 309, 89–90", 1982, "10.1007/BF01420157",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "hexanitrogen",
                title = L10n("六氮 N₆：N₂ 之外的中性氮分子", "Hexanitrogen N₆: a neutral nitrogen molecule beyond N₂"),
                tagline = L10n("2025 年，中性的 N₆ 分子在室温下制得，纯 N₆ 在 77 K 下以薄膜形式保存。", "In 2025 neutral N₆ was made at room temperature, and neat N₆ was kept as a film at 77 K."),
                prize = null,
                what = L10n(
                    "只由氮组成的化合物（多氮化合物，也就是氮的同素异形体）含能极高，远超常用的氢、氨和肼，分解时只放出无害的氮气，因此被看作有前途的清洁储能材料。但它们极不稳定，此前除 N₂ 以外，没有分离出过任何中性的氮分子。2025 年的这项工作让氯气或溴气在减压下流过叠氮化银（AgN₃），在室温下的气相里生成了 N₆（六氮），再把它捕获在 10 K 的氩基质中；还在液氮温度（77 K）下得到了纯 N₆ 薄膜。红外光谱（包括 ¹⁵N 同位素标记）、紫外-可见光谱和从头算都有力地支持这一结论。",
                    "Compounds made only of nitrogen (polynitrogens, or nitrogen allotropes) hold an immense amount of energy, far more than hydrogen, ammonia or hydrazine (which are in common use), and release only harmless nitrogen when they decompose, so they are seen as promising clean energy-storage materials. But they are extremely unstable, and no neutral molecular nitrogen allotrope beyond N₂ had been isolated. In this 2025 work, chlorine or bromine gas flowing through silver azide (AgN₃) under reduced pressure gave N₆ (hexanitrogen) in the gas phase at room temperature, which was trapped in argon matrices at 10 K; neat N₆ was also made as a film at liquid-nitrogen temperature (77 K). Infrared spectroscopy (with ¹⁵N labelling), UV-Vis spectroscopy and ab initio computations firmly support the finding.",
                ),
                why = L10n(
                    "这个 N₆ 是一条链（C2h 对称的反式结构），看不出 N₂ 单元。按计算，从中间的 N—N 键断成两个 ·N₃ 是吸热的；分解成三个 N₂ 要越过 14.8 kcal/mol 的能垒。苯的氮类似物六氮杂苯（环状 N₆）的这个能垒只有 4.2 kcal/mol。计算的半衰期在 77 K 下超过 132 年，在 298 K 下是 35.7 毫秒——足够它在室温的气相中存在到被冷冻捕获。",
                    "This N₆ is a chain (the C2h, trans structure) in which no N₂ units can be made out. By computation, breaking the central N–N bond into two •N₃ is endothermic, and decomposing into three N₂ has a barrier of 14.8 kcal/mol; for hexazine (cyclic N₆, the nitrogen analogue of benzene) that barrier is only 4.2 kcal/mol. The computed half-life is more than 132 years at 77 K and 35.7 ms at 298 K: long enough to survive in the gas phase at room temperature until it is trapped.",
                ),
                open = L10n(
                    "按计算，N₆ 分解成三个 N₂ 放热 185.2 kcal/mol，按质量算是 TNT 分解焓的 2.2 倍、HMX（奥克托今）的 1.9 倍。作者说，制得 N₂ 之外的亚稳氮分子增进了基础知识，也许为将来的储能思路打开新机会。",
                    "By computation, N₆ releases 185.2 kcal/mol when it decomposes into three N₂: by weight, 2.2 times the decomposition enthalpy of TNT and 1.9 times that of HMX. The authors say that preparing a metastable nitrogen molecule beyond N₂ adds to fundamental knowledge and possibly opens new opportunities for future energy-storage concepts.",
                ),
                elements = listOf(7, 47, 17, 35),
                papers =
                    listOf(
                        Paper(
                            "Qian, Mardyukov, Schreiner",
                            "Preparation of a neutral nitrogen allotrope hexanitrogen C2h-N6", "Nature 642, 356–360", 2025, "10.1038/s41586-025-09032-9",
                        ),
                    ),
            ),
            // ---- v1.116.0: two more Yaghi-group frameworks, each from its paper's abstract ----------------------
            FrontierTopic(
                id = "water_harvesting",
                title = L10n("MOF 从空气里取水：湿度 20% 也能接到水", "Water from air with a MOF: water even at 20% humidity"),
                tagline = L10n("只靠不到一个太阳强度的自然光加热，每千克 MOF 每天收集 2.8 升水。", "Heated only by natural sunlight weaker than one sun, a kilogram of MOF gathers 2.8 litres of water a day."),
                prize = null,
                what = L10n(
                    "大气里的水，相当于地球上所有湖泊淡水的约 10%。论文报道了一个用多孔金属有机框架 MOF-801（[Zr₆O₄(OH)₄(富马酸根)₆]）做成的装置：它在常温常压下从空气里吸水，再用自然光带来的低品位热量把水放出来，光强不到一个太阳（每平方米 1 千瓦）。",
                    "Water in the atmosphere amounts to about 10% of all the fresh water in Earth's lakes. The paper reports a device built on a porous metal–organic framework, MOF-801 ([Zr₆O₄(OH)₄(fumarate)₆]), that takes up water from the air at ambient conditions and gives it out again using low-grade heat from natural sunlight at less than one sun (1 kilowatt per square metre).",
                ),
                why = L10n(
                    "摘要说，在此之前还没有一种高效的办法能从空气里收集并送出水，在湿度低（低到 20%）的时候尤其如此。这个装置在相对湿度低到 20% 时，每千克 MOF 每天能收集 2.8 升水，除了阳光不需要另外输入能量。",
                    "The abstract says that no efficient process had been developed for capturing water from air and delivering it, especially at low humidity (down to 20%). This device harvests 2.8 litres of water per kilogram of MOF a day at relative humidity as low as 20%, and needs no energy besides the sunlight.",
                ),
                open = L10n(
                    "摘要没有讲成本、规模化或长期使用。之后的进展不在这篇论文里，这里不写。",
                    "The abstract says nothing of cost, scale or long-term use. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(40, 8, 6, 1),
                papers =
                    listOf(
                        Paper(
                            "Kim, Yang, Rao, Narayanan, Kapustin, Furukawa, Umans, Yaghi, Wang",
                            "Water harvesting from air with metal-organic frameworks powered by natural sunlight", "Science 356, 430–434", 2017, "10.1126/science.aam8743",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "cof_co2_capture",
                title = L10n("共价有机框架吸 CO₂：直接从室外空气里抓", "A COF that captures CO₂: straight from the open air"),
                tagline = L10n("孔里长出多胺的 COF-999，在加州伯克利的室外空气里循环 100 多次，性能不降。", "COF-999, with polyamines grown in its pores, ran more than 100 cycles in the open air of Berkeley, California, without losing performance."),
                prize = null,
                what = L10n(
                    "从空气里捕集 CO₂，被看作应对气候变化、实现碳中和目标的一条有前景的路。论文合成了一种以烯烃（C=C）连接的多孔晶态共价有机框架，测定了它的结构，再在孔里共价接上胺引发剂，让它们在孔内长成多胺。这种材料叫 COF-999，能从室外空气里捕集 CO₂。",
                    "Capturing CO₂ from the air is seen as a promising way to address climate change and reach carbon-neutrality goals. The paper makes a porous, crystalline covalent organic framework with olefin (C=C) linkages, determines its structure, and then attaches amine initiators covalently inside the pores so that polyamines grow there. The material, COF-999, captures CO₂ from open air.",
                ),
                why = L10n(
                    "摘要说，此前还缺一种耐用的材料，能同时做到容量高、吸得快、再生温度低，尤其是面对复杂多变的大气。COF-999 在 CO₂ 浓度 400 ppm 时，干燥条件下容量 0.96 mmol/g，相对湿度 50% 时 2.05 mmol/g；18.8 分钟就吸到一半容量，60 ℃ 就能再生。",
                    "The abstract says that a durable material with high capacity, fast uptake and a low regeneration temperature was still lacking, especially for the complex, changing atmosphere. From 400 ppm CO₂, COF-999 holds 0.96 mmol/g when dry and 2.05 mmol/g at 50% relative humidity; it reaches half its capacity in 18.8 minutes and regenerates at 60 °C.",
                ),
                open = L10n(
                    "它在加州伯克利的室外空气里做了 100 多次吸附–脱附循环，性能完全保持。摘要没有讲成本和放大生产。之后的进展不在这篇论文里，这里不写。",
                    "It went through more than 100 adsorption–desorption cycles in the open air of Berkeley, California, and kept its performance fully. The abstract says nothing of cost or scale-up. What has happened since is not in this paper and is not told here.",
                ),
                elements = listOf(6, 7, 8),
                papers =
                    listOf(
                        Paper(
                            "Zhou, Ma, Zhang, Chheda, Li, Wang, Ehrling, Giovine, Li, Alawadhi, Abduljawad, Alawad, Gagliardi, Sauer, Yaghi",
                            "Carbon dioxide capture from open air using covalent organic frameworks", "Nature 635, 96–101", 2024, "10.1038/s41586-024-08080-x",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "molecular_knot",
                title = L10n("分子结：192 个原子打成的八交叉结", "A molecular knot: eight crossings tied in 192 atoms"),
                tagline = L10n("铁(II) 离子把三股配体编成辫子，两步组装出 8₁₉ 结。", "Iron(II) ions braid three ligand strands, and two steps assemble an 8₁₉ knot."),
                prize = null,
                what = L10n(
                    "绳结在宏观世界里用处很多，在纳米尺度上也许同样有用。可是除了最简单的几种分子结，人们一直没有合成它们的路线，没法系统地研究「打结」对分子有什么影响。论文把四个构件组装成三股编在一起的配体链：八面体配位的铁(II) 离子在一个环形三股螺旋里固定每个交叉点上三股链的相对位置，配体结构上的限制决定了链怎样连接。",
                    "Knots are versatile at the everyday scale and may prove just as useful at the nanoscale. But apart from the simplest molecular knots there were no synthetic routes to them, so the effect of knotting on a molecule could not be studied systematically. The paper assembles four building blocks into three braided ligand strands: octahedral iron(II) ions fix where the three strands lie at each crossing in a circular triple helicate, and constraints built into the ligands decide how the braid joins up.",
                ),
                why = L10n(
                    "用这个办法，两步就组装出一个 8₁₉ 分子结：8 个交叉点，而且不是上下交替的，打在一个 192 个原子组成、长约 20 纳米的闭合环上。",
                    "This route assembles a molecular 8₁₉ knot in two steps: eight crossings, not alternating over and under, in a closed loop of 192 atoms about 20 nanometres long.",
                ),
                open = L10n(
                    "去掉金属后，把结的两种对映体分开，它们的圆二色光谱有明显的特征，这种手性完全来自「结」的拓扑形状。这种结以后能用来做什么，摘要没有说，这里不写。",
                    "With the metal removed, the two mirror-image forms of the knot were separated, and their circular dichroism spectra show clear features that come only from the knot's topological chirality. What such knots may be used for is not in the abstract and is not told here.",
                ),
                elements = listOf(26, 6),
                papers =
                    listOf(
                        Paper(
                            "Danon, Krüger, Leigh, Lemonnier, Stephens, Vitorica-Yrezabal, Woltering",
                            "Braiding a molecular knot with eight crossings", "Science 355, 159–162", 2017, "10.1126/science.aal1619",
                        ),
                    ),
            ),
            FrontierTopic(
                id = "carbon_nanobelt",
                title = L10n("碳纳米带：苯环首尾相接围成一圈", "A carbon nanobelt: benzene rings fused into a closed loop"),
                tagline = L10n("有机化学家追了 60 多年的目标，2017 年用 Wittig 反应和镍做成。", "A goal organic chemists chased for more than 60 years, reached in 2017 with Wittig reactions and nickel."),
                prize = null,
                what = L10n(
                    "碳纳米带是一圈完全稠合、相邻两环共用一条边的苯环，合成它是有机化学里追了 60 多年都没达到的目标。论文先反复用 Wittig 反应，再用镍介导的芳基–芳基偶联，合成出了这样一个分子。",
                    "A carbon nanobelt is a closed loop of fully fused benzene rings, each sharing an edge with the next; making one had been an elusive goal in organic chemistry for more than 60 years. The paper makes one by repeated Wittig reactions followed by a nickel-mediated aryl–aryl coupling.",
                ),
                why = L10n(
                    "X 射线晶体学证实它是圆筒形的带状结构；它的基本光电性质用紫外–可见吸收、荧光、拉曼光谱和理论计算做了研究。",
                    "X-ray crystallography confirmed the cylindrical shape of the belt, and its basic optoelectronic properties were worked out by ultraviolet–visible absorption, fluorescence and Raman spectroscopy, and by theoretical calculation.",
                ),
                open = L10n(
                    "作者说，这个分子有可能用作「种子」，去制备结构精确确定的碳纳米管。能不能做到，摘要里还没有结果，这里不写。",
                    "The authors say the molecule could serve as a seed for making carbon nanotubes of well-defined structure. Whether it can is not in the abstract and is not told here.",
                ),
                elements = listOf(6, 1, 28),
                papers =
                    listOf(
                        Paper(
                            "Povie, Segawa, Nishihara, Miyauchi, Itami",
                            "Synthesis of a carbon nanobelt", "Science 356, 172–175", 2017, "10.1126/science.aam8158",
                        ),
                    ),
            ),
        )

    fun topic(id: String): FrontierTopic? = ALL.firstOrNull { it.id == id }

    /** Topics that turn on this element, for its card. */
    fun forElement(atomicNumber: Int): List<FrontierTopic> = ALL.filter { atomicNumber in it.elements }
}
