package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.mindrot.jbcrypt.BCrypt

class AuthRepository(private val userDao: UserDao) {

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    val allUsers: Flow<List<User>> = userDao.getAllUsers()

    suspend fun initDefaultAccountIfEmpty() {
        val defaultUsername = "alex_tracker"
        var defaultUser = userDao.getUserByUsername(defaultUsername)
        if (defaultUser == null) {
            // Securely hash default user's password using bcrypt
            val hashedPassword = BCrypt.hashpw("password123", BCrypt.gensalt())
            defaultUser = User(
                username = defaultUsername,
                email = "alex@mediatrak.io",
                passwordHash = hashedPassword,
                fullName = "Alex Mercer",
                avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=500&auto=format&fit=crop",
                bio = "Curator & Media Collector. Lover of sci-fi cinema & dark RPGs."
            )
            userDao.insertUser(defaultUser)
        }
        if (_currentUser.value == null) {
            _currentUser.value = defaultUser
        }
    }

    suspend fun register(
        username: String,
        email: String,
        password: String,
        fullName: String
    ): Result<User> {
        val trimmedUsername = username.trim().lowercase()
        val trimmedEmail = email.trim().lowercase()

        if (trimmedUsername.isBlank()) {
            return Result.failure(IllegalArgumentException("Username cannot be empty."))
        }
        if (trimmedEmail.isBlank() || !trimmedEmail.contains("@")) {
            return Result.failure(IllegalArgumentException("Please enter a valid email address."))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
        }

        val existingUser = userDao.getUserByUsername(trimmedUsername)
        if (existingUser != null) {
            return Result.failure(IllegalArgumentException("Username '@$trimmedUsername' is already taken."))
        }

        val existingEmail = userDao.getUserByEmail(trimmedEmail)
        if (existingEmail != null) {
            return Result.failure(IllegalArgumentException("An account with email '$trimmedEmail' already exists."))
        }

        // Securely hash the user's password using bcrypt before storage
        val hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt())
        val newUser = User(
            username = trimmedUsername,
            email = trimmedEmail,
            passwordHash = hashedPassword,
            fullName = if (fullName.isBlank()) trimmedUsername else fullName,
            avatarUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=500&auto=format&fit=crop"
        )

        userDao.insertUser(newUser)
        _currentUser.value = newUser
        return Result.success(newUser)
    }

    suspend fun login(identifier: String, password: String): Result<User> {
        val trimmed = identifier.trim()
        val user = if (trimmed.contains("@")) {
            userDao.getUserByEmail(trimmed)
        } else {
            userDao.getUserByUsername(trimmed.lowercase())
        }

        if (user == null) {
            return Result.failure(IllegalArgumentException("Account not found. Please check your username/email."))
        }

        // Verify the provided password against the stored bcrypt hash
        if (!BCrypt.checkpw(password, user.passwordHash)) {
            return Result.failure(IllegalArgumentException("Incorrect password. Please try again."))
        }

        _currentUser.value = user
        return Result.success(user)
    }

    suspend fun switchUser(user: User) {
        _currentUser.value = user
    }

    fun logout() {
        _currentUser.value = null
    }

    suspend fun updateProfile(fullName: String, bio: String, avatarUrl: String): Result<User> {
        val current = _currentUser.value ?: return Result.failure(IllegalStateException("No active session."))
        val updated = current.copy(
            fullName = fullName.ifBlank { current.fullName },
            bio = bio,
            avatarUrl = avatarUrl.ifBlank { current.avatarUrl }
        )
        userDao.updateUser(updated)
        _currentUser.value = updated
        return Result.success(updated)
    }
}
