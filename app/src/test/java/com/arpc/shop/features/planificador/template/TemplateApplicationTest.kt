package com.arpc.shop.features.planificador.template

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TemplateApplicationTest {

    @Test
    fun mapTemplateDaysToDates_cyclicMapping3DaysOver7Dates() {
        val selectedDates = listOf(100L, 200L, 300L, 400L, 500L, 600L, 700L)
        val result = mapTemplateDaysToDates(templateDayCount = 3, selectedDates = selectedDates)

        assertEquals(7, result.size)
        assertEquals(0, result[0].second)
        assertEquals(1, result[1].second)
        assertEquals(2, result[2].second)
        assertEquals(0, result[3].second)
        assertEquals(1, result[4].second)
        assertEquals(2, result[5].second)
        assertEquals(0, result[6].second)
    }

    @Test
    fun mapTemplateDaysToDates_sortsDatesAndRemovesDuplicates() {
        val unsortedWithDuplicates = listOf(300L, 100L, 200L, 100L, 300L)
        val result = mapTemplateDaysToDates(templateDayCount = 2, selectedDates = unsortedWithDuplicates)

        assertEquals(3, result.size)
        assertEquals(100L, result[0].first)
        assertEquals(0, result[0].second)

        assertEquals(200L, result[1].first)
        assertEquals(1, result[1].second)

        assertEquals(300L, result[2].first)
        assertEquals(0, result[2].second)
    }

    @Test
    fun mapTemplateDaysToDates_returnsEmptyWhenTemplateDayCountIsZeroOrNegative() {
        val resultZero = mapTemplateDaysToDates(templateDayCount = 0, selectedDates = listOf(100L, 200L))
        assertTrue(resultZero.isEmpty())

        val resultNeg = mapTemplateDaysToDates(templateDayCount = -1, selectedDates = listOf(100L, 200L))
        assertTrue(resultNeg.isEmpty())
    }

    @Test
    fun mapTemplateDaysToDates_returnsEmptyWhenSelectedDatesIsEmpty() {
        val result = mapTemplateDaysToDates(templateDayCount = 5, selectedDates = emptyList())
        assertTrue(result.isEmpty())
    }

    @Test
    fun mapTemplateDaysToDates_singleDateReturnsIndexZero() {
        val result = mapTemplateDaysToDates(templateDayCount = 4, selectedDates = listOf(1000L))

        assertEquals(1, result.size)
        assertEquals(1000L, result[0].first)
        assertEquals(0, result[0].second)
    }
}
