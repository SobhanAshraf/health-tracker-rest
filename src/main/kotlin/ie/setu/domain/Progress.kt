package ie.setu.domain

import org.joda.time.LocalDate

enum class GoalStatus { UPCOMING, ON_TRACK, BEHIND, ACHIEVED, MISSED }

data class ChartPoint(val date: LocalDate, val actual: Double?, val ideal: Double, val predicted: Double?)

data class Progress(
    val current: Double,
    val percentage: Double,
    val remaining: Double,
    val requiredPerDay: Double,
    val recentPerDay: Double,
    val status: GoalStatus,
    val predictedDate: LocalDate?,
    val points: List<ChartPoint>
)
