package ie.setu.services

import ie.setu.domain.Activity
import ie.setu.domain.ChartPoint
import ie.setu.domain.Goal
import ie.setu.domain.GoalStatus
import ie.setu.domain.Metric
import ie.setu.domain.Progress
import org.joda.time.Days
import org.joda.time.LocalDate
import kotlin.math.ceil
import kotlin.math.max

object ProgressCalculator {

    const val HISTORY_DAYS = 28

    fun calculate(goal: Goal, activities: List<Activity>, today: LocalDate): Progress {
        val daily = activities
            .groupBy { it.started.toLocalDate() }
            .mapValues { (_, list) -> list.sumOf { valueOf(it, goal.metric) } }

        val totalDays = daysBetween(goal.startDate, goal.endDate) + 1
        val elapsedDays = (daysBetween(goal.startDate, today) + 1).coerceIn(0, totalDays)

        var running = 0.0
        var achievedOn: LocalDate? = null
        val actuals = (0 until elapsedDays).map { index ->
            val date = goal.startDate.plusDays(index)
            running += daily[date] ?: 0.0
            if (achievedOn == null && running >= goal.target) achievedOn = date
            running
        }

        val current = running
        val remaining = max(0.0, goal.target - current)
        val recentPerDay = daily
            .filterKeys { !it.isBefore(today.minusDays(HISTORY_DAYS - 1)) && !it.isAfter(today) }
            .values.sum() / HISTORY_DAYS
        val status = when {
            achievedOn != null -> GoalStatus.ACHIEVED
            today.isBefore(goal.startDate) -> GoalStatus.UPCOMING
            today.isAfter(goal.endDate) -> GoalStatus.MISSED
            current >= goal.target * elapsedDays / totalDays -> GoalStatus.ON_TRACK
            else -> GoalStatus.BEHIND
        }
        val isActive = !today.isBefore(goal.startDate) && !today.isAfter(goal.endDate)

        val points = (0 until totalDays).map { index ->
            val date = goal.startDate.plusDays(index)
            ChartPoint(
                date = date,
                actual = actuals.getOrNull(index),
                ideal = goal.target * (index + 1) / totalDays,
                predicted = if (isActive && !date.isBefore(today)) {
                    current + recentPerDay * daysBetween(today, date)
                } else null
            )
        }

        return Progress(
            current = current,
            percentage = current / goal.target * 100,
            remaining = remaining,
            requiredPerDay = remaining / max(totalDays - elapsedDays, 1),
            recentPerDay = recentPerDay,
            status = status,
            predictedDate = achievedOn ?: predict(goal, today, remaining, recentPerDay),
            points = points
        )
    }

    private fun predict(goal: Goal, today: LocalDate, remaining: Double, perDay: Double): LocalDate? {
        if (perDay <= 0.0 || today.isAfter(goal.endDate)) return null
        val from = if (today.isBefore(goal.startDate)) goal.startDate.minusDays(1) else today
        return from.plusDays(ceil(remaining / perDay).toInt())
    }

    private fun valueOf(activity: Activity, metric: Metric) = when (metric) {
        Metric.DURATION -> activity.duration
        Metric.CALORIES -> activity.calories.toDouble()
        Metric.SESSIONS -> 1.0
    }

    private fun daysBetween(from: LocalDate, to: LocalDate) = Days.daysBetween(from, to).days
}
