package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppDateUtils
import com.example.ui.BecomingHerUiState
import com.example.ui.components.CardTitleRow
import com.example.ui.components.EditorialCard
import com.example.ui.components.SectionHeading
import com.example.ui.components.SoftTipCard

private val MOOD_OPTIONS = listOf(
    "😊 Good",
    "🙂 Okay",
    "😐 Neutral",
    "😔 Low",
    "😣 Uncomfortable",
)

private val SYMPTOM_OPTIONS = listOf(
    "Cramps",
    "Headache",
    "Bloating",
    "Acne",
    "Fatigue",
    "Tender breasts",
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CycleScreen(
    uiState: BecomingHerUiState,
    onSavePeriod: (String, String?) -> Unit,
    onDeletePeriod: (Long) -> Unit,
    onSaveCycleSettings: (String, String) -> Unit,
    onSaveSymptomLog: (String, List<String>, String) -> Unit,
    onDeleteSymptomLog: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state = uiState.appState
    var startDateIso by remember { mutableStateOf(AppDateUtils.todayIso()) }
    var endDateIso by remember { mutableStateOf<String?>(null) }
    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }

    var cycleLengthInput by remember { mutableStateOf(state.cycleLengthDays.toString()) }
    var periodLengthInput by remember { mutableStateOf(state.periodLengthDays.toString()) }

    var selectedMood by remember { mutableStateOf(MOOD_OPTIONS.first()) }
    val selectedSymptoms = remember { mutableStateListOf<String>() }
    var cycleNotes by remember { mutableStateOf("") }

    LaunchedEffect(state.cycleLengthDays, state.periodLengthDays) {
        cycleLengthInput = state.cycleLengthDays.toString()
        periodLengthInput = state.periodLengthDays.toString()
    }

    if (showStartPicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = AppDateUtils.isoToUtcMillis(startDateIso),
        )
        DatePickerDialog(
            onDismissRequest = { showStartPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let {
                            startDateIso = AppDateUtils.utcMillisToIso(it)
                        }
                        showStartPicker = false
                    },
                ) {
                    Text("Select")
                }
            },
            dismissButton = {
                TextButton(onClick = { showStartPicker = false }) {
                    Text(stringResource(R.string.journal_cancel))
                }
            },
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (showEndPicker) {
        val initialMillis = endDateIso?.let { AppDateUtils.isoToUtcMillis(it) }
            ?: AppDateUtils.isoToUtcMillis(startDateIso)
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showEndPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let {
                            endDateIso = AppDateUtils.utcMillisToIso(it)
                        }
                        showEndPicker = false
                    },
                ) {
                    Text("Select")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEndPicker = false }) {
                    Text(stringResource(R.string.journal_cancel))
                }
            },
        ) {
            DatePicker(state = pickerState)
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SectionHeading(
            title = stringResource(R.string.cycle_title),
            subtitle = stringResource(R.string.cycle_subtitle),
            icon = Icons.Rounded.Favorite,
        )

        // Estimated Next Period highlight card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("cycle_prediction_card"),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "ESTIMATED NEXT PERIOD",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.height(6.dp))
                val nextIso = uiState.estimatedNextPeriodIso
                if (nextIso == null) {
                    Text(
                        text = stringResource(R.string.cycle_prediction_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                } else {
                    Text(
                        text = AppDateUtils.formatDisplay(nextIso),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    val days = uiState.daysUntilNextPeriod
                    val subtitle = when {
                        days == null -> "Estimate only."
                        days > 1 -> "In $days days  •  Estimate only."
                        days == 1 -> "Tomorrow  •  Estimate only."
                        days == 0 -> "Estimated for today."
                        else -> "${-days} day(s) past estimate  •  Cycles vary naturally."
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        EditorialCard {
            CardTitleRow(
                title = stringResource(R.string.cycle_log_title),
                icon = Icons.Rounded.CalendarMonth,
            )

            Spacer(modifier = Modifier.height(12.dp))

            DateFieldButton(
                label = stringResource(R.string.cycle_start_label),
                value = AppDateUtils.formatDisplay(startDateIso),
                onClick = { showStartPicker = true },
                testTag = "period_start_picker",
            )

            Spacer(modifier = Modifier.height(10.dp))

            DateFieldButton(
                label = stringResource(R.string.cycle_end_label),
                value = endDateIso?.let { AppDateUtils.formatDisplay(it) } ?: "Not set",
                onClick = { showEndPicker = true },
                onClear = if (endDateIso != null) ({ endDateIso = null }) else null,
                testTag = "period_end_picker",
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    onSavePeriod(startDateIso, endDateIso)
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag("save_period_button"),
            ) {
                Text(stringResource(R.string.cycle_save_period))
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (uiState.periodEntries.isEmpty()) {
                Text(
                    text = stringResource(R.string.cycle_no_entry),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Text(
                    text = stringResource(R.string.cycle_history_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.height(6.dp))
                uiState.periodEntries.take(5).forEachIndexed { idx, entry ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        val range = if (!entry.endDate.isNullOrBlank()) {
                            "${AppDateUtils.formatShort(entry.startDate)} – ${AppDateUtils.formatShort(entry.endDate)}"
                        } else {
                            AppDateUtils.formatShort(entry.startDate)
                        }
                        Text(
                            text = range,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(
                            onClick = { onDeletePeriod(entry.id) },
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Remove period entry",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    if (idx < uiState.periodEntries.take(5).lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }
        }

        EditorialCard {
            CardTitleRow(
                title = stringResource(R.string.cycle_settings_title),
                icon = Icons.Rounded.Tune,
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = cycleLengthInput,
                    onValueChange = { if (it.all(Char::isDigit) && it.length <= 2) cycleLengthInput = it },
                    label = { Text("Cycle (days)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("cycle_length_input"),
                )
                OutlinedTextField(
                    value = periodLengthInput,
                    onValueChange = { if (it.all(Char::isDigit) && it.length <= 2) periodLengthInput = it },
                    label = { Text("Period (days)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("period_length_input"),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { onSaveCycleSettings(cycleLengthInput, periodLengthInput) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag("save_cycle_settings_button"),
            ) {
                Text(stringResource(R.string.cycle_save_settings))
            }
        }

        EditorialCard {
            CardTitleRow(
                title = stringResource(R.string.cycle_feeling_title),
                icon = Icons.Rounded.Mood,
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Mood",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                MOOD_OPTIONS.forEach { mood ->
                    FilterChip(
                        selected = selectedMood == mood,
                        onClick = { selectedMood = mood },
                        label = { Text(mood) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Symptoms",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                SYMPTOM_OPTIONS.forEach { symptom ->
                    val isSelected = symptom in selectedSymptoms
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            if (isSelected) selectedSymptoms.remove(symptom)
                            else selectedSymptoms.add(symptom)
                        },
                        label = { Text(symptom) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = cycleNotes,
                onValueChange = { cycleNotes = it },
                placeholder = {
                    Text(
                        text = stringResource(R.string.cycle_notes_hint),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                },
                minLines = 2,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cycle_notes_input"),
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    onSaveSymptomLog(selectedMood, selectedSymptoms.toList(), cycleNotes)
                    selectedSymptoms.clear()
                    cycleNotes = ""
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag("save_symptoms_button"),
            ) {
                Text(stringResource(R.string.cycle_save_symptoms))
            }

            if (uiState.symptomLogs.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Saved check-ins",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.height(6.dp))
                uiState.symptomLogs.take(5).forEach { log ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${AppDateUtils.formatShort(log.date)}  •  ${log.mood}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                if (log.symptomsCsv.isNotBlank()) {
                                    Text(
                                        text = log.symptomsCsv,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    )
                                }
                                if (log.notes.isNotBlank()) {
                                    Text(
                                        text = log.notes,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            IconButton(onClick = { onDeleteSymptomLog(log.id) }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Remove symptom log",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        SoftTipCard(
            title = "Health notice",
            body = stringResource(R.string.cycle_disclaimer),
            icon = Icons.Rounded.Info,
        )
    }
}

@Composable
private fun DateFieldButton(
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onClear: (() -> Unit)? = null,
    testTag: String? = null,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onClick)
                .let { if (testTag != null) it.testTag(testTag) else it },
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f).padding(vertical = 8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = stringResource(R.string.cd_pick_date),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = value,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                if (onClear != null) {
                    IconButton(onClick = onClear) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear date",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}
