package ie.setu.config

import ie.setu.controllers.currentUserId
import ie.setu.domain.Activity
import ie.setu.domain.repository.ActivityDAO
import ie.setu.utils.jsonToObject
import io.javalin.http.Context
import io.javalin.http.ForbiddenResponse
import io.javalin.http.HandlerType

object AccessControl {

    private val activityDao = ActivityDAO()
    private val selfScopedPaths = listOf("/api/goals", "/api/training-load", "/api/check-ins")

    fun check(ctx: Context) {
        val path = ctx.path()
        if (!path.startsWith("/api/") || path.startsWith("/api/auth/")) return

        val me = ctx.currentUserId()
        val params = ctx.pathParamMap()
        when {
            "user-id" in params -> requireOwner(params["user-id"]?.toIntOrNull(), me)
            "activity-id" in params -> checkActivity(ctx, params["activity-id"]?.toIntOrNull(), me)
            path == "/api/activities" && ctx.method() == HandlerType.POST -> requireOwner(bodyUserId(ctx), me)
            selfScopedPaths.none { path.startsWith(it) } -> throw ForbiddenResponse()
        }
    }

    private fun checkActivity(ctx: Context, activityId: Int?, me: Int) {
        val activity = activityId?.let { activityDao.findByActivityId(it) } ?: return
        requireOwner(activity.userId, me)
        if (ctx.method() == HandlerType.PATCH) requireOwner(bodyUserId(ctx), me)
    }

    private fun bodyUserId(ctx: Context) = jsonToObject<Activity>(ctx.body()).userId

    private fun requireOwner(ownerId: Int?, me: Int) {
        if (ownerId != me) throw ForbiddenResponse()
    }
}
