package com.example.fixit.fragments.post.editPost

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
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.example.fixit.base.FragmentUtils.bitmapToUri
import com.example.fixit.base.FragmentUtils.showImageSourceDialog
import com.example.fixit.base.PostUtils
import com.example.fixit.databinding.FragmentEditPostBinding
import com.example.fixit.data.models.Model
import com.example.fixit.model.post.Post
import com.example.fixit.model.profanity.ProfanityViewModel

class EditPostFragment : Fragment() {

    private var binding: FragmentEditPostBinding? = null
    private var currentPost: Post? = null
    private var postId: String? = null
    private var imageUrl: String? = null
    private var selectedImageUri: Uri? = null
    private var imageChanged = false
    private var imageRemoved = false
    private val viewModel: EditPostViewModel by viewModels()
    private val profanityViewModel: ProfanityViewModel by viewModels()
    private val args: EditPostFragmentArgs by navArgs()


    private var cameraLauncher: ActivityResultLauncher<Void?>? = null

    // Image picker launcher
    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            imageChanged = true
            imageRemoved = false
            showImagePreview(it)
        }
    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentEditPostBinding.inflate(inflater, container, false)

        cameraLauncher = registerForActivityResult(
            ActivityResultContracts.TakePicturePreview()
        ) { bitmap ->
            bitmap?.let {
                val uri = bitmapToUri(it, "Post")
                selectedImageUri = uri
                imageChanged = true
                imageRemoved = false
                binding?.postImagePreview?.let { imageView ->
                    imageView.visibility = View.VISIBLE
                    imageView.setImageBitmap(bitmap)
                }
                binding?.changeImageButton?.visibility = View.VISIBLE
                binding?.changeImageButton?.text = "Change Image"
                binding?.removeImageButton?.visibility = View.VISIBLE
            } ?: Toast.makeText(
                requireContext(),
                "Failed to capture photo",
                Toast.LENGTH_SHORT
            ).show()
        }

        setHasOptionsMenu(true)

        // Get postId from arguments
        postId = args.postId

        setupStatusDropdown()
        setupCategoryDropdown()
        setupClickListeners()
        loadPostData()

        return binding?.root
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        super.onCreateOptionsMenu(menu, inflater)
        menu.clear()
    }

    private fun setupStatusDropdown() {
        val adapter = ArrayAdapter(
            requireContext(),
            R.layout.simple_dropdown_item_1line,
            PostUtils.STATUS_LABELS
        )
        binding?.postStatusInput?.setAdapter(adapter)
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
    }

    private fun getSelectedCategory(): String {
        return PostUtils.getCategoryValue(binding?.postCategoryInput?.text?.toString())
    }

    private fun setupClickListeners() {
        binding?.postCancelButton?.setOnClickListener {
            findNavController().popBackStack()
        }

        binding?.postUpdateButton?.setOnClickListener {
            handleUpdatePost()
        }

        binding?.changeImageButton?.setOnClickListener {
            showImageSourceDialog()
        }

        binding?.removeImageButton?.setOnClickListener {
            removeImage()
        }
    }

    private fun loadPostData() {
        val safePostId = postId
        if (safePostId == null) {
            showError("Post not found")
            findNavController().popBackStack()
            return
        }

        showLoading(true)

        viewModel.loadPost(safePostId) { post ->
            showLoading(false)
            if (post != null) {
                currentPost = post
                displayPost(post)
            } else {
                showError("Post not found")
                findNavController().popBackStack()
            }
        }
    }

    private fun displayPost(post: Post) {
        // Set content
        binding?.postContentInput?.setText(post.content)

        // Pre-fill status dropdown from post's current status
        binding?.postStatusInput?.setText(PostUtils.getLabelForValue(post.status), false)

        // Pre-fill category dropdown from post's current category
        binding?.postCategoryInput?.setText(PostUtils.getLabelForCategory(post.category), false)

        // Set image if available
        imageUrl = post.imageUrl
        if (!post.imageUrl.isNullOrEmpty()) {
            binding?.postImagePreview?.let { imageView ->
                imageView.visibility = View.VISIBLE
                Glide.with(this)
                    .load(post.imageUrl)
                    .centerCrop()
                    .into(imageView)
            }
            binding?.changeImageButton?.visibility = View.VISIBLE
            binding?.removeImageButton?.visibility = View.VISIBLE
        } else {
            binding?.postImagePreview?.visibility = View.GONE
            binding?.changeImageButton?.text = "Add Image"
            binding?.removeImageButton?.visibility = View.GONE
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
        binding?.changeImageButton?.visibility = View.VISIBLE
        binding?.changeImageButton?.text = "Change Image"
        binding?.removeImageButton?.visibility = View.VISIBLE
    }

    private fun removeImage() {
        imageRemoved = true
        imageChanged = false
        imageUrl = null
        selectedImageUri = null
        binding?.postImagePreview?.visibility = View.GONE
        binding?.postImagePreview?.setImageDrawable(null)
        binding?.changeImageButton?.text = "Add Image"
        binding?.removeImageButton?.visibility = View.GONE
    }

    private fun handleUpdatePost() {
        val content = binding?.postContentInput?.text?.toString()?.trim() ?: ""
        val post = currentPost

        // Validate content
        if (content.isEmpty()) {
            showError("Please enter some content for your post")
            return
        }

        if (post == null) {
            showError("Post not found")
            return
        }

        // Get current user
        val currentUser = viewModel.getCurrentUser()
        if (currentUser == null) {
            showError("You must be logged in to update a post")
            return
        }

        // Verify ownership
        if (post.userId != currentUser.uid) {
            showError("You can only edit your own posts")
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

            // No profanity — handle image changes
            val imageUri = selectedImageUri
            when {
                imageChanged && imageUri != null -> {
                    // New image selected, upload it
                    uploadImageToStorage(imageUri) { uploadedImageUrl ->
                        if (uploadedImageUrl != null) {
                            imageUrl = uploadedImageUrl
                            updatePostData(post, content)
                        } else {
                            showLoading(false)
                            showError("Failed to upload image. Please try again.")
                        }
                    }
                }
                imageRemoved -> {
                    // Image removed
                    imageUrl = null
                    updatePostData(post, content)
                }
                else -> {
                    // No image changes
                    updatePostData(post, content)
                }
            }
        }
    }

    private fun uploadImageToStorage(uri: Uri, callback: (String?) -> Unit) {
        Model.shared.uploadPostImage(requireContext(), uri, callback)
    }

    private fun updatePostData(post: Post, content: String) {
        // Update post fields
        post.content = content
        post.imageUrl = imageUrl
        post.status = getSelectedStatus()
        post.category = getSelectedCategory()

        // Save to Firebase
        viewModel.updatePost(post) {
            showLoading(false)
            showSuccessDialog()
        }
    }

    private fun showLoading(show: Boolean) {
        binding?.progressBar?.visibility = if (show) View.VISIBLE else View.GONE
        binding?.postUpdateButton?.isEnabled = !show
        binding?.postCancelButton?.isEnabled = !show
        binding?.postContentInput?.isEnabled = !show
        binding?.changeImageButton?.isEnabled = !show
        binding?.removeImageButton?.isEnabled = !show
    }

    private fun showError(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    private fun showSuccessDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Success")
            .setMessage("Post updated successfully!")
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

