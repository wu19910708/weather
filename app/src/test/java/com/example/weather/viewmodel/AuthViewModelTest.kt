package com.example.weather.viewmodel

import android.content.Context
import com.example.weather.data.User
import com.example.weather.data.UserPreferences
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.advanceUntilIdle
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.*

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    private lateinit var userPreferences: UserPreferences
    private lateinit var viewModel: AuthViewModel

    private val context = mock<Context>()

    private val isLoggedInFlow = MutableStateFlow(false)
    private val userFlow = MutableStateFlow<User?>(null)

    @Before
    fun setup() {
        userPreferences = mock()
        whenever(userPreferences.isLoggedIn).thenReturn(isLoggedInFlow)
        whenever(userPreferences.currentUser).thenReturn(userFlow)
        viewModel = AuthViewModel(context)
        val userPrefField = AuthViewModel::class.java.getDeclaredField("userPreferences")
        userPrefField.isAccessible = true
        userPrefField.set(viewModel, userPreferences)
    }

    @Test
    fun login_fail() {
        runTest {
            userFlow.value = null
            viewModel.login("test", "123")
            advanceUntilIdle()
            assertEquals("User not registered, please register first", viewModel.authState.value.error)
        }
    }

    @Test
    fun login_success() {
        runTest {
            userFlow.value = null
            whenever(userPreferences.saveUser(any())).thenAnswer {
                userFlow.value = User("test", "123")
                null
            }

            viewModel.register("test", "123")
            advanceUntilIdle()
            assertTrue(viewModel.authState.value.isLoggedIn)
            assertEquals("test", viewModel.authState.value.currentUser?.username)

            userFlow.value = User("test", "123")
            viewModel.login("test", "123")
            advanceUntilIdle()
            assertTrue(viewModel.authState.value.isLoggedIn)
            assertEquals("test", viewModel.authState.value.currentUser?.username)
        }
    }
}
