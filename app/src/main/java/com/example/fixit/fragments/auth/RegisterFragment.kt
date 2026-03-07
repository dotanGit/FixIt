package com.example.students_dynamic_list.features.LoginAndRegister

import android.os.Bundle
import android.util.Patterns
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.students_dynamic_list.R
import com.example.students_dynamic_list.databinding.FragmentRegisterBinding
import com.example.students_dynamic_list.data.models.Model
import com.example.students_dynamic_list.data.repository.avatars.DiceBearRepository
import com.example.students_dynamic_list.model.User.User
import com.example.students_dynamic_list.data.repository.users.UserRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RegisterFragment : Fragment() {

    private var binding: FragmentRegisterBinding? = null


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentRegisterBinding.inflate(inflater, container, false)
        setupViews()
        return binding?.root
    }

    private fun setupViews() {
        binding?.registerButton?.setOnClickListener {
            handleRegister()
        }

        binding?.loginText?.setOnClickListener {
            navigateToLogin()
        }
    }

    private fun handleRegister() {
        val username = binding?.usernameInput?.text?.toString()?.trim() ?: ""
        val email = binding?.emailInput?.text?.toString()?.trim() ?: ""
        val password = binding?.passwordInput?.text?.toString() ?: ""
        val confirmPassword = binding?.confirmPasswordInput?.text?.toString() ?: ""

        // Get selected user type
        val userType = when (binding?.userTypeRadioGroup?.checkedRadioButtonId) {
            R.id.radio_technician -> "TECHNICIAN"
            else -> "CUSTOMER"
        }

        // Validate inputs
        if (!validateInputs(username, email, password, confirmPassword)) {
            return
        }

        // Show loading
        showLoading(true)
        hideError()

        // Call register
        Model.shared.register(email, password) { success, errorMessage ->
            if (success) {
                // Create user profile in Firestore
                createUserProfile(username, email, userType)
            } else {
                showLoading(false)
                showError(errorMessage ?: "Registration failed. Please try again.")
            }
        }
    }

    private fun createUserProfile(username: String, email: String, userType: String) {
        val currentUser = Model.shared.getCurrentUserSync()

        if (currentUser == null) {
            showLoading(false)
            showError("Registration failed. Please try again.")
            return
        }

        lifecycleScope.launch(Dispatchers.IO) {
            val avatarUrl = DiceBearRepository.shared.getAvatarUrl(seed = username)

            withContext(Dispatchers.Main) {
                val user = User(
                    id = currentUser.uid,
                    email = email,
                    displayName = username,
                    profileImageUrl = avatarUrl,
                    createdAt = System.currentTimeMillis(),
                    userType = userType
                )

                UserRepository.shared.createUserProfile(user) {
                    showLoading(false)
                    Toast.makeText(
                        requireContext(),
                        "Registration successful!",
                        Toast.LENGTH_SHORT
                    ).show()
                    navigateToFeed()
                }
            }
        }
    }

    private fun validateInputs(
        username: String,
        email: String,
        password: String,
        confirmPassword: String
    ): Boolean {
        if (username.isEmpty()) {
            showError("Please enter a username")
            return false
        }

        if (username.length < 3) {
            showError("Username must be at least 3 characters")
            return false
        }

        if (email.isEmpty()) {
            showError("Please enter your email")
            return false
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showError("Please enter a valid email address")
            return false
        }

        if (password.isEmpty()) {
            showError("Please enter a password")
            return false
        }

        if (password.length < 6) {
            showError("Password must be at least 6 characters")
            return false
        }

        if (confirmPassword.isEmpty()) {
            showError("Please confirm your password")
            return false
        }

        if (password != confirmPassword) {
            showError("Passwords do not match")
            return false
        }

        return true
    }

    private fun navigateToLogin() {
        findNavController().navigate(R.id.action_registerFragment_to_loginFragment)
    }

    private fun navigateToFeed() {
        findNavController().navigate(R.id.action_registerFragment_to_postFeedFragment)
    }

    private fun showLoading(show: Boolean) {
        binding?.progressBar?.visibility = if (show) View.VISIBLE else View.GONE
        binding?.registerButton?.isEnabled = !show
        binding?.usernameInput?.isEnabled = !show
        binding?.emailInput?.isEnabled = !show
        binding?.passwordInput?.isEnabled = !show
        binding?.confirmPasswordInput?.isEnabled = !show
        binding?.userTypeRadioGroup?.isEnabled = !show
        binding?.radioClient?.isEnabled = !show
        binding?.radioTechnician?.isEnabled = !show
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
