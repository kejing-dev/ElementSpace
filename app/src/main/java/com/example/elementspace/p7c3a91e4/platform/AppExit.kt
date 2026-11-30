package com.example.elementspace.p7c3a91e4.platform

import android.app.ActivityManager
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.example.elementspace.p7c3a91e4.data.repository.InMemorySessionRepository
import com.example.elementspace.p7c3a91e4.ui.navigation.WindowIds
import com.pico.spatial.ui.platform.containers.SpatialNavigator
import kotlin.system.exitProcess

/**
 * Exit app (profile D26): close every atom Volume and the reaction Volume, remove the tasks, then
 * end the process so nothing keeps running in the background.
 */
object AppExit {
    private const val TAG = "ElementSpace"

    /** Every Volume is declared under two ids (WindowPlacer); close whichever is open. */
    private fun ids(id: String) = listOf(id, WindowIds.side(id))

    fun exit(context: Context, navigator: SpatialNavigator?) {
        Log.i(TAG, "EXIT close windows + finishAndRemoveTask + exitProcess")
        val session = InMemorySessionRepository.shared
        runCatching {
            session.openAtoms.value.forEach { z -> ids(WindowIds.ATOM_VOLUME).forEach { navigator?.closeWindowContainer(it, WindowIds.atomTag(z)) } }
            ids(WindowIds.REACTION_VOLUME).forEach { navigator?.closeWindowContainer(it, WindowIds.REACTION_TAG) }
            ids(WindowIds.MOLECULE_VOLUME).forEach { navigator?.closeWindowContainer(it, WindowIds.MOLECULE_TAG) }
            ids(WindowIds.LAB_VOLUME).forEach { navigator?.closeWindowContainer(it, WindowIds.LAB_TAG) }
        }
        session.closeAll()
        val removeTasks = {
            runCatching {
                val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
                am.appTasks.forEach { runCatching { it.finishAndRemoveTask() } }
            }
        }
        removeTasks()
        // Closing a Volume takes a moment; a task removed before that was left behind, empty, in recents (v1.18.1).
        val main = Handler(Looper.getMainLooper())
        main.postDelayed({ removeTasks() }, 700)
        main.postDelayed({ removeTasks(); exitProcess(0) }, 1400)
    }
}
