package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

class MockUserDao : UserDao {
    val users = mutableListOf<User>()

    override fun getAllUsers(): Flow<List<User>> = emptyFlow()

    override suspend fun getUserByUsername(username: String): User? {
        return users.find { it.username == username }
    }

    override fun getUserByUsernameFlow(username: String): Flow<User?> = emptyFlow()

    override suspend fun getUserByEmail(email: String): User? {
        return users.find { it.email.equals(email, ignoreCase = true) }
    }

    override suspend fun insertUser(user: User) {
        users.add(user)
    }

    override suspend fun updateUser(user: User) {
        val index = users.indexOfFirst { it.username == user.username }
        if (index != -1) {
            users[index] = user
        }
    }

    override suspend fun deleteUser(username: String) {
        users.removeIf { it.username == username }
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AuthRepositoryTest {

    private lateinit var mockUserDao: MockUserDao
    private lateinit var authRepository: AuthRepository

    @Before
    fun setup() {
        mockUserDao = MockUserDao()
        authRepository = AuthRepository(mockUserDao)
    }

    @Test
    fun register_emptyUsername_returnsFailure() = runTest {
        val result = authRepository.register("", "test@test.com", "password", "Test User")
        assertTrue(result.isFailure)
        assertEquals("Username cannot be empty.", result.exceptionOrNull()?.message)
    }

    @Test
    fun register_invalidEmail_returnsFailure() = runTest {
        val result = authRepository.register("testuser", "invalidemail", "password", "Test User")
        assertTrue(result.isFailure)
        assertEquals("Please enter a valid email address.", result.exceptionOrNull()?.message)
    }

    @Test
    fun register_shortPassword_returnsFailure() = runTest {
        val result = authRepository.register("testuser", "test@test.com", "pass", "Test User")
        assertTrue(result.isFailure)
        assertEquals("Password must be at least 6 characters.", result.exceptionOrNull()?.message)
    }

    @Test
    fun register_usernameTaken_returnsFailure() = runTest {
        mockUserDao.users.add(User("testuser", "other@test.com", "hash", "Other"))
        val result = authRepository.register("testuser", "test@test.com", "password", "Test User")
        assertTrue(result.isFailure)
        assertEquals("Username '@testuser' is already taken.", result.exceptionOrNull()?.message)
    }

    @Test
    fun register_emailTaken_returnsFailure() = runTest {
        mockUserDao.users.add(User("otheruser", "test@test.com", "hash", "Other"))
        val result = authRepository.register("testuser", "test@test.com", "password", "Test User")
        assertTrue(result.isFailure)
        assertEquals("An account with email 'test@test.com' already exists.", result.exceptionOrNull()?.message)
    }

    @Test
    fun register_validInput_returnsSuccess() = runTest {
        val result = authRepository.register("testuser", "test@test.com", "password", "Test User")
        assertTrue(result.isSuccess)
        val user = result.getOrNull()
        assertEquals("testuser", user?.username)
        assertEquals("test@test.com", user?.email)
        assertEquals("Test User", user?.fullName)
        assertEquals(1, mockUserDao.users.size)
        assertEquals("testuser", authRepository.currentUser.value?.username)
    }

    @Test
    fun login_validUsername_returnsSuccess() = runTest {
        val hashedPassword = org.mindrot.jbcrypt.BCrypt.hashpw("password123", org.mindrot.jbcrypt.BCrypt.gensalt())
        mockUserDao.users.add(User("testuser", "test@test.com", hashedPassword, "Test User"))

        val result = authRepository.login("testuser", "password123")

        assertTrue(result.isSuccess)
        val user = result.getOrNull()
        assertEquals("testuser", user?.username)
        assertEquals("testuser", authRepository.currentUser.value?.username)
    }

    @Test
    fun login_validEmail_returnsSuccess() = runTest {
        val hashedPassword = org.mindrot.jbcrypt.BCrypt.hashpw("password123", org.mindrot.jbcrypt.BCrypt.gensalt())
        mockUserDao.users.add(User("testuser", "test@test.com", hashedPassword, "Test User"))

        val result = authRepository.login("test@test.com", "password123")

        assertTrue(result.isSuccess)
        val user = result.getOrNull()
        assertEquals("testuser", user?.username)
        assertEquals("testuser", authRepository.currentUser.value?.username)
    }

    @Test
    fun login_invalidUsername_returnsFailure() = runTest {
        val result = authRepository.login("unknownuser", "password123")

        assertTrue(result.isFailure)
        assertEquals("Account not found. Please check your username/email.", result.exceptionOrNull()?.message)
    }

    @Test
    fun login_invalidEmail_returnsFailure() = runTest {
        val result = authRepository.login("unknown@test.com", "password123")

        assertTrue(result.isFailure)
        assertEquals("Account not found. Please check your username/email.", result.exceptionOrNull()?.message)
    }

    @Test
    fun login_wrongPassword_returnsFailure() = runTest {
        val hashedPassword = org.mindrot.jbcrypt.BCrypt.hashpw("password123", org.mindrot.jbcrypt.BCrypt.gensalt())
        mockUserDao.users.add(User("testuser", "test@test.com", hashedPassword, "Test User"))

        val result = authRepository.login("testuser", "wrongpassword")

        assertTrue(result.isFailure)
        assertEquals("Incorrect password. Please try again.", result.exceptionOrNull()?.message)
    }
}
