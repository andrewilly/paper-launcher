package it.andrerizzo.paperlauncher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily

/** I cinque inchiostri + i due filetti della palette "carta e inchiostro". */
data class PaperPalette(
    val paper: Color,
    val paper2: Color,
    val ink: Color,
    val inkSoft: Color,
    val inkFaint: Color,
    val rule: Color,
    val ruleStrong: Color
)

val Carta = PaperPalette(
    paper = Color(0xFFF4EFE4),
    paper2 = Color(0xFFECE6D7),
    ink = Color(0xFF2C2A26),
    inkSoft = Color(0xFF5A564D),
    inkFaint = Color(0xFF8F8A7C),
    rule = Color(0x292C2A26),
    ruleStrong = Color(0x6B2C2A26)
)

val Inchiostro = PaperPalette(
    paper = Color(0xFF1F1E1B),
    paper2 = Color(0xFF262420),
    ink = Color(0xFFD9D3C4),
    inkSoft = Color(0xFFA9A395),
    inkFaint = Color(0xFF746F63),
    rule = Color(0x24D9D3C4),
    ruleStrong = Color(0x61D9D3C4)
)

val LocalPaper = staticCompositionLocalOf { Carta }

/** Serif di sistema: su Android 12 è Noto Serif, la stessa famiglia dei telefoni. */
val BookSerif: FontFamily = FontFamily.Serif

@Composable
fun PaperTheme(dark: Boolean, content: @Composable () -> Unit) {
    val palette = if (dark) Inchiostro else Carta
    val scheme = if (dark) {
        darkColorScheme(
            primary = palette.ink,
            onPrimary = palette.paper,
            background = palette.paper,
            onBackground = palette.ink,
            surface = palette.paper,
            onSurface = palette.ink,
            surfaceVariant = palette.paper2,
            onSurfaceVariant = palette.inkSoft,
            outline = palette.ruleStrong
        )
    } else {
        lightColorScheme(
            primary = palette.ink,
            onPrimary = palette.paper,
            background = palette.paper,
            onBackground = palette.ink,
            surface = palette.paper,
            onSurface = palette.ink,
            surfaceVariant = palette.paper2,
            onSurfaceVariant = palette.inkSoft,
            outline = palette.ruleStrong
        )
    }
    CompositionLocalProvider(LocalPaper provides palette) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
