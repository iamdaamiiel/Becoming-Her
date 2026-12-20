package com.example.data

import kotlinx.coroutines.flow.Flow

class BecomingHerRepository(private val dao: BecomingHerDao) {

    val tasks: Flow<List<TaskEntity>> = dao.observeTasks()
    val appState: Flow<AppStateEntity?> = dao.observeAppState()
    val periodEntries: Flow<List<PeriodEntryEntity>> = dao.observePeriodEntries()
    val symptomLogs: Flow<List<SymptomLogEntity>> = dao.observeSymptomLogs()

    suspend fun ensureInitializedAndDailyReset() {
        val today = AppDateUtils.todayIso()
        val existing = dao.getAppStateOnce()
        val existingTasks = dao.getTasksOnce()

        if (existing == null) {
            dao.upsertAppState(AppStateEntity(id = 1, lastDate = today))
            if (existingTasks.isEmpty()) {
                dao.insertTasks(defaultTasks())
            }
            return
        }

        if (existing.lastDate != today) {
            dao.resetAllTasksDone()
            dao.upsertAppState(
                existing.copy(
                    lastDate = today,
                    waterCount = 0,
                    faithMorningPrayer = false,
                    faithBibleReading = false,
                    faithQuietTime = false,
                    faithEveningPrayer = false,
                    tookVitamin = false,
                    exercised = false,
                ),
            )
        }
    }

    suspend fun addTask(name: String, points: Int) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        val nextOrder = dao.getMaxTaskOrder() + 1
        dao.insertTask(
            TaskEntity(
                name = trimmed,
                points = points.coerceIn(1, 100),
                done = false,
                sortOrder = nextOrder,
            ),
        )
    }

    suspend fun toggleTask(task: TaskEntity, checked: Boolean) {
        dao.updateTask(task.copy(done = checked))
    }

    suspend fun deleteTask(taskId: Long) {
        dao.deleteTaskById(taskId)
    }

    suspend fun updateAppState(transform: (AppStateEntity) -> AppStateEntity) {
        val current = dao.getAppStateOnce() ?: AppStateEntity(id = 1, lastDate = AppDateUtils.todayIso())
        dao.upsertAppState(transform(current))
    }

    suspend fun addPeriodEntry(startDate: String, endDate: String?) {
        dao.insertPeriodEntry(
            PeriodEntryEntity(
                startDate = startDate,
                endDate = endDate?.takeIf { it.isNotBlank() },
            ),
        )
    }

    suspend fun deletePeriodEntry(entryId: Long) {
        dao.deletePeriodEntryById(entryId)
    }

    suspend fun addSymptomLog(mood: String, symptoms: List<String>, notes: String) {
        dao.insertSymptomLog(
            SymptomLogEntity(
                date = AppDateUtils.todayIso(),
                mood = mood,
                symptomsCsv = symptoms.joinToString(", "),
                notes = notes.trim(),
            ),
        )
    }

    suspend fun deleteSymptomLog(logId: Long) {
        dao.deleteSymptomLogById(logId)
    }

    suspend fun buildBackupJson(): String {
        val state = dao.getAppStateOnce() ?: AppStateEntity(id = 1, lastDate = AppDateUtils.todayIso())
        val allTasks = dao.getTasksOnce()
        val allPeriods = dao.getPeriodEntriesOnce()
        val allSymptoms = dao.getSymptomLogsOnce()
        return BackupJsonExporter.buildJson(state, allTasks, allPeriods, allSymptoms)
    }

    suspend fun clearAllAndReset() {
        dao.deleteAllTasks()
        dao.clearPeriodEntries()
        dao.clearSymptomLogs()
        dao.clearAppState()
        dao.upsertAppState(AppStateEntity(id = 1, lastDate = AppDateUtils.todayIso()))
        dao.insertTasks(defaultTasks())
    }

    companion object {
        fun defaultTasks(): List<TaskEntity> = listOf(
            TaskEntity(name = "Make my bed", points = 5, sortOrder = 1),
            TaskEntity(name = "Have my morning prayer", points = 10, sortOrder = 2),
            TaskEntity(name = "Read my Bible", points = 10, sortOrder = 3),
            TaskEntity(name = "Take my vitamins", points = 5, sortOrder = 4),
            TaskEntity(name = "Exercise or stretch", points = 10, sortOrder = 5),
            TaskEntity(name = "Drink enough water", points = 5, sortOrder = 6),
        )
    }
}
