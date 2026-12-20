package com.example

import com.example.data.AppDateUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun cyclePredictionAddsDaysCorrectly() {
        val next = AppDateUtils.addDays("2026-12-01", 28)
        assertEquals("2026-12-29", next)
    }

    @Test
    fun daysBetweenCalculatesDifference() {
        val diff = AppDateUtils.daysBetween("2026-12-01", "2026-12-29")
        assertEquals(28, diff)
    }

    @Test
    fun utcRoundTripPreservesCalendarDate() {
        val millis = AppDateUtils.isoToUtcMillis("2026-11-15")
        assertNotNull(millis)
        val roundTrip = AppDateUtils.utcMillisToIso(millis!!)
        assertEquals("2026-11-15", roundTrip)
    }
}
