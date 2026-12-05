package com.example.elementspace.p7c3a91e4.platform

import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong

/**
 * Says in the log when the main thread was held up (v1.18.4, QA q4-1): a ping is posted to it and a
 * line is written whenever one took more than the threshold to run. Five seconds of this is what the
 * system calls "not responding", so the log shows how close a build came.
 * Filter: `adb logcat -s ElementSpaceMain`.
 *
 * Until v1.18.6 a ping went out every 250 ms, so a stall that began just after one had run was written
 * up to 250 ms short (QA round 7: a 900 ms hold logged as 678–720 ms). Now the next ping goes out
 * [PING_MS] after the last one ran, and a stall is short by at most that.
 */
object MainThreadWatch {
    private const val TAG = "ElementSpaceMain"
    private const val REPORT_MS = 700L
    private const val APP = "com.example.elementspace"
    private const val FINE_MS = 300L
    private const val FINEST_MS = 80L
    private const val PING_MS = 20L

    /** A single message this long is written out with its handler when the fine log is on. */
    private const val MESSAGE_MS = 120L

    /** Fine log: stack samples start once the main thread has been held this long. */
    private const val PROFILE_FROM_MS = 100L
    private const val STACK_DEPTH = 45

    private fun name(frame: StackTraceElement) = "${frame.className.substringAfterLast('.')}.${frame.methodName}:${frame.lineNumber}"

    /** One sample as "what it is doing < the app's own frame it is doing it for" (or the first frame outside the runtime). */
    private fun place(frames: Array<StackTraceElement>): String {
        val top = frames.firstOrNull() ?: return "?"
        val own = frames.firstOrNull { it.className.startsWith(APP) }
        val caller = own ?: frames.drop(1).firstOrNull { !it.className.startsWith("android.os.") && !it.className.startsWith("java.") && !it.className.startsWith("dalvik.") }
        return if (caller == null || caller === top) name(top) else name(top) + " < " + name(caller)
    }

    /** 700 ms normally; 300 ms after `adb shell setprop log.tag.ElementSpaceMain DEBUG`, to see how much room is left. */
    private fun threshold(): Long = if (finest) FINEST_MS else if (Log.isLoggable(TAG, Log.DEBUG)) FINE_MS else REPORT_MS

    /** `setprop log.tag.ElementSpaceMain VERBOSE`: stalls from 80 ms, messages from 50 ms, samples from 30 ms (v1.18.8). */
    private val finest: Boolean get() = Log.isLoggable(TAG, Log.VERBOSE)
    private val started = AtomicBoolean(false)

    fun start() {
        if (!started.compareAndSet(false, true)) return
        val main = Handler(Looper.getMainLooper())
        val ran = AtomicLong(0L)
        if (Log.isLoggable(TAG, Log.DEBUG)) logSlowMessages()
        Thread({
            var worst = 0L
            while (true) {
                val posted = SystemClock.uptimeMillis()
                ran.set(0L)
                main.post { ran.set(SystemClock.uptimeMillis()) }
                var sampled = false
                val fine = Log.isLoggable(TAG, Log.DEBUG)
                val profile = HashMap<String, Int>()
                val stacks = HashMap<String, Array<StackTraceElement>>()
                while (ran.get() == 0L) {
                    Thread.sleep(PING_MS)
                    if (ran.get() != 0L) break
                    val held = SystemClock.uptimeMillis() - posted
                    // Fine log: a sample of where the main thread is every PING_MS once it has been held 100 ms.
                    if (fine && held > (if (finest) 30L else PROFILE_FROM_MS)) {
                        val frames = Looper.getMainLooper().thread.stackTrace
                        val key = place(frames)
                        profile.merge(key, 1, Int::plus)
                        stacks.putIfAbsent(key, frames)
                    }
                    // Still stuck after the threshold: say where (v1.18.5), once per stall.
                    if (!sampled && held > threshold()) {
                        sampled = true
                        val frames = Looper.getMainLooper().thread.stackTrace
                        val app = frames.filter { it.className.startsWith(APP) }.take(6)
                        Log.w(TAG, "main thread is in: " + (frames.take(4) + app).distinct().joinToString(" < ") { name(it) })
                    }
                }
                val waited = ran.get() - posted
                if (waited > threshold()) {
                    worst = maxOf(worst, waited)
                    Log.w(TAG, "main thread was busy for $waited ms (worst so far $worst ms)")
                    if (profile.isNotEmpty()) {
                        val total = profile.values.sum()
                        Log.w(TAG, "of $total samples: " + profile.entries.sortedByDescending { it.value }.take(8).joinToString("; ") { "${it.value}× ${it.key}" })
                        // The whole stack of the three commonest places, so that a line in the SDK can be traced to its caller.
                        profile.entries.sortedByDescending { it.value }.take(3).forEach { top ->
                            Log.w(TAG, "stack of ${top.value}×: " + stacks.getValue(top.key).take(STACK_DEPTH).joinToString(" < ") { name(it) })
                        }
                    }
                }
                Thread.sleep(PING_MS)
            }
        }, "main-thread-watch").apply { isDaemon = true }.start()
    }

    /**
     * Fine log only: times every message the main thread handles and writes out the ones over
     * [MESSAGE_MS] with the handler and callback they went to. A stall is often several of these in a
     * row; this says which. The looper builds a string per message for it, so it is off normally.
     */
    private fun logSlowMessages() {
        var began = 0L
        var what = ""
        Looper.getMainLooper().setMessageLogging { line ->
            if (line.startsWith(">")) {
                began = SystemClock.uptimeMillis()
                what = line
            } else if (began != 0L) {
                val took = SystemClock.uptimeMillis() - began
                if (took > (if (finest) 50L else MESSAGE_MS)) Log.w(TAG, "one message took $took ms: " + what.removePrefix(">>>>> Dispatching to ").take(160))
                began = 0L
            }
        }
    }
}
