package com.example.fixit.fragments.post.postFeed

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.fixit.adapter.PostAdapter
import com.example.fixit.databinding.FragmentPostFeedBinding
import com.example.fixit.data.models.Model
import com.example.fixit.model.post.Post

class PostFeedFragment : Fragment(), FilterBottomSheet.FilterListener {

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
        setupFilterButton()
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

        adapter = PostAdapter(filteredPosts) { post -> onPostClicked(post) }
        binding?.postsRecyclerView?.adapter = adapter

        binding?.swipeRefresh?.setOnRefreshListener {
            binding?.swipeRefresh?.isRefreshing = true
            refreshPosts()
        }

        showLoading(true)
        observePosts()
    }

    private fun setupFilterButton() {
        binding?.btnFilter?.setOnClickListener {
            val sheet = FilterBottomSheet().apply {
                listener = this@PostFeedFragment
                initialShowOnlyMyPosts = showOnlyMyPosts
                initialSelectedStatus = selectedStatus
                initialSelectedCategory = selectedCategory
                initialSelectedSort = selectedSort
            }
            sheet.show(parentFragmentManager, "FilterBottomSheet")
        }
    }

    override fun onFiltersApplied(
        showOnlyMyPosts: Boolean,
        selectedStatus: String?,
        selectedCategory: String?,
        selectedSort: String
    ) {
        this.showOnlyMyPosts = showOnlyMyPosts
        this.selectedStatus = selectedStatus
        this.selectedCategory = selectedCategory
        this.selectedSort = selectedSort
        updateActiveFiltersText()
        applyFilter()
    }

    private fun updateActiveFiltersText() {
        val activeFilters = mutableListOf<String>()
        if (showOnlyMyPosts) activeFilters.add("My Posts")
        if (selectedStatus != null) activeFilters.add(
            when (selectedStatus) {
                "WAITING" -> "Waiting"
                "IN_PROGRESS" -> "In Progress"
                "RESOLVED" -> "Resolved"
                "CLOSED" -> "Closed"
                else -> ""
            }
        )
        if (selectedCategory != null) activeFilters.add(
            selectedCategory!!.lowercase().replaceFirstChar { it.uppercase() }
        )
        if (selectedSort != "NEWEST") activeFilters.add(
            when (selectedSort) {
                "OLDEST" -> "Oldest"
                "MOST_COMMENTED" -> "Most Commented"
                else -> ""
            }
        )

        if (activeFilters.isEmpty()) {
            binding?.activeFiltersText?.visibility = View.GONE
        } else {
            binding?.activeFiltersText?.visibility = View.VISIBLE
            binding?.activeFiltersText?.text = activeFilters.joinToString(" · ")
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

        if (filteredPosts.isEmpty()) showEmptyState() else hideEmptyState()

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
        binding?.emptyStateText?.text = if (showOnlyMyPosts)
            "You haven't created any posts yet.\nTap the + button to create your first post!"
        else
            "No posts yet.\nBe the first to post!"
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
