package com.example.elementspace.p7c3a91e4.platform

import android.graphics.Bitmap
import android.os.SystemClock
import android.util.Log
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.ModelEntity
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.ecs.resource.BlendingMode
import com.pico.spatial.core.ecs.resource.MeshInstancesResource
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.PhysicsMaterialResource
import com.pico.spatial.core.ecs.resource.ShapeResource
import com.pico.spatial.core.ecs.resource.TextureResource
import com.pico.spatial.core.ecs.resource.UnlitMaterial
import com.pico.spatial.core.math.Quat
import com.pico.spatial.core.math.Transform
import com.pico.spatial.core.math.Vector3
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import java.util.concurrent.Executors

/**
 * Debug command "bench" (v1.27.0): how long the SDK calls a scene is built from take, on the main
 * thread and off it, one at a time and several at once. Run it at different frame rates to see which
 * calls wait for the render thread. Nothing it makes is attached to the scene. `adb logcat -s ElementSpaceBench`.
 */
object SceneBench {
    private const val TAG = "ElementSpaceBench"
    private const val N = 16

    private inline fun timed(what: String, count: Int, block: () -> Unit) {
        val start = SystemClock.uptimeMillis()
        block()
        val took = SystemClock.uptimeMillis() - start
        Log.i(TAG, "$what: $took ms for $count (${"%.1f".format(took.toFloat() / count)} ms each)")
    }

    /** Call on the main thread. */
    suspend fun run() {
        Log.i(TAG, "start")
        val made = ArrayList<Entity>()
        timed("main Entity()", N) { repeat(N) { made += Entity() } }
        timed("main transform set", N) { made.forEach { it.components[TransformComponent::class.java]?.setPosition(Vector3(0f, 0f, 0f)) } }
        timed("main addChild", N - 1) { made.drop(1).forEach { made[0].addChild(it) } }
        val plane = withContext(Dispatchers.Default) { MeshResource.createPlane(1f, 1f, 0f) }
        val material = withContext(Dispatchers.Default) { UnlitMaterial.create(BlendingMode.OPAQUE) }
        val models = ArrayList<Entity>()
        timed("main ModelEntity(mesh, material)", N) { repeat(N) { models += ModelEntity(plane, material) } }
        timed("main ShapeResource sphere + toGlobal", 1) { ShapeResource.createSphere(0.5f).also { it.toGlobal() } }
        timed("main PhysicsMaterialResource()", 1) { PhysicsMaterialResource() }
        timed("main UnlitMaterial.create", 4) { repeat(4) { UnlitMaterial.create(BlendingMode.OPAQUE) } }
        // The frame-bound ones, on the main thread, as a scene that builds in one go makes them.
        timed("main MeshResource.createPlane", 4) { repeat(4) { MeshResource.createPlane(1f, 1f, 0f) } }
        val small = List(4) { Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888) }
        timed("main TextureResource(bitmap)", 4) { small.forEach { TextureResource(it) } }
        val identity = Quat.identity()
        fun instances(tag: String) = List(8) { i -> MeshInstancesResource.Instance("${tag}_$i", Transform(Vector3(i * 0.01f, 0f, 0f), identity, Vector3(0.01f))) }
        timed("main MeshInstancesResource.create (8 instances)", N) { repeat(N) { MeshInstancesResource.create("bench_main_$it", instances("m$it")) } }

        val one = Executors.newSingleThreadExecutor().asCoroutineDispatcher()
        val many = Executors.newFixedThreadPool(8).asCoroutineDispatcher()
        val bitmaps = List(N) { Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888) }
        try {
            timed("1 thread UnlitMaterial.create", N) { withContext(one) { repeat(N) { UnlitMaterial.create(BlendingMode.OPAQUE) } } }
            timed("8 threads UnlitMaterial.create", N) { coroutineScope { List(N) { async(many) { UnlitMaterial.create(BlendingMode.OPAQUE) } }.awaitAll() } }
            timed("1 thread MeshResource.createPlane", N) { withContext(one) { repeat(N) { MeshResource.createPlane(1f, 1f, 0f) } } }
            timed("8 threads MeshResource.createPlane", N) { coroutineScope { List(N) { async(many) { MeshResource.createPlane(1f, 1f, 0f) } }.awaitAll() } }
            timed("1 thread TextureResource(bitmap)", N) { withContext(one) { bitmaps.forEach { TextureResource(it) } } }
            timed("8 threads TextureResource(bitmap)", N) { coroutineScope { bitmaps.map { async(many) { TextureResource(it) } }.awaitAll() } }
            timed("1 thread MeshInstancesResource.create (8 instances)", N) { withContext(one) { repeat(N) { MeshInstancesResource.create("bench_one_$it", instances("o$it")) } } }
            timed("8 threads MeshInstancesResource.create (8 instances)", N) { coroutineScope { List(N) { async(many) { MeshInstancesResource.create("bench_many_$it", instances("p$it")) } }.awaitAll() } }
            timed("1 thread material + setBaseColorTexture", 4) {
                withContext(one) { repeat(4) { i -> UnlitMaterial.create(BlendingMode.TRANSPARENT).setBaseColorTexture(TextureResource(bitmaps[i])) } }
            }
        } catch (e: Exception) {
            Log.w(TAG, "stopped: ${e.javaClass.simpleName} ${e.message}")
        } finally {
            one.close()
            many.close()
        }
        runCatching { made[0].destroy(true) }
        models.forEach { runCatching { it.destroy(true) } }
        Log.i(TAG, "done")
    }
}
