package com.example.fixit.fragments.post.addPost

import androidx.lifecycle.ViewModel
import com.example.fixit.base.Completion
import com.example.fixit.base.PostUtils
import com.example.fixit.data.models.Model
import com.example.fixit.data.repository.posts.PostRepository
import com.example.fixit.data.repository.users.UserRepository
import com.example.fixit.model.post.Post
import com.google.firebase.auth.FirebaseUser
import java.util.UUID

class AddPostViewModel : ViewModel() {

    fun getCurrentUser(): FirebaseUser? = Model.shared.getCurrentUserSync()

    fun loadUserType(userId: String, callback: (String) -> Unit) {
        UserRepository.shared.getUserById(userId) { userProfile ->
            callback(PostUtils.getUserTypeDisplay(userProfile?.userType))
        }
    }

    fun createPost(
        userId: String,
        content: String,
        imageUrl: String?,
        status: String,
        category: String,
        callback: Completion
    ) {
        UserRepository.shared.getUserById(userId) { userProfile ->
            val currentUser = getCurrentUser()
            val post = Post(
                id = UUID.randomUUID().toString(),
                userId = userId,
                userName = userProfile?.displayName ?: currentUser?.email ?: "Anonymous",
                content = content,
                imageUrl = imageUrl,
                timestamp = System.currentTimeMillis(),
                commentCount = 0,
                userType = userProfile?.userType ?: "CUSTOMER",
                lastUpdated = null,
                profileImageUrl = userProfile?.profileImageUrl,
                status = status,
                category = category
            )
            PostRepository.shared.addPost(post, callback)
        }
    }
}

