package com.example.students_dynamic_list.data.models

import android.content.ContentValues
import android.util.Log
import com.example.students_dynamic_list.base.Completion
import com.example.students_dynamic_list.base.PostCompletion
import com.example.students_dynamic_list.base.PostsCompletion
import com.example.students_dynamic_list.model.Post.Post
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.firestore.firestore

class FirebasePostModel {

    private val db = Firebase.firestore

    fun getAllPosts(since: Long,completion: PostsCompletion) {
        db.collection("posts")
            .whereGreaterThanOrEqualTo(Post.Companion.LAST_UPDATED_KEY, Timestamp(since / 1000, 0))
            .get()
            .addOnCompleteListener { result ->
                when (result.isSuccessful) {
                    true -> completion(result.result.map { Post.Companion.fromJson(it.data)})
                    false -> completion(emptyList())
                }
            }
    }

    fun addPost(post: Post, completion: Completion) {
        db.collection("posts")
            .document(post.id)
            .set(post.toJson)
            .addOnSuccessListener {
                completion()
            }
            .addOnFailureListener {
                completion()
            }
    }

    fun getPostById(postId: String, completion: PostCompletion) {
        db.collection("posts")
            .document(postId)
            .get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    val post = Post.Companion.fromJson(document.data ?: emptyMap())
                    completion(post)
                } else {
                    Log.w(ContentValues.TAG, "Post not found: $postId")
                    completion(null)
                }
            }
            .addOnFailureListener {
                completion(null)
            }
    }

    fun deletePost(postId: String, completion: Completion) {
        db.collection("posts")
            .document(postId)
            .delete()
            .addOnSuccessListener {
                completion()
            }
            .addOnFailureListener {
                completion()
            }
    }

    fun updatePost(post: Post, completion: Completion) {
        db.collection("posts")
            .document(post.id)
            .update(post.toJson)
            .addOnSuccessListener {
                completion()
            }
            .addOnFailureListener {
                completion()
            }
    }

    fun updatePostCommentCount(postId: String, newCount: Int, completion: Completion) {
        db.collection("posts")
            .document(postId)
            .update("commentCount", newCount)
            .addOnSuccessListener {
                completion()
            }
            .addOnFailureListener {
                completion()
            }
    }

    fun deleteAllCommentsForPost(postId: String, completion: Completion){
        db.collection("comments")
            .whereEqualTo("postId", postId)
            .get()
            .addOnSuccessListener { documents ->
                for (document in documents){
                    db.collection("comments")
                        .document(document.id)
                        .delete()
                }
                completion()
            }
            .addOnFailureListener {
                completion()
            }
    }
}