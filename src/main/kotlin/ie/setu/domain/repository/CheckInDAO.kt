package ie.setu.domain.repository

import ie.setu.domain.db.CheckIns
import org.jetbrains.exposed.sql.SortOrder
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.joda.time.LocalDate

class CheckInDAO {

    fun save(userId: Int, date: LocalDate, soreness: Int) {
        transaction {
            CheckIns.insert {
                it[CheckIns.userId] = userId
                it[day] = date.toDateTimeAtStartOfDay()
                it[CheckIns.soreness] = soreness
            }
        }
    }

    fun latestSoreness(userId: Int, since: LocalDate): Int? = transaction {
        CheckIns.selectAll()
            .where { CheckIns.userId eq userId }
            .orderBy(CheckIns.id, SortOrder.DESC)
            .limit(1)
            .firstOrNull()
            ?.takeIf { !it[CheckIns.day].toLocalDate().isBefore(since) }
            ?.get(CheckIns.soreness)
    }
}
