package com.example.students_dynamic_list.data.models

import android.content.Context
import android.net.Uri
import com.example.students_dynamic_list.base.AuthCompletion

class Model private constructor() {

    private val authModel = FirebaseAuthModel()
    private val storageModel = FirebaseStorageModel()

    companion object {
        val shared = Model()
    }

    // Authentication operations
    fun register(email: String, password: String, completion: AuthCompletion) {
        authModel.register(email, password, completion)
    }

    fun login(email: String, password: String, completion: AuthCompletion) {
        authModel.login(email, password, completion)
    }

    fun logout() {
        authModel.logout()
    }

    fun getCurrentUserSync() = authModel.getCurrentUserSync()

    fun isUserLoggedIn(): Boolean {
        return authModel.isUserLoggedIn()
    }

    // Storage operations
    fun uploadPostImage(context: Context, uri: Uri, callback: (String?) -> Unit) {
        storageModel.uploadPostImage(context, uri, callback)
    }

    fun uploadProfileImage(context: Context, uri: Uri, userId: String, callback: (String?) -> Unit) {
        storageModel.uploadProfileImage(context, uri, userId, callback)
    }

}
