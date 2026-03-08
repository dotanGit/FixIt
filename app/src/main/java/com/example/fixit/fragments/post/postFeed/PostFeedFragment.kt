package com.example.fixit.fragments.post.postFeed

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.fixit.adapter.PostAdapter
import com.example.fixit.databinding.FragmentPostFeedBinding
import com.example.fixit.base.PostUtils
import com.example.fixit.data.models.Model
import com.example.fixit.model.post.Post

class PostFeedFragment : Fragment() {

    private var binding: FragmentPostFeedBinding? = null
    private var allPosts = mutableListOf<Post>()
    private var filteredPosts = mutableListOf<Post>()
    private lateinit var adapter: PostAdapter
    private var showOnlyMyPosts = false
    private var selectedStatus: String? = null
    private var selectedCategory: String? = null
    private var selectedSort: String = "NEWEST"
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
        val layout = LinearLayoutManager(requireContext())
        binding?.postsRecyclerView?.layoutManager = layout
        binding?.postsRecyclerView?.setHasFixedSize(false)

        adapter = PostAdapter(filteredPosts) { post ->
            onPostClicked(post)
        }
        binding?.postsRecyclerView?.adapter = adapter

        binding?.swipeRefresh?.setOnRefreshListener {
            binding?.swipeRefresh?.isRefreshing = true
            refreshPosts()
        }

        setupDropdowns()
        showLoading(true)
        observePosts()
    }

    private fun setupDropdowns() {
        val postsOptions = listOf("All Posts", "My Posts")
        val postsAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, postsOptions)
        binding?.postsFilterDropdown?.setAdapter(postsAdapter)
        binding?.postsFilterDropdown?.setOnItemClickListener { _, _, position, _ ->
            showOnlyMyPosts = position == 1
            applyFilter()
        }

        val statusOptions = listOf("All", "Waiting", "In Progress", "Resolved", "Closed")
        val statusValues = listOf(null, "WAITING", "IN_PROGRESS", "RESOLVED", "CLOSED")
        val statusAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, statusOptions)
        binding?.statusFilterDropdown?.setAdapter(statusAdapter)
        binding?.statusFilterDropdown?.setOnItemClickListener { _, _, position, _ ->
            selectedStatus = statusValues[position]
            applyFilter()
        }

        val categoryOptions = listOf("All") + PostUtils.CATEGORY_LABELS
        val categoryValues = listOf(null) + PostUtils.CATEGORY_VALUES
        val categoryAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, categoryOptions)
        binding?.categoryFilterDropdown?.setAdapter(categoryAdapter)
        binding?.categoryFilterDropdown?.setOnItemClickListener { _, _, position, _ ->
            selectedCategory = categoryValues[position]
            applyFilter()
        }

        val sortOptions = listOf("Newest", "Oldest", "Most Commented")
        val sortValues = listOf("NEWEST", "OLDEST", "MOST_COMMENTED")
        val sortAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, sortOptions)
        binding?.sortFilterDropdown?.setAdapter(sortAdapter)
        binding?.sortFilterDropdown?.setOnItemClickListener { _, _, position, _ ->
            selectedSort = sortValues[position]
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

        var result = allPosts.toList()

        if (showOnlyMyPosts) {
            val currentUserId = Model.Companion.shared.getCurrentUserSync()?.uid
            if (currentUserId != null) {
                result = result.filter { it.userId == currentUserId }
            }
        }

        if (selectedStatus != null) {
            result = result.filter { it.status == selectedStatus }
        }

        if (selectedCategory != null) {
            result = result.filter { it.category == selectedCategory }
        }

        result = when (selectedSort) {
            "OLDEST" -> result.sortedBy { it.timestamp }
            "MOST_COMMENTED" -> result.sortedByDescending { it.commentCount }
            else -> result.sortedByDescending { it.timestamp }
        }

        filteredPosts.addAll(result)

        if (filteredPosts.isEmpty()) {
            showEmptyState()
        } else {
            hideEmptyState()
        }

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
