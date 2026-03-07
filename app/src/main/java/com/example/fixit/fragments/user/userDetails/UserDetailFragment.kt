package com.example.fixit.fragments.user.userDetails

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.fixit.R
import com.example.fixit.adapter.UserPostAdapter
import com.example.fixit.base.PostUtils
import com.example.fixit.databinding.FragmentUserDetailBinding
import com.example.fixit.model.post.Post
import com.example.fixit.model.user.User
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class UserDetailFragment : Fragment() {

    private var binding: FragmentUserDetailBinding? = null
    private var currentUser: User? = null
    private lateinit var myPostsAdapter: UserPostAdapter
    private lateinit var commentedPostsAdapter: UserPostAdapter
    private val viewModel: UserDetailViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentUserDetailBinding.inflate(inflater, container, false)
        setupRecyclerViews()
        setupClickListeners()
        loadUserInfo()
        return binding?.root
    }

    override fun onResume() {
        super.onResume()
        loadUserInfo()
    }

    private fun setupRecyclerViews() {
        myPostsAdapter = UserPostAdapter(mutableListOf()) { postId -> navigateToPost(postId) }
        binding?.postsRecyclerView?.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = myPostsAdapter
            isNestedScrollingEnabled = false
        }

        commentedPostsAdapter = UserPostAdapter(mutableListOf()) { postId -> navigateToPost(postId) }
        binding?.commentedPostsRecyclerView?.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = commentedPostsAdapter
            isNestedScrollingEnabled = false
        }
    }

    private fun setupClickListeners() {
        binding?.editProfileButton?.setOnClickListener { navigateToEditProfile() }
    }

    private fun navigateToEditProfile() {
        findNavController().navigate(R.id.action_userDetailFragment_to_editUserFragment)
    }

    private fun navigateToPost(postId: String) {
        val action = UserDetailFragmentDirections.actionUserDetailFragmentToPostDetailFragment(postId)
        findNavController().navigate(action)
    }

    private fun loadUserInfo() {
        showLoading(true)
        hideError()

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
                loadActivityData(currentFirebaseUser.uid)
            } else {
                displayBasicUserInfo(currentFirebaseUser.email ?: "N/A")
            }
        }
    }

    private fun loadActivityData(userId: String) {
        viewModel.loadMyPosts(userId) { myPosts ->
            val ownPostIds = myPosts.map { it.id }.toSet()
            updateMyPostsUI(myPosts)

            viewModel.loadCommentedPosts(userId, ownPostIds) { commentedPosts ->
                updateCommentedPostsUI(commentedPosts)
            }
        }
    }

    private fun updateMyPostsUI(posts: List<Post>) {
        myPostsAdapter.updatePosts(posts)
        val count = posts.size
        binding?.myPostsCountBadge?.text = "$count ${if (count == 1) "post" else "posts"}"
        if (posts.isEmpty()) {
            binding?.myPostsEmptyText?.visibility = View.VISIBLE
            binding?.postsRecyclerView?.visibility = View.GONE
        } else {
            binding?.myPostsEmptyText?.visibility = View.GONE
            binding?.postsRecyclerView?.visibility = View.VISIBLE
        }
    }

    private fun updateCommentedPostsUI(posts: List<Post>) {
        commentedPostsAdapter.updatePosts(posts)
        val count = posts.size
        binding?.commentedPostsCountBadge?.text = "$count ${if (count == 1) "post" else "posts"}"
        if (posts.isEmpty()) {
            binding?.commentedPostsEmptyText?.visibility = View.VISIBLE
            binding?.commentedPostsRecyclerView?.visibility = View.GONE
        } else {
            binding?.commentedPostsEmptyText?.visibility = View.GONE
            binding?.commentedPostsRecyclerView?.visibility = View.VISIBLE
        }
    }

    private fun displayUserInfo(user: User) {
        binding?.userNameText?.text = user.displayName
        binding?.userEmailText?.text = user.email
        binding?.memberSinceText?.text = formatDate(user.createdAt)
        binding?.userTypeText?.text = PostUtils.getUserTypeDisplay(user.userType)
        binding?.userAvatar?.visibility = View.VISIBLE
        binding?.userAvatar?.let { imageView ->
            Glide.with(this)
                .load(user.profileImageUrl)
                .circleCrop()
                .placeholder(R.drawable.profile)
                .error(R.drawable.profile)
                .into(imageView)
        }
    }

    private fun displayBasicUserInfo(email: String) {
        binding?.userNameText?.text = "User"
        binding?.userEmailText?.text = email
        binding?.memberSinceText?.text = "N/A"
        binding?.userAvatar?.visibility = View.VISIBLE
        binding?.userAvatar?.let { imageView ->
            Glide.with(this).load(R.drawable.profile).circleCrop().into(imageView)
        }
    }

    private fun formatDate(timestamp: Long): String {
        return try {
            SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(timestamp))
        } catch (e: Exception) {
            "N/A"
        }
    }

    private fun showLoading(show: Boolean) {
        binding?.progressBar?.visibility = if (show) View.VISIBLE else View.GONE
    }

    private fun showError(message: String) {
        binding?.errorText?.text = message
        binding?.errorText?.visibility = View.VISIBLE
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    private fun hideError() {
        binding?.errorText?.visibility = View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}
