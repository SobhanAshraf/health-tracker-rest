package ie.setu.services

import ie.setu.domain.Activity
import ie.setu.domain.Goal
import ie.setu.domain.GoalStatus
import ie.setu.domain.Metric
import org.joda.time.DateTime
import org.joda.time.LocalDate
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class ProgressCalculatorTest {

    private val start = LocalDate(2026, 6, 1)
    private val goal = Goal(
        title = "Run", metric = Metric.DURATION, target = 100.0,
        startDate = start, endDate = start.plusDays(9)
    )

    private fun activity(date: LocalDate, minutes: Double) =
        Activity(0, "Run", minutes, 100, DateTime(date.year, date.monthOfYear, date.dayOfMonth, 12, 0), 1)

    @Test
    fun `half way with half the target is on track`() {
        val result = ProgressCalculator.calculate(goal, listOf(activity(start, 50.0)), start.plusDays(4))

        assertEquals(50.0, result.percentage, 0.01)
        assertEquals(50.0, result.remaining, 0.01)
        assertEquals(10.0, result.requiredPerDay, 0.01)
        assertEquals(GoalStatus.ON_TRACK, result.status)
    }

    @Test
    fun `below the expected pace is behind`() {
        val result = ProgressCalculator.calculate(goal, listOf(activity(start, 10.0)), start.plusDays(4))

        assertEquals(GoalStatus.BEHIND, result.status)
    }

    @Test
    fun `reaching exactly the target is achieved on that day`() {
        val day = start.plusDays(2)
        val result = ProgressCalculator.calculate(goal, listOf(activity(day, 100.0)), day)

        assertEquals(GoalStatus.ACHIEVED, result.status)
        assertEquals(day, result.predictedDate)
    }

    @Test
    fun `activities outside the goal dates do not count`() {
        val outside = listOf(activity(start.minusDays(1), 500.0), activity(start.plusDays(10), 500.0))

        val result = ProgressCalculator.calculate(goal, outside, start.plusDays(10))

        assertEquals(0.0, result.current, 0.01)
        assertEquals(GoalStatus.MISSED, result.status)
    }

    @Test
    fun `no history means no predicted date`() {
        val result = ProgressCalculator.calculate(goal, emptyList(), start)

        assertNull(result.predictedDate)
    }

    @Test
    fun `future goal is upcoming`() {
        val result = ProgressCalculator.calculate(goal, emptyList(), start.minusDays(1))

        assertEquals(GoalStatus.UPCOMING, result.status)
    }

    @Test
    fun `sessions goal counts activities`() {
        val sessions = goal.copy(metric = Metric.SESSIONS, target = 4.0)

        val result = ProgressCalculator.calculate(sessions, listOf(activity(start, 5.0), activity(start, 90.0)), start)

        assertEquals(2.0, result.current, 0.01)
    }
}
