package com.memoar.app.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

enum class AppTheme {
    DARK, LIGHT, MOCHA;

    companion object {
        fun fromString(value: String): AppTheme = when (value.lowercase()) {
            "light" -> LIGHT
            "mocha" -> MOCHA
            else    -> DARK
        }
    }

    fun toStorageString(): String = when (this) {
        DARK  -> "dark"
        LIGHT -> "light"
        MOCHA -> "mocha"
    }

    fun displayName(): String = when (this) {
        DARK  -> "Dark"
        LIGHT -> "Light"
        MOCHA -> "Mocha Mousse"
    }
}

data class MemoarColorScheme(
    val background: Color       = Dark_Background,
    val surface: Color          = Dark_Surface,
    val surfaceVariant: Color   = Dark_SurfaceVariant,
    val surfaceElevated: Color  = Dark_SurfaceElevated,
    val primary: Color          = DustyRose,
    val primaryLight: Color     = DustyRoseLight,
    val primaryDark: Color      = DustyRoseDark,
    val primaryContainer: Color = DustyRoseContainer,
    val secondary: Color        = DustyRoseLight,
    val onBackground: Color     = Dark_OnBackground,
    val onSurface: Color        = Dark_OnSurface,
    val onSurfaceVariant: Color = Dark_OnSurfaceVariant,
    val outline: Color          = Dark_Outline,
    val success: Color          = ColorSuccess,
    val error: Color            = ColorError,
    val shadowColor: Color      = Color.Transparent,
    val moodFrameAlpha: Float   = 0.60f,
    val isLight: Boolean        = false,
)

fun darkMemoarColors() = MemoarColorScheme(
    background       = Dark_Background,
    surface          = Dark_Surface,
    surfaceVariant   = Dark_SurfaceVariant,
    surfaceElevated  = Dark_SurfaceElevated,
    primary          = DustyRose,
    primaryLight     = DustyRoseLight,
    primaryDark      = DustyRoseDark,
    primaryContainer = DustyRoseContainer,
    secondary        = DustyRoseLight,
    onBackground     = Dark_OnBackground,
    onSurface        = Dark_OnSurface,
    onSurfaceVariant = Dark_OnSurfaceVariant,
    outline          = Dark_Outline,
    success          = ColorSuccess,
    error            = ColorError,
    shadowColor      = Color.Transparent,
    moodFrameAlpha   = 0.60f,
    isLight          = false,
)

fun lightMemoarColors() = MemoarColorScheme(
    background       = Light_Background,
    surface          = Light_Surface,
    surfaceVariant   = Light_SurfaceVariant,
    surfaceElevated  = Light_SurfaceElevated,
    primary          = DustyRose,
    primaryLight     = DustyRoseLight,
    primaryDark      = DustyRoseDark,
    primaryContainer = DustyRoseContainer,
    secondary        = DustyRoseLight,
    onBackground     = Light_OnBackground,
    onSurface        = Light_OnSurface,
    onSurfaceVariant = Light_OnSurfaceVariant,
    outline          = Light_Outline,
    success          = ColorSuccess,
    error            = ColorError,
    shadowColor      = Color(0x14000000),
    moodFrameAlpha   = 0.40f,
    isLight          = true,
)

fun mochaMemoarColors() = MemoarColorScheme(
    background       = Mocha_Background,
    surface          = Mocha_Surface,
    surfaceVariant   = Mocha_SurfaceVariant,
    surfaceElevated  = Mocha_SurfaceElevated,
    primary          = DustyRose,
    primaryLight     = DustyRoseLight,
    primaryDark      = DustyRoseDark,
    primaryContainer = DustyRoseContainer,
    secondary        = DustyRoseLight,
    onBackground     = Mocha_OnBackground,
    onSurface        = Mocha_OnSurface,
    onSurfaceVariant = Mocha_OnSurfaceVariant,
    outline          = Mocha_Outline,
    success          = ColorSuccess,
    error            = ColorError,
    shadowColor      = Color(0x40321E12),
    moodFrameAlpha   = 0.55f,
    isLight          = false,
)

private val LocalMemoarColors     = staticCompositionLocalOf { darkMemoarColors() }
private val LocalMemoarTypography = staticCompositionLocalOf { MemoarTypography() }
private val LocalMemoarShapes     = staticCompositionLocalOf { MemoarShapes() }

@Composable
fun MemoarTheme(
    appTheme: AppTheme = AppTheme.DARK,
    content: @Composable () -> Unit
) {
    val colors = when (appTheme) {
        AppTheme.DARK  -> darkMemoarColors()
        AppTheme.LIGHT -> lightMemoarColors()
        AppTheme.MOCHA -> mochaMemoarColors()
    }

    val m3Scheme = if (colors.isLight) {
        lightColorScheme(
            background       = colors.background,
            surface          = colors.surface,
            surfaceVariant   = colors.surfaceVariant,
            primary          = colors.primary,
            onPrimary        = colors.background,
            onBackground     = colors.onBackground,
            onSurface        = colors.onSurface,
            onSurfaceVariant = colors.onSurfaceVariant,
            outline          = colors.outline,
            error            = colors.error,
        )
    } else {
        darkColorScheme(
            background       = colors.background,
            surface          = colors.surface,
            surfaceVariant   = colors.surfaceVariant,
            primary          = colors.primary,
            onPrimary        = colors.background,
            onBackground     = colors.onBackground,
            onSurface        = colors.onSurface,
            onSurfaceVariant = colors.onSurfaceVariant,
            outline          = colors.outline,
            error            = colors.error,
        )
    }

    MaterialTheme(colorScheme = m3Scheme) {
        CompositionLocalProvider(
            LocalMemoarColors     provides colors,
            LocalMemoarTypography provides MemoarTypography(),
            LocalMemoarShapes     provides MemoarShapes(),
            content               = content
        )
    }
}

object MemoarTheme {
    val colors: MemoarColorScheme
        @Composable @ReadOnlyComposable
        get() = LocalMemoarColors.current

    val typography: MemoarTypography
        @Composable @ReadOnlyComposable
        get() = LocalMemoarTypography.current

    val shapes: MemoarShapes
        @Composable @ReadOnlyComposable
        get() = LocalMemoarShapes.current
}
