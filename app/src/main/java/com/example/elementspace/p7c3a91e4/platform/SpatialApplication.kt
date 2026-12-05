package com.example.elementspace.p7c3a91e4.platform

import android.app.Application
import com.example.elementspace.p7c3a91e4.data.repository.BundledReactionRepository
import com.example.elementspace.p7c3a91e4.mainApp
import com.example.elementspace.p7c3a91e4.ui.navigation.DebugBus
import com.pico.spatial.ui.foundation.dsl.launch

class SpatialApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // From the very start (v1.18.7, QA round 7): the first frame of a cold start was not being watched.
        MainThreadWatch.start()
        BackKeys.install(this)
        DebugBus.register(this)
        // The reaction library takes a few hundred ms to build; nothing needs it in the first frames (v1.18.7).
        Thread({ BundledReactionRepository.shared.all() }, "warm-library").apply { isDaemon = true; priority = Thread.MIN_PRIORITY }.start()
        launch(::mainApp)
    }
}
