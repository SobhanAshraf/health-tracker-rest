package ie.setu.domain.db

import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.jodatime.date

object Goals : Table("goals") {
    val id = integer("id").autoIncrement()
    val userId = integer("user_id").references(Users.id, onDelete = ReferenceOption.CASCADE)
    val title = varchar("title", 100)
    val metric = varchar("metric", 20)
    val target = double("target_value")
    val startDate = date("start_date")
    val endDate = date("end_date")

    override val primaryKey = PrimaryKey(id, name = "PK_Goals_ID")
}
