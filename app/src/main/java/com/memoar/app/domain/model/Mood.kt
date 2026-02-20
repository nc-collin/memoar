package com.memoar.app.domain.model

import androidx.compose.ui.graphics.Color

enum class Mood(
    val label: String,
    val emoji: String,
    val color: Color
) {
    AMAZING("Amazing", "\u2728", Color(0xFFF5C563)),
    GOOD("Good", "\uD83D\uDE0A", Color(0xFF7EC8A0)),
    OKAY("Okay", "\uD83D\uDE10", Color(0xFFA8B5D6)),
    ROUGH("Rough", "\uD83D\uDE14", Color(0xFFC4A882)),
    TERRIBLE("Terrible", "\uD83D\uDE1E", Color(0xFF9B8AA0))
}
