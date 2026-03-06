package com.example.students_dynamic_list.data.models

import android.util.Log
import com.example.students_dynamic_list.base.AuthCompletion
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth

class FirebaseAuthModel {
    private var auth: FirebaseAuth = Firebase.auth

    fun register(email: String, password: String, completion: AuthCompletion) {
        if (auth.currentUser != null) {
            completion(false, "User already logged in")
            return
        }
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.i("FirebaseAuth", "Registration successful")
                    completion(true, null)
                } else {
                    Log.e("FirebaseAuth", "Registration failed: ${task.exception?.message}")
                    completion(false, task.exception?.message ?: "Registration failed")
                }
            }
    }

    fun login(email: String, password: String, completion: AuthCompletion) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.i("FirebaseAuth", "Login successful")
                    completion(true, null)
                } else {
                    Log.e("FirebaseAuth", "Login failed: ${task.exception?.message}")
                    completion(false, task.exception?.message ?: "Login failed")
                }
            }
    }

    fun logout() {
        auth.signOut()
        Log.i("FirebaseAuth", "User logged out")
    }

    fun getCurrentUserSync(): FirebaseUser? {
        return auth.currentUser
    }

    fun isUserLoggedIn(): Boolean {
        return auth.currentUser != null
    }
}