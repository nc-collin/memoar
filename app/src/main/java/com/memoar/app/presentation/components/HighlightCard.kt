package com.memoar.app.presentation.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.memoar.app.domain.model.Category
import com.memoar.app.presentation.theme.MemoarTheme

data class HighlightState(
    val text: String = "",
    val category: Category? = null,
    val photoUri: String? = null,
    val selectedPrompt: String? = null
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HighlightCard(
    state: HighlightState,
    prompts: List<String>,
    onTextChange: (String) -> Unit,
    onCategorySelected: (Category?) -> Unit,
    onPhotoSelected: (Uri?) -> Unit,
    onRemove: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        onPhotoSelected(uri)
    }

    Surface(
        shape = MemoarTheme.shapes.medium,
        color = MemoarTheme.colors.surfaceVariant,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Remove button
            if (onRemove != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(
                        onClick = onRemove,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Remove highlight",
                            tint = MemoarTheme.colors.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Prompt chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(prompts) { prompt ->
                    PromptChip(
                        text = prompt,
                        isSelected = state.selectedPrompt == prompt,
                        onClick = {
                            if (state.selectedPrompt == prompt) {
                                onTextChange("")
                            } else {
                                onTextChange(prompt)
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Text input
            TextField(
                value = state.text,
                onValueChange = onTextChange,
                placeholder = {
                    Text(
                        "What's your highlight?",
                        color = MemoarTheme.colors.onSurfaceVariant
                    )
                },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MemoarTheme.colors.surface,
                    unfocusedContainerColor = MemoarTheme.colors.surface,
                    focusedTextColor = MemoarTheme.colors.onBackground,
                    unfocusedTextColor = MemoarTheme.colors.onBackground,
                    cursorColor = MemoarTheme.colors.primary,
                    focusedIndicatorColor = MemoarTheme.colors.primary,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                textStyle = MemoarTheme.typography.body,
                maxLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MemoarTheme.shapes.small)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Category tags
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Category.entries.forEach { category ->
                    CategoryTag(
                        category = category,
                        isSelected = state.category == category,
                        onClick = {
                            onCategorySelected(
                                if (state.category == category) null else category
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Photo section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (state.photoUri != null) {
                    Box {
                        AsyncImage(
                            model = state.photoUri,
                            contentDescription = "Highlight photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(MemoarTheme.shapes.small)
                        )
                        IconButton(
                            onClick = { onPhotoSelected(null) },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(20.dp)
                                .background(
                                    MemoarTheme.colors.background.copy(alpha = 0.7f),
                                    shape = MemoarTheme.shapes.small
                                )
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Remove photo",
                                tint = MemoarTheme.colors.onBackground,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = { photoPickerLauncher.launch("image/*") },
                    modifier = Modifier
                        .semantics { contentDescription = "Attach photo to highlight" }
                ) {
                    Icon(
                        Icons.Outlined.CameraAlt,
                        contentDescription = null,
                        tint = MemoarTheme.colors.onSurfaceVariant
                    )
                }
            }
        }
    }
}
