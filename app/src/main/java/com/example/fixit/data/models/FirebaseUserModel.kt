package com.example.students_dynamic_list.data.models

import android.content.ContentValues
import android.util.Log
import com.example.students_dynamic_list.base.Completion
import com.example.students_dynamic_list.base.UserProfileCompletion
import com.example.students_dynamic_list.base.UsersCompletion
import com.example.students_dynamic_list.model.Comment.Comment
import com.example.students_dynamic_list.model.Post.Post
import com.example.students_dynamic_list.model.User.User
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.firestore.firestore

class FirebaseUserModel {

    private val db = Firebase.firestore

    fun getAllUsers(since: Long, completion: UsersCompletion) {
        db.collection("users")
            .whereGreaterThanOrEqualTo(User.LAST_UPDATED_KEY, Timestamp(since / 1000, 0))
            .get()
            .addOnCompleteListener { result ->
                when (result.isSuccessful) {
                    true -> completion(result.result.map { User.fromJson(it.data) })
                    false -> completion(emptyList())
                }
            }
    }

    fun createUserProfile(user: User, completion: Completion) {
        db.collection("users")
            .document(user.id)
            .set(user.toJson)
            .addOnSuccessListener {
                completion()
            }
            .addOnFailureListener {
                completion()
            }
    }

    fun getUserById(userId: String, completion: UserProfileCompletion) {
        db.collection("users")
            .document(userId)
            .get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    val user = User.Companion.fromJson(document.data ?: emptyMap())
                    completion(user)
                } else {
                    Log.w(ContentValues.TAG, "User not found: $userId")
                    completion(null)
                }
            }
            .addOnFailureListener {
                completion(null)
            }
    }

    fun updateUserProfile(user: User, completion: Completion) {
        db.collection("users")
            .document(user.id)
            .update(user.toJson)
            .addOnSuccessListener {
                updateUserProfileInPostsAndComments(
                    user.id,
                    user.displayName,
                    user.profileImageUrl,
                    completion
                )
            }
            .addOnFailureListener {
                completion()
            }

    }

    private fun updateUserProfileInPostsAndComments(
        userId: String,
        newUserName: String,
        newProfileImageUrl: String?,
        completion: Completion
    ) {
        // Update posts first
        updateCollectionBatch(
            collection = "posts",
            userId = userId,
            newUserName = newUserName,
            newProfileImageUrl = newProfileImageUrl,
            userNameKey = Post.Companion.USER_NAME_KEY,
            profileImageKey = Post.Companion.PROFILE_IMAGE_URL_KEY
        ) {
            // Then update comments
            updateCollectionBatch(
                collection = "comments",
                userId = userId,
                newUserName = newUserName,
                newProfileImageUrl = newProfileImageUrl,
                userNameKey = Comment.Companion.USER_NAME_KEY,
                profileImageKey = Comment.Companion.PROFILE_IMAGE_URL_KEY
            ) {
                completion()
            }
        }
    }


    private fun updateCollectionBatch(
        collection: String,
        userId: String,
        newUserName: String,
        newProfileImageUrl: String?,
        userNameKey: String,
        profileImageKey: String,
        completion: Completion
    ) {
        db.collection(collection)
            .whereEqualTo("userId", userId)
            .get()
            .addOnSuccessListener { documents ->
                if (!documents.isEmpty) {
                    val batch = db.batch()
                    for (document in documents) {
                        batch.update(document.reference, userNameKey, newUserName)
                        batch.update(document.reference, profileImageKey, newProfileImageUrl)
                    }
                    batch.commit().addOnSuccessListener { completion() }
                        .addOnFailureListener { completion() }
                } else {
                    completion()
                }
            }
            .addOnFailureListener { completion() }
    }

}