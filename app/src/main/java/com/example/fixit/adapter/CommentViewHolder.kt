package com.example.fixit.adapter

import android.content.res.ColorStateList
import android.view.View
import androidx.core.graphics.toColorInt
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.fixit.R
import com.example.fixit.databinding.CommentRowLayoutBinding
import com.example.fixit.model.comment.Comment
import com.example.fixit.base.toRelativeTimeString

class CommentViewHolder(
    private val binding: CommentRowLayoutBinding
) : RecyclerView.ViewHolder(binding.root) {

    fun bind(comment: Comment) {
        // Handle user avatar - always visible, fallback to placeholder
        binding.commentUserAvatar.visibility = View.VISIBLE
        Glide.with(binding.root.context)
            .load(comment.profileImageUrl)
            .circleCrop()
            .placeholder(R.drawable.profile)
            .error(R.drawable.profile)
            .into(binding.commentUserAvatar)

        // Set user name
        binding.commentUserName.text = comment.userName

        // Set user type badge
        if (comment.userType == "TECHNICIAN") {
            binding.commentUserTypeBadge.visibility = View.VISIBLE
            binding.commentUserTypeBadge.text = "Technician"
            binding.commentUserTypeBadge.chipBackgroundColor = ColorStateList.valueOf("#1565C0".toColorInt())
            binding.commentUserTypeBadge.setTextColor("#FFFFFF".toColorInt())
        } else {
            binding.commentUserTypeBadge.visibility = View.GONE
        }

        // Set timestamp
        binding.commentTimestamp.text = comment.timestamp.toRelativeTimeString()

        // Set content
        binding.commentContent.text = comment.content
    }

}

