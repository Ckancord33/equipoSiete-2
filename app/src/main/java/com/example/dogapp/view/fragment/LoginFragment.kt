package com.example.dogapp.view.fragment

import android.graphics.Typeface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.dogapp.R
import com.example.dogapp.databinding.FragmentLoginBinding

class LoginFragment : Fragment() {
    private lateinit var binding: FragmentLoginBinding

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
    }

    private fun controladores() {
        validarDatos()
        // Temporary: replaced by Firebase Authentication in stage 4 of the HU 1.0 plan.
        binding.btnLogin.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_homeFragment)
        }
    }

    private fun validarDatos() {
        val listEditText = listOf(binding.etEmail, binding.etPassword)
        for (editText in listEditText) {
            editText.addTextChangedListener {
                val isListFull = listEditText.all { it.text.toString().isNotEmpty() }
                actualizarEstadoBotones(isListFull)
            }
        }
        val initialFull = listEditText.all { it.text.toString().isNotEmpty() }
        actualizarEstadoBotones(initialFull)
    }

    private fun actualizarEstadoBotones(isEnabled: Boolean) {
        binding.btnLogin.isEnabled = isEnabled
        binding.btnLogin.setTypeface(null, if (isEnabled) Typeface.BOLD else Typeface.NORMAL)
        binding.tvRegister.isEnabled = isEnabled
    }
}
