package com.example.fixit.fragments.post.postFeed

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.fixit.R
import com.example.fixit.adapter.PostAdapter
import com.example.fixit.databinding.FragmentPostFeedBinding
import com.example.fixit.data.models.Model
import com.example.fixit.model.post.Post

class PostFeedFragment : Fragment() {

    private var binding: FragmentPostFeedBinding? = null
    private var allPosts = mutableListOf<Post>()
    private var filteredPosts = mutableListOf<Post>()
    private lateinit var adapter: PostAdapter
    private var showOnlyMyPosts = false
    private val viewModel: PostsFeedViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentPostFeedBinding.inflate(inflater, container, false)
        setupRecyclerView()
        return binding?.root
    }

    override fun onResume() {
        super.onResume()
        refreshPosts()
    }

    private fun setupRecyclerView() {
        // Setup RecyclerView
        val layout = LinearLayoutManager(requireContext())
        binding?.postsRecyclerView?.layoutManager = layout
        binding?.postsRecyclerView?.setHasFixedSize(false)

        // Setup adapter
        adapter = PostAdapter(filteredPosts) { post ->
            onPostClicked(post)
        }
        binding?.postsRecyclerView?.adapter = adapter

        // Setup SwipeRefreshLayout
        binding?.swipeRefresh?.setOnRefreshListener {
            binding?.swipeRefresh?.isRefreshing = true
            refreshPosts()
        }

        // Setup filter chips
        setupFilterChips()

        // Show spinner on initial load
        showLoading(true)

        // Observe posts from ViewModel
        observePosts()
    }

    private fun setupFilterChips() {
        binding?.filterChipGroup?.setOnCheckedStateChangeListener { _, checkedIds ->
            showOnlyMyPosts = checkedIds.contains(R.id.chip_my_posts)
            applyFilter()
        }
    }

    private fun observePosts() {
        viewModel.data.observe(viewLifecycleOwner) { postsList ->
            showLoading(false)
            allPosts.clear()
            allPosts.addAll(postsList)
            applyFilter()
            binding?.swipeRefresh?.isRefreshing = false
        }
    }

    private fun applyFilter() {
        filteredPosts.clear()

        if (showOnlyMyPosts) {
            // Get current user ID
            val currentUserId = Model.Companion.shared.getCurrentUserSync()?.uid
            if (currentUserId != null) {
                filteredPosts.addAll(allPosts.filter { it.userId == currentUserId })
            }
        } else {
            filteredPosts.addAll(allPosts)
        }

        // Update empty state
        if (filteredPosts.isEmpty()) {
            showEmptyState()
        } else {
            hideEmptyState()
        }

        // Notify adapter
        adapter.posts = filteredPosts
        adapter.notifyDataSetChanged()
    }

    private fun onPostClicked(post: Post) {
        val action = PostFeedFragmentDirections.Companion.actionPostFeedFragmentToPostDetailFragment(post.id)
        findNavController().navigate(action)
    }

    private fun refreshPosts() {
        viewModel.refreshPosts()
    }

    private fun showLoading(show: Boolean) {
        binding?.progressBar?.visibility = if (show) View.VISIBLE else View.GONE
    }

    private fun showEmptyState() {
        binding?.emptyStateText?.visibility = View.VISIBLE
        binding?.postsRecyclerView?.visibility = View.GONE

        if (showOnlyMyPosts) {
            binding?.emptyStateText?.text = "You haven't created any posts yet.\nTap the + button to create your first post!"
        } else {
            binding?.emptyStateText?.text = "No posts yet.\nBe the first to post!"
        }
    }

    private fun hideEmptyState() {
        binding?.emptyStateText?.visibility = View.GONE
        binding?.postsRecyclerView?.visibility = View.VISIBLE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}