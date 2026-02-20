package com.memoar.app.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.memoar.app.presentation.theme.MemoarTheme

private val gratitudeChips = listOf(
    "A person" to "Today I'm grateful for a person: ",
    "An experience" to "Today I'm grateful for an experience: ",
    "Something I have" to "Today I'm grateful for something I have: ",
    "Something I learned" to "Today I'm grateful for something I learned: ",
    "My health" to "Today I'm grateful for my health: ",
    "A small moment" to "Today I'm grateful for a small moment: "
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GratitudeField(
    text: String,
    onTextChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        TextField(
            value = text,
            onValueChange = onTextChange,
            placeholder = {
                Text(
                    "Today I'm grateful for...",
                    color = MemoarTheme.colors.onSurfaceVariant
                )
            },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MemoarTheme.colors.surfaceVariant,
                unfocusedContainerColor = MemoarTheme.colors.surfaceVariant,
                focusedTextColor = MemoarTheme.colors.onBackground,
                unfocusedTextColor = MemoarTheme.colors.onBackground,
                cursorColor = MemoarTheme.colors.primary,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            ),
            textStyle = MemoarTheme.typography.body,
            maxLines = 3,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 120.dp)
                .clip(MemoarTheme.shapes.large)
        )

        Spacer(modifier = Modifier.height(16.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            gratitudeChips.forEach { (label, prefix) ->
                PromptChip(
                    text = label,
                    isSelected = text.startsWith(prefix),
                    onClick = {
                        if (text.startsWith(prefix)) {
                            onTextChange("")
                        } else {
                            onTextChange(prefix)
                        }
                    }
                )
            }
        }
    }
}
