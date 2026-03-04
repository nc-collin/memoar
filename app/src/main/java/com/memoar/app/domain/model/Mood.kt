package com.memoar.app.domain.model

import androidx.compose.ui.graphics.Color

enum class Mood(
    val label: String,
    val emoji: String,
    val color: Color,
    val gradientEnd: Color
) {
    AMAZING(
        label       = "Amazing",
        emoji       = "\u2728",
        color       = Color(0xFFE8A87C),
        gradientEnd = Color(0xFFF2CA7E)
    ),
    GOOD(
        label       = "Good",
        emoji       = "\uD83D\uDE0A",
        color       = Color(0xFF7DBEA0),
        gradientEnd = Color(0xFFA8D5BA)
    ),
    OKAY(
        label       = "Okay",
        emoji       = "\uD83D\uDE10",
        color       = Color(0xFF8FA4C4),
        gradientEnd = Color(0xFFB0C4DE)
    ),
    ROUGH(
        label       = "Rough",
        emoji       = "\uD83D\uDE14",
        color       = Color(0xFFC4A67A),
        gradientEnd = Color(0xFFA8947A)
    ),
    TERRIBLE(
        label       = "Terrible",
        emoji       = "\uD83D\uDE1E",
        color       = Color(0xFF9B89A8),
        gradientEnd = Color(0xFF7D7091)
    )
}
