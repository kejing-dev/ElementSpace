package com.example.elementspace.p7c3a91e4.ui.theme

import android.content.Context
import android.graphics.Typeface
import android.graphics.fonts.Font
import android.graphics.fonts.FontStyle
import androidx.compose.ui.text.font.AndroidFont
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontLoadingStrategy
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.example.elementspace.p7c3a91e4.domain.model.AppLanguage
import java.nio.ByteBuffer
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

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
 */
object AppFonts {
    private const val LATIN_FONT = "NotoSans-VF.ttf"
    private const val CHINESE_FONT = "NotoSansSC-VF.ttf"
    private val WEIGHTS = intArrayOf(400, 500, 600, 700)
    private val families = ConcurrentHashMap<AppLanguage, Lazy<FontFamily?>>()

    /** The font family for [language], or null when its file is not in the APK (the system font is used then). */
    fun family(context: Context, language: AppLanguage): FontFamily? {
        val app = context.applicationContext
        return families.getOrPut(language) { lazy { load(app, if (language == AppLanguage.ZH) CHINESE_FONT else LATIN_FONT) } }.value
    }

    /** Reads the font of the language the app will start in, on a thread of its own. */
    fun warm(context: Context) {
        val app = context.applicationContext
        Thread({
            val saved = app.getSharedPreferences("element_space", Context.MODE_PRIVATE).getString("language", null)
            val name = saved ?: if (Locale.getDefault().language == "zh") "ZH" else "EN"
            family(app, AppLanguage.entries.firstOrNull { it.name == name } ?: AppLanguage.ZH)
        }, "warm-fonts").apply { isDaemon = true }.start()
    }

    private fun load(context: Context, file: String): FontFamily? =
        runCatching {
            val bytes = context.assets.open("fonts/$file").use { it.readBytes() }
            val buffer = ByteBuffer.allocateDirect(bytes.size).put(bytes)
            buffer.flip()
            // One typeface per weight, all on the same buffer; Compose picks among them by weight as it did before.
            FontFamily(
                WEIGHTS.map { weight ->
                    val font = Font.Builder(buffer).setFontVariationSettings("'wght' $weight").setWeight(weight).setSlant(FontStyle.FONT_SLANT_UPRIGHT).build()
                    val family = android.graphics.fonts.FontFamily.Builder(font).build()
                    ReadyFont(file, FontWeight(weight), Typeface.CustomFallbackBuilder(family).setStyle(FontStyle(weight, FontStyle.FONT_SLANT_UPRIGHT)).build())
                }
            )
        }.getOrNull()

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
