package com.example.elementspace.p7c3a91e4.platform

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.asCoroutineDispatcher
import java.util.concurrent.Executors

/**
 * One background thread for the geometry a window works out before it can draw (v1.18.5): the nucleus
 * layout, electron-cloud samples and lattices of an atom took 0.4–0.6 s on the main thread each time.
 * A single thread, so that the events of a window are still handled in the order they were sent.
 * [dispatcher] stays null until [start] is called; unit tests never call it and so run everything inline.
 */
object Background {
    @Volatile
    var dispatcher: CoroutineDispatcher? = null
        private set

    fun start() {
        if (dispatcher == null) dispatcher = Executors.newSingleThreadExecutor { work -> Thread(work, "window-geometry").apply { isDaemon = true } }.asCoroutineDispatcher()
    }
}
