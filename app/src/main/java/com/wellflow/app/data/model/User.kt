package com.wellflow.app.data.model

/**
 * Data model representing a user account
 * @param email User's email address (used as unique identifier)
 * @param name User's display name
 * @param password Hashed password (in production, use proper encryption)
 * @param photoUri Profile photo URI (stored as string)
 */
data class User(
    val email: String,
    val name: String,
    val password: String,
    val photoUri: String = ""
) {
    companion object {
        // Convert User to JSON string
        fun toJson(user: User): String {
            return "${user.email}|${user.name}|${user.password}|${user.photoUri}"
        }

        // Create User from JSON string
        fun fromJson(json: String): User? {
            return try {
                val parts = json.split("|")
                if (parts.size >= 3) {
                    User(
                        email = parts[0],
                        name = parts[1],
                        password = parts[2],
                        photoUri = parts.getOrNull(3) ?: ""
                    )
                } else null
            } catch (e: Exception) {
                null
            }
        }
    }
}

