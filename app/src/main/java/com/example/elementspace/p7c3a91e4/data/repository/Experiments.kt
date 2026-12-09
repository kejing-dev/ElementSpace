package com.example.elementspace.p7c3a91e4.data.repository

import com.example.elementspace.p7c3a91e4.domain.model.Experiment
import com.example.elementspace.p7c3a91e4.domain.model.L10n
import com.example.elementspace.p7c3a91e4.domain.model.LabChoice
import com.example.elementspace.p7c3a91e4.domain.model.LabColor
import com.example.elementspace.p7c3a91e4.domain.model.LabEffect
import com.example.elementspace.p7c3a91e4.domain.model.LabProp
import com.example.elementspace.p7c3a91e4.domain.model.LabStep
import com.example.elementspace.p7c3a91e4.domain.model.Vec3

/**
 * The lab bench (v1.9.0, twelve experiments since v1.9.1), chosen for what you see. Every observation is worded
 * after the PEP textbooks (九年级 units 2, 5, 8, 10; 必修第一册 ch. 2; 必修第二册 ch. 5, 8) and each
 * experiment links to its reaction in the library for the atom-level view. Positions are scene
 * units above the bench top (y = 0), x to the right, z toward the viewer.
 */
object Experiments {
    private fun c(r: Float, g: Float, b: Float, a: Float = 1f) = LabColor(r, g, b, a)

    private fun v(x: Float, y: Float, z: Float = 0f) = Vec3(x, y, z)

    private val J2 = L10n("人教版九年级《化学》（2012）第二单元「我们周围的空气」", "PEP Chemistry Grade 9 (2012), Unit 2 (The air around us)")
    private val J5 = L10n("人教版九年级《化学》（2012）第五单元「化学方程式」", "PEP Chemistry Grade 9 (2012), Unit 5 (Chemical equations)")
    private val J6 = L10n("人教版九年级《化学》（2012）第六单元「碳和碳的氧化物」", "PEP Chemistry Grade 9 (2012), Unit 6 (Carbon and its oxides)")
    private val J8 = L10n("人教版九年级《化学》（2012）第八单元「金属和金属材料」", "PEP Chemistry Grade 9 (2012), Unit 8 (Metals)")
    private val J10 = L10n("人教版九年级《化学》（2012）第十单元「酸和碱」", "PEP Chemistry Grade 9 (2012), Unit 10 (Acids and bases)")
    private val S1_21 = L10n("人教版高中《化学》必修第一册 第二章第一节「钠及其化合物」", "PEP High-school Chemistry Book 1, Ch. 2 §1 (Sodium and its compounds)")
    private val S2_52 = L10n("人教版高中《化学》必修第二册 第五章第二节「氮及其化合物」", "PEP High-school Chemistry Book 2, Ch. 5 §2 (Nitrogen and its compounds)")
    private val S2_81 = L10n("人教版高中《化学》必修第二册 第八章第一节「自然资源的开发利用」", "PEP High-school Chemistry Book 2, Ch. 8 §1 (Using natural resources)")

    private val J11 = L10n("人教版九年级《化学》（2012）第十一单元「盐 化肥」", "PEP Chemistry Grade 9 (2012), Unit 11 (Salts and fertilisers)")
    private val S1_31 = L10n("人教版高中《化学》必修第一册 第三章第一节「铁及其化合物」", "PEP High-school Chemistry Book 1, Ch. 3 §1 (Iron and its compounds)")
    private val X1_34 = L10n("人教版高中《化学》选择性必修1 第三章第四节「沉淀溶解平衡」", "PEP High-school Chemistry Selective Compulsory 1, Ch. 3 §4 (Solubility equilibria)")
    private val S1_23 = L10n("人教版高中《化学》必修第一册 第二章第三节「物质的量」", "PEP High-school Chemistry Book 1, Ch. 2 §3 (Amount of substance)")
    private val S1_12 = L10n("人教版高中《化学》必修第一册 第一章第二节「离子反应」", "PEP High-school Chemistry Book 1, Ch. 1 §2 (Ionic reactions)")
    private val S1_41 = L10n("人教版高中《化学》必修第一册 第四章第一节「原子结构与元素周期表」", "PEP High-school Chemistry Book 1, Ch. 4 §1 (Atomic structure and the periodic table)")
    private val S2_OLD_11 = L10n("人教版高中《化学》必修 2（2007 年版）第一章第一节「元素周期表」实验 1-1", "PEP High-school Chemistry Book 2 (2007 edition), Ch. 1 §1 (The periodic table), Experiment 1-1")
    private val S1_OLD_32 = L10n("人教版高中《化学》必修 1（2007 年版）第三章第二节「几种重要的金属化合物」实验 3-7、3-8", "PEP High-school Chemistry Book 1 (2007 edition), Ch. 3 §2 (Some important compounds of metals), Experiments 3-7 and 3-8")
    private val X2_34 = L10n("人教版高中《化学》选择性必修2 第三章第四节「配合物与超分子」实验 3-3", "PEP High-school Chemistry Selective Compulsory 2, Ch. 3 §4 (Complexes and supramolecules), Experiment 3-3")
    private val S1_11 = L10n("人教版高中《化学》必修第一册 第一章第一节「物质的分类及转化」实验 1-1", "PEP High-school Chemistry Book 1, Ch. 1 §1 (Classifying and converting substances), Experiment 1-1")
    private val S2_51 = L10n("人教版高中《化学》必修第二册 第五章第一节「硫及其化合物」", "PEP High-school Chemistry Book 2, Ch. 5 §1 (Sulfur and its compounds)")
    private val S2_61 = L10n("人教版高中《化学》必修第二册 第六章第一节「化学反应与能量变化」实验 6-3", "PEP High-school Chemistry Book 2, Ch. 6 §1 (Chemical reactions and energy), Experiment 6-3")
    private val X1_42 = L10n("人教版高中《化学》选择性必修1 第四章第二节「电解池」实验 4-2", "PEP High-school Chemistry Selective Compulsory 1, Ch. 4 §2 (Electrolytic cells), Experiment 4-2")
    private val X1_32 = L10n("人教版高中《化学》选择性必修1 第三章第二节「水的电离和溶液的pH」酸碱中和滴定", "PEP High-school Chemistry Selective Compulsory 1, Ch. 3 §2 (The ionisation of water and pH), acid–base titration")
    private val S1_OLD = L10n("人教版高中《化学》必修 1（2007 年版）第一章第一节「化学实验基本方法」实验 1-4", "PEP High-school Chemistry Book 1 (2007 edition), Ch. 1 §1 (Basic laboratory methods), Experiment 1-4")

    private val S2_72 = L10n("人教版高中《化学》必修第二册 第七章第二节「乙烯与有机高分子材料」", "PEP High-school Chemistry Book 2, Ch. 7 §2 (Ethylene and polymers)")
    private val X3_32 = L10n("人教版高中《化学》选择性必修3 第三章第二节「醇 酚」", "PEP High-school Chemistry Selective Compulsory 3, Ch. 3 §2 (Alcohols and phenols)")
    private val X3_33 = L10n("人教版高中《化学》选择性必修3 第三章第三节「醛 酮」", "PEP High-school Chemistry Selective Compulsory 3, Ch. 3 §3 (Aldehydes and ketones)")

    private val LAMP_FLAME = c(1f, 0.72f, 0.28f)
    private val WATER = c(0.72f, 0.87f, 1f, 0.32f)
    private val SILVER = c(0.86f, 0.88f, 0.9f)
    private val COPPER = c(0.82f, 0.45f, 0.25f)
    private val BLACK = c(0.08f, 0.08f, 0.09f)
    private val WHITE = c(1f, 1f, 1f)

    private const val WICK = 0.37f
    private const val BEAKER = 0.42f
    private const val BEAKER_R = 0.165f
    private const val LEVEL = 0.24f

    private fun lamp() = LabProp("lamp", 0f, 0f, 0.34f)

    private fun beaker() = LabProp("beaker", 0f, 0f, BEAKER, glass = true)

    private fun liquid(color: LabColor, seconds: Float = 0f) = LabEffect.Liquid(v(0f, 0.012f), BEAKER_R, LEVEL, color, seconds)

    /** NO₂ filling the beaker above the acid: red-brown, denser than air, so it stays in the beaker. */
    private fun brownGas(seconds: Float = 0f) = LabEffect.Liquid(v(0f, LEVEL + 0.016f), BEAKER_R * 0.97f, BEAKER - LEVEL - 0.04f, c(0.6f, 0.26f, 0.07f, 0.5f), seconds, gas = true)

    /** The two candles of the stepped-candle experiment, each with its wick. */
    private fun candles() =
        listOf(
            LabEffect.Solid(v(-0.06f, 0.05f), Vec3(0.03f, 0.08f, 0.03f), c(0.96f, 0.94f, 0.86f)),
            LabEffect.Solid(v(0.06f, 0.1f), Vec3(0.03f, 0.18f, 0.03f), c(0.96f, 0.94f, 0.86f)),
            LabEffect.Solid(v(-0.06f, 0.096f), Vec3(0.004f, 0.014f, 0.004f), BLACK),
            LabEffect.Solid(v(0.06f, 0.196f), Vec3(0.004f, 0.014f, 0.004f), BLACK),
        )

    private val GLASS = c(0.86f, 0.94f, 1f, 0.3f)
    private val TOOL = c(0.3f, 0.3f, 0.32f)

    /** A platinum wire fused into a glass rod, held from the right; the little loop at [x], [y] carries the salt. */
    private fun platinumWire(x: Float, y: Float): List<LabEffect> =
        listOf(
            LabEffect.Solid(v(x + 0.065f, y), Vec3(0.13f, 0.004f, 0.004f), SILVER, metal = true),
            LabEffect.Solid(v(x, y), Vec3(0.014f, 0.014f, 0.005f), SILVER, round = true, metal = true),
            LabEffect.Solid(v(x + 0.22f, y), Vec3(0.2f, 0.014f, 0.014f), GLASS, glass = true),
        )

    /** Crucible tongs gripping something at [x], [y] and held from the upper right: two arms closing on the grip. */
    private fun tongs(x: Float, y: Float): List<LabEffect> =
        listOf(-46f, -55f).map { lean ->
            val a = Math.toRadians(-lean.toDouble())
            LabEffect.Solid(v(x + (0.14f * kotlin.math.sin(a)).toFloat(), y + (0.14f * kotlin.math.cos(a)).toFloat()), Vec3(0.007f, 0.28f, 0.007f), TOOL, metal = true, tilt = lean)
        }

    /** The cup of a deflagrating spoon at [x], [y]; its stem is the wire above it. */
    private fun spoonCup(x: Float, y: Float) = LabEffect.Solid(v(x, y), Vec3(0.058f, 0.03f, 0.058f), TOOL, round = true, metal = true)

    // ---- v1.20.0: glassware held on an iron stand ---------------------------------------------------

    private val IRON = c(0.2f, 0.21f, 0.23f)
    private const val STAND_X = 0.24f
    private const val STAND_H = 0.8f

    /** Where the stand's ring is: it reaches out to the left of the rod. */
    private const val RING_X = STAND_X - 0.27f
    private const val RING_Y = 0.58f

    private fun stand() = LabProp("stand", STAND_X, 0.02f, STAND_H, tint = IRON, metal = true)

    /** A small beaker under the ring, to catch what comes down. */
    private const val CUP = 0.26f
    private const val CUP_R = 0.1f

    private fun cup(x: Float = RING_X) = LabProp("beaker", x, 0f, CUP, glass = true)

    private fun inCup(height: Float, color: LabColor, x: Float = RING_X, seconds: Float = 0f) = LabEffect.Liquid(v(x, 0.01f), CUP_R, height, color, seconds)

    /** A glass stirring rod leaning from the upper right down to [x], [y]. */
    private fun glassRod(x: Float, y: Float, length: Float = 0.32f): LabEffect {
        val a = Math.toRadians(35.0)
        return LabEffect.Solid(v(x + (length / 2f * kotlin.math.sin(a)).toFloat(), y + (length / 2f * kotlin.math.cos(a)).toFloat()), Vec3(0.012f, length, 0.012f), GLASS, glass = true, tilt = -35f)
    }

    private val MUDDY = c(0.6f, 0.5f, 0.36f, 0.8f)
    private val IODINE_WATER = c(0.82f, 0.56f, 0.16f, 0.6f)
    private val PALE = c(0.95f, 0.9f, 0.7f, 0.3f)
    private val CCL4 = c(0.9f, 0.95f, 1f, 0.3f)
    private val IODINE_CCL4 = c(0.56f, 0.1f, 0.6f, 0.78f)
    private val PINK = c(0.93f, 0.2f, 0.5f, 0.62f)
    // Water-clear but seen: at alpha 0.26 a beaker of it looked empty (QA round 10, silver mirror).
    private val COLOURLESS = c(0.85f, 0.93f, 1f, 0.4f)
    private val BROMINE_WATER = c(0.96f, 0.7f, 0.18f, 0.5f)
    private val BROMINE_CCL4 = c(0.86f, 0.33f, 0.06f, 0.78f)
    private val STARCH_BLUE = c(0.08f, 0.13f, 0.5f, 0.82f)

    /** How deep the carbon tetrachloride lies under the water in the beaker. */
    private const val LOWER = 0.07f

    // ---- v1.56.0: two electrodes standing in the beaker, joined by a wire through a small box ----------

    private const val POLE_X = 0.08f
    private const val POLE_TOP = 0.5f
    private val ZINC = c(0.62f, 0.64f, 0.68f)
    private val GRAPHITE = c(0.12f, 0.12f, 0.13f)
    private val WIRE = c(0.15f, 0.15f, 0.16f)

    /** A metal strip standing in the beaker at [x], its top above the rim. */
    private fun strip(x: Float, color: LabColor) = LabEffect.Solid(v(x, 0.27f), Vec3(0.04f, 0.46f, 0.008f), color, metal = true)

    /** A graphite rod standing in the beaker at [x]. */
    private fun rod(x: Float) = LabEffect.Solid(v(x, 0.27f), Vec3(0.022f, 0.46f, 0.022f), GRAPHITE)

    /** Wires from the tops of both electrodes up to a box between them (a meter or a power supply), with a small lamp on it that is lit while current flows. */
    private fun circuit(box: LabColor, lamp: LabColor): List<LabEffect> =
        listOf(
            LabEffect.Solid(v(-POLE_X, POLE_TOP + 0.05f), Vec3(0.005f, 0.1f, 0.005f), WIRE),
            LabEffect.Solid(v(POLE_X, POLE_TOP + 0.05f), Vec3(0.005f, 0.1f, 0.005f), WIRE),
            LabEffect.Solid(v(0f, POLE_TOP + 0.1f), Vec3(POLE_X * 2f, 0.005f, 0.005f), WIRE),
            LabEffect.Solid(v(0f, POLE_TOP + 0.1f), Vec3(0.08f, 0.055f, 0.04f), box),
            LabEffect.Solid(v(0f, POLE_TOP + 0.1f, 0.026f), Vec3(0.018f, 0.018f, 0.018f), lamp, round = true, glowing = true),
        )

    // ---- v1.59.0: a burette held over a conical flask ------------------------------------------------

    private const val FLASK = 0.3f
    private const val BURETTE_BOTTOM = 0.42f
    private const val BURETTE_LENGTH = 0.52f

    /** A burette clamped over the ring position: a glass tube, its narrow tip, and the acid in it up to [level] (0..1 of the tube). */
    private fun burette(level: Float): List<LabEffect> =
        listOf(
            LabEffect.Solid(v(RING_X, BURETTE_BOTTOM + BURETTE_LENGTH / 2f), Vec3(0.036f, BURETTE_LENGTH, 0.036f), GLASS, glass = true),
            LabEffect.Solid(v(RING_X, BURETTE_BOTTOM - 0.035f), Vec3(0.01f, 0.07f, 0.01f), GLASS, glass = true),
            // The stopcock: a dark bar across the bottom of the tube. Without it and the tinted acid the burette could hardly be seen (clear glass 2.4 cm thick in scene terms).
            LabEffect.Solid(v(RING_X, BURETTE_BOTTOM), Vec3(0.07f, 0.014f, 0.014f), TOOL),
            LabEffect.Liquid(v(RING_X, BURETTE_BOTTOM + 0.012f), 0.013f, (BURETTE_LENGTH - 0.04f) * level, c(0.45f, 0.7f, 1f, 0.8f)),
        )

    /** What is in the conical flask. */
    private fun inFlask(color: LabColor, seconds: Float = 0f) = LabEffect.Liquid(v(RING_X, 0.012f), 0.075f, 0.05f, color, seconds)

    private val PERMANGANATE = c(0.5f, 0.08f, 0.45f, 0.72f)

    /** A glass delivery tube dipping into the beaker. */
    private fun gasTube() = LabEffect.Solid(v(0.05f, 0.32f), Vec3(0.016f, 0.5f, 0.016f), GLASS, glass = true)

    private fun lampFlame(size: Float = 1f) = LabEffect.Flame(v(0f, WICK), LAMP_FLAME, size)

    val ALL: List<Experiment> =
        listOf(
            Experiment(
                id = "flame_test",
                name = L10n("焰色试验", "Flame test"),
                setup = L10n("台上有一盏酒精灯、一根铂丝和几种金属的盐。", "On the bench: an alcohol lamp, a platinum wire and salts of several metals."),
                props = listOf(lamp()),
                start = platinumWire(0.09f, 0.42f),
                steps =
                    listOf(
                        LabStep(
                            L10n("点燃酒精灯", "Light the lamp"),
                            L10n("选一种盐：用铂丝蘸一点，伸进火焰里，看火焰的颜色。", "Pick a salt: dip the wire in it, hold it in the flame and watch the colour."),
                            listOf(lampFlame()) + platinumWire(0.02f, WICK + 0.07f),
                        )
                    ),
                choices =
                    listOf(
                        LabChoice(L10n("钠 Na", "Sodium Na"), L10n("钠：黄色。", "Sodium: yellow."), c(1f, 0.78f, 0.08f)),
                        LabChoice(L10n("钾 K", "Potassium K"), L10n("钾：紫色（要透过蓝色钴玻璃看，滤掉钠的黄光）。", "Potassium: lilac (viewed through blue cobalt glass to filter out sodium's yellow)."), c(0.7f, 0.48f, 1f)),
                        LabChoice(L10n("锂 Li", "Lithium Li"), L10n("锂：紫红色。", "Lithium: crimson."), c(0.95f, 0.1f, 0.32f)),
                        LabChoice(L10n("钙 Ca", "Calcium Ca"), L10n("钙：砖红色。", "Calcium: brick red."), c(1f, 0.36f, 0.14f)),
                        LabChoice(L10n("锶 Sr", "Strontium Sr"), L10n("锶：洋红色（焰火里的红色）。", "Strontium: scarlet (the red of fireworks)."), c(1f, 0.1f, 0.18f)),
                        LabChoice(L10n("钡 Ba", "Barium Ba"), L10n("钡：黄绿色。", "Barium: yellow-green."), c(0.62f, 0.95f, 0.28f)),
                        LabChoice(L10n("铜 Cu", "Copper Cu"), L10n("铜：绿色。", "Copper: green."), c(0.12f, 0.92f, 0.5f)),
                    ),
                adjust = L10n("火力", "Flame"),
                source = S1_21,
            ),
            Experiment(
                id = "mg_burn",
                name = L10n("镁条燃烧", "Burning magnesium"),
                setup = L10n("坩埚钳夹着一段打磨过的镁条，旁边是酒精灯。", "A strip of polished magnesium ribbon, held beside an alcohol lamp."),
                props = listOf(lamp()),
                start = listOf(LabEffect.Solid(v(0.3f, 0.52f), Vec3(0.2f, 0.008f, 0.03f), SILVER, metal = true)) + tongs(0.39f, 0.52f),
                steps =
                    listOf(
                        LabStep(
                            L10n("点燃酒精灯", "Light the lamp"),
                            L10n("镁条是银白色的金属。", "Magnesium ribbon is a silvery metal."),
                            listOf(lampFlame(), LabEffect.Solid(v(0.3f, 0.52f), Vec3(0.2f, 0.008f, 0.03f), SILVER, metal = true)) + tongs(0.39f, 0.52f),
                        ),
                        LabStep(
                            L10n("把镁条伸进火焰", "Hold the ribbon in the flame"),
                            L10n("镁条剧烈燃烧，发出耀眼的白光，放出大量的热，生成白色固体。", "The ribbon burns fiercely with a dazzling white light and much heat, forming a white solid."),
                            listOf(
                                lampFlame(),
                                LabEffect.Solid(v(0.13f, 0.5f), Vec3(0.2f, 0.008f, 0.03f), WHITE, glowing = true),
                                *tongs(0.22f, 0.5f).toTypedArray(),
                                LabEffect.Glow(v(0.04f, 0.5f), c(1f, 1f, 0.97f), 0.55f, 3f),
                                LabEffect.Sparks(v(0.04f, 0.5f), c(1f, 1f, 0.9f), 26f, 0.5f),
                                LabEffect.Smoke(v(0.04f, 0.6f), c(1f, 1f, 1f, 0.5f), 7f),
                            ),
                        ),
                        LabStep(
                            L10n("看剩下了什么", "See what is left"),
                            L10n("燃烧后剩下白色粉末：氧化镁 MgO。2Mg + O₂ = 2MgO（点燃）。", "A white powder is left: magnesium oxide, MgO. 2Mg + O₂ = 2MgO (ignite)."),
                            listOf(lampFlame(), LabEffect.Solid(v(0.24f, 0.02f, 0.1f), Vec3(0.12f, 0.03f, 0.09f), WHITE, round = true)),
                        ),
                    ),
                reactionId = "mg_1",
                source = J5,
            ),
            Experiment(
                id = "fe_o2",
                name = L10n("铁丝在氧气中燃烧", "Iron wire burning in oxygen"),
                setup = L10n("集气瓶里装满氧气，瓶底留了少量水。铁丝下端系着一根火柴。", "A gas jar full of oxygen with a little water at the bottom. The iron wire has a match tied to its end."),
                props = listOf(LabProp("gasjar", 0f, 0f, 0.5f, glass = true)),
                start =
                    listOf(
                        LabEffect.Liquid(v(0f, 0.012f), 0.118f, 0.03f, WATER),
                        LabEffect.Solid(v(0f, 0.68f), Vec3(0.008f, 0.3f, 0.008f), c(0.3f, 0.3f, 0.32f), metal = true),
                    ),
                steps =
                    listOf(
                        LabStep(
                            L10n("把烧红的铁丝伸进瓶里", "Lower the red-hot wire into the jar"),
                            L10n("铁丝剧烈燃烧，火星四射，放出大量的热，生成黑色固体。", "The wire burns fiercely, throwing sparks in all directions and giving out much heat; a black solid forms."),
                            listOf(
                                LabEffect.Liquid(v(0f, 0.012f), 0.118f, 0.03f, WATER),
                                LabEffect.Solid(v(0f, 0.42f), Vec3(0.008f, 0.3f, 0.008f), c(0.3f, 0.3f, 0.32f), metal = true),
                                LabEffect.Glow(v(0f, 0.26f), c(1f, 0.75f, 0.35f), 0.2f, 1.2f),
                                LabEffect.Sparks(v(0f, 0.26f), c(1f, 0.8f, 0.4f), 40f, 0.42f),
                            ),
                        ),
                        LabStep(
                            L10n("看瓶底", "Look at the bottom"),
                            L10n("瓶底落下黑色固体：四氧化三铁 Fe₃O₄。瓶底预先放水，是为了防止高温的熔化物炸裂瓶底。3Fe + 2O₂ = Fe₃O₄（点燃）。", "A black solid lies at the bottom: Fe₃O₄. The water is there so the hot melt does not crack the jar. 3Fe + 2O₂ = Fe₃O₄ (ignite)."),
                            listOf(
                                LabEffect.Liquid(v(0f, 0.012f), 0.118f, 0.03f, WATER),
                                LabEffect.Solid(v(0f, 0.48f), Vec3(0.008f, 0.18f, 0.008f), c(0.3f, 0.3f, 0.32f), metal = true),
                                LabEffect.Solid(v(0.02f, 0.03f, 0.02f), Vec3(0.05f, 0.03f, 0.04f), BLACK, round = true),
                            ),
                        ),
                    ),
                reactionId = "fe_1",
                source = J2,
            ),
            Experiment(
                id = "na_water",
                name = L10n("钠和水反应", "Sodium and water"),
                setup = L10n("烧杯里是水。钠保存在煤油里，用镊子取出，切下绿豆大的一小块。", "Water in a beaker. Sodium is kept under kerosene; a piece the size of a small pea is cut off."),
                props = listOf(beaker()),
                start = listOf(liquid(WATER)),
                steps =
                    listOf(
                        LabStep(
                            L10n("滴入几滴酚酞", "Add a few drops of phenolphthalein"),
                            L10n("溶液还是无色。酚酞遇到碱才变红。", "Still colourless. Phenolphthalein only turns red with a base."),
                            listOf(liquid(WATER)),
                        ),
                        LabStep(
                            L10n("放入一小块钠", "Drop in a small piece of sodium"),
                            L10n("钠浮在水面上，熔成闪亮的小球，四处游动，发出嘶嘶的响声；溶液变红。", "The sodium floats, melts into a shiny ball, darts about and hisses; the solution turns red."),
                            listOf(
                                liquid(c(1f, 0.28f, 0.55f, 0.5f), seconds = 7f),
                                LabEffect.Skater(v(0f, LEVEL + 0.02f), 0.11f, 0.03f, SILVER),
                                LabEffect.Smoke(v(0f, LEVEL + 0.04f), c(1f, 1f, 1f, 0.35f), 5f),
                                LabEffect.Bubbles(v(0f, LEVEL - 0.03f), LEVEL + 0.01f, 14f, 0.12f),
                            ),
                        ),
                        LabStep(
                            L10n("等反应结束", "Wait for it to finish"),
                            L10n("钠消失了，溶液是红色的：生成了氢氧化钠（碱）和氢气。2Na + 2H₂O = 2NaOH + H₂↑。浮：钠比水轻；熔：反应放热、钠的熔点低；游、响：生成了气体。", "The sodium is gone and the solution is red: sodium hydroxide (a base) and hydrogen formed. 2Na + 2H₂O = 2NaOH + H₂↑. It floats (lighter than water), melts (heat, low melting point), moves and hisses (gas)."),
                            listOf(liquid(c(1f, 0.28f, 0.55f, 0.5f))),
                        ),
                    ),
                reactionId = "na_3",
                source = S1_21,
            ),
            Experiment(
                id = "cu_agno3",
                name = L10n("铜丝和硝酸银：银树", "Copper wire in silver nitrate: a silver tree"),
                setup = L10n("烧杯里是无色的硝酸银溶液。", "A beaker of colourless silver nitrate solution."),
                props = listOf(beaker()),
                start = listOf(liquid(WATER)),
                steps =
                    listOf(
                        LabStep(
                            L10n("放入铜丝", "Put in the copper wire"),
                            L10n("铜丝表面慢慢长出银白色的固体，溶液由无色逐渐变成蓝色。", "A silvery solid slowly grows on the copper, and the colourless solution gradually turns blue."),
                            listOf(
                                liquid(c(0.22f, 0.52f, 1f, 0.5f), seconds = 14f),
                                LabEffect.Solid(v(0f, 0.2f), Vec3(0.008f, 0.38f, 0.008f), COPPER, metal = true, drops = true),
                                LabEffect.Crystals(v(0f, 0.03f), 0.19f, SILVER, 14f),
                            ),
                        ),
                        LabStep(
                            L10n("为什么会这样", "Why this happens"),
                            L10n("铜比银活泼，把银从它的盐溶液里置换出来；铜变成铜离子进入溶液，所以溶液变蓝。Cu + 2AgNO₃ = Cu(NO₃)₂ + 2Ag。", "Copper is more reactive than silver and displaces it from its salt; the copper goes into solution as ions, which is why it turns blue. Cu + 2AgNO₃ = Cu(NO₃)₂ + 2Ag."),
                            listOf(
                                liquid(c(0.22f, 0.52f, 1f, 0.5f)),
                                LabEffect.Solid(v(0f, 0.2f), Vec3(0.008f, 0.38f, 0.008f), COPPER, metal = true),
                                LabEffect.Crystals(v(0f, 0.03f), 0.19f, SILVER, 0f),
                            ),
                        ),
                    ),
                reactionId = "cu_2",
                source = J8,
            ),
            Experiment(
                id = "cuso4_naoh",
                name = L10n("硫酸铜和氢氧化钠：蓝色沉淀", "Copper sulfate and sodium hydroxide: a blue precipitate"),
                setup = L10n("烧杯里是蓝色的硫酸铜溶液。", "A beaker of blue copper sulfate solution."),
                props = listOf(beaker()),
                start = listOf(liquid(c(0.16f, 0.5f, 1f, 0.5f))),
                steps =
                    listOf(
                        LabStep(
                            L10n("滴加氢氧化钠溶液", "Add sodium hydroxide solution"),
                            L10n("生成蓝色絮状沉淀。", "A blue, fluffy precipitate forms."),
                            listOf(
                                liquid(c(0.45f, 0.68f, 1f, 0.42f), seconds = 10f),
                                LabEffect.Flakes(v(0f, LEVEL - 0.02f), 0.03f, c(0.16f, 0.42f, 1f, 0.9f), 22f, 0.13f),
                            ),
                        ),
                        LabStep(
                            L10n("静置一会儿", "Let it stand"),
                            L10n("沉淀沉到杯底，是氢氧化铜 Cu(OH)₂；上层溶液颜色变浅。CuSO₄ + 2NaOH = Cu(OH)₂↓ + Na₂SO₄。", "The precipitate, copper hydroxide Cu(OH)₂, settles; the liquid above is paler. CuSO₄ + 2NaOH = Cu(OH)₂↓ + Na₂SO₄."),
                            listOf(
                                liquid(c(0.7f, 0.85f, 1f, 0.34f), seconds = 4f),
                                // A low heap of grains across the bottom, not one smooth lump: the precipitate is fluffy.
                                LabEffect.Solid(v(0f, 0.022f), Vec3(0.3f, 0.034f, 0.3f), c(0.16f, 0.42f, 1f), round = true),
                            ),
                        ),
                    ),
                reactionId = "cu_3",
                source = J10,
            ),
            Experiment(
                id = "h2o2",
                name = L10n("过氧化氢分解", "Decomposing hydrogen peroxide"),
                setup = L10n("烧杯里是过氧化氢溶液（双氧水），几乎看不到气泡。", "A beaker of hydrogen peroxide solution; hardly a bubble to be seen."),
                props = listOf(beaker(), LabProp("tuberack", -0.45f, -0.05f, 0.36f)),
                start = listOf(liquid(WATER), LabEffect.Bubbles(v(0f, 0.03f), LEVEL, 0.6f, 0.12f)),
                steps =
                    listOf(
                        LabStep(
                            L10n("加入少量二氧化锰", "Add a little manganese dioxide"),
                            L10n("迅速产生大量气泡。二氧化锰是催化剂：加快了反应，自己的质量和化学性质不变。", "Bubbles pour out at once. Manganese dioxide is a catalyst: it speeds the reaction while its own mass and chemistry stay the same."),
                            listOf(
                                liquid(WATER),
                                LabEffect.Solid(v(0f, 0.022f), Vec3(0.24f, 0.018f, 0.24f), BLACK, round = true),
                                LabEffect.Bubbles(v(0f, 0.03f), LEVEL, 60f, 0.14f),
                            ),
                        ),
                        LabStep(
                            L10n("伸入带火星的木条", "Hold in a glowing splint"),
                            L10n("带火星的木条复燃：放出的气体是氧气。2H₂O₂ = 2H₂O + O₂↑（MnO₂ 催化）。", "The glowing splint relights: the gas is oxygen. 2H₂O₂ = 2H₂O + O₂↑ (MnO₂ catalyst)."),
                            listOf(
                                liquid(WATER),
                                LabEffect.Solid(v(0f, 0.022f), Vec3(0.24f, 0.018f, 0.24f), BLACK, round = true),
                                LabEffect.Bubbles(v(0f, 0.03f), LEVEL, 60f, 0.14f),
                                LabEffect.Solid(v(0.04f, 0.52f), Vec3(0.012f, 0.3f, 0.012f), c(0.62f, 0.42f, 0.24f)),
                                LabEffect.Flame(v(0.04f, 0.36f), c(1f, 0.7f, 0.25f), 0.55f, 0.6f),
                            ),
                        ),
                    ),
                reactionId = "o_1",
                source = J2,
            ),
            Experiment(
                id = "thermite",
                name = L10n("铝热反应", "Thermite reaction"),
                setup = L10n("坩埚里是铝粉和氧化铁粉末的混合物，上面插着一段镁条作引燃剂。", "The crucible holds a mixture of aluminium powder and iron(III) oxide, with a magnesium strip stuck in as the fuse."),
                props = listOf(LabProp("crucible", 0f, 0f, 0.6f)),
                start = listOf(LabEffect.Solid(v(0f, 0.66f), Vec3(0.008f, 0.1f, 0.02f), SILVER, metal = true)),
                steps =
                    listOf(
                        LabStep(
                            L10n("点燃镁条", "Light the magnesium fuse"),
                            L10n("镁条燃烧，放出的热引发了反应。", "The magnesium burns, and its heat sets the reaction off."),
                            listOf(
                                LabEffect.Solid(v(0f, 0.66f), Vec3(0.008f, 0.1f, 0.02f), WHITE, glowing = true),
                                LabEffect.Glow(v(0f, 0.72f), c(1f, 1f, 0.95f), 0.22f, 1.2f),
                                LabEffect.Sparks(v(0f, 0.72f), c(1f, 1f, 0.9f), 8f, 0.3f),
                            ),
                        ),
                        LabStep(
                            L10n("反应开始", "The reaction takes off"),
                            L10n("反应非常剧烈，放出大量的热，发出耀眼的光，火星四射；有熔融的铁落下来。", "The reaction is violent: great heat, dazzling light, flying sparks, and molten iron running out."),
                            listOf(
                                LabEffect.Glow(v(0f, 0.62f), c(1f, 0.85f, 0.55f), 0.7f, 4f),
                                LabEffect.Flame(v(0f, 0.6f), c(1f, 0.7f, 0.3f), 2.2f, 0f),
                                LabEffect.Sparks(v(0f, 0.62f), c(1f, 0.78f, 0.35f), 80f, 0.85f),
                                LabEffect.Smoke(v(0f, 0.75f), c(0.9f, 0.9f, 0.9f, 0.5f), 9f),
                                LabEffect.Solid(v(0f, 0.035f, 0.02f), Vec3(0.07f, 0.045f, 0.06f), c(1f, 0.55f, 0.15f), round = true, glowing = true),
                            ),
                        ),
                        LabStep(
                            L10n("冷却以后", "After it cools"),
                            L10n("落下的是铁，冷却后变黑变硬，能被磁铁吸引。铝把铁从氧化铁里置换出来：2Al + Fe₂O₃ = Al₂O₃ + 2Fe（高温）。这个反应用来焊接钢轨。", "What fell is iron: black and hard when cool, and attracted by a magnet. Aluminium displaces iron from its oxide: 2Al + Fe₂O₃ = Al₂O₃ + 2Fe (high temperature). The reaction is used to weld rails."),
                            listOf(LabEffect.Solid(v(0f, 0.035f, 0.02f), Vec3(0.07f, 0.045f, 0.06f), c(0.16f, 0.16f, 0.18f), round = true, metal = true)),
                        ),
                    ),
                reactionId = "al_4",
                source = S2_81,
            ),
            Experiment(
                id = "fe_cuso4",
                name = L10n("铁钉和硫酸铜：湿法炼铜", "Iron nail in copper sulfate"),
                setup = L10n("烧杯里是蓝色的硫酸铜溶液，旁边有一根打磨光亮的铁钉。", "A beaker of blue copper sulfate solution, and a polished iron nail."),
                props = listOf(beaker()),
                start = listOf(liquid(c(0.16f, 0.5f, 1f, 0.5f))),
                steps =
                    listOf(
                        LabStep(
                            L10n("放入铁钉", "Put in the iron nail"),
                            L10n("铁钉表面覆盖一层红色的物质，溶液由蓝色逐渐变成浅绿色。", "A red coating covers the nail, and the blue solution gradually turns pale green."),
                            listOf(
                                liquid(c(0.62f, 0.9f, 0.68f, 0.42f), seconds = 14f),
                                LabEffect.Solid(v(0.02f, 0.2f), Vec3(0.014f, 0.36f, 0.014f), c(0.45f, 0.46f, 0.5f), metal = true, drops = true),
                                LabEffect.Crystals(v(0.02f, 0.03f), 0.19f, COPPER, 14f),
                            ),
                        ),
                        LabStep(
                            L10n("为什么会这样", "Why this happens"),
                            L10n("铁比铜活泼，把铜从硫酸铜溶液里置换出来；红色的是铜，浅绿色是硫酸亚铁溶液。Fe + CuSO₄ = FeSO₄ + Cu。我国古代就用这个办法炼铜。", "Iron is more reactive than copper and displaces it: the red coating is copper, the pale green is iron(II) sulfate. Fe + CuSO₄ = FeSO₄ + Cu. Ancient China smelted copper this way."),
                            listOf(
                                liquid(c(0.62f, 0.9f, 0.68f, 0.42f)),
                                LabEffect.Solid(v(0.02f, 0.2f), Vec3(0.014f, 0.36f, 0.014f), c(0.45f, 0.46f, 0.5f), metal = true),
                                LabEffect.Crystals(v(0.02f, 0.03f), 0.19f, COPPER, 0f),
                            ),
                        ),
                    ),
                reactionId = "fe_cuso4",
                source = J8,
            ),
            Experiment(
                id = "zn_h2so4",
                name = L10n("锌和稀硫酸：制氢气", "Zinc and dilute sulfuric acid: making hydrogen"),
                setup = L10n("烧杯里是稀硫酸，旁边有几颗锌粒。", "A beaker of dilute sulfuric acid, and a few zinc granules."),
                props = listOf(beaker()),
                start = listOf(liquid(WATER)),
                steps =
                    listOf(
                        LabStep(
                            L10n("放入锌粒", "Drop in the zinc"),
                            L10n("锌粒表面产生大量气泡，锌粒逐渐变小。", "Bubbles stream off the zinc, and the granules slowly shrink."),
                            listOf(
                                liquid(WATER),
                                LabEffect.Solid(v(-0.05f, 0.035f, 0.02f), Vec3(0.05f, 0.04f, 0.05f), c(0.6f, 0.62f, 0.66f), round = true, metal = true, drops = true),
                                LabEffect.Solid(v(0.06f, 0.035f, -0.03f), Vec3(0.045f, 0.035f, 0.045f), c(0.6f, 0.62f, 0.66f), round = true, metal = true, drops = true),
                                LabEffect.Solid(v(0.01f, 0.035f, 0.07f), Vec3(0.04f, 0.035f, 0.04f), c(0.6f, 0.62f, 0.66f), round = true, metal = true, drops = true),
                                LabEffect.Bubbles(v(0f, 0.06f), LEVEL, 45f, 0.09f),
                            ),
                        ),
                        LabStep(
                            L10n("放出的是什么气体", "What gas is it"),
                            L10n("是氢气：锌把酸里的氢置换了出来。Zn + H₂SO₄ = ZnSO₄ + H₂↑。实验室常用这个反应制氢气。", "Hydrogen: zinc displaces it from the acid. Zn + H₂SO₄ = ZnSO₄ + H₂↑. This is the usual laboratory way to make hydrogen."),
                            listOf(
                                liquid(WATER),
                                LabEffect.Solid(v(-0.05f, 0.03f, 0.02f), Vec3(0.03f, 0.025f, 0.03f), c(0.6f, 0.62f, 0.66f), round = true, metal = true),
                                LabEffect.Solid(v(0.06f, 0.03f, -0.03f), Vec3(0.028f, 0.022f, 0.028f), c(0.6f, 0.62f, 0.66f), round = true, metal = true),
                                LabEffect.Bubbles(v(0f, 0.05f), LEVEL, 22f, 0.09f),
                            ),
                        ),
                    ),
                reactionId = "zn_1",
                source = J8,
            ),
            Experiment(
                id = "caco3_hcl",
                name = L10n("大理石和稀盐酸：制二氧化碳", "Marble and dilute hydrochloric acid: making carbon dioxide"),
                setup = L10n("烧杯里是稀盐酸，旁边有几块大理石（主要成分是碳酸钙）。", "A beaker of dilute hydrochloric acid, and a few lumps of marble (mostly calcium carbonate)."),
                props = listOf(beaker()),
                start = listOf(liquid(WATER)),
                steps =
                    listOf(
                        LabStep(
                            L10n("放入大理石", "Drop in the marble"),
                            L10n("大理石表面产生大量气泡，固体逐渐减少。", "The marble fizzes with bubbles and slowly dissolves away."),
                            listOf(
                                liquid(WATER),
                                LabEffect.Solid(v(-0.04f, 0.045f, 0.03f), Vec3(0.08f, 0.06f, 0.07f), c(0.93f, 0.93f, 0.9f), round = true, drops = true),
                                LabEffect.Solid(v(0.06f, 0.04f, -0.03f), Vec3(0.06f, 0.05f, 0.06f), c(0.93f, 0.93f, 0.9f), round = true, drops = true),
                                LabEffect.Bubbles(v(0f, 0.07f), LEVEL, 50f, 0.1f),
                            ),
                        ),
                        LabStep(
                            L10n("放出的是什么气体", "What gas is it"),
                            L10n("是二氧化碳。CaCO₃ + 2HCl = CaCl₂ + H₂O + CO₂↑。实验室用这个反应制二氧化碳；鸡蛋壳、水垢遇到酸冒泡也是这个道理。", "Carbon dioxide. CaCO₃ + 2HCl = CaCl₂ + H₂O + CO₂↑. This is how the gas is made in the lab; eggshell and limescale fizz in acid for the same reason."),
                            listOf(
                                liquid(WATER),
                                LabEffect.Solid(v(-0.04f, 0.035f, 0.03f), Vec3(0.05f, 0.04f, 0.045f), c(0.93f, 0.93f, 0.9f), round = true),
                                LabEffect.Bubbles(v(0f, 0.06f), LEVEL, 24f, 0.1f),
                            ),
                        ),
                    ),
                reactionId = "ca_1",
                source = J6,
            ),
            Experiment(
                id = "limewater_co2",
                name = L10n("二氧化碳通入澄清石灰水", "Carbon dioxide into limewater"),
                setup = L10n("烧杯里是澄清的石灰水（氢氧化钙溶液），一根玻璃导管伸到液面下。", "A beaker of clear limewater (calcium hydroxide solution), with a glass tube dipping below the surface."),
                props = listOf(beaker()),
                start = listOf(liquid(WATER), LabEffect.Solid(v(0.05f, 0.32f), Vec3(0.016f, 0.5f, 0.016f), GLASS, glass = true)),
                steps =
                    listOf(
                        LabStep(
                            L10n("通入二氧化碳", "Bubble in carbon dioxide"),
                            L10n("澄清的石灰水变浑浊。", "The clear limewater turns cloudy."),
                            listOf(
                                liquid(c(0.96f, 0.96f, 0.93f, 0.8f), seconds = 9f),
                                LabEffect.Solid(v(0.05f, 0.32f), Vec3(0.016f, 0.5f, 0.016f), GLASS, glass = true),
                                LabEffect.Bubbles(v(0.05f, 0.08f), LEVEL, 26f, 0.03f),
                            ),
                        ),
                        LabStep(
                            L10n("为什么变浑浊", "Why it turns cloudy"),
                            L10n("生成了不溶于水的碳酸钙小颗粒。Ca(OH)₂ + CO₂ = CaCO₃↓ + H₂O。这个现象常用来检验二氧化碳。", "Tiny particles of insoluble calcium carbonate form. Ca(OH)₂ + CO₂ = CaCO₃↓ + H₂O. This is the usual test for carbon dioxide."),
                            listOf(
                                liquid(c(0.96f, 0.96f, 0.93f, 0.8f)),
                                LabEffect.Solid(v(0.05f, 0.32f), Vec3(0.016f, 0.5f, 0.016f), GLASS, glass = true),
                            ),
                        ),
                    ),
                reactionId = "ca_4",
                source = J6,
            ),
            // v1.11.0
            Experiment(
                id = "s_burn",
                name = L10n("硫在氧气中燃烧", "Sulfur burning in oxygen"),
                setup = L10n("集气瓶里装满氧气，瓶底留了少量水。燃烧匙里放着淡黄色的硫粉。", "A gas jar full of oxygen with a little water at the bottom. A deflagrating spoon holds pale-yellow sulfur powder."),
                props = listOf(LabProp("gasjar", 0f, 0f, 0.5f, glass = true)),
                start =
                    listOf(
                        LabEffect.Liquid(v(0f, 0.012f), 0.118f, 0.03f, WATER),
                        LabEffect.Solid(v(0f, 0.7f), Vec3(0.008f, 0.2f, 0.008f), c(0.3f, 0.3f, 0.32f), metal = true),
                        spoonCup(0f, 0.582f),
                        LabEffect.Solid(v(0f, 0.594f), Vec3(0.04f, 0.02f, 0.04f), c(0.95f, 0.88f, 0.3f), round = true),
                    ),
                steps =
                    listOf(
                        LabStep(
                            L10n("点燃硫，伸进瓶里", "Light the sulfur and lower it in"),
                            L10n("硫在氧气里燃烧得更旺，发出明亮的蓝紫色火焰，放出热量，生成有刺激性气味的气体。", "In oxygen the sulfur burns more strongly, with a bright blue-violet flame, giving out heat and a gas with a pungent smell."),
                            listOf(
                                LabEffect.Liquid(v(0f, 0.012f), 0.118f, 0.03f, WATER),
                                LabEffect.Solid(v(0f, 0.42f), Vec3(0.008f, 0.3f, 0.008f), c(0.3f, 0.3f, 0.32f), metal = true),
                                spoonCup(0f, 0.252f),
                                LabEffect.Solid(v(0f, 0.264f), Vec3(0.04f, 0.02f, 0.04f), c(0.95f, 0.88f, 0.3f), round = true),
                                LabEffect.Flame(v(0f, 0.27f), c(0.5f, 0.42f, 1f), 0.75f, 1.2f),
                            ),
                        ),
                        LabStep(
                            L10n("生成了什么", "What formed"),
                            L10n("生成的气体是二氧化硫 SO₂，有毒，会污染空气。瓶底的水用来吸收它。在空气里硫的火焰只是微弱的淡蓝色。S + O₂ = SO₂（点燃）。", "The gas is sulfur dioxide, SO₂: toxic and an air pollutant. The water at the bottom absorbs it. In air, sulfur burns with only a faint pale-blue flame. S + O₂ = SO₂ (ignite)."),
                            listOf(
                                LabEffect.Liquid(v(0f, 0.012f), 0.118f, 0.03f, WATER),
                                LabEffect.Solid(v(0f, 0.42f), Vec3(0.008f, 0.3f, 0.008f), c(0.3f, 0.3f, 0.32f), metal = true),
                                spoonCup(0f, 0.252f),
                                LabEffect.Flame(v(0f, 0.27f), c(0.5f, 0.42f, 1f), 0.35f, 0.5f),
                            ),
                        ),
                    ),
                reactionId = "s_1",
                source = J2,
            ),
            Experiment(
                id = "o2_splint",
                name = L10n("带火星的木条复燃：检验氧气", "A glowing splint relights: the test for oxygen"),
                setup = L10n("集气瓶里收集了一瓶无色的气体。手里是一根吹灭后还带着火星的木条。", "A gas jar holds a colourless gas. In hand is a wooden splint, blown out but still glowing at the tip."),
                props = listOf(LabProp("gasjar", 0f, 0f, 0.5f, glass = true)),
                start =
                    listOf(
                        LabEffect.Solid(v(0f, 0.7f), Vec3(0.012f, 0.2f, 0.012f), c(0.78f, 0.62f, 0.4f)),
                        LabEffect.Solid(v(0f, 0.595f), Vec3(0.014f, 0.014f, 0.014f), c(1f, 0.35f, 0.1f), round = true, glowing = true),
                    ),
                steps =
                    listOf(
                        LabStep(
                            L10n("把木条伸进瓶里", "Lower the splint into the jar"),
                            L10n("带火星的木条复燃了，烧得很旺。", "The glowing splint bursts back into flame and burns brightly."),
                            listOf(
                                LabEffect.Solid(v(0f, 0.45f), Vec3(0.012f, 0.24f, 0.012f), c(0.78f, 0.62f, 0.4f)),
                                LabEffect.Flame(v(0f, 0.33f), LAMP_FLAME, 0.7f, 1.2f),
                            ),
                        ),
                        LabStep(
                            L10n("这说明什么", "What this shows"),
                            L10n("瓶里的气体是氧气。氧气能支持燃烧，所以带火星的木条在氧气里会复燃。这就是检验氧气的方法。", "The gas is oxygen. Oxygen supports burning, so a glowing splint relights in it. This is the test for oxygen."),
                            listOf(
                                LabEffect.Solid(v(0f, 0.47f), Vec3(0.012f, 0.2f, 0.012f), c(0.78f, 0.62f, 0.4f)),
                                LabEffect.Flame(v(0f, 0.37f), LAMP_FLAME, 0.5f, 0.8f),
                            ),
                        ),
                    ),
                source = J2,
            ),
            Experiment(
                id = "candle_co2",
                name = L10n("二氧化碳熄灭阶梯蜡烛", "Carbon dioxide puts out stepped candles"),
                setup = L10n("烧杯里有一高一矮两支点燃的蜡烛。旁边有一瓶收集好的二氧化碳。", "Two lit candles, one short and one tall, stand in a beaker. Beside it is a jar of collected carbon dioxide."),
                props = listOf(beaker()),
                start =
                    listOf(
                        *candles().toTypedArray(),
                        LabEffect.Flame(v(-0.06f, 0.095f), LAMP_FLAME, 0.3f, 0.5f),
                        LabEffect.Flame(v(0.06f, 0.195f), LAMP_FLAME, 0.3f, 0.5f),
                    ),
                steps =
                    listOf(
                        LabStep(
                            L10n("沿杯壁慢慢倒入二氧化碳", "Slowly pour carbon dioxide down the side"),
                            L10n("矮的蜡烛先熄灭了。", "The short candle goes out first."),
                            listOf(
                                *candles().toTypedArray(),
                                LabEffect.Smoke(v(-0.06f, 0.1f), c(0.9f, 0.9f, 0.9f, 0.4f), 3f),
                                LabEffect.Flame(v(0.06f, 0.195f), LAMP_FLAME, 0.3f, 0.5f),
                            ),
                        ),
                        LabStep(
                            L10n("继续倒", "Keep pouring"),
                            L10n("高的蜡烛随后也熄灭了。", "Then the tall candle goes out too."),
                            listOf(
                                *candles().toTypedArray(),
                                LabEffect.Smoke(v(0.06f, 0.2f), c(0.9f, 0.9f, 0.9f, 0.4f), 3f),
                            ),
                        ),
                        LabStep(
                            L10n("为什么矮的先灭", "Why the short one first"),
                            L10n("二氧化碳的密度比空气大，倒进去先沉在杯底，再慢慢升高；它不能燃烧，也不支持燃烧。所以二氧化碳可以用来灭火。", "Carbon dioxide is denser than air: it settles at the bottom and rises slowly. It neither burns nor supports burning, which is why it is used to put out fires."),
                            listOf(
                                *candles().toTypedArray(),
                            ),
                        ),
                    ),
                source = J6,
            ),
            Experiment(
                id = "neutral",
                name = L10n("酸碱中和", "Neutralising an alkali with an acid"),
                setup = L10n("烧杯里是无色的氢氧化钠溶液。旁边有酚酞溶液和稀盐酸。", "A beaker of colourless sodium hydroxide solution. Phenolphthalein and dilute hydrochloric acid stand ready."),
                props = listOf(beaker()),
                start = listOf(liquid(WATER)),
                steps =
                    listOf(
                        LabStep(
                            L10n("滴入几滴酚酞溶液", "Add a few drops of phenolphthalein"),
                            L10n("溶液变成红色：酚酞遇到碱性溶液变红。", "The solution turns red: phenolphthalein is red in an alkaline solution."),
                            listOf(liquid(c(0.93f, 0.22f, 0.5f, 0.55f), seconds = 2.5f)),
                        ),
                        LabStep(
                            L10n("慢慢滴入稀盐酸，边滴边搅", "Add dilute hydrochloric acid slowly, stirring"),
                            L10n("红色逐渐变浅，最后恰好变成无色。", "The red fades and, at the end point, just disappears."),
                            listOf(liquid(WATER, seconds = 7f), LabEffect.Solid(v(0.07f, 0.3f), Vec3(0.012f, 0.46f, 0.012f), GLASS, glass = true, tilt = -8f)),
                        ),
                        LabStep(
                            L10n("为什么颜色没了", "Why the colour went"),
                            L10n("盐酸和氢氧化钠反应，生成了氯化钠和水，溶液不再显碱性。NaOH + HCl = NaCl + H₂O。酸和碱作用生成盐和水的反应，叫做中和反应。", "The acid reacted with the sodium hydroxide to give sodium chloride and water, so the solution is no longer alkaline. NaOH + HCl = NaCl + H₂O. An acid and an alkali giving a salt and water is called neutralisation."),
                            listOf(liquid(WATER)),
                        ),
                    ),
                source = J10,
            ),
            Experiment(
                id = "cu_hno3",
                name = L10n("铜和浓硝酸", "Copper and concentrated nitric acid"),
                setup = L10n("烧杯里是浓硝酸，旁边有一小片铜。这个实验要在通风橱里做。", "A beaker of concentrated nitric acid, and a small piece of copper. This is done in a fume cupboard."),
                props = listOf(beaker()),
                start = listOf(liquid(c(0.98f, 0.95f, 0.72f, 0.3f))),
                steps =
                    listOf(
                        LabStep(
                            L10n("放入铜片", "Drop in the copper"),
                            L10n("反应剧烈，铜片逐渐溶解，产生红棕色气体，溶液变成绿色。", "The reaction is vigorous: the copper dissolves, a red-brown gas comes off, and the solution turns green."),
                            listOf(
                                liquid(c(0.25f, 0.68f, 0.42f, 0.55f), seconds = 7f),
                                LabEffect.Solid(v(0f, 0.03f), Vec3(0.09f, 0.008f, 0.06f), COPPER, metal = true, drops = true),
                                LabEffect.Bubbles(v(0f, 0.04f), LEVEL, 45f, 0.06f),
                                brownGas(seconds = 6f),
                                LabEffect.Smoke(v(0f, BEAKER + 0.01f), c(0.72f, 0.36f, 0.14f, 0.5f), 4f),
                            ),
                        ),
                        LabStep(
                            L10n("红棕色的气体是什么", "What the red-brown gas is"),
                            L10n("是二氧化氮 NO₂，有毒。Cu + 4HNO₃（浓）= Cu(NO₃)₂ + 2NO₂↑ + 2H₂O。铜排在氢后面，不和稀盐酸反应，却能被硝酸氧化：硝酸有很强的氧化性。", "Nitrogen dioxide, NO₂, which is toxic. Cu + 4HNO₃ (conc.) = Cu(NO₃)₂ + 2NO₂↑ + 2H₂O. Copper sits below hydrogen and ignores dilute hydrochloric acid, yet nitric acid oxidises it: nitric acid is a strong oxidising agent."),
                            listOf(liquid(c(0.25f, 0.68f, 0.42f, 0.55f)), brownGas(), LabEffect.Smoke(v(0f, BEAKER + 0.01f), c(0.72f, 0.36f, 0.14f, 0.45f), 2f)),
                        ),
                    ),
                reactionId = "n_5",
                source = S2_52,
            ),
            // v1.15.0: experiments where you pick what goes in and compare.
            Experiment(
                id = "metal_acid",
                name = L10n("四种金属和稀盐酸", "Four metals in dilute hydrochloric acid"),
                setup = L10n("烧杯里是稀盐酸。旁边有镁条、锌粒、铁钉和铜片。", "A beaker of dilute hydrochloric acid. Beside it: magnesium ribbon, zinc, an iron nail and a piece of copper."),
                props = listOf(beaker()),
                start = listOf(liquid(WATER)),
                steps =
                    listOf(
                        LabStep(
                            L10n("开始：选一种金属", "Start: pick a metal"),
                            L10n("选一种金属放进稀盐酸，看气泡冒得快不快。再换一种比一比。", "Pick a metal and drop it into the acid; see how fast the bubbles come. Then try another and compare."),
                            listOf(liquid(WATER)),
                        ),
                        LabStep(
                            L10n("比出了什么", "What the comparison shows"),
                            L10n("气泡越快，金属越活泼：镁 > 锌 > 铁 >（氢）> 铜。排在氢前面的金属能把酸里的氢置换出来，铜排在氢后面，所以不反应。", "The faster the bubbles, the more reactive the metal: magnesium > zinc > iron > (hydrogen) > copper. Metals ahead of hydrogen displace it from the acid; copper comes after hydrogen, so it does not react."),
                            listOf(liquid(WATER)),
                        ),
                    ),
                choices =
                    listOf(
                        LabChoice(
                            L10n("镁 Mg", "Magnesium Mg"),
                            L10n("镁：反应剧烈，产生大量气泡，镁条很快变小，烧杯发热。Mg + 2HCl = MgCl₂ + H₂↑", "Magnesium: a vigorous reaction with masses of bubbles; the ribbon quickly shrinks and the beaker warms. Mg + 2HCl = MgCl₂ + H₂↑"),
                            effects = listOf(liquid(WATER), LabEffect.Solid(v(0f, 0.03f), Vec3(0.12f, 0.008f, 0.03f), SILVER, metal = true, drops = true), LabEffect.Bubbles(v(0f, 0.04f), LEVEL, 75f, 0.1f)),
                        ),
                        LabChoice(
                            L10n("锌 Zn", "Zinc Zn"),
                            L10n("锌：反应比较剧烈，产生较多气泡。Zn + 2HCl = ZnCl₂ + H₂↑", "Zinc: a fairly vigorous reaction with plenty of bubbles. Zn + 2HCl = ZnCl₂ + H₂↑"),
                            effects = listOf(liquid(WATER), LabEffect.Solid(v(0f, 0.035f), Vec3(0.055f, 0.045f, 0.055f), c(0.6f, 0.62f, 0.66f), round = true, metal = true, drops = true), LabEffect.Bubbles(v(0f, 0.06f), LEVEL, 38f, 0.06f)),
                        ),
                        LabChoice(
                            L10n("铁 Fe", "Iron Fe"),
                            L10n("铁：反应缓慢，只有少量气泡，溶液慢慢变成浅绿色。Fe + 2HCl = FeCl₂ + H₂↑", "Iron: a slow reaction with only a few bubbles; the solution slowly turns pale green. Fe + 2HCl = FeCl₂ + H₂↑"),
                            effects = listOf(liquid(c(0.66f, 0.9f, 0.7f, 0.42f), seconds = 9f), LabEffect.Solid(v(0f, 0.03f), Vec3(0.14f, 0.014f, 0.014f), c(0.45f, 0.46f, 0.5f), metal = true, drops = true), LabEffect.Solid(v(-0.07f, 0.03f), Vec3(0.006f, 0.032f, 0.032f), c(0.45f, 0.46f, 0.5f), round = true, metal = true, drops = true), LabEffect.Bubbles(v(0f, 0.04f), LEVEL, 9f, 0.07f)),
                        ),
                        LabChoice(
                            L10n("铜 Cu", "Copper Cu"),
                            L10n("铜：没有明显现象。铜排在氢的后面，不和稀盐酸反应。", "Copper: nothing visible happens. Copper comes after hydrogen and does not react with dilute hydrochloric acid."),
                            effects = listOf(liquid(WATER), LabEffect.Solid(v(0f, 0.03f), Vec3(0.09f, 0.008f, 0.06f), COPPER, metal = true, drops = true)),
                        ),
                    ),
                choiceTitle = L10n("放哪种金属", "Which metal"),
                source = J8,
            ),
            Experiment(
                id = "indicator",
                name = L10n("石蕊遇到酸和碱", "Litmus with acids and alkalis"),
                setup = L10n("烧杯里是紫色的石蕊溶液。旁边有稀盐酸、白醋、食盐水、氢氧化钠溶液和石灰水。", "A beaker of purple litmus solution. Beside it: dilute hydrochloric acid, white vinegar, salt water, sodium hydroxide solution and limewater."),
                props = listOf(beaker()),
                start = listOf(liquid(c(0.52f, 0.3f, 0.78f, 0.5f))),
                steps =
                    listOf(
                        LabStep(
                            L10n("开始：选一种溶液", "Start: pick a solution"),
                            L10n("选一种溶液滴进石蕊里，看它变成什么颜色。再换一种。", "Pick a solution, add it to the litmus and see what colour it turns. Then try another."),
                            listOf(liquid(c(0.52f, 0.3f, 0.78f, 0.5f))),
                        ),
                        LabStep(
                            L10n("规律是什么", "What the pattern is"),
                            L10n("紫色石蕊溶液遇到酸性溶液变红，遇到碱性溶液变蓝，遇到中性溶液不变色。用它可以分辨溶液是酸性还是碱性。另一种指示剂酚酞：遇酸不变色，遇碱变红。", "Purple litmus turns red in an acidic solution, blue in an alkaline one, and stays purple in a neutral one, so it tells acids from alkalis. Another indicator, phenolphthalein, stays colourless in acid and turns red in alkali."),
                            listOf(liquid(c(0.52f, 0.3f, 0.78f, 0.5f))),
                        ),
                    ),
                choices =
                    listOf(
                        LabChoice(L10n("稀盐酸", "Hydrochloric acid"), L10n("稀盐酸：石蕊变红。盐酸是酸性的。", "Dilute hydrochloric acid: the litmus turns red. It is acidic."), effects = listOf(liquid(c(0.92f, 0.2f, 0.24f, 0.52f), seconds = 2.5f))),
                        LabChoice(L10n("白醋", "Vinegar"), L10n("白醋：石蕊变红。醋里有醋酸，也是酸性的。", "White vinegar: the litmus turns red. Vinegar contains acetic acid, so it is acidic too."), effects = listOf(liquid(c(0.92f, 0.25f, 0.3f, 0.5f), seconds = 2.5f))),
                        LabChoice(L10n("食盐水", "Salt water"), L10n("食盐水：石蕊不变色，还是紫色。食盐水是中性的。", "Salt water: the litmus stays purple. Salt water is neutral."), effects = listOf(liquid(c(0.52f, 0.3f, 0.78f, 0.5f), seconds = 1.5f))),
                        LabChoice(L10n("氢氧化钠溶液", "Sodium hydroxide"), L10n("氢氧化钠溶液：石蕊变蓝。它是碱性的。", "Sodium hydroxide solution: the litmus turns blue. It is alkaline."), effects = listOf(liquid(c(0.18f, 0.34f, 0.92f, 0.52f), seconds = 2.5f))),
                        LabChoice(L10n("石灰水", "Limewater"), L10n("石灰水：石蕊变蓝。石灰水（氢氧化钙溶液）也是碱性的。", "Limewater: the litmus turns blue. Limewater (calcium hydroxide solution) is alkaline as well."), effects = listOf(liquid(c(0.22f, 0.4f, 0.9f, 0.5f), seconds = 2.5f))),
                    ),
                choiceTitle = L10n("滴哪种溶液", "Which solution"),
                source = J10,
            ),
            Experiment(
                id = "filter",
                name = L10n("过滤：除去粗盐里的泥沙", "Filtering: taking the grit out of crude salt"),
                setup = L10n("铁架台的铁圈上放着垫好滤纸的漏斗，下面接一个烧杯；左边烧杯里是粗盐溶成的浑浊盐水。", "A funnel lined with filter paper sits in the ring of an iron stand over a beaker; the beaker on the left holds cloudy water in which crude salt has been dissolved."),
                props = listOf(stand(), LabProp("funnel", RING_X, 0f, 0.3f, glass = true, y = 0.4f), cup(), cup(-0.46f)),
                start = listOf(inCup(0.16f, MUDDY, -0.46f)),
                steps =
                    listOf(
                        LabStep(
                            L10n("沿玻璃棒把盐水倒进漏斗", "Pour the salt water down a glass rod into the funnel"),
                            L10n("液体顺着漏斗下端流进烧杯，滤液是澄清的。倒的时候液面要低于滤纸边缘，漏斗下端紧靠烧杯内壁。", "Liquid runs from the stem of the funnel into the beaker, and this filtrate is clear. Keep the liquid below the edge of the filter paper and the stem against the wall of the beaker."),
                            listOf(
                                inCup(0.07f, MUDDY, -0.46f),
                                LabEffect.Liquid(v(RING_X, 0.6f), 0.07f, 0.06f, MUDDY),
                                glassRod(RING_X + 0.01f, 0.64f, 0.26f),
                                LabEffect.Flakes(v(RING_X, 0.4f), 0.06f, c(0.75f, 0.88f, 1f, 0.8f), 5f, 0.003f),
                                inCup(0.06f, WATER),
                            ),
                        ),
                        LabStep(
                            L10n("等液体滤完", "Wait until it has all run through"),
                            L10n("泥沙留在滤纸上，烧杯里是澄清的食盐水。把滤液蒸发，就得到比较纯的精盐。", "The grit stays on the filter paper and the beaker holds clear salt water. Evaporating this filtrate leaves purer salt."),
                            listOf(
                                LabEffect.Solid(v(RING_X, 0.6f), Vec3(0.09f, 0.014f, 0.09f), c(0.5f, 0.4f, 0.28f), round = true),
                                inCup(0.15f, WATER),
                            ),
                        ),
                    ),
                source = L10n("${J11.zh} 实验活动 8「粗盐中难溶性杂质的去除」（2012 年版）", "${J11.en}, Practical 8 (Removing insoluble impurities from crude salt), 2012 edition"),
            ),
            Experiment(
                id = "extract",
                name = L10n("萃取：把碘从水里「搬」到四氯化碳里", "Extraction: moving iodine from water into carbon tetrachloride"),
                setup = L10n("铁架台上架着分液漏斗，里面是棕黄色的碘水，下面接一个烧杯。", "A separating funnel on an iron stand holds brown-yellow iodine water, with a beaker underneath."),
                props = listOf(stand(), LabProp("sepfunnel", RING_X, 0f, 0.56f, glass = true, y = 0.24f), cup()),
                start = listOf(LabEffect.Liquid(v(RING_X, 0.52f), 0.055f, 0.14f, IODINE_WATER)),
                steps =
                    listOf(
                        LabStep(
                            L10n("加入四氯化碳", "Add carbon tetrachloride"),
                            L10n("四氯化碳不溶于水，密度比水大，沉在下层，是无色的。", "Carbon tetrachloride does not mix with water and is denser, so it sinks to the bottom as a colourless layer."),
                            listOf(LabEffect.Liquid(v(RING_X, 0.48f), 0.04f, 0.06f, CCL4), LabEffect.Liquid(v(RING_X, 0.54f), 0.06f, 0.14f, IODINE_WATER)),
                        ),
                        LabStep(
                            L10n("塞好塞子，振荡后静置", "Stopper, shake and let it settle"),
                            L10n("液体分成两层：上层是水，颜色变得很浅；下层是四氯化碳，变成紫红色。碘在四氯化碳里溶解得多，从水里转移过去了。", "The liquid settles into two layers: water on top, now very pale, and carbon tetrachloride below, now violet. Iodine dissolves far better in carbon tetrachloride and has moved across."),
                            listOf(LabEffect.Liquid(v(RING_X, 0.48f), 0.04f, 0.06f, IODINE_CCL4), LabEffect.Liquid(v(RING_X, 0.54f), 0.06f, 0.14f, PALE)),
                        ),
                        LabStep(
                            L10n("打开活塞，放出下层", "Open the tap and run off the lower layer"),
                            L10n("紫红色的下层液体从下口流进烧杯；上层的水要从上口倒出。这样就把碘从水里分离出来了。", "The violet lower layer runs out of the bottom into the beaker; the water on top is poured out of the top. The iodine has been separated from the water."),
                            listOf(LabEffect.Liquid(v(RING_X, 0.5f), 0.055f, 0.12f, PALE), inCup(0.05f, IODINE_CCL4)),
                        ),
                    ),
                source = S1_OLD,
            ),
            Experiment(
                id = "solution",
                name = L10n("配制 100 mL 1.00 mol/L 氯化钠溶液", "Making 100 mL of 1.00 mol/L sodium chloride solution"),
                setup = L10n("烧杯里是称好的 5.85 g 氯化钠（0.1 mol），旁边是 100 mL 容量瓶。", "The beaker holds 5.85 g of weighed sodium chloride (0.1 mol); beside it is a 100 mL volumetric flask."),
                props = listOf(cup(-0.24f), LabProp("volflask", 0.2f, 0f, 0.6f, glass = true)),
                start = listOf(LabEffect.Solid(v(-0.24f, 0.03f), Vec3(0.1f, 0.03f, 0.1f), WHITE, round = true)),
                steps =
                    listOf(
                        LabStep(
                            L10n("加水，用玻璃棒搅拌", "Add water and stir with a glass rod"),
                            L10n("氯化钠在烧杯里用适量蒸馏水溶解，得到无色溶液。不能直接在容量瓶里溶解。", "The salt dissolves in a little distilled water in the beaker, giving a colourless solution. It must not be dissolved in the volumetric flask itself."),
                            listOf(inCup(0.12f, WATER, -0.24f), glassRod(-0.24f, 0.03f)),
                        ),
                        LabStep(
                            L10n("沿玻璃棒转移到容量瓶", "Pour it down the rod into the flask"),
                            L10n("溶液沿玻璃棒注入容量瓶。烧杯和玻璃棒要用蒸馏水洗 2～3 次，洗涤液也倒进去，一点溶质都不能丢。", "The solution runs down the rod into the flask. The beaker and rod are rinsed two or three times and the rinsings go in too: no solute may be lost."),
                            listOf(LabEffect.Liquid(v(0.2f, 0.012f), 0.085f, 0.1f, WATER), glassRod(0.2f, 0.46f, 0.24f)),
                        ),
                        LabStep(
                            L10n("加水到刻度线", "Add water up to the mark"),
                            L10n("加水到离刻度线 1～2 cm 时，改用胶头滴管一滴一滴加，直到凹液面正好和刻度线相切。眼睛要平视。", "When the level is 1–2 cm below the mark, switch to a dropper and add drop by drop until the bottom of the meniscus just touches the mark, read at eye level."),
                            listOf(LabEffect.Liquid(v(0.2f, 0.012f), 0.085f, 0.17f, WATER), LabEffect.Liquid(v(0.2f, 0.18f), 0.016f, 0.22f, WATER)),
                        ),
                        LabStep(
                            L10n("盖好瓶塞，颠倒摇匀", "Stopper and invert to mix"),
                            L10n("得到 100 mL 1.00 mol/L 的氯化钠溶液：0.1 mol 溶质，溶液体积正好 0.1 L。", "The result is 100 mL of 1.00 mol/L sodium chloride: 0.1 mol of solute in exactly 0.1 L of solution."),
                            listOf(LabEffect.Liquid(v(0.2f, 0.012f), 0.085f, 0.17f, WATER), LabEffect.Liquid(v(0.2f, 0.18f), 0.016f, 0.22f, WATER)),
                        ),
                    ),
                source = L10n("${S1_23.zh} 实验 2-10", "${S1_23.en}, Experiment 2-10"),
            ),
            Experiment(
                id = "fountain",
                name = L10n("氨的喷泉实验", "The ammonia fountain"),
                setup = L10n("倒扣的圆底烧瓶里充满干燥的氨气，玻璃管伸进下面滴了酚酞的水里。", "An upturned round-bottomed flask is full of dry ammonia; a glass tube leads down into water containing phenolphthalein."),
                props = listOf(stand(), LabProp("roundflask", RING_X, 0f, 0.46f, glass = true, y = 0.3f, flip = true), cup()),
                start = listOf(inCup(0.17f, WATER), LabEffect.Solid(v(RING_X, 0.33f), Vec3(0.012f, 0.6f, 0.012f), GLASS, glass = true)),
                steps =
                    listOf(
                        LabStep(
                            L10n("挤入少量水，打开止水夹", "Squeeze in a little water and open the clip"),
                            L10n("烧杯里的水沿玻璃管喷进烧瓶，形成喷泉，烧瓶里的液体呈红色。", "Water from the beaker shoots up the tube into the flask as a fountain, and the liquid in the flask is red."),
                            listOf(
                                inCup(0.13f, WATER),
                                LabEffect.Solid(v(RING_X, 0.33f), Vec3(0.012f, 0.6f, 0.012f), GLASS, glass = true),
                                LabEffect.Liquid(v(RING_X, 0.52f), 0.07f, 0.05f, PINK, seconds = 2f),
                                LabEffect.Bubbles(v(RING_X, 0.6f), 0.73f, 34f, 0.03f),
                            ),
                        ),
                        LabStep(
                            L10n("等喷泉停下", "Wait for the fountain to stop"),
                            L10n("氨极易溶于水（常温常压下 1 体积水大约能溶解 700 体积氨），烧瓶里的压强一下子变小，水被大气压压了进去。溶液变红，说明氨水显碱性。", "Ammonia is extremely soluble in water (one volume of water dissolves about 700 volumes at room conditions), so the pressure in the flask collapses and the atmosphere pushes the water in. The red colour shows that ammonia solution is alkaline."),
                            listOf(
                                inCup(0.05f, WATER),
                                LabEffect.Solid(v(RING_X, 0.33f), Vec3(0.012f, 0.6f, 0.012f), GLASS, glass = true),
                                LabEffect.Liquid(v(RING_X, 0.52f), 0.1f, 0.17f, PINK),
                            ),
                        ),
                    ),
                source = L10n("${S2_52.zh} 实验 5-6", "${S2_52.en}, Experiment 5-6"),
            ),
            Experiment(
                id = "ammonium",
                name = L10n("铵态氮肥遇碱放出氨气", "Ammonium fertiliser and alkali give off ammonia"),
                setup = L10n("研钵里是白色的氯化铵晶体，旁边准备了熟石灰粉末和一条湿润的红色石蕊试纸。", "The mortar holds white ammonium chloride crystals; slaked lime powder and a strip of damp red litmus paper are ready."),
                props = listOf(LabProp("mortar", 0f, 0f, 0.26f, tint = c(0.95f, 0.95f, 0.92f))),
                start = listOf(LabEffect.Solid(v(-0.02f, 0.1f), Vec3(0.1f, 0.02f, 0.1f), WHITE, round = true), LabEffect.Solid(v(0.24f, 0.004f), Vec3(0.1f, 0.004f, 0.03f), c(0.9f, 0.32f, 0.38f))),
                steps =
                    listOf(
                        LabStep(
                            L10n("加入熟石灰，一起研磨", "Add slaked lime and grind them together"),
                            L10n("能闻到刺激性气味：放出了氨气。", "A sharp smell is noticed: ammonia is being given off."),
                            listOf(LabEffect.Solid(v(-0.02f, 0.1f), Vec3(0.12f, 0.022f, 0.12f), c(0.93f, 0.93f, 0.9f), round = true), LabEffect.Solid(v(0.24f, 0.004f), Vec3(0.1f, 0.004f, 0.03f), c(0.9f, 0.32f, 0.38f))),
                        ),
                        LabStep(
                            L10n("把湿润的红色石蕊试纸放到上方", "Hold the damp red litmus paper above it"),
                            L10n("试纸变蓝：氨气溶于水显碱性。所以铵态氮肥不能和草木灰、熟石灰这些碱性物质混用，否则氮就以氨气跑掉了。", "The paper turns blue: ammonia dissolves in water to give an alkali. This is why ammonium fertilisers must not be mixed with alkaline materials such as plant ash or slaked lime, or the nitrogen escapes as ammonia."),
                            listOf(LabEffect.Solid(v(-0.02f, 0.1f), Vec3(0.12f, 0.022f, 0.12f), c(0.93f, 0.93f, 0.9f), round = true), LabEffect.Solid(v(0.02f, 0.4f), Vec3(0.03f, 0.1f, 0.004f), c(0.2f, 0.36f, 0.9f))),
                        ),
                    ),
                source = L10n("${J11.zh} 课题 2「化学肥料」", "${J11.en}, Topic 2 (Chemical fertilisers)"),
            ),
            Experiment(
                id = "fecl3_naoh",
                name = L10n("氯化铁和氢氧化钠：红褐色沉淀", "Iron(III) chloride and sodium hydroxide: a red-brown precipitate"),
                setup = L10n("烧杯里是棕黄色的氯化铁溶液。", "A beaker of yellow-brown iron(III) chloride solution."),
                props = listOf(beaker()),
                start = listOf(liquid(c(0.86f, 0.6f, 0.14f, 0.5f))),
                steps =
                    listOf(
                        LabStep(
                            L10n("滴加氢氧化钠溶液", "Add sodium hydroxide solution"),
                            L10n("立刻生成红褐色沉淀。", "A red-brown precipitate forms at once."),
                            listOf(
                                liquid(c(0.9f, 0.76f, 0.5f, 0.4f), seconds = 10f),
                                LabEffect.Flakes(v(0f, LEVEL - 0.02f), 0.03f, c(0.56f, 0.22f, 0.1f, 0.9f), 22f, 0.13f),
                            ),
                        ),
                        LabStep(
                            L10n("静置一会儿", "Let it stand"),
                            L10n("沉淀沉到杯底，是氢氧化铁 Fe(OH)₃；上层溶液几乎无色。FeCl₃ + 3NaOH = Fe(OH)₃↓ + 3NaCl。", "The precipitate, iron(III) hydroxide Fe(OH)₃, settles; the liquid above is almost colourless. FeCl₃ + 3NaOH = Fe(OH)₃↓ + 3NaCl."),
                            listOf(
                                liquid(c(0.95f, 0.93f, 0.88f, 0.3f), seconds = 4f),
                                LabEffect.Solid(v(0f, 0.022f), Vec3(0.3f, 0.034f, 0.3f), c(0.56f, 0.22f, 0.1f), round = true),
                            ),
                        ),
                    ),
                reactionId = "fe_11",
                source = L10n("${S1_31.zh} 实验 3-1", "${S1_31.en}, Experiment 3-1"),
            ),
            Experiment(
                id = "feso4_naoh",
                name = L10n("硫酸亚铁和氢氧化钠：白色变灰绿再变红褐", "Iron(II) sulfate and sodium hydroxide: white, then grey-green, then red-brown"),
                setup = L10n("烧杯里是浅绿色的硫酸亚铁溶液。", "A beaker of pale green iron(II) sulfate solution."),
                props = listOf(beaker()),
                start = listOf(liquid(c(0.62f, 0.86f, 0.62f, 0.42f))),
                steps =
                    listOf(
                        LabStep(
                            L10n("滴加氢氧化钠溶液", "Add sodium hydroxide solution"),
                            L10n("先生成白色絮状沉淀，是氢氧化亚铁 Fe(OH)₂。FeSO₄ + 2NaOH = Fe(OH)₂↓ + Na₂SO₄。", "A white, fluffy precipitate forms first: iron(II) hydroxide Fe(OH)₂. FeSO₄ + 2NaOH = Fe(OH)₂↓ + Na₂SO₄."),
                            listOf(
                                liquid(c(0.82f, 0.92f, 0.82f, 0.36f), seconds = 8f),
                                LabEffect.Flakes(v(0f, LEVEL - 0.02f), 0.03f, c(0.95f, 0.96f, 0.93f, 0.9f), 22f, 0.13f),
                            ),
                        ),
                        LabStep(
                            L10n("在空气里放一会儿", "Leave it in the air for a moment"),
                            L10n("白色沉淀很快变成灰绿色：氢氧化亚铁被溶在水里的氧气氧化。", "The white precipitate quickly turns grey-green: iron(II) hydroxide is being oxidised by the oxygen dissolved in the water."),
                            listOf(
                                liquid(c(0.86f, 0.92f, 0.86f, 0.32f), seconds = 4f),
                                LabEffect.Solid(v(0f, 0.022f), Vec3(0.3f, 0.034f, 0.3f), c(0.5f, 0.62f, 0.5f), round = true),
                            ),
                        ),
                        LabStep(
                            L10n("再放一会儿", "Leave it longer"),
                            L10n("最后变成红褐色的氢氧化铁。4Fe(OH)₂ + O₂ + 2H₂O = 4Fe(OH)₃。要看到白色的氢氧化亚铁，得用煮沸过的水配溶液，并把滴管伸到液面以下。", "In the end it is red-brown iron(III) hydroxide. 4Fe(OH)₂ + O₂ + 2H₂O = 4Fe(OH)₃. To see the white iron(II) hydroxide, the solutions are made with boiled water and the dropper is dipped below the surface."),
                            listOf(
                                liquid(c(0.93f, 0.92f, 0.88f, 0.3f), seconds = 4f),
                                LabEffect.Solid(v(0f, 0.022f), Vec3(0.3f, 0.034f, 0.3f), c(0.56f, 0.22f, 0.1f), round = true),
                            ),
                        ),
                    ),
                reactionId = "fe_12",
                source = L10n("${S1_31.zh} 实验 3-1", "${S1_31.en}, Experiment 3-1"),
            ),
            Experiment(
                id = "agcl_agi",
                name = L10n("沉淀的转化：白色变黄色再变黑色", "One precipitate into another: white, then yellow, then black"),
                setup = L10n("烧杯里是无色的氯化钠溶液。", "A beaker of colourless sodium chloride solution."),
                props = listOf(beaker()),
                start = listOf(liquid(c(0.9f, 0.95f, 1f, 0.26f))),
                steps =
                    listOf(
                        LabStep(
                            L10n("滴加硝酸银溶液", "Add silver nitrate solution"),
                            L10n("生成白色沉淀，是氯化银 AgCl。", "A white precipitate forms: silver chloride AgCl."),
                            listOf(
                                liquid(c(0.94f, 0.96f, 1f, 0.3f), seconds = 6f),
                                LabEffect.Flakes(v(0f, LEVEL - 0.02f), 0.03f, c(0.97f, 0.97f, 0.97f, 0.9f), 22f, 0.13f),
                                LabEffect.Solid(v(0f, 0.022f), Vec3(0.3f, 0.03f, 0.3f), c(0.96f, 0.96f, 0.96f), round = true),
                            ),
                        ),
                        LabStep(
                            L10n("滴加碘化钾溶液", "Add potassium iodide solution"),
                            L10n("白色沉淀变成黄色的碘化银：AgCl + KI = AgI + KCl。碘化银比氯化银更难溶，溶液里的 Ag⁺ 被 I⁻ 抢走，氯化银就不断溶解、转化。", "The white precipitate turns into yellow silver iodide: AgCl + KI = AgI + KCl. Silver iodide is even less soluble than silver chloride; I⁻ takes the Ag⁺ out of the solution, and silver chloride keeps dissolving and changing over."),
                            listOf(
                                liquid(c(0.94f, 0.96f, 1f, 0.3f), seconds = 4f),
                                LabEffect.Solid(v(0f, 0.022f), Vec3(0.3f, 0.03f, 0.3f), c(0.95f, 0.86f, 0.3f), round = true),
                            ),
                        ),
                        LabStep(
                            L10n("再滴加硫化钠溶液", "Then add sodium sulfide solution"),
                            L10n("黄色沉淀变成黑色的硫化银 Ag₂S，它比碘化银还要难溶。沉淀总是向更难溶的方向转化。", "The yellow precipitate turns into black silver sulfide Ag₂S, which is less soluble still. A precipitate changes into one that is less soluble."),
                            listOf(
                                liquid(c(0.94f, 0.96f, 1f, 0.3f), seconds = 4f),
                                LabEffect.Solid(v(0f, 0.022f), Vec3(0.3f, 0.03f, 0.3f), c(0.12f, 0.12f, 0.13f), round = true),
                            ),
                        ),
                    ),
                reactionId = "ag_7",
                source = L10n("${X1_34.zh} 实验 3-4", "${X1_34.en}, Experiment 3-4"),
            ),
            Experiment(
                id = "fe_ions",
                name = L10n("Fe³⁺ 和 Fe²⁺ 的检验与转化", "Telling Fe³⁺ from Fe²⁺, and turning one into the other"),
                setup = L10n("烧杯里是棕黄色的氯化铁溶液。", "A beaker of yellow-brown iron(III) chloride solution."),
                props = listOf(beaker()),
                start = listOf(liquid(c(0.86f, 0.6f, 0.14f, 0.5f))),
                steps =
                    listOf(
                        LabStep(
                            L10n("滴入几滴 KSCN 溶液", "Add a few drops of KSCN solution"),
                            L10n("溶液立刻变成红色。这是检验 Fe³⁺ 的方法：Fe²⁺ 遇到 KSCN 不变色。", "The solution turns red at once. This is the test for Fe³⁺: Fe²⁺ gives no colour with KSCN."),
                            listOf(liquid(c(0.78f, 0.08f, 0.08f, 0.62f), seconds = 3f)),
                        ),
                        LabStep(
                            L10n("加入过量铁粉，振荡", "Add an excess of iron powder and shake"),
                            L10n("红色褪去，溶液变成浅绿色：铁把 Fe³⁺ 还原成了 Fe²⁺。2FeCl₃ + Fe = 3FeCl₂。杯底是没反应完的铁粉。", "The red fades and the solution turns pale green: iron has reduced Fe³⁺ to Fe²⁺. 2FeCl₃ + Fe = 3FeCl₂. The iron powder left over lies at the bottom."),
                            listOf(
                                liquid(c(0.66f, 0.88f, 0.66f, 0.4f), seconds = 8f),
                                LabEffect.Solid(v(0f, 0.016f), Vec3(0.22f, 0.02f, 0.22f), c(0.32f, 0.32f, 0.34f), round = true),
                            ),
                        ),
                        LabStep(
                            L10n("取上层清液，滴入氯水", "Take the clear liquid and add chlorine water"),
                            L10n("溶液又变红：氯气把 Fe²⁺ 氧化回 Fe³⁺，Fe³⁺ 又和 KSCN 显色。2FeCl₂ + Cl₂ = 2FeCl₃。Fe³⁺ 有氧化性，Fe²⁺ 有还原性，两者可以互相转化。", "The solution turns red again: chlorine oxidises Fe²⁺ back to Fe³⁺, which gives its colour with KSCN once more. 2FeCl₂ + Cl₂ = 2FeCl₃. Fe³⁺ is an oxidising agent and Fe²⁺ a reducing agent, and each can be turned into the other."),
                            listOf(liquid(c(0.78f, 0.08f, 0.08f, 0.62f), seconds = 4f)),
                        ),
                    ),
                reactionId = "fe_4",
                source = L10n("${S1_31.zh} 实验 3-2、3-3", "${S1_31.en}, Experiments 3-2 and 3-3"),
            ),
            Experiment(
                id = "so4_test",
                name = L10n("硫酸根的检验：不溶于酸的白色沉淀", "Testing for sulfate: a white precipitate that acid does not dissolve"),
                setup = L10n("烧杯里是无色的稀硫酸。", "A beaker of colourless dilute sulfuric acid."),
                props = listOf(beaker()),
                start = listOf(liquid(COLOURLESS)),
                steps =
                    listOf(
                        LabStep(
                            L10n("滴加氯化钡溶液", "Add barium chloride solution"),
                            L10n("立刻生成白色沉淀，是硫酸钡 BaSO₄。BaCl₂ + H₂SO₄ = BaSO₄↓ + 2HCl，实质是 Ba²⁺ + SO₄²⁻ = BaSO₄↓。", "A white precipitate forms at once: barium sulfate BaSO₄. BaCl₂ + H₂SO₄ = BaSO₄↓ + 2HCl; what really happens is Ba²⁺ + SO₄²⁻ = BaSO₄↓."),
                            listOf(
                                liquid(c(0.94f, 0.96f, 1f, 0.3f), seconds = 6f),
                                LabEffect.Flakes(v(0f, LEVEL - 0.02f), 0.03f, c(0.97f, 0.97f, 0.97f, 0.9f), 22f, 0.13f),
                                LabEffect.Solid(v(0f, 0.022f), Vec3(0.3f, 0.03f, 0.3f), c(0.96f, 0.96f, 0.96f), round = true),
                            ),
                        ),
                        LabStep(
                            L10n("再加稀盐酸", "Then add dilute hydrochloric acid"),
                            L10n("沉淀不溶解。碳酸钡也是白色沉淀，但遇酸会溶解并冒气泡；所以检验 SO₄²⁻ 时要先加稀盐酸酸化，再加氯化钡溶液。", "The precipitate does not dissolve. Barium carbonate is a white precipitate too, but it dissolves in acid with bubbles; so to test for SO₄²⁻ the sample is first made acidic with dilute hydrochloric acid and barium chloride solution is added afterwards."),
                            listOf(
                                liquid(c(0.94f, 0.96f, 1f, 0.3f)),
                                LabEffect.Solid(v(0f, 0.022f), Vec3(0.3f, 0.034f, 0.3f), c(0.96f, 0.96f, 0.96f), round = true),
                            ),
                        ),
                    ),
                reactionId = "ba_1",
                source = L10n("${S1_12.zh} 实验 1-3（课本用硫酸钠溶液，离子反应相同）", "${S1_12.en}, Experiment 1-3 (the textbook uses sodium sulfate solution; the ionic reaction is the same)"),
            ),
            Experiment(
                id = "cl2_ki",
                name = L10n("氯水和碘化钾：置换出碘，淀粉变蓝", "Chlorine water and potassium iodide: iodine set free, starch turns blue"),
                setup = L10n("烧杯里是无色的碘化钾溶液。", "A beaker of colourless potassium iodide solution."),
                props = listOf(beaker()),
                start = listOf(liquid(COLOURLESS)),
                steps =
                    listOf(
                        LabStep(
                            L10n("滴加氯水", "Add chlorine water"),
                            L10n("溶液变成棕黄色：氯气把 I⁻ 氧化成了碘单质。Cl₂ + 2KI = 2KCl + I₂。", "The solution turns yellow-brown: chlorine has oxidised I⁻ to iodine. Cl₂ + 2KI = 2KCl + I₂."),
                            listOf(liquid(IODINE_WATER, seconds = 5f)),
                        ),
                        LabStep(
                            L10n("滴入淀粉溶液", "Add starch solution"),
                            L10n("溶液变成蓝色：淀粉遇到碘单质变蓝，证明生成了 I₂。氯能把碘从它的盐里置换出来，说明氯气的氧化性比碘强。", "The solution turns blue: starch goes blue with iodine, which shows that I₂ has formed. Chlorine displaces iodine from its salt, so chlorine is the stronger oxidising agent."),
                            listOf(liquid(STARCH_BLUE, seconds = 3f)),
                        ),
                    ),
                reactionId = "i_1",
                source = L10n("${S1_41.zh} 实验 4-1；淀粉遇碘变蓝见必修第二册 第七章第四节「基本营养物质」", "${S1_41.en}, Experiment 4-1; starch turning blue with iodine is in Book 2, Ch. 7 §4 (Basic nutrients)"),
            ),
            Experiment(
                id = "cl2_nabr",
                name = L10n("氯水和溴化钠：置换出溴，再用四氯化碳萃取", "Chlorine water and sodium bromide: bromine set free, then extracted"),
                setup = L10n("烧杯里是无色的溴化钠溶液。", "A beaker of colourless sodium bromide solution."),
                props = listOf(beaker()),
                start = listOf(liquid(COLOURLESS)),
                steps =
                    listOf(
                        LabStep(
                            L10n("滴加氯水", "Add chlorine water"),
                            L10n("溶液变成橙黄色：氯气把 Br⁻ 氧化成了溴单质。Cl₂ + 2NaBr = 2NaCl + Br₂。", "The solution turns orange-yellow: chlorine has oxidised Br⁻ to bromine. Cl₂ + 2NaBr = 2NaCl + Br₂."),
                            listOf(liquid(BROMINE_WATER, seconds = 5f)),
                        ),
                        LabStep(
                            L10n("加入四氯化碳，振荡后静置", "Add carbon tetrachloride, shake and let it settle"),
                            L10n("液体分成两层：下层是四氯化碳，变成橙红色，溴转移到了里面；上层的水几乎无色。和碘化钾的实验合起来看，氧化性 Cl₂ > Br₂ > I₂，同一族从上到下非金属性减弱。", "The liquid settles into two layers: carbon tetrachloride below, now orange-red with the bromine that has moved into it, and water above, almost colourless. Taken together with the potassium iodide experiment, the oxidising power runs Cl₂ > Br₂ > I₂: down the group the non-metallic character weakens."),
                            listOf(
                                LabEffect.Liquid(v(0f, 0.012f), BEAKER_R, LOWER, BROMINE_CCL4),
                                LabEffect.Liquid(v(0f, 0.012f + LOWER), BEAKER_R, LEVEL - LOWER, PALE),
                            ),
                        ),
                    ),
                reactionId = "br_1",
                source = S2_OLD_11,
            ),
            Experiment(
                id = "al_oh3",
                name = L10n("氢氧化铝：既溶于酸，又溶于强碱", "Aluminium hydroxide: dissolves in acid and in strong alkali alike"),
                setup = L10n("烧杯里是无色的硫酸铝溶液。", "A beaker of colourless aluminium sulfate solution."),
                props = listOf(beaker()),
                start = listOf(liquid(COLOURLESS)),
                steps =
                    listOf(
                        LabStep(
                            L10n("滴加氨水", "Add ammonia solution"),
                            L10n("生成白色胶状沉淀，是氢氧化铝 Al(OH)₃。氨水加多了它也不溶解，所以实验室用氨水来制它。", "A white, jelly-like precipitate forms: aluminium hydroxide Al(OH)₃. It does not dissolve in more ammonia, which is why ammonia is used to make it."),
                            listOf(
                                liquid(c(0.94f, 0.96f, 1f, 0.3f), seconds = 6f),
                                LabEffect.Flakes(v(0f, LEVEL - 0.02f), 0.03f, c(0.97f, 0.97f, 0.97f, 0.9f), 22f, 0.13f),
                                LabEffect.Solid(v(0f, 0.026f), Vec3(0.3f, 0.042f, 0.3f), c(0.95f, 0.96f, 0.97f), round = true),
                            ),
                        ),
                        LabStep(
                            L10n("加氢氧化钠溶液", "Add sodium hydroxide solution"),
                            L10n("沉淀溶解，溶液又变澄清：Al(OH)₃ + NaOH = Na[Al(OH)₄]（课本写成 NaAlO₂ 和水）。换成盐酸，沉淀同样溶解：Al(OH)₃ + 3HCl = AlCl₃ + 3H₂O。既能和酸反应、又能和强碱反应的氢氧化物，叫两性氢氧化物。", "The precipitate dissolves and the solution is clear again: Al(OH)₃ + NaOH = Na[Al(OH)₄] (the textbook writes NaAlO₂ and water). With hydrochloric acid it dissolves just the same: Al(OH)₃ + 3HCl = AlCl₃ + 3H₂O. A hydroxide that reacts with acids and with strong alkalis is called amphoteric."),
                            listOf(liquid(COLOURLESS, seconds = 5f)),
                        ),
                    ),
                reactionId = "al_15",
                source = S1_OLD_32,
            ),
            Experiment(
                id = "cu_nh3",
                name = L10n("铜氨配离子：蓝色沉淀溶成深蓝色溶液", "The copper–ammonia complex: a blue precipitate dissolves to a deep blue solution"),
                setup = L10n("烧杯里是蓝色的硫酸铜溶液。", "A beaker of blue copper sulfate solution."),
                props = listOf(beaker()),
                start = listOf(liquid(c(0.3f, 0.6f, 0.95f, 0.45f))),
                steps =
                    listOf(
                        LabStep(
                            L10n("滴加几滴氨水", "Add a few drops of ammonia solution"),
                            L10n("先生成蓝色沉淀，是氢氧化铜 Cu(OH)₂。", "A blue precipitate forms first: copper hydroxide Cu(OH)₂."),
                            listOf(
                                liquid(c(0.6f, 0.78f, 0.95f, 0.35f), seconds = 6f),
                                LabEffect.Flakes(v(0f, LEVEL - 0.02f), 0.03f, c(0.3f, 0.55f, 0.92f, 0.9f), 22f, 0.13f),
                                LabEffect.Solid(v(0f, 0.022f), Vec3(0.3f, 0.034f, 0.3f), c(0.3f, 0.55f, 0.9f), round = true),
                            ),
                        ),
                        LabStep(
                            L10n("继续滴加氨水，振荡", "Keep adding ammonia and shake"),
                            L10n("沉淀溶解，得到深蓝色的透明溶液。每个 Cu²⁺ 和 4 个氨分子结合成四氨合铜离子：Cu(OH)₂ + 4NH₃ = [Cu(NH₃)₄]²⁺ + 2OH⁻。深蓝色就是这种配离子的颜色。", "The precipitate dissolves into a clear, deep blue solution. Each Cu²⁺ has joined four ammonia molecules to make the tetraamminecopper ion: Cu(OH)₂ + 4NH₃ = [Cu(NH₃)₄]²⁺ + 2OH⁻. The deep blue is the colour of this complex ion."),
                            listOf(liquid(c(0.08f, 0.14f, 0.62f, 0.78f), seconds = 5f)),
                        ),
                        LabStep(
                            L10n("加入乙醇", "Add ethanol"),
                            L10n("析出深蓝色的晶体 [Cu(NH₃)₄]SO₄·H₂O：乙醇的极性比水小，这种盐在里面溶得少。", "Deep blue crystals of [Cu(NH₃)₄]SO₄·H₂O come out: ethanol is less polar than water, and the salt dissolves less in it."),
                            listOf(
                                liquid(c(0.3f, 0.4f, 0.78f, 0.45f), seconds = 5f),
                                LabEffect.Flakes(v(0f, LEVEL - 0.02f), 0.03f, c(0.1f, 0.15f, 0.6f, 0.95f), 16f, 0.13f),
                                LabEffect.Solid(v(0f, 0.022f), Vec3(0.3f, 0.034f, 0.3f), c(0.1f, 0.15f, 0.56f), round = true),
                            ),
                        ),
                    ),
                source = X2_34,
            ),
            Experiment(
                id = "colloid",
                name = L10n("氢氧化铁胶体和丁达尔效应", "An iron(III) hydroxide colloid and the Tyndall effect"),
                setup = L10n("烧杯里是煮沸的蒸馏水。", "A beaker of boiling distilled water."),
                props = listOf(beaker()),
                start = listOf(liquid(WATER), LabEffect.Bubbles(v(0f, 0.03f), LEVEL, 8f, 0.12f)),
                steps =
                    listOf(
                        LabStep(
                            L10n("逐滴加入饱和氯化铁溶液，继续煮沸", "Add saturated iron(III) chloride drop by drop and keep boiling"),
                            L10n("液体变成红褐色，而且是透明的，这时停止加热：得到了氢氧化铁胶体。FeCl₃ + 3H₂O = Fe(OH)₃（胶体）+ 3HCl。", "The liquid turns red-brown and stays clear; heating stops here. This is an iron(III) hydroxide colloid. FeCl₃ + 3H₂O = Fe(OH)₃ (colloid) + 3HCl."),
                            listOf(liquid(c(0.46f, 0.11f, 0.04f, 0.8f), seconds = 6f), LabEffect.Bubbles(v(0f, 0.03f), LEVEL, 5f, 0.12f)),
                        ),
                        LabStep(
                            L10n("用激光笔从侧面照", "Shine a laser pointer through it from the side"),
                            L10n("从侧面能看到一条光亮的「通路」，这是丁达尔效应：胶体粒子的直径在 1～100 nm 之间，会把光散射开。换成硫酸铜溶液就看不到通路，所以能用它区分胶体和溶液。", "From the side a bright path of light can be seen: the Tyndall effect. The particles of a colloid are 1–100 nm across and scatter the light. Copper sulfate solution shows no path, so this tells a colloid from a solution."),
                            listOf(
                                liquid(c(0.46f, 0.11f, 0.04f, 0.8f)),
                                LabEffect.Solid(v(0f, 0.13f), Vec3(BEAKER_R * 1.9f, 0.008f, 0.008f), c(1f, 0.3f, 0.25f), glowing = true),
                                LabEffect.Solid(v(-0.3f, 0.13f), Vec3(0.12f, 0.022f, 0.022f), TOOL, metal = true),
                            ),
                        ),
                    ),
                source = S1_11,
            ),
            Experiment(
                id = "sugar_h2so4",
                name = L10n("浓硫酸和蔗糖：「黑面包」", "Concentrated sulfuric acid and sugar: the “black bread”"),
                setup = L10n("烧杯里是白色的蔗糖。", "A beaker holding white sugar."),
                props = listOf(beaker()),
                start = listOf(LabEffect.Solid(v(0f, 0.055f), Vec3(0.27f, 0.09f, 0.27f), c(0.97f, 0.97f, 0.95f), round = true)),
                steps =
                    listOf(
                        LabStep(
                            L10n("加几滴水，倒入浓硫酸，搅拌", "Add a few drops of water, pour in concentrated sulfuric acid and stir"),
                            L10n("蔗糖很快变黄、变黑：浓硫酸把蔗糖里的氢和氧按水的组成比夺走，剩下的是碳。这是浓硫酸的脱水性。", "The sugar quickly turns yellow, then black: concentrated sulfuric acid takes hydrogen and oxygen out of the sugar in the proportions of water, and carbon is left. This is its dehydrating action."),
                            listOf(
                                LabEffect.Solid(v(0f, 0.06f), Vec3(0.27f, 0.1f, 0.27f), c(0.07f, 0.06f, 0.06f), round = true),
                                LabEffect.Smoke(v(0f, 0.14f), c(1f, 1f, 1f, 0.3f), 3f),
                            ),
                        ),
                        LabStep(
                            L10n("等一会儿", "Wait a moment"),
                            L10n("黑色固体迅速膨胀，像「黑面包」一样涨出烧杯，放出有刺激性气味的气体，烧杯发烫。碳又被浓硫酸氧化：C + 2H₂SO₄(浓) = CO₂↑ + 2SO₂↑ + 2H₂O，气体把炭撑得疏松多孔。", "The black solid swells fast and rises out of the beaker like a loaf of black bread, giving off a sharp-smelling gas; the beaker is hot. The carbon is being oxidised by the acid in turn: C + 2H₂SO₄ (conc.) = CO₂↑ + 2SO₂↑ + 2H₂O, and the gases puff the carbon up into a porous mass."),
                            listOf(
                                // A rounded mass standing on a bed of carbon that fills the bottom of the beaker (a plain column is drawn as a square block).
                                LabEffect.Solid(v(0f, 0.07f), Vec3(0.3f, 0.13f, 0.3f), c(0.07f, 0.06f, 0.06f), round = true),
                                LabEffect.Solid(v(0f, 0.32f), Vec3(0.26f, 0.6f, 0.26f), c(0.07f, 0.06f, 0.06f), round = true),
                                LabEffect.Smoke(v(0f, 0.62f), c(1f, 1f, 1f, 0.4f), 6f),
                            ),
                        ),
                    ),
                reactionId = "s_9",
                source = S2_51,
            ),
            Experiment(
                id = "galvanic",
                name = L10n("锌铜原电池：化学能变成电能", "A zinc–copper cell: chemical energy into electricity"),
                setup = L10n("烧杯里是稀硫酸，插着一片锌（左）和一片铜（右），两片金属没有连起来。锌片上有气泡，铜片上没有。", "A beaker of dilute sulfuric acid with a strip of zinc (left) and a strip of copper (right) standing in it, not connected. Bubbles rise from the zinc and none from the copper."),
                props = listOf(beaker()),
                start = listOf(liquid(COLOURLESS), strip(-POLE_X, ZINC), strip(POLE_X, COPPER), LabEffect.Bubbles(v(-POLE_X, 0.06f), LEVEL, 10f, 0.02f)),
                steps =
                    listOf(
                        LabStep(
                            L10n("用导线连接两片金属，中间接电流表", "Join the two strips with a wire through an ammeter"),
                            L10n("铜片上冒出气泡，电流表指针偏转：有电流了。锌是负极，失去电子：Zn − 2e⁻ = Zn²⁺；电子沿导线流到铜片，溶液里的 H⁺ 在铜片上得到电子：2H⁺ + 2e⁻ = H₂↑。", "Bubbles now rise from the copper and the ammeter needle moves: a current is flowing. Zinc is the negative pole and loses electrons: Zn − 2e⁻ = Zn²⁺. The electrons travel along the wire to the copper, where H⁺ from the solution takes them: 2H⁺ + 2e⁻ = H₂↑."),
                            listOf(liquid(COLOURLESS), strip(-POLE_X, ZINC), strip(POLE_X, COPPER), LabEffect.Bubbles(v(POLE_X, 0.06f), LEVEL, 26f, 0.02f)) +
                                circuit(c(0.9f, 0.9f, 0.86f), c(1f, 0.3f, 0.2f)),
                        ),
                        LabStep(
                            L10n("断开导线", "Disconnect the wire"),
                            L10n("铜片上的气泡停了，电流也没有了；锌片仍在慢慢和酸反应。总反应都是 Zn + H₂SO₄ = ZnSO₄ + H₂↑，接成原电池后，氧化和还原分到了两个电极上，电子走导线，就有了电流。", "The bubbles on the copper stop and so does the current; the zinc goes on reacting slowly with the acid. The overall reaction is Zn + H₂SO₄ = ZnSO₄ + H₂↑ either way; in the cell, oxidation and reduction happen at two separate electrodes and the electrons go round by the wire, which is the current."),
                            listOf(liquid(COLOURLESS), strip(-POLE_X, ZINC), strip(POLE_X, COPPER), LabEffect.Bubbles(v(-POLE_X, 0.06f), LEVEL, 10f, 0.02f)),
                        ),
                    ),
                source = S2_61,
            ),
            Experiment(
                id = "cucl2_electrolysis",
                name = L10n("电解氯化铜溶液：电能变成化学能", "Electrolysing copper chloride solution: electricity into chemical change"),
                setup = L10n("烧杯里是蓝绿色的氯化铜溶液，插着两根石墨棒，接在直流电源上，还没有通电。", "A beaker of blue-green copper chloride solution with two graphite rods in it, wired to a direct-current supply that is still off."),
                props = listOf(beaker()),
                start = listOf(liquid(c(0.2f, 0.66f, 0.6f, 0.5f)), rod(-POLE_X), rod(POLE_X)) + circuit(c(0.2f, 0.22f, 0.3f), c(0.25f, 0.25f, 0.25f)).dropLast(1),
                steps =
                    listOf(
                        LabStep(
                            L10n("接通直流电源", "Switch on the supply"),
                            L10n("接电源负极的石墨棒（阴极，左）上慢慢覆上一层红色的铜：Cu²⁺ + 2e⁻ = Cu。接正极的石墨棒（阳极，右）上冒出气泡，有刺激性气味：2Cl⁻ − 2e⁻ = Cl₂↑。", "The rod joined to the negative terminal (the cathode, left) slowly gains a coat of red copper: Cu²⁺ + 2e⁻ = Cu. Bubbles of a sharp-smelling gas rise from the rod joined to the positive terminal (the anode, right): 2Cl⁻ − 2e⁻ = Cl₂↑."),
                            listOf(
                                liquid(c(0.36f, 0.72f, 0.66f, 0.42f), seconds = 10f), rod(-POLE_X), rod(POLE_X),
                                LabEffect.Solid(v(-POLE_X, 0.14f), Vec3(0.03f, 0.2f, 0.03f), COPPER, metal = true),
                                LabEffect.Bubbles(v(POLE_X, 0.06f), LEVEL, 22f, 0.02f),
                            ) + circuit(c(0.2f, 0.22f, 0.3f), c(0.3f, 1f, 0.4f)),
                        ),
                        LabStep(
                            L10n("把湿润的淀粉碘化钾试纸放到阳极上方", "Hold damp starch–iodide paper over the anode"),
                            L10n("试纸变蓝，说明阳极放出的是氯气。总反应：CuCl₂ = Cu + Cl₂↑（通电）。溶液里的 Cu²⁺ 越来越少，蓝绿色慢慢变浅。", "The paper turns blue, so the gas at the anode is chlorine. Overall: CuCl₂ = Cu + Cl₂↑ (with a current). Cu²⁺ is leaving the solution and its blue-green colour slowly fades."),
                            listOf(
                                liquid(c(0.55f, 0.8f, 0.76f, 0.34f), seconds = 6f), rod(-POLE_X), rod(POLE_X),
                                LabEffect.Solid(v(-POLE_X, 0.14f), Vec3(0.034f, 0.2f, 0.034f), COPPER, metal = true),
                                LabEffect.Bubbles(v(POLE_X, 0.06f), LEVEL, 22f, 0.02f),
                                LabEffect.Solid(v(POLE_X + 0.09f, POLE_TOP - 0.06f), Vec3(0.09f, 0.004f, 0.03f), c(0.12f, 0.16f, 0.6f), tilt = 20f),
                            ) + circuit(c(0.2f, 0.22f, 0.3f), c(0.3f, 1f, 0.4f)),
                        ),
                    ),
                reactionId = "cu_11",
                source = X1_42,
            ),
            Experiment(
                id = "titration",
                name = L10n("酸碱中和滴定：用已知浓度的酸测碱的浓度", "Acid–base titration: finding an alkali's concentration with an acid of known concentration"),
                setup = L10n("铁架台上夹着一支滴定管，里面是已知浓度的盐酸（盐酸是无色的，图里画成淡蓝色只是为了看清液面）。下面的锥形瓶里是待测的氢氧化钠溶液，滴了 2 滴酚酞，呈红色。", "A burette clamped on an iron stand holds hydrochloric acid of known concentration (the acid is colourless; it is drawn pale blue only so that its level shows). In the conical flask below is the sodium hydroxide solution to be measured, red with two drops of phenolphthalein."),
                props = listOf(stand(), LabProp("flask", RING_X, 0f, FLASK, glass = true)),
                start = burette(0.9f) + inFlask(PINK),
                steps =
                    listOf(
                        LabStep(
                            L10n("打开活塞，边滴边摇锥形瓶", "Open the tap and swirl the flask as the acid runs in"),
                            L10n("酸滴进去的地方红色一下子褪掉，一摇又变红：瓶里的碱还没有被中和完。HCl + NaOH = NaCl + H₂O。", "Where the acid lands the red vanishes for an instant and returns on swirling: the alkali in the flask is not yet all neutralised. HCl + NaOH = NaCl + H₂O."),
                            burette(0.6f) + listOf(inFlask(c(0.93f, 0.3f, 0.56f, 0.55f), seconds = 4f), LabEffect.Solid(v(RING_X, 0.2f), Vec3(0.008f, 0.012f, 0.008f), c(0.75f, 0.88f, 1f, 0.8f), round = true, drops = true)),
                        ),
                        LabStep(
                            L10n("快到终点时，一滴一滴地加", "Near the end, add one drop at a time"),
                            L10n("最后一滴加进去，红色刚好褪去，而且半分钟内不再变红：到滴定终点了，酸和碱恰好完全反应。", "With the last drop the red just disappears and does not come back within half a minute: this is the end point, where acid and alkali have exactly reacted."),
                            burette(0.42f) + listOf(inFlask(COLOURLESS, seconds = 3f)),
                        ),
                        LabStep(
                            L10n("读数，计算", "Read the burette and calculate"),
                            L10n("读出用掉的盐酸体积 V(HCl)。恰好中和时 n(HCl) = n(NaOH)，所以 c(NaOH) = c(HCl) × V(HCl) ÷ V(NaOH)。读数时视线要和液面的最低处相平；一般重复滴定 2～3 次取平均值。", "Read off the volume of acid used, V(HCl). At exact neutralisation n(HCl) = n(NaOH), so c(NaOH) = c(HCl) × V(HCl) ÷ V(NaOH). Read with the eye level with the bottom of the meniscus; the titration is usually repeated two or three times and the results averaged."),
                            burette(0.42f) + listOf(inFlask(COLOURLESS)),
                        ),
                    ),
                source = X1_32,
            ),
            // v1.66.0: four tests for organic compounds
            Experiment(
                id = "ethylene_tests",
                name = L10n("乙烯使两种溶液褪色", "Ethylene takes the colour out of two solutions"),
                setup = L10n("烧杯里是紫红色的酸性高锰酸钾溶液，一根玻璃导管伸到液面下。", "A beaker of purple acidified potassium permanganate solution, with a glass tube dipping below the surface."),
                props = listOf(beaker()),
                start = listOf(liquid(PERMANGANATE), gasTube()),
                steps =
                    listOf(
                        LabStep(
                            L10n("通入乙烯", "Bubble in ethylene"),
                            L10n("紫红色很快褪去：乙烯被酸性高锰酸钾氧化了。甲烷通进去不褪色，所以这个现象可以用来区分乙烯和甲烷。", "The purple quickly fades: the permanganate has oxidised the ethylene. Methane leaves the colour as it is, so this tells ethylene from methane."),
                            listOf(liquid(COLOURLESS, seconds = 8f), gasTube(), LabEffect.Bubbles(v(0.05f, 0.08f), LEVEL, 26f, 0.03f)),
                        ),
                        LabStep(
                            L10n("换成溴的四氯化碳溶液", "Change to bromine dissolved in tetrachloromethane"),
                            L10n("溴溶在四氯化碳里，溶液是橙红色的。", "Bromine dissolved in tetrachloromethane makes an orange-red solution."),
                            listOf(liquid(BROMINE_CCL4), gasTube()),
                        ),
                        LabStep(
                            L10n("再通入乙烯", "Bubble in ethylene again"),
                            L10n("橙红色也褪去了。这次是加成反应：双键里的一个键打开，两个碳原子各接上一个溴原子，生成无色的 1,2-二溴乙烷。CH₂=CH₂ + Br₂ → CH₂BrCH₂Br。", "The orange-red fades too. This time it is an addition: one bond of the double bond opens and each carbon takes a bromine atom, giving colourless 1,2-dibromoethane. CH₂=CH₂ + Br₂ → CH₂BrCH₂Br."),
                            listOf(liquid(CCL4, seconds = 8f), gasTube(), LabEffect.Bubbles(v(0.05f, 0.08f), LEVEL, 26f, 0.03f)),
                        ),
                    ),
                reactionId = "c2h4_br2",
                source = S2_72,
            ),
            Experiment(
                id = "silver_mirror",
                name = L10n("银镜反应：用乙醛镀出一面银镜", "The silver mirror: plating silver with acetaldehyde"),
                setup = L10n("洗得很干净的烧杯里是新配的银氨溶液：往硝酸银溶液里滴稀氨水，先出现沉淀，继续滴到沉淀恰好溶解。溶液无色。", "A very clean beaker holds freshly made silver–ammonia solution: dilute ammonia is dropped into silver nitrate solution, a precipitate appears, and the dropping goes on until it has just dissolved. The solution is colourless."),
                props = listOf(beaker()),
                start = listOf(liquid(COLOURLESS)),
                steps =
                    listOf(
                        LabStep(
                            L10n("滴入几滴乙醛，放进热水里温热", "Add a few drops of acetaldehyde and warm in hot water"),
                            L10n("不要摇动。过一会儿，玻璃内壁上镀出一层光亮的银，像镜子一样：这就是银镜。", "It must not be shaken. After a while a bright layer of silver coats the inside of the glass like a mirror: the silver mirror."),
                            listOf(liquid(c(0.8f, 0.82f, 0.86f, 0.96f), seconds = 9f)),
                        ),
                        LabStep(
                            L10n("银是哪里来的", "Where the silver comes from"),
                            L10n("乙醛的醛基 —CHO 有还原性，把银氨溶液里的银离子还原成银，自己被氧化成乙酸（在氨里成了乙酸铵）：CH₃CHO + 2[Ag(NH₃)₂]OH → CH₃COONH₄ + 2Ag↓ + 3NH₃ + H₂O。这个反应用来检验醛基；保温瓶胆上的银也是这样镀上去的，用的是葡萄糖。", "The aldehyde group, –CHO, is a reducing agent: it reduces the silver ions of the solution to silver and is itself oxidised to acetic acid (ammonium acetate, in the ammonia): CH₃CHO + 2[Ag(NH₃)₂]OH → CH₃COONH₄ + 2Ag↓ + 3NH₃ + H₂O. The reaction is a test for the aldehyde group; the silver inside a vacuum flask is plated the same way, with glucose."),
                            listOf(liquid(c(0.8f, 0.82f, 0.86f, 0.96f))),
                        ),
                    ),
                source = X3_33,
            ),
            Experiment(
                id = "cu_oh2_aldehyde",
                name = L10n("新制氢氧化铜和乙醛：砖红色沉淀", "Fresh copper hydroxide and acetaldehyde: a brick-red precipitate"),
                setup = L10n("烧杯里是无色的氢氧化钠溶液。", "A beaker of colourless sodium hydroxide solution."),
                props = listOf(beaker()),
                start = listOf(liquid(COLOURLESS)),
                steps =
                    listOf(
                        LabStep(
                            L10n("滴入几滴硫酸铜溶液", "Add a few drops of copper sulfate solution"),
                            L10n("生成蓝色絮状的氢氧化铜，悬浮在液体里。氢氧化钠要过量，这样的「新制氢氧化铜」才好用。", "Blue flakes of copper hydroxide form and hang in the liquid. The sodium hydroxide must be in excess for this freshly made copper hydroxide to work."),
                            listOf(
                                liquid(c(0.55f, 0.75f, 0.95f, 0.4f), seconds = 5f),
                                LabEffect.Flakes(v(0f, LEVEL - 0.02f), 0.03f, c(0.3f, 0.55f, 0.92f, 0.9f), 22f, 0.13f),
                            ),
                        ),
                        LabStep(
                            L10n("加入乙醛，加热到沸腾", "Add acetaldehyde and heat to boiling"),
                            L10n("蓝色消失，生成砖红色沉淀，是氧化亚铜 Cu₂O。乙醛被氧化成乙酸（在碱里成了乙酸钠）：CH₃CHO + 2Cu(OH)₂ + NaOH → CH₃COONa + Cu₂O↓ + 3H₂O。这也是检验醛基的方法。", "The blue goes and a brick-red precipitate forms: copper(I) oxide, Cu₂O. The acetaldehyde has been oxidised to acetic acid (sodium acetate, in the alkali): CH₃CHO + 2Cu(OH)₂ + NaOH → CH₃COONa + Cu₂O↓ + 3H₂O. This too is a test for the aldehyde group."),
                            listOf(
                                liquid(c(0.93f, 0.9f, 0.86f, 0.3f), seconds = 6f),
                                LabEffect.Flakes(v(0f, LEVEL - 0.02f), 0.03f, c(0.72f, 0.25f, 0.12f, 0.95f), 20f, 0.13f),
                                LabEffect.Solid(v(0f, 0.024f), Vec3(0.3f, 0.038f, 0.3f), c(0.7f, 0.24f, 0.12f), round = true),
                                LabEffect.Bubbles(v(0f, 0.03f), LEVEL, 8f, 0.12f),
                            ),
                        ),
                    ),
                source = X3_33,
            ),
            Experiment(
                id = "phenol_tests",
                name = L10n("苯酚的两个检验：变紫色，出白色沉淀", "Two tests for phenol: a purple colour and a white precipitate"),
                setup = L10n("烧杯里是苯酚的稀溶液，无色。", "A beaker of dilute phenol solution, colourless."),
                props = listOf(beaker()),
                start = listOf(liquid(COLOURLESS)),
                steps =
                    listOf(
                        LabStep(
                            L10n("滴入几滴氯化铁溶液", "Add a few drops of iron(III) chloride solution"),
                            L10n("溶液变成紫色。苯酚遇到 Fe³⁺ 显紫色，这个颜色用来检验苯酚。", "The solution turns purple. Phenol gives a purple colour with Fe³⁺, and the colour is used as a test for phenol."),
                            listOf(liquid(c(0.42f, 0.16f, 0.6f, 0.62f), seconds = 3f)),
                        ),
                        LabStep(
                            L10n("另取一份苯酚稀溶液，滴加饱和溴水", "Take a fresh portion of the phenol solution and add saturated bromine water"),
                            L10n("立刻生成白色沉淀，是 2,4,6-三溴苯酚：C₆H₅OH + 3Br₂ → C₆H₂Br₃OH↓ + 3HBr。苯要有催化剂才能和液溴反应，苯酚却直接和溴水反应，还一下子换上三个溴：羟基使苯环上的氢变得活泼了。", "A white precipitate forms at once: 2,4,6-tribromophenol. C₆H₅OH + 3Br₂ → C₆H₂Br₃OH↓ + 3HBr. Benzene needs a catalyst to react with liquid bromine, yet phenol reacts with bromine water directly and takes three bromine atoms at once: the hydroxyl group has made the hydrogens on the ring more reactive."),
                            listOf(
                                liquid(c(0.95f, 0.96f, 0.97f, 0.34f), seconds = 2f),
                                LabEffect.Flakes(v(0f, LEVEL - 0.02f), 0.03f, c(0.98f, 0.98f, 0.98f, 0.92f), 24f, 0.13f),
                                LabEffect.Solid(v(0f, 0.026f), Vec3(0.3f, 0.042f, 0.3f), c(0.96f, 0.96f, 0.96f), round = true),
                            ),
                        ),
                    ),
                source = X3_32,
            ),
        )

    fun experiment(id: String): Experiment? = ALL.firstOrNull { it.id == id }

    /** Which element cards offer which experiment (v1.12.0): the elements the experiment is really about. */
    val ELEMENTS: Map<String, List<String>> =
        mapOf(
            "flame_test" to listOf("Na", "K", "Li", "Ca", "Sr", "Ba", "Cu"),
            "mg_burn" to listOf("Mg"),
            "fe_o2" to listOf("Fe", "O"),
            "na_water" to listOf("Na"),
            "cu_agno3" to listOf("Cu", "Ag"),
            "cuso4_naoh" to listOf("Cu"),
            "h2o2" to listOf("O"),
            "thermite" to listOf("Al", "Fe"),
            "fe_cuso4" to listOf("Fe", "Cu"),
            "zn_h2so4" to listOf("Zn", "H"),
            "caco3_hcl" to listOf("Ca", "C"),
            "limewater_co2" to listOf("Ca", "C"),
            "s_burn" to listOf("S", "O"),
            "o2_splint" to listOf("O"),
            "candle_co2" to listOf("C"),
            "neutral" to listOf("Na", "Cl"),
            "cu_hno3" to listOf("Cu", "N"),
            "metal_acid" to listOf("Mg", "Zn", "Fe", "Cu", "H"),
            "indicator" to listOf("H"),
            "filter" to listOf("Na", "Cl"),
            "extract" to listOf("I"),
            "solution" to listOf("Na", "Cl"),
            "fountain" to listOf("N"),
            "ammonium" to listOf("N", "Ca"),
            "fecl3_naoh" to listOf("Fe"),
            "feso4_naoh" to listOf("Fe"),
            "agcl_agi" to listOf("Ag", "I"),
            "fe_ions" to listOf("Fe"),
            "so4_test" to listOf("Ba", "S"),
            "cl2_ki" to listOf("Cl", "I"),
            "cl2_nabr" to listOf("Cl", "Br"),
            "al_oh3" to listOf("Al"),
            "cu_nh3" to listOf("Cu", "N"),
            "colloid" to listOf("Fe"),
            "sugar_h2so4" to listOf("S", "C"),
            "galvanic" to listOf("Zn", "Cu"),
            "cucl2_electrolysis" to listOf("Cu", "Cl"),
            "titration" to listOf("H", "Na", "Cl"),
            "ethylene_tests" to listOf("C", "Br", "Mn"),
            "silver_mirror" to listOf("Ag", "C"),
            "cu_oh2_aldehyde" to listOf("Cu", "C"),
            "phenol_tests" to listOf("C", "Br"),
        )

    /** The experiment list on the card, by theme (v1.15.1): nineteen in one flat list was hard to choose from. */
    val GROUPS: List<Pair<L10n, List<String>>> =
        listOf(
            L10n("燃烧和火焰", "Burning and flames") to listOf("flame_test", "o2_splint", "mg_burn", "fe_o2", "s_burn", "candle_co2", "thermite"),
            L10n("金属", "Metals") to listOf("metal_acid", "na_water", "zn_h2so4", "fe_cuso4", "cu_agno3", "cu_hno3"),
            L10n("酸、碱、盐和气体", "Acids, alkalis, salts and gases") to listOf("indicator", "neutral", "cuso4_naoh", "fecl3_naoh", "feso4_naoh", "fe_ions", "al_oh3", "cu_nh3", "agcl_agi", "so4_test", "caco3_hcl", "limewater_co2", "h2o2", "fountain", "ammonium"),
            L10n("卤素之间的置换", "Halogens displacing one another") to listOf("cl2_ki", "cl2_nabr"),
            L10n("胶体和浓硫酸", "A colloid, and concentrated sulfuric acid") to listOf("colloid", "sugar_h2so4"),
            L10n("电池和电解", "Cells and electrolysis") to listOf("galvanic", "cucl2_electrolysis"),
            L10n("有机物的检验", "Tests for organic compounds") to listOf("ethylene_tests", "silver_mirror", "cu_oh2_aldehyde", "phenol_tests"),
            L10n("分离、配制和滴定", "Separating, making up solutions and titrating") to listOf("filter", "extract", "solution", "titration"),
        )

    fun forSymbol(symbol: String): List<Experiment> = ALL.filter { symbol in ELEMENTS[it.id].orEmpty() }

    /** The bench experiment that shows this library reaction, if there is one. */
    fun forReaction(reactionId: String): Experiment? = ALL.firstOrNull { it.reactionId == reactionId }
}
