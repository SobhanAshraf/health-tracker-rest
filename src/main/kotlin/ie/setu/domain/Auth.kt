package ie.setu.domain

data class Registration(val name: String, val email: String, val password: String)

data class Credentials(val email: String, val password: String)
