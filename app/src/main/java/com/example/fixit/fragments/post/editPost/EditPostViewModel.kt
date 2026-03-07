package com.example.fixit.fragments.post.editPost

import androidx.lifecycle.ViewModel
import com.example.fixit.base.Completion
import com.example.fixit.data.models.Model
import com.example.fixit.data.repository.posts.PostRepository
import com.example.fixit.model.post.Post
import com.google.firebase.auth.FirebaseUser

class EditPostViewModel : ViewModel() {

    fun getCurrentUser(): FirebaseUser? = Model.shared.getCurrentUserSync()

    fun loadPost(postId: String, callback: (Post?) -> Unit) {
        PostRepository.shared.getPostById(postId, callback)
    }

    fun updatePost(post: Post, completion: Completion) {
        PostRepository.shared.updatePost(post, completion)
    }
}

