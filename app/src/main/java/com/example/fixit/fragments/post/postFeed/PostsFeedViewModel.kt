package com.example.fixit.fragments.post.postFeed

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import com.example.fixit.model.post.Post
import com.example.fixit.data.repository.posts.PostRepository
import com.example.fixit.data.repository.comments.CommentRepository
import com.example.fixit.data.repository.users.UserRepository

class PostsFeedViewModel: ViewModel() {
    val data: LiveData<MutableList<Post>> = PostRepository.shared.getAllPosts()

    fun refreshPosts() {
        PostRepository.shared.refreshPosts()
        CommentRepository.shared.refreshComments()
        UserRepository.shared.refreshUsers()
    }
}