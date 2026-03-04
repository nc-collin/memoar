package com.memoar.app.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.memoar.app.domain.model.Mood
import com.memoar.app.presentation.util.MoodAssets

@Composable
fun MoodIcon(
    mood: Mood,
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
    tint: Color = Color.Unspecified,
) {
    Image(
        painter = painterResource(id = MoodAssets.getIconRes(mood)),
        contentDescription = mood.label,
        modifier = modifier.size(size),
        colorFilter = if (tint != Color.Unspecified) ColorFilter.tint(tint) else null,
    )
}
