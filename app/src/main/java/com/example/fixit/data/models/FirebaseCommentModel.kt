package com.example.students_dynamic_list.data.models

import com.example.students_dynamic_list.base.CommentsCompletion
import com.example.students_dynamic_list.base.Completion
import com.example.students_dynamic_list.model.Comment.Comment
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.firestore.firestore

class FirebaseCommentModel {

    private val db = Firebase.firestore

    fun getAllComments(since: Long, completion: CommentsCompletion) {
        db.collection("comments")
            .whereGreaterThanOrEqualTo(Comment.LAST_UPDATED_KEY, Timestamp(since / 1000, 0))
            .get()
            .addOnCompleteListener { result ->
                when (result.isSuccessful) {
                    true -> completion(result.result.map { Comment.fromJson(it.data) })
                    false -> completion(emptyList())
                }
            }
    }

    fun getCommentsForPost(postId: String, completion: CommentsCompletion) {
        db.collection("comments")
            .whereEqualTo("postId", postId)
            .orderBy("timestamp")
            .get()
            .addOnCompleteListener { result ->
                when (result.isSuccessful) {
                    true -> completion(result.result.map { Comment.Companion.fromJson(it.data) })
                    false -> completion(emptyList())
                }
            }
    }

    fun addComment(comment: Comment, completion: Completion) {
        db.collection("comments")
            .document(comment.id)
            .set(comment.toJson)
            .addOnSuccessListener { completion() }
            .addOnFailureListener { completion() }
    }

    fun deleteComment(commentId: String, completion: Completion) {
        db.collection("comments")
            .document(commentId)
            .delete()
            .addOnSuccessListener { completion() }
            .addOnFailureListener { completion() }
    }

    fun getCommentsByUserId(userId: String, completion: CommentsCompletion) {
        db.collection("comments")
            .whereEqualTo("userId", userId)
            .orderBy("timestamp")
            .get()
            .addOnCompleteListener { result ->
                when (result.isSuccessful) {
                    true -> completion(result.result.map { Comment.Companion.fromJson(it.data) })
                    false -> completion(emptyList())
                }
            }
    }
}