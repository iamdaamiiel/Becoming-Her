package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val points: Int = 5,
    val done: Boolean = false,
    val sortOrder: Int = 0,
)

@Entity(tableName = "period_entries")
data class PeriodEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val startDate: String,
    val endDate: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "symptom_logs")
data class SymptomLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val date: String,
    val mood: String,
    val symptomsCsv: String,
    val notes: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "app_state")
data class AppStateEntity(
    @PrimaryKey val id: Int = 1,
    val lastDate: String,
    val reward: String = "",
    val faithMorningPrayer: Boolean = false,
    val faithBibleReading: Boolean = false,
    val faithQuietTime: Boolean = false,
    val faithEveningPrayer: Boolean = false,
    val faithNote: String = "",
    val waterCount: Int = 0,
    val waterGoal: Int = 8,
    val tookVitamin: Boolean = false,
    val exercised: Boolean = false,
    val exerciseNote: String = "",
    val cycleLengthDays: Int = 28,
    val periodLengthDays: Int = 5,
    val gratitudeNote: String = "",
)
