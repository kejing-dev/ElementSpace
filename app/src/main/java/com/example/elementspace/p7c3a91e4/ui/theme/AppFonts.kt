package com.example.elementspace.p7c3a91e4.ui.theme

import android.content.Context
import android.graphics.Typeface
import android.os.SystemClock
import android.util.Log
import android.graphics.fonts.Font
import android.graphics.fonts.FontStyle
import androidx.compose.ui.text.font.AndroidFont
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontLoadingStrategy
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.example.elementspace.p7c3a91e4.domain.model.AppLanguage
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.FutureTask

/**
 * The bundled Noto fonts, read once per language and off the main thread (v1.18.8, QA round 8).
 *
 * Until v1.18.7 the theme handed Compose four asset fonts, one per weight. Compose loads an asset font the
 * first time a text needs it, on the main thread, and every weight read the whole file again: the Chinese
 * file is 17.8 MB and is stored compressed in the APK, so the first frames of a cold start spent most of
 * their time inflating it (the samples were in `AssetManager.nativeAssetRead` and `Font$Builder.nBuild`).
 * Here the file is read once into one buffer, the four weights are made from that buffer as four ready
 * typefaces. [warm] starts this on a thread of its own when the process starts; whoever asks before it is
 * done waits for the rest of it, no longer.
 *
 * v1.94.0 (QA round 14, q14-4: cold starts of 660–690 ms): two ways were left for the main thread to read a font itself
 * in its first frame, 577 ms for the Chinese file on the emulator. (1) The window was first composed in Chinese, the
 * language the session starts with, and switched to the saved language afterwards: started in English, the thread
 * here read the Latin font and the main thread the Chinese one. The saved language is now set before the first window
 * exists ([startLanguage], called by the application). (2) Whoever asked first did the reading, and the thread here
 * first had to be scheduled. The work now belongs to the thread that [warm] starts: the main thread only waits for it.
 */
object AppFonts {
    private const val LATIN_FONT = "NotoSans-VF.ttf"
    private const val CHINESE_FONT = "NotoSansSC-VF.ttf"
    private val WEIGHTS = intArrayOf(400, 500, 600, 700)
    private val families = ConcurrentHashMap<AppLanguage, FutureTask<FontFamily?>>()

    /** The reading that the thread of [warm] does: nobody else runs it. */
    private val mapped = CopyOnWriteArrayList<MappedByteBuffer>()

    @Volatile
    private var warming: FutureTask<FontFamily?>? = null

    private fun task(app: Context, language: AppLanguage): FutureTask<FontFamily?> =
        families.getOrPut(language) { FutureTask { load(app, if (language == AppLanguage.ZH) CHINESE_FONT else LATIN_FONT) } }

    /** The font family for [language], or null when its file is not in the APK (the system font is used then). */
    fun family(context: Context, language: AppLanguage): FontFamily? {
        val task = task(context.applicationContext, language)
        // A language nobody warmed (the user changes it in Settings) is read here, by whoever asks; run() does nothing when it has been run.
        if (task !== warming) task.run()
        return runCatching { task.get() }.getOrNull()
    }

    /** The language the app starts in: the one saved in Settings, else the system's. Reads the preferences file. */
    fun startLanguage(context: Context): AppLanguage {
        val saved = context.applicationContext.getSharedPreferences("element_space", Context.MODE_PRIVATE).getString("language", null)
        val name = saved ?: if (Locale.getDefault().language == "zh") "ZH" else "EN"
        return AppLanguage.entries.firstOrNull { it.name == name } ?: AppLanguage.ZH
    }

    /** Reads the font of [language], the one the app starts in, on a thread of its own. Call once, before any window. */
    fun warm(context: Context, language: AppLanguage) {
        val task = task(context.applicationContext, language)
        warming = task
        Thread({
            val from = SystemClock.uptimeMillis()
            val cpu = SystemClock.currentThreadTimeMillis()
            task.run()
            val ready = SystemClock.uptimeMillis()
            // The typefaces are usable now. Bring the mapped pages into memory here, so that laying out the first text
            // does not wait for the disk on the main thread.
            mapped.forEach { runCatching { it.load() } }
            Log.i("ElementSpaceStart", "font of $language ready in ${ready - from} ms, in memory after ${SystemClock.uptimeMillis() - from} ms (${SystemClock.currentThreadTimeMillis() - cpu} ms of processor time)")
        }, "warm-fonts").apply { isDaemon = true }.start()
    }

    private fun load(context: Context, file: String): FontFamily? =
        runCatching {
            val buffer = map(context, file) ?: read(context, file)
            // One typeface per weight, all on the same buffer; Compose picks among them by weight as it did before.
            FontFamily(
                WEIGHTS.map { weight ->
                    val font = Font.Builder(buffer).setFontVariationSettings("'wght' $weight").setWeight(weight).setSlant(FontStyle.FONT_SLANT_UPRIGHT).build()
                    val family = android.graphics.fonts.FontFamily.Builder(font).build()
                    ReadyFont(file, FontWeight(weight), Typeface.CustomFallbackBuilder(family).setStyle(FontStyle(weight, FontStyle.FONT_SLANT_UPRIGHT)).build())
                }
            )
        }.getOrNull()

    /**
     * The font file as it lies in the APK, mapped into memory (v1.99.0, QA q15-1). The fonts are stored uncompressed
     * (`noCompress` in build.gradle.kts), so nothing is inflated and nothing is copied: until v1.98.0 the warm-up thread
     * inflated the 17.8 MB Chinese font into a byte array and copied that into a second buffer, about 90 ms of processor
     * time on the emulator, during the very message in which the system starts the app and the SDK starts its runtime.
     * Null when the file is compressed after all (a build without `noCompress`); [read] is used then.
     */
    private fun map(context: Context, file: String): ByteBuffer? =
        runCatching {
            context.assets.openFd("fonts/$file").use { fd ->
                FileInputStream(fd.fileDescriptor).channel.map(FileChannel.MapMode.READ_ONLY, fd.startOffset, fd.declaredLength).also { mapped += it }
            }
        }.getOrNull()

    private fun read(context: Context, file: String): ByteBuffer {
        val bytes = context.assets.open("fonts/$file").use { it.readBytes() }
        val buffer = ByteBuffer.allocateDirect(bytes.size).put(bytes)
        buffer.flip()
        return buffer
    }

    /** A font whose typeface is already made: Compose has nothing to load. Equal when file and weight are, so its caches hit. */
    private class ReadyFont(private val file: String, override val weight: FontWeight, val typeface: Typeface) :
        AndroidFont(FontLoadingStrategy.Blocking, Ready, FontVariation.Settings()) {
        override val style: androidx.compose.ui.text.font.FontStyle = androidx.compose.ui.text.font.FontStyle.Normal

        override fun equals(other: Any?): Boolean = other is ReadyFont && other.file == file && other.weight == weight

        override fun hashCode(): Int = 31 * file.hashCode() + weight.weight
    }

    private object Ready : AndroidFont.TypefaceLoader {
        override fun loadBlocking(context: Context, font: AndroidFont): Typeface? = (font as? ReadyFont)?.typeface

        override suspend fun awaitLoad(context: Context, font: AndroidFont): Typeface? = loadBlocking(context, font)
    }
}
