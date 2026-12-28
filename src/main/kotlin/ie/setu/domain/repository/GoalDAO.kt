package ie.setu.domain.repository

import ie.setu.domain.Goal
import ie.setu.domain.Metric
import ie.setu.domain.db.Goals
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.update

interface GoalRepository {
    fun findByUserId(userId: Int): List<Goal>
    fun findById(id: Int): Goal?
    fun save(goal: Goal): Goal
    fun update(goal: Goal)
    fun delete(id: Int)
}

class GoalDAO : GoalRepository {

    override fun findByUserId(userId: Int): List<Goal> = transaction {
        Goals.selectAll().where { Goals.userId eq userId }.map { toGoal(it) }
    }

    override fun findById(id: Int): Goal? = transaction {
        Goals.selectAll().where { Goals.id eq id }.map { toGoal(it) }.firstOrNull()
    }

    override fun save(goal: Goal): Goal = transaction {
        val newId = Goals.insert {
            it[userId] = goal.userId
            it[title] = goal.title
            it[metric] = goal.metric.name
            it[target] = goal.target
            it[startDate] = goal.startDate.toDateTimeAtStartOfDay()
            it[endDate] = goal.endDate.toDateTimeAtStartOfDay()
        } get Goals.id
        goal.copy(id = newId)
    }

    override fun update(goal: Goal) {
        transaction {
            Goals.update({ Goals.id eq goal.id }) {
                it[title] = goal.title
                it[metric] = goal.metric.name
                it[target] = goal.target
                it[startDate] = goal.startDate.toDateTimeAtStartOfDay()
                it[endDate] = goal.endDate.toDateTimeAtStartOfDay()
            }
        }
    }

    override fun delete(id: Int) {
        transaction { Goals.deleteWhere { Goals.id eq id } }
    }

    private fun toGoal(row: ResultRow) = Goal(
        id = row[Goals.id],
        userId = row[Goals.userId],
        title = row[Goals.title],
        metric = Metric.valueOf(row[Goals.metric]),
        target = row[Goals.target],
        startDate = row[Goals.startDate].toLocalDate(),
        endDate = row[Goals.endDate].toLocalDate()
    )
}
