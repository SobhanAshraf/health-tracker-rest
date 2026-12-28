package ie.setu.domain

import org.joda.time.LocalDate

enum class Metric { DURATION, CALORIES, SESSIONS }

data class Goal(
    val id: Int = 0,
    val userId: Int = 0,
    val title: String,
    val metric: Metric,
    val target: Double,
    val startDate: LocalDate,
    val endDate: LocalDate
)
