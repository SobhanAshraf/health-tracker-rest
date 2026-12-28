package ie.setu.controllers

import io.javalin.http.Context
import io.javalin.http.UnauthorizedResponse

private const val USER_ID = "userId"

fun Context.currentUserId(): Int = sessionAttribute<Int>(USER_ID) ?: throw UnauthorizedResponse()

fun Context.startSession(userId: Int) {
    req().getSession(true)
    req().changeSessionId()
    sessionAttribute(USER_ID, userId)
}

fun Context.endSession() {
    req().getSession(false)?.invalidate()
}
