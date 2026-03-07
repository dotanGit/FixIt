package com.example.students_dynamic_list.features.LoginAndRegister

import android.os.Bundle
import android.util.Patterns
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import com.example.students_dynamic_list.R
import com.example.students_dynamic_list.databinding.FragmentLoginBinding
import com.example.students_dynamic_list.data.models.Model

class LoginFragment : Fragment() {

    private var binding: FragmentLoginBinding? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentLoginBinding.inflate(inflater, container, false)
        setupViews()
        return binding?.root
    }

    private fun setupViews() {
        binding?.loginButton?.setOnClickListener {
            handleLogin()
        }

        binding?.createAccountButton?.setOnClickListener {
            navigateToRegister()
        }
    }

    private fun handleLogin() {
        val email = binding?.emailInput?.text?.toString()?.trim() ?: ""
        val password = binding?.passwordInput?.text?.toString() ?: ""

        // Validate inputs
        if (!validateInputs(email, password)) {
            return
        }

        // Show loading
        showLoading(true)
        hideError()

        // Call login
        Model.shared.login(email, password) { success, errorMessage ->
            showLoading(false)

            if (success) {
                // Navigate to feed
                navigateToFeed()
            } else {
                // Show error
                showError(errorMessage ?: "Login failed. Please try again.")
            }
        }
    }

    private fun validateInputs(email: String, password: String): Boolean {
        if (email.isEmpty()) {
            showError("Please enter your email")
            return false
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showError("Please enter a valid email address")
            return false
        }

        if (password.isEmpty()) {
            showError("Please enter your password")
            return false
        }

        if (password.length < 6) {
            showError("Password must be at least 6 characters")
            return false
        }

        return true
    }


    private fun navigateToRegister() {
        findNavController().navigate(R.id.action_loginFragment_to_registerFragment)
    }

    private fun navigateToFeed() {
        findNavController().navigate(R.id.action_loginFragment_to_postFeedFragment)
    }

    private fun showLoading(show: Boolean) {
        binding?.progressBar?.visibility = if (show) View.VISIBLE else View.GONE
        binding?.loginButton?.isEnabled = !show
        binding?.createAccountButton?.isEnabled = !show
        binding?.emailInput?.isEnabled = !show
        binding?.passwordInput?.isEnabled = !show
    }

    private fun showError(message: String) {
        binding?.errorText?.text = message
        binding?.errorText?.visibility = View.VISIBLE
    }

    private fun hideError() {
        binding?.errorText?.visibility = View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}

