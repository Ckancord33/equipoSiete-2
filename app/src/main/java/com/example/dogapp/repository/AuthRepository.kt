package com.example.dogapp.repository

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import javax.inject.Inject

class AuthRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth
) {

    fun loginUser(email: String, password: String, isLoginSuccess: (Boolean) -> Unit) {
        firebaseAuth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (!task.isSuccessful) {
                    Log.e(TAG, "loginUser: ${task.exception?.message}")
                }
                isLoginSuccess(task.isSuccessful)
            }
    }

    fun registerUser(email: String, password: String, isRegisterSuccess: (Boolean) -> Unit) {
        firebaseAuth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (!task.isSuccessful) {
                    Log.e(TAG, "registerUser: ${task.exception?.message}")
                }
                isRegisterSuccess(task.isSuccessful)
            }
    }

    private companion object {
        const val TAG = "AuthRepository"
    }
}
