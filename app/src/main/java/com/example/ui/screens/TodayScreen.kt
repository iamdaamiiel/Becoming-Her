package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.TaskEntity
import com.example.ui.BecomingHerUiState
import com.example.ui.components.CardTitleRow
import com.example.ui.components.EditorialCard
import com.example.ui.components.EditorialCheckRow
import com.example.ui.components.SectionHeading

@Composable
fun TodayScreen(
    uiState: BecomingHerUiState,
    onAddTask: (String, Int) -> Unit,
    onToggleTask: (TaskEntity, Boolean) -> Unit,
    onDeleteTask: (Long) -> Unit,
    onSaveReward: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var newTaskText by remember { mutableStateOf("") }
    var selectedPoints by remember { mutableIntStateOf(5) }
    var rewardInput by remember { mutableStateOf(uiState.appState.reward) }

    LaunchedEffect(uiState.appState.reward) {
        rewardInput = uiState.appState.reward
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SectionHeading(
            title = stringResource(R.string.today_title),
            subtitle = stringResource(R.string.today_subtitle),
            icon = Icons.Rounded.Spa,
        )

        EditorialCard {
            CardTitleRow(
                title = stringResource(R.string.today_checklist_title),
                icon = Icons.Rounded.Checklist,
                trailing = {
                    if (uiState.totalTasks > 0) {
                        Text(
                            text = "${uiState.completedCount}/${uiState.totalTasks}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = newTaskText,
                    onValueChange = { newTaskText = it },
                    placeholder = {
                        Text(
                            text = stringResource(R.string.today_add_task_hint),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("new_task_input"),
                )
                Button(
                    onClick = {
                        if (newTaskText.isNotBlank()) {
                            onAddTask(newTaskText, selectedPoints)
                            newTaskText = ""
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    modifier = Modifier.testTag("add_task_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.today_add_button))
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Points:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                listOf(5, 10, 15).forEach { pts ->
                    FilterChip(
                        selected = selectedPoints == pts,
                        onClick = { selectedPoints = pts },
                        label = { Text("$pts pts") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (uiState.tasks.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Checklist,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.size(34.dp),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.today_empty_tasks),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                uiState.tasks.forEachIndexed { index, task ->
                    EditorialCheckRow(
                        label = task.name,
                        checked = task.done,
                        onCheckedChange = { checked -> onToggleTask(task, checked) },
                        points = task.points,
                        onDelete = { onDeleteTask(task.id) },
                        deleteTestTag = "delete_task_${task.id}",
                        modifier = Modifier.testTag("task_item_${task.id}"),
                    )
                    if (index < uiState.tasks.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }
        }

        EditorialCard {
            CardTitleRow(
                title = stringResource(R.string.today_reward_title),
                icon = Icons.Rounded.CardGiftcard,
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = rewardInput,
                onValueChange = { rewardInput = it },
                placeholder = {
                    Text(
                        text = stringResource(R.string.today_reward_hint),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reward_input"),
            )

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = { onSaveReward(rewardInput) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag("save_reward_button"),
            ) {
                Text(stringResource(R.string.today_reward_save))
            }

            AnimatedVisibility(
                visible = uiState.appState.reward.isNotBlank(),
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = if (uiState.progressPercent >= 100) {
                                Icons.Rounded.CheckCircle
                            } else {
                                Icons.Rounded.CardGiftcard
                            },
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Your reward: ${uiState.appState.reward}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = if (uiState.progressPercent >= 100 && uiState.totalTasks > 0) {
                                    "You completed today's checklist. Enjoy your treat!"
                                } else {
                                    "${uiState.progressPercent}% of today's checklist done."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                    }
                }
            }
        }
    }
}
