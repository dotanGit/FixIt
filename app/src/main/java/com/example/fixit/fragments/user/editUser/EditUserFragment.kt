package com.example.fixit.fragments.user.editUser

import android.app.AlertDialog
import android.net.Uri
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.fixit.base.FragmentUtils.bitmapToUri
import com.example.fixit.base.FragmentUtils.showImageSourceDialog
import com.example.fixit.base.PostUtils
import com.example.fixit.databinding.FragmentEditUserBinding
import com.example.fixit.data.models.Model
import com.example.fixit.model.user.User

class EditUserFragment : Fragment() {

    private var binding: FragmentEditUserBinding? = null
    private var currentUser: User? = null
    private var selectedImageUri: Uri? = null
    private var newImageUrl: String? = null
    private val viewModel: EditUserViewModel by viewModels()

    private var cameraLauncher: ActivityResultLauncher<Void?>? = null

    // Image picker launcher
    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            showImagePreview(it)
        }
    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentEditUserBinding.inflate(inflater, container, false)

        cameraLauncher = registerForActivityResult(
            ActivityResultContracts.TakePicturePreview()
        ) { bitmap ->
            bitmap?.let {
                val uri = bitmapToUri(it, "Profile")
                selectedImageUri = uri
                binding?.userAvatar?.setImageBitmap(bitmap)
            } ?: Toast.makeText(
                requireContext(),
                "Failed to capture photo",
                Toast.LENGTH_SHORT
            ).show()
        }

        setupClickListeners()
        loadUserInfo()
        return binding?.root
    }


    private fun setupClickListeners() {
        binding?.cancelButton?.setOnClickListener {
            findNavController().popBackStack()
        }

        binding?.saveButton?.setOnClickListener {
            handleSaveChanges()
        }

        binding?.changePhotoButton?.setOnClickListener {
            showImageSourceDialog()
        }
    }

    private fun loadUserInfo() {
        showLoading(true)

        val currentFirebaseUser = viewModel.getCurrentUser()
        if (currentFirebaseUser == null) {
            showLoading(false)
            showError("Not logged in")
            return
        }

        viewModel.loadUser(currentFirebaseUser.uid) { user ->
            showLoading(false)

            if (user != null) {
                currentUser = user
                displayUserInfo(user)
            } else {
                showError("Failed to load user profile")
            }
        }
    }

    private fun displayUserInfo(user: User) {
        binding?.displayNameInput?.setText(user.displayName)
        binding?.emailText?.text = user.email

        // Display user type (read-only)
        binding?.userTypeText?.text = PostUtils.getUserTypeDisplay(user.userType)

        // Load profile image if available - only show if user has one, otherwise hide
        if (!user.profileImageUrl.isNullOrEmpty()) {
            binding?.userAvatar?.visibility = View.VISIBLE
            binding?.userAvatar?.let { imageView ->
                Glide.with(this)
                    .load(user.profileImageUrl)
                    .circleCrop()
                    .into(imageView)
            }
        } else {
            binding?.userAvatar?.visibility = View.GONE
        }
    }

    private fun showImageSourceDialog() {
        val launcher = cameraLauncher ?: return
        showImageSourceDialog(launcher, imagePickerLauncher)
    }


    private fun showImagePreview(uri: Uri) {
        binding?.userAvatar?.let { imageView ->
            Glide.with(this)
                .load(uri)
                .circleCrop()
                .into(imageView)
        }
    }

    private fun handleSaveChanges() {
        val newDisplayName = binding?.displayNameInput?.text?.toString()?.trim() ?: ""

        // Validate display name
        if (newDisplayName.isEmpty()) {
            showError("Display name cannot be empty")
            return
        }

        val user = currentUser
        if (user == null) {
            showError("User information not loaded")
            return
        }

        // Show loading
        showLoading(true)

        // Check if image is selected and upload it first
        selectedImageUri?.let { uri ->
            uploadImageToStorage(uri) { uploadedImageUrl ->
                if (uploadedImageUrl != null) {
                    newImageUrl = uploadedImageUrl
                    updateUserProfile(user, newDisplayName, newImageUrl)
                } else {
                    showLoading(false)
                    showError("Failed to upload image. Please try again.")
                }
            }
        } ?: run {
            // No new image selected, update with existing image URL
            updateUserProfile(user, newDisplayName, user.profileImageUrl)
        }
    }

    private fun uploadImageToStorage(uri: Uri, callback: (String?) -> Unit) {
        val userId = currentUser?.id ?: return callback(null)
        Model.shared.uploadProfileImage(requireContext(), uri, userId, callback)
    }

    private fun updateUserProfile(user: User, newDisplayName: String, newImageUrl: String?) {
        // Update user object
        val updatedUser = user.copy(
            displayName = newDisplayName,
            profileImageUrl = newImageUrl
        )

        // Save to Firebase
        viewModel.updateUser(updatedUser) {
            showLoading(false)
            showSuccessDialog()
        }
    }

    private fun showLoading(show: Boolean) {
        binding?.progressBar?.visibility = if (show) View.VISIBLE else View.GONE
        binding?.saveButton?.isEnabled = !show
        binding?.cancelButton?.isEnabled = !show
        binding?.displayNameInput?.isEnabled = !show
        binding?.changePhotoButton?.isEnabled = !show
    }

    private fun showError(message: String) {
        binding?.errorText?.text = message
        binding?.errorText?.visibility = View.VISIBLE
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    private fun showSuccessDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Success")
            .setMessage("Profile updated successfully!")
            .setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss()
                findNavController().popBackStack()
            }
            .setCancelable(false)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}

