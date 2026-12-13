package com.example.dogapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.dogapp.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _loginSuccess = MutableLiveData<Boolean>()
    val loginSuccess: LiveData<Boolean> get() = _loginSuccess

    private val _registerSuccess = MutableLiveData<Boolean>()
    val registerSuccess: LiveData<Boolean> get() = _registerSuccess

    private val _progresState = MutableLiveData(false)
    val progresState: LiveData<Boolean> = _progresState

    fun loginUser(email: String, password: String) {
        _progresState.value = true
        authRepository.loginUser(email, password) { isLoginSuccess ->
            _progresState.value = false
            _loginSuccess.value = isLoginSuccess
        }
    }

    fun registerUser(email: String, password: String) {
        _progresState.value = true
        authRepository.registerUser(email, password) { isRegisterSuccess ->
            _progresState.value = false
            _registerSuccess.value = isRegisterSuccess
        }
    }
}
