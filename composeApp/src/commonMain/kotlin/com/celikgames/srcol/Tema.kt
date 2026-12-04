package com.celikgames.srcol

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

object Renk {
    /** SRC Ol ana rengi: yol turuncusu (ad eski KPSS kodundan kaldı) */
    val Mor = Color(0xFFE8590C)
    val Pembe = Color(0xFFFF4081)
    val Turuncu = Color(0xFFFF9F1C)
    val Yesil = Color(0xFF1BB26C)
    val Kirmizi = Color(0xFFF03E3E)
    val Sari = Color(0xFFFFC53D)
    val Ates = Color(0xFFFF6B1A)

    val anaGecis = Brush.linearGradient(listOf(Color(0xFFFF8F00), Color(0xFFF4511E), Color(0xFF283044)))
    val morGecis = Brush.linearGradient(listOf(Color(0xFF8B5CF6), Color(0xFF6D28D9)))
    val yesilGecis = Brush.linearGradient(listOf(Color(0xFF34D399), Color(0xFF059669)))
    val atesGecis = Brush.linearGradient(listOf(Color(0xFFFFB347), Color(0xFFFF5E62)))
    val maviGecis = Brush.linearGradient(listOf(Color(0xFF60A5FA), Color(0xFF2563EB)))
}

/** Ders renkleri ve simgeleri */
data class DersGorunum(val renk: Color, val koyu: Color, val ikon: ImageVector, val emoji: String) {
    val gecis get() = Brush.linearGradient(listOf(renk, koyu))
}

fun dersGorunum(id: String): DersGorunum = when (id) {
    "mev" -> DersGorunum(Color(0xFF9775FA), Color(0xFF6741D9), Icons.Rounded.AccountBalance, "📜")
    "sur" -> DersGorunum(Color(0xFF4D96FF), Color(0xFF1C6FE0), Icons.Rounded.Calculate, "⏱️")
    "tek" -> DersGorunum(Color(0xFFFFA94D), Color(0xFFE8590C), Icons.Rounded.HistoryEdu, "🔧")
    "emn" -> DersGorunum(Color(0xFF20C997), Color(0xFF0B8F6A), Icons.Rounded.Public, "📦")
    "ilk" -> DersGorunum(Color(0xFFFF6B6B), Color(0xFFE03131), Icons.Rounded.MenuBook, "🩹")
    else -> DersGorunum(Color(0xFFF06595), Color(0xFFC2255C), Icons.Rounded.Newspaper, "🌍")
}

private val acik = lightColorScheme(
    primary = Renk.Mor, onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE8D6), onPrimaryContainer = Color(0xFF5A1E00),
    secondary = Renk.Pembe, tertiary = Renk.Turuncu,
    background = Color(0xFFF6F4FB), onBackground = Color(0xFF1B1530),
    surface = Color.White, onSurface = Color(0xFF1B1530),
    surfaceVariant = Color(0xFFF0ECF8), onSurfaceVariant = Color(0xFF615A78),
    outline = Color(0xFFDCD5EA),
)

private val koyu = darkColorScheme(
    primary = Color(0xFFFFA36B), onPrimary = Color(0xFF3A1400),
    primaryContainer = Color(0xFF5A2A10), onPrimaryContainer = Color(0xFFFFE8D6),
    secondary = Color(0xFFFF7AA5), tertiary = Color(0xFFFFB45C),
    background = Color(0xFF110D1C), onBackground = Color(0xFFEDE9F7),
    surface = Color(0xFF1C172B), onSurface = Color(0xFFEDE9F7),
    surfaceVariant = Color(0xFF2A2340), onSurfaceVariant = Color(0xFFB4AACB),
    outline = Color(0xFF3A3254),
)

@Composable
fun KpssTema(tema: String, icerik: @Composable () -> Unit) {
    val k = when (tema) { "koyu" -> true; "acik" -> false; else -> isSystemInDarkTheme() }
    MaterialTheme(colorScheme = if (k) koyu else acik, content = icerik)
}
