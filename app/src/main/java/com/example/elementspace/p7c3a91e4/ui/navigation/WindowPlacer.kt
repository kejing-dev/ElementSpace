package com.example.elementspace.p7c3a91e4.ui.navigation

import android.os.Bundle
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import com.pico.spatial.ui.foundation.dsl.ContainerProxy
import com.pico.spatial.ui.foundation.dsl.Placement
import com.pico.spatial.ui.foundation.dsl.PlacementContext
import com.pico.spatial.ui.platform.containers.SpatialNavigator

/**
 * Where each Volume opens (v1.18.2, QA q2-1 / q2-2).
 *
 * The SDK offers two spots only: the system's own (straight ahead, on top of the table window) and
 * "beside another window", which for a Volume this size lands 60 to 80 degrees off to the side, out of
 * sight (v1.18.1 opened everything there and it looked as if nothing had happened).
 *
 * So the Volume just asked for always opens straight ahead, where it is seen. The one that stood there is
 * moved out of its way: closed and opened again beside the table (right, then left, then further out), so
 * no two ever sit in the same spot. Asking for a parked one again brings it back to the front.
 *
 * Every kind of Volume is declared twice in Main.kt: under its own id with no placement (straight ahead)
 * and under [WindowIds.side] with a placement that asks [place].
 */
object WindowPlacer {
    private const val TAG = "ElementSpacePlace"

    private class Window(val id: String, val bundle: Bundle?, var slot: Int, var token: Int = 0, var moving: Boolean = false)

    /** Open Volumes by tag. Slot 0 = straight ahead; 1, 3, 5… = parked to the right; 2, 4, 6… = to the left. */
    private val windows = LinkedHashMap<String, Window>()

    /** The tag each side container id is about to open: the placement callback only knows the id. */
    private val opening = HashMap<String, String>()

    private var lastAnchor: ContainerProxy? = null
    private var tokens = 0

    /**
     * True after the table window was opened again while Volumes were open: the system puts it in front of
     * them, so the one in slot 0 is hidden behind it until it is asked for again (v1.18.3, QA k18).
     */
    private var covered = false

    /** The table window's navigator: a Volume opened through it lands straight ahead of the table. */
    private var tableNavigator: SpatialNavigator? = null

    /** The table window came (navigator) or went (null). */
    @Synchronized
    fun tableWindow(navigator: SpatialNavigator?) {
        tableNavigator = navigator
        covered = navigator != null && windows.isNotEmpty()
    }

    /** True when some Volume stands straight ahead, in front of the table window. */
    @Synchronized
    fun anyFront(): Boolean = !covered && windows.values.any { it.slot == 0 }

    /** Opens (or brings to the front) the Volume [id] / [tag], first moving whatever stands there aside. */
    @Synchronized
    fun open(caller: SpatialNavigator, id: String, tag: String, bundle: Bundle? = null, from: String? = null) {
        // Asked from the card of a parked Volume, the new one opened on top of that Volume, at the side
        // (QA k19): the table window asks instead, so it opens straight ahead like every other.
        val navigator = if (from != null && (windows[from]?.slot ?: 0) > 0) tableNavigator ?: caller else caller
        covered = false
        val current = windows[tag]
        val front = windows.entries.firstOrNull { it.value.slot == 0 && it.key != tag }
        if (current != null && current.slot != 0) {
            // Parked: take it out of its parking place, it comes to the front below.
            runCatching { navigator.closeWindowContainer(WindowIds.side(current.id), tag) }
            current.moving = true
            current.slot = -1
        }
        if (front != null) {
            val parked = front.value
            parked.slot = generateSequence(1) { it + 1 }.first { slot -> windows.values.none { it.slot == slot } }
            parked.moving = true
            opening[WindowIds.side(parked.id)] = front.key
            Log.i(TAG, "park ${front.key} in slot ${parked.slot}")
            runCatching {
                navigator.closeWindowContainer(parked.id, front.key)
                navigator.openWindowContainer(WindowIds.side(parked.id), tag = front.key, bundle = parked.bundle)
            }
        }
        if (current == null) windows[tag] = Window(id, bundle, 0) else current.slot = 0
        Log.i(TAG, "front $tag; open: " + windows.entries.joinToString { "${it.key}=${it.value.slot}" })
        navigator.openWindowContainer(id, tag = tag, bundle = bundle)
    }

    /** The container id [tag] is open under (for closing it). */
    @Synchronized
    fun idOf(id: String, tag: String): String = if ((windows[tag]?.slot ?: 0) == 0) id else WindowIds.side(id)

    /** [tag] is being closed by the app (replaced, or the app is leaving): its place is free at once. */
    @Synchronized
    fun forget(tag: String) {
        windows.remove(tag)
    }

    /** Placement of a parked Volume: beside the table, or beside the one parked nearer on the same side. */
    @Synchronized
    fun place(context: PlacementContext, sideId: String): Placement {
        val slot = opening[sideId]?.let { windows[it]?.slot } ?: 1
        val innerTag = if (slot <= 2) null else windows.entries.firstOrNull { it.value.slot == slot - 2 }?.key
        // The list keeps closed windows too (SDK), so take the newest one that matches.
        val anchor =
            context.containers.lastOrNull { innerTag != null && it.tag == innerTag }
                ?: context.containers.lastOrNull { it.id == WindowIds.MAIN_WINDOW }
                ?: context.containers.lastOrNull()
                ?: lastAnchor
        Log.i(TAG, "place $sideId slot $slot beside ${innerTag ?: "table"} among " + context.containers.joinToString { "${it.id}/${it.tag}" })
        // A window of this app is always in the list (the one asking to open this Volume).
        checkNotNull(anchor) { "no window of this app to open $sideId beside" }
        lastAnchor = anchor
        return if (slot % 2 == 0) Placement.left(anchor) else Placement.right(anchor)
    }

    /** True when [tag] is open and stands straight ahead (not parked). */
    @Synchronized
    fun isFront(tag: String): Boolean = !covered && windows[tag]?.slot == 0

    /** True for a Volume parked on the left: its card goes on its left, away from the table. */
    @Synchronized
    fun onLeft(tag: String): Boolean = (windows[tag]?.slot ?: 0).let { it > 0 && it % 2 == 0 }

    @Synchronized
    private fun enter(tag: String): Int {
        val window = windows.getOrPut(tag) { Window("", null, 0) }
        window.moving = false
        window.token = ++tokens
        return window.token
    }

    /** True when the Volume really went away (closed by the user), false when it was only moved or replaced by a newer copy. */
    @Synchronized
    private fun leave(tag: String, token: Int): Boolean {
        val window = windows[tag] ?: return true
        if (window.moving || window.token != token) return false
        windows.remove(tag)
        return true
    }

    /**
     * Keeps the Volume's place while its content is on screen. [onClosed] runs when the window was really
     * closed, not when it was only moved between the front and a parking place.
     */
    @Composable
    fun Occupy(tag: String, onClosed: () -> Unit = {}) {
        val token = remember(tag) { enter(tag) }
        DisposableEffect(tag) { onDispose { if (leave(tag, token)) onClosed() } }
    }
}
