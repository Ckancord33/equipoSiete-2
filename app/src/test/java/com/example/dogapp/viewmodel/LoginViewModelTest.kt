package com.example.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.dogapp.repository.AuthRepository
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.ArgumentCaptor
import org.mockito.Mock
import org.mockito.ArgumentMatchers.eq
import org.mockito.Mockito.verify
import org.mockito.MockitoAnnotations

class LoginViewModelTest {

    @get:Rule
    val rule = InstantTaskExecutorRule()

    private lateinit var loginViewModel: LoginViewModel

    @Mock
    lateinit var authRepository: AuthRepository

    private val email = "prueba.dogapp@example.com"
    private val password = "123456"

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        loginViewModel = LoginViewModel(authRepository)
    }

    @Suppress("UNCHECKED_CAST")
    private fun captorCallback(): ArgumentCaptor<(Boolean) -> Unit> {
        return ArgumentCaptor.forClass(Function1::class.java) as ArgumentCaptor<(Boolean) -> Unit>
    }

    // Mockito matchers return null, but Kotlin parameters are non-null:
    // register the matcher and hand Kotlin a real value instead.
    private fun eqValue(value: String): String {
        eq(value)
        return value
    }

    private fun captureCallback(captor: ArgumentCaptor<(Boolean) -> Unit>): (Boolean) -> Unit {
        captor.capture()
        return {}
    }

    @Test
    fun `test método loginUser muestra el progreso mientras Firebase responde`() {
        // given
        val callback = captorCallback()

        // when
        loginViewModel.loginUser(email, password)

        // then
        verify(authRepository).loginUser(eqValue(email), eqValue(password), captureCallback(callback))
        assertEquals(true, loginViewModel.progresState.value)
    }

    @Test
    fun `test método loginUser exitoso`() {
        // given
        val callback = captorCallback()

        // when
        loginViewModel.loginUser(email, password)
        verify(authRepository).loginUser(eqValue(email), eqValue(password), captureCallback(callback))
        callback.value.invoke(true)

        // then
        assertEquals(true, loginViewModel.loginSuccess.value)
        assertEquals(false, loginViewModel.progresState.value)
    }

    @Test
    fun `test método loginUser fallido`() {
        // given
        val callback = captorCallback()

        // when
        loginViewModel.loginUser(email, password)
        verify(authRepository).loginUser(eqValue(email), eqValue(password), captureCallback(callback))
        callback.value.invoke(false)

        // then
        assertEquals(false, loginViewModel.loginSuccess.value)
        assertEquals(false, loginViewModel.progresState.value)
    }

    @Test
    fun `test método registerUser exitoso`() {
        // given
        val callback = captorCallback()

        // when
        loginViewModel.registerUser(email, password)
        verify(authRepository).registerUser(eqValue(email), eqValue(password), captureCallback(callback))
        callback.value.invoke(true)

        // then
        assertEquals(true, loginViewModel.registerSuccess.value)
        assertEquals(false, loginViewModel.progresState.value)
    }

    @Test
    fun `test método registerUser con usuario existente`() {
        // given
        val callback = captorCallback()

        // when
        loginViewModel.registerUser(email, password)
        verify(authRepository).registerUser(eqValue(email), eqValue(password), captureCallback(callback))
        callback.value.invoke(false)

        // then
        assertEquals(false, loginViewModel.registerSuccess.value)
        assertEquals(false, loginViewModel.progresState.value)
    }
}
