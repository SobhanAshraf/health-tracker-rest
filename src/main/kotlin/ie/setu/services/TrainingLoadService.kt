package ie.setu.services

import ie.setu.domain.TrainingLoad
import ie.setu.domain.repository.ActivityDAO
import ie.setu.domain.repository.CheckInDAO
import org.joda.time.LocalDate

class TrainingLoadService(
    private val activities: ActivityDAO = ActivityDAO(),
    private val checkIns: CheckInDAO = CheckInDAO()
) {

    fun checkIn(userId: Int, soreness: Int, today: LocalDate = LocalDate.now()) {
        require(soreness in 1..5) { "Soreness must be between 1 and 5" }
        checkIns.save(userId, today, soreness)
    }

    fun trainingLoad(userId: Int, today: LocalDate = LocalDate.now()): TrainingLoad =
        TrainingLoadCalculator.calculate(
            activities.findByUserId(userId),
            checkIns.latestSoreness(userId, today.minusDays(2)),
            today
        )
}
