package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MagicEarnDarkColorScheme = darkColorScheme(
    primary = MagicGold,
    onPrimary = OnGold,
    primaryContainer = DeepGold,
    onPrimaryContainer = BrightGold,
    secondary = ElectricAmethyst,
    onSecondary = StarlightWhite,
    secondaryContainer = AmethystContainer,
    onSecondaryContainer = SoftAmethyst,
    tertiary = VerifiedMint,
    onTertiary = ObsidianViolet,
    tertiaryContainer = MintContainer,
    onTertiaryContainer = VerifiedMint,
    error = CoralRose,
    onError = ObsidianViolet,
    errorContainer = RoseContainer,
    onErrorContainer = CoralRose,
    background = ObsidianViolet,
    onBackground = StarlightWhite,
    surface = NightPurple,
    onSurface = StarlightWhite,
    surfaceVariant = RoyalCard,
    onSurfaceVariant = LavenderMuted,
    surfaceContainerLowest = ObsidianViolet,
    surfaceContainerLow = NightPurple,
    surfaceContainer = RoyalCard,
    surfaceContainerHigh = AmethystElevated,
    surfaceContainerHighest = DeepOverlay,
    outline = VioletHairline,
    outlineVariant = HairlineSubtle,
)

private val MagicEarnShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun MagicEarnTheme(
    isHindi: Boolean = false,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = MagicEarnDarkColorScheme,
        typography = buildMagicTypography(isHindi = isHindi),
        shapes = MagicEarnShapes,
        content = content,
    )
}
