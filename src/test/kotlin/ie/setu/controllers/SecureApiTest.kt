package ie.setu.controllers

import ie.setu.config.ServerConfig
import ie.setu.domain.db.Activities
import ie.setu.domain.db.CheckIns
import ie.setu.domain.db.Goals
import ie.setu.domain.db.Users
import ie.setu.domain.repository.UserDAO
import ie.setu.utils.jsonObjectMapper
import kong.unirest.core.Unirest
import kong.unirest.core.UnirestInstance
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction
import org.joda.time.LocalDate
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class SecureApiTest {

    private val app by lazy { ServerConfig(secured = true, port = 0).startJavalinService() }
    private val origin by lazy { "http://localhost:${app.port()}" }
    private val json = jsonObjectMapper()

    @BeforeAll
    fun setup() {
        Database.connect("jdbc:h2:mem:secure;DB_CLOSE_DELAY=-1", "org.h2.Driver", "sa", "")
        transaction { SchemaUtils.create(Users, Activities, Goals, CheckIns) }
    }

    @AfterAll
    fun tearDown() {
        app.stop()
    }

    private fun register(client: UnirestInstance, email: String): Int {
        val response = client.post("$origin/api/auth/register")
            .body("""{"name":"Tester","email":"$email","password":"password123"}""")
            .asString()
        assertEquals(201, response.status)
        return json.readTree(response.body)["id"].asInt()
    }

    private fun goalBody(target: Int) = """{"title":"Run","metric":"DURATION","target":$target,
        "startDate":"${LocalDate.now()}","endDate":"${LocalDate.now().plusDays(6)}"}"""

    @Test
    fun `api requires login`() {
        Unirest.spawnInstance().use { client ->
            assertEquals(401, client.get("$origin/api/goals").asString().status)
        }
    }

    @Test
    fun `password is stored hashed and login logout work`() {
        Unirest.spawnInstance().use { client ->
            register(client, "hash@test.com")
            assertNotEquals("password123", UserDAO().findPasswordHash("hash@test.com"))

            assertEquals(204, client.post("$origin/api/auth/logout").asString().status)
            assertEquals(401, client.get("$origin/api/auth/me").asString().status)

            val wrong = client.post("$origin/api/auth/login")
                .body("""{"email":"hash@test.com","password":"wrong-password"}""").asString()
            assertEquals(401, wrong.status)

            val right = client.post("$origin/api/auth/login")
                .body("""{"email":"hash@test.com","password":"password123"}""").asString()
            assertEquals(200, right.status)
            assertEquals(200, client.get("$origin/api/auth/me").asString().status)
        }
    }

    @Test
    fun `users only see their own data`() {
        Unirest.spawnInstance().use { alice ->
            Unirest.spawnInstance().use { bob ->
                val aliceId = register(alice, "alice@test.com")
                register(bob, "bob@test.com")
                val created = alice.post("$origin/api/goals").body(goalBody(100)).asString()
                val goalId = json.readTree(created.body)["id"].asInt()

                assertEquals(403, bob.get("$origin/api/users/$aliceId").asString().status)
                assertEquals(403, bob.get("$origin/api/users").asString().status)
                assertEquals(404, bob.get("$origin/api/goals/$goalId/progress").asString().status)
                assertEquals(404, bob.delete("$origin/api/goals/$goalId").asString().status)
            }
        }
    }

    @Test
    fun `goal progress updates when an activity is added`() {
        Unirest.spawnInstance().use { client ->
            val userId = register(client, "progress@test.com")
            val created = client.post("$origin/api/goals").body(goalBody(100)).asString()
            assertEquals(201, created.status)
            val goalId = json.readTree(created.body)["id"].asInt()

            val activity = client.post("$origin/api/activities")
                .body("""{"description":"Run","duration":25,"calories":200,
                    "started":"${LocalDate.now().toDateTimeAtStartOfDay()}","userId":$userId}""")
                .asString()
            assertEquals(201, activity.status)

            val progress = client.get("$origin/api/goals/$goalId/progress").asString()
            assertEquals(25.0, json.readTree(progress.body)["percentage"].asDouble(), 0.01)

            assertEquals(204, client.patch("$origin/api/goals/$goalId").body(goalBody(50)).asString().status)
            assertEquals(204, client.delete("$origin/api/goals/$goalId").asString().status)
        }
    }

    @Test
    fun `invalid input returns 400`() {
        Unirest.spawnInstance().use { client ->
            register(client, "invalid@test.com")

            assertEquals(400, client.post("$origin/api/goals").body(goalBody(-1)).asString().status)
            assertEquals(400, client.post("$origin/api/goals").body("{}").asString().status)
            assertEquals(400, client.post("$origin/api/check-ins").body("""{"soreness":9}""").asString().status)
            assertEquals(201, client.post("$origin/api/check-ins").body("""{"soreness":2}""").asString().status)
            assertEquals(200, client.get("$origin/api/training-load").asString().status)
        }
    }
}
