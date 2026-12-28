package ie.setu.services

import ie.setu.domain.Goal
import ie.setu.domain.Metric
import ie.setu.domain.repository.ActivityDAO
import ie.setu.domain.repository.GoalRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.joda.time.LocalDate
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

class GoalServiceTest {

    private val repository = mockk<GoalRepository>(relaxUnitFun = true)
    private val service = GoalService(repository, mockk<ActivityDAO>())
    private val goal = Goal(
        id = 1, userId = 1, title = "Run", metric = Metric.DURATION, target = 100.0,
        startDate = LocalDate(2026, 6, 1), endDate = LocalDate(2026, 6, 30)
    )

    @Test
    fun `another user cannot delete a goal`() {
        every { repository.findById(1) } returns goal

        assertThrows(NoSuchElementException::class.java) { service.delete(1, userId = 2) }
        verify(exactly = 0) { repository.delete(any()) }
    }

    @Test
    fun `zero target is rejected`() {
        assertThrows(IllegalArgumentException::class.java) { service.create(goal.copy(target = 0.0), 1) }
        verify(exactly = 0) { repository.save(any()) }
    }

    @Test
    fun `end date before start date is rejected`() {
        val invalid = goal.copy(endDate = goal.startDate.minusDays(1))

        assertThrows(IllegalArgumentException::class.java) { service.create(invalid, 1) }
    }
}
