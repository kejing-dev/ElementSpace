package com.example.elementspace.p7c3a91e4.ui.common

import android.util.Log
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.ModelComponent
import com.pico.spatial.core.ecs.resource.MeshInstancesResource
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.math.Vector3
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger

/**
 * Makes 3D resources without holding the main thread (v1.18.4, QA q4-1).
 *
 * Creating a mesh, material or texture waits for the render thread, about one frame each. A scene made
 * of a few dozen of them, built in one go on the main thread while the host was busy, kept it blocked
 * for more than five seconds: the system showed "not responding" and hid every window of the app.
 *
 * Entities must be created on the main thread (the SDK throws otherwise), so a scene still builds
 * there, but as a coroutine that goes through [resource] for every mesh, material and texture: the wait
 * happens on a background thread when the SDK allows that, and otherwise the main thread at least goes
 * back to its message queue (input, the next frame) before each one. Scenes also share one material per
 * look, so there are far fewer of them to make.
 */
object SceneBuilds {
    private const val TAG = "ElementSpaceBuild"
    private const val THREADS = 8
    private const val SPARE = 3
    /**
     * Several threads (v1.27.0): a mesh or a texture waits for the next frame on whichever thread asks for it
     * (16 ms each at 60 frames a second, measured with SceneBench), and requests from different threads wait
     * for the same frame. A scene that asks for its resources all at once is therefore ready in a few frames
     * instead of one frame per resource, which is what counts when the frame rate is low.
     */
    private val threads = AtomicInteger(0)
    private val dispatcher =
        Executors.newFixedThreadPool(THREADS) { work -> Thread(work, "scene-build-${threads.incrementAndGet()}").apply { isDaemon = true } }.asCoroutineDispatcher()

    /** Cleared the first time the SDK refuses to make a resource off the main thread. */
    @Volatile
    private var offMain = true

    private val main = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    /** Runs [block] on the main thread as its own job; for work that fills something in a few frames later. */
    fun later(block: suspend () -> Unit) {
        main.launch {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "a deferred resource was not made: ${e.javaClass.simpleName} ${e.message}")
            }
        }
    }

    /**
     * Gives the model [entity] its instances without making the caller wait a frame for them (v1.29.0): the
     * entity is hidden, the instance set is made on a build thread, and the entity shows once it has it. A
     * scene that is built in one go on the main thread (atom, molecule) then holds that thread for a few
     * milliseconds per model instead of a frame per model. If the entity is destroyed meanwhile, the set is dropped.
     */
    fun instances(entity: Entity, name: String, instances: List<MeshInstancesResource.Instance>) {
        entity.enabled = false
        later {
            val made = resource { MeshInstancesResource.create(name, instances) }
            if (!SdkState.alive(entity)) {
                runCatching { made.close() }
                return@later
            }
            entity.components[ModelComponent::class.java]?.meshInstances = made
            entity.enabled = true
        }
    }

    private class Stock(val make: () -> Any) {
        val spare = ArrayDeque<Any>()
        var filling = 0
    }

    /** Main thread only. */
    private val stocks = HashMap<String, Stock>()

    const val SPHERE = "sphere"
    const val HALF_SPHERE = "sphere/0.5"
    const val BOX = "box"
    const val CYLINDER = "cylinder"
    const val PLANE = "plane"

    private fun unitSphere() = MeshResource.createSphere(1f)

    private fun unitBox() = MeshResource.createBox(Vector3(1f, 1f, 1f))

    private fun unitCylinder() = MeshResource.createCylinder(1f, 1f)

    private fun unitPlane() = MeshResource.createPlane(1f, 1f, 0f)

    /**
     * A mesh or texture for a scene that is built in one go on the main thread (v1.18.5). Making one there
     * costs a frame of waiting, so a few of each kind are kept ready, made ahead on the build threads: the
     * caller gets a spare at once and owns it (it is destroyed with the scene; nothing is shared between
     * scenes), and the stock is topped up behind it. Only when the stock is empty is one made on the spot.
     * [key] names the kind; [make] must not depend on the caller. Call on the main thread.
     */
    @Suppress("UNCHECKED_CAST")
    fun <T : Any> stocked(key: String, make: () -> T): T {
        val stock = stocks.getOrPut(key) { Stock(make) }
        val ready = stock.spare.removeFirstOrNull()
        refill(stock)
        return (ready ?: make()) as T
    }

    /** Fills the stock of the meshes every scene uses; called once when the app starts. */
    fun prewarm() {
        listOf(SPHERE to ::unitSphere, BOX to ::unitBox, CYLINDER to ::unitCylinder, PLANE to ::unitPlane).forEach { (key, make) ->
            refill(stocks.getOrPut(key) { Stock(make) })
        }
    }

    private fun refill(stock: Stock) {
        while (stock.spare.size + stock.filling < SPARE) {
            stock.filling++
            later {
                try {
                    stock.spare.addLast(resource(stock.make))
                } finally {
                    stock.filling--
                }
            }
        }
    }

    suspend fun <T> resource(make: () -> T): T {
        if (offMain) {
            try {
                return withContext(dispatcher) { make() }
            } catch (e: CancellationException) {
                throw e
            } catch (e: IllegalStateException) {
                offMain = false
                Log.w(TAG, "resources cannot be made off the main thread, yielding instead: ${e.message}")
            }
        }
        yield()
        return make()
    }
}
