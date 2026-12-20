package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object AppDateUtils {
    private val isoFormat: ThreadLocal<SimpleDateFormat> = ThreadLocal.withInitial {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            isLenient = false
        }
    }

    private val displayFormat: ThreadLocal<SimpleDateFormat> = ThreadLocal.withInitial {
        SimpleDateFormat("d MMMM yyyy", Locale.getDefault())
    }

    private val shortDisplayFormat: ThreadLocal<SimpleDateFormat> = ThreadLocal.withInitial {
        SimpleDateFormat("d MMM yyyy", Locale.getDefault())
    }

    private val headerDateFormat: ThreadLocal<SimpleDateFormat> = ThreadLocal.withInitial {
        SimpleDateFormat("EEEE, d MMMM", Locale.getDefault())
    }

    fun todayIso(): String = isoFormat.get()!!.format(Date())

    fun todayHeaderDisplay(): String = headerDateFormat.get()!!.format(Date())

    fun parseIso(dateString: String): Date? {
        return try {
            isoFormat.get()!!.parse(dateString)
        } catch (_: Exception) {
            null
        }
    }

    fun formatDisplay(dateString: String): String {
        val parsed = parseIso(dateString) ?: return dateString
        return displayFormat.get()!!.format(parsed)
    }

    fun formatShort(dateString: String): String {
        val parsed = parseIso(dateString) ?: return dateString
        return shortDisplayFormat.get()!!.format(parsed)
    }

    fun utcMillisToIso(utcMillis: Long): String {
        val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = utcMillis
        }
        val localCal = Calendar.getInstance().apply {
            clear()
            set(
                utcCal.get(Calendar.YEAR),
                utcCal.get(Calendar.MONTH),
                utcCal.get(Calendar.DAY_OF_MONTH),
                12,
                0,
                0,
            )
        }
        return isoFormat.get()!!.format(localCal.time)
    }

    fun isoToUtcMillis(dateString: String): Long? {
        val parsed = parseIso(dateString) ?: return null
        val localCal = Calendar.getInstance().apply { time = parsed }
        return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(
                localCal.get(Calendar.YEAR),
                localCal.get(Calendar.MONTH),
                localCal.get(Calendar.DAY_OF_MONTH),
                0,
                0,
                0,
            )
        }.timeInMillis
    }

    fun addDays(dateString: String, days: Int): String? {
        val parsed = parseIso(dateString) ?: return null
        val cal = Calendar.getInstance().apply {
            time = parsed
            set(Calendar.HOUR_OF_DAY, 12)
            add(Calendar.DAY_OF_MONTH, days)
        }
        return isoFormat.get()!!.format(cal.time)
    }

    fun daysBetween(fromIso: String, toIso: String): Int? {
        val from = parseIso(fromIso) ?: return null
        val to = parseIso(toIso) ?: return null
        val fromCal = Calendar.getInstance().apply {
            time = from
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val toCal = Calendar.getInstance().apply {
            time = to
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val diffMillis = toCal.timeInMillis - fromCal.timeInMillis
        return (diffMillis / (1000L * 60L * 60L * 24L)).toInt()
    }
}
