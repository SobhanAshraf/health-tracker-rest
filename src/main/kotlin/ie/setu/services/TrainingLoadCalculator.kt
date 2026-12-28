package ie.setu.services

import ie.setu.domain.Activity
import ie.setu.domain.LoadStatus
import ie.setu.domain.TrainingLoad
import org.joda.time.LocalDate
import kotlin.math.max

object TrainingLoadCalculator {

    private const val NORMAL_LIMIT = 1.3
    private const val TIRED_LIMIT = 1.15
    private const val SORE_LIMIT = 1.0
    private const val LOW_RATIO = 0.8

    fun calculate(activities: List<Activity>, soreness: Int?, today: LocalDate): TrainingLoad {
        val weeks = (4 downTo 0).map { weeksAgo -> minutesInWeek(activities, today.minusWeeks(weeksAgo)) }
        val lastWeek = weeks.last()
        val baseline = weeks.dropLast(1).average()
        val limit = when {
            soreness == null -> NORMAL_LIMIT
            soreness >= 4 -> SORE_LIMIT
            soreness == 3 -> TIRED_LIMIT
            else -> NORMAL_LIMIT
        }
        val ratio = if (baseline > 0) lastWeek / baseline else null
        val status = when {
            ratio == null -> LoadStatus.NOT_ENOUGH_DATA
            ratio > limit -> LoadStatus.HIGH
            ratio < LOW_RATIO -> LoadStatus.LOW
            else -> LoadStatus.OK
        }
        return TrainingLoad(
            weeklyMinutes = weeks,
            baseline = baseline,
            ratio = ratio,
            limit = limit,
            safeMinutesLeft = max(0.0, baseline * limit - lastWeek),
            status = status,
            advice = adviceFor(status)
        )
    }

    private fun minutesInWeek(activities: List<Activity>, lastDay: LocalDate): Double {
        val firstDay = lastDay.minusDays(6)
        return activities
            .filter { val day = it.started.toLocalDate(); !day.isBefore(firstDay) && !day.isAfter(lastDay) }
            .sumOf { it.duration }
    }

    private fun adviceFor(status: LoadStatus) = when (status) {
        LoadStatus.NOT_ENOUGH_DATA -> "Log activities from earlier weeks to get advice."
        LoadStatus.LOW -> "You are doing less than usual. There is room to build up."
        LoadStatus.OK -> "Your training load is steady."
        LoadStatus.HIGH -> "You are ramping up fast. Consider an easier day or rest."
    }
}
