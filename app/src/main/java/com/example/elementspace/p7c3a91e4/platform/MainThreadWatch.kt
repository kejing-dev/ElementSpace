package com.example.elementspace.p7c3a91e4.platform

import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong

/**
 * Says in the log when the main thread was held up (v1.18.4, QA q4-1): a ping is posted to it four
 * times a second and a line is written whenever one took more than [REPORT_MS] to run. Five seconds of
 * this is what the system calls "not responding", so the log shows how close a build came.
 * Filter: `adb logcat -s ElementSpaceMain`.
 */
object MainThreadWatch {
    private const val TAG = "ElementSpaceMain"
    private const val REPORT_MS = 700L
    private const val APP = "com.example.elementspace"
    private const val FINE_MS = 300L

    /** 700 ms normally; 300 ms after `adb shell setprop log.tag.ElementSpaceMain DEBUG`, to see how much room is left. */
    private fun threshold(): Long = if (Log.isLoggable(TAG, Log.DEBUG)) FINE_MS else REPORT_MS
    private val started = AtomicBoolean(false)

    fun start() {
        if (!started.compareAndSet(false, true)) return
        val main = Handler(Looper.getMainLooper())
        val ran = AtomicLong(0L)
        Thread({
            var worst = 0L
            while (true) {
                val posted = SystemClock.uptimeMillis()
                ran.set(0L)
                main.post { ran.set(SystemClock.uptimeMillis()) }
                Thread.sleep(250)
                var sampled = false
                while (ran.get() == 0L) {
                    Thread.sleep(50)
                    // Still stuck after REPORT_MS: say where (v1.18.5), once per stall.
                    if (!sampled && SystemClock.uptimeMillis() - posted > threshold()) {
                        sampled = true
                        val frames = Looper.getMainLooper().thread.stackTrace
                        val app = frames.filter { it.className.startsWith(APP) }.take(6)
                        Log.w(TAG, "main thread is in: " + (frames.take(4) + app).distinct().joinToString(" < ") { "${it.className.substringAfterLast('.')}.${it.methodName}:${it.lineNumber}" })
                    }
                }
                val waited = ran.get() - posted
                if (waited > threshold()) {
                    worst = maxOf(worst, waited)
                    Log.w(TAG, "main thread was busy for $waited ms (worst so far $worst ms)")
                }
            }
        }, "main-thread-watch").apply { isDaemon = true }.start()
    }
}
