package ie.setu.domain.db

import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.jodatime.date

object CheckIns : Table("check_ins") {
    val id = integer("id").autoIncrement()
    val userId = integer("user_id").references(Users.id, onDelete = ReferenceOption.CASCADE)
    val day = date("check_in_date")
    val soreness = integer("soreness")

    override val primaryKey = PrimaryKey(id, name = "PK_CheckIns_ID")
}
