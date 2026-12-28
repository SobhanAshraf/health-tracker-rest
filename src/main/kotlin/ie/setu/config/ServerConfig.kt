package ie.setu.config

import com.fasterxml.jackson.core.JsonProcessingException
import ie.setu.controllers.AuthController
import ie.setu.controllers.GoalController
import ie.setu.controllers.HealthTrackerController
import ie.setu.controllers.TrainingLoadController
import ie.setu.services.ConflictException
import ie.setu.services.InvalidLoginException
import ie.setu.utils.jsonObjectMapper
import io.javalin.Javalin
import io.javalin.config.JavalinConfig
import io.javalin.json.JavalinJackson
import io.javalin.plugin.bundled.JavalinVuePlugin
import io.javalin.vue.VueComponent

class ServerConfig(
    private val secured: Boolean = true,
    private val port: Int = System.getenv("PORT")?.toInt() ?: 8080
) {

    fun startJavalinService(): Javalin = Javalin.create { config ->
        config.jsonMapper(JavalinJackson(jsonObjectMapper()))
        config.registerPlugin(JavalinVuePlugin { vue -> vue.vueInstanceNameInJs = "app" })
        config.staticFiles.add("/META-INF/resources")
        if (secured) config.routes.beforeMatched { ctx -> AccessControl.check(ctx) }
        registerErrorHandlers(config)
        registerApiRoutes(config)
        registerPageRoutes(config)
    }.start(port)

    private fun registerErrorHandlers(config: JavalinConfig) {
        config.routes.exception(IllegalArgumentException::class.java) { e, ctx ->
            ctx.status(400).json(mapOf("error" to (e.message ?: "Invalid request")))
        }
        config.routes.exception(JsonProcessingException::class.java) { _, ctx ->
            ctx.status(400).json(mapOf("error" to "Invalid JSON or missing field"))
        }
        config.routes.exception(InvalidLoginException::class.java) { e, ctx ->
            ctx.status(401).json(mapOf("error" to e.message))
        }
        config.routes.exception(NoSuchElementException::class.java) { _, ctx ->
            ctx.status(404)
        }
        config.routes.exception(ConflictException::class.java) { e, ctx ->
            ctx.status(409).json(mapOf("error" to e.message))
        }
        config.routes.exception(Exception::class.java) { e, ctx ->
            e.printStackTrace()
            ctx.status(500)
        }
        config.routes.error(404) { ctx -> ctx.json("404 - Not Found") }
    }

    private fun registerApiRoutes(config: JavalinConfig) {
        config.routes.post("/api/auth/register", AuthController::register)
        config.routes.post("/api/auth/login", AuthController::login)
        config.routes.post("/api/auth/logout", AuthController::logout)
        config.routes.get("/api/auth/me", AuthController::me)

        config.routes.get("/api/users", HealthTrackerController::getAllUsers)
        config.routes.get("/api/users/{user-id}", HealthTrackerController::getUserByUserId)
        config.routes.post("/api/users", HealthTrackerController::addUser)
        config.routes.get("/api/users/email/{email}", HealthTrackerController::getUserByEmail)
        config.routes.delete("/api/users/{user-id}", HealthTrackerController::deleteUser)
        config.routes.patch("/api/users/{user-id}", HealthTrackerController::updateUser)
        config.routes.get("/api/activities", HealthTrackerController::getAllActivities)
        config.routes.post("/api/activities", HealthTrackerController::addActivity)
        config.routes.get("/api/users/{user-id}/activities", HealthTrackerController::getActivitiesByUserId)
        config.routes.delete("/api/users/{user-id}/activities", HealthTrackerController::deleteActivityByUserId)
        config.routes.get("/api/activities/{activity-id}", HealthTrackerController::getActivityByActivityId)
        config.routes.delete("/api/activities/{activity-id}", HealthTrackerController::deleteActivityByActivityId)
        config.routes.patch("/api/activities/{activity-id}", HealthTrackerController::updateActivity)

        config.routes.get("/api/goals", GoalController::getAll)
        config.routes.post("/api/goals", GoalController::add)
        config.routes.patch("/api/goals/{goal-id}", GoalController::update)
        config.routes.delete("/api/goals/{goal-id}", GoalController::delete)
        config.routes.get("/api/goals/{goal-id}/progress", GoalController::progress)

        config.routes.get("/api/training-load", TrainingLoadController::get)
        config.routes.post("/api/check-ins", TrainingLoadController::addCheckIn)
    }

    private fun registerPageRoutes(config: JavalinConfig) {
        config.routes.get("/", VueComponent("<dashboard-page></dashboard-page>"))
        config.routes.get("/login", VueComponent("<login-page></login-page>"))
        config.routes.get("/goals", VueComponent("<goals-page></goals-page>"))
        config.routes.get("/activities", VueComponent("<activities-page></activities-page>"))
        config.routes.get("/profile", VueComponent("<profile-page></profile-page>"))
    }
}
