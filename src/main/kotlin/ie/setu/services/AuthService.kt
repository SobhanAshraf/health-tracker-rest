package ie.setu.services

import ie.setu.domain.Credentials
import ie.setu.domain.Registration
import ie.setu.domain.User
import ie.setu.domain.repository.UserDAO
import org.mindrot.jbcrypt.BCrypt

class ConflictException(message: String) : RuntimeException(message)

class InvalidLoginException : RuntimeException("Invalid email or password")

class AuthService(private val users: UserDAO = UserDAO()) {

    fun register(request: Registration): User {
        val name = request.name.trim()
        val email = request.email.trim()
        require(name.length in 1..100) { "Name is required (max 100 characters)" }
        require("@" in email && email.length <= 255) { "A valid email is required" }
        require(request.password.length in 8..72) { "Password must be 8 to 72 characters" }
        if (users.findByEmail(email) != null) throw ConflictException("Email is already registered")

        val hash = BCrypt.hashpw(request.password, BCrypt.gensalt())
        return User(users.saveWithPassword(name, email, hash), name, email)
    }

    fun login(credentials: Credentials): User {
        val email = credentials.email.trim()
        val hash = users.findPasswordHash(email) ?: throw InvalidLoginException()
        if (!BCrypt.checkpw(credentials.password, hash)) throw InvalidLoginException()
        return users.findByEmail(email) ?: throw InvalidLoginException()
    }

    fun findUser(id: Int): User = users.findById(id) ?: throw NoSuchElementException("User not found")
}
