package eu.kanade.presentation.theme.colorscheme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/**
 * Signature Riftia theme:
 * - Light: Warm Paper (#FAF6F0) with deep Riftia violet primary (#6D3FE4) and crisp cyan accents.
 * - Dark: Riftia Obsidian (#110C1D) echoing the folded-ribbon splash screen tear and violet portal.
 */
internal object RiftiaColorScheme : BaseColorScheme() {

    override val darkScheme = darkColorScheme(
        primary = Color(0xFFA78BFA),
        onPrimary = Color(0xFF230A57),
        primaryContainer = Color(0xFF6D3FE4),
        onPrimaryContainer = Color(0xFFF3EEFF),
        secondary = Color(0xFF22D3EE),
        onSecondary = Color(0xFF06252B),
        secondaryContainer = Color(0xFF2F2152),
        onSecondaryContainer = Color(0xFFDDD6FE),
        tertiary = Color(0xFF67E8F9),
        onTertiary = Color(0xFF042730),
        tertiaryContainer = Color(0xFF154E63),
        onTertiaryContainer = Color(0xFFCFFAFE),
        error = Color(0xFFFFB4AB),
        onError = Color(0xFF690005),
        errorContainer = Color(0xFF93000A),
        onErrorContainer = Color(0xFFFFDAD6),
        background = Color(0xFF110C1D),
        onBackground = Color(0xFFF3EFFA),
        surface = Color(0xFF110C1D),
        onSurface = Color(0xFFF3EFFA),
        surfaceVariant = Color(0xFF261D3D),
        onSurfaceVariant = Color(0xFFC9C0DB),
        outline = Color(0xFF9186A8),
        outlineVariant = Color(0xFF3E3357),
        scrim = Color(0xFF000000),
        inverseSurface = Color(0xFFF3EFFA),
        inverseOnSurface = Color(0xFF282038),
        inversePrimary = Color(0xFF6D3FE4),
        surfaceDim = Color(0xFF0E0918),
        surfaceBright = Color(0xFF312747),
        surfaceContainerLowest = Color(0xFF0C0815),
        surfaceContainerLow = Color(0xFF171127),
        surfaceContainer = Color(0xFF1C152E),
        surfaceContainerHigh = Color(0xFF241B3B),
        surfaceContainerHighest = Color(0xFF2E234A),
    )

    override val lightScheme = lightColorScheme(
        primary = Color(0xFF6D3FE4),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFECE5FF),
        onPrimaryContainer = Color(0xFF220959),
        secondary = Color(0xFF0891B2),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFE7DFFA),
        onSecondaryContainer = Color(0xFF4A25A8),
        tertiary = Color(0xFF0E7490),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFD6F3F8),
        onTertiaryContainer = Color(0xFF083344),
        error = Color(0xFFBA1A1A),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFFFDAD6),
        onErrorContainer = Color(0xFF410002),
        background = Color(0xFFFAF6F0),
        onBackground = Color(0xFF211B18),
        surface = Color(0xFFFAF6F0),
        onSurface = Color(0xFF211B18),
        surfaceVariant = Color(0xFFEDE6DC),
        onSurfaceVariant = Color(0xFF5D534B),
        outline = Color(0xFF8C8076),
        outlineVariant = Color(0xFFDCD2C6),
        scrim = Color(0xFF000000),
        inverseSurface = Color(0xFF2E2622),
        inverseOnSurface = Color(0xFFFAF4EE),
        inversePrimary = Color(0xFFA78BFA),
        surfaceDim = Color(0xFFECE4D9),
        surfaceBright = Color(0xFFFFFCF7),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF5EFE7),
        surfaceContainer = Color(0xFFEFE8DE),
        surfaceContainerHigh = Color(0xFFE8E0D5),
        surfaceContainerHighest = Color(0xFFE1D7CA),
    )
}
