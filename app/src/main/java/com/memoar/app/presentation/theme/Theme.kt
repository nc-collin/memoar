package com.memoar.app.presentation.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

private val LocalMemoarColors = staticCompositionLocalOf { MemoarColorScheme() }
private val LocalMemoarTypography = staticCompositionLocalOf { MemoarTypography() }
private val LocalMemoarShapes = staticCompositionLocalOf { MemoarShapes() }

@Composable
fun MemoarTheme(content: @Composable () -> Unit) {
    val colors = MemoarColorScheme()
    val typography = MemoarTypography()
    val shapes = MemoarShapes()

    CompositionLocalProvider(
        LocalMemoarColors provides colors,
        LocalMemoarTypography provides typography,
        LocalMemoarShapes provides shapes,
        content = content
    )
}

object MemoarTheme {
    val colors: MemoarColorScheme
        @Composable
        @ReadOnlyComposable
        get() = LocalMemoarColors.current

    val typography: MemoarTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalMemoarTypography.current

    val shapes: MemoarShapes
        @Composable
        @ReadOnlyComposable
        get() = LocalMemoarShapes.current
}
