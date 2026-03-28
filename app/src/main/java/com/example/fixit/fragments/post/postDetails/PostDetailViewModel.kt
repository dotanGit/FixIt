package com.example.fixit.fragments.post.postDetails

import androidx.lifecycle.ViewModel
import com.example.fixit.base.Completion
import com.example.fixit.data.models.Model
import com.example.fixit.data.repository.comments.CommentRepository
import com.example.fixit.data.repository.posts.PostRepository
import com.example.fixit.data.repository.users.UserRepository
import com.example.fixit.model.comment.Comment
import com.example.fixit.model.post.Post
import com.google.firebase.auth.FirebaseUser
import java.util.UUID

class PostDetailViewModel : ViewModel() {

    fun getCurrentUser(): FirebaseUser? = Model.shared.getCurrentUserSync()

    fun loadPost(postId: String, callback: (Post?) -> Unit) {
        PostRepository.shared.getPostById(postId, callback)
    }

    fun loadComments(postId: String, callback: (List<Comment>) -> Unit) {
        CommentRepository.shared.getCommentsForPost(postId, callback)
    }

    fun addComment(postId: String, commentText: String, currentCommentCount: Int, callback: (Comment) -> Unit) {
        val currentUser = getCurrentUser() ?: return
        UserRepository.shared.getUserById(currentUser.uid) { userProfile ->
            val comment = Comment(
                id = UUID.randomUUID().toString(),
                postId = postId,
                userId = currentUser.uid,
                userName = userProfile?.displayName ?: currentUser.email ?: "Anonymous",
                content = commentText,
                timestamp = System.currentTimeMillis(),
                profileImageUrl = userProfile?.profileImageUrl,
                userType = userProfile?.userType ?: "CUSTOMER"
            )
            CommentRepository.shared.addComment(comment) {
                PostRepository.shared.updatePostCommentCount(postId, currentCommentCount + 1) {}
                callback(comment)
            }
        }
    }

    fun deletePost(postId: String, completion: Completion) {
        PostRepository.shared.deletePost(postId, completion)
    }
}
