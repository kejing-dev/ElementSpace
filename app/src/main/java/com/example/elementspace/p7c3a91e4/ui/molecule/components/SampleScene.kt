package com.example.elementspace.p7c3a91e4.ui.molecule.components

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.min
import com.example.elementspace.p7c3a91e4.ui.common.ModelBox
import com.example.elementspace.p7c3a91e4.ui.common.TOUCH_RADIUS
import com.example.elementspace.p7c3a91e4.ui.common.ThingModels
import com.pico.spatial.core.ecs.CollisionComponent
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.InteractableComponent
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.ecs.resource.PhysicsMaterialResource
import com.pico.spatial.core.ecs.resource.ShapeResource
import com.pico.spatial.core.math.Vector3
import com.pico.spatial.ui.foundation.content.SpatialView
import com.pico.spatial.ui.foundation.gesture.TargetEntity
import com.pico.spatial.ui.foundation.gesture.detectSpatialDragGesture
import com.pico.spatial.ui.foundation.gesture.detectSpatialScaleGesture
import com.pico.spatial.ui.platform.LengthUnit
import com.pico.spatial.ui.platform.LocalPhysicalLengthConverter

/** The model's largest side in scene units (the scene's radius 1 is a little under half the Volume). */
private const val FIT = 1.25f
private const val START_YAW = 0.5f
private const val START_PITCH = 0.25f
private const val RADIANS_PER_PIXEL = 0.006f
private const val MAX_PITCH = 1.4f
private const val MIN_ZOOM = 0.5f
private const val MAX_ZOOM = 1.6f
private const val FOLDER = "compounds"

/**
 * Entity tree for a compound shown as a sample model (v1.70.0): [root] takes the zoom, [holder] the rotation,
 * and the model sits in it centred and scaled from its bounding box. The colours are baked into the GLB.
 */
class SampleScene {
    val root: Entity = Entity()
    private val holder = Entity()
    private var wanted: String? = null
    private var fitted: Entity? = null

    init {
        root.components.set(InteractableComponent())
        root.components.set(
            CollisionComponent(
                collisionShape = listOf(ShapeResource.createSphere(TOUCH_RADIUS).also { it.toGlobal() }),
                physicsMaterial = PhysicsMaterialResource(),
            )
        )
        root.addChild(holder)
    }

    /** Names the model to show next and takes the old one away at once, so a stale model never stands beside a new card. */
    fun want(id: String) {
        if (wanted == id) return
        wanted = id
        fitted?.destroy(true)
        fitted = null
    }

    /** Hands over a fresh copy of the model for [id]; it is dropped if another one has been asked for meanwhile. */
    fun show(id: String, model: Entity, box: ModelBox?) {
        if (id != wanted || fitted != null) {
            model.destroy(true)
            return
        }
        val next = Entity()
        next.components[TransformComponent::class.java]?.setScaleVector(Vector3(FIT / (box?.largest ?: 1f).coerceAtLeast(1e-4f)))
        model.components[TransformComponent::class.java]?.setPosition(Vector3(-(box?.cx ?: 0f), -(box?.cy ?: 0f), -(box?.cz ?: 0f)))
        next.addChild(model)
        holder.addChild(next)
        fitted = next
    }

    fun setPose(radiusMeters: Float, yaw: Float, pitch: Float, zoom: Float) {
        root.components[TransformComponent::class.java]?.setScaleVector(Vector3(radiusMeters * zoom))
        holder.components[TransformComponent::class.java]?.setQuaternion(BallStick.axisAngle(1f, 0f, 0f, pitch) * BallStick.axisAngle(0f, 1f, 0f, yaw))
    }

    fun destroy() {
        root.destroy(true)
    }
}

/** Hosts a sample model with the same drag-to-turn and two-hand zoom as the molecule picture. */
@Composable
fun SampleSceneView(id: String, resetToken: Int, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val converter = LocalPhysicalLengthConverter.current
    val scene = remember { SampleScene() }

    var yaw by remember { mutableFloatStateOf(START_YAW) }
    var pitch by remember { mutableFloatStateOf(START_PITCH) }
    var zoom by remember { mutableFloatStateOf(1f) }

    LaunchedEffect(resetToken) {
        yaw = START_YAW
        pitch = START_PITCH
        zoom = 1f
    }
    LaunchedEffect(id) {
        scene.want(id)
        ThingModels.copy(context, FOLDER, id)?.let { scene.show(id, it, ThingModels.bounds(context, FOLDER, id)) }
    }
    DisposableEffect(scene) { onDispose { scene.destroy() } }

    BoxWithConstraints(modifier = modifier) {
        val radiusMeters = converter.dpToLength(min(maxWidth, maxHeight) * 0.46f, LengthUnit.Meters)
        val currentYaw = yaw
        val currentPitch = pitch
        val currentZoom = zoom

        SpatialView(
            modifier =
                Modifier.fillMaxSize()
                    .pointerInput(Unit) {
                        // gate:allow board-input drag only turns the whole model; nothing in 3D is picked or hit-tested
                        detectSpatialDragGesture(context, targetedToEntity = TargetEntity.any()) {
                            yaw += it.dragAmount.x * RADIANS_PER_PIXEL
                            pitch = (pitch + it.dragAmount.y * RADIANS_PER_PIXEL).coerceIn(-MAX_PITCH, MAX_PITCH)
                        }
                    }
                    .pointerInput(Unit) {
                        detectSpatialScaleGesture(context) {
                            zoom = (zoom * it.scaleValue).coerceIn(MIN_ZOOM, MAX_ZOOM)
                        }
                    },
            update = { _, _ -> scene.setPose(radiusMeters, currentYaw, currentPitch, currentZoom) },
        ) { content, _ ->
            scene.setPose(radiusMeters, currentYaw, currentPitch, currentZoom)
            content.addEntity(scene.root)
        }
    }
}
