package com.example.elementspace.p7c3a91e4.platform

import android.app.Application
import android.content.Context
import android.os.Process
import android.os.SystemClock
import android.util.Log
import com.example.elementspace.p7c3a91e4.data.repository.BundledReactionRepository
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
        // First thing: the font file is 17.8 MB and the first text on screen needs it (v1.18.8).
        AppFonts.warm(this)
        // From the very start (v1.18.7, QA round 7): the first frame of a cold start was not being watched.
        MainThreadWatch.start()
        BackKeys.install(this)
        DebugBus.register(this)
        // The reaction library takes a few hundred ms to build; nothing needs it in the first frames (v1.18.7).
        Thread({ BundledReactionRepository.shared.all() }, "warm-library").apply { isDaemon = true; priority = Thread.MIN_PRIORITY }.start()
        val before = SystemClock.uptimeMillis()
        launch(::mainApp)
        // Where the time of the system's "bind application" message goes (QA round 8: 1640 ms once, 190–300 ms
        // usually): before any code of the app runs, in the app's own lines above, and in the SDK's start-up.
        val start = Process.getStartUptimeMillis()
        Log.i("ElementSpaceStart", "process to attach ${attached - start} ms, attach to onCreate ${created - attached} ms, app's own ${before - created} ms, SDK launch ${SystemClock.uptimeMillis() - before} ms")
    }
}
