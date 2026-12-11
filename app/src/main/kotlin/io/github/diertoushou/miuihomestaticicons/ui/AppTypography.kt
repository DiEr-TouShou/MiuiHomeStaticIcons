package io.github.diertoushou.miuihomestaticicons.ui

import android.graphics.Typeface
import androidx.compose.ui.text.font.FontFamily
import java.io.File

object AppTypography {
    private val fontPaths = listOf(
        "/system/fonts/MiSansVF.ttf",
        "/product/fonts/MiSansVF.ttf",
        "/system/fonts/MiSansLatinVF.ttf",
        "/product/fonts/MiSansLatinVF.ttf",
    )

    private fun loadMiSans(weight: Int): FontFamily {
        for (path in fontPaths) {
            val file = File(path)
            if (file.canRead()) {
                val tf = runCatching {
                    Typeface.Builder(file)
                        .setFontVariationSettings("'wght' $weight")
                        .build()
                }.getOrNull()
                if (tf != null) {
                    return FontFamily(tf)
                }
            }
        }
        return FontFamily.SansSerif
    }

    val MiSansRegular: FontFamily by lazy { loadMiSans(400) }
    val MiSansMedium: FontFamily by lazy { loadMiSans(500) }
    val MiSansSemiBold: FontFamily by lazy { loadMiSans(600) }
}
