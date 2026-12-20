package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDateUtils
import com.example.data.AppStateEntity
import com.example.data.BecomingHerDatabase
import com.example.data.BecomingHerRepository
import com.example.data.PeriodEntryEntity
import com.example.data.ScriptureLibrary
import com.example.data.SymptomLogEntity
import com.example.data.TaskEntity
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab(val label: String) {
    TODAY("Today"),
    FAITH("My Faith"),
    WELLNESS("Wellness"),
    CYCLE("My Cycle"),
    JOURNAL("Journal"),
}

data class BecomingHerUiState(
    val isLoading: Boolean = true,
    val selectedTab: AppTab = AppTab.TODAY,
    val headerDate: String = AppDateUtils.todayHeaderDisplay(),
    val tasks: List<TaskEntity> = emptyList(),
    val completedCount: Int = 0,
    val totalTasks: Int = 0,
    val progressPercent: Int = 0,
    val pointsEarned: Int = 0,
    val appState: AppStateEntity = AppStateEntity(id = 1, lastDate = AppDateUtils.todayIso()),
    val scriptureIndex: Int = 0,
    val periodEntries: List<PeriodEntryEntity> = emptyList(),
    val symptomLogs: List<SymptomLogEntity> = emptyList(),
    val estimatedNextPeriodIso: String? = null,
    val daysUntilNextPeriod: Int? = null,
)

class BecomingHerViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: BecomingHerRepository

    private val selectedTab = MutableStateFlow(AppTab.TODAY)
    private val scriptureIndex = MutableStateFlow(0)
    private val initialized = MutableStateFlow(false)

    private val _events = MutableSharedFlow<String>()
    val events: SharedFlow<String> = _events.asSharedFlow()

    val uiState: StateFlow<BecomingHerUiState>

    init {
        val db = BecomingHerDatabase.getInstance(application)
        repository = BecomingHerRepository(db.dao())

        viewModelScope.launch {
            repository.ensureInitializedAndDailyReset()
            initialized.value = true
        }

        uiState = combine(
            initialized,
            selectedTab,
            scriptureIndex,
            repository.tasks,
            combine(
                repository.appState,
                repository.periodEntries,
                repository.symptomLogs,
            ) { state, periods, symptoms -> Triple(state, periods, symptoms) },
        ) { isReady, tab, sIdx, tasks, triple ->
            val state = triple.first ?: AppStateEntity(id = 1, lastDate = AppDateUtils.todayIso())
            val periods = triple.second
            val symptoms = triple.third

            val completed = tasks.count { it.done }
            val total = tasks.size
            val pct = if (total > 0) ((completed * 100f) / total).toInt().coerceIn(0, 100) else 0
            val points = tasks.filter { it.done }.sumOf { it.points }

            val latestPeriod = periods.firstOrNull()
            val nextPeriodIso = latestPeriod?.let {
                AppDateUtils.addDays(it.startDate, state.cycleLengthDays)
            }
            val daysUntil = nextPeriodIso?.let {
                AppDateUtils.daysBetween(AppDateUtils.todayIso(), it)
            }

            BecomingHerUiState(
                isLoading = !isReady,
                selectedTab = tab,
                headerDate = AppDateUtils.todayHeaderDisplay(),
                tasks = tasks,
                completedCount = completed,
                totalTasks = total,
                progressPercent = pct,
                pointsEarned = points,
                appState = state,
                scriptureIndex = sIdx.mod(ScriptureLibrary.verses.size),
                periodEntries = periods,
                symptomLogs = symptoms,
                estimatedNextPeriodIso = nextPeriodIso,
                daysUntilNextPeriod = daysUntil,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = BecomingHerUiState(),
        )
    }

    fun selectTab(tab: AppTab) {
        selectedTab.value = tab
    }

    fun previousScripture() {
        scriptureIndex.value = (scriptureIndex.value - 1).mod(ScriptureLibrary.verses.size)
    }

    fun nextScripture() {
        scriptureIndex.value = (scriptureIndex.value + 1).mod(ScriptureLibrary.verses.size)
    }

    fun addTask(name: String, points: Int) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            repository.addTask(trimmed, points)
        }
    }

    fun toggleTask(task: TaskEntity, checked: Boolean) {
        viewModelScope.launch {
            repository.toggleTask(task, checked)
        }
    }

    fun deleteTask(taskId: Long) {
        viewModelScope.launch {
            repository.deleteTask(taskId)
        }
    }

    fun saveReward(reward: String) {
        viewModelScope.launch {
            repository.updateAppState { it.copy(reward = reward.trim()) }
            _events.emit("Reward saved.")
        }
    }

    fun toggleFaithItem(key: String, checked: Boolean) {
        viewModelScope.launch {
            repository.updateAppState { state ->
                when (key) {
                    "prayer" -> state.copy(faithMorningPrayer = checked)
                    "bible" -> state.copy(faithBibleReading = checked)
                    "quiet" -> state.copy(faithQuietTime = checked)
                    "evening" -> state.copy(faithEveningPrayer = checked)
                    else -> state
                }
            }
        }
    }

    fun saveFaithNote(note: String) {
        viewModelScope.launch {
            repository.updateAppState { it.copy(faithNote = note.trim()) }
            _events.emit("Reflection saved on this device.")
        }
    }

    fun addWaterGlass() {
        viewModelScope.launch {
            repository.updateAppState { it.copy(waterCount = (it.waterCount + 1).coerceAtMost(50)) }
        }
    }

    fun undoWaterGlass() {
        viewModelScope.launch {
            repository.updateAppState { it.copy(waterCount = (it.waterCount - 1).coerceAtLeast(0)) }
        }
    }

    fun saveWaterGoal(goalText: String) {
        val parsed = goalText.trim().toIntOrNull() ?: return
        val clamped = parsed.coerceIn(1, 30)
        viewModelScope.launch {
            repository.updateAppState { it.copy(waterGoal = clamped) }
            _events.emit("Daily water goal updated to $clamped glasses.")
        }
    }

    fun toggleVitamin(checked: Boolean) {
        viewModelScope.launch {
            repository.updateAppState { it.copy(tookVitamin = checked) }
        }
    }

    fun toggleExercise(checked: Boolean) {
        viewModelScope.launch {
            repository.updateAppState { it.copy(exercised = checked) }
        }
    }

    fun saveExerciseNote(note: String) {
        viewModelScope.launch {
            repository.updateAppState { it.copy(exerciseNote = note.trim()) }
            _events.emit("Movement note saved.")
        }
    }

    fun savePeriodEntry(startDate: String, endDate: String?) {
        if (startDate.isBlank()) {
            viewModelScope.launch { _events.emit("Please choose a start date.") }
            return
        }
        if (!endDate.isNullOrBlank() && endDate < startDate) {
            viewModelScope.launch { _events.emit("End date cannot be before start date.") }
            return
        }
        viewModelScope.launch {
            repository.addPeriodEntry(startDate, endDate)
            _events.emit("Period entry saved privately.")
        }
    }

    fun deletePeriodEntry(entryId: Long) {
        viewModelScope.launch {
            repository.deletePeriodEntry(entryId)
            _events.emit("Period entry removed.")
        }
    }

    fun saveCycleSettings(cycleLengthText: String, periodLengthText: String) {
        val cycleLen = (cycleLengthText.trim().toIntOrNull() ?: 28).coerceIn(15, 60)
        val periodLen = (periodLengthText.trim().toIntOrNull() ?: 5).coerceIn(1, 15)
        viewModelScope.launch {
            repository.updateAppState {
                it.copy(cycleLengthDays = cycleLen, periodLengthDays = periodLen)
            }
            _events.emit("Cycle settings updated.")
        }
    }

    fun saveSymptomLog(mood: String, symptoms: List<String>, notes: String) {
        viewModelScope.launch {
            repository.addSymptomLog(mood, symptoms, notes)
            _events.emit("Today's mood & symptom log saved.")
        }
    }

    fun deleteSymptomLog(logId: Long) {
        viewModelScope.launch {
            repository.deleteSymptomLog(logId)
        }
    }

    fun saveGratitude(note: String) {
        viewModelScope.launch {
            repository.updateAppState { it.copy(gratitudeNote = note.trim()) }
            _events.emit("Gratitude saved on this device.")
        }
    }

    suspend fun getExportJson(): String = repository.buildBackupJson()

    fun notifyMessage(message: String) {
        viewModelScope.launch {
            _events.emit(message)
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearAllAndReset()
            _events.emit("All local data cleared.")
        }
    }
}
