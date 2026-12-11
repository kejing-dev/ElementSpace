package com.example.elementspace.p7c3a91e4.ui.molecule.components

import com.example.elementspace.p7c3a91e4.ui.common.SceneBuilds
import com.example.elementspace.p7c3a91e4.ui.common.TOUCH_RADIUS
import androidx.compose.ui.graphics.Color
import com.example.elementspace.p7c3a91e4.domain.model.MolBond
import com.example.elementspace.p7c3a91e4.domain.model.Molecule
import com.example.elementspace.p7c3a91e4.domain.model.Skeleton
import com.example.elementspace.p7c3a91e4.domain.model.Vec3
import com.example.elementspace.p7c3a91e4.ui.molecule.components.BallStick.v3
import com.example.elementspace.p7c3a91e4.ui.theme.ElementColors
import com.pico.spatial.core.ecs.CollisionComponent
import com.example.elementspace.p7c3a91e4.ui.common.SceneLabels
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.InteractableComponent
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.ecs.resource.BlendingMode
import com.pico.spatial.core.ecs.resource.Material
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.PhysicallyBasedMaterial
import com.pico.spatial.core.ecs.resource.PhysicsMaterialResource
import com.pico.spatial.core.ecs.resource.ShapeResource
import com.pico.spatial.core.ecs.resource.UnlitMaterial
import com.pico.spatial.core.math.Color4
import com.pico.spatial.core.math.Vector3
import com.example.elementspace.p7c3a91e4.domain.model.AppLanguage
import com.example.elementspace.p7c3a91e4.domain.usecase.AtomLetter
import com.example.elementspace.p7c3a91e4.domain.usecase.CrowdedCell
import com.example.elementspace.p7c3a91e4.domain.usecase.GroupLabelAnchor
import com.example.elementspace.p7c3a91e4.domain.usecase.MoleculeBuilder
import kotlin.math.max

enum class MoleculeMode { BALL_AND_STICK, SPACE_FILLING }

/** What the molecule Volume draws: one molecule, or two side by side when comparing. */
data class MoleculeSceneSpec(
    val molecules: List<Molecule>,
    val mode: MoleculeMode,
    val showAngles: Boolean,
    val showGroups: Boolean,
    val showLabels: Boolean = true,
    val colors: Map<String, Color>,
    val language: AppLanguage = AppLanguage.ZH,
)

/**
 * Entity tree of the molecule Volume. [root] takes the user's rotation and zoom; the content is
 * rebuilt whenever the spec changes and is scaled so the molecule(s) fill about 70 % of the Volume.
 */
/** The gold halo round a marked atom, in ball radii. GroupLabelAnchor is told the same number (v1.94.0). */
private const val HALO = 1.55f

class MoleculeScene {
    val root: Entity = Entity()

    private var content: Entity? = null
    private var spec: MoleculeSceneSpec? = null

    // Created per rebuild, never kept across rebuilds (see AtomScene for the crash this avoids).
    private var sphereMesh: MeshResource? = null
    private var cylinderMesh: MeshResource? = null

    private fun sphere() = sphereMesh ?: SceneBuilds.stocked(SceneBuilds.SPHERE) { MeshResource.createSphere(1f) }.also { sphereMesh = it }

    private fun cylinder() = cylinderMesh ?: SceneBuilds.stocked(SceneBuilds.CYLINDER) { MeshResource.createCylinder(1f, 1f) }.also { cylinderMesh = it }

    init {
        root.components.set(InteractableComponent())
        root.components.set(
            CollisionComponent(
                // Radius 0.7, not 1: the side card starts 504 dp from the centre of the 1600 dp Volume (x = 0.8 + 24 dp)
                // and a radius-1 sphere (672 dp) sat in front of its left third, so taps there hit the model (v1.4.0 headset).
                collisionShape = listOf(ShapeResource.createSphere(TOUCH_RADIUS).also { it.toGlobal() }),
                physicsMaterial = PhysicsMaterialResource(),
            )
        )
    }

    private val holders = ArrayList<Entity>()
    private val labels = SceneLabels()
    private var rotation = BallStick.axisAngle(0f, 1f, 0f, 0f)

    /** Zoom scales the whole Volume; rotation turns each molecule about its own centre, so a compared pair never swings into each other. */
    fun setPose(radiusMeters: Float, yaw: Float, pitch: Float, zoom: Float) {
        root.components[TransformComponent::class.java]?.setScaleVector(Vector3(radiusMeters * zoom))
        rotation = BallStick.axisAngle(1f, 0f, 0f, pitch) * BallStick.axisAngle(0f, 1f, 0f, yaw)
        holders.forEach { it.components[TransformComponent::class.java]?.setQuaternion(rotation) }
        labels.setRotation(yaw, pitch)
    }

    fun render(newSpec: MoleculeSceneSpec) {
        if (newSpec == spec) return
        val started = android.os.SystemClock.uptimeMillis()
        try {
            rebuild(newSpec)
        } finally {
            val took = android.os.SystemClock.uptimeMillis() - started
            if (took > 100) android.util.Log.i("ElementSpaceMol", "scene ${newSpec.molecules.joinToString { it.id }} built in $took ms on the main thread")
        }
    }

    private fun rebuild(newSpec: MoleculeSceneSpec) {
        spec = newSpec
        android.util.Log.i("ElementSpaceMol", "RENDER ${newSpec.molecules.joinToString { it.id }} ${newSpec.mode} angles=${newSpec.showAngles} groups=${newSpec.showGroups}")
        content?.destroy(true)
        holders.clear()
        labels.reset()
        sphereMesh = null
        cylinderMesh = null
        val next = Entity()
        val placed = layout(newSpec.molecules)
        // Any rotation of a molecule stays inside its own radius, so fit offset + radius.
        val scale = ModelFit.scale(placed)
        next.components[TransformComponent::class.java]?.setScaleVector(Vector3(scale))
        placed.forEachIndexed { index, (molecule, offset) ->
            val holder = molecule(index, molecule, offset, newSpec, scale)
            holder.components[TransformComponent::class.java]?.setQuaternion(rotation)
            holders += holder
            next.addChild(holder)
        }
        root.addChild(next)
        content = next
    }

    fun destroy() {
        root.destroy(true)
    }

    /** Side by side along x with a gap, centred as a pair. */
    private fun layout(molecules: List<Molecule>): List<Pair<Molecule, Vec3>> {
        if (molecules.size < 2) return molecules.map { it to Vec3.ZERO }
        val widths = molecules.map { m -> m.atoms.maxOf { it.position.length() + BallStick.ball(it.symbol) } }
        val gap = 0.6f
        return listOf(molecules[0] to Vec3(-(widths[0] + gap / 2f), 0f, 0f), molecules[1] to Vec3(widths[1] + gap / 2f, 0f, 0f))
    }

    private fun molecule(index: Int, m: Molecule, offset: Vec3, spec: MoleculeSceneSpec, scale: Float): Entity {
        // v1.85.0 (QA round 13): no text in 3D is drawn under the least size, however small the molecule has to be drawn. Ångström here.
        val least = AtomLetter.LEAST / scale
        val angleTags = AngleTags.of(m, least)
        val holder = Entity()
        holder.components[TransformComponent::class.java]?.setPosition(offset.v3())
        val fill = spec.mode == MoleculeMode.SPACE_FILLING
        fun ballOf(symbol: String) = if (fill) BallStick.fill(symbol) else BallStick.ball(symbol) * CrowdedCell.ball(m)
        fun planeOf(symbol: String) = max(ballOf(symbol) * if (fill) 0.6f else 1.15f, least)
        // v1.94.0 (QA q14-3): in a unit cell whose letters are held at the least size, a letter that would lie over the
        // letter of a nearer atom is left out (as the cell is seen when it opens).
        val lettered: Set<Int>? =
            if (spec.showLabels && m.outline.isNotEmpty() && m.atoms.any { planeOf(it.symbol) == least }) {
                val zoomed = scale * CrowdedCell.startZoom(spec.molecules)
                AtomLetter.lettered(m.atoms.map { it.symbol }, m.atoms.map { (GroupLabelAnchor.seen(it.position) + offset) * zoomed }, m.atoms.map { planeOf(it.symbol) * zoomed }, m.atoms.map { ballOf(it.symbol) * zoomed }, m.bonds.map { it.a to it.b }, BallStick.STICK * zoomed)
            } else {
                null
            }
        m.atoms.withIndex().groupBy { it.value.symbol }.forEach { (symbol, atoms) ->
            val radius = ballOf(symbol)
            val color = spec.colors[symbol] ?: Color.Gray
            holder.addChild(BallStick.sphereEntity("atom_${index}_$symbol", sphere(), lit(color), atoms.map { it.value.position }, radius))
            if (spec.showLabels) {
                atoms.filter { lettered == null || it.index in lettered }.forEach {
                    // A gold group halo (radius × 1.55) is transparent and hides anything inside it.
                    val haloed = !fill && spec.showGroups && it.value.group
                    holder.addChild(labels.label(symbol, it.value.position, height = planeOf(symbol), lift = radius * if (haloed) 1.6f else 1.04f))
                }
            }
        }
        // The unit cell of a crystal: thin lines, so the corner atoms read as the corners of a box.
        if (m.outline.isNotEmpty()) holder.addChild(BallStick.stickEntity("cell_$index", cylinder(), lit(ElementColors.CellEdge), m.outline.map { BallStick.Stick(it.first, it.second) }, 0.028f))
        if (fill) return holder

        val gold = ElementColors.ElectronTransferred
        val (groupBonds, plainBonds) = m.bonds.partition { spec.showGroups && m.atoms[it.a].group && m.atoms[it.b].group }
        fun sticks(bonds: List<MolBond>) = bonds.flatMap { BallStick.sticks(m.atoms[it.a].position, m.atoms[it.b].position, it.order) }
        if (plainBonds.isNotEmpty()) holder.addChild(BallStick.stickEntity("bonds_$index", cylinder(), lit(ElementColors.MoleculeBond), sticks(plainBonds), BallStick.STICK))
        if (groupBonds.isNotEmpty()) holder.addChild(BallStick.stickEntity("gbonds_$index", cylinder(), glow(gold), sticks(groupBonds), BallStick.STICK * 1.15f))

        if (m.aromaticRing.isNotEmpty()) {
            val ring = BallStick.ring(m.aromaticRing.map { m.atoms[it].position })
            holder.addChild(BallStick.sphereEntity("ring_$index", sphere(), glow(if (spec.showGroups) gold else ElementColors.MoleculeBond), ring, 0.06f))
        }
        val centre = m.atoms.fold(Vec3.ZERO) { acc, a -> acc + a.position } * (1f / m.atoms.size)
        if (spec.showGroups) {
            val marked = m.atoms.filter { it.group }
            marked.groupBy { it.symbol }.forEach { (symbol, atoms) ->
                holder.addChild(BallStick.sphereEntity("halo_${index}_$symbol", sphere(), halo(gold, 0.28f), atoms.map { it.position }, BallStick.ball(symbol) * HALO))
            }
            // Name the group in 3D, just outside it, so the toggle visibly says what it marks.
            val name = m.group?.get(spec.language)
            // v1.84.0: clear of the other atoms (GroupLabelAnchor); a complex's group is centred on the metal, where the
            // angle label already sits, so it is named under the molecule.
            // v1.85.0 (QA q13-2): and ending short of the side card.
            val tall = GroupLabelAnchor.height(scale)
            val where = name?.let { GroupLabelAnchor.of(m.atoms, GroupLabelAnchor.halfWidth(it, tall), under = m.skeleton == Skeleton.COMPLEX, room = GroupLabelAnchor.room(scale, offset.x), height = tall, roomLeft = GroupLabelAnchor.roomLeft(scale, offset.x), radii = m.atoms.map { BallStick.ball(it.symbol) * if (it.group) HALO else CrowdedCell.ball(m) }, tags = if (spec.showAngles) angleTags.map { it.second } else emptyList()) }
            if (name != null && where != null) {
                holder.addChild(labels.label(name, where, height = tall, lift = 0.55f, style = SceneLabels.Style.TAG))
            }
        }
        if (spec.showAngles) {
            angleTags.forEachIndexed { k, (angle, tag) ->
                holder.addChild(BallStick.sphereEntity("arc_${index}_$k", sphere(), glow(ElementColors.BondAngle), angle.beads, 0.045f))
                // The value sits beyond the middle of the arc, pulled well forward: an arc that points away
                // from the viewer would otherwise put it behind the centre ball.
                holder.addChild(labels.label(angle.label, tag.at, height = tag.height, lift = 2.2f, style = SceneLabels.Style.TAG))
            }
        }
        return holder
    }

    // Materials come from the stock too (v1.18.6): QA round-6 caught the main thread making them when a molecule opened.
    private fun lit(color: Color): Material = SceneBuilds.stocked("molecule/lit/${color.value}") { newLit(color) }

    private fun glow(color: Color): Material = SceneBuilds.stocked("molecule/glow/${color.value}") { newGlow(color) }

    private fun halo(color: Color, alpha: Float): Material = SceneBuilds.stocked("molecule/halo/${color.value}/$alpha") { newHalo(color, alpha) }

    private fun newLit(color: Color): Material =
        PhysicallyBasedMaterial.create().apply {
            setBaseColor(Color4(color.red, color.green, color.blue, 1f))
            setRoughness(0.35f)
            setMetallic(0f)
            setEmissiveColor(Color4(color.red * 0.18f, color.green * 0.18f, color.blue * 0.18f, 1f))
        }

    private fun newGlow(color: Color): Material =
        PhysicallyBasedMaterial.create().apply {
            setBaseColor(Color4(color.red, color.green, color.blue, 1f))
            setRoughness(0.3f)
            setMetallic(0f)
            setEmissiveColor(Color4(color.red * 0.6f, color.green * 0.6f, color.blue * 0.6f, 1f))
        }

    private fun newHalo(color: Color, alpha: Float): Material =
        UnlitMaterial.create(BlendingMode.TRANSPARENT).apply { setBaseColor(Color4(color.red, color.green, color.blue, alpha)) }
}
