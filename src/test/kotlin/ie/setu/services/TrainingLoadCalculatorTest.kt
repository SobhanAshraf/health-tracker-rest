package ie.setu.services

import ie.setu.domain.Activity
import ie.setu.domain.LoadStatus
import org.joda.time.DateTime
import org.joda.time.LocalDate
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class TrainingLoadCalculatorTest {

    private val today = LocalDate(2026, 6, 30)

    private fun activity(daysAgo: Int, minutes: Double): Activity {
        val date = today.minusDays(daysAgo)
        return Activity(0, "Run", minutes, 100, DateTime(date.year, date.monthOfYear, date.dayOfMonth, 12, 0), 1)
    }

    private val usualWeeks = listOf(7, 14, 21, 28).map { activity(it, 100.0) }

    @Test
    fun `same as usual is ok`() {
        val result = TrainingLoadCalculator.calculate(usualWeeks + activity(0, 100.0), null, today)

        assertEquals(LoadStatus.OK, result.status)
        assertEquals(30.0, result.safeMinutesLeft, 0.01)
    }

    @Test
    fun `big jump is high with no safe minutes`() {
        val result = TrainingLoadCalculator.calculate(usualWeeks + activity(0, 200.0), null, today)

        assertEquals(LoadStatus.HIGH, result.status)
        assertEquals(0.0, result.safeMinutesLeft, 0.01)
    }

    @Test
    fun `soreness lowers the limit`() {
        val result = TrainingLoadCalculator.calculate(usualWeeks + activity(0, 120.0), 4, today)

        assertEquals(LoadStatus.HIGH, result.status)
    }

    @Test
    fun `doing much less is low`() {
        val result = TrainingLoadCalculator.calculate(usualWeeks, null, today)

        assertEquals(LoadStatus.LOW, result.status)
    }

    @Test
    fun `no earlier weeks means not enough data`() {
        val result = TrainingLoadCalculator.calculate(listOf(activity(0, 60.0)), null, today)

        assertEquals(LoadStatus.NOT_ENOUGH_DATA, result.status)
    }
}
