package ie.setu.controllers

import ie.setu.domain.CheckIn
import ie.setu.services.TrainingLoadService
import ie.setu.utils.jsonToObject
import io.javalin.http.Context

object TrainingLoadController {

    private val service = TrainingLoadService()

    fun get(ctx: Context) {
        ctx.json(service.trainingLoad(ctx.currentUserId()))
    }

    fun addCheckIn(ctx: Context) {
        service.checkIn(ctx.currentUserId(), jsonToObject<CheckIn>(ctx.body()).soreness)
        ctx.status(201)
    }
}
