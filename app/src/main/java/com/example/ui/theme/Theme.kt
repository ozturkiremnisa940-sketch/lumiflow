package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class LumiExtendedColors(
    val lavenderMist: Color = LavenderMistBackground,
    val softLilac: Color = SoftLilacSurface,
    val softLilacBorder: Color = SoftLilacBorder,
    val softPurple: Color = SoftPurple,
    val deepLavender: Color = DeepLavender,
    val richLavender: Color = RichLavender,
    val royalPurple: Color = RoyalPurple,
    val royalPurpleDark: Color = RoyalPurpleDark,
    val orchidGlow: Color = OrchidGlow,
    val violetMist: Color = VioletMist,
    val pastelPink: Color = PastelPink,
    val blushPink: Color = BlushPink,
    val mintSoft: Color = MintSoft,
    val mintAccent: Color = MintAccent,
    val mintDeep: Color = MintDeep,
    val deepPlum: Color = DeepPlum,
    val mutedPlum: Color = MutedPlum,
    val warmGold: Color = WarmGold,
    val warmPeach: Color = WarmPeach,
    val nightDeep: Color = NightPlumDeep,
    val nightCard: Color = NightPlumCard,
    val nightText: Color = NightPlumText,
    val nightMuted: Color = NightPlumMuted
) {
    val heroPurpleGradient: Brush
        get() = Brush.linearGradient(
            colors = listOf(royalPurpleDark, royalPurple, richLavender)
        )

    val softPurpleCardGradient: Brush
        get() = Brush.verticalGradient(
            colors = listOf(softLilac, PureWhiteCard)
        )

    val screenBackgroundGradient: Brush
        get() = Brush.verticalGradient(
            colors = listOf(violetMist.copy(alpha = 0.65f), lavenderMist, CreamBackground)
        )
}

val LocalLumiColors = staticCompositionLocalOf { LumiExtendedColors() }

private val LumiPastelColorScheme = lightColorScheme(
    primary = RichLavender,
    onPrimary = PureWhiteCard,
    primaryContainer = SoftLilacSurface,
    onPrimaryContainer = DeepPlum,
    secondary = MintAccent,
    onSecondary = DeepPlum,
    secondaryContainer = MintSoft,
    onSecondaryContainer = DeepPlum,
    tertiary = BlushPink,
    onTertiary = DeepPlum,
    tertiaryContainer = PastelPink,
    onTertiaryContainer = DeepPlum,
    background = LavenderMistBackground,
    onBackground = DeepPlum,
    surface = PureWhiteCard,
    onSurface = DeepPlum,
    surfaceVariant = SoftLilacSurface,
    onSurfaceVariant = MutedPlum,
    outline = SoftLilacBorder,
    outlineVariant = SoftPurple
)

val LumiShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun LumiFlowTheme(
    content: @Composable () -> Unit
) {
    val extendedColors = LumiExtendedColors()
    CompositionLocalProvider(LocalLumiColors provides extendedColors) {
        MaterialTheme(
            colorScheme = LumiPastelColorScheme,
            typography = LumiTypography,
            shapes = LumiShapes,
            content = content
        )
    }
}
