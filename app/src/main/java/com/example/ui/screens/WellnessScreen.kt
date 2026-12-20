package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.BecomingHerUiState
import com.example.ui.components.CardTitleRow
import com.example.ui.components.EditorialCard
import com.example.ui.components.EditorialCheckRow
import com.example.ui.components.SectionHeading
import com.example.ui.components.SoftTipCard

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WellnessScreen(
    uiState: BecomingHerUiState,
    onAddWater: () -> Unit,
    onUndoWater: () -> Unit,
    onSaveWaterGoal: (String) -> Unit,
    onToggleVitamin: (Boolean) -> Unit,
    onToggleExercise: (Boolean) -> Unit,
    onSaveExerciseNote: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state = uiState.appState
    var goalInput by remember { mutableStateOf(state.waterGoal.toString()) }
    var exerciseNoteInput by remember { mutableStateOf(state.exerciseNote) }

    LaunchedEffect(state.waterGoal) {
        goalInput = state.waterGoal.toString()
    }
    LaunchedEffect(state.exerciseNote) {
        exerciseNoteInput = state.exerciseNote
    }

    val waterFraction = if (state.waterGoal > 0) {
        (state.waterCount.toFloat() / state.waterGoal.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val animatedWater by animateFloatAsState(
        targetValue = waterFraction,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "water_progress",
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SectionHeading(
            title = stringResource(R.string.wellness_title),
            icon = Icons.Rounded.LocalFlorist,
        )

        EditorialCard {
            CardTitleRow(
                title = stringResource(R.string.wellness_water_title),
                icon = Icons.Rounded.WaterDrop,
                trailing = {
                    val pct = (waterFraction * 100).toInt()
                    Text(
                        text = "$pct%",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                },
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MetricTile(
                    value = state.waterCount.toString(),
                    label = stringResource(R.string.wellness_glasses_logged),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("water_count_metric"),
                )
                MetricTile(
                    value = state.waterGoal.toString(),
                    label = stringResource(R.string.wellness_daily_goal),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("water_goal_metric"),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Animated hydration bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedWater)
                        .height(10.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                )
            }

            // Visual droplet indicators (capped at 12 for compact clarity)
            val visualCount = state.waterGoal.coerceIn(1, 12)
            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                repeat(visualCount) { idx ->
                    val filled = idx < state.waterCount
                    Icon(
                        imageVector = Icons.Rounded.WaterDrop,
                        contentDescription = null,
                        tint = if (filled) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outline
                        },
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = onAddWater,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("add_water_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.wellness_add_glass))
                }
                Button(
                    onClick = onUndoWater,
                    enabled = state.waterCount > 0,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("undo_water_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.wellness_undo))
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.wellness_goal_label),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = goalInput,
                    onValueChange = { value ->
                        if (value.all { it.isDigit() } && value.length <= 2) {
                            goalInput = value
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("water_goal_input"),
                )
                Button(
                    onClick = { onSaveWaterGoal(goalInput) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("save_water_goal_button"),
                ) {
                    Text("Set goal")
                }
            }
        }

        EditorialCard {
            CardTitleRow(
                title = stringResource(R.string.wellness_habits_title),
                icon = Icons.Rounded.DirectionsRun,
            )

            Spacer(modifier = Modifier.height(8.dp))

            EditorialCheckRow(
                label = stringResource(R.string.wellness_vitamin),
                checked = state.tookVitamin,
                onCheckedChange = onToggleVitamin,
                modifier = Modifier.testTag("vitamin_checkbox"),
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            EditorialCheckRow(
                label = stringResource(R.string.wellness_exercise),
                checked = state.exercised,
                onCheckedChange = onToggleExercise,
                modifier = Modifier.testTag("exercise_checkbox"),
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = exerciseNoteInput,
                onValueChange = { exerciseNoteInput = it },
                placeholder = {
                    Text(
                        text = stringResource(R.string.wellness_exercise_note_hint),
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
                    .testTag("exercise_note_input"),
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = { onSaveExerciseNote(exerciseNoteInput) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag("save_exercise_note_button"),
            ) {
                Text("Save note")
            }
        }

        SoftTipCard(
            title = stringResource(R.string.wellness_tip_title),
            body = stringResource(R.string.wellness_tip_body),
            icon = Icons.Rounded.TipsAndUpdates,
        )
    }
}

@Composable
private fun MetricTile(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
