package ie.setu.services

import ie.setu.domain.Goal
import ie.setu.domain.Progress
import ie.setu.domain.repository.ActivityDAO
import ie.setu.domain.repository.GoalDAO
import ie.setu.domain.repository.GoalRepository
import org.joda.time.LocalDate

class GoalService(
    private val goals: GoalRepository = GoalDAO(),
    private val activities: ActivityDAO = ActivityDAO()
) {

    fun list(userId: Int): List<Goal> = goals.findByUserId(userId)

    fun get(goalId: Int, userId: Int): Goal =
        goals.findById(goalId)?.takeIf { it.userId == userId }
            ?: throw NoSuchElementException("Goal not found")

    fun create(goal: Goal, userId: Int): Goal {
        validate(goal)
        return goals.save(goal.copy(userId = userId))
    }

    fun update(goalId: Int, goal: Goal, userId: Int) {
        get(goalId, userId)
        validate(goal)
        goals.update(goal.copy(id = goalId, userId = userId))
    }

    fun delete(goalId: Int, userId: Int) {
        get(goalId, userId)
        goals.delete(goalId)
    }

    fun progress(goalId: Int, userId: Int, today: LocalDate = LocalDate.now()): Progress =
        ProgressCalculator.calculate(get(goalId, userId), activities.findByUserId(userId), today)

    private fun validate(goal: Goal) {
        require(goal.title.isNotBlank() && goal.title.length <= 100) { "Title is required (max 100 characters)" }
        require(goal.target > 0) { "Target must be greater than zero" }
        require(!goal.endDate.isBefore(goal.startDate)) { "End date cannot be before start date" }
        require(!goal.endDate.isAfter(goal.startDate.plusYears(1))) { "A goal can last at most one year" }
    }
}
