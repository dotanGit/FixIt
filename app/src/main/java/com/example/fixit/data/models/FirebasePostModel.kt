package com.example.fixit.data.models

import android.content.ContentValues
import android.util.Log
import com.example.fixit.base.Completion
import com.example.fixit.base.PostCompletion
import com.example.fixit.base.PostsCompletion
import com.example.fixit.model.post.Post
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
                if (documents.isEmpty) {
                    completion()
                    return@addOnSuccessListener
                }
                val batch = db.batch()
                for (document in documents) {
                    batch.delete(document.reference)
                }
                batch.commit()
                    .addOnSuccessListener { completion() }
                    .addOnFailureListener { completion() }
            }
            .addOnFailureListener {
                completion()
            }
    }
}