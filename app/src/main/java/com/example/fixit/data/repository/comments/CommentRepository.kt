package com.example.fixit.data.repository.comments

import android.os.Handler
import android.os.Looper
import com.example.fixit.base.CommentsCompletion
import com.example.fixit.base.Completion
import com.example.fixit.dao.AppLocalDB
import com.example.fixit.dao.AppLocalDbRepository
import com.example.fixit.data.models.FirebaseCommentModel
import com.example.fixit.model.comment.Comment
import java.util.concurrent.Executors
import kotlin.collections.forEach
import kotlin.collections.isNotEmpty
import kotlin.let

class CommentRepository private constructor() {
    private val commentModel = FirebaseCommentModel()
    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler.createAsync(Looper.getMainLooper())
    private val database: AppLocalDbRepository = AppLocalDB.db


    companion object {
        val shared = CommentRepository()
    }

    fun refreshComments() {
        val lastUpdated = Comment.lastUpdated

        commentModel.getAllComments(lastUpdated) {
            executor.execute {
                var time = lastUpdated
                for (comment in it) {
                    database.commentDao.insertComment(comment)
                    comment.lastUpdated?.let { commentLastUpdated ->
                        if (time < commentLastUpdated) {
                            time = commentLastUpdated
                        }
                    }
                }
                Comment.lastUpdated = time
            }
        }
    }

    fun getCommentsForPost(postId: String, completion: CommentsCompletion) {
        executor.execute {
            val localComments = database.commentDao.getCommentsByPostId(postId)

            if (localComments.isNotEmpty()) {
                mainHandler.post {
                    completion(localComments)
                }
            } else {
                commentModel.getCommentsForPost(postId) { comments ->
                    executor.execute {
                        comments.forEach { comment ->
                            database.commentDao.insertComment(comment)
                        }
                        mainHandler.post {
                            completion(comments)
                        }
                    }
                }
            }
        }
    }

    fun addComment(comment: Comment, completion: Completion) {
        commentModel.addComment(comment) {
            executor.execute {
                database.commentDao.insertComment(comment)
                mainHandler.post {
                    completion()
                }
            }
        }
    }

    fun getCommentsByUserId(userId: String, completion: (List<Comment>) -> Unit) {
        executor.execute {
            val localComments = database.commentDao.getCommentsByUserId(userId)

            if (localComments.isNotEmpty()) {
                mainHandler.post {
                    completion(localComments)
                }
            } else {
                commentModel.getCommentsByUserId(userId) { comments: List<Comment> ->
                    executor.execute {
                        comments.forEach { comment: Comment ->
                            database.commentDao.insertComment(comment)
                        }
                        mainHandler.post {
                            completion(comments)
                        }
                    }
                }
            }
        }
    }
}