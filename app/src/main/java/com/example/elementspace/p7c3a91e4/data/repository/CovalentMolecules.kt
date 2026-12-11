package com.example.elementspace.p7c3a91e4.data.repository

import com.example.elementspace.p7c3a91e4.domain.model.L10n
import com.example.elementspace.p7c3a91e4.domain.model.Molecule
import com.example.elementspace.p7c3a91e4.domain.model.Skeleton
import com.example.elementspace.p7c3a91e4.domain.model.Vec3
import com.example.elementspace.p7c3a91e4.domain.usecase.MoleculeBuilder
import com.example.elementspace.p7c3a91e4.domain.usecase.MoleculeBuilder.Companion.cross
import com.example.elementspace.p7c3a91e4.domain.usecase.MoleculeBuilder.Companion.norm
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * More covalent molecules of 碰一碰 (v1.73.0): the molecular compounds that had no model yet. Unlike
 * [InorganicMolecules] a molecule here may have two different bonds between the same two elements (the
 * terminal and the bridging B–H of diborane), so [REFERENCE] keeps a list of lengths per pair and every
 * labelled angle. Each number in a card's text is the one the model is built with.
 *
 * Shapes: VSEPR (Gillespie & Hargittai) and Greenwood & Earnshaw; numbers: the reference in each entry.
 * AGENTS.md (v1.73.0) says where each number was read.
 */
object CovalentMolecules {
    /** The bond lengths of the model (Å) by element pair, and the labelled angles (degrees) in the order they are drawn. */
    data class Reference(val lengths: Map<String, List<Float>>, val angles: List<Float>)

    private val S_VSEPR = L10n("价层电子对互斥模型：Gillespie & Hargittai, The VSEPR Model of Molecular Geometry (1991)", "VSEPR: Gillespie & Hargittai, The VSEPR Model of Molecular Geometry (1991)")
    private val S_GREENWOOD = L10n("Greenwood & Earnshaw《元素化学》第 2 版（1997）", "Greenwood & Earnshaw, Chemistry of the Elements, 2nd ed. (1997)")
    private val S_CRC = L10n("键长、键角：CRC Handbook of Chemistry and Physics「气相分子的键长和键角」", "Bond lengths and angles: CRC Handbook of Chemistry and Physics, \"Bond Lengths and Angles in Gas-Phase Molecules\"")

    private fun data(reference: String) = L10n("键长、键角：$reference", "Bond lengths and angles: $reference")

    private fun src(vararg parts: L10n) = L10n(parts.joinToString("；") { it.zh }, parts.joinToString("; ") { it.en })

    private fun rad(degrees: Float) = degrees * PI.toFloat() / 180f

    private fun label(degrees: Float): String = if (degrees % 1f == 0f) "${degrees.toInt()}°" else "$degrees°"

    private fun two(x: Float) = String.format(Locale.US, "%.2f", x)

    private val UP = Vec3(0f, 1f, 0f)

    private fun diatomic(a: String, b: String, length: Float) =
        MoleculeBuilder().apply {
            val i = atom(a, Vec3.ZERO)
            branch(i, b, Vec3(1f, 0f, 0f), length)
        }.centred()

    /** X–A–X at [degrees]; 180° gives a straight molecule along x. */
    private fun bent(centre: String, ligand: String, length: Float, degrees: Float, order: Int = 1) =
        MoleculeBuilder().apply {
            val c = atom(centre, Vec3.ZERO)
            val half = rad(degrees) / 2f
            val a = branch(c, ligand, Vec3(-sin(half), -cos(half), 0f), length, order)
            val b = branch(c, ligand, Vec3(sin(half), -cos(half), 0f), length, order)
            angle(c, a, b, label(degrees))
        }.centred()

    /** Directions of three bonds [degrees] apart, all leaning down from the +y axis. */
    /** A T: one bond down the stem, and two arms each [degrees] from it (v1.93.0, BrF₃). */
    private fun tShape(centre: String, ligand: String, stem: Float, arms: Float, degrees: Float) =
        MoleculeBuilder().apply {
            val c = atom(centre, Vec3.ZERO)
            val s = branch(c, ligand, Vec3(0f, -1f, 0f), stem)
            val a = branch(c, ligand, Vec3(sin(rad(degrees)), -cos(rad(degrees)), 0f), arms)
            branch(c, ligand, Vec3(-sin(rad(degrees)), -cos(rad(degrees)), 0f), arms)
            angle(c, s, a, label(degrees))
        }.centred()

    /** Three ligands 120° apart in a plane (v1.96.0, BBr₃). */
    private fun trigonalPlanar(centre: String, ligand: String, length: Float) =
        MoleculeBuilder().apply {
            val c = atom(centre, Vec3.ZERO)
            val l = (0 until 3).map { k -> branch(c, ligand, Vec3(sin(k * rad(120f)), cos(k * rad(120f)), 0f), length) }
            angle(c, l[0], l[1], "120°")
        }

    private fun tripod(degrees: Float): List<Vec3> {
        // Three bonds at polar angle t from the axis are a apart when cos a = (3 cos² t − 1) / 2.
        val cosT = sqrt((2f * cos(rad(degrees)) + 1f) / 3f)
        val sinT = sqrt(1f - cosT * cosT)
        return (0 until 3).map { k -> Vec3(sinT * cos(k * rad(120f)), -cosT, sinT * sin(k * rad(120f))) }
    }

    /** Three ligands [degrees] apart below the central atom; the lone pair sits on top. */
    private fun pyramidal(centre: String, ligand: String, length: Float, degrees: Float, order: Int = 1) =
        MoleculeBuilder().apply {
            val c = atom(centre, Vec3.ZERO)
            val l = tripod(degrees).map { branch(c, ligand, it, length, order) }
            angle(c, l[0], l[1], label(degrees))
        }.centred()

    /** AX₃Y: [top] straight up, three [ligand] atoms [degrees] apart below. Returns the builder; the top atom is index 1. */
    private fun capped(centre: String, top: String, topLength: Float, topOrder: Int, ligand: String, length: Float, degrees: Float, order: Int = 1) =
        MoleculeBuilder().apply {
            val c = atom(centre, Vec3.ZERO)
            branch(c, top, UP, topLength, topOrder)
            val l = tripod(degrees).map { branch(c, ligand, it, length, order) }
            angle(c, l[0], l[1], label(degrees))
        }

    private fun tetrahedral(centre: String, ligand: String, length: Float) =
        MoleculeBuilder().apply {
            val c = atom(centre, Vec3.ZERO)
            val l = MoleculeBuilder.TETRAHEDRAL.map { branch(c, ligand, it, length) }
            angle(c, l[0], l[1], "109°28′")
        }

    private fun octahedral(centre: String, ligand: String, length: Float) =
        MoleculeBuilder().apply {
            val c = atom(centre, Vec3.ZERO)
            val l = listOf(Vec3(1f, 0f, 0f), Vec3(0f, 1f, 0f), Vec3(-1f, 0f, 0f), Vec3(0f, -1f, 0f), Vec3(0f, 0f, 1f), Vec3(0f, 0f, -1f)).map { branch(c, ligand, it, length) }
            angle(c, l[0], l[1], "90°")
        }

    /** H–C≡N in a line. */
    private fun hydrogenCyanide(ch: Float, cn: Float) =
        MoleculeBuilder().apply {
            val c = atom("C", Vec3.ZERO)
            val h = branch(c, "H", Vec3(-1f, 0f, 0f), ch)
            val n = branch(c, "N", Vec3(1f, 0f, 0f), cn, order = 3)
            angle(c, h, n, "180°")
        }.centred()

    /** Flat Y=AX₂: [top] up, the two [ligand] atoms [degrees] apart below. */
    private fun planar(centre: String, top: String, topLength: Float, ligand: String, length: Float, degrees: Float) =
        MoleculeBuilder().apply {
            val c = atom(centre, Vec3.ZERO)
            branch(c, top, UP, topLength, order = 2)
            val half = rad(degrees) / 2f
            val a = branch(c, ligand, Vec3(-sin(half), -cos(half), 0f), length)
            val b = branch(c, ligand, Vec3(sin(half), -cos(half), 0f), length)
            angle(c, a, b, label(degrees))
        }.centred()

    /** Thionyl chloride: S on top of a low pyramid; the two Cl are [clSCl] apart and each [oSCl] from O. */
    private fun thionyl(so: Float, sCl: Float, clSCl: Float, oSCl: Float) =
        MoleculeBuilder().apply {
            val s = atom("S", Vec3.ZERO)
            // The mirror plane is z = 0 and holds S and O; the Cl atoms sit at ±z. In that plane the Cl pair
            // projects to a vector of length cos(ClSCl / 2), at the angle [between] from the S=O bond.
            val reach = cos(rad(clSCl) / 2f)
            val between = kotlin.math.acos(cos(rad(oSCl)) / reach)
            val o = branch(s, "O", Vec3(-sin(between / 2f), -cos(between / 2f), 0f), so, order = 2)
            val side = sin(rad(clSCl) / 2f)
            val a = branch(s, "Cl", Vec3(sin(between / 2f) * reach, -cos(between / 2f) * reach, side), sCl)
            val b = branch(s, "Cl", Vec3(sin(between / 2f) * reach, -cos(between / 2f) * reach, -side), sCl)
            angle(s, a, b, label(clSCl))
            angle(s, o, a, label(oSCl))
        }.centred()

    /** CCl₂F₂: the two F in one plane, the two Cl in the plane at right angles to it. */
    private fun freon(cf: Float, cCl: Float, fCF: Float, clCCl: Float) =
        MoleculeBuilder().apply {
            val c = atom("C", Vec3.ZERO)
            val f = listOf(-1f, 1f).map { branch(c, "F", Vec3(it * sin(rad(fCF) / 2f), cos(rad(fCF) / 2f), 0f), cf) }
            val cl = listOf(-1f, 1f).map { branch(c, "Cl", Vec3(0f, -cos(rad(clCCl) / 2f), it * sin(rad(clCCl) / 2f)), cCl) }
            angle(c, f[0], f[1], label(fCF))
            angle(c, cl[0], cl[1], label(clCCl))
        }.centred()

    /** Two bonds from an atom, each [toAxis] from the unit vector [axis] and [apart] from each other, their bisector leaning towards [lean]. */
    private fun pair(axis: Vec3, lean: Vec3, toAxis: Float, apart: Float): List<Vec3> {
        val side = norm(cross(axis, lean))
        val out = norm(cross(side, axis))
        // cos(apart) = cos² b + sin² b · cos(2d), d the half-angle between the two bonds seen along the axis.
        val cb = cos(rad(toAxis))
        val sb = sin(rad(toAxis))
        val d = kotlin.math.acos(((cos(rad(apart)) - cb * cb) / (sb * sb)).coerceIn(-1f, 1f)) / 2f
        return listOf(1f, -1f).map { axis * cb + (out * cos(d) + side * (it * sin(d))) * sb }
    }

    /** Hydrazine in its gauche form: the two NH₂ groups twisted [twist] apart about the N–N bond. */
    private fun hydrazine(nn: Float, nh: Float, nnh: Float, hnh: Float, twist: Float) =
        MoleculeBuilder().apply {
            val n1 = atom("N", Vec3.ZERO)
            val n2 = branch(n1, "N", Vec3(1f, 0f, 0f), nn)
            val t = rad(twist) / 2f
            val h = pair(Vec3(1f, 0f, 0f), Vec3(0f, -cos(t), sin(t)), nnh, hnh).map { branch(n1, "H", it, nh) }
            pair(Vec3(-1f, 0f, 0f), Vec3(0f, -cos(t), -sin(t)), nnh, hnh).forEach { branch(n2, "H", it, nh) }
            angle(n1, h[0], h[1], label(hnh))
            angle(n1, n2, h[0], label(nnh))
        }.centred()

    /**
     * M₂X₆ with two bridges (diborane, Al₂Cl₆): the two [centre] atoms on x, the two bridging atoms on y between
     * them, the four terminal atoms in the xz plane. [bridgeAngle] is bridge–centre–bridge.
     */
    private fun bridged(centre: String, terminal: String, bridge: String, terminalLength: Float, bridgeLength: Float, terminalAngle: Float, bridgeAngle: Float) =
        MoleculeBuilder().apply {
            val x = bridgeLength * cos(rad(bridgeAngle) / 2f)
            val y = bridgeLength * sin(rad(bridgeAngle) / 2f)
            val m = listOf(-1f, 1f).map { atom(centre, Vec3(it * x, 0f, 0f)) }
            val b = listOf(1f, -1f).map { atom(bridge, Vec3(0f, it * y, 0f)) }
            for (i in m) for (j in b) bond(i, j)
            val half = rad(terminalAngle) / 2f
            val t = listOf(-1f, 1f).flatMap { s -> listOf(1f, -1f).map { branch(m[if (s < 0f) 0 else 1], terminal, Vec3(s * cos(half), 0f, it * sin(half)), terminalLength) } }
            angle(m[0], t[0], t[1], label(terminalAngle))
            angle(m[1], b[0], b[1], label(bridgeAngle))
        }

    /** P₄O₁₀: P on the corners of a tetrahedron, an O bridging each of its six edges, one more O on each P pointing out. */
    private fun phosphorusPentoxide(bridge: Float, terminal: Float, pOP: Float) =
        MoleculeBuilder().apply {
            val corners = listOf(Vec3(1f, 1f, 1f), Vec3(1f, -1f, -1f), Vec3(-1f, 1f, -1f), Vec3(-1f, -1f, 1f))
            // Two P are 2·bridge·sin(POP / 2) apart, which is 2√2·s for corners at s·(±1, ±1, ±1).
            val s = bridge * sin(rad(pOP) / 2f) / sqrt(2f)
            // A bridge O at (d, 0, 0) is [bridge] from the corners (s, s, s) and (s, −s, −s).
            val d = s + sqrt(bridge * bridge - 2f * s * s)
            val ps = corners.map { atom("P", it * s) }
            corners.forEachIndexed { k, corner -> branch(ps[k], "O", corner, terminal, order = 2) }
            val bridges = ArrayList<Int>()
            for (i in 0 until 4) for (j in i + 1 until 4) {
                val o = atom("O", norm(corners[i] + corners[j]) * d)
                bond(ps[i], o)
                bond(ps[j], o)
                bridges += o
            }
            angle(bridges[0], ps[0], ps[1], label(pOP))
        }

    /** O₃Cl–O–ClO₃: the bridge O on top, three more O round each Cl, tetrahedral. */
    private fun dichlorineHeptoxide(bridge: Float, terminal: Float, clOCl: Float) =
        MoleculeBuilder().apply {
            val o = atom("O", Vec3.ZERO)
            val half = rad(clOCl) / 2f
            val cl = listOf(-1f, 1f).map { branch(o, "Cl", Vec3(it * sin(half), -cos(half), 0f), bridge) }
            cl.forEachIndexed { k, i -> tetraAround(i, o, phase = if (k == 0) 0f else PI.toFloat() / 3f).forEach { branch(i, "O", it, terminal, order = 2) } }
            angle(o, cl[0], cl[1], label(clOCl))
        }.centred()

    /**
     * O₂N–O–NO₂ with a two-fold axis through the bridge O: each NO₂ is flat with its N and the bridge O, and turned
     * [twist] about its N–O bond out of the N–O–N plane, both the same way round.
     */
    private fun dinitrogenPentoxide(bridge: Float, terminal: Float, nON: Float, oNO: Float, twist: Float) =
        MoleculeBuilder().apply {
            val o = atom("O", Vec3.ZERO)
            val half = rad(nON) / 2f
            // From N, a terminal O is this far round from the bridge O.
            val out = rad(180f - oNO / 2f)
            val n = ArrayList<Int>()
            val ends = ArrayList<Int>()
            for (side in listOf(1f, -1f)) {
                val toN = Vec3(side * sin(half), -cos(half), 0f)
                val i = branch(o, "N", toN, bridge)
                // Square to the N–O bond: in the N–O–N plane, then leaning out of it. The half-turn about y takes one side to the other.
                val lean = Vec3(side * cos(half), sin(half), 0f) * cos(rad(twist)) + Vec3(0f, 0f, side) * sin(rad(twist))
                for (s in listOf(1f, -1f)) ends += branch(i, "O", toN * -cos(out) + lean * (s * sin(out)), terminal, order = 2)
                n += i
            }
            angle(o, n[0], n[1], label(nON))
            angle(n[0], ends[0], ends[1], label(oNO))
        }.centred()

    /** Perchloric acid: three Cl=O [degrees] apart and the Cl–OH on top, its H turned [clOH] from the Cl–O bond. */
    private fun perchloricAcid(short: Float, long: Float, oh: Float, degrees: Float, clOH: Float) =
        capped("Cl", "O", long, 1, "O", short, degrees, order = 2).apply {
            branch(1, "H", Vec3(-sin(rad(clOH)), -cos(rad(clOH)), 0f), oh)
        }.centred()

    /** trans-HONO, flat: H and the far O on opposite sides of the N–O bond. */
    private fun nitrousAcid(double: Float, single: Float, oh: Float, oNO: Float, nOH: Float) =
        MoleculeBuilder().apply {
            val n = atom("N", Vec3.ZERO)
            val o1 = branch(n, "O", Vec3(cos(rad(oNO)), sin(rad(oNO)), 0f), double, order = 2)
            val o2 = branch(n, "O", Vec3(1f, 0f, 0f), single)
            // From O2 the N lies along −x; H is [nOH] from that, on the side away from O1.
            val h = branch(o2, "H", Vec3(-cos(rad(nOH)), -sin(rad(nOH)), 0f), oh)
            angle(n, o1, o2, label(oNO))
            angle(o2, n, h, label(nOH))
        }.centred()

    /** B(OH)₃, flat, the three O–H all turned the same way round. [bOH] is not a measured angle that was read: it is drawn, not labelled. */
    private fun boricAcid(bo: Float, oh: Float, bOH: Float) =
        MoleculeBuilder().apply {
            val b = atom("B", Vec3.ZERO)
            val o = (0 until 3).map { k -> branch(b, "O", Vec3(sin(k * rad(120f)), cos(k * rad(120f)), 0f), bo) }
            o.mapIndexed { k, i ->
                    val out = Vec3(sin(k * rad(120f)), cos(k * rad(120f)), 0f)
                    val across = Vec3(cos(k * rad(120f)), -sin(k * rad(120f)), 0f)
                    branch(i, "H", out * -cos(rad(bOH)) + across * sin(rad(bOH)), oh)
                }
            angle(b, o[0], o[1], "120°")
        }

    private class Entry(val molecule: Molecule, val reference: Reference)

    private fun entry(
        id: String, name: L10n, formula: String, structural: String, builder: MoleculeBuilder,
        geometry: L10n, property: L10n, lengths: Map<String, List<Float>>, angles: List<Float>, source: L10n,
    ) = Entry(
        Molecule(
            id = id, name = name, formula = formula, condensed = formula, structural = structural, skeleton = Skeleton.INORGANIC,
            atoms = builder.atoms.toList(), bonds = builder.bonds.toList(), angles = builder.angles.toList(),
            geometry = geometry, group = null, property = property, source = source,
        ),
        Reference(lengths, angles),
    )

    private val D_AL2CL6 = data("Hellwege (ed.), Landolt-Börnstein II/7 (1976)")
    private val D_B2H6 = data("Gurvich et al., Thermodynamic Properties of Individual Substances (1989)")
    private val D_CCL2F2 = data("Takeo & Matsumura, Bull. Chem. Soc. Jpn. 50, 636 (1977)")
    private val D_N2O5 = data("McClelland, Richardson & Hedberg, Helv. Chim. Acta 84, 1612 (2001)")
    private val D_CL2O7 = data("Holleman & Wiberg, Inorganic Chemistry (2001), p. 464")
    private val D_CLO2 = data("Kuchitsu (ed.), Landolt-Börnstein II/21 (1992)")
    private val D_COCL2 = data("Kuchitsu (ed.), Structure of Free Polyatomic Molecules: Basic Data (1998)")
    private val D_HCLO4 = data("Casper, Mack, Müller, Willner & Oberhammer, J. Phys. Chem. 98, 8339 (1994)")
    private val D_HCN = data("Herzberg, Electronic Spectra and Electronic Structure of Polyatomic Molecules (1966)")
    private val D_HGCL2 = data("Kashiwabara, Konaka & Kimura, Bull. Chem. Soc. Jpn. 46, 410 (1973)")
    private val D_HNO2 = data("J. Chem. Soc., Faraday Trans. 2 68, 548 (1972)")
    private val D_ICL = data("NIST Chemistry WebBook (via NIST CCCBDB)")
    private val D_KRF2 = data("Murchison et al., J. Am. Chem. Soc. 90, 5690 (1968)")
    private val D_N2H4 = data("Kohata, Fukuyama & Kuchitsu (1982)")
    private val D_NCL3 = data("Cazzoli, Favero & Dal Borgo, J. Mol. Spectrosc. 50, 82 (1974)")
    private val D_P4O10 = data("Beagley, Cruickshank, Hewitt & Haaland, Trans. Faraday Soc. 63, 836 (1967)")
    private val D_POCL3 = data("Hellwege (ed.), Landolt-Börnstein II/7 (1976)")
    private val D_SIHCL3 = data("Takeo & Matsumura, Bull. Chem. Soc. Jpn. 50, 1633 (1977)")
    private val D_SNCL4 = data("Fujii & Kimura, Bull. Chem. Soc. Jpn. 43, 1933 (1970)")
    private val D_SOCL2 = data("Hellwege (ed.), Landolt-Börnstein II/7 (1976)")
    private val D_TICL4 = data("Morino & Uehara, J. Chem. Phys. (1966), doi:10.1063/1.1727535")
    private val D_UF6 = data("Kimura, Schomaker, Smith & Weinstock, J. Chem. Phys. 48, 4001 (1968)")
    private val D_XEO3 = data("Templeton, Zalkin, Forrester & Williamson, J. Am. Chem. Soc. 85, 817 (1963)")

    // v1.93.0: what the four molecules are comes from the OpenStax section; the numbers from the two NIST databases, as read on 2026-12-11.
    private val S_OPENSTAX_HALOGENS = L10n("OpenStax《Chemistry 2e》第 18.11 节「Occurrence, Preparation, and Properties of Halogens」", "OpenStax, Chemistry 2e, §18.11 (Occurrence, Preparation, and Properties of Halogens)")
    private val D_BRCL = data("NIST Chemistry WebBook, Constants of Diatomic Molecules (Huber & Herzberg)")
    private val D_CCCBDB = data("NIST CCCBDB, experimental geometry")

    // v1.96.0: what the four molecules are comes from the OpenStax sections; the numbers from NIST CCCBDB, as read on 2026-12-11.
    private val S_OPENSTAX_METALLOIDS = L10n("OpenStax《Chemistry 2e》第 18.3 节「Structure and General Properties of the Metalloids」", "OpenStax, Chemistry 2e, §18.3 (Structure and General Properties of the Metalloids)")
    private val S_OPENSTAX_NONMETALS = L10n("OpenStax《Chemistry 2e》第 18.4 节「Structure and General Properties of the Nonmetals」", "OpenStax, Chemistry 2e, §18.4 (Structure and General Properties of the Nonmetals)")

    private val ENTRIES: List<Entry> =
        listOf(
            run {
                val r = 2.136f
                entry(
                    "brcl", L10n("氯化溴", "Bromine monochloride"), "BrCl", "Br — Cl", diatomic("Br", "Cl", r),
                    L10n("Br—Cl 单键，键长 ${two(r)} Å。", "A Br–Cl single bond, ${two(r)} Å."),
                    L10n("溴和氯反应得到的卤素互化物，气体。", "The interhalogen that comes from the reaction of bromine and chlorine; a gas."),
                    mapOf("Br-Cl" to listOf(r)), emptyList(), src(S_OPENSTAX_HALOGENS, D_BRCL),
                )
            },
            run {
                val r = 2.469f
                entry(
                    "ibr", L10n("溴化碘", "Iodine monobromide"), "IBr", "I — Br", diatomic("I", "Br", r),
                    L10n("I—Br 单键，键长 ${two(r)} Å。", "An I–Br single bond, ${two(r)} Å."),
                    L10n("碘和溴反应得到的卤素互化物，固体。", "The interhalogen that comes from the reaction of iodine and bromine; a solid."),
                    mapOf("Br-I" to listOf(r)), emptyList(), src(S_OPENSTAX_HALOGENS, D_CCCBDB),
                )
            },
            run {
                val stem = 1.721f
                val arms = 1.810f
                val degrees = 86.21f
                entry(
                    "brf3", L10n("三氟化溴", "Bromine trifluoride"), "BrF3", "F — Br — F\n    |\n    F", tShape("Br", "F", stem, arms, degrees),
                    L10n("T 形：轴上的 Br—F 键长 ${two(stem)} Å，另外两个 Br—F 键长 ${two(arms)} Å，各和它成 ${label(degrees)} 角。", "T-shaped: the Br–F bond on the axis is ${two(stem)} Å, the other two are ${two(arms)} Å, each at ${label(degrees)} to it."),
                    L10n("卤素互化物：一个较重的卤素原子以单键连着奇数个较轻的卤素原子。液体，由溴和氟反应得到。", "An interhalogen: one atom of the heavier halogen joined by single bonds to an odd number of atoms of the lighter one. A liquid, made by the reaction of bromine and fluorine."),
                    mapOf("Br-F" to listOf(stem, arms)), listOf(degrees), src(S_OPENSTAX_HALOGENS, D_CCCBDB),
                )
            },
            run {
                val r = 2.013f
                val degrees = 102.71f
                entry(
                    "scl2", L10n("二氯化硫", "Sulfur dichloride"), "SCl2", "Cl — S — Cl", bent("S", "Cl", r, degrees),
                    L10n("V 形，Cl—S—Cl 键角 ${label(degrees)}，S—Cl 键长 ${two(r)} Å。", "Bent, Cl–S–Cl ${label(degrees)}, S–Cl ${two(r)} Å."),
                    L10n("氯气和硫反应的产物。换成过量的氟气，硫被氧化到最高价，生成 SF₆。", "What chlorine gives with sulfur. Excess fluorine instead takes sulfur to its highest state and gives SF₆."),
                    mapOf("Cl-S" to listOf(r)), listOf(degrees), src(S_OPENSTAX_HALOGENS, D_CCCBDB),
                )
            },
            run {
                val r = 1.893f
                entry(
                    "bbr3", L10n("三溴化硼", "Boron tribromide"), "BBr3", "     Br\n     |\nBr — B — Br", trigonalPlanar("B", "Br", r),
                    L10n("平面三角形，键角 120°，B—Br 键长 ${two(r)} Å；硼是 sp² 杂化。", "Trigonal planar, bond angle 120°, B–Br ${two(r)} Å; boron is sp² hybridised."),
                    L10n("液体，可以由硼和溴直接反应制得；分子没有极性。遇水容易水解，生成硼酸和氢溴酸。", "A liquid that can be made by direct reaction of boron and bromine; the molecule is nonpolar. It hydrolyses readily in water to boric acid and hydrobromic acid."),
                    mapOf("B-Br" to listOf(r)), listOf(120f), src(S_OPENSTAX_METALLOIDS, D_CCCBDB),
                )
            },
            run {
                val r = 2.183f
                entry(
                    "sibr4", L10n("四溴化硅", "Silicon tetrabromide"), "SiBr4", "     Br\n     |\nBr — Si — Br\n     |\n     Br", tetrahedral("Si", "Br", r),
                    L10n("正四面体，键角 109°28′，Si—Br 键长 ${two(r)} Å。", "Tetrahedral, bond angle 109°28′, Si–Br ${two(r)} Å."),
                    L10n("硅在高温下和卤素反应，生成易挥发的四卤化物。除四氟化硅外，硅的卤化物对水极其敏感。", "Silicon reacts with the halogens at high temperatures to volatile tetrahalides. Except for the tetrafluoride, silicon halides are extremely sensitive to water."),
                    mapOf("Br-Si" to listOf(r)), listOf(109.47f), src(S_OPENSTAX_METALLOIDS, D_CCCBDB),
                )
            },
            run {
                val r = 2.432f
                entry(
                    "sii4", L10n("四碘化硅", "Silicon tetraiodide"), "SiI4", "    I\n    |\nI — Si — I\n    |\n    I", tetrahedral("Si", "I", r),
                    L10n("正四面体，键角 109°28′，Si—I 键长 ${two(r)} Å。", "Tetrahedral, bond angle 109°28′, Si–I ${two(r)} Å."),
                    L10n("硅在高温下和卤素反应，生成易挥发的四卤化物。除四氟化硅外，硅的卤化物对水极其敏感。", "Silicon reacts with the halogens at high temperatures to volatile tetrahalides. Except for the tetrafluoride, silicon halides are extremely sensitive to water."),
                    mapOf("I-Si" to listOf(r)), listOf(109.47f), src(S_OPENSTAX_METALLOIDS, D_CCCBDB),
                )
            },
            run {
                val r = 2.324f
                val degrees = 99.8f
                entry(
                    "asbr3", L10n("三溴化砷", "Arsenic tribromide"), "AsBr3", "     Br\n     |\nBr — As — Br", pyramidal("As", "Br", r, degrees),
                    L10n("三角锥形，Br—As—Br 键角 ${label(degrees)}，As—Br 键长 ${two(r)} Å。", "Trigonal pyramidal, Br–As–Br ${label(degrees)}, As–Br ${two(r)} Å."),
                    L10n("固体；砷和液溴化合的产物，砷从 0 价变成 +3 价。", "A solid; what arsenic and liquid bromine combine to, arsenic going from 0 to +3."),
                    mapOf("As-Br" to listOf(r)), listOf(degrees), src(S_OPENSTAX_NONMETALS, D_CCCBDB),
                )
            },
            run {
                val r = 2.321f
                entry(
                    "icl", L10n("一氯化碘", "Iodine monochloride"), "ICl", "I — Cl", diatomic("I", "Cl", r),
                    L10n("I—Cl 单键，键长 ${two(r)} Å；共用电子对偏向电负性更大的 Cl。", "An I–Cl single bond, ${two(r)} Å; the shared pair lies closer to the more electronegative Cl."),
                    L10n("两种卤素直接化合成的「卤素互化物」。I—Cl 键有极性（I 带部分正电），所以它比碘单质更容易加到碳碳双键上：测油脂碘值用的就是这个反应。", "An interhalogen, made by two halogens combining directly. The I–Cl bond is polar (I slightly positive), so it adds to carbon–carbon double bonds more readily than iodine itself: the reaction behind the iodine value of fats."),
                    mapOf("Cl-I" to listOf(r)), emptyList(), src(S_GREENWOOD, D_ICL),
                )
            },
            run {
                val r = 1.875f
                entry(
                    "krf2", L10n("二氟化氪", "Krypton difluoride"), "KrF2", "F — Kr — F", bent("Kr", "F", r, 180f),
                    L10n("直线形，键角 180°，Kr—F 键长 ${two(r)} Å。Kr 周围有 5 对价层电子：3 对孤电子对在中间一圈，2 个 F 在两端。", "Linear, bond angle 180°, Kr–F ${two(r)} Å. Kr has five valence pairs: three lone pairs round the middle and the two F at the ends."),
                    L10n("形状和二氟化氙一样，但 Kr—F 键弱得多，室温下就慢慢分解。氪的化合物很少，几乎都是从它出发制得的。", "The same shape as xenon difluoride, but the Kr–F bond is much weaker and it slowly decomposes at room temperature. Krypton has few compounds, and nearly all are made from this one."),
                    mapOf("F-Kr" to listOf(r)), listOf(180f), src(S_VSEPR, D_KRF2),
                )
            },
            run {
                val r = 2.252f
                entry(
                    "hgcl2", L10n("氯化汞", "Mercury(II) chloride"), "HgCl2", "Cl — Hg — Cl", bent("Hg", "Cl", r, 180f),
                    L10n("直线形，键角 180°，Hg—Cl 键长 ${two(r)} Å（气态分子）。", "Linear, bond angle 180°, Hg–Cl ${two(r)} Å (the gas-phase molecule)."),
                    L10n("固体里也是一个个这样的直线形分子，不是离子晶格，所以它熔点低、容易升华：「升汞」的名字由此而来。", "The solid is also made of these linear molecules, not an ionic lattice, so it melts low and sublimes easily: hence the old name corrosive sublimate."),
                    mapOf("Cl-Hg" to listOf(r)), listOf(180f), src(S_GREENWOOD, D_HGCL2),
                )
            },
            run {
                val r = 1.470f
                val a = 117.4f
                entry(
                    "clo2", L10n("二氧化氯", "Chlorine dioxide"), "ClO2", "O = Cl = O", bent("Cl", "O", r, a, order = 2),
                    L10n("V 形，键角 ${label(a)}，Cl—O 键长 ${two(r)} Å。", "Bent, bond angle ${label(a)}, Cl–O ${two(r)} Å."),
                    L10n("分子里一共有 19 个价电子，是奇数：总有一个电子不成对，二氧化氯是少见的能稳定存在的自由基。图上的双键只是一种写法。", "The molecule has 19 valence electrons, an odd number, so one electron is always unpaired: chlorine dioxide is one of the few radicals that are stable. The double bonds in the picture are only a way of writing it."),
                    mapOf("Cl-O" to listOf(r)), listOf(a), src(S_VSEPR, D_CLO2),
                )
            },
            run {
                val r = 1.754f
                val a = 107.8f
                entry(
                    "ncl3", L10n("三氯化氮", "Nitrogen trichloride"), "NCl3", "     Cl\n     |\nCl — N — Cl", pyramidal("N", "Cl", r, a),
                    L10n("三角锥形，和氨相似：N 在锥顶，上面有一对孤电子对。键角 ${label(a)}，N—Cl 键长 ${two(r)} Å。", "A trigonal pyramid like ammonia: N at the apex with a lone pair above it. Bond angle ${label(a)}, N–Cl ${two(r)} Å."),
                    L10n("N—Cl 键很弱，而分解生成的 N₂ 里的三键极牢，所以分解时放出大量的热：它一受震动就爆炸。", "The N–Cl bond is weak while the triple bond of the N₂ it breaks down to is extremely strong, so its decomposition gives out a great deal of heat: it explodes at a slight shock."),
                    mapOf("Cl-N" to listOf(r)), listOf(a), src(S_VSEPR, D_NCL3),
                )
            },
            run {
                val r = 1.76f
                val a = 103f
                entry(
                    "xeo3", L10n("三氧化氙", "Xenon trioxide"), "XeO3", "    O\n    ‖\nO = Xe = O", pyramidal("Xe", "O", r, a, order = 2),
                    L10n("三角锥形：Xe 在锥顶，上面还有一对孤电子对。键角约 ${label(a)}，Xe—O 键长约 ${two(r)} Å（在晶体里测得）。", "A trigonal pyramid: Xe at the apex with a lone pair above it. Bond angle about ${label(a)}, Xe–O about ${two(r)} Å (measured in the crystal)."),
                    L10n("生成它要吸收能量，它分解成氙气和氧气时就把这些能量放出来，所以干燥的三氧化氙极易爆炸。", "Energy has to be put in to form it, and that energy is released when it breaks down into xenon and oxygen, so dry xenon trioxide explodes very easily."),
                    mapOf("O-Xe" to listOf(r)), listOf(a), src(S_VSEPR, D_XEO3),
                )
            },
            run {
                val r = 2.281f
                entry(
                    "sncl4", L10n("四氯化锡", "Tin(IV) chloride"), "SnCl4", "     Cl\n     |\nCl — Sn — Cl\n     |\n     Cl", tetrahedral("Sn", "Cl", r),
                    L10n("正四面体，键角 109°28′，Sn—Cl 键长 ${two(r)} Å。", "Tetrahedral, bond angle 109°28′, Sn–Cl ${two(r)} Å."),
                    L10n("和 CCl₄、SiCl₄ 一样是正四面体的共价分子，分子之间作用力弱，所以常温下是液体，不是盐那样的晶体。遇潮湿空气水解，冒白烟。", "A tetrahedral covalent molecule like CCl₄ and SiCl₄; the forces between molecules are weak, so it is a liquid at room temperature, not a salt-like crystal. It hydrolyses in moist air and fumes."),
                    mapOf("Cl-Sn" to listOf(r)), listOf(109.47f), src(S_VSEPR, D_SNCL4),
                )
            },
            run {
                val r = 2.170f
                entry(
                    "ticl4", L10n("四氯化钛", "Titanium tetrachloride"), "TiCl4", "     Cl\n     |\nCl — Ti — Cl\n     |\n     Cl", tetrahedral("Ti", "Cl", r),
                    L10n("正四面体，键角 109°28′，Ti—Cl 键长 ${two(r)} Å。", "Tetrahedral, bond angle 109°28′, Ti–Cl ${two(r)} Å."),
                    L10n("虽然是金属的氯化物，却是共价分子，常温下是液体。遇水立刻水解成二氧化钛和氯化氢，白烟就是这么来的。", "Although it is the chloride of a metal it is a covalent molecule and a liquid at room temperature. Water hydrolyses it at once to titanium dioxide and hydrogen chloride, which is where the white fumes come from."),
                    mapOf("Cl-Ti" to listOf(r)), listOf(109.47f), src(S_VSEPR, D_TICL4),
                )
            },
            run {
                val r = 1.996f
                entry(
                    "uf6", L10n("六氟化铀", "Uranium hexafluoride"), "UF6", "UF6", octahedral("U", "F", r),
                    L10n("正八面体，键角 90°，U—F 键长 ${two(r)} Å。", "Octahedral, bond angle 90°, U–F ${two(r)} Å."),
                    L10n("6 个 F 把 U 包在里面，分子之间只有微弱的作用力，所以这么重的化合物反而容易变成气体。氟只有 ¹⁹F 一种稳定同位素，分子的质量差只来自铀：这正是用它分离铀同位素的原因。", "Six F atoms wrap the U, leaving only weak forces between molecules, so this very heavy compound turns to gas easily. Fluorine has a single stable isotope, ¹⁹F, so molecules differ in mass only through their uranium: the reason it is used to separate uranium isotopes."),
                    mapOf("F-U" to listOf(r)), listOf(90f), src(S_VSEPR, D_UF6),
                )
            },
            run {
                val ch = 1.064f
                val cn = 1.156f
                entry(
                    "hcn", L10n("氰化氢", "Hydrogen cyanide"), "HCN", "H — C ≡ N", hydrogenCyanide(ch, cn),
                    L10n("直线形，键角 180°。C—H 键长 ${two(ch)} Å，C≡N 三键 ${two(cn)} Å。", "Linear, bond angle 180°. C–H ${two(ch)} Å, the C≡N triple bond ${two(cn)} Å."),
                    L10n("C≡N 和氮气的 N≡N 电子数相同。氰化氢极易挥发、剧毒；水溶液叫氢氰酸，是很弱的酸。", "C≡N has the same number of electrons as the N≡N of nitrogen. Hydrogen cyanide evaporates very easily and is extremely toxic; its solution, hydrocyanic acid, is a very weak acid."),
                    mapOf("C-H" to listOf(ch), "C-N" to listOf(cn)), listOf(180f), src(S_VSEPR, D_HCN),
                )
            },
            run {
                val co = 1.177f
                val cCl = 1.737f
                val a = 111.9f
                entry(
                    "phosgene", L10n("光气（碳酰氯）", "Phosgene"), "COCl2", "     O\n     ‖\nCl — C — Cl", planar("C", "O", co, "Cl", cCl, a),
                    L10n("平面三角形：4 个原子在同一平面。C=O 键长 ${two(co)} Å，C—Cl ${two(cCl)} Å，Cl—C—Cl ${label(a)}（两个 Cl 被 C=O 双键挤得靠近了一些，小于 120°）。", "Trigonal planar: all four atoms in one plane. C=O ${two(co)} Å, C–Cl ${two(cCl)} Å, Cl–C–Cl ${label(a)} (the C=O double bond pushes the two Cl closer together than 120°)."),
                    L10n("剧毒气体，第一次世界大战中被用作毒气；今天是生产聚碳酸酯等塑料的重要原料。", "A very toxic gas, used as a weapon in the First World War; today an important feedstock for polycarbonate and other plastics."),
                    mapOf("C-O" to listOf(co), "C-Cl" to listOf(cCl)), listOf(a), src(S_VSEPR, D_COCL2),
                )
            },
            run {
                val so = 1.443f
                val sCl = 2.076f
                val a = 96.1f
                val b = 106.3f
                entry(
                    "socl2", L10n("氯化亚砜", "Thionyl chloride"), "SOCl2", "     O\n     ‖\nCl — S — Cl", thionyl(so, sCl, a, b),
                    L10n("三角锥形：S 在锥顶，上面还有一对孤电子对。S=O 键长 ${two(so)} Å，S—Cl ${two(sCl)} Å；Cl—S—Cl ${label(a)}，O—S—Cl ${label(b)}。", "A trigonal pyramid: S at the apex with a lone pair above it. S=O ${two(so)} Å, S–Cl ${two(sCl)} Å; Cl–S–Cl ${label(a)}, O–S–Cl ${label(b)}."),
                    L10n("无色发烟液体。有机合成里用它把羧酸变成酰氯、把醇变成氯代烃：另外两种产物 SO₂ 和 HCl 都是气体，自己跑掉，产物容易提纯。", "A colourless fuming liquid. In organic synthesis it turns carboxylic acids into acyl chlorides and alcohols into chloroalkanes: the two other products, SO₂ and HCl, are gases and leave by themselves, so the product is easy to purify."),
                    mapOf("O-S" to listOf(so), "Cl-S" to listOf(sCl)), listOf(a, b), src(S_VSEPR, D_SOCL2),
                )
            },
            run {
                val po = 1.455f
                val pCl = 1.989f
                val a = 103.7f
                entry(
                    "pocl3", L10n("三氯氧磷", "Phosphoryl chloride"), "POCl3", "     O\n     ‖\nCl — P — Cl\n     |\n     Cl", capped("P", "O", po, 2, "Cl", pCl, a).centred(),
                    L10n("四面体形：P=O 在上，3 个 Cl 在下。P=O 键长 ${two(po)} Å，P—Cl ${two(pCl)} Å，Cl—P—Cl ${label(a)}。", "Tetrahedral: P=O on top and three Cl below. P=O ${two(po)} Å, P–Cl ${two(pCl)} Å, Cl–P–Cl ${label(a)}."),
                    L10n("相当于三氯化磷的孤电子对上接了一个氧。无色发烟液体，遇水水解成磷酸和氯化氢。", "Phosphorus trichloride with an oxygen on its lone pair. A colourless fuming liquid that water hydrolyses to phosphoric acid and hydrogen chloride."),
                    mapOf("O-P" to listOf(po), "Cl-P" to listOf(pCl)), listOf(a), src(S_VSEPR, D_POCL3),
                )
            },
            run {
                val siH = 1.464f
                val siCl = 2.020f
                val a = 109.4f
                entry(
                    "sihcl3", L10n("三氯氢硅", "Trichlorosilane"), "SiHCl3", "     H\n     |\nCl — Si — Cl\n     |\n     Cl", capped("Si", "H", siH, 1, "Cl", siCl, a).centred(),
                    L10n("四面体形：H 在上，3 个 Cl 在下。Si—H 键长 ${two(siH)} Å，Si—Cl ${two(siCl)} Å，Cl—Si—Cl ${label(a)}。", "Tetrahedral: H on top and three Cl below. Si–H ${two(siH)} Å, Si–Cl ${two(siCl)} Å, Cl–Si–Cl ${label(a)}."),
                    L10n("提纯硅的关键中间体：粗硅和氯化氢反应得到它，它是沸点很低的液体，可以用蒸馏反复提纯，再用氢气还原成高纯硅。", "The key intermediate in purifying silicon: crude silicon and hydrogen chloride give it, a low-boiling liquid that can be distilled again and again, and hydrogen then reduces it to high-purity silicon."),
                    mapOf("H-Si" to listOf(siH), "Cl-Si" to listOf(siCl)), listOf(a), src(S_VSEPR, D_SIHCL3),
                )
            },
            run {
                val cf = 1.345f
                val cCl = 1.744f
                val f = 106.2f
                val c = 112.6f
                entry(
                    "ccl2f2", L10n("二氯二氟甲烷", "Dichlorodifluoromethane"), "CCl2F2", "     F\n     |\nCl — C — Cl\n     |\n     F", freon(cf, cCl, f, c),
                    L10n("四面体形，但不是正四面体：C—F 键长 ${two(cf)} Å，C—Cl ${two(cCl)} Å；F—C—F ${label(f)}，Cl—C—Cl ${label(c)}。", "Tetrahedral but not regular: C–F ${two(cf)} Å, C–Cl ${two(cCl)} Å; F–C–F ${label(f)}, Cl–C–Cl ${label(c)}."),
                    L10n("氟利昂-12。很不活泼、无毒、容易液化，曾是最常用的制冷剂。正因为不活泼，它能一直升到平流层，在那里被紫外线打下氯原子，破坏臭氧。", "Freon-12. Unreactive, non-toxic and easily liquefied, it was once the commonest refrigerant. Being so unreactive it survives to reach the stratosphere, where ultraviolet light knocks off chlorine atoms that destroy ozone."),
                    mapOf("C-F" to listOf(cf), "C-Cl" to listOf(cCl)), listOf(f, c), src(S_VSEPR, D_CCL2F2),
                )
            },
            run {
                val nn = 1.447f
                val nh = 1.015f
                val nnh = 109f
                val hnh = 107f
                val twist = 91f
                entry(
                    "n2h4", L10n("肼", "Hydrazine"), "N2H4", "H        H\n  \\      /\n   N — N\n  /      \\\nH        H", hydrazine(nn, nh, nnh, hnh, twist),
                    L10n("两个 NH₂ 靠 N—N 单键相连，每个 N 都是三角锥形，上面有一对孤电子对。N—N 键长 ${two(nn)} Å，N—H ${two(nh)} Å；H—N—H ${label(hnh)}，N—N—H 平均约 ${label(nnh)}（每个 N 上的两个 H 不完全一样：106° 和 112°）。两个 NH₂ 互相扭开约 ${label(twist)}（邻位交叉式）。", "Two NH₂ groups joined by an N–N single bond; each N is pyramidal with a lone pair. N–N ${two(nn)} Å, N–H ${two(nh)} Å; H–N–H ${label(hnh)}, N–N–H about ${label(nnh)} on average (the two H on each N are not quite alike: 106° and 112°). The two NH₂ groups are twisted about ${label(twist)} from each other (the gauche form)."),
                    L10n("两个 N 上的孤电子对互相排斥，N—N 键比较弱。肼燃烧生成氮气和水，放热很多。", "The lone pairs on the two N atoms repel each other and the N–N bond is rather weak. Hydrazine burns to nitrogen and water with much heat."),
                    mapOf("N-N" to listOf(nn), "H-N" to listOf(nh)), listOf(hnh, nnh), src(S_VSEPR, D_N2H4),
                )
            },
            run {
                val t = 1.200f
                val b = 1.320f
                val ta = 121f
                val ba = 96.2f
                entry(
                    "b2h6", L10n("乙硼烷", "Diborane"), "B2H6", "H      H      H\n  \\  /   \\  /\n   B       B\n  /  \\   /  \\\nH      H      H", bridged("B", "H", "H", t, b, ta, ba),
                    L10n("两个 B 和 4 个端基 H 在同一平面，2 个桥 H 一个在平面上方、一个在下方。端基 B—H 键长 ${two(t)} Å，桥上的 B—H 更长（${two(b)} Å）；端基 H—B—H ${label(ta)}，桥上的 H—B—H ${label(ba)}。", "The two B and the four terminal H lie in one plane, with one bridging H above it and one below. Terminal B–H ${two(t)} Å, the bridge B–H longer (${two(b)} Å); terminal H–B–H ${label(ta)}, bridge H–B–H ${label(ba)}."),
                    L10n("整个分子只有 12 个价电子，不够画 8 根普通的共价键：每个 B—H—B 桥只用一对电子，由三个原子共用（三中心两电子键）。", "The whole molecule has only 12 valence electrons, too few for eight ordinary bonds: each B–H–B bridge uses a single pair shared by three atoms (a three-centre two-electron bond)."),
                    mapOf("B-H" to listOf(t, b)), listOf(ta, ba), src(S_GREENWOOD, D_B2H6),
                )
            },
            run {
                val b = 1.604f
                val t = 1.429f
                val pop = 123.5f
                entry(
                    "p4o10", L10n("五氧化二磷（P₄O₁₀）", "Phosphorus pentoxide (P₄O₁₀)"), "P4O10", "P4O10", phosphorusPentoxide(b, t, pop),
                    L10n("笼形分子：4 个 P 在四面体的 4 个顶点，6 条棱上各插进一个 O（P—O ${two(b)} Å，P—O—P ${label(pop)}），每个 P 再向外连一个 O（P=O ${two(t)} Å）。", "A cage: four P at the corners of a tetrahedron, an O inserted in each of the six edges (P–O ${two(b)} Å, P–O–P ${label(pop)}) and one more O pointing out from each P (P=O ${two(t)} Å)."),
                    L10n("分子式是 P₄O₁₀，P₂O₅ 只是最简式。4 个 P 的排法和白磷 P₄ 一样：磷燃烧时，氧原子插进了 P₄ 的每一条 P—P 键。", "The molecular formula is P₄O₁₀; P₂O₅ is only the simplest ratio. The four P are arranged as in white phosphorus, P₄: when phosphorus burns, an oxygen atom goes into every P–P bond of P₄."),
                    mapOf("O-P" to listOf(b, t)), listOf(pop), src(S_GREENWOOD, D_P4O10),
                )
            },
            run {
                val b = 1.709f
                val t = 1.405f
                val a = 118.6f
                entry(
                    "cl2o7", L10n("七氧化二氯", "Dichlorine heptoxide"), "Cl2O7", "O3Cl — O — ClO3", dichlorineHeptoxide(b, t, a),
                    L10n("两个 ClO₄ 四面体共用一个氧原子。中间的 Cl—O 键长 ${two(b)} Å，其余 6 个 Cl—O 短得多（${two(t)} Å）；Cl—O—Cl ${label(a)}。", "Two ClO₄ tetrahedra sharing one oxygen atom. The middle Cl–O bonds are ${two(b)} Å and the other six much shorter (${two(t)} Å); Cl–O–Cl ${label(a)}."),
                    L10n("两分子高氯酸脱去一分子水就得到它。无色油状液体，受撞击会爆炸。", "Two molecules of perchloric acid less one of water. A colourless oily liquid that explodes on impact."),
                    mapOf("Cl-O" to listOf(b, t)), listOf(a), src(S_GREENWOOD, D_CL2O7),
                )
            },
            run {
                val t = 2.04f
                val b = 2.24f
                val ta = 122f
                val ba = 87f
                entry(
                    "al2cl6", L10n("氯化铝（气态的 Al₂Cl₆）", "Aluminium chloride (Al₂Cl₆ in the gas)"), "Al2Cl6", "Cl      Cl      Cl\n  \\   /    \\   /\n   Al        Al\n  /   \\    /   \\\nCl      Cl      Cl", bridged("Al", "Cl", "Cl", t, b, ta, ba),
                    L10n("两个 AlCl₄ 四面体共用一条棱：2 个 Cl 架在两个 Al 之间。端基 Al—Cl 键长约 ${two(t)} Å，桥上的 Al—Cl 更长（约 ${two(b)} Å）；端基 Cl—Al—Cl 约 ${label(ta)}，桥上的 Cl—Al—Cl 约 ${label(ba)}。", "Two AlCl₄ tetrahedra sharing an edge: two Cl bridge the two Al. Terminal Al–Cl about ${two(t)} Å, the bridge Al–Cl longer (about ${two(b)} Å); terminal Cl–Al–Cl about ${label(ta)}, bridge Cl–Al–Cl about ${label(ba)}."),
                    L10n("AlCl₃ 里的 Al 周围只有 6 个电子；每个 Al 接受旁边一个 Cl 的孤电子对，凑成 8 个，两个分子就结合成了 Al₂Cl₆。这是气态和熔融态的样子；固体氯化铝是层状结构，每个 Al 周围有 6 个 Cl。", "The Al of AlCl₃ has only six electrons round it; each Al accepts a lone pair from a Cl of its neighbour to make eight, and the two molecules join as Al₂Cl₆. This is the gas and the melt; solid aluminium chloride is a layer structure with six Cl round each Al."),
                    mapOf("Al-Cl" to listOf(t, b)), listOf(ta, ba), src(S_GREENWOOD, D_AL2CL6),
                )
            },
            run {
                val short = 1.408f
                val long = 1.641f
                val oh = 0.98f
                val a = 114.8f
                val clOH = 105f
                entry(
                    "hclo4", L10n("高氯酸", "Perchloric acid"), "HClO4", "      O\n      ‖\nO = Cl — O — H\n      ‖\n      O", perchloricAcid(short, long, oh, a, clOH),
                    L10n("Cl 在中心，4 个 O 围成四面体。3 个不带氢的 Cl=O 键长约 ${two(short)} Å，带氢的 Cl—OH 长得多（${two(long)} Å）；O=Cl=O 约 ${label(a)}，O—H 约 ${two(oh)} Å。", "Cl at the centre with four O in a tetrahedron round it. The three Cl=O without hydrogen are about ${two(short)} Å and the Cl–OH much longer (${two(long)} Å); O=Cl=O about ${label(a)}, O–H about ${two(oh)} Å."),
                    L10n("一元强酸，常见含氧酸里最强的一个：不带氢的氧有 3 个，把电子从 O—H 上拉走，H⁺ 最容易离开。", "A strong monoprotic acid, the strongest of the common oxoacids: three oxygens without hydrogen pull electrons away from the O–H, so H⁺ leaves most easily."),
                    mapOf("Cl-O" to listOf(short, long), "H-O" to listOf(oh)), listOf(a), src(S_GREENWOOD, D_HCLO4),
                )
            },
            run {
                val d = 1.169f
                val s = 1.442f
                val oh = 0.959f
                val ono = 110.6f
                val noh = 102.1f
                entry(
                    "hno2", L10n("亚硝酸", "Nitrous acid"), "HNO2", "H — O — N = O", nitrousAcid(d, s, oh, ono, noh),
                    L10n("平面分子（反式）：H—O—N=O 的 4 个原子在同一平面，H 和末端的 O 分在 N—O 键的两侧。N=O 键长 ${two(d)} Å，N—O ${two(s)} Å，O—H ${two(oh)} Å；O—N—O ${label(ono)}，N—O—H ${label(noh)}。", "A planar molecule (the trans form): the four atoms of H–O–N=O lie in one plane, with H and the end O on opposite sides of the N–O bond. N=O ${two(d)} Å, N–O ${two(s)} Å, O–H ${two(oh)} Å; O–N–O ${label(ono)}, N–O–H ${label(noh)}."),
                    L10n("N 上还有一对孤电子对，所以 O—N—O 是弯的。亚硝酸里氮显 +3 价，既能被氧化也能被还原；不带氢的氧只有 1 个，是弱酸。", "N keeps a lone pair, which is why O–N–O is bent. Nitrogen is in the +3 state here and can be both oxidised and reduced; with only one oxygen free of hydrogen it is a weak acid."),
                    mapOf("N-O" to listOf(d, s), "H-O" to listOf(oh)), listOf(ono, noh), src(S_GREENWOOD, D_HNO2),
                )
            },
            run {
                val bo = 1.36f
                val oh = 0.97f
                val boh = 114f
                entry(
                    "h3bo3", L10n("硼酸", "Boric acid"), "H3BO3", "B(OH)3", boricAcid(bo, oh, boh),
                    L10n("平面分子：B 在中心，3 个 O 互成 120°，3 个 H 也在同一平面。B—O 键长 ${two(bo)} Å，O—H 约 ${two(oh)} Å（晶体里测得）。", "A planar molecule: B at the centre, three O at 120° to each other and the three H in the same plane. B–O ${two(bo)} Å, O–H about ${two(oh)} Å (measured in the crystal)."),
                    L10n("晶体里这些平面分子靠氢键连成一层一层，层和层之间容易滑动，所以硼酸是滑腻的片状晶体。它是一元弱酸，而且不是自己给出 H⁺：B 缺电子，从水里接过一个 OH⁻，把 H⁺ 留在水里。", "In the crystal these flat molecules are linked by hydrogen bonds into sheets that slide over each other easily, which makes boric acid a slippery, flaky solid. It is a weak monoprotic acid, and it does not give up its own H⁺: the electron-poor B takes an OH⁻ from water and leaves the H⁺ behind."),
                    mapOf("B-O" to listOf(bo), "H-O" to listOf(oh)), listOf(120f), S_GREENWOOD,
                )
            },
            run {
                val b = 1.505f
                val t = 1.188f
                val non = 112.3f
                val ono = 134.2f
                entry(
                    "n2o5", L10n("五氧化二氮（气态分子）", "Dinitrogen pentoxide (the gas molecule)"), "N2O5", "O2N — O — NO2", dinitrogenPentoxide(b, t, non, ono, 33.7f),
                    L10n("两个 NO₂ 通过一个氧原子连起来。中间的 N—O 键长 ${two(b)} Å，比两端的 4 个 N—O（${two(t)} Å）长得多；N—O—N ${label(non)}，每个 NO₂ 里 O—N—O ${label(ono)}。分子不是平的：两个 NO₂ 各绕中间的 N—O 键转了约 34°。", "Two NO₂ groups joined through one oxygen atom. The middle N–O bonds are ${two(b)} Å, much longer than the four at the ends (${two(t)} Å); N–O–N ${label(non)}, and O–N–O in each NO₂ ${label(ono)}. The molecule is not flat: each NO₂ is turned about 34° round its middle N–O bond."),
                    L10n("这是气态的五氧化二氮。固态时它是离子晶体，由 NO₂⁺ 和 NO₃⁻ 构成。两分子硝酸脱去一分子水就得到它。", "This is dinitrogen pentoxide as a gas. As a solid it is an ionic crystal of NO₂⁺ and NO₃⁻. Two molecules of nitric acid less one of water give it."),
                    mapOf("N-O" to listOf(b, t)), listOf(non, ono), src(S_GREENWOOD, D_N2O5),
                )
            },
        )

    val ALL: List<Molecule> = ENTRIES.map { it.molecule }

    /** The numbers each model was built from, by molecule id (for the tests). */
    val REFERENCE: Map<String, Reference> = ENTRIES.associate { it.molecule.id to it.reference }
}
