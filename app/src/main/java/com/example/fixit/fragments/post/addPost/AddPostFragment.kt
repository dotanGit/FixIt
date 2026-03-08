package com.example.fixit.fragments.post.addPost

import android.R
import android.app.AlertDialog
import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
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
import com.example.fixit.databinding.FragmentAddPostBinding
import com.example.fixit.data.models.Model
import com.example.fixit.model.profanity.ProfanityViewModel

class AddPostFragment : Fragment() {

    private var binding: FragmentAddPostBinding? = null
    private var imageUrl: String? = null
    private var selectedImageUri: Uri? = null
    private val viewModel: AddPostViewModel by viewModels()
    private val profanityViewModel: ProfanityViewModel by viewModels()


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
        binding = FragmentAddPostBinding.inflate(inflater, container, false)

        cameraLauncher = registerForActivityResult(
            ActivityResultContracts.TakePicturePreview()
        ) { bitmap ->
            bitmap?.let {
                val uri = bitmapToUri(it, "Post")
                selectedImageUri = uri
                binding?.postImagePreview?.let { imageView ->
                    imageView.visibility = View.VISIBLE
                    imageView.setImageBitmap(bitmap)
                }
            } ?: Toast.makeText(
                requireContext(),
                "Failed to capture photo",
                Toast.LENGTH_SHORT
            ).show()
        }

        setHasOptionsMenu(true)
        setupStatusDropdown()
        setupCategoryDropdown()
        setupClickListeners()
        loadUserType()
        return binding?.root
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        super.onCreateOptionsMenu(menu, inflater)
        menu.clear()
    }

    private fun loadUserType() {
        val currentUser = viewModel.getCurrentUser() ?: return
        viewModel.loadUserType(currentUser.uid) { userTypeDisplay ->
            binding?.userTypeText?.text = userTypeDisplay
        }
    }

    private fun setupStatusDropdown() {
        val adapter = ArrayAdapter(
            requireContext(),
            R.layout.simple_dropdown_item_1line,
            PostUtils.STATUS_LABELS
        )
        binding?.postStatusInput?.setAdapter(adapter)
        // Default to first option
        binding?.postStatusInput?.setText(PostUtils.STATUS_LABELS[0], false)
    }

    private fun getSelectedStatus(): String {
        return PostUtils.getStatusValue(binding?.postStatusInput?.text?.toString())
    }

    private fun setupCategoryDropdown() {
        val adapter = ArrayAdapter(
            requireContext(),
            R.layout.simple_dropdown_item_1line,
            PostUtils.CATEGORY_LABELS
        )
        binding?.postCategoryInput?.setAdapter(adapter)
        binding?.postCategoryInput?.setText(PostUtils.CATEGORY_LABELS[0], false)
    }

    private fun getSelectedCategory(): String {
        return PostUtils.getCategoryValue(binding?.postCategoryInput?.text?.toString())
    }

    private fun setupClickListeners() {
        binding?.postCancelButton?.setOnClickListener {
            findNavController().popBackStack()
        }

        binding?.postSubmitButton?.setOnClickListener {
            handleCreatePost()
        }

        binding?.addImageButton?.setOnClickListener {
            showImageSourceDialog()
        }
    }

    private fun showImageSourceDialog() {
        val launcher = cameraLauncher ?: return
        showImageSourceDialog(launcher, imagePickerLauncher)
    }


    private fun showImagePreview(uri: Uri) {
        binding?.postImagePreview?.let { imageView ->
            imageView.visibility = View.VISIBLE
            Glide.with(this)
                .load(uri)
                .centerCrop()
                .into(imageView)
        }
    }

    private fun handleCreatePost() {
        val content = binding?.postContentInput?.text?.toString()?.trim() ?: ""

        // Validate content
        if (content.isEmpty()) {
            showError("Please enter some content for your post")
            return
        }

        // Get current user
        val currentUser = viewModel.getCurrentUser()
        if (currentUser == null) {
            showError("You must be logged in to create a post")
            return
        }

        // Show loading
        showLoading(true)

        // Check for profanity before proceeding
        profanityViewModel.checkProfanity(content) { response ->
            if (response.hasProfanity == true) {
                showLoading(false)
                showError("Your post contains inappropriate language and cannot be submitted.")
                return@checkProfanity
            }

            // No profanity — check if image is selected and upload it first
            selectedImageUri?.let { uri ->
                Model.shared.uploadPostImage(requireContext(), uri) { uploadedImageUrl ->
                    if (uploadedImageUrl != null) {
                        imageUrl = uploadedImageUrl
                        savePost(currentUser.uid, content)
                    } else {
                        showLoading(false)
                        showError("Failed to upload image. Please try again.")
                    }
                }
            } ?: run {
                // No image selected, create post directly
                savePost(currentUser.uid, content)
            }
        }
    }

    private fun savePost(userId: String, content: String) {
        viewModel.createPost(userId, content, imageUrl, getSelectedStatus(), getSelectedCategory()) {
            showLoading(false)
            showSuccessDialog()
        }
    }

    private fun showLoading(show: Boolean) {
        binding?.progressBar?.visibility = if (show) View.VISIBLE else View.GONE
        binding?.postSubmitButton?.isEnabled = !show
        binding?.postCancelButton?.isEnabled = !show
        binding?.postContentInput?.isEnabled = !show
        binding?.addImageButton?.isEnabled = !show
    }

    private fun showError(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    private fun showSuccessDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Success")
            .setMessage("Post created successfully!")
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
