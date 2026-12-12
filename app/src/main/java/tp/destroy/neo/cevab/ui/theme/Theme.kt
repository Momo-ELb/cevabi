package tp.destroy.neo.cevab.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import tp.destroy.neo.cevab.R

/** Poppins (SIL OFL 1.1), embarquée dans res/font : couvre les lettres turques ı ş ğ İ. */
val Poppins = FontFamily(
    Font(R.font.poppins_regular, FontWeight.Normal),
    Font(R.font.poppins_medium, FontWeight.Medium),
    Font(R.font.poppins_bold, FontWeight.Bold),
)

val Indigo = Color(0xFF3B4CCA)

/** Couleurs de fond et de texte de l'écran d'accueil (les écrans réponse prennent la couleur de la lettre). */
@Immutable
data class CevabiColors(
    val background: Color,
    val content: Color,
    val muted: Color,
    val isDark: Boolean,
)

private val LightColors = CevabiColors(
    background = Color(0xFFF6F5F1),
    content = Color(0xFF161A2E),
    muted = Color(0xFF5B6070),
    isDark = false,
)

private val DarkColors = CevabiColors(
    background = Color(0xFF12141C),
    content = Color(0xFFF2F2F5),
    muted = Color(0xFFA3A8B8),
    isDark = true,
)

val LocalCevabiColors = staticCompositionLocalOf { LightColors }

private fun TextStyle.poppins() = copy(fontFamily = Poppins)

private val CevabiTypography = Typography().run {
    Typography(
        displayLarge = displayLarge.poppins(),
        displayMedium = displayMedium.poppins(),
        displaySmall = displaySmall.poppins(),
        headlineLarge = headlineLarge.poppins(),
        headlineMedium = headlineMedium.poppins(),
        headlineSmall = headlineSmall.poppins(),
        titleLarge = titleLarge.poppins(),
        titleMedium = titleMedium.poppins(),
        titleSmall = titleSmall.poppins(),
        bodyLarge = bodyLarge.poppins(),
        bodyMedium = bodyMedium.poppins(),
        bodySmall = bodySmall.poppins(),
        labelLarge = labelLarge.poppins(),
        labelMedium = labelMedium.poppins(),
        labelSmall = labelSmall.poppins(),
    )
}

@Composable
fun CevabiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkColors else LightColors
    val scheme = if (darkTheme) {
        darkColorScheme(
            primary = Color(0xFF9AA6FF),
            background = colors.background,
            surface = colors.background,
            onBackground = colors.content,
            onSurface = colors.content,
        )
    } else {
        lightColorScheme(
            primary = Indigo,
            background = colors.background,
            surface = colors.background,
            onBackground = colors.content,
            onSurface = colors.content,
        )
    }
    CompositionLocalProvider(LocalCevabiColors provides colors) {
        MaterialTheme(colorScheme = scheme, typography = CevabiTypography, content = content)
    }
}
