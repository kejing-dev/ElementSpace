package com.example.elementspace.p7c3a91e4.ui.navigation

import android.os.Bundle
import android.os.Handler
import android.os.Looper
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

    /** How long after the new Volume is on screen the one behind it is moved aside; and after that one is up, the new one asked for again. */
    private const val HAND_OVER_SETTLE_MS = 400L

    /** The one behind is moved aside after this long even if the new one never said it was up. */
    private const val HAND_OVER_LIMIT_MS = 4000L

    private class Window(val id: String, val bundle: Bundle?, var slot: Int, var token: Int = 0, var moving: Boolean = false, var asked: Int = 0)

    /** Open Volumes by tag. Slot 0 = straight ahead; 1, 3, 5… = parked to the right; 2, 4, 6… = to the left. */
    private val windows = LinkedHashMap<String, Window>()

    /** The tag each side container id is about to open: the placement callback only knows the id. */
    private val opening = HashMap<String, String>()

    private var lastAnchor: ContainerProxy? = null

    private class HandOver(val newTag: String, val parkedTag: String, val parked: Window)

    /** The Volume still in front although a new one has been asked for; it moves aside when that one is up. */
    private var handOver: HandOver? = null

    /** Parked tag to front tag: when the parked copy is up, the front one is asked for again. */
    private var refocus: Pair<String, String>? = null

    /** The tag parked for a card of the table (see [parkFront]); it comes back when the card is gone ([restoreFront]). */
    private var parkedForCard: String? = null
    private val main by lazy { Handler(Looper.getMainLooper()) }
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

    /** The Volume that stands straight ahead, in front of the table window, as (window id, tag); null when none does. */
    @Synchronized
    fun front(): Pair<String, String>? = if (covered) null else windows.entries.firstOrNull { it.value.slot == 0 }?.let { it.value.id to it.key }

    /** True when some Volume stands straight ahead, in front of the table window. */
    @Synchronized
    fun anyFront(): Boolean = !covered && windows.values.any { it.slot == 0 }

    /**
     * A card of the table opened (QA q17-1): the Volume straight ahead goes to a parking place beside the table, the
     * way a newer Volume pushes it aside, so the card is not behind its model. Nothing is closed and the count of
     * open atoms stays as it was; [restoreFront] puts it back when the card is gone. v1.100.0 closed it.
     *
     * Tried and dropped (emulator, 2026-12-11): asking for the table window again once the parked copy is up, so
     * that the table is the active window. The table then showed without its card.
     */
    @Synchronized
    fun parkFront(caller: SpatialNavigator) {
        // A hand-over still under way is finished first: the Volume it brought to the front is the one to park.
        handOver?.let { moveAside(it) }
        if (covered) return
        val navigator = tableNavigator ?: caller
        val front = windows.entries.firstOrNull { it.value.slot == 0 } ?: return
        val parked = front.value
        parked.slot = generateSequence(1) { it + 1 }.first { slot -> windows.values.none { it.slot == slot } }
        parked.moving = true
        opening[WindowIds.side(parked.id)] = front.key
        parkedForCard = front.key
        Log.i(TAG, "park ${front.key} in slot ${parked.slot} for a card of the table")
        runCatching {
            navigator.closeWindowContainer(parked.id, front.key)
            navigator.openWindowContainer(WindowIds.side(parked.id), tag = front.key, bundle = parked.bundle)
        }
    }

    /**
     * The card of the table is gone: the Volume [parkFront] moved aside comes back to the front, so closing a card
     * (or answering "cancel") leaves things as they were. Not when it was closed meanwhile, or when something else
     * stands in front now (the card's own button opened a model).
     */
    @Synchronized
    fun restoreFront(caller: SpatialNavigator) {
        val tag = parkedForCard ?: return
        parkedForCard = null
        val window = windows[tag] ?: return
        if (window.slot <= 0 || windows.values.any { it.slot == 0 }) return
        Log.i(TAG, "back to the front after the card: $tag")
        open(tableNavigator ?: caller, window.id, tag, window.bundle)
    }

    /** Opens (or brings to the front) the Volume [id] / [tag]; whatever stands there is moved aside once the new one is up. */
    @Synchronized
    fun open(caller: SpatialNavigator, id: String, tag: String, bundle: Bundle? = null, from: String? = null) {
        // A hand-over still under way is finished first, so that there is never more than one to keep track of.
        handOver?.let { moveAside(it) }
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
        val table = tableNavigator
        if (front != null) {
            val parked = front.value
            parked.slot = generateSequence(1) { it + 1 }.first { slot -> windows.values.none { it.slot == slot } }
            parked.moving = true
            Log.i(TAG, "park ${front.key} in slot ${parked.slot}")
            if (table == null) {
                // No table window to ask later: move it at once, as before v1.18.7.
                opening[WindowIds.side(parked.id)] = front.key
                runCatching {
                    navigator.closeWindowContainer(parked.id, front.key)
                    navigator.openWindowContainer(WindowIds.side(parked.id), tag = front.key, bundle = parked.bundle)
                }
            } else {
                // The one in front stays where it is until the new one is on screen, then goes to its parking
                // place (v1.18.8). v1.18.7 moved it first and asked for the new one 0.6 s later, which kept
                // two windows from being made in the same breath but left nothing in front for 2.5–3 s (QA
                // round 8). This order keeps both: one window made at a time, and never an empty front.
                val pending = HandOver(tag, front.key, parked)
                handOver = pending
                main.postDelayed({ synchronized(this) { if (handOver === pending) moveAside(pending) } }, HAND_OVER_LIMIT_MS)
            }
        }
        if (current == null) windows[tag] = Window(id, bundle, 0) else current.slot = 0
        Log.i(TAG, "front $tag; open: " + windows.entries.joinToString { "${it.key}=${it.value.slot}" })
        navigator.openWindowContainer(id, tag = tag, bundle = bundle)
    }

    /** Second half of a hand-over: the Volume that was in front goes to its parking place. Call with the lock held. */
    private fun moveAside(pending: HandOver) {
        handOver = null
        val parked = pending.parked
        val navigator = tableNavigator
        if (windows[pending.parkedTag] !== parked || parked.slot <= 0 || navigator == null) return
        opening[WindowIds.side(parked.id)] = pending.parkedTag
        refocus = pending.parkedTag to pending.newTag
        runCatching {
            navigator.closeWindowContainer(parked.id, pending.parkedTag)
            navigator.openWindowContainer(WindowIds.side(parked.id), tag = pending.parkedTag, bundle = parked.bundle)
        }
    }

    /** The parked copy opened last, so the system took it for the active window: ask for the one in front once more. */
    private fun frontAgain(tag: String) {
        val window = windows[tag] ?: return
        val navigator = tableNavigator ?: return
        if (window.slot != 0 || covered) return
        Log.i(TAG, "front again $tag")
        runCatching { navigator.openWindowContainer(window.id, tag = tag, bundle = window.bundle) }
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
        handOver?.takeIf { it.newTag == tag }?.let { pending ->
            main.postDelayed({ synchronized(this) { if (handOver === pending) moveAside(pending) } }, HAND_OVER_SETTLE_MS)
        }
        refocus?.takeIf { it.first == tag }?.let { (_, front) ->
            refocus = null
            main.postDelayed({ synchronized(this) { frontAgain(front) } }, HAND_OVER_SETTLE_MS)
        }
        return window.token
    }

    /** True when the Volume really went away (closed by the user), false when it was only moved or replaced by a newer copy. */
    @Synchronized
    private fun leave(tag: String, token: Int): Boolean {
        val window = windows[tag] ?: return true
        handOver?.takeIf { it.parkedTag == tag && window.token == token }?.let {
            // Closed by the user while it was waiting to be moved aside: it is gone, there is nothing to move.
            handOver = null
            windows.remove(tag)
            return true
        }
        if (window.moving || window.token != token) return false
        windows.remove(tag)
        handOver?.takeIf { it.newTag == tag }?.let { pending ->
            // Closed before the one behind it had been moved: that one simply stays in front.
            handOver = null
            pending.parked.slot = 0
            pending.parked.moving = false
        }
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
