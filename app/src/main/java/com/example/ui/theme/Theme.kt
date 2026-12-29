package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.model.AccentSeed
import com.example.model.M3ExpressiveStyle
import com.example.model.ThemeMode

private val QuickstepShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

private val M3ExpressiveShapesTheme = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(32.dp),
    extraLarge = RoundedCornerShape(40.dp)
)

private val M3ExpressiveTypography = buildM3ExpressiveTypography()

@Composable
fun QuickstepTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    useDynamicColors: Boolean = true,
    accentSeed: AccentSeed = AccentSeed.PIXEL_BLUE,
    oneUiConfig: OneUiConfig = OneUiConfig(),
    m3ExpressiveConfig: M3ExpressiveConfig = M3ExpressiveConfig(),
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val baseColorScheme = if (oneUiConfig.enabled && oneUiConfig.usePalette) {
        resolveOneUiColorScheme(
            isDark = isDark,
            palette = oneUiConfig.palette
        )
    } else {
        resolveColorScheme(
            isDark = isDark,
            useDynamicColors = useDynamicColors,
            accentSeed = accentSeed
        )
    }

    val colorScheme = if (m3ExpressiveConfig.vibrant) {
        baseColorScheme.toM3ExpressiveVibrant(isDark)
    } else {
        baseColorScheme
    }

    val shapes = when {
        oneUiConfig.enabled && oneUiConfig.sectionCards -> {
            val r = oneUiConfig.cornerRadiusDp.coerceIn(14f, 34f)
            Shapes(
                extraSmall = RoundedCornerShape((r * 0.42f).dp),
                small = RoundedCornerShape((r * 0.65f).dp),
                medium = RoundedCornerShape(r.dp),
                large = RoundedCornerShape((r + 2f).coerceAtMost(36f).dp),
                extraLarge = RoundedCornerShape((r + 6f).coerceAtMost(40f).dp)
            )
        }
        m3ExpressiveConfig.active -> M3ExpressiveShapesTheme
        else -> QuickstepShapes
    }

    val typography = if (m3ExpressiveConfig.active) M3ExpressiveTypography else QuickstepTypography

    CompositionLocalProvider(
        LocalOneUiConfig provides oneUiConfig,
        LocalM3ExpressiveConfig provides m3ExpressiveConfig
    ) {
        @OptIn(ExperimentalMaterial3ExpressiveApi::class)
        if (m3ExpressiveConfig.active) {
            MaterialExpressiveTheme(
                colorScheme = colorScheme,
                motionScheme = if (m3ExpressiveConfig.motionEnabled) {
                    MotionScheme.expressive()
                } else {
                    MotionScheme.standard()
                },
                shapes = shapes,
                typography = typography,
                content = content
            )
        } else {
            MaterialTheme(
                colorScheme = colorScheme,
                motionScheme = MotionScheme.standard(),
                shapes = shapes,
                typography = typography,
                content = content
            )
        }
    }
}

@Composable
private fun resolveColorScheme(
    isDark: Boolean,
    useDynamicColors: Boolean,
    accentSeed: AccentSeed
): ColorScheme {
    if (useDynamicColors && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val context = LocalContext.current
        return if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    }

    return when (accentSeed) {
        AccentSeed.PIXEL_BLUE -> if (isDark) {
            darkColorScheme(
                primary = PixelBluePrimaryDark,
                onPrimary = PixelBlueOnPrimaryDark,
                primaryContainer = PixelBluePrimaryContainerDark,
                onPrimaryContainer = PixelBlueOnPrimaryContainerDark,
                secondary = PixelBlueSecondaryDark,
                secondaryContainer = PixelBlueSecondaryContainerDark,
                tertiary = PixelBlueTertiaryDark,
                surface = PixelBlueSurfaceDark,
                background = PixelBlueSurfaceDark,
                surfaceContainerLowest = Color(0xFF181B22),
                surfaceContainerLow = Color(0xFF1B1F27),
                surfaceContainer = PixelBlueSurfaceContainerDark,
                surfaceContainerHigh = Color(0xFF262B36),
                surfaceContainerHighest = Color(0xFF303644)
            )
        } else {
            lightColorScheme(
                primary = PixelBluePrimaryLight,
                onPrimary = PixelBlueOnPrimaryLight,
                primaryContainer = PixelBluePrimaryContainerLight,
                onPrimaryContainer = PixelBlueOnPrimaryContainerLight,
                secondary = PixelBlueSecondaryLight,
                secondaryContainer = PixelBlueSecondaryContainerLight,
                tertiary = PixelBlueTertiaryLight,
                surface = PixelBlueSurfaceLight,
                background = PixelBlueSurfaceLight,
                surfaceContainerLowest = Color(0xFFFFFFFF),
                surfaceContainerLow = Color(0xFFF4F7FC),
                surfaceContainer = PixelBlueSurfaceContainerLight,
                surfaceContainerHigh = Color(0xFFE3EAF6),
                surfaceContainerHighest = Color(0xFFD9E2F2)
            )
        }

        AccentSeed.MINT_SAGE -> if (isDark) {
            darkColorScheme(
                primary = SagePrimaryDark,
                onPrimary = Color(0xFF003919),
                primaryContainer = SagePrimaryContainerDark,
                onPrimaryContainer = SageOnPrimaryContainerDark,
                surface = Color(0xFF101512),
                background = Color(0xFF101512),
                surfaceContainerLowest = Color(0xFF151B17),
                surfaceContainerLow = Color(0xFF181E1A),
                surfaceContainer = Color(0xFF1B221E),
                surfaceContainerHigh = Color(0xFF242D27)
            )
        } else {
            lightColorScheme(
                primary = SagePrimaryLight,
                onPrimary = Color.White,
                primaryContainer = SagePrimaryContainerLight,
                onPrimaryContainer = SageOnPrimaryContainerLight,
                surface = Color(0xFFF5FAF6),
                background = Color(0xFFF5FAF6),
                surfaceContainerLowest = Color(0xFFFFFFFF),
                surfaceContainerLow = Color(0xFFF0F6F2),
                surfaceContainer = Color(0xFFE8F2EB),
                surfaceContainerHigh = Color(0xFFDEEBE2)
            )
        }

        AccentSeed.LAVENDER_IRIS -> if (isDark) {
            darkColorScheme(
                primary = LavenderPrimaryDark,
                onPrimary = Color(0xFF381E72),
                primaryContainer = LavenderPrimaryContainerDark,
                onPrimaryContainer = LavenderOnPrimaryContainerDark,
                surface = Color(0xFF141218),
                background = Color(0xFF141218),
                surfaceContainerLowest = Color(0xFF19171E),
                surfaceContainerLow = Color(0xFF1D1B22),
                surfaceContainer = Color(0xFF211F26),
                surfaceContainerHigh = Color(0xFF2B2930)
            )
        } else {
            lightColorScheme(
                primary = LavenderPrimaryLight,
                onPrimary = Color.White,
                primaryContainer = LavenderPrimaryContainerLight,
                onPrimaryContainer = LavenderOnPrimaryContainerLight,
                surface = Color(0xFFFEF7FF),
                background = Color(0xFFFEF7FF),
                surfaceContainerLowest = Color(0xFFFFFFFF),
                surfaceContainerLow = Color(0xFFF7F2FA),
                surfaceContainer = Color(0xFFF3EDF7),
                surfaceContainerHigh = Color(0xFFEAE2F0)
            )
        }

        AccentSeed.CORAL_BLUSH -> if (isDark) {
            darkColorScheme(
                primary = CoralPrimaryDark,
                onPrimary = Color(0xFF601410),
                primaryContainer = CoralPrimaryContainerDark,
                onPrimaryContainer = CoralOnPrimaryContainerDark,
                surface = Color(0xFF181212),
                background = Color(0xFF181212),
                surfaceContainerLowest = Color(0xFF1D1616),
                surfaceContainerLow = Color(0xFF211A1A),
                surfaceContainer = Color(0xFF261D1D),
                surfaceContainerHigh = Color(0xFF312626)
            )
        } else {
            lightColorScheme(
                primary = CoralPrimaryLight,
                onPrimary = Color.White,
                primaryContainer = CoralPrimaryContainerLight,
                onPrimaryContainer = CoralOnPrimaryContainerLight,
                surface = Color(0xFFFFF8F7),
                background = Color(0xFFFFF8F7),
                surfaceContainerLowest = Color(0xFFFFFFFF),
                surfaceContainerLow = Color(0xFFFDF2F1),
                surfaceContainer = Color(0xFFFAECEB),
                surfaceContainerHigh = Color(0xFFF4E1DF)
            )
        }

        AccentSeed.AMOLED_MONO -> if (isDark) {
            darkColorScheme(
                primary = MonoPrimaryDark,
                onPrimary = Color(0xFF111318),
                primaryContainer = MonoPrimaryContainerDark,
                onPrimaryContainer = MonoOnPrimaryContainerDark,
                surface = Color(0xFF000000),
                background = Color(0xFF000000),
                surfaceContainerLowest = Color(0xFF0D0E10),
                surfaceContainerLow = Color(0xFF111215),
                surfaceContainer = Color(0xFF141518),
                surfaceContainerHigh = Color(0xFF1E2025)
            )
        } else {
            lightColorScheme(
                primary = MonoPrimaryLight,
                onPrimary = Color.White,
                primaryContainer = MonoPrimaryContainerLight,
                onPrimaryContainer = MonoOnPrimaryContainerLight,
                surface = Color(0xFFFAFAFC),
                background = Color(0xFFFAFAFC),
                surfaceContainerLowest = Color(0xFFFFFFFF),
                surfaceContainerLow = Color(0xFFF3F3F7),
                surfaceContainer = Color(0xFFEEEEF2),
                surfaceContainerHigh = Color(0xFFE4E4EA)
            )
        }
    }
}
