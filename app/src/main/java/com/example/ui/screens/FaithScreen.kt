package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ScriptureLibrary
import com.example.ui.BecomingHerUiState
import com.example.ui.components.CardTitleRow
import com.example.ui.components.EditorialCard
import com.example.ui.components.EditorialCheckRow
import com.example.ui.components.SectionHeading

@Composable
fun FaithScreen(
    uiState: BecomingHerUiState,
    onPrevScripture: () -> Unit,
    onNextScripture: () -> Unit,
    onToggleFaithItem: (String, Boolean) -> Unit,
    onSaveFaithNote: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val verse = ScriptureLibrary.verses[uiState.scriptureIndex]
    val state = uiState.appState
    var reflectionInput by remember { mutableStateOf(state.faithNote) }

    LaunchedEffect(state.faithNote) {
        reflectionInput = state.faithNote
    }

    val devotionItems = listOf(
        Triple("prayer", stringResource(R.string.faith_prayer_morning), state.faithMorningPrayer),
        Triple("bible", stringResource(R.string.faith_bible_reading), state.faithBibleReading),
        Triple("quiet", stringResource(R.string.faith_quiet_time), state.faithQuietTime),
        Triple("evening", stringResource(R.string.faith_prayer_evening), state.faithEveningPrayer),
    )
    val devotionDone = devotionItems.count { it.third }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SectionHeading(
            title = stringResource(R.string.faith_title),
            icon = Icons.Rounded.FavoriteBorder,
        )

        // Hero KJV Scripture Card with delicate geometric arch backdrop
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("scripture_card"),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                val archTint = MaterialTheme.colorScheme.primary.copy(alpha = 0.06f)
                Canvas(modifier = Modifier.matchParentSize()) {
                    drawCircle(
                        color = archTint,
                        radius = size.minDimension * 0.58f,
                        center = Offset(size.width * 0.94f, size.height * 0.92f),
                        style = Stroke(width = 2f),
                    )
                    drawCircle(
                        color = archTint,
                        radius = size.minDimension * 0.36f,
                        center = Offset(size.width * 0.94f, size.height * 0.92f),
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.faith_scripture_label),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onPrevScripture,
                                modifier = Modifier.testTag("prev_scripture_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ChevronLeft,
                                    contentDescription = "Previous scripture",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Text(
                                text = "${uiState.scriptureIndex + 1}/${ScriptureLibrary.verses.size}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            IconButton(
                                onClick = onNextScripture,
                                modifier = Modifier.testTag("next_scripture_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = "Next scripture",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }

                    AnimatedContent(
                        targetState = verse,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "scripture_swap",
                    ) { currentVerse ->
                        Column {
                            Text(
                                text = currentVerse.reference,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = currentVerse.text,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = currentVerse.reflectionPrompt,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        EditorialCard {
            CardTitleRow(
                title = stringResource(R.string.faith_devotion_title),
                icon = Icons.AutoMirrored.Rounded.MenuBook,
                trailing = {
                    Text(
                        text = "$devotionDone/4",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
            )

            Spacer(modifier = Modifier.height(8.dp))

            devotionItems.forEachIndexed { index, (key, label, checked) ->
                EditorialCheckRow(
                    label = label,
                    checked = checked,
                    onCheckedChange = { onToggleFaithItem(key, it) },
                    modifier = Modifier.testTag("faith_item_$key"),
                )
                if (index < devotionItems.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }

        EditorialCard {
            CardTitleRow(
                title = stringResource(R.string.faith_reflection_title),
                icon = Icons.Rounded.EditNote,
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = reflectionInput,
                onValueChange = { reflectionInput = it },
                placeholder = {
                    Text(
                        text = stringResource(R.string.faith_reflection_hint),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                },
                minLines = 3,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("faith_reflection_input"),
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = { onSaveFaithNote(reflectionInput) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("save_faith_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SelfImprovement,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(stringResource(R.string.faith_reflection_save))
                }
            }
        }
    }
}
