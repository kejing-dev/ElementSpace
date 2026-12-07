package com.example.elementspace.p7c3a91e4.data.repository

import com.example.elementspace.p7c3a91e4.domain.model.EverydayThing
import com.example.elementspace.p7c3a91e4.domain.model.L10n
import com.example.elementspace.p7c3a91e4.domain.model.LabColor
import com.example.elementspace.p7c3a91e4.domain.model.LabEffect
import com.example.elementspace.p7c3a91e4.domain.model.ThingAction
import com.example.elementspace.p7c3a91e4.domain.model.Vec3
import com.example.elementspace.p7c3a91e4.domain.model.ThingInside

/**
 * Everyday things, each tied to the elements it shows. Facts: PEP 九年级 (units 6, 8, 10, 11) and
 * 必修第一册; tungsten's melting point and the alkaline cell from Greenwood & Earnshaw (ch. 23, 29);
 * rusting from 九年级 unit 8, silicon from 必修第二册 ch. 5 §3, the safety match from Greenwood & Earnshaw ch. 12.
 * v1.25.0 (sixteen more): each entry names its own source in the comment above it.
 * Models are Tripo meshes (see AGENTS.md for the asset list). EverydayThingsTest checks every id has
 * a model and every "inside" target exists.
 */
object EverydayThings {
    val ALL: List<EverydayThing> =
        listOf(
            EverydayThing(
                "balloon", listOf("He"), L10n("氦气球", "Helium balloon"),
                L10n("氦气比空气轻得多，所以气球往上飘；氦不会燃烧，比氢气安全。", "Helium is far lighter than air, so the balloon rises; it cannot burn, which makes it safer than hydrogen."),
                floats = true,
            ),
            EverydayThing(
                "pencil", listOf("C"), L10n("铅笔", "Pencil"),
                L10n("铅笔芯不是铅，是石墨和黏土。石墨里的碳原子连成一层一层，层间容易滑开，蹭在纸上就留下痕迹。", "Pencil lead is not lead but graphite and clay. In graphite the carbon atoms form layers that slide apart easily and rub off onto paper."),
                ThingInside.Allotrope(6, 1), L10n("看石墨的结构", "See graphite's structure"),
            ),
            EverydayThing(
                "diamond", listOf("C"), L10n("钻石", "Diamond"),
                L10n("钻石就是金刚石：每个碳原子都和 4 个碳原子相连，搭成立体的网，是自然界最硬的物质。", "A diamond is carbon in which every atom bonds to four others in a three-dimensional network: the hardest natural substance."),
                ThingInside.Allotrope(6, 0), L10n("看金刚石的结构", "See diamond's structure"),
            ),
            EverydayThing(
                "cola", listOf("C", "O"), L10n("汽水", "Fizzy drink"),
                L10n("汽水里的气泡是二氧化碳：加压溶在水里，一打开瓶盖压强变小，就跑出来了。", "The bubbles in a fizzy drink are carbon dioxide, dissolved under pressure and released when the cap comes off."),
                ThingInside.Molecule("co2"), L10n("看二氧化碳分子", "See the CO₂ molecule"),
                action = ThingAction(L10n("打开瓶盖", "Open it"), L10n("盖上", "Close it"), listOf(LabEffect.Bubbles(Vec3(0f, 0.05f, 0f), 0.68f, 42f, 0.22f))),
            ),
            EverydayThing(
                "ice", listOf("H", "O"), L10n("冰块", "Ice"),
                L10n("冰是固态的水。每个水分子由 2 个氢原子和 1 个氧原子构成。", "Ice is solid water. Every water molecule is two hydrogen atoms and one oxygen atom."),
                ThingInside.Molecule("water"), L10n("看水分子", "See the water molecule"),
            ),
            EverydayThing(
                "salt", listOf("Na", "Cl"), L10n("食盐", "Table salt"),
                L10n("食盐的主要成分是氯化钠：钠离子和氯离子一个隔一个，整齐地排在一起。", "Table salt is mostly sodium chloride: sodium ions and chloride ions packed alternately in a regular pattern."),
                ThingInside.Reaction("na_cl2"), L10n("看钠和氯怎样变成盐", "See sodium and chlorine make salt"),
            ),
            EverydayThing(
                "can", listOf("Al"), L10n("易拉罐", "Drink can"),
                L10n("易拉罐是铝做的。铝很轻，表面会生成一层致密的氧化膜，所以不容易被腐蚀。", "Drink cans are aluminium: light, and protected from corrosion by the dense oxide film that forms on its surface."),
                ThingInside.Reaction("al_1"), L10n("看铝和氧气的反应", "See aluminium react with oxygen"),
            ),
            EverydayThing(
                "jar", listOf("Si", "O"), L10n("玻璃瓶", "Glass jar"),
                L10n("玻璃的主要成分是二氧化硅，和沙子一样。氢氟酸能和它反应，所以用来在玻璃上刻花。", "Glass is mainly silicon dioxide, like sand. Hydrofluoric acid reacts with it, which is how glass is etched."),
                ThingInside.Reaction("si_3"), L10n("看氢氟酸刻蚀玻璃", "See hydrofluoric acid etch glass"),
                glass = true,
            ),
            EverydayThing(
                "egg", listOf("Ca"), L10n("鸡蛋壳", "Eggshell"),
                L10n("蛋壳的主要成分是碳酸钙，和石灰石、贝壳一样，遇到酸会冒出二氧化碳气泡。", "Eggshell is mainly calcium carbonate, like limestone and seashells; acids make it fizz with carbon dioxide."),
                ThingInside.Reaction("ca_1"), L10n("看碳酸钙和酸的反应", "See calcium carbonate meet acid"),
            ),
            EverydayThing(
                "battery", listOf("Zn", "Mn"), L10n("碱性电池", "Alkaline battery"),
                L10n("电池里锌失去电子，二氧化锰得到电子。电子不能直接过去，只能从外面的电路绕，这就有了电流。", "Inside, zinc gives up electrons and manganese dioxide takes them. The electrons must travel round the outside circuit: that is the current."),
            ),
            EverydayThing(
                "wire", listOf("Cu"), L10n("铜电线", "Copper wire"),
                L10n("电线里是铜：导电性很好，又容易拉成细丝。", "Wires are copper: an excellent conductor that is easily drawn into thin strands."),
            ),
            EverydayThing(
                "bulb", listOf("W", "Ar"), L10n("白炽灯泡", "Light bulb"),
                L10n("灯丝是钨：熔点约 3422 ℃，是金属里最高的，烧到发白光也不熔化。灯泡里充了氩气保护灯丝。", "The filament is tungsten: it melts near 3422 °C, the highest of any metal, so it can glow white-hot. The bulb is filled with argon to protect it."),
                glows = true,
                action = ThingAction(L10n("开灯", "Switch on"), L10n("关灯", "Switch off"), switch = true),
            ),
            EverydayThing(
                "ring", listOf("Au"), L10n("金戒指", "Gold ring"),
                L10n("金非常不活泼，不和氧气、水反应，所以金首饰戴很多年还是亮的。", "Gold is very unreactive: it ignores oxygen and water, so gold jewellery stays bright for years."),
            ),
            EverydayThing(
                "cinnabar", listOf("Hg", "S"), L10n("朱砂", "Cinnabar"),
                L10n("朱砂是硫化汞，红色颜料和印泥的原料。它含汞，有毒。", "Cinnabar is mercury sulfide, the red of traditional pigment and seal paste. It contains mercury and is toxic."),
                ThingInside.Reaction("hg_2"), L10n("看汞和硫的反应", "See mercury react with sulfur"),
            ),
            // v1.9.2
            EverydayThing(
                "nail", listOf("Fe"), L10n("生锈的铁钉", "Rusty nail"),
                L10n("铁和空气里的氧气、水一起作用就会生锈。铁锈的主要成分是氧化铁，红棕色、疏松，挡不住里面的铁继续生锈。", "Iron rusts when oxygen and water act on it together. Rust is mainly iron(III) oxide: red-brown and crumbly, so it cannot protect the iron underneath."),
                ThingInside.Reaction("fe_1"), L10n("看铁在氧气里燃烧", "See iron burn in oxygen"),
            ),
            EverydayThing(
                "chip", listOf("Si"), L10n("电脑芯片", "Computer chip"),
                L10n("芯片是用高纯度的硅做的。硅是半导体：导电能力在导体和绝缘体之间，可以做成微小的开关。硅来自沙子里的二氧化硅。", "Chips are made of very pure silicon, a semiconductor: it conducts between a conductor and an insulator, so it can be built into tiny switches. The silicon comes from the silicon dioxide in sand."),
                ThingInside.Reaction("si_2"), L10n("看怎样从沙子得到硅", "See silicon made from sand"),
            ),
            EverydayThing(
                "match", listOf("P", "S"), L10n("火柴", "Match"),
                L10n("安全火柴的盒子侧面涂着红磷，火柴头里有氯酸钾和硫。一划，摩擦生热，红磷先着火，再把火柴头点燃。", "A safety match box has red phosphorus on its striking strip; the match head holds potassium chlorate and sulfur. Striking heats the phosphorus until it ignites and lights the head."),
                ThingInside.Reaction("p_1"), L10n("看磷的燃烧", "See phosphorus burn"),
                action = ThingAction(L10n("划着火柴", "Strike it"), L10n("吹灭", "Blow it out"), listOf(LabEffect.Flame(Vec3(0f, 0.57f, 0f), LabColor(1f, 0.72f, 0.28f), 0.85f, 0.8f))),
            ),
            // v1.25.0. Tripo Smart Mesh models; the ones without a texture are given one plain colour (tint).
            // PEP 选择性必修1 第三章 第四节（沉淀溶解平衡：氟化物防龋齿）
            EverydayThing(
                "toothpaste", listOf("F"), L10n("含氟牙膏", "Fluoride toothpaste"),
                L10n("牙釉质的主要成分是羟基磷灰石，怕酸。牙膏里的氟离子能把它一点点换成更难溶、更耐酸的氟磷灰石，所以含氟牙膏能防蛀牙。", "Tooth enamel is mostly hydroxyapatite, which acids attack. Fluoride ions from toothpaste slowly turn it into fluorapatite, which dissolves less and resists acid better: that is how fluoride toothpaste prevents decay."),
            ),
            // PEP 九年级上册 第二单元 课题1（稀有气体通电发光）; Greenwood & Earnshaw ch. 18 (neon's orange-red discharge)
            EverydayThing(
                "neon", listOf("Ne"), L10n("霓虹灯", "Neon sign"),
                L10n("霓虹灯管里封着很稀薄的氖气。通上高压电，氖原子里的电子被激发，落回去时放出橙红色的光。别的颜色用的是别的气体或荧光粉。", "A neon tube holds neon gas at low pressure. A high voltage excites the electrons of the neon atoms, and they give out orange-red light as they fall back. Other colours come from other gases or phosphor coatings."),
                glows = true,
                action = ThingAction(L10n("通电", "Switch on"), L10n("断电", "Switch off"), switch = true),
                tint = LabColor(0.5f, 0.1f, 0.07f), glow = LabColor(1f, 0.18f, 0.06f),
            ),
            // USDA FoodData Central (banana, raw: 358 mg K per 100 g); CRC Handbook (⁴⁰K natural abundance 0.0117 %)
            EverydayThing(
                "banana", listOf("K"), L10n("香蕉", "Banana"),
                L10n("香蕉含钾比较多，每 100 克大约 358 毫克。钾离子帮神经传递信号、让肌肉收缩。天然的钾里约有万分之一是钾-40，有很弱的放射性，所以香蕉也有一点点，量小到对人没有影响。", "Bananas are rich in potassium: about 358 mg in every 100 g. Potassium ions help nerves signal and muscles contract. About one potassium atom in ten thousand is potassium-40, which is faintly radioactive, so bananas are too: far too little to matter."),
            ),
            // PEP 九年级下册 第十一单元（碳酸钙：大理石、石灰石、贝壳）
            EverydayThing(
                "shell", listOf("Ca"), L10n("贝壳", "Seashell"),
                L10n("贝壳的主要成分是碳酸钙。贝类从海水里取钙离子和碳酸根离子，一层一层长出壳来。石灰石很多就是远古的贝壳、珊瑚堆积成的。", "A seashell is mainly calcium carbonate. Shellfish take calcium and carbonate ions from sea water and build the shell layer by layer. Much limestone is the piled-up shells and corals of ancient seas."),
                ThingInside.Reaction("ca_1"), L10n("看碳酸钙和酸的反应", "See calcium carbonate meet acid"),
            ),
            // Greenwood & Earnshaw ch. 25 (iron: ferromagnetism, Curie point 1043 K), ch. 26–27 (cobalt, nickel)
            EverydayThing(
                "magnet", listOf("Fe", "Co"), L10n("磁铁", "Magnet"),
                L10n("常温下能被磁铁吸住、自己也能做成磁铁的常见金属只有铁、钴、镍。铁加热到约 770 ℃ 以上，原子的小磁针排不齐了，磁性就消失。", "At room temperature only iron, cobalt and nickel among the common metals are attracted by a magnet and can be made into one. Heat iron above about 770 °C and its atomic magnets fall out of line: the magnetism is gone."),
                ThingInside.Molecule("fe_bcc"), L10n("看铁的晶胞", "See iron's unit cell"),
                // The Tripo texture is plain grey; red over it reads as a magnet (the one tinted textured model).
                tint = LabColor(0.9f, 0.14f, 0.12f),
            ),
            // Greenwood & Earnshaw ch. 27–28 (cupronickel coinage alloy, 75 % Cu : 25 % Ni)
            EverydayThing(
                "coin", listOf("Ni", "Cu"), L10n("硬币", "Coin"),
                L10n("很多银白色的硬币是白铜：大约 75% 的铜加 25% 的镍。只加四分之一的镍，铜的红色就看不见了，而且更硬、更耐磨、不容易生锈。", "Many silvery coins are cupronickel: about 75% copper and 25% nickel. A quarter of nickel is enough to hide copper's red, and the alloy is harder, wears better and resists corrosion."),
                ThingInside.Molecule("cu_fcc"), L10n("看铜的晶胞", "See copper's unit cell"),
                tint = LabColor(0.8f, 0.8f, 0.77f), metal = true,
            ),
            // PEP 九年级下册 第八单元（汞常温下是液体）; Minamata Convention on Mercury, Annex A (thermometers, phase-out 2020)
            EverydayThing(
                "thermometer", listOf("Hg"), L10n("水银体温计", "Mercury thermometer"),
                L10n("汞是常温下唯一的液态金属，约 −39 ℃ 才凝固。它受热膨胀很均匀，所以能用来量体温。汞蒸气有毒，《水俣公约》要求各国逐步停用含汞体温计。", "Mercury is the only metal that is liquid at room temperature: it freezes near −39 °C. It expands evenly when warmed, which makes it a good thermometer liquid. Its vapour is toxic, and the Minamata Convention is phasing mercury thermometers out."),
            ),
            // PEP 选择性必修1 第四章 第一节（化学电源：锂离子电池）; Nobel Prize in Chemistry 2019
            EverydayThing(
                "phone", listOf("Li", "Co"), L10n("手机电池", "Phone battery"),
                L10n("手机里是锂离子电池。充电时锂离子从钴酸锂（LiCoO₂）一极挤进石墨一极，放电时再回来，电子就从外面的电路流过。这项发明获得 2019 年诺贝尔化学奖。", "A phone runs on a lithium-ion battery. Charging pushes lithium ions out of the lithium cobalt oxide (LiCoO₂) electrode into the graphite one; in use they flow back while electrons go round the circuit. The invention won the 2019 Nobel Prize in Chemistry."),
            ),
            // PEP 必修第二册 第七章 第二节（有机高分子材料：橡胶的硫化）
            EverydayThing(
                "tyre", listOf("S"), L10n("轮胎", "Tyre"),
                L10n("天然橡胶是聚异戊二烯，受热发黏、遇冷变脆。和硫一起加热（硫化），硫原子把一条条长链连成网，橡胶就又韧又有弹性。轮胎的黑色来自加进去的炭黑。", "Natural rubber is polyisoprene: sticky when hot, brittle when cold. Heating it with sulfur (vulcanisation) lets sulfur atoms tie the long chains into a network, making it tough and springy. A tyre's black is the carbon black mixed in."),
                ThingInside.Molecule("isoprene"), L10n("看异戊二烯分子", "See the isoprene molecule"),
                tint = LabColor(0.07f, 0.07f, 0.08f),
            ),
            // PubChem CID 2519 (caffeine, C8H10N4O2)
            EverydayThing(
                "coffee", listOf("N"), L10n("咖啡", "Coffee"),
                L10n("让人提神的是咖啡因：一种生物碱，一个分子里有 4 个氮原子。茶和可可里也有它。", "What wakes you up is caffeine, an alkaloid with four nitrogen atoms in every molecule. Tea and cocoa contain it too."),
                ThingInside.Molecule("caffeine"), L10n("看咖啡因分子", "See the caffeine molecule"),
            ),
            // PEP 九年级下册 第十单元（酸和碱；常见物质的 pH）; PubChem CID 311 (citric acid)
            EverydayThing(
                "lemon", listOf("H"), L10n("柠檬", "Lemon"),
                L10n("柠檬的酸来自柠檬酸。酸在水里会放出氢离子（H⁺），酸味就是氢离子的味道。柠檬汁的 pH 大约在 2 到 3 之间。", "A lemon is sour because of citric acid. In water an acid releases hydrogen ions (H⁺), and sourness is the taste of those ions. Lemon juice has a pH between about 2 and 3."),
                ThingInside.Molecule("citric"), L10n("看柠檬酸分子", "See the citric acid molecule"),
            ),
            // PEP 必修第二册 第八章 第二节（化学品的合理使用：阿司匹林）
            EverydayThing(
                "pill", listOf("C"), L10n("阿司匹林药片", "Aspirin tablet"),
                L10n("阿司匹林是乙酰水杨酸，退烧止痛。它是以碳为骨架的有机分子：一个苯环上连着羧基和酯基。", "Aspirin is acetylsalicylic acid, used against fever and pain. It is an organic molecule on a carbon skeleton: a benzene ring carrying a carboxyl group and an ester group."),
                ThingInside.Molecule("aspirin"), L10n("看阿司匹林分子", "See the aspirin molecule"),
                tint = LabColor(0.96f, 0.96f, 0.94f),
            ),
            // PEP 九年级下册 第八单元 课题3（防锈：镀铬）; Greenwood & Earnshaw ch. 23 (chromium plating)
            EverydayThing(
                "tap", listOf("Cr"), L10n("水龙头", "Tap"),
                L10n("水龙头表面镀了一层铬。铬很硬、银亮，表面还有一层极薄的氧化膜保护，所以天天碰水也不生锈。", "A tap is plated with chromium: hard, bright and guarded by an extremely thin oxide film, so it does not rust even though it is wet every day."),
                tint = LabColor(0.84f, 0.87f, 0.92f), metal = true,
            ),
            // Greenwood & Earnshaw ch. 28 (silver: highest electrical and thermal conductivity; Ag₂S tarnish)
            EverydayThing(
                "spoon", listOf("Ag"), L10n("银勺", "Silver spoon"),
                L10n("银是导电、导热最好的金属。银器放久了发黑，是因为和空气里含硫的气体反应，生成了黑色的硫化银。", "Silver conducts electricity and heat better than any other metal. Old silverware turns black because sulfur-containing gases in the air turn its surface into black silver sulfide."),
                ThingInside.Reaction("ag_2"), L10n("看银和硫的反应", "See silver react with sulfur"),
                tint = LabColor(0.9f, 0.9f, 0.88f), metal = true,
            ),
            // PEP 九年级上册 第四单元（氢气燃烧生成水）; liquid hydrogen / liquid oxygen stages (e.g. 长征五号芯一级)
            EverydayThing(
                "rocket", listOf("H", "O"), L10n("火箭", "Rocket"),
                L10n("有的火箭用液氢做燃料、液氧做助燃剂。氢气和氧气反应放出大量的热，喷出来的只有水蒸气。", "Some rockets burn liquid hydrogen with liquid oxygen. The reaction releases a great deal of heat, and all that comes out of the engine is steam."),
                ThingInside.Reaction("h2_o2"), L10n("看氢气和氧气的反应", "See hydrogen react with oxygen"),
            ),
            // PEP 必修第一册 第二章 第一节（焰色试验：锶洋红色、钡黄绿色）
            EverydayThing(
                "firework", listOf("Sr", "Ba"), L10n("烟花", "Firework"),
                L10n("烟花的颜色来自金属元素：含锶的化合物烧出洋红色，含钡的烧出黄绿色，含钠的是黄色，含铜的是绿色。这叫焰色。", "A firework's colours come from metal elements: strontium compounds burn crimson, barium compounds yellow-green, sodium yellow and copper green. These are flame colours."),
            ),
            // v1.50.0: eight more things, for elements that had none. Models: Tripo Smart Mesh, untextured, one plain colour each.
            // Greenwood & Earnshaw ch. 5 (magnesium: the lightest structural metal, alloys); PEP 必修第一册 第三章 第二节（合金）
            EverydayThing(
                "wheel", listOf("Mg"), L10n("镁合金轮毂", "Magnesium alloy wheel"),
                L10n("镁是常用的结构金属里最轻的，密度约 1.74 g/cm³，只有铝的三分之二左右。镁合金又轻又结实，用来做轮毂、相机和笔记本电脑的外壳。", "Magnesium is the lightest of the common structural metals: about 1.74 g/cm³, roughly two thirds of aluminium. Its alloys are light and strong, and go into wheels and the bodies of cameras and laptops."),
                ThingInside.Reaction("mg_1"), L10n("看镁的燃烧", "See magnesium burn"),
                tint = LabColor(0.8f, 0.82f, 0.85f), metal = true,
            ),
            // Greenwood & Earnshaw ch. 10 (tin: tinplate is its largest use)
            EverydayThing(
                "tin", listOf("Sn"), L10n("罐头盒", "Tin can"),
                L10n("罐头盒是马口铁做的：薄钢板的两面各镀了一层锡。锡不容易被食物里的酸腐蚀，把里面的铁保护起来。", "A food can is tinplate: thin steel sheet coated on both sides with tin. Tin stands up to the acids in food and protects the iron underneath."),
                tint = LabColor(0.82f, 0.83f, 0.8f), metal = true,
            ),
            // PEP 必修第二册 第六章 第一节（化学反应与能量变化：铅酸蓄电池）
            EverydayThing(
                "carbattery", listOf("Pb"), L10n("汽车蓄电池", "Car battery"),
                L10n("汽车里的铅酸蓄电池，负极是铅，正极是二氧化铅，泡在硫酸里。放电时两极都变成硫酸铅，充电时再变回来，所以能反复使用。", "A car's lead–acid battery has a negative plate of lead and a positive plate of lead dioxide, both in sulfuric acid. On discharge both turn into lead sulfate; charging turns them back, so the battery can be used again and again."),
                ThingInside.Reaction("pb_3"), L10n("看放电时的反应", "See the reaction on discharge"),
                tint = LabColor(0.16f, 0.17f, 0.2f),
            ),
            // PEP 九年级下册 第九单元 课题1（溶液的形成：碘酒）
            EverydayThing(
                "iodine", listOf("I"), L10n("碘酒", "Tincture of iodine"),
                L10n("碘酒是碘溶在酒精里的溶液，用来给皮肤消毒。这里碘是溶质，酒精是溶剂。", "Tincture of iodine is iodine dissolved in alcohol, used to disinfect the skin. Iodine is the solute and alcohol the solvent."),
                tint = LabColor(0.4f, 0.2f, 0.07f),
            ),
            // Greenwood & Earnshaw ch. 28 (silver halides and photography)
            EverydayThing(
                "film", listOf("Br"), L10n("胶卷", "Photographic film"),
                L10n("胶片的感光层里是极细的溴化银晶粒。光一照，溴化银分解出微小的银粒，冲洗后就留下了影像。", "The light-sensitive layer of film holds very fine grains of silver bromide. Light makes them give up tiny specks of silver, and developing the film turns these into the picture."),
                tint = LabColor(0.2f, 0.2f, 0.22f),
            ),
            // Greenwood & Earnshaw ch. 26–27 (rhodium, palladium and platinum in car exhaust catalysts)
            EverydayThing(
                "converter", listOf("Pt", "Pd", "Rh"), L10n("尾气催化转化器", "Catalytic converter"),
                L10n("汽车排气管上的催化转化器里是蜂窝状的陶瓷，表面涂着铂、钯、铑。它们把尾气里的一氧化碳、氮氧化物和没烧完的烃变成二氧化碳、氮气和水。", "The catalytic converter on a car's exhaust holds a ceramic honeycomb coated with platinum, palladium and rhodium. They turn the carbon monoxide, nitrogen oxides and unburnt hydrocarbons of the exhaust into carbon dioxide, nitrogen and water."),
                tint = LabColor(0.7f, 0.71f, 0.72f), metal = true,
            ),
            // Greenwood & Earnshaw ch. 31 (uranium: nuclear fission and reactors)
            EverydayThing(
                "tower", listOf("U"), L10n("核电站的冷却塔", "Cooling tower of a nuclear power station"),
                L10n("核电站用铀做燃料：铀-235 的原子核裂变时放出大量的热，把水烧成蒸汽去推动汽轮机发电。冷却塔上冒的白气是水蒸气，不是烟。", "A nuclear power station runs on uranium: the nuclei of uranium-235 split and give out a great deal of heat, which boils water into steam to drive the turbines. The white plume over a cooling tower is water vapour, not smoke."),
                tint = LabColor(0.78f, 0.77f, 0.74f),
            ),
            // Greenwood & Earnshaw ch. 6 (boron: borosilicate glass)
            EverydayThing(
                "cup", listOf("B"), L10n("耐热玻璃量杯", "Heat-resistant measuring cup"),
                L10n("耐热玻璃量杯和实验室的烧杯都是硼硅玻璃：玻璃里加了氧化硼，受热时膨胀得少，骤冷骤热也不容易裂。", "A heat-resistant measuring cup and a laboratory beaker are both borosilicate glass: boron oxide in the glass makes it expand little when heated, so sudden heat or cold seldom cracks it."),
                glass = true,
            ),
            // v1.57.0. PEP 九年级下册 第八单元 课题1（钛和钛合金：耐腐蚀，用于船舶等）; Greenwood & Earnshaw ch. 21 (titanium: strength, low density, resistance to sea water)
            EverydayThing(
                "submersible", listOf("Ti"), L10n("深海载人潜水器", "Deep-sea submersible"),
                L10n("载人潜水器的球形舱常用钛合金制造。钛合金强度高、密度小，又不怕海水腐蚀；水深每增加 10 米，压强大约增加 1 个大气压，几千米深处的水压全靠这个球壳顶住。", "The crew sphere of a deep-sea submersible is usually made of a titanium alloy: strong, light and untouched by sea water. Pressure rises by about one atmosphere for every 10 metres of depth, and at several kilometres down it is this shell that holds the sea out."),
                tint = LabColor(0.9f, 0.88f, 0.8f),
            ),
            // NASA, James Webb Space Telescope: the 18 primary mirror segments are beryllium coated with gold; Greenwood & Earnshaw ch. 5 (beryllium: light and stiff)
            EverydayThing(
                "telescope", listOf("Be"), L10n("空间望远镜的主镜", "The mirror of a space telescope"),
                L10n("韦布空间望远镜的主镜由 18 块六边形镜片拼成，镜片是铍做的，表面镀了一层极薄的金。铍很轻、很硬，在零下二百多摄氏度的太空里几乎不变形。", "The primary mirror of the James Webb Space Telescope is 18 hexagonal segments made of beryllium, each coated with a very thin layer of gold. Beryllium is very light and stiff, and hardly changes shape in the cold of space, more than two hundred degrees below zero Celsius."),
                tint = LabColor(0.9f, 0.72f, 0.3f), metal = true,
            ),
            // v1.58.0. Greenwood & Earnshaw ch. 22 (vanadium: most of it goes into steel as ferrovanadium)
            EverydayThing(
                "wrench", listOf("V"), L10n("铬钒钢扳手", "Chrome–vanadium wrench"),
                L10n("扳手上常刻着 Cr-V，意思是铬钒钢。钢里加进少量的钒，晶粒变得更细，强度和韧性都提高，工具不容易崩口、变形。世界上大部分的钒都用在了炼钢上。", "Wrenches are often stamped Cr-V: chrome–vanadium steel. A little vanadium in the steel makes its grains finer and raises both strength and toughness, so the tool does not chip or bend easily. Most of the world's vanadium goes into steel."),
                tint = LabColor(0.78f, 0.8f, 0.83f), metal = true,
            ),
            // GaN: a wide-band-gap semiconductor (about 3.4 eV; silicon 1.1 eV); Nobel Prize in Physics 2014 (GaN blue LEDs); Greenwood & Earnshaw ch. 7 (gallium and the III–V semiconductors)
            EverydayThing(
                "charger", listOf("Ga"), L10n("氮化镓充电器", "Gallium nitride charger"),
                L10n("新式的快充充电器里用的是氮化镓 GaN 做的开关器件。它的禁带比硅宽得多，耐压高、开关快、损耗小，所以充电器可以做得更小，发热也更少。蓝光 LED 用的也是氮化镓。", "A modern fast charger switches its current with devices made of gallium nitride, GaN. Its band gap is much wider than silicon's, so it stands higher voltages, switches faster and wastes less, and the charger can be smaller and run cooler. Blue LEDs are made of gallium nitride too."),
                tint = LabColor(0.95f, 0.95f, 0.93f),
            ),
            // v1.61.0. USGS Mineral Commodity Summaries, Scandium (principal use: aluminium–scandium alloys); Greenwood & Earnshaw ch. 20
            EverydayThing(
                "bicycle", listOf("Sc"), L10n("铝钪合金自行车架", "Aluminium–scandium bicycle frame"),
                L10n("往铝里加千分之几的钪，合金的强度明显提高，还容易焊接。钪很稀少也很贵，所以这种合金只用在讲究轻和结实的地方：高档自行车架、球棒和飞机零件。", "A few parts per thousand of scandium make aluminium markedly stronger and easy to weld. Scandium is scarce and dear, so the alloy is kept for things that must be light and strong: racing bicycle frames, bats and aircraft parts."),
                tint = LabColor(0.8f, 0.82f, 0.86f), metal = true,
            ),
            // Greenwood & Earnshaw ch. 10 (germanium: optical fibres and infrared optics)
            EverydayThing(
                "fibre", listOf("Ge"), L10n("光纤", "Optical fibre"),
                L10n("光纤是头发丝那么细的玻璃丝。它的芯里掺了二氧化锗，折射率比外面一层高，光在芯里一路全反射，传几十公里也跑不出去。上网的信号大多是这样送到家里的。", "An optical fibre is a thread of glass as fine as a hair. Its core is doped with germanium dioxide, which gives it a higher refractive index than the layer around it, so light is totally reflected along the core and stays in for tens of kilometres. Most internet signals reach homes this way."),
                tint = LabColor(0.95f, 0.75f, 0.2f),
            ),
            // Greenwood & Earnshaw ch. 16 (selenium: photoconductor, xerography)
            EverydayThing(
                "copier", listOf("Se"), L10n("复印机", "Photocopier"),
                L10n("硒在暗处几乎不导电，被光照到的地方却能导电。早期的复印机就靠涂着硒的感光鼓：亮处的电荷跑掉，暗处（字迹）的电荷留下来吸住墨粉。「硒鼓」这个名字就是这么来的，虽然现在的鼓多半改用有机材料了。", "Selenium hardly conducts in the dark but conducts where light falls on it. Early photocopiers relied on a drum coated with selenium: the charge leaks away where it is lit and stays where it is dark (the writing), and there it holds the toner. That is why the drum is still called a selenium drum in Chinese, though most are now made with organic materials."),
                tint = LabColor(0.9f, 0.9f, 0.88f),
            ),
            // Greenwood & Earnshaw ch. 18 (krypton: filling gas for lamps)
            EverydayThing(
                "torch", listOf("Kr"), L10n("氪气灯泡的手电筒", "Flashlight with a krypton bulb"),
                L10n("有些手电筒的小灯泡里充的是氪气。氪的原子比氩重，更能挡住钨丝上蒸发出来的钨原子，灯丝就可以烧得更热、更亮，灯泡还能做得更小。", "The small bulb of some flashlights is filled with krypton. Its atoms are heavier than argon's and hold back the tungsten atoms evaporating from the filament better, so the filament can run hotter and brighter and the bulb can be smaller."),
                tint = LabColor(0.25f, 0.26f, 0.3f), metal = true,
            ),
            // v1.63.0. Greenwood & Earnshaw ch. 22 (niobium: Nb–Ti alloy wire for superconducting magnets)
            EverydayThing(
                "mri", listOf("Nb"), L10n("核磁共振仪", "MRI scanner"),
                L10n("核磁共振仪那个大圆筒里是用铌钛合金线绕成的线圈，泡在约 −269 ℃ 的液氦里。这么冷的时候铌钛合金成了超导体，电阻为零，通上的电流可以一直流下去，不用再供电也能维持很强的磁场。", "Inside the big ring of an MRI scanner are coils wound from niobium–titanium wire, kept in liquid helium at about −269 °C. That cold, the alloy is a superconductor with no resistance at all, so the current once started keeps flowing and holds a very strong magnetic field with no further power."),
                tint = LabColor(0.92f, 0.93f, 0.95f),
            ),
            // Greenwood & Earnshaw ch. 21 (zirconium: ZrO2 ceramics)
            EverydayThing(
                "knife", listOf("Zr"), L10n("陶瓷刀", "Ceramic knife"),
                L10n("陶瓷刀的白色刀片是二氧化锆 ZrO₂ 烧成的。它比钢硬得多，刀刃很久都不钝，也不会生锈；不过它比较脆，掉在地上或者拿去撬东西容易崩口。", "The white blade of a ceramic knife is fired from zirconium dioxide, ZrO₂. It is much harder than steel, so the edge stays sharp for a long time, and it cannot rust; but it is brittle and chips if dropped or used to pry."),
                tint = LabColor(0.96f, 0.96f, 0.95f),
            ),
            // Greenwood & Earnshaw ch. 18 (xenon: discharge lamps)
            EverydayThing(
                "headlight", listOf("Xe"), L10n("氙气大灯", "Xenon headlight"),
                L10n("氙气大灯没有灯丝。一个小小的石英泡里充着氙气和少量金属卤化物，两个电极之间加上高电压，气体被击穿，形成一道很亮的电弧。氙气让灯一通电就亮，发出的光接近日光的白色。", "A xenon headlight has no filament. A tiny quartz capsule holds xenon and a little metal halide; a high voltage across two electrodes breaks the gas down into a very bright arc. The xenon makes the lamp light at once, and the light is a white close to daylight."),
                tint = LabColor(0.8f, 0.83f, 0.88f), metal = true,
            ),
            // Greenwood & Earnshaw ch. 30 (lanthanides: mischmetal and lighter flints)
            EverydayThing(
                "lighter", listOf("Ce"), L10n("打火机的火石", "Lighter flint"),
                L10n("打火机的「火石」不是石头，而是铈、镧等稀土金属和铁做成的合金。砂轮从它上面刮下细屑，细屑因摩擦发热，一碰到空气就烧起来，溅出的火花把燃料点着。", "The \"flint\" of a lighter is not a stone but an alloy of cerium, lanthanum and other rare-earth metals with iron. The wheel scrapes off fine shavings; heated by the friction, they catch fire as soon as they meet the air, and the sparks light the fuel."),
                tint = LabColor(0.82f, 0.8f, 0.74f), metal = true,
            ),
            // Sagawa et al., J. Appl. Phys. 55, 2083 (1984), DOI 10.1063/1.333572 (Nd–Fe–B permanent magnet); Greenwood & Earnshaw ch. 30
            EverydayThing(
                "headphones", listOf("Nd"), L10n("耳机", "Headphones"),
                L10n("耳机里推动振膜的那块磁铁，多半是钕铁硼 Nd₂Fe₁₄B。它是常用的永磁体里磁性最强的一种，小小一块就够用，所以耳机可以做得又小又轻。这种磁体是 1984 年才发表的，硬盘、电动车的电机和风力发电机里也都有它。", "The magnet that drives the diaphragm in a headphone is usually neodymium–iron–boron, Nd₂Fe₁₄B. It is the strongest permanent magnet in common use, so a small piece is enough and headphones can be small and light. The magnet was first reported only in 1984; it is also in hard drives, electric-car motors and wind turbines."),
                tint = LabColor(0.2f, 0.2f, 0.23f),
            ),
            // Greenwood & Earnshaw ch. 31 (americium-241 in smoke detectors)
            EverydayThing(
                "smokealarm", listOf("Am"), L10n("烟雾报警器", "Smoke detector"),
                L10n("有一种烟雾报警器（离子式）里装着不到一微克的镅-241。它放出的 α 粒子把两块电极之间的空气电离，于是有一点很小的电流。烟飘进来，离子附到烟的颗粒上，电流变小，报警器就响了。α 粒子在空气里只能走几厘米，穿不出外壳。", "One kind of smoke detector (the ionisation type) holds less than a microgram of americium-241. Its alpha particles ionise the air between two electrodes, so a tiny current flows. When smoke drifts in, the ions stick to the smoke particles, the current drops and the alarm sounds. Alpha particles travel only a few centimetres in air and cannot get out of the case."),
                tint = LabColor(0.95f, 0.95f, 0.93f),
            ),
            // Greenwood & Earnshaw ch. 7 (indium: indium tin oxide, transparent conducting films)
            EverydayThing(
                "touchscreen", listOf("In"), L10n("触摸屏", "Touch screen"),
                L10n("手机屏幕的玻璃上镀着一层氧化铟锡（ITO），是在氧化铟 In₂O₃ 里掺了一点锡。它既透明又导电，这两样很少能同时做到。手指碰到屏幕，会改变那一点的电场，手机就知道你点了哪里。", "The glass of a phone screen carries a thin film of indium tin oxide (ITO): indium oxide, In₂O₃, with a little tin added. It is both transparent and electrically conducting, which few materials manage at once. A fingertip changes the electric field at one spot, and the phone works out where you touched."),
                tint = LabColor(0.12f, 0.13f, 0.16f),
            ),
            // BIPM, The International System of Units (SI Brochure), 9th ed. 2019 (definition of the second); Greenwood & Earnshaw ch. 4 (rubidium, caesium)
            EverydayThing(
                "satellite", listOf("Rb", "Cs"), L10n("导航卫星", "Navigation satellite"),
                L10n("导航卫星上带着铷原子钟或铯原子钟。「秒」就是用铯定义的：铯-133 原子在两个能级之间跃迁，对应的辐射振荡 9 192 631 770 次是一秒。手机靠比较几颗卫星发来的时间算出自己的位置；钟差十亿分之一秒，距离就差大约 30 厘米。", "Navigation satellites carry rubidium or caesium atomic clocks. The second itself is defined by caesium: 9 192 631 770 oscillations of the radiation from a transition between two energy levels of the caesium-133 atom make one second. A phone finds its position by comparing the times sent by several satellites; a clock error of one billionth of a second is about 30 centimetres of distance."),
                tint = LabColor(0.78f, 0.8f, 0.84f), metal = true,
            ),
            // Greenwood & Earnshaw ch. 13 (bismuth)
            EverydayThing(
                "bismuth", listOf("Bi"), L10n("铋晶体", "Bismuth crystal"),
                L10n("铋是一种很重的金属，却几乎没有毒，271 ℃ 就熔化。把熔化的铋慢慢放凉，晶体的棱边长得比面中间快，于是长成一圈圈像台阶的方形漏斗。表面那层彩虹色不是颜料，是一层很薄的氧化膜，薄厚不同，反射出的颜色也不同。", "Bismuth is a very heavy metal, yet almost non-toxic, and it melts at only 271 °C. When molten bismuth cools slowly, the edges of a crystal grow faster than the middle of its faces, so it builds square, stepped hoppers. The rainbow colours are not a pigment but a very thin oxide film: different thicknesses reflect different colours."),
                tint = LabColor(0.72f, 0.62f, 0.82f), metal = true,
            ),
            // Greenwood & Earnshaw ch. 25 (ruthenium, osmium), ch. 26 (iridium)
            EverydayThing(
                "pen", listOf("Ir", "Os", "Ru"), L10n("钢笔尖", "Fountain-pen nib"),
                L10n("钢笔尖最前端焊着一粒很小的硬合金，写字时磨纸的就是它。早年用的是锇和铱的天然合金，所以中文把这种笔叫「铱金笔」；现在的笔尖多半改用含钌的合金。铂族金属又硬又不怕墨水腐蚀，一粒可以写上很多年。", "At the very tip of a fountain-pen nib is a tiny bead of hard alloy, and that is what rubs on the paper. Early nibs used a natural alloy of osmium and iridium, which is why such tips are still called \"iridium\"; most modern ones use alloys containing ruthenium. The platinum-group metals are hard and are not attacked by ink, so one bead lasts for many years of writing."),
                tint = LabColor(0.2f, 0.27f, 0.46f),
            ),
            // Greenwood & Earnshaw ch. 30 (lanthanides: phosphors), ch. 20 (yttrium)
            EverydayThing(
                "cfl", listOf("Y", "Eu", "Tb"), L10n("节能灯", "Energy-saving lamp"),
                L10n("节能灯的管子里有一点汞蒸气，通电后发出看不见的紫外线。管壁内侧涂着三种荧光粉，把紫外线变成可见光：红光来自掺铕的氧化钇 Y₂O₃，绿光来自含铽的荧光粉，蓝光来自另一种含铕的荧光粉。红、绿、蓝合在一起，看上去就是白光。", "The tube of an energy-saving lamp holds a little mercury vapour, which gives out invisible ultraviolet light when current flows. Three phosphors coated on the inside of the glass turn it into visible light: red from yttrium oxide, Y₂O₃, with a little europium; green from a phosphor containing terbium; blue from another one containing europium. Red, green and blue together look white."),
                tint = LabColor(0.96f, 0.96f, 0.94f),
            ),
            // Greenwood & Earnshaw ch. 29 (cadmium), ch. 16 (tellurium)
            EverydayThing(
                "solarpanel", listOf("Cd", "Te"), L10n("薄膜太阳能板", "Thin-film solar panel"),
                L10n("有一类太阳能板不用硅，而是在玻璃上镀一层碲化镉 CdTe。它吸收阳光的本领很强，只要几微米厚，比头发丝细得多，就能把照进来的光几乎全部吸收。镉有毒，所以这种板子是密封的，用旧以后要回收。", "One kind of solar panel uses no silicon: a film of cadmium telluride, CdTe, is laid on glass. It absorbs sunlight so strongly that a layer a few micrometres thick, far thinner than a hair, takes in nearly all the light that falls on it. Cadmium is toxic, so the panels are sealed and are recycled at the end of their life."),
                tint = LabColor(0.14f, 0.18f, 0.3f),
            ),
            // Greenwood & Earnshaw ch. 13 (arsenic: gallium arsenide), ch. 7 (gallium)
            EverydayThing(
                "remote", listOf("As", "Ga"), L10n("遥控器", "Remote control"),
                L10n("遥控器前端那颗小灯是砷化镓 GaAs 做的发光二极管。它发出的是波长大约 940 纳米的红外光，人眼看不见，电视上的接收器却能认出来。按一下按键，它就按一定的节奏闪烁，把指令送过去。用手机摄像头对着它看，常常能看到它在闪。", "The small lamp at the front of a remote control is a light-emitting diode made of gallium arsenide, GaAs. It gives out infrared light of about 940 nanometres, which the eye cannot see but the receiver on the television can. Press a key and it flashes in a set pattern that carries the command. Through a phone camera you can often see it flicker."),
                tint = LabColor(0.36f, 0.37f, 0.4f),
            ),
            // Greenwood & Earnshaw ch. 30 (lanthanum oxide in optical glass)
            EverydayThing(
                "lens", listOf("La"), L10n("相机镜头", "Camera lens"),
                L10n("好的相机镜头里有几片「镧玻璃」，是在玻璃里加了氧化镧 La₂O₃。它折射光的本领强，各种颜色的光被分开的程度却小，所以镜片可以做得更薄，拍出的画面边缘也不容易出现彩色的边。", "A good camera lens contains a few elements of lanthanum glass, made by adding lanthanum oxide, La₂O₃. It bends light strongly yet spreads the colours apart only a little, so the elements can be thinner and the picture shows less colour fringing at the edges."),
                tint = LabColor(0.13f, 0.13f, 0.15f),
            ),
            // Greenwood & Earnshaw ch. 24 (rhenium)
            EverydayThing(
                "jetengine", listOf("Re"), L10n("喷气发动机", "Jet engine"),
                L10n("喷气发动机里最热的地方是涡轮叶片，周围的燃气温度比叶片合金的熔点还高，靠内部通冷空气才撑得住。叶片用镍基高温合金整块长成一个单晶，里面加了百分之几的铼。铼的熔点是 3186 ℃，在金属里仅次于钨；加了它，叶片在高温下被长期拉扯也不容易慢慢变形。", "The hottest part of a jet engine is the turbine blades: the gas around them is hotter than the melting point of the blade alloy, and they survive only because cooling air flows inside. Each blade is grown as a single crystal of a nickel superalloy with a few per cent of rhenium. Rhenium melts at 3186 °C, second only to tungsten among the metals; with it, a blade pulled hard at high temperature for a long time is much slower to creep out of shape."),
                tint = LabColor(0.75f, 0.77f, 0.8f), metal = true,
            ),
        )

    fun forSymbol(symbol: String): List<EverydayThing> = ALL.filter { symbol in it.symbols }

    fun thing(id: String): EverydayThing? = ALL.firstOrNull { it.id == id }
}
