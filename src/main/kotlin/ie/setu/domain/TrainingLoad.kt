package ie.setu.domain

enum class LoadStatus { NOT_ENOUGH_DATA, LOW, OK, HIGH }

data class CheckIn(val soreness: Int)

data class TrainingLoad(
    val weeklyMinutes: List<Double>,
    val baseline: Double,
    val ratio: Double?,
    val limit: Double,
    val safeMinutesLeft: Double,
    val status: LoadStatus,
    val advice: String
)
