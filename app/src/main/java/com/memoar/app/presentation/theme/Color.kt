package com.memoar.app.presentation.theme

import androidx.compose.ui.graphics.Color

// Core palette
val Background = Color(0xFF0F0F14)
val Surface = Color(0xFF1A1A24)
val SurfaceVariant = Color(0xFF242433)
val Primary = Color(0xFFF5C563)
val PrimaryVariant = Color(0xFFD4A843)
val Secondary = Color(0xFFA8B5D6)
val OnBackground = Color(0xFFE8E8F0)
val OnSurface = Color(0xFFC0C0D0)
val OnSurfaceVariant = Color(0xFF808099)
val Success = Color(0xFF7EC8A0)
val Error = Color(0xFFE88B8B)

// Mood colors
val MoodAmazing = Color(0xFFF5C563)
val MoodGood = Color(0xFF7EC8A0)
val MoodOkay = Color(0xFFA8B5D6)
val MoodRough = Color(0xFFC4A882)
val MoodTerrible = Color(0xFF9B8AA0)

data class MemoarColorScheme(
    val background: Color = Background,
    val surface: Color = Surface,
    val surfaceVariant: Color = SurfaceVariant,
    val primary: Color = Primary,
    val primaryVariant: Color = PrimaryVariant,
    val secondary: Color = Secondary,
    val onBackground: Color = OnBackground,
    val onSurface: Color = OnSurface,
    val onSurfaceVariant: Color = OnSurfaceVariant,
    val success: Color = Success,
    val error: Color = Error,
)
