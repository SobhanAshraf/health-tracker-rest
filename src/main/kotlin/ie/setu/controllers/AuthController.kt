package ie.setu.controllers

import ie.setu.domain.Credentials
import ie.setu.domain.Registration
import ie.setu.services.AuthService
import ie.setu.utils.jsonToObject
import io.javalin.http.Context

object AuthController {

    private val authService = AuthService()

    fun register(ctx: Context) {
        val user = authService.register(jsonToObject<Registration>(ctx.body()))
        ctx.startSession(user.id)
        ctx.status(201).json(user)
    }

    fun login(ctx: Context) {
        val user = authService.login(jsonToObject<Credentials>(ctx.body()))
        ctx.startSession(user.id)
        ctx.json(user)
    }

    fun logout(ctx: Context) {
        ctx.endSession()
        ctx.status(204)
    }

    fun me(ctx: Context) {
        ctx.json(authService.findUser(ctx.currentUserId()))
    }
}
