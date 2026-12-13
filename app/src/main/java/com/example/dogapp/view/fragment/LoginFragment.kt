package com.example.dogapp.view.fragment

import android.graphics.Typeface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.dogapp.R
import com.example.dogapp.databinding.FragmentLoginBinding
import com.example.dogapp.viewmodel.LoginViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class LoginFragment : Fragment() {
    private lateinit var binding: FragmentLoginBinding
    private val loginViewModel: LoginViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentLoginBinding.inflate(inflater)
        binding.lifecycleOwner = this
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        controladores()
        observerViewModel()
    }

    private fun controladores() {
        validarDatos()
        binding.btnLogin.setOnClickListener {
            loginUser()
        }
        binding.tvRegister.setOnClickListener {
            registerUser()
        }
    }

    private fun loginUser() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()
        loginViewModel.loginUser(email, password)
    }

    private fun registerUser() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()
        loginViewModel.registerUser(email, password)
    }

    private fun validarDatos() {
        val listEditText = listOf(binding.etEmail, binding.etPassword)
        for (editText in listEditText) {
            editText.addTextChangedListener {
                actualizarEstadoBotones(isListFull())
            }
        }
        actualizarEstadoBotones(isListFull())
    }

    private fun isListFull(): Boolean {
        return listOf(binding.etEmail, binding.etPassword).all { it.text.toString().isNotEmpty() }
    }

    private fun actualizarEstadoBotones(isEnabled: Boolean) {
        binding.btnLogin.isEnabled = isEnabled
        binding.btnLogin.setTypeface(null, if (isEnabled) Typeface.BOLD else Typeface.NORMAL)
        binding.tvRegister.isEnabled = isEnabled
    }

    private fun observerViewModel() {
        observerLogin()
        observerRegister()
        observerProgress()
    }

    private fun observerLogin() {
        loginViewModel.loginSuccess.observe(viewLifecycleOwner) { isLoginSuccess ->
            if (isLoginSuccess) {
                irAlHome()
            } else {
                Toast.makeText(context, getString(R.string.login_error), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun observerRegister() {
        loginViewModel.registerSuccess.observe(viewLifecycleOwner) { isRegisterSuccess ->
            if (isRegisterSuccess) {
                irAlHome()
            } else {
                Toast.makeText(context, getString(R.string.register_error), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun observerProgress() {
        loginViewModel.progresState.observe(viewLifecycleOwner) { status ->
            binding.progress.isVisible = status
            actualizarEstadoBotones(!status && isListFull())
        }
    }

    private fun irAlHome() {
        findNavController().navigate(R.id.action_loginFragment_to_homeFragment)
    }
}
