package ie.setu.domain.repository

import ie.setu.domain.User

class UserDAO {

    private val users = arrayListOf<User>(
        User(name = "Sobhan", email = "sobhan@setu.ie", id = 0),
        User(name = "Tom", email = "tom@cartoon.com", id = 1),
        User(name = "Jerry", email = "jerry@cartoon.com", id = 2),
        User(name = "Hulk", email = "hulk@avengers.com", id = 3)
    )

    fun getAll() : ArrayList<User>{
        return users
    }

    fun findById(id: Int): User?{
        return users.find {it.id == id}
    }

    fun save(user: User){
        users.add(user)
    }

    fun findByEmail(email: String): User? {
        return users.find { it.email.equals(email, ignoreCase = true) }
    }

    fun delete(id: Int) {
        users.removeIf { it.id == id }
    }

    fun update(id: Int, user: User) {
        val index = users.indexOfFirst { it.id == id }
        if (index != -1) {
            users[index] = user.copy(id = id)
        }
    }

}