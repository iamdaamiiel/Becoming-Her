package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BecomingHerDao {
    @Query("SELECT * FROM tasks ORDER BY sortOrder ASC, id ASC")
    fun observeTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks ORDER BY sortOrder ASC, id ASC")
    suspend fun getTasksOnce(): List<TaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<TaskEntity>)

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Query("UPDATE tasks SET done = 0")
    suspend fun resetAllTasksDone()

    @Query("DELETE FROM tasks WHERE id = :taskId")
    suspend fun deleteTaskById(taskId: Long)

    @Query("DELETE FROM tasks")
    suspend fun deleteAllTasks()

    @Query("SELECT COALESCE(MAX(sortOrder), 0) FROM tasks")
    suspend fun getMaxTaskOrder(): Int

    @Query("SELECT * FROM app_state WHERE id = 1")
    fun observeAppState(): Flow<AppStateEntity?>

    @Query("SELECT * FROM app_state WHERE id = 1")
    suspend fun getAppStateOnce(): AppStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAppState(state: AppStateEntity)

    @Query("DELETE FROM app_state")
    suspend fun clearAppState()

    @Query("SELECT * FROM period_entries ORDER BY startDate DESC, id DESC")
    fun observePeriodEntries(): Flow<List<PeriodEntryEntity>>

    @Query("SELECT * FROM period_entries ORDER BY startDate DESC, id DESC")
    suspend fun getPeriodEntriesOnce(): List<PeriodEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPeriodEntry(entry: PeriodEntryEntity)

    @Query("DELETE FROM period_entries WHERE id = :entryId")
    suspend fun deletePeriodEntryById(entryId: Long)

    @Query("DELETE FROM period_entries")
    suspend fun clearPeriodEntries()

    @Query("SELECT * FROM symptom_logs ORDER BY date DESC, createdAt DESC")
    fun observeSymptomLogs(): Flow<List<SymptomLogEntity>>

    @Query("SELECT * FROM symptom_logs ORDER BY date DESC, createdAt DESC")
    suspend fun getSymptomLogsOnce(): List<SymptomLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSymptomLog(log: SymptomLogEntity)

    @Query("DELETE FROM symptom_logs WHERE id = :logId")
    suspend fun deleteSymptomLogById(logId: Long)

    @Query("DELETE FROM symptom_logs")
    suspend fun clearSymptomLogs()
}
