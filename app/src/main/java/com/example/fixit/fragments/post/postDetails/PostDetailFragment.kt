package com.example.fixit.fragments.post.postDetails

import android.app.AlertDialog
import android.content.res.ColorStateList
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.fixit.R
import com.example.fixit.adapter.CommentAdapter
import com.example.fixit.databinding.FragmentPostDetailBinding
import com.example.fixit.model.post.Post
import com.example.fixit.base.toRelativeTimeString
import com.example.fixit.base.PostUtils
import com.example.fixit.model.profanity.ProfanityViewModel

class PostDetailFragment : Fragment() {

    private var binding: FragmentPostDetailBinding? = null
    private var postId: String? = null
    private var currentPost: Post? = null
    private lateinit var commentAdapter: CommentAdapter
    private val viewModel: PostDetailViewModel by viewModels()
    private val profanityViewModel: ProfanityViewModel by viewModels()
    private val args: PostDetailFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentPostDetailBinding.inflate(inflater, container, false)
        postId = args.postId
        setHasOptionsMenu(true)
        setupViews()
        loadPostDetails()
        return binding?.root
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        super.onCreateOptionsMenu(menu, inflater)
        menu.clear()
        val currentUser = viewModel.getCurrentUser()
        if (currentUser != null && currentPost != null && currentPost?.userId == currentUser.uid) {
            inflater.inflate(R.menu.post_detail_menu, menu)
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_edit_post -> { handleEditPost(); true }
            R.id.action_delete_post -> { handleDeletePost(); true }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun setupViews() {
        commentAdapter = CommentAdapter(mutableListOf())
        binding?.commentsRecyclerView?.apply {
            layoutManager = LinearLayoutManager(requireContext())
            setHasFixedSize(false)
            adapter = commentAdapter
        }
        binding?.sendCommentButton?.setOnClickListener { handleAddComment() }
    }

    private fun loadPostDetails() {
        val safePostId = postId ?: run { showError("Post not found"); return }
        showLoading(true)
        viewModel.loadPost(safePostId) { post ->
            if (post != null) {
                currentPost = post
                displayPost(post)
                loadComments()
            } else {
                showLoading(false)
                showError("Post not found")
            }
        }
    }

    private fun loadComments() {
        val safePostId = postId ?: return
        viewModel.loadComments(safePostId) { commentsList ->
            showLoading(false)
            commentAdapter.updateComments(commentsList)
            if (commentsList.isEmpty()) {
                binding?.emptyCommentsText?.visibility = View.VISIBLE
                binding?.commentsRecyclerView?.visibility = View.GONE
            } else {
                binding?.emptyCommentsText?.visibility = View.GONE
                binding?.commentsRecyclerView?.visibility = View.VISIBLE
            }
        }
    }

    private fun handleAddComment() {
        val commentText = binding?.commentInput?.text?.toString()?.trim() ?: ""
        if (commentText.isEmpty()) { showError("Please enter a comment"); return }

        val currentUser = viewModel.getCurrentUser()
        if (currentUser == null) { showError("You must be logged in to comment"); return }

        val safePostId = postId ?: run { showError("Invalid post"); return }

        showCommentLoading(true)

        profanityViewModel.checkProfanity(commentText) { response ->
            if (response.hasProfanity == true) {
                showCommentLoading(false)
                showError("Your comment contains inappropriate language.")
                return@checkProfanity
            }
            viewModel.addComment(safePostId, commentText, currentPost?.commentCount ?: 0) { comment ->
                currentPost?.commentCount = (currentPost?.commentCount ?: 0) + 1
                commentAdapter.addComment(comment)
                binding?.commentInput?.text?.clear()
                binding?.commentsRecyclerView?.smoothScrollToPosition(commentAdapter.itemCount - 1)
                binding?.emptyCommentsText?.visibility = View.GONE
                binding?.commentsRecyclerView?.visibility = View.VISIBLE
                showCommentLoading(false)
                Toast.makeText(requireContext(), "Comment added!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun handleDeletePost() {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Post")
            .setMessage("Are you sure you want to delete this post? This action cannot be undone.")
            .setPositiveButton("Delete") { dialog, _ ->
                dialog.dismiss()
                deletePost()
            }
            .setNegativeButton("Cancel") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun deletePost() {
        val safePostId = postId ?: return
        showLoading(true)
        viewModel.deletePost(safePostId) {
            showLoading(false)
            Toast.makeText(requireContext(), "Post deleted", Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()
        }
    }

    private fun handleEditPost() {
        val safePostId = postId ?: return
        val action = PostDetailFragmentDirections.Companion.actionPostDetailFragmentToEditPostFragment(safePostId)
        findNavController().navigate(action)
    }

    private fun displayPost(post: Post) {
        if (!post.profileImageUrl.isNullOrEmpty()) {
            binding?.postUserAvatar?.visibility = View.VISIBLE
            binding?.postUserAvatar?.let { imageView ->
                Glide.with(this).load(post.profileImageUrl).circleCrop().into(imageView)
            }
        } else {
            binding?.postUserAvatar?.visibility = View.GONE
        }

        binding?.postUserName?.text = post.userName
        binding?.postTimestamp?.text = post.timestamp.toRelativeTimeString()
        binding?.postContent?.text = post.content

        if (post.imageUrl.isNullOrEmpty()) {
            binding?.postImage?.visibility = View.GONE
        } else {
            binding?.postImage?.let { imageView ->
                imageView.visibility = View.VISIBLE
                Glide.with(this).load(post.imageUrl).centerCrop().into(imageView)
            }
        }

        val (statusLabel, statusColor) = PostUtils.getStatusBadge(post.status)
        binding?.postStatusBadge?.text = statusLabel
        binding?.postStatusBadge?.chipBackgroundColor = ColorStateList.valueOf(statusColor)

        activity?.invalidateOptionsMenu()
    }

    private fun showCommentLoading(show: Boolean) {
        binding?.sendCommentButton?.isEnabled = !show
        binding?.commentInput?.isEnabled = !show
        binding?.sendCommentButton?.alpha = if (show) 0.5f else 1.0f
    }


    private fun showLoading(show: Boolean) {
        binding?.progressBar?.visibility = if (show) View.VISIBLE else View.GONE
    }

    private fun showError(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}
