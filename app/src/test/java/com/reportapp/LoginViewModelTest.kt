package com.importantpeople.reportapp

import com.importantpeople.reportapp.data.repository.FakeAuthRepository
import com.importantpeople.reportapp.ui.auth.LoginViewModel
import com.importantpeople.reportapp.ui.auth.RegisterViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun invalidEmail_showsError_andDoesNotLogin() {
        val repository = FakeAuthRepository(networkDelay = 0)
        val viewModel = LoginViewModel(repository)

        viewModel.onEmailChange("correo-malo")
        viewModel.onPasswordChange("123456")
        viewModel.login()

        val state = viewModel.uiState.value
        assertEquals(R.string.error_invalid_email, state.emailError)
        assertNull(state.passwordError)
        assertFalse(state.loggedIn)
        assertFalse(repository.isLoggedIn())
    }

    @Test
    fun validData_logsIn() = runTest(mainDispatcherRule.dispatcher) {
        val repository = FakeAuthRepository(networkDelay = 0)
        val viewModel = LoginViewModel(repository)

        viewModel.onEmailChange("luna@unbosque.edu.co")
        viewModel.onPasswordChange("123456")
        viewModel.login()
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.loggedIn)
        assertTrue(repository.isLoggedIn())
    }

    @Test
    fun register_passwordsMustMatch() {
        val viewModel = RegisterViewModel(FakeAuthRepository(networkDelay = 0))

        viewModel.onNameChange("Logan Diaz")
        viewModel.onEmailChange("logan@gmail.com")
        viewModel.onPasswordChange("secreto1")
        viewModel.onConfirmChange("secreto2")
        viewModel.register()

        val state = viewModel.uiState.value
        assertEquals(R.string.error_password_mismatch, state.confirmError)
        assertFalse(state.registered)
    }
}
