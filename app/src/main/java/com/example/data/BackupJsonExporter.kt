package com.example.data

import org.json.JSONArray
import org.json.JSONObject

object BackupJsonExporter {
    fun buildJson(
        state: AppStateEntity,
        tasks: List<TaskEntity>,
        periods: List<PeriodEntryEntity>,
        symptoms: List<SymptomLogEntity>,
    ): String {
        val root = JSONObject().apply {
            put("app", "Becoming Her")
            put("date", state.lastDate)
            put("reward", state.reward)
            put("water", state.waterCount)
            put("waterGoal", state.waterGoal)
            put("vitamin", state.tookVitamin)
            put("exercise", state.exercised)
            put("exerciseNote", state.exerciseNote)
            put("faithNote", state.faithNote)
            put("cycleLength", state.cycleLengthDays)
            put("periodLength", state.periodLengthDays)
            put("gratitude", state.gratitudeNote)

            put("faith", JSONObject().apply {
                put("prayer", state.faithMorningPrayer)
                put("bible", state.faithBibleReading)
                put("quiet", state.faithQuietTime)
                put("evening", state.faithEveningPrayer)
            })

            put("tasks", JSONArray().apply {
                tasks.forEach { t ->
                    put(JSONObject().apply {
                        put("id", t.id)
                        put("name", t.name)
                        put("points", t.points)
                        put("done", t.done)
                    })
                }
            })

            put("periods", JSONArray().apply {
                periods.forEach { p ->
                    put(JSONObject().apply {
                        put("start", p.startDate)
                        put("end", p.endDate ?: "")
                    })
                }
            })

            put("symptoms", JSONArray().apply {
                symptoms.forEach { s ->
                    val itemsArray = JSONArray().apply {
                        s.symptomsCsv.split(",")
                            .map { it.trim() }
                            .filter { it.isNotEmpty() }
                            .forEach { put(it) }
                    }
                    put(JSONObject().apply {
                        put("date", s.date)
                        put("mood", s.mood)
                        put("items", itemsArray)
                        put("notes", s.notes)
                    })
                }
            })
        }
        return root.toString(2)
    }
}
