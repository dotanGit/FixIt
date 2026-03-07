package com.example.fixit.fragments.user.userDetails

import androidx.lifecycle.ViewModel
import com.example.fixit.data.models.Model
import com.example.fixit.data.repository.comments.CommentRepository
import com.example.fixit.data.repository.posts.PostRepository
import com.example.fixit.data.repository.users.UserRepository
import com.example.fixit.model.post.Post
import com.example.fixit.model.user.User
import com.google.firebase.auth.FirebaseUser

class UserDetailViewModel : ViewModel() {

    fun getCurrentUser(): FirebaseUser? = Model.shared.getCurrentUserSync()

    fun loadUser(userId: String, callback: (User?) -> Unit) {
        UserRepository.shared.getUserById(userId, callback)
    }

    fun loadMyPosts(userId: String, callback: (List<Post>) -> Unit) {
        PostRepository.shared.getPostsByUserId(userId, callback)
    }

    fun loadCommentedPosts(userId: String, ownPostIds: Set<String>, callback: (List<Post>) -> Unit) {
        CommentRepository.shared.getCommentsByUserId(userId) { comments ->
            val commentedPostIds = comments
                .map { it.postId }
                .distinct()
                .filter { it !in ownPostIds }

            if (commentedPostIds.isEmpty()) {
                callback(emptyList())
                return@getCommentsByUserId
            }

            val fetchedPosts = mutableListOf<Post>()
            var fetchCount = 0

            commentedPostIds.forEach { postId ->
                PostRepository.shared.getPostById(postId) { post ->
                    fetchCount++
                    post?.let { fetchedPosts.add(it) }
                    if (fetchCount == commentedPostIds.size) {
                        fetchedPosts.sortByDescending { it.timestamp }
                        callback(fetchedPosts)
                    }
                }
            }
        }
    }
}

