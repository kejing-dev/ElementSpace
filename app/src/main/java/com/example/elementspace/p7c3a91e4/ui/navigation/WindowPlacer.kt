package com.example.elementspace.p7c3a91e4.ui.navigation

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import com.pico.spatial.ui.foundation.dsl.Placement
import com.pico.spatial.ui.foundation.dsl.PlacementContext

/**
 * Where each Volume opens (v1.18.1, QA q1-1). Without a placement the system puts every Volume on top of
 * the table window and dims the table, so its buttons and the guide bar cannot be seen, and three atoms
 * sit in one spot. The first Volume goes to the right of the table, the second to its left, any further
 * one beyond the one on the right. Sides are freed when a Volume closes; the user can still drag them.
 */
object WindowPlacer {
    private const val TAG = "ElementSpacePlace"

    private enum class Side { RIGHT, LEFT, BEYOND }

    /** "id/tag" of every open Volume and the side it was given. */
    private val sides = LinkedHashMap<String, Side>()

    /** The window each container id is about to open: the placement callback only knows the id. */
    private val opening = HashMap<String, String>()

    /** Call right before opening [id] with [tag]; returns [id] so it can wrap the argument. */
    @Synchronized
    fun claim(id: String, tag: String): String {
        val key = "$id/$tag"
        if (key !in sides) sides[key] = listOf(Side.RIGHT, Side.LEFT).firstOrNull { it !in sides.values } ?: Side.BEYOND
        opening[id] = key
        return id
    }

    @Synchronized
    fun release(id: String, tag: String) {
        sides.remove("$id/$tag")
    }

    @Synchronized
    fun place(context: PlacementContext, id: String): Placement {
        val side = opening[id]?.let { sides[it] } ?: Side.RIGHT
        val table = context.containers.lastOrNull { it.id == WindowIds.MAIN_WINDOW }
        Log.i(TAG, "place $id $side among " + context.containers.joinToString { "${it.id}/${it.tag}" })
        // The table window can be closed while Volumes stay open: stand beside any window that is left.
        val rightKey = sides.entries.firstOrNull { it.value == Side.RIGHT }?.key
        val anchor =
            when (side) {
                Side.RIGHT, Side.LEFT -> table
                Side.BEYOND -> context.containers.lastOrNull { "${it.id}/${it.tag}" == rightKey }
            } ?: table ?: context.containers.lastOrNull() ?: lastAnchor
        // A window of this app is always in the list (the one asking to open this Volume). Should the list ever come
        // back empty, the last window seen is used; the system then falls back to its own spot for a missing anchor.
        checkNotNull(anchor) { "no window of this app to open $id beside" }
        lastAnchor = anchor
        return if (side == Side.LEFT) Placement.left(anchor) else Placement.right(anchor)
    }

    private var lastAnchor: com.pico.spatial.ui.foundation.dsl.ContainerProxy? = null

    /** True for the Volume standing left of the table: its card goes on its outer (left) side, away from the table. */
    @Synchronized
    fun onLeft(id: String, tag: String): Boolean = sides["$id/$tag"] == Side.LEFT

    /** Frees the Volume's side when its content leaves the composition (the window was closed). */
    @Composable
    fun Occupy(id: String, tag: String) {
        DisposableEffect(id, tag) { onDispose { release(id, tag) } }
    }
}
