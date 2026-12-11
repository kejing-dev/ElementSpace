package com.example.elementspace.p7c3a91e4.platform

import android.os.Looper
import android.os.Handler
import android.view.Choreographer
import android.app.Application
import android.content.Context
import android.os.Process
import android.os.SystemClock
import android.util.Log
import com.example.elementspace.p7c3a91e4.data.repository.BundledReactionRepository
import com.example.elementspace.p7c3a91e4.data.repository.InMemorySessionRepository
import com.example.elementspace.p7c3a91e4.mainApp
import com.example.elementspace.p7c3a91e4.ui.navigation.DebugBus
import com.example.elementspace.p7c3a91e4.ui.theme.AppFonts
import com.pico.spatial.ui.foundation.dsl.launch

class SpatialApplication : Application() {
    private var attached = 0L

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base)
        attached = SystemClock.uptimeMillis()
    }

    override fun onCreate() {
        super.onCreate()
        val created = SystemClock.uptimeMillis()
        // First thing: the font file is 17.8 MB and the first text on screen needs it (v1.18.8). v1.94.0: the language
        // saved in Settings is the session's from the start, so the first window is composed in it and asks for the
        // font that is being read here, not for the Chinese one (see AppFonts).
        val language = AppFonts.startLanguage(this)
        InMemorySessionRepository.shared.setLanguage(language)
        AppFonts.warm(this, language)
        // From the very start (v1.18.7, QA round 7): the first frame of a cold start was not being watched.
        MainThreadWatch.start()
        BackKeys.install(this)
        DebugBus.register(this)
        // The reaction library takes 340–470 ms to build on the emulator (270–370 ms of processor time), and nothing needs
        // it until a reaction or a collision is opened. Since v1.18.7 it was built on a thread started right here, 90 ms
        // after the process started, so it ran through the two longest messages of a cold start (the system's "bind
        // application" and the first frame) and took processor time and memory from them. v1.94.0 (QA q14-4): it waits
        // until the window has drawn its first frames, or three seconds at most.
        warmLibraryLater()
        val before = SystemClock.uptimeMillis()
        launch(::mainApp)
        // Where the time of the system's "bind application" message goes (QA round 8: 1640 ms once, 190–300 ms
        // usually): before any code of the app runs, in the app's own lines above, and in the SDK's start-up.
        val start = Process.getStartUptimeMillis()
        Log.i("ElementSpaceStart", "process to attach ${attached - start} ms, attach to onCreate ${created - attached} ms, app's own ${before - created} ms, SDK launch ${SystemClock.uptimeMillis() - before} ms")
    }

    private fun warmLibraryLater() {
        var started = false
        fun warm() {
            if (started) return
            started = true
            Thread({
                val from = SystemClock.uptimeMillis()
                val cpu = SystemClock.currentThreadTimeMillis()
                val count = BundledReactionRepository.shared.all().size
                Log.i("ElementSpaceStart", "library of $count reactions built in ${SystemClock.uptimeMillis() - from} ms (${SystemClock.currentThreadTimeMillis() - cpu} ms of processor), from ${from - Process.getStartUptimeMillis()} ms after the process started")
            }, "warm-library").apply { isDaemon = true; priority = Thread.MIN_PRIORITY }.start()
        }
        var frames = 0
        val choreographer = Choreographer.getInstance()
        choreographer.postFrameCallback(object : Choreographer.FrameCallback {
            override fun doFrame(frameTimeNanos: Long) {
                if (started) return
                if (++frames >= WARM_AFTER_FRAMES) warm() else choreographer.postFrameCallback(this)
            }
        })
        Handler(Looper.getMainLooper()).postDelayed({ warm() }, WARM_AT_LATEST_MS)
    }

    private companion object {
        /** Frames the first window draws before the library is built: the first is the long one, the next ones lay the table out; 60 is about a second. */
        const val WARM_AFTER_FRAMES = 60
        const val WARM_AT_LATEST_MS = 3000L
    }
}
