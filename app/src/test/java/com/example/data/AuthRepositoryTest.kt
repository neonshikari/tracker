package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mindrot.jbcrypt.BCrypt

class AuthRepositoryTest {

    private lateinit var fakeUserDao: FakeUserDao
    private lateinit var authRepository: AuthRepository

    @Before
    fun setup() {
        fakeUserDao = FakeUserDao()
        authRepository = AuthRepository(fakeUserDao)
    }

    @Test
    fun login_withValidEmail_returnsSuccess() = runTest {
        val hashedPassword = BCrypt.hashpw("password123", BCrypt.gensalt())
        val user = User(
            username = "testuser",
            email = "test@example.com",
            passwordHash = hashedPassword,
            fullName = "Test User",
            avatarUrl = ""
        )
        fakeUserDao.insertUser(user)

        val result = authRepository.login(" test@example.com ", "password123")

        assertTrue(result.isSuccess)
        assertEquals(user, result.getOrNull())
        assertEquals(user, authRepository.currentUser.value)
    }

    @Test
    fun login_withValidUsername_returnsSuccess() = runTest {
        val hashedPassword = BCrypt.hashpw("password123", BCrypt.gensalt())
        val user = User(
            username = "testuser",
            email = "test@example.com",
            passwordHash = hashedPassword,
            fullName = "Test User",
            avatarUrl = ""
        )
        fakeUserDao.insertUser(user)

        val result = authRepository.login(" TESTUSER ", "password123")

        assertTrue(result.isSuccess)
        assertEquals(user, result.getOrNull())
        assertEquals(user, authRepository.currentUser.value)
    }

    @Test
    fun login_withUnknownUser_returnsFailure() = runTest {
        val result = authRepository.login("unknown@example.com", "password123")

        assertTrue(result.isFailure)
        val exception = result.exceptionOrNull()
        assertTrue(exception is IllegalArgumentException)
        assertEquals("Account not found. Please check your username/email.", exception?.message)
    }

    @Test
    fun login_withIncorrectPassword_returnsFailure() = runTest {
        val hashedPassword = BCrypt.hashpw("password123", BCrypt.gensalt())
        val user = User(
            username = "testuser",
            email = "test@example.com",
            passwordHash = hashedPassword,
            fullName = "Test User",
            avatarUrl = ""
        )
        fakeUserDao.insertUser(user)

        val result = authRepository.login("testuser", "wrongpassword")

        assertTrue(result.isFailure)
        val exception = result.exceptionOrNull()
        assertTrue(exception is IllegalArgumentException)
        assertEquals("Incorrect password. Please try again.", exception?.message)
    }

    class FakeUserDao : UserDao {
        private val users = mutableListOf<User>()
        private val usersFlow = MutableStateFlow<List<User>>(emptyList())

        override fun getAllUsers(): Flow<List<User>> = usersFlow

        override suspend fun getUserByUsername(username: String): User? {
            return users.find { it.username == username }
        }

        override fun getUserByUsernameFlow(username: String): Flow<User?> {
            return usersFlow.map { list -> list.find { it.username == username } }
        }

        override suspend fun getUserByEmail(email: String): User? {
            return users.find { it.email.equals(email, ignoreCase = true) }
        }

        override suspend fun insertUser(user: User) {
            users.removeIf { it.username == user.username }
            users.add(user)
            usersFlow.value = users.toList()
        }

        override suspend fun updateUser(user: User) {
            val index = users.indexOfFirst { it.username == user.username }
            if (index != -1) {
                users[index] = user
                usersFlow.value = users.toList()
            }
        }

        override suspend fun deleteUser(username: String) {
            users.removeIf { it.username == username }
            usersFlow.value = users.toList()
        }
    }
}
