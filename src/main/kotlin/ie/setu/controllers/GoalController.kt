package ie.setu.controllers

import ie.setu.domain.Goal
import ie.setu.services.GoalService
import ie.setu.utils.jsonToObject
import io.javalin.http.Context

object GoalController {

    private val goalService = GoalService()

    fun getAll(ctx: Context) {
        ctx.json(goalService.list(ctx.currentUserId()))
    }

    fun add(ctx: Context) {
        val goal = goalService.create(jsonToObject<Goal>(ctx.body()), ctx.currentUserId())
        ctx.status(201).json(goal)
    }

    fun update(ctx: Context) {
        goalService.update(goalId(ctx), jsonToObject<Goal>(ctx.body()), ctx.currentUserId())
        ctx.status(204)
    }

    fun delete(ctx: Context) {
        goalService.delete(goalId(ctx), ctx.currentUserId())
        ctx.status(204)
    }

    fun progress(ctx: Context) {
        ctx.json(goalService.progress(goalId(ctx), ctx.currentUserId()))
    }

    private fun goalId(ctx: Context) = ctx.pathParam("goal-id").toInt()
}
