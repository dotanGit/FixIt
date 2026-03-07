package com.example.fixit.adapter

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.fixit.databinding.UserPostRowLayoutBinding
import com.example.fixit.model.post.Post
import com.example.fixit.base.toRelativeTimeString
import com.example.fixit.base.PostUtils

class UserPostAdapter(
    private val posts: MutableList<Post>,
    private val onPostClick: (String) -> Unit
) : RecyclerView.Adapter<UserPostAdapter.UserPostViewHolder>() {

    inner class UserPostViewHolder(
        private val binding: UserPostRowLayoutBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(post: Post) {
            // Content preview
            binding.userPostContent.text = post.content

            // Timestamp
            binding.userPostTimestamp.text = post.timestamp.toRelativeTimeString()

            // Status badge
            val (statusLabel, statusColor) = PostUtils.getStatusBadge(post.status)
            binding.userPostStatusBadge.text = statusLabel
            binding.userPostStatusBadge.chipBackgroundColor =
                ColorStateList.valueOf(statusColor)

            // Row click → pass postId
            binding.root.setOnClickListener {
                onPostClick(post.id)
            }
        }

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserPostViewHolder {
        val binding = UserPostRowLayoutBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return UserPostViewHolder(binding)
    }

    override fun onBindViewHolder(holder: UserPostViewHolder, position: Int) {
        holder.bind(posts[position])
    }

    override fun getItemCount(): Int = posts.size

    fun updatePosts(newPosts: List<Post>) {
        posts.clear()
        posts.addAll(newPosts)
        notifyDataSetChanged()
    }
}

